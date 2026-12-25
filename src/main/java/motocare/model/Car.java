package motocare.model;

/** Mobil dengan jumlah kursi. */
public class Car extends Vehicle {
    private final int seatCount;

    public Car(String plateNumber, String brand, String model, int year, Customer owner, int seatCount) {
        super(plateNumber, brand, model, year, owner);
        if (seatCount <= 0) {
            throw new IllegalArgumentException("Jumlah kursi harus lebih dari 0.");
        }
        this.seatCount = seatCount;
    }

    public int getSeatCount() {
        return seatCount;
    }

    @Override
    public String getDescription() {
        return getBrand() + " " + getModel() + " · " + seatCount + " kursi";
    }
}
