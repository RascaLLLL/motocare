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

@WebServlet({"/overview", "/layanan", "/invoice", "/riwayat"})
public class OverviewServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        request.setAttribute("section", path);

        if ("/overview".equals(path)) {
            CustomerService service = (CustomerService) getServletContext().getAttribute(CustomerService.class.getName());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, d MMMM uuuu", Locale.forLanguageTag("id-ID"));
            request.setAttribute("today", LocalDate.now(ZoneId.of("Asia/Jakarta")).format(formatter));
            request.setAttribute("overview", service.getOverview());
            request.setAttribute("pageTitle", "Overview");
            request.getRequestDispatcher("/WEB-INF/views/overview.jsp").forward(request, response);
            return;
        }

        switch (path) {
            case "/layanan" -> {
                request.setAttribute("pageTitle", "Layanan & Order Servis");
                request.setAttribute("moduleIcon", "clipboard-list");
                request.setAttribute("moduleDescription", "Katalog layanan, pencatatan mekanik, dan status pengerjaan order servis.");
            }
            case "/invoice" -> {
                request.setAttribute("pageTitle", "Biaya & Invoice");
                request.setAttribute("moduleIcon", "receipt-text");
                request.setAttribute("moduleDescription", "Estimasi biaya, diskon, dan tagihan setelah servis selesai.");
            }
            case "/riwayat" -> {
                request.setAttribute("pageTitle", "Riwayat Servis");
                request.setAttribute("moduleIcon", "history");
                request.setAttribute("moduleDescription", "Penelusuran riwayat pengerjaan dan invoice berdasarkan nomor polisi.");
            }
            default -> throw new IllegalStateException("Rute modul tidak dikenal.");
        }
        request.getRequestDispatcher("/WEB-INF/views/module.jsp").forward(request, response);
    }
}
