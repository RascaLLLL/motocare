package motocare.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import motocare.model.Invoice;
import motocare.model.OrderStatus;
import motocare.service.BillingService;
import motocare.service.DiscountPolicy;
import motocare.service.NoDiscountPolicy;
import motocare.service.PercentageDiscountPolicy;
import motocare.service.WorkshopService;
import motocare.service.WorkshopService.OrderView;

/**
 * Controller modul Layanan &amp; Order Servis, Biaya &amp; Invoice, dan Riwayat Servis. GET menampilkan halaman,
 * sedangkan POST mengubah data.
 *
 * <ul>
 *   <li>{@code /layanan}, {@code /layanan/order/*}: daftar, detail, dan perubahan order</li>
 *   <li>{@code /layanan/katalog/*}: katalog layanan</li>
 *   <li>{@code /layanan/mekanik/*}: data mekanik</li>
 *   <li>{@code /invoice/*}: estimasi biaya dan invoice</li>
 *   <li>{@code /riwayat}: riwayat servis per nomor polisi</li>
 * </ul>
 */
@WebServlet({"/layanan/*", "/invoice/*", "/riwayat"})
public class WorkshopServlet extends AppServlet {
    private WorkshopService workshop;
    private BillingService billing;

    @Override
    public void init() {
        workshop = component(WorkshopService.class);
        billing = component(BillingService.class);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        render(request, response, route(request));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String route = route(request);
        String id = request.getParameter("id");
        String destination;
        try {
            switch (route) {
                case "/layanan/order/tambah" -> {
                    id = workshop.createOrder(request.getParameter("plat"), request.getParameter("keluhan"),
                            selectedServices(request));
                    destination = "/layanan/order?id=" + id + "&hasil=order-baru";
                }
                case "/layanan/order/layanan" -> {
                    workshop.addToOrder(id, request.getParameter("layanan"));
                    destination = orderResult(id, "layanan-order-ditambah");
                }
                case "/layanan/order/mekanik" -> {
                    workshop.assignMechanic(id, request.getParameter("mekanik"));
                    destination = orderResult(id, "mekanik-ditugaskan");
                }
                case "/layanan/order/status" -> {
                    workshop.changeStatus(id, parseStatus(text(request, "status")));
                    destination = orderResult(id, "status-order-diubah");
                }
                case "/layanan/katalog/tambah" -> {
                    workshop.addService(request.getParameter("kode"), request.getParameter("nama"),
                            request.getParameter("deskripsi"), price(request));
                    destination = "/layanan/katalog?hasil=layanan-baru";
                }
                case "/layanan/katalog/edit" -> {
                    workshop.editService(request.getParameter("kode"), request.getParameter("nama"),
                            request.getParameter("deskripsi"), price(request));
                    destination = "/layanan/katalog?hasil=layanan-diubah";
                }
                case "/layanan/mekanik/tambah" -> {
                    workshop.addMechanic(request.getParameter("nama"), request.getParameter("telepon"),
                            request.getParameter("keahlian"));
                    destination = "/layanan/mekanik?hasil=mekanik-baru";
                }
                case "/invoice/estimasi" -> {
                    render(request, response, route);
                    return;
                }
                case "/invoice/terbitkan" -> {
                    Invoice invoice = billing.withDiscountPolicy(discountPolicy(request)).issueInvoice(id);
                    log("Invoice diterbitkan:\n" + invoice.printSummary());
                    destination = "/invoice/detail?id=" + invoice.getInvoiceId() + "&hasil=invoice-baru";
                }
                default -> {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
            }
            saveAndRedirect(request, response, destination);
        } catch (IllegalArgumentException exception) {
            setFormError(request, response, exception);
            String form = switch (route) {
                case "/layanan/order/layanan", "/layanan/order/mekanik", "/layanan/order/status" -> "/layanan/order";
                case "/invoice/terbitkan" -> "/invoice/estimasi";
                default -> route;
            };
            render(request, response, form);
        } catch (NoSuchElementException exception) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /** Menyiapkan data sesuai alamat, lalu meneruskannya ke halaman JSP. */
    private void render(HttpServletRequest request, HttpServletResponse response, String route)
            throws ServletException, IOException {
        String id = request.getParameter("id");
        request.setAttribute("section", request.getServletPath());
        request.setAttribute("moduleTab", "order");
        String page;
        try {
            switch (route) {
                case "/layanan", "/riwayat" -> {
                    boolean history = "/riwayat".equals(route);
                    String plate = history ? text(request, "plat") : "";
                    String filter = text(request, "status");
                    OrderStatus status = null;
                    if (!filter.isEmpty()) {
                        try {
                            status = parseStatus(filter);
                        } catch (IllegalArgumentException exception) {
                            setFormError(request, response, exception);
                        }
                    }
                    request.setAttribute("orders", workshop.findOrders(plate, status));
                    request.setAttribute("statuses", OrderStatus.values());
                    request.setAttribute("plateQuery", plate);
                    request.setAttribute("statusQuery", status == null ? "" : status.name());
                    request.setAttribute("pageTitle", history ? "Riwayat Servis" : "Layanan & Order Servis");
                    page = history ? "history" : "orders";
                }
                case "/layanan/order/tambah" -> {
                    request.setAttribute("vehicleOptions", workshop.getActiveVehicles());
                    request.setAttribute("serviceOptions", workshop.getCatalog());
                    request.setAttribute("selectedServices", selectedServices(request));
                    request.setAttribute("pageTitle", "Buat order servis");
                    page = "order-form";
                }
                case "/layanan/order" -> {
                    OrderView order = workshop.getOrder(id);
                    request.setAttribute("order", order);
                    if (order.status() == OrderStatus.MENUNGGU) {
                        List<String> usedCodes = order.services().stream()
                                .map(WorkshopService.ServiceView::code).toList();
                        request.setAttribute("serviceOptions", workshop.getCatalog().stream()
                                .filter(item -> !usedCodes.contains(item.code())).toList());
                        request.setAttribute("mechanics", workshop.getMechanics());
                    }
                    request.setAttribute("pageTitle", "Detail order servis");
                    page = "order-detail";
                }
                case "/layanan/katalog" -> {
                    request.setAttribute("pageTitle", "Katalog Layanan");
                    request.setAttribute("moduleTab", "catalog");
                    request.setAttribute("catalog", workshop.getCatalog());
                    page = "catalog";
                }
                case "/layanan/katalog/tambah", "/layanan/katalog/edit" -> {
                    boolean edit = route.endsWith("/edit");
                    if (edit) {
                        request.setAttribute("serviceItem", workshop.getService(request.getParameter("kode")));
                    }
                    request.setAttribute("pageTitle", edit ? "Edit layanan" : "Tambah layanan");
                    page = "service-form";
                }
                case "/layanan/mekanik" -> {
                    request.setAttribute("pageTitle", "Mekanik");
                    request.setAttribute("moduleTab", "mechanics");
                    request.setAttribute("mechanics", workshop.getMechanics());
                    page = "mechanics";
                }
                case "/layanan/mekanik/tambah" -> {
                    request.setAttribute("pageTitle", "Tambah mekanik");
                    page = "mechanic-form";
                }
                case "/invoice" -> {
                    List<OrderView> unbilled = workshop.findOrders(null, null).rows().stream()
                            .filter(order -> order.invoiceId().isEmpty()).toList();
                    request.setAttribute("estimateOrders", unbilled);
                    request.setAttribute("readyOrders", unbilled.stream()
                            .filter(order -> order.status() == OrderStatus.SELESAI).toList());
                    request.setAttribute("invoices", billing.getInvoices());
                    request.setAttribute("pageTitle", "Biaya & Invoice");
                    page = "billing";
                }
                case "/invoice/estimasi" -> {
                    OrderView order = workshop.getOrder(id);
                    request.setAttribute("order", order);
                    if (order.invoiceId().isEmpty()) {
                        showEstimate(request, response, order.id());
                    }
                    request.setAttribute("pageTitle", "Estimasi biaya");
                    page = "estimate";
                }
                case "/invoice/detail" -> {
                    request.setAttribute("invoice", billing.getInvoice(id));
                    request.setAttribute("pageTitle", "Detail invoice");
                    page = "invoice-detail";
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

    private void showEstimate(HttpServletRequest request, HttpServletResponse response, String id) {
        try {
            DiscountPolicy policy = discountPolicy(request);
            BillingService.Estimate estimate = billing.withDiscountPolicy(policy).estimate(id);
            request.setAttribute("estimate", estimate);
            request.setAttribute("order", estimate.order());
        } catch (IllegalArgumentException exception) {
            if (request.getAttribute("errorMessage") == null) {
                setFormError(request, response, exception);
            }
        }
    }

    private void setFormError(HttpServletRequest request, HttpServletResponse response,
            IllegalArgumentException exception) {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        request.setAttribute("errorMessage", exception.getMessage());
        request.setAttribute("submitted", true);
    }

    /** Alamat lengkap tanpa garis miring di akhir, misalnya {@code /layanan/order}. */
    private String route(HttpServletRequest request) {
        String path = request.getPathInfo();
        return request.getServletPath() + (path == null || "/".equals(path) ? "" : path);
    }

    private String orderResult(String id, String result) {
        return "/layanan/order?id=" + workshop.getOrder(id).id() + "&hasil=" + result;
    }

    private List<String> selectedServices(HttpServletRequest request) {
        String[] values = request.getParameterValues("layanan");
        return values == null ? List.of() : List.of(values);
    }

    private String text(HttpServletRequest request, String key) {
        String value = request.getParameter(key);
        return value == null ? "" : value.strip();
    }

    private long price(HttpServletRequest request) {
        try {
            return Long.parseLong(text(request, "tarif"));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Tarif harus berupa bilangan bulat rupiah yang valid.", exception);
        }
    }

    private OrderStatus parseStatus(String value) {
        try {
            return OrderStatus.valueOf(value);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Pilih status order yang tersedia.", exception);
        }
    }

    private DiscountPolicy discountPolicy(HttpServletRequest request) {
        return switch (text(request, "diskon")) {
            case "", "none" -> new NoDiscountPolicy();
            case "percent" -> {
                try {
                    yield new PercentageDiscountPolicy(Integer.parseInt(text(request, "persen")));
                } catch (NumberFormatException exception) {
                    throw new IllegalArgumentException(
                            "Persentase diskon harus berupa bilangan bulat 0 sampai 100.", exception);
                }
            }
            default -> throw new IllegalArgumentException("Pilih kebijakan diskon yang tersedia.");
        };
    }
}
