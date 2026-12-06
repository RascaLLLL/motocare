package motocare.model;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class ServiceOrder {
    private final String orderId;
    private final Vehicle vehicle;
    private Mechanic mechanic;
    private final List<ServiceItem> services = new ArrayList<>();
    private final String complaint;
    private OrderStatus status = OrderStatus.MENUNGGU;
    private final LocalDateTime createdAt = LocalDateTime.now(ZoneId.of("Asia/Jakarta"));

    public ServiceOrder(String orderId, Vehicle vehicle, String complaint, List<ServiceItem> services) {
        if (orderId == null || orderId.isBlank() || vehicle == null) {
            throw new IllegalArgumentException("ID order dan kendaraan wajib tersedia.");
        }
        if (!vehicle.getOwner().isActive()) {
            throw new IllegalArgumentException("Order baru hanya tersedia untuk kendaraan pelanggan aktif.");
        }
        if (complaint == null || complaint.isBlank()) {
            throw new IllegalArgumentException("Keluhan pelanggan wajib diisi.");
        }
        if (services == null || services.isEmpty()) {
            throw new IllegalArgumentException("Pilih minimal satu layanan.");
        }
        this.orderId = orderId.strip();
        this.vehicle = vehicle;
        this.complaint = complaint.strip();
        services.forEach(this::addService);
    }

    public void addService(ServiceItem item) {
        requireWaiting();
        if (item == null) {
            throw new IllegalArgumentException("Pilih layanan yang terdaftar.");
        }
        if (services.stream().anyMatch(existing -> existing.getCode().equals(item.getCode()))) {
            throw new IllegalArgumentException("Layanan tersebut sudah ada di order ini.");
        }
        services.add(item);
    }

    public void assignMechanic(Mechanic mechanic) {
        requireWaiting();
        if (mechanic == null) {
            throw new IllegalArgumentException("Pilih mekanik yang terdaftar.");
        }
        this.mechanic = mechanic;
    }

    public void changeStatus(OrderStatus next) {
        if (status == OrderStatus.MENUNGGU && next == OrderStatus.DIPROSES && mechanic == null) {
            throw new IllegalArgumentException("Tetapkan mekanik sebelum memulai pengerjaan.");
        }
        boolean allowed = switch (status) {
            case MENUNGGU -> next == OrderStatus.DIPROSES || next == OrderStatus.DIBATALKAN;
            case DIPROSES -> next == OrderStatus.SELESAI;
            case SELESAI, DIBATALKAN -> false;
        };
        if (!allowed) {
            throw new IllegalArgumentException("Perubahan status tersebut tidak tersedia untuk order ini.");
        }
        status = next;
    }

    private void requireWaiting() {
        if (status != OrderStatus.MENUNGGU) {
            throw new IllegalArgumentException("Layanan dan mekanik hanya dapat diubah saat order menunggu.");
        }
    }

    public long calculateSubtotal() {
        try {
            long total = 0;
            for (ServiceItem item : services) {
                total = Math.addExact(total, item.getPrice());
            }
            return total;
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Subtotal melampaui batas nominal yang didukung.", exception);
        }
    }

    public String getOrderId() { return orderId; }
    public Vehicle getVehicle() { return vehicle; }
    public Mechanic getMechanic() { return mechanic; }
    public String getComplaint() { return complaint; }
    public OrderStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<ServiceItem> getServices() { return List.copyOf(services); }
}
