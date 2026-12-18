package motocare.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import motocare.model.AppData;
import motocare.model.Invoice;
import motocare.model.OrderStatus;
import motocare.model.ServiceOrder;
import motocare.service.WorkshopService.OrderView;

public class BillingService {
    private final AppData data;
    private final WorkshopService workshop;
    private int nextInvoice;

    public BillingService(AppData data, WorkshopService workshop) {
        this.data = data;
        this.workshop = workshop;
        this.nextInvoice = IdSequence.next("INV-", data.getInvoices().stream().map(Invoice::getInvoiceId).toList());
    }

    public Estimate estimate(String orderId, DiscountPolicy policy) {
        synchronized (data) {
            ServiceOrder order = workshop.findOrder(orderId);
            long subtotal = order.calculateSubtotal();
            long discount = policy.calculateDiscount(subtotal);
            return new Estimate(workshop.orderView(order), subtotal, discount, subtotal - discount);
        }
    }

    public String issueInvoice(String orderId, DiscountPolicy policy) {
        synchronized (data) {
            ServiceOrder order = workshop.findOrder(orderId);
            if (order.getStatus() != OrderStatus.SELESAI) {
                throw new IllegalArgumentException("Invoice hanya dapat diterbitkan untuk order selesai.");
            }
            if (data.getInvoices().stream().anyMatch(item -> item.getOrder() == order)) {
                throw new IllegalArgumentException("Invoice untuk order ini sudah diterbitkan.");
            }
            String id = String.format(Locale.ROOT, "INV-%04d", nextInvoice);
            data.addInvoice(new Invoice(id, order, policy.calculateDiscount(order.calculateSubtotal())));
            nextInvoice++;
            return id;
        }
    }

    public InvoiceView getInvoice(String id) {
        synchronized (data) {
            return data.getInvoices().stream().filter(item -> item.getInvoiceId().equalsIgnoreCase(id))
                    .findFirst().map(this::invoiceView)
                    .orElseThrow(() -> new NoSuchElementException("Invoice tidak ditemukan."));
        }
    }

    public List<InvoiceView> getInvoices() {
        synchronized (data) {
            List<Invoice> newestFirst = new ArrayList<>(data.getInvoices());
            Collections.reverse(newestFirst);
            return newestFirst.stream().map(this::invoiceView).toList();
        }
    }

    private InvoiceView invoiceView(Invoice invoice) {
        return new InvoiceView(invoice.getInvoiceId(), invoice.getOrder().getOrderId(), invoice.getCustomerName(),
                invoice.getPlateNumber(), WorkshopService.DATE_TIME.format(invoice.getCreatedAt()), invoice.getServiceLines(),
                invoice.getSubtotal(), invoice.getDiscount(), invoice.getTotal());
    }

    public record Estimate(OrderView order, long subtotal, long discount, long total) { }

    public record InvoiceView(String id, String orderId, String customerName, String plate, String createdAt,
            List<Invoice.Line> services, long subtotal, long discount, long total) { }
}
