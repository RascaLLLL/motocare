package motocare.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import motocare.service.CustomerService;
import motocare.service.WorkshopService;

/** Controller halaman awal: ringkasan pelanggan, kendaraan, dan order terbaru. */
@WebServlet("/overview")
public class OverviewServlet extends AppServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        CustomerService customers = component(CustomerService.class);
        WorkshopService workshop = component(WorkshopService.class);
        WorkshopService.OrderListing workshopOverview = workshop.findOrders(null, null);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, d MMMM uuuu", Locale.forLanguageTag("id-ID"));
        request.setAttribute("section", "/overview");
        request.setAttribute("today", LocalDate.now(ZoneId.of("Asia/Jakarta")).format(formatter));
        request.setAttribute("overview", customers.getOverview());
        request.setAttribute("recentOrders", workshopOverview.rows().stream().limit(4).toList());
        request.setAttribute("orderCounts", workshopOverview.counts());
        request.setAttribute("pageTitle", "Overview");
        request.getRequestDispatcher("/WEB-INF/views/overview.jsp").forward(request, response);
    }
}
