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
    private final LocalDateTime createdAt = LocalDateTime.now(ZoneId.of("Asia/Jakarta"));

    public Invoice(String invoiceId, ServiceOrder order, long discount) {
        if (invoiceId == null || invoiceId.isBlank() || order == null || order.getStatus() != OrderStatus.SELESAI) {
            throw new IllegalArgumentException("Invoice hanya dapat diterbitkan untuk order selesai.");
        }
        long amount = order.calculateSubtotal();
        if (discount < 0 || discount > amount) {
            throw new IllegalArgumentException("Nominal diskon berada di luar subtotal order.");
        }
        this.invoiceId = invoiceId.strip();
        this.order = order;
        this.customerName = order.getVehicle().getOwner().getName();
        this.plateNumber = order.getVehicle().getPlateNumber();
        this.serviceLines = order.getServices().stream()
                .map(item -> new Line(item.getCode(), item.getName(), item.getPrice())).toList();
        this.subtotal = amount;
        this.discount = discount;
        this.total = amount - discount;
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
