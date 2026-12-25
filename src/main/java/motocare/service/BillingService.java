package motocare.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import motocare.model.AppData;
import motocare.model.Invoice;
import motocare.model.OrderStatus;
import motocare.model.ServiceOrder;
import motocare.service.WorkshopService.OrderView;

/**
 * Menghitung biaya order dan menerbitkan invoice memakai satu {@link DiscountPolicy}.
 *
 * <p>Objek ini tidak diubah setelah dibuat. Untuk kebijakan diskon lain gunakan
 * {@link #withDiscountPolicy(DiscountPolicy)}, sehingga aman dipakai bersama oleh banyak permintaan web.
 */
public class BillingService {
    private final DiscountPolicy discountPolicy;
    private final AppData data;
    private final WorkshopService workshop;

    public BillingService(AppData data, WorkshopService workshop) {
        this(data, workshop, new NoDiscountPolicy());
    }

    public BillingService(AppData data, WorkshopService workshop, DiscountPolicy discountPolicy) {
        if (data == null || workshop == null || discountPolicy == null) {
            throw new IllegalArgumentException("Data, layanan bengkel, dan kebijakan diskon wajib tersedia.");
        }
        this.data = data;
        this.workshop = workshop;
        this.discountPolicy = discountPolicy;
    }

    /** Membuat BillingService yang memakai data yang sama dengan kebijakan diskon berbeda. */
    public BillingService withDiscountPolicy(DiscountPolicy policy) {
        return new BillingService(data, workshop, policy);
    }

    public DiscountPolicy getDiscountPolicy() {
        return discountPolicy;
    }

    /** Total yang harus dibayar: subtotal layanan dikurangi diskon dari kebijakan yang dipakai. */
    public long estimateTotal(ServiceOrder order) {
        long subtotal = order.calculateSubtotal();
        return subtotal - discountPolicy.calculateDiscount(subtotal);
    }

    /** Menerbitkan invoice untuk order selesai dan mendaftarkannya ke {@link AppData}. */
    public Invoice createInvoice(String invoiceId, ServiceOrder order) {
        synchronized (data) {
            if (order.getStatus() != OrderStatus.SELESAI) {
                throw new IllegalArgumentException("Invoice hanya dapat diterbitkan untuk order selesai.");
            }
            if (data.getInvoices().stream().anyMatch(item -> item.getOrder() == order)) {
                throw new IllegalArgumentException("Invoice untuk order ini sudah diterbitkan.");
            }
            long discount = discountPolicy.calculateDiscount(order.calculateSubtotal());
            Invoice invoice = new Invoice(invoiceId, order, discount);
            data.addInvoice(invoice);
            return invoice;
        }
    }

    /** Estimasi biaya untuk ditampilkan di halaman estimasi. */
    public Estimate estimate(String orderId) {
        synchronized (data) {
            ServiceOrder order = workshop.findOrder(orderId);
            long subtotal = order.calculateSubtotal();
            long total = estimateTotal(order);
            return new Estimate(workshop.orderView(order), subtotal, subtotal - total, total);
        }
    }

    /** Menerbitkan invoice dengan nomor berikutnya, misalnya INV-0002 setelah INV-0001. */
    public Invoice issueInvoice(String orderId) {
        synchronized (data) {
            ServiceOrder order = workshop.findOrder(orderId);
            String id = IdSequence.next("INV-", data.getInvoices().stream().map(Invoice::getInvoiceId).toList());
            return createInvoice(id, order);
        }
    }

    public InvoiceView getInvoice(String id) {
        synchronized (data) {
            return data.getInvoices().stream().filter(item -> item.getInvoiceId().equalsIgnoreCase(id))
                    .findFirst().map(this::invoiceView)
                    .orElseThrow(() -> new NoSuchElementException("Invoice tidak ditemukan."));
        }
    }

    /** Semua invoice, dari yang terbaru. */
    public List<InvoiceView> getInvoices() {
        synchronized (data) {
            List<Invoice> newestFirst = new ArrayList<>(data.getInvoices());
            Collections.reverse(newestFirst);
            return newestFirst.stream().map(this::invoiceView).toList();
        }
    }

    private InvoiceView invoiceView(Invoice invoice) {
        return new InvoiceView(
                invoice.getInvoiceId(),
                invoice.getOrder().getOrderId(),
                invoice.getCustomerName(),
                invoice.getPlateNumber(),
                WorkshopService.DATE_TIME.format(invoice.getCreatedAt()),
                invoice.getServiceLines(),
                invoice.getSubtotal(),
                invoice.getDiscount(),
                invoice.getTotal());
    }

    public record Estimate(OrderView order, long subtotal, long discount, long total) { }

    public record InvoiceView(String id, String orderId, String customerName, String plate, String createdAt,
            List<Invoice.Line> services, long subtotal, long discount, long total) { }
}
