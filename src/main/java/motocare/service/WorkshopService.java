package motocare.service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import motocare.model.AppData;
import motocare.model.Customer;
import motocare.model.Invoice;
import motocare.model.Mechanic;
import motocare.model.OrderStatus;
import motocare.model.ServiceItem;
import motocare.model.ServiceOrder;
import motocare.model.Vehicle;

public class WorkshopService {
    static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("d MMM uuuu, HH:mm", Locale.forLanguageTag("id-ID"));
    private final AppData data;
    private int nextOrder;
    private int nextMechanic;

    public WorkshopService(AppData data) {
        this.data = data;
        this.nextOrder = IdSequence.next("ORD-", data.getOrders().stream().map(ServiceOrder::getOrderId).toList());
        this.nextMechanic = IdSequence.next("MEK-", data.getMechanics().stream().map(Mechanic::getId).toList());
    }

    public List<ServiceView> getCatalog() {
        synchronized (data) {
            return data.getServiceItems().stream().map(ServiceView::of).toList();
        }
    }

    public ServiceView getService(String code) {
        synchronized (data) {
            return ServiceView.of(findService(code));
        }
    }

    public void addService(String code, String name, String description, long price) {
        synchronized (data) {
            data.addServiceItem(new ServiceItem(code, name, description, price));
        }
    }

    public void editService(String code, String name, String description, long price) {
        synchronized (data) {
            ServiceItem item = findService(code);
            ServiceItem edited = new ServiceItem(item.getCode(), name, description, price);
            item.setName(edited.getName());
            item.setDescription(edited.getDescription());
            item.setPrice(edited.getPrice());
        }
    }

    public List<Mechanic> getMechanics() {
        synchronized (data) {
            return data.getMechanics();
        }
    }

    public String addMechanic(String name, String phone, String specialty) {
        synchronized (data) {
            String id = String.format(Locale.ROOT, "MEK-%04d", nextMechanic);
            data.addMechanic(new Mechanic(id, name, phone, specialty));
            nextMechanic++;
            return id;
        }
    }

    public List<VehicleChoice> getActiveVehicles() {
        synchronized (data) {
            return data.getCustomers().stream().filter(Customer::isActive)
                    .flatMap(customer -> customer.getVehicles().stream()
                    .map(vehicle -> new VehicleChoice(vehicle.getPlateNumber(), vehicle.getDescription(), customer.getName())))
                    .toList();
        }
    }

    public String createOrder(String plate, String complaint, List<String> codes) {
        synchronized (data) {
            String normalized = Vehicle.normalizePlateNumber(plate);
            Vehicle vehicle = data.getCustomers().stream().flatMap(customer -> customer.getVehicles().stream())
                    .filter(candidate -> candidate.getPlateNumber().equals(normalized)).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Pilih kendaraan yang terdaftar."));
            List<ServiceItem> items = codes.stream().map(this::getSelectedService).toList();
            String id = String.format(Locale.ROOT, "ORD-%04d", nextOrder);
            data.addOrder(new ServiceOrder(id, vehicle, complaint, items));
            nextOrder++;
            return id;
        }
    }

    public void addToOrder(String id, String serviceCode) {
        synchronized (data) {
            findOrder(id).addService(getSelectedService(serviceCode));
        }
    }

    public void assignMechanic(String id, String mechanicId) {
        synchronized (data) {
            ServiceOrder order = findOrder(id);
            Mechanic mechanic = data.getMechanics().stream()
                    .filter(item -> item.getId().equalsIgnoreCase(mechanicId)).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Pilih mekanik yang terdaftar."));
            order.assignMechanic(mechanic);
        }
    }

    public void changeStatus(String id, OrderStatus status) {
        synchronized (data) {
            findOrder(id).changeStatus(status);
        }
    }

    public OrderView getOrder(String id) {
        synchronized (data) {
            return orderView(findOrder(id));
        }
    }

    public OrderListing findOrders(String plate, OrderStatus status) {
        synchronized (data) {
            String normalized = Vehicle.normalizePlateNumber(plate);
            List<ServiceOrder> newestFirst = new ArrayList<>(data.getOrders());
            Collections.reverse(newestFirst);
            List<ServiceOrder> matches = newestFirst.stream()
                    .filter(item -> normalized.isEmpty() || item.getVehicle().getPlateNumber().equals(normalized))
                    .toList();
            List<OrderView> rows = matches.stream().filter(item -> status == null || item.getStatus() == status)
                    .map(this::orderView).toList();
            StatusCounts counts = new StatusCounts(count(matches, OrderStatus.MENUNGGU), count(matches, OrderStatus.DIPROSES),
                    count(matches, OrderStatus.SELESAI), count(matches, OrderStatus.DIBATALKAN));
            return new OrderListing(rows, counts);
        }
    }

    private long count(List<ServiceOrder> orders, OrderStatus status) {
        return orders.stream().filter(item -> item.getStatus() == status).count();
    }

    ServiceOrder findOrder(String id) {
        return data.getOrders().stream().filter(item -> item.getOrderId().equalsIgnoreCase(id)).findFirst()
                .orElseThrow(() -> new NoSuchElementException("Order servis tidak ditemukan."));
    }

    OrderView orderView(ServiceOrder order) {
        Vehicle vehicle = order.getVehicle();
        Mechanic mechanic = order.getMechanic();
        String invoiceId = data.getInvoices().stream().filter(invoice -> invoice.getOrder() == order)
                .map(Invoice::getInvoiceId).findFirst().orElse("");
        return new OrderView(order.getOrderId(), vehicle.getOwner().getId(), vehicle.getOwner().getName(),
                vehicle.getPlateNumber(), vehicle.getDescription(), order.getComplaint(), DATE_TIME.format(order.getCreatedAt()),
                order.getStatus(), mechanic == null ? "" : mechanic.getId(), mechanic == null ? "" : mechanic.getName(),
                mechanic == null ? "" : mechanic.getSpecialty(), order.getServices().stream().map(ServiceView::of).toList(), invoiceId);
    }

    private ServiceItem findService(String code) {
        String value = code == null ? "" : code.strip();
        return data.getServiceItems().stream().filter(item -> item.getCode().equalsIgnoreCase(value)).findFirst()
                .orElseThrow(() -> new NoSuchElementException("Layanan tidak ditemukan."));
    }

    private ServiceItem getSelectedService(String code) {
        try {
            return findService(code);
        } catch (NoSuchElementException exception) {
            throw new IllegalArgumentException("Pilih layanan yang terdaftar.", exception);
        }
    }

    public record ServiceView(String code, String name, String description, long price) {
        static ServiceView of(ServiceItem item) {
            return new ServiceView(item.getCode(), item.getName(), item.getDescription(), item.getPrice());
        }
    }

    public record VehicleChoice(String plate, String description, String owner) { }

    public record OrderView(String id, String customerId, String customerName, String plate, String vehicle,
            String complaint, String createdAt, OrderStatus status, String mechanicId, String mechanicName,
            String mechanicSpecialty, List<ServiceView> services, String invoiceId) { }

    public record StatusCounts(long waiting, long processing, long finished, long cancelled) { }

    public record OrderListing(List<OrderView> rows, StatusCounts counts) { }
}
