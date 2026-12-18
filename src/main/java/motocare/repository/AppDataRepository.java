package motocare.repository;

import motocare.model.AppData;

/** Kontrak penyimpanan permanen seluruh data aplikasi. */
public interface AppDataRepository {
    /**
     * Menyimpan seluruh isi {@link AppData} dalam satu transaksi.
     *
     * @throws DataAccessException jika penyimpanan gagal; data di penyimpanan tetap seperti sebelum pemanggilan
     */
    void save(AppData data);

    /**
     * Memuat seluruh data yang tersimpan menjadi objek model.
     *
     * @throws DataAccessException jika penyimpanan tidak dapat dibaca atau isinya tidak valid
     */
    AppData load();
}
