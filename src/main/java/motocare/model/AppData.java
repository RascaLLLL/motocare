package motocare.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Menampung seluruh data bengkel di memori dan menjaga keterhubungan objek yang terdaftar.
 *
 * <p>Semua penambahan data lewat class ini agar ID, nomor polisi, dan relasi antarobjek selalu diperiksa.
 * Getter mengembalikan salinan sehingga koleksi tidak dapat diubah dari luar.
 */
public class AppData {
    private final List<Customer> customers = new ArrayList<>();
    private final List<Mechanic> mechanics = new ArrayList<>();
    private final List<ServiceItem> serviceItems = new ArrayList<>();
    private final List<ServiceOrder> orders = new ArrayList<>();
    private final List<Invoice> invoices = new ArrayList<>();

    // ---------------------------------------------------------------- pelanggan dan kendaraan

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

    // ---------------------------------------------------------------- mekanik dan katalog layanan

    public void addMechanic(Mechanic mechanic) {
        if (mechanic == null) {
            throw new IllegalArgumentException("Data mekanik wajib tersedia.");
        }
        if (mechanics.stream().anyMatch(item -> item.getId().equalsIgnoreCase(mechanic.getId()))) {
            throw new IllegalArgumentException("ID mekanik sudah terdaftar.");
        }
        mechanics.add(mechanic);
    }

    public void addServiceItem(ServiceItem service) {
        if (service == null) {
            throw new IllegalArgumentException("Data layanan wajib tersedia.");
        }
        if (serviceItems.stream().anyMatch(item -> item.getCode().equals(service.getCode()))) {
            throw new IllegalArgumentException("Kode layanan sudah terdaftar.");
        }
        serviceItems.add(service);
    }

    // ---------------------------------------------------------------- order dan invoice

    public void addOrder(ServiceOrder order) {
        if (order == null) {
            throw new IllegalArgumentException("Data order wajib tersedia.");
        }
        Vehicle vehicle = order.getVehicle();
        Customer owner = vehicle.getOwner();
        if (!customers.contains(owner) || !owner.getVehicles().contains(vehicle)) {
            throw new IllegalArgumentException("Kendaraan order belum terdaftar.");
        }
        if (!owner.isActive() || !serviceItems.containsAll(order.getServices())) {
            throw new IllegalArgumentException("Order membutuhkan pelanggan aktif dan layanan terdaftar.");
        }
        if (orders.stream().anyMatch(item -> item.getOrderId().equalsIgnoreCase(order.getOrderId()))) {
            throw new IllegalArgumentException("ID order sudah terdaftar.");
        }
        orders.add(order);
    }

    public void addInvoice(Invoice invoice) {
        if (invoice == null) {
            throw new IllegalArgumentException("Data invoice wajib tersedia.");
        }
        if (!orders.contains(invoice.getOrder())) {
            throw new IllegalArgumentException("Order belum terdaftar.");
        }
        if (invoices.stream().anyMatch(item -> item.getOrder() == invoice.getOrder())) {
            throw new IllegalArgumentException("Invoice untuk order ini sudah diterbitkan.");
        }
        if (invoices.stream().anyMatch(item -> item.getInvoiceId().equalsIgnoreCase(invoice.getInvoiceId()))) {
            throw new IllegalArgumentException("Nomor invoice sudah terdaftar.");
        }
        invoices.add(invoice);
    }

    // ---------------------------------------------------------------- getter

    public List<Customer> getCustomers() { return List.copyOf(customers); }
    public List<Mechanic> getMechanics() { return List.copyOf(mechanics); }
    public List<ServiceItem> getServiceItems() { return List.copyOf(serviceItems); }
    public List<ServiceOrder> getOrders() { return List.copyOf(orders); }
    public List<Invoice> getInvoices() { return List.copyOf(invoices); }
}
