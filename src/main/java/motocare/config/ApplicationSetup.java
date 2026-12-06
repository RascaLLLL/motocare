package motocare.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import motocare.service.CustomerService;

@WebListener
public class ApplicationSetup implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        CustomerService service = new CustomerService();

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

        event.getServletContext().setAttribute(CustomerService.class.getName(), service);
    }
}
