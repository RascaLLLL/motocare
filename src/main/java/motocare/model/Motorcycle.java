package motocare.model;

/** Sepeda motor dengan kapasitas mesin dalam cc. */
public class Motorcycle extends Vehicle {
    private final int engineCapacity;

    public Motorcycle(String plateNumber, String brand, String model, int year, Customer owner, int engineCapacity) {
        super(plateNumber, brand, model, year, owner);
        if (engineCapacity <= 0) {
            throw new IllegalArgumentException("Kapasitas mesin harus lebih dari 0 cc.");
        }
        this.engineCapacity = engineCapacity;
    }

    public int getEngineCapacity() {
        return engineCapacity;
    }

    @Override
    public String getDescription() {
        return getBrand() + " " + getModel() + " · " + engineCapacity + " cc";
    }
}
