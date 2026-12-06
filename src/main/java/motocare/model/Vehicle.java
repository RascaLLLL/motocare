package motocare.model;

import java.time.Year;
import java.time.ZoneId;
import java.util.Locale;

public abstract class Vehicle {
    private final String plateNumber;
    private final String brand;
    private final String model;
    private final int year;
    private final Customer owner;

    protected Vehicle(String plateNumber, String brand, String model, int year, Customer owner) {
        this.plateNumber = normalizePlateNumber(plateNumber);
        if (this.plateNumber.isEmpty()) {
            throw new IllegalArgumentException("Nomor polisi wajib diisi.");
        }
        if (brand == null || brand.isBlank() || model == null || model.isBlank()) {
            throw new IllegalArgumentException("Merek dan model kendaraan wajib diisi.");
        }
        if (!validateYear(year)) {
            throw new IllegalArgumentException("Tahun pembuatan harus antara 1 dan " + currentYear() + ".");
        }
        if (owner == null) {
            throw new IllegalArgumentException("Pemilik kendaraan wajib dipilih.");
        }
        this.brand = brand.strip();
        this.model = model.strip();
        this.year = year;
        this.owner = owner;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public int getYear() {
        return year;
    }

    public Customer getOwner() {
        return owner;
    }

    protected boolean validateYear(int year) {
        return year > 0 && year <= currentYear();
    }

    public static int currentYear() {
        return Year.now(ZoneId.of("Asia/Jakarta")).getValue();
    }

    public static String normalizePlateNumber(String value) {
        return value == null ? "" : value.replaceAll("(?U)\\s+", "").toUpperCase(Locale.ROOT);
    }

    public abstract String getDescription();
}
