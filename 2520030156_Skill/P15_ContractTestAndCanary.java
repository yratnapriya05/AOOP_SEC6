/*
 * WEEK 02 - PROGRAM 15 : ONE CONTRACT TEST FOR EVERY IMPLEMENTATION, PLUS A CANARY
 * Deck slides: "The contract test", "The canary"
 *
 * CONCEPT
 * -------
 * CONTRACT TEST : a test suite written ONCE, against the INTERFACE, then run against EVERY implementation.
 *                 The shared promises are checked in one place, so they cannot drift apart.
 * CANARY        : a deliberately BROKEN implementation that the suite MUST reject.
 *                 If the canary ever passes, your suite has stopped testing anything real.
 *
 * (We use plain Java here so you need no extra libraries. In class projects the same idea is
 *  written with JUnit: an abstract test class, plus one small subclass per implementation.)
 *
 * HOW TO RUN :  java P15_ContractTestAndCanary.java
 */
import java.util.*;

public class P15_ContractTestAndCanary {

    record Vehicle(String plate) { }
    static class Spot {
        final String id; final int distance; boolean free = true;
        Spot(String id, int distance) { this.id = id; this.distance = distance; }
    }
    static class NoSpotAvailable extends RuntimeException { }

    /**
     * CONTRACT
     * allocate : never null; the returned spot is no longer free; throws NoSpotAvailable when nothing is free.
     * release  : idempotent.
     */
    interface SpotAllocator {
        Spot allocate(Vehicle v);
        void release(Spot s);
    }

    // ---------------- three GOOD implementations ----------------
    static abstract class BaseAllocator implements SpotAllocator {
        protected final List<Spot> spots;
        BaseAllocator(List<Spot> spots) { this.spots = spots; }
        public void release(Spot s) { s.free = true; }
        protected abstract Spot choose();                     // each strategy picks differently
        public Spot allocate(Vehicle v) {
            Spot s = choose();
            if (s == null) throw new NoSpotAvailable();
            s.free = false;
            return s;
        }
    }
    static class NearestFirst extends BaseAllocator {
        NearestFirst(List<Spot> s) { super(s); }
        protected Spot choose() {
            Spot best = null;
            for (Spot s : spots) if (s.free && (best == null || s.distance < best.distance)) best = s;
            return best;
        }
    }
    static class FirstFit extends BaseAllocator {
        FirstFit(List<Spot> s) { super(s); }
        protected Spot choose() { for (Spot s : spots) if (s.free) return s; return null; }
    }
    static class LastFit extends BaseAllocator {
        LastFit(List<Spot> s) { super(s); }
        protected Spot choose() {
            for (int i = spots.size() - 1; i >= 0; i--) if (spots.get(i).free) return spots.get(i);
            return null;
        }
    }

    // ---------------- the CANARY: deliberately violates the contract ----------------
    /** Deliberately broken. The contract suite MUST fail on it. */
    static class BrokenAllocator implements SpotAllocator {
        public Spot allocate(Vehicle v) { return null; }                      // weakened postcondition
        public void release(Spot s)     { throw new IllegalStateException(); } // not idempotent
    }

    // ---------------- the shared contract test (written ONCE) ----------------
    static abstract class SpotAllocatorContract {
        abstract SpotAllocator newAllocator(List<Spot> spots);    // each subclass says how to build ITS allocator

        private int failures = 0;
        private void check(String name, Runnable test) {
            try { test.run(); System.out.println("     pass  " + name); }
            catch (RuntimeException | AssertionError e) { failures++; System.out.println("     FAIL  " + name); }
        }
        private void require(boolean condition) { if (!condition) throw new AssertionError(); }

        private List<Spot> threeFreeSpots() {
            return new ArrayList<>(List.of(new Spot("S1", 5), new Spot("S2", 9), new Spot("S3", 2)));
        }

        int runAll() {
            check("neverReturnsNull", () ->
                require(newAllocator(threeFreeSpots()).allocate(new Vehicle("A")) != null));

            check("allocatedSpotIsNoLongerFree", () ->
                require(!newAllocator(threeFreeSpots()).allocate(new Vehicle("A")).free));

            check("throwsWhenNothingFits", () -> {
                SpotAllocator a = newAllocator(new ArrayList<>());
                try { a.allocate(new Vehicle("A")); throw new AssertionError(); }
                catch (NoSpotAvailable expected) { }                 // this is the PROMISED behaviour
            });

            check("releaseIsIdempotent", () -> {
                SpotAllocator a = newAllocator(threeFreeSpots());
                Spot s = a.allocate(new Vehicle("A"));
                a.release(s); a.release(s);                          // twice must be harmless
                require(s.free);
            });
            return failures;
        }
    }

    // One tiny subclass per implementation: it only says HOW to build the allocator.
    static class NearestFirstTest  extends SpotAllocatorContract { SpotAllocator newAllocator(List<Spot> s) { return new NearestFirst(s); } }
    static class FirstFitTest      extends SpotAllocatorContract { SpotAllocator newAllocator(List<Spot> s) { return new FirstFit(s); } }
    static class LastFitTest       extends SpotAllocatorContract { SpotAllocator newAllocator(List<Spot> s) { return new LastFit(s); } }
    static class BrokenAllocatorTest extends SpotAllocatorContract { SpotAllocator newAllocator(List<Spot> s) { return new BrokenAllocator(); } }

    public static void main(String[] args) {
        System.out.println("--- Real implementations: must pass ---");
        System.out.println("  NearestFirst"); int f1 = new NearestFirstTest().runAll();
        System.out.println("  FirstFit");     int f2 = new FirstFitTest().runAll();
        System.out.println("  LastFit");      int f3 = new LastFitTest().runAll();

        System.out.println("\n--- Canary: must FAIL ---");
        System.out.println("  BrokenAllocator"); int canary = new BrokenAllocatorTest().runAll();

        System.out.println();
        System.out.println("Real implementations failures : " + (f1 + f2 + f3) + "  (expected 0)");
        System.out.println("Canary failures               : " + canary + "  (expected more than 0)");
        System.out.println(canary > 0 ? "Canary rejected: the suite really tests the contract."
                                      : "WARNING: canary passed, so the suite is not testing anything!");
    }
}
