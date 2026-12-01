// ✅ SEGREGATED INTERFACES: Small, focused, and client-specific
interface SmallVehicleSpot {
    void parkSmallCar();
}

interface LargeVehicleSpot {
    void parkLargeCar();
}

interface EVChargingStation {
    void chargeEV();
}

// 1. Standard Compact Spot: Only cares about small cars
class CompactSpot implements SmallVehicleSpot {
    @Override
    public void parkSmallCar() {
        System.out.println("[Compact Spot] Small car parked.");
    }
}

// 2. Large Spot: Can fit both large and small cars
class LargeSpot implements LargeVehicleSpot, SmallVehicleSpot {
    @Override
    public void parkLargeCar() {
        System.out.println("[Large Spot] SUV/Truck parked.");
    }

    @Override
    public void parkSmallCar() {
        System.out.println("[Large Spot] Small car parked.");
    }
}

// 3. EV Charging Spot: Fits small cars and provides charging
class EVSpot implements SmallVehicleSpot, EVChargingStation {
    @Override
    public void parkSmallCar() {
        System.out.println("[EV Spot] Electric car parked.");
    }

    @Override
    public void chargeEV() {
        System.out.println("[EV Spot] Fast charging started...");
    }
}

// Main class to demonstrate the clean design
public class WaypointParkingSystem {
    public static void main(String[] args) {
        CompactSpot compact = new CompactSpot();
        compact.parkSmallCar();

        LargeSpot large = new LargeSpot();
        large.parkLargeCar();

        EVSpot evSpot = new EVSpot();
        evSpot.parkSmallCar();
        evSpot.chargeEV();
    }
}


