package motocare.config;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import motocare.model.AppData;
import motocare.model.OrderStatus;
import motocare.repository.AppDataRepository;
import motocare.repository.DataAccessException;
import motocare.repository.JdbcAppDataRepository;
import motocare.service.BillingService;
import motocare.service.CustomerService;
import motocare.service.PercentageDiscountPolicy;
import motocare.service.WorkshopService;

/**
 * Titik awal aplikasi: memuat data dari MySQL, membentuk service, lalu menaruhnya di {@link ServletContext} agar
 * dipakai bersama oleh semua servlet. Bila MySQL tidak tersedia, aplikasi memakai data contoh di memori.
 */
@WebListener
public class ApplicationSetup implements ServletContextListener {
    /** Atribut aplikasi: {@code "database"} bila tersambung MySQL, {@code "memory"} bila memakai data demo. */
    public static final String STORAGE_MODE = "storageMode";
    /** Atribut aplikasi berisi alasan aplikasi memakai mode memori. */
    public static final String STORAGE_MESSAGE = "storageMessage";

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        AppDataRepository repository = new JdbcAppDataRepository();
        AppData data;
        try {
            data = repository.load();
            context.setAttribute(STORAGE_MODE, "database");
        } catch (DataAccessException exception) {
            context.log("MySQL tidak tersedia, MotoCare memakai data demo di memori. " + exception.getMessage(),
                    exception);
            data = new AppData();
            repository = null;
            context.setAttribute(STORAGE_MODE, "memory");
            context.setAttribute(STORAGE_MESSAGE, exception.getMessage());
        }

        CustomerService service = new CustomerService(data);
        WorkshopService workshop = new WorkshopService(data);
        BillingService billing = new BillingService(data, workshop);

        if (isEmpty(data)) {
            addExamples(service, workshop, billing);
            if (repository != null) {
                try {
                    repository.save(data);
                    context.log("Database MotoCare masih kosong, data contoh telah disimpan.");
                } catch (DataAccessException exception) {
                    context.log("Data contoh gagal disimpan ke MySQL. " + exception.getMessage(), exception);
                    repository = null;
                    context.setAttribute(STORAGE_MODE, "memory");
                    context.setAttribute(STORAGE_MESSAGE, exception.getMessage());
                }
            }
        }

