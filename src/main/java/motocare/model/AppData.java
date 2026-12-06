package motocare.model;

import java.util.ArrayList;
import java.util.List;

/** Menampung data demo dan menjaga keunikan pelanggan serta kendaraan. */
public class AppData {
    private final List<Customer> customers = new ArrayList<>();

    public void addCustomer(Customer customer) {
        if (customer == null || !customer.getVehicles().isEmpty()) {
            throw new IllegalArgumentException("Pelanggan baru wajib valid dan belum memiliki kendaraan.");
        }
        if (customers.stream().anyMatch(item -> item.getId().equalsIgnoreCase(customer.getId()))) {
            throw new IllegalArgumentException("ID pelanggan sudah terdaftar.");
        }
        customers.add(customer);
    }

    public void registerVehicle(Customer customer, Vehicle vehicle) {
        if (customer == null || !customers.contains(customer)) {
            throw new IllegalArgumentException("Pelanggan belum terdaftar.");
        }
        if (vehicle == null || vehicle.getOwner() != customer) {
            throw new IllegalArgumentException("Pemilik kendaraan tidak sesuai dengan pelanggan.");
        }
        if (!customer.isActive()) {
            throw new IllegalArgumentException("Pelanggan nonaktif tidak dapat mendaftarkan kendaraan baru.");
        }
        boolean plateInUse = customers.stream().flatMap(item -> item.getVehicles().stream())
                .anyMatch(item -> item.getPlateNumber().equals(vehicle.getPlateNumber()));
        if (plateInUse) {
            throw new IllegalArgumentException("Nomor polisi sudah terdaftar pada kendaraan lain.");
        }
        customer.addVehicle(vehicle);
    }

    public List<Customer> getCustomers() {
        return List.copyOf(customers);
    }
}
