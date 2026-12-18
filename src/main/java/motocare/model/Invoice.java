package motocare.model;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

public class Invoice {
    private final String invoiceId;
    private final ServiceOrder order;
    private final String customerName;
    private final String plateNumber;
    private final List<Line> serviceLines;
    private final long subtotal;
    private final long discount;
    private final long total;
    private final LocalDateTime createdAt;

    public Invoice(String invoiceId, ServiceOrder order, long discount) {
        this(invoiceId, order,
                order == null ? null : order.getVehicle().getOwner().getName(),
                order == null ? null : order.getVehicle().getPlateNumber(),
                order == null ? null : order.getServices().stream()
                        .map(item -> new Line(item.getCode(), item.getName(), item.getPrice())).toList(),
                order == null ? 0 : order.calculateSubtotal(), discount,
                LocalDateTime.now(ZoneId.of("Asia/Jakarta")));
    }

    private Invoice(String invoiceId, ServiceOrder order, String customerName, String plateNumber,
            List<Line> serviceLines, long subtotal, long discount, LocalDateTime createdAt) {
        if (invoiceId == null || invoiceId.isBlank() || order == null || order.getStatus() != OrderStatus.SELESAI) {
            throw new IllegalArgumentException("Invoice hanya dapat diterbitkan untuk order selesai.");
        }
        if (discount < 0 || discount > subtotal) {
            throw new IllegalArgumentException("Nominal diskon berada di luar subtotal order.");
        }
        if (customerName == null || plateNumber == null || serviceLines == null || serviceLines.isEmpty()
                || createdAt == null) {
            throw new IllegalArgumentException("Rincian invoice tidak lengkap.");
        }
        this.invoiceId = invoiceId.strip();
        this.order = order;
        this.customerName = customerName;
        this.plateNumber = plateNumber;
        this.serviceLines = List.copyOf(serviceLines);
        this.subtotal = subtotal;
        this.discount = discount;
        this.total = subtotal - discount;
        this.createdAt = createdAt;
    }

    /**
     * Membentuk kembali invoice dari database. Nama pelanggan, plat, rincian layanan, dan nominal memakai
     * salinan saat invoice diterbitkan, bukan data katalog atau pelanggan terbaru.
     */
    public static Invoice restore(String invoiceId, ServiceOrder order, String customerName, String plateNumber,
            List<Line> serviceLines, long subtotal, long discount, LocalDateTime createdAt) {
        long lineTotal = serviceLines == null ? -1 : serviceLines.stream().mapToLong(Line::price).sum();
        if (lineTotal != subtotal) {
            throw new IllegalArgumentException("Subtotal invoice " + invoiceId + " tidak sesuai dengan rinciannya.");
        }
        return new Invoice(invoiceId, order, customerName, plateNumber, serviceLines, subtotal, discount, createdAt);
    }

    public String getInvoiceId() { return invoiceId; }
    public ServiceOrder getOrder() { return order; }
    public String getCustomerName() { return customerName; }
    public String getPlateNumber() { return plateNumber; }
    public List<Line> getServiceLines() { return serviceLines; }
    public long getSubtotal() { return subtotal; }
    public long getDiscount() { return discount; }
    public long getTotal() { return total; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public record Line(String code, String name, long price) {
    }
}
