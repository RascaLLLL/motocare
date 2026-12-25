package motocare.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.NoSuchElementException;
import motocare.model.Vehicle;
import motocare.service.CustomerService;
import motocare.service.CustomerService.CustomerView;

/**
 * Controller modul Pelanggan &amp; Kendaraan. GET menampilkan halaman, sedangkan POST mengubah data.
 *
 * <ul>
 *   <li>{@code /pelanggan}: daftar dan pencarian</li>
 *   <li>{@code /pelanggan/detail}: detail pelanggan dan kendaraannya</li>
 *   <li>{@code /pelanggan/tambah}, {@code /edit}, {@code /nonaktifkan}: form pelanggan</li>
 *   <li>{@code /pelanggan/kendaraan/tambah}: form kendaraan</li>
 * </ul>
 */
@WebServlet("/pelanggan/*")
public class CustomerServlet extends AppServlet {
    private CustomerService service;

    @Override
    public void init() {
        service = component(CustomerService.class);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        render(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String id = request.getParameter("id");
        try {
            String result;
            switch (action(request)) {
                case "/tambah" -> {
                    id = service.addCustomer(request.getParameter("nama"), request.getParameter("telepon")).id();
                    result = "pelanggan-baru";
                }
                case "/edit" -> {
                    service.updateCustomer(id, request.getParameter("nama"), request.getParameter("telepon"));
                    result = "pelanggan-diubah";
                }
                case "/nonaktifkan" -> {
                    service.deactivateCustomer(id);
                    result = "pelanggan-nonaktif";
                }
                case "/kendaraan/tambah" -> {
                    String type = request.getParameter("jenis");
                    if (!"motor".equals(type) && !"mobil".equals(type)) {
                        throw new IllegalArgumentException("Pilih jenis sepeda motor atau mobil.");
                    }
                    int year = parseInteger(request, "tahun", "Tahun pembuatan");
                    int specification = "motor".equals(type)
                            ? parseInteger(request, "kapasitas", "Kapasitas mesin")
                            : parseInteger(request, "kursi", "Jumlah kursi");
                    service.registerVehicle(id, type, request.getParameter("plat"), request.getParameter("merek"),
                            request.getParameter("model"), year, specification);
                    result = "kendaraan-baru";
                }
                default -> {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
            }
            saveAndRedirect(request, response, "/pelanggan/detail?id=" + id + "&hasil=" + result);
        } catch (IllegalArgumentException exception) {
            request.setAttribute("errorMessage", exception.getMessage());
            request.setAttribute("submitted", true);
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            render(request, response);
        } catch (NoSuchElementException exception) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /** Menyiapkan data sesuai alamat, lalu meneruskannya ke halaman JSP. */
    private void render(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("section", "/pelanggan");
        String page;
        try {
            switch (action(request)) {
                case "/" -> {
                    String query = request.getParameter("q");
                    query = query == null ? "" : query.strip();
                    request.setAttribute("query", query);
                    request.setAttribute("customers", service.searchCustomers(query));
                    request.setAttribute("pageTitle", "Pelanggan & Kendaraan");
                    page = "customers";
                }
                case "/tambah" -> {
                    request.setAttribute("pageTitle", "Tambah pelanggan");
                    page = "customer-form";
                }
                case "/detail" -> {
                    setCustomer(request);
                    request.setAttribute("pageTitle", "Detail pelanggan");
                    page = "customer-detail";
                }
                case "/edit" -> {
                    setCustomer(request);
                    request.setAttribute("pageTitle", "Edit pelanggan");
                    page = "customer-form";
                }
                case "/nonaktifkan", "/kendaraan/tambah" -> {
                    CustomerView customer = setCustomer(request);
                    if (!customer.active()) {
                        if ("/kendaraan/tambah".equals(action(request))) {
                            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                            request.setAttribute("errorMessage",
                                    "Pelanggan nonaktif tidak dapat mendaftarkan kendaraan baru.");
                        }
                        request.setAttribute("pageTitle", "Detail pelanggan");
                        page = "customer-detail";
                    } else if ("/nonaktifkan".equals(action(request))) {
                        request.setAttribute("pageTitle", "Nonaktifkan pelanggan");
                        page = "deactivate";
                    } else {
                        request.setAttribute("pageTitle", "Tambah kendaraan");
                        request.setAttribute("currentYear", Vehicle.currentYear());
                        page = "vehicle-form";
                    }
                }
                default -> {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
            }
            request.getRequestDispatcher("/WEB-INF/views/" + page + ".jsp").forward(request, response);
        } catch (NoSuchElementException exception) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private CustomerView setCustomer(HttpServletRequest request) {
        CustomerView customer = service.getCustomer(request.getParameter("id"));
        request.setAttribute("customer", customer);
        return customer;
    }

    /** Bagian alamat setelah {@code /pelanggan}, misalnya {@code /detail}. */
    private String action(HttpServletRequest request) {
        String path = request.getPathInfo();
        return path == null ? "/" : path;
    }

    private int parseInteger(HttpServletRequest request, String parameter, String label) {
        String value = request.getParameter(parameter);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " wajib diisi.");
        }
        try {
            return Integer.parseInt(value.strip());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(label + " harus berupa bilangan bulat yang valid.", exception);
        }
    }
}
