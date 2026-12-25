package motocare.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import motocare.model.AppData;
import motocare.model.Car;
import motocare.model.Customer;
import motocare.model.Motorcycle;
import motocare.model.Vehicle;

/** Pengelolaan pelanggan dan kendaraan, pencarian pelanggan, serta ringkasan untuk halaman Overview. */
public class CustomerService {
    private final AppData data;

    public CustomerService() {
        this(new AppData());
    }

    public CustomerService(AppData data) {
        this.data = data;
    }

    public CustomerView addCustomer(String name, String phone) {
        synchronized (data) {
            String id = IdSequence.next("PLG-", data.getCustomers().stream().map(Customer::getId).toList());
            Customer customer = new Customer(id, name, phone);
            data.addCustomer(customer);
            return toView(customer);
        }
    }

    public void updateCustomer(String id, String name, String phone) {
        synchronized (data) {
            Customer customer = requireCustomer(id);
            // Validasi kedua nilai sebelum mengubah data pelanggan yang sudah tersimpan.
            Customer validated = new Customer(customer.getId(), name, phone);
            customer.setName(validated.getName());
            customer.setPhone(validated.getPhone());
        }
    }

    public void deactivateCustomer(String id) {
        synchronized (data) {
            requireCustomer(id).deactivate();
        }
    }

    public void registerVehicle(String id, String type, String plateNumber, String brand,
            String model, int year, int specification) {
        synchronized (data) {
            Customer owner = requireCustomer(id);
            Vehicle vehicle = switch (type) {
                case "motor" -> new Motorcycle(plateNumber, brand, model, year, owner, specification);
                case "mobil" -> new Car(plateNumber, brand, model, year, owner, specification);
                default -> throw new IllegalArgumentException("Pilih jenis sepeda motor atau mobil.");
            };
            data.registerVehicle(owner, vehicle);
        }
    }

    public CustomerView getCustomer(String id) {
        synchronized (data) {
            return toView(requireCustomer(id));
        }
    }

    /** Pelanggan yang ID atau namanya memuat kata kunci, dari yang terbaru. */
    public List<CustomerView> searchCustomers(String query) {
        synchronized (data) {
            String keyword = query.strip().toLowerCase(Locale.ROOT);
            List<Customer> customers = new ArrayList<>(data.getCustomers());
            Collections.reverse(customers);
            return customers.stream()
                    .filter(customer -> customer.getId().toLowerCase(Locale.ROOT).contains(keyword)
                    || customer.getName().toLowerCase(Locale.ROOT).contains(keyword))
                    .map(this::toView)
                    .toList();
        }
    }

    public Overview getOverview() {
        List<CustomerView> customers = searchCustomers("");
        long active = customers.stream().filter(CustomerView::active).count();
        List<VehicleView> vehicles = customers.stream().flatMap(customer -> customer.vehicles().stream()).toList();
        long motorcycles = vehicles.stream().filter(VehicleView::motorcycle).count();
        return new Overview(customers.size(), active, vehicles.size(), motorcycles, vehicles.size() - motorcycles,
                customers.stream().limit(5).toList());
    }

    private Customer requireCustomer(String id) {
        return data.getCustomers().stream()
                .filter(customer -> customer.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Pelanggan tidak ditemukan."));
    }

    /** Mengubah model menjadi data siap tampil sehingga JSP tidak memegang objek model secara langsung. */
    private CustomerView toView(Customer customer) {
        StringBuilder initials = new StringBuilder();
        String[] words = customer.getName().split("(?U)\\s+", 3);
        for (int i = 0; i < Math.min(2, words.length); i++) {
            initials.appendCodePoint(words[i].codePointAt(0));
        }
        List<VehicleView> vehicles = customer.getVehicles().stream()
                .map(vehicle -> new VehicleView(vehicle.getPlateNumber(), vehicle.getDescription(),
                vehicle.getYear(), vehicle instanceof Motorcycle))
                .toList();
        return new CustomerView(customer.getId(), customer.getName(), customer.getPhone(), customer.getRole(),
                initials.toString().toUpperCase(Locale.ROOT), customer.isActive(), vehicles);
    }

    public record CustomerView(String id, String name, String phone, String role, String initials,
            boolean active, List<VehicleView> vehicles) {
    }

    public record VehicleView(String plateNumber, String description, int year, boolean motorcycle) {
    }

    public record Overview(int customerCount, long activeCount, int vehicleCount, long motorcycleCount,
            long carCount, List<CustomerView> recentCustomers) {
    }
}
