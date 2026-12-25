package motocare.controller;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import motocare.model.AppData;
import motocare.repository.AppDataRepository;
import motocare.repository.DataAccessException;

/** Dasar servlet MotoCare: mengambil komponen aplikasi dan menyimpan data setelah perubahan berhasil. */
public abstract class AppServlet extends HttpServlet {

    /** Mengambil komponen yang disiapkan {@code ApplicationSetup}, misalnya {@code CustomerService}. */
    protected <T> T component(Class<T> type) {
        return type.cast(getServletContext().getAttribute(type.getName()));
    }

    /**
     * Menyimpan seluruh data ke repository. Mengembalikan {@code false} bila penyimpanan gagal; perubahan tetap
     * berlaku di aplikasi dan ikut tersimpan pada penyimpanan berikutnya yang berhasil.
     */
    protected boolean saveData() {
        AppDataRepository repository = component(AppDataRepository.class);
        if (repository == null) {
            return true; // Mode memori: tidak ada penyimpanan permanen.
        }
        AppData data = component(AppData.class);
        synchronized (data) {
            try {
                repository.save(data);
                return true;
            } catch (DataAccessException exception) {
                log(exception.getMessage(), exception);
                return false;
            }
        }
    }

    /**
     * Menyimpan perubahan, lalu mengalihkan ke halaman hasil (pola Post/Redirect/Get). {@code destination} wajib
     * sudah memiliki parameter, misalnya {@code /layanan/mekanik?hasil=mekanik-baru}.
     */
    protected void saveAndRedirect(HttpServletRequest request, HttpServletResponse response, String destination) {
        boolean saved = saveData();
        response.setStatus(HttpServletResponse.SC_SEE_OTHER);
        response.setHeader("Location", request.getContextPath() + destination + (saved ? "" : "&simpan=gagal"));
    }
}
