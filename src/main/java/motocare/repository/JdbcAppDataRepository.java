package motocare.repository;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import motocare.config.DatabaseConnection;
import motocare.model.AppData;
import motocare.model.Car;
import motocare.model.Customer;
import motocare.model.Invoice;
import motocare.model.Mechanic;
import motocare.model.Motorcycle;
import motocare.model.OrderStatus;
import motocare.model.ServiceItem;
import motocare.model.ServiceOrder;
import motocare.model.Vehicle;

/**
 * Menyimpan dan memuat {@link AppData} ke tabel MySQL yang dibuat oleh {@code database/setup.sql}.
 *
 * <p>{@link #save(AppData)} menulis seluruh data dengan {@code INSERT ... ON DUPLICATE KEY UPDATE} dalam satu
 * transaksi. Aplikasi tidak menghapus data (pelanggan hanya dinonaktifkan), sehingga baris lama cukup diperbarui.
 */
public class JdbcAppDataRepository implements AppDataRepository {
    private static final String MOTOR = "MOTOR";
    private static final String MOBIL = "MOBIL";

    @Override
    public void save(AppData data) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                saveCustomers(connection, data.getCustomers());
                saveVehicles(connection, data.getCustomers());
                saveMechanics(connection, data.getMechanics());
                saveServiceItems(connection, data.getServiceItems());
                saveOrders(connection, data.getOrders());
                saveInvoices(connection, data.getInvoices());
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        } catch (SQLException | IOException | IllegalStateException exception) {
            throw new DataAccessException("Gagal menyimpan data ke database: " + exception.getMessage(), exception);
        }
    }

    @Override
    public AppData load() {
        try (Connection connection = DatabaseConnection.getConnection()) {
            AppData data = new AppData();
            Map<String, Customer> customers = new HashMap<>();
            Set<Customer> inactive = new LinkedHashSet<>();
            loadCustomers(connection, data, customers, inactive);
            Map<String, Vehicle> vehicles = loadVehicles(connection, data, customers);
            Map<String, Mechanic> mechanics = loadMechanics(connection, data);
            Map<String, ServiceItem> serviceItems = loadServiceItems(connection, data);
            Map<String, ServiceOrder> orders = loadOrders(connection, data, vehicles, mechanics, serviceItems);
            loadInvoices(connection, data, orders);
            // Dinonaktifkan paling akhir karena kendaraan dan order hanya bisa didaftarkan untuk pelanggan aktif.
            inactive.forEach(Customer::deactivate);
            return data;
        } catch (SQLException | IOException exception) {
            throw new DataAccessException("Gagal memuat data dari database: " + exception.getMessage(), exception);
        } catch (IllegalArgumentException exception) {
            throw new DataAccessException("Data di database tidak valid: " + exception.getMessage(), exception);
        }
    }

    // ---------------------------------------------------------------- save

    private void saveCustomers(Connection connection, List<Customer> customers) throws SQLException {
        String sql = "INSERT INTO customers (id, name, phone, active) VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE name = VALUES(name), phone = VALUES(phone), active = VALUES(active)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (Customer customer : customers) {
                statement.setString(1, customer.getId());
                statement.setString(2, customer.getName());
                statement.setString(3, customer.getPhone());
                statement.setBoolean(4, customer.isActive());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void saveVehicles(Connection connection, List<Customer> customers) throws SQLException {
        String sql = "INSERT INTO vehicles (plate_number, customer_id, type, brand, model, year, engine_capacity, "
                + "seat_count, sort_order) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE sort_order = VALUES(sort_order)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int order = 0;
            for (Customer customer : customers) {
                for (Vehicle vehicle : customer.getVehicles()) {
                    statement.setString(1, vehicle.getPlateNumber());
                    statement.setString(2, customer.getId());
                    statement.setString(4, vehicle.getBrand());
                    statement.setString(5, vehicle.getModel());
                    statement.setInt(6, vehicle.getYear());
                    if (vehicle instanceof Motorcycle motorcycle) {
                        statement.setString(3, MOTOR);
                        statement.setInt(7, motorcycle.getEngineCapacity());
                        statement.setNull(8, Types.INTEGER);
                    } else if (vehicle instanceof Car car) {
                        statement.setString(3, MOBIL);
                        statement.setNull(7, Types.INTEGER);
                        statement.setInt(8, car.getSeatCount());
                    } else {
                        throw new IllegalStateException(
                                "Jenis kendaraan belum didukung: " + vehicle.getClass().getName());
                    }
                    statement.setInt(9, order++);
                    statement.addBatch();
                }
            }
            statement.executeBatch();
        }
    }

    private void saveMechanics(Connection connection, List<Mechanic> mechanics) throws SQLException {
        String sql = "INSERT INTO mechanics (id, name, phone, specialty) VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE name = VALUES(name), phone = VALUES(phone), specialty = VALUES(specialty)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (Mechanic mechanic : mechanics) {
                statement.setString(1, mechanic.getId());
                statement.setString(2, mechanic.getName());
                statement.setString(3, mechanic.getPhone());
                statement.setString(4, mechanic.getSpecialty());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void saveServiceItems(Connection connection, List<ServiceItem> items) throws SQLException {
        String sql = "INSERT INTO service_items (code, name, description, price, sort_order) VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE name = VALUES(name), description = VALUES(description), "
                + "price = VALUES(price), sort_order = VALUES(sort_order)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int order = 0;
            for (ServiceItem item : items) {
                statement.setString(1, item.getCode());
                statement.setString(2, item.getName());
                statement.setString(3, item.getDescription());
                statement.setLong(4, item.getPrice());
                statement.setInt(5, order++);
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void saveOrders(Connection connection, List<ServiceOrder> orders) throws SQLException {
        String orderSql = "INSERT INTO service_orders "
                + "(order_id, plate_number, mechanic_id, complaint, status, created_at) VALUES (?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE mechanic_id = VALUES(mechanic_id), status = VALUES(status)";
        String lineSql = "INSERT INTO order_services (order_id, service_code, sort_order) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE sort_order = VALUES(sort_order)";
        try (PreparedStatement orderStatement = connection.prepareStatement(orderSql);
                PreparedStatement lineStatement = connection.prepareStatement(lineSql)) {
            for (ServiceOrder order : orders) {
                orderStatement.setString(1, order.getOrderId());
                orderStatement.setString(2, order.getVehicle().getPlateNumber());
                orderStatement.setString(3, order.getMechanic() == null ? null : order.getMechanic().getId());
                orderStatement.setString(4, order.getComplaint());
                orderStatement.setString(5, order.getStatus().name());
                orderStatement.setObject(6, order.getCreatedAt());
                orderStatement.addBatch();

                int position = 0;
                for (ServiceItem item : order.getServices()) {
                    lineStatement.setString(1, order.getOrderId());
                    lineStatement.setString(2, item.getCode());
                    lineStatement.setInt(3, position++);
                    lineStatement.addBatch();
                }
            }
            orderStatement.executeBatch();
            lineStatement.executeBatch();
        }
    }

    private void saveInvoices(Connection connection, List<Invoice> invoices) throws SQLException {
        // Invoice tidak pernah berubah setelah terbit, sehingga baris yang sudah ada dibiarkan apa adanya.
        String invoiceSql = "INSERT INTO invoices (invoice_id, order_id, customer_name, plate_number, subtotal, "
                + "discount, total, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE invoice_id = invoice_id";
        String lineSql = "INSERT INTO invoice_lines (invoice_id, line_no, service_code, service_name, price) "
                + "VALUES (?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE invoice_id = invoice_id";
        try (PreparedStatement invoiceStatement = connection.prepareStatement(invoiceSql);
                PreparedStatement lineStatement = connection.prepareStatement(lineSql)) {
            for (Invoice invoice : invoices) {
                invoiceStatement.setString(1, invoice.getInvoiceId());
                invoiceStatement.setString(2, invoice.getOrder().getOrderId());
                invoiceStatement.setString(3, invoice.getCustomerName());
                invoiceStatement.setString(4, invoice.getPlateNumber());
                invoiceStatement.setLong(5, invoice.getSubtotal());
                invoiceStatement.setLong(6, invoice.getDiscount());
                invoiceStatement.setLong(7, invoice.getTotal());
                invoiceStatement.setObject(8, invoice.getCreatedAt());
                invoiceStatement.addBatch();

                int lineNo = 1;
                for (Invoice.Line line : invoice.getServiceLines()) {
                    lineStatement.setString(1, invoice.getInvoiceId());
                    lineStatement.setInt(2, lineNo++);
                    lineStatement.setString(3, line.code());
                    lineStatement.setString(4, line.name());
                    lineStatement.setLong(5, line.price());
                    lineStatement.addBatch();
                }
            }
            invoiceStatement.executeBatch();
            lineStatement.executeBatch();
        }
    }

    // ---------------------------------------------------------------- load

    private void loadCustomers(Connection connection, AppData data, Map<String, Customer> customers,
            Set<Customer> inactive) throws SQLException {
        String sql = "SELECT id, name, phone, active FROM customers ORDER BY id";
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                Customer customer = new Customer(rows.getString("id"), rows.getString("name"), rows.getString("phone"));
                data.addCustomer(customer);
                customers.put(customer.getId(), customer);
                if (!rows.getBoolean("active")) {
                    inactive.add(customer);
                }
            }
        }
    }

    private Map<String, Vehicle> loadVehicles(Connection connection, AppData data, Map<String, Customer> customers)
            throws SQLException {
        String sql = "SELECT plate_number, customer_id, type, brand, model, year, engine_capacity, seat_count "
                + "FROM vehicles ORDER BY sort_order, plate_number";
        Map<String, Vehicle> vehicles = new HashMap<>();
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                Customer owner = require(customers, rows.getString("customer_id"), "Pelanggan");
                String plate = rows.getString("plate_number");
                String brand = rows.getString("brand");
                String model = rows.getString("model");
                int year = rows.getInt("year");
                Vehicle vehicle = switch (rows.getString("type")) {
                    case MOTOR -> new Motorcycle(plate, brand, model, year, owner, rows.getInt("engine_capacity"));
                    case MOBIL -> new Car(plate, brand, model, year, owner, rows.getInt("seat_count"));
                    default -> throw new IllegalArgumentException("Jenis kendaraan " + plate + " tidak dikenal.");
                };
                data.registerVehicle(owner, vehicle);
                vehicles.put(vehicle.getPlateNumber(), vehicle);
            }
        }
        return vehicles;
    }

    private Map<String, Mechanic> loadMechanics(Connection connection, AppData data) throws SQLException {
        String sql = "SELECT id, name, phone, specialty FROM mechanics ORDER BY id";
        Map<String, Mechanic> mechanics = new HashMap<>();
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                Mechanic mechanic = new Mechanic(rows.getString("id"), rows.getString("name"),
                        rows.getString("phone"), rows.getString("specialty"));
                data.addMechanic(mechanic);
                mechanics.put(mechanic.getId(), mechanic);
            }
        }
        return mechanics;
    }

    private Map<String, ServiceItem> loadServiceItems(Connection connection, AppData data) throws SQLException {
        String sql = "SELECT code, name, description, price FROM service_items ORDER BY sort_order, code";
        Map<String, ServiceItem> items = new HashMap<>();
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                ServiceItem item = new ServiceItem(rows.getString("code"), rows.getString("name"),
                        rows.getString("description"), rows.getLong("price"));
                data.addServiceItem(item);
                items.put(item.getCode(), item);
            }
        }
        return items;
    }

    private Map<String, ServiceOrder> loadOrders(Connection connection, AppData data, Map<String, Vehicle> vehicles,
            Map<String, Mechanic> mechanics, Map<String, ServiceItem> serviceItems) throws SQLException {
        Map<String, List<ServiceItem>> servicesByOrder = new HashMap<>();
        String lineSql = "SELECT order_id, service_code FROM order_services ORDER BY order_id, sort_order";
        try (PreparedStatement statement = connection.prepareStatement(lineSql);
                ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                servicesByOrder.computeIfAbsent(rows.getString("order_id"), key -> new ArrayList<>())
                        .add(require(serviceItems, rows.getString("service_code"), "Layanan"));
            }
        }

        String sql = "SELECT order_id, plate_number, mechanic_id, complaint, status, created_at "
                + "FROM service_orders ORDER BY order_id";
        Map<String, ServiceOrder> orders = new HashMap<>();
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                String id = rows.getString("order_id");
                String mechanicId = rows.getString("mechanic_id");
                ServiceOrder order = ServiceOrder.restore(id,
                        require(vehicles, rows.getString("plate_number"), "Kendaraan"),
                        rows.getString("complaint"),
                        servicesByOrder.getOrDefault(id, List.of()),
                        mechanicId == null ? null : require(mechanics, mechanicId, "Mekanik"),
                        OrderStatus.valueOf(rows.getString("status")),
                        rows.getObject("created_at", LocalDateTime.class));
                data.addOrder(order);
                orders.put(order.getOrderId(), order);
            }
        }
        return orders;
    }

    private void loadInvoices(Connection connection, AppData data, Map<String, ServiceOrder> orders)
            throws SQLException {
        Map<String, List<Invoice.Line>> linesByInvoice = new HashMap<>();
        String lineSql = "SELECT invoice_id, service_code, service_name, price FROM invoice_lines "
                + "ORDER BY invoice_id, line_no";
        try (PreparedStatement statement = connection.prepareStatement(lineSql);
                ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                linesByInvoice.computeIfAbsent(rows.getString("invoice_id"), key -> new ArrayList<>())
                        .add(new Invoice.Line(rows.getString("service_code"), rows.getString("service_name"),
                                rows.getLong("price")));
            }
        }

        String sql = "SELECT invoice_id, order_id, customer_name, plate_number, subtotal, discount, created_at "
                + "FROM invoices ORDER BY invoice_id";
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                String id = rows.getString("invoice_id");
                data.addInvoice(Invoice.restore(id,
                        require(orders, rows.getString("order_id"), "Order"),
                        rows.getString("customer_name"),
                        rows.getString("plate_number"),
                        linesByInvoice.getOrDefault(id, List.of()),
                        rows.getLong("subtotal"),
                        rows.getLong("discount"),
                        rows.getObject("created_at", LocalDateTime.class)));
            }
        }
    }

    private static <T> T require(Map<String, T> values, String key, String label) {
        T value = values.get(key);
        if (value == null) {
            throw new IllegalArgumentException(label + " " + key + " tidak ditemukan.");
        }
        return value;
    }
}
