package motocare.service;

import java.time.format.DateTimeFormatter;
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

/** Pengelolaan katalog layanan, mekanik, dan order servis. */
public class WorkshopService {
    static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("d MMM uuuu, HH:mm", Locale.forLanguageTag("id-ID"));

    private final AppData data;
    private final HistoryService history;

    public WorkshopService(AppData data) {
        this.data = data;
        this.history = new HistoryService(data);
    }

    // ---------------------------------------------------------------- katalog layanan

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

    // ---------------------------------------------------------------- mekanik

    public List<Mechanic> getMechanics() {
        synchronized (data) {
            return data.getMechanics();
        }
    }

    public String addMechanic(String name, String phone, String specialty) {
        synchronized (data) {
            String id = IdSequence.next("MEK-", data.getMechanics().stream().map(Mechanic::getId).toList());
            data.addMechanic(new Mechanic(id, name, phone, specialty));
            return id;
        }
    }

    // ---------------------------------------------------------------- order servis

    /** Kendaraan milik pelanggan aktif, untuk pilihan di form order. */
    public List<VehicleChoice> getActiveVehicles() {
        synchronized (data) {
            return data.getCustomers().stream()
                    .filter(Customer::isActive)
                    .flatMap(customer -> customer.getVehicles().stream())
                    .map(vehicle -> new VehicleChoice(vehicle.getPlateNumber(), vehicle.getDescription(),
                            vehicle.getOwner().getName()))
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
            String id = IdSequence.next("ORD-", data.getOrders().stream().map(ServiceOrder::getOrderId).toList());
            data.addOrder(new ServiceOrder(id, vehicle, complaint, items));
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

    /** Daftar order untuk halaman order dan riwayat. Penelusuran dan hitungan status memakai HistoryService. */
    public OrderListing findOrders(String plate, OrderStatus status) {
        synchronized (data) {
            List<OrderView> rows = history.findOrdersByPlate(plate).stream()
                    .filter(item -> status == null || item.getStatus() == status)
                    .map(this::orderView).toList();
            StatusCounts counts = new StatusCounts(
                    history.countByStatus(plate, OrderStatus.MENUNGGU),
                    history.countByStatus(plate, OrderStatus.DIPROSES),
                    history.countByStatus(plate, OrderStatus.SELESAI),
                    history.countByStatus(plate, OrderStatus.DIBATALKAN));
            return new OrderListing(rows, counts);
        }
    }

    ServiceOrder findOrder(String id) {
        return data.getOrders().stream().filter(item -> item.getOrderId().equalsIgnoreCase(id)).findFirst()
                .orElseThrow(() -> new NoSuchElementException("Order servis tidak ditemukan."));
    }

    /** Mengubah model order menjadi data siap tampil. Teks kosong berarti mekanik atau invoice belum ada. */
    OrderView orderView(ServiceOrder order) {
        Vehicle vehicle = order.getVehicle();
        Customer owner = vehicle.getOwner();
        Mechanic mechanic = order.getMechanic();
        String invoiceId = data.getInvoices().stream().filter(invoice -> invoice.getOrder() == order)
                .map(Invoice::getInvoiceId).findFirst().orElse("");
        return new OrderView(
                order.getOrderId(),
                owner.getId(),
                owner.getName(),
                vehicle.getPlateNumber(),
                vehicle.getDescription(),
                order.getComplaint(),
                DATE_TIME.format(order.getCreatedAt()),
                order.getStatus(),
                mechanic == null ? "" : mechanic.getId(),
                mechanic == null ? "" : mechanic.getName(),
                mechanic == null ? "" : mechanic.getSpecialty(),
                order.getServices().stream().map(ServiceView::of).toList(),
                invoiceId);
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

    // ---------------------------------------------------------------- data untuk halaman JSP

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
