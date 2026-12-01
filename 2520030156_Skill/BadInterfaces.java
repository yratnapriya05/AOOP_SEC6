// ❌ FAT INTERFACE: Forces all spots to support all features
interface BadParkingSpot {
    void parkSmallCar();
    void parkLargeCar();
    void chargeEV();
}

// A standard compact spot is forced to implement large car and EV methods
class BadCompactSpot implements BadParkingSpot {
    @Override
    public void parkSmallCar() {
        System.out.println("Small car parked in compact spot.");
    }

    @Override
    public void parkLargeCar() {
        // Forced dummy implementation!
        throw new UnsupportedOperationException("Large cars cannot fit here!");
    }

    @Override
    public void chargeEV() {
        // Forced dummy implementation!
        throw new UnsupportedOperationException("No charger available here!");
    }
}

