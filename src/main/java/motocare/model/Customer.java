package motocare.model;

import java.util.ArrayList;
import java.util.List;

/** Pelanggan bengkel beserta kendaraan miliknya. */
public class Customer extends Person {
    private final List<Vehicle> vehicles = new ArrayList<>();
    private boolean active = true;

    public Customer(String id, String name, String phone) {
        super(id, name, phone);
    }

    /** Hanya dapat dipanggil dari package model. Class lain memakai {@link AppData#registerVehicle}. */
    void addVehicle(Vehicle vehicle) {
        if (!active) {
            throw new IllegalArgumentException("Pelanggan nonaktif tidak dapat mendaftarkan kendaraan baru.");
        }
        if (vehicle == null || vehicle.getOwner() != this) {
            throw new IllegalArgumentException("Pemilik kendaraan tidak sesuai dengan pelanggan.");
        }
        if (vehicles.stream().anyMatch(item -> item.getPlateNumber().equals(vehicle.getPlateNumber()))) {
            throw new IllegalArgumentException("Nomor polisi sudah terdaftar.");
        }
        vehicles.add(vehicle);
    }

    public List<Vehicle> getVehicles() {
        return List.copyOf(vehicles);
    }

    /** Pelanggan nonaktif tetap tersimpan, tetapi tidak dapat mendaftarkan kendaraan atau membuat order. */
    public void deactivate() {
        active = false;
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public String getRole() {
        return "Pelanggan";
    }
}
