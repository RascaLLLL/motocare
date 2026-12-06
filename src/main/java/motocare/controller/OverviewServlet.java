package motocare.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import motocare.service.CustomerService;
import motocare.service.WorkshopService;

@WebServlet("/overview")
public class OverviewServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        CustomerService customers = (CustomerService) getServletContext().getAttribute(CustomerService.class.getName());
        WorkshopService workshop = (WorkshopService) getServletContext().getAttribute(WorkshopService.class.getName());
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