        context.setAttribute(AppData.class.getName(), data);
        if (repository != null) {
            context.setAttribute(AppDataRepository.class.getName(), repository);
        }
        context.setAttribute(CustomerService.class.getName(), service);
        context.setAttribute(WorkshopService.class.getName(), workshop);
        context.setAttribute(BillingService.class.getName(), billing);
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        // Melepas driver JDBC milik aplikasi ini agar Tomcat tidak menahan class loader lama saat redeploy.
        ClassLoader loader = getClass().getClassLoader();
        for (Driver driver : Collections.list(DriverManager.getDrivers())) {
            if (driver.getClass().getClassLoader() == loader) {
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException exception) {
                    event.getServletContext().log("Driver JDBC gagal dilepas.", exception);
                }
            }
        }
        try {
            Class.forName("com.mysql.cj.jdbc.AbandonedConnectionCleanupThread", false, loader)
                    .getMethod("checkedShutdown").invoke(null);
        } catch (ReflectiveOperationException | LinkageError ignored) {
            // Connector/J belum dimuat atau versinya tidak menyediakan thread pembersih.
        }
    }

    private static boolean isEmpty(AppData data) {
        return data.getCustomers().isEmpty() && data.getMechanics().isEmpty() && data.getServiceItems().isEmpty()
                && data.getOrders().isEmpty() && data.getInvoices().isEmpty();
    }

    private void addExamples(CustomerService service, WorkshopService workshop, BillingService billing) {
        String nabila = service.addCustomer("Nabila Putri", "081200000801").id();
        String dwi = service.addCustomer("Dwi Mahendra", "081200000802").id();
        String cindy = service.addCustomer("Cindy Lestari", "081200000803").id();
        String farhan = service.addCustomer("Farhan Akbar", "081200000804").id();
        String sari = service.addCustomer("Sari Wulandari", "081200000805").id();
        String dimas = service.addCustomer("Dimas Pratama", "081200000806").id();
        String nadia = service.addCustomer("Nadia Kusuma", "081200000807").id();
        String rizky = service.addCustomer("Rizky Ramadhan", "081200000808").id();

        service.registerVehicle(nabila, "motor", "B 4301 UMC", "Honda", "Vario 125", 2022, 125);
        service.registerVehicle(dwi, "motor", "B 4302 UMC", "Honda", "Beat", 2021, 110);
        service.registerVehicle(cindy, "motor", "B 4303 UMC", "Yamaha", "Gear", 2023, 125);
        service.registerVehicle(farhan, "motor", "B 4304 UMC", "Suzuki", "Nex II", 2020, 115);
        service.registerVehicle(farhan, "mobil", "B 6301 UMC", "Toyota", "Agya", 2020, 5);
        service.registerVehicle(sari, "mobil", "B 6302 UMC", "Honda", "Brio", 2019, 5);
        service.registerVehicle(dimas, "motor", "B 4305 UMC", "Honda", "PCX", 2022, 160);
        service.registerVehicle(nadia, "mobil", "B 6303 UMC", "Daihatsu", "Terios", 2023, 7);
        service.registerVehicle(rizky, "motor", "B 4306 UMC", "Yamaha", "NMAX", 2023, 155);
        service.registerVehicle(rizky, "motor", "B 4307 UMC", "Honda", "Scoopy", 2022, 110);
        service.registerVehicle(rizky, "mobil", "B 6304 UMC", "Toyota", "Avanza", 2021, 7);
        service.deactivateCustomer(sari);

        addWorkshopExamples(workshop, billing);
    }

    private void addWorkshopExamples(WorkshopService workshop, BillingService billing) {
        workshop.addService("LYN-001", "Ganti Oli", "Penggantian oli mesin sesuai spesifikasi kendaraan.", 75_000);
        workshop.addService("LYN-002", "Servis Ringan", "Pemeriksaan berkala dan penyetelan komponen ringan.", 100_000);
        workshop.addService("LYN-003", "Pemeriksaan Rem",
                "Pemeriksaan kampas, minyak rem, dan respons pengereman.", 50_000);
        workshop.addService("LYN-004", "Pemeriksaan Mesin", "Pemeriksaan gejala dan kondisi komponen mesin.", 150_000);
        workshop.addService("LYN-005", "Pembersihan Filter",
                "Pembersihan filter udara dan pemeriksaan aliran masuk.", 40_000);

        String arif = workshop.addMechanic("Arif Setiawan", "081200000811", "Mesin sepeda motor");
        String bima = workshop.addMechanic("Bima Saputra", "081200000812", "Servis berkala mobil");
        String rani = workshop.addMechanic("Rani Maharani", "081200000813", "Pengereman dan kelistrikan");

        String done = workshop.createOrder("B4307UMC", "Servis berkala dan penggantian oli.",
                List.of("LYN-001", "LYN-002"));
        workshop.assignMechanic(done, arif);
        workshop.changeStatus(done, OrderStatus.DIPROSES);
        workshop.changeStatus(done, OrderStatus.SELESAI);
        billing.withDiscountPolicy(new PercentageDiscountPolicy(10)).issueInvoice(done);

        String cancelled = workshop.createOrder("B4303UMC", "Motor perlu diperiksa sebelum perjalanan.",
                List.of("LYN-002"));
        workshop.changeStatus(cancelled, OrderStatus.DIBATALKAN);

        String ready = workshop.createOrder("B6303UMC", "Pedal rem terasa bergetar.", List.of("LYN-003", "LYN-002"));
        workshop.assignMechanic(ready, rani);
        workshop.changeStatus(ready, OrderStatus.DIPROSES);
        workshop.changeStatus(ready, OrderStatus.SELESAI);

        String processing = workshop.createOrder("B6301UMC", "Getaran saat mesin dinyalakan.",
                List.of("LYN-004", "LYN-005"));
        workshop.assignMechanic(processing, bima);
        workshop.changeStatus(processing, OrderStatus.DIPROSES);

        workshop.createOrder("B4306UMC", "Oli perlu diganti setelah pemakaian rutin.", List.of("LYN-001"));
    }
}
