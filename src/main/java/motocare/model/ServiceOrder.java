package motocare.model;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/** Order servis satu kendaraan: keluhan, layanan yang dipilih, mekanik, dan status pengerjaan. */
public class ServiceOrder {
    private final String orderId;
    private final Vehicle vehicle;
    private final String complaint;
    private final List<ServiceItem> services = new ArrayList<>();
    private final LocalDateTime createdAt;
    private Mechanic mechanic;
    private OrderStatus status = OrderStatus.MENUNGGU;

    public ServiceOrder(String orderId, Vehicle vehicle, String complaint, List<ServiceItem> services) {
        this(orderId, vehicle, complaint, services, LocalDateTime.now(ZoneId.of("Asia/Jakarta")));
    }

    private ServiceOrder(String orderId, Vehicle vehicle, String complaint, List<ServiceItem> services,
            LocalDateTime createdAt) {
        if (orderId == null || orderId.isBlank() || vehicle == null || createdAt == null) {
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
        this.createdAt = createdAt;
        services.forEach(this::addService);
    }

    /**
     * Membentuk kembali order yang sudah tersimpan di database, lengkap dengan mekanik, status, dan waktu
     * pembuatannya. Transisi status tidak diulang karena status tersebut sudah sah ketika disimpan.
     */
    public static ServiceOrder restore(String orderId, Vehicle vehicle, String complaint, List<ServiceItem> services,
            Mechanic mechanic, OrderStatus status, LocalDateTime createdAt) {
        if (status == null) {
            throw new IllegalArgumentException("Status order wajib tersedia.");
        }
        if (status != OrderStatus.MENUNGGU && status != OrderStatus.DIBATALKAN && mechanic == null) {
            throw new IllegalArgumentException("Order yang sudah diproses wajib memiliki mekanik.");
        }
        ServiceOrder order = new ServiceOrder(orderId, vehicle, complaint, services, createdAt);
        order.mechanic = mechanic;
        order.status = status;
        return order;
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

    /** Memindahkan status: Menunggu ke Diproses atau Dibatalkan, lalu Diproses ke Selesai. */
    public void changeStatus(OrderStatus next) {
        if (status.isFinalStatus()) {
            throw new IllegalArgumentException(
                    "Order berstatus " + status.getDeskripsi() + " tidak dapat diubah lagi.");
        }
        boolean allowed = switch (status) {
            case MENUNGGU -> next == OrderStatus.DIPROSES || next == OrderStatus.DIBATALKAN;
            case DIPROSES -> next == OrderStatus.SELESAI;
            case SELESAI, DIBATALKAN -> false;
        };
        if (!allowed) {
            throw new IllegalArgumentException("Perubahan status tersebut tidak tersedia untuk order ini.");
        }
        if (next == OrderStatus.DIPROSES && mechanic == null) {
            throw new IllegalArgumentException("Tetapkan mekanik sebelum memulai pengerjaan.");
        }
        status = next;
    }

    /** Jumlah tarif semua layanan dalam order, sebelum diskon. */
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

    private void requireWaiting() {
        if (status != OrderStatus.MENUNGGU) {
            throw new IllegalArgumentException("Layanan dan mekanik hanya dapat diubah saat order menunggu.");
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
