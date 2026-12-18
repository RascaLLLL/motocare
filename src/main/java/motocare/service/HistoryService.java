package motocare.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import motocare.model.AppData;
import motocare.model.OrderStatus;
import motocare.model.ServiceOrder;
import motocare.model.Vehicle;

/** Penelusuran riwayat order servis berdasarkan nomor polisi dan status. */
public class HistoryService {
    private final AppData data;

    public HistoryService(AppData data) {
        this.data = data;
    }

    /**
     * Order untuk nomor polisi tertentu, dari yang terbaru. Penulisan plat boleh memakai spasi dan huruf kecil.
     * Plat kosong atau {@code null} mengembalikan semua order.
     */
    public List<ServiceOrder> findOrdersByPlate(String plate) {
        String normalized = Vehicle.normalizePlateNumber(plate);
        synchronized (data) {
            List<ServiceOrder> newestFirst = new ArrayList<>(data.getOrders());
            Collections.reverse(newestFirst);
            return newestFirst.stream()
                    .filter(order -> normalized.isEmpty() || order.getVehicle().getPlateNumber().equals(normalized))
                    .toList();
        }
    }

    /** Jumlah seluruh order dengan status tertentu. */
    public int countByStatus(OrderStatus status) {
        return countByStatus(null, status);
    }

    /** Jumlah order kendaraan tertentu dengan status tertentu. */
    public int countByStatus(String plate, OrderStatus status) {
        return (int) findOrdersByPlate(plate).stream().filter(order -> order.getStatus() == status).count();
    }
}
