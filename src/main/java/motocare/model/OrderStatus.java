package motocare.model;

/** Tahapan order servis. Aturan perpindahannya ada di {@link ServiceOrder#changeStatus}. */
public enum OrderStatus {
    MENUNGGU("Menunggu", false),
    DIPROSES("Diproses", false),
    SELESAI("Selesai", true),
    DIBATALKAN("Dibatalkan", true);

    private final String deskripsi;
    private final boolean finalStatus;

    OrderStatus(String deskripsi, boolean finalStatus) {
        this.deskripsi = deskripsi;
        this.finalStatus = finalStatus;
    }

    /** Nama status yang ditampilkan ke petugas. */
    public String getDeskripsi() {
        return deskripsi;
    }

    /** Status final tidak dapat diubah lagi: order selesai atau dibatalkan. */
    public boolean isFinalStatus() {
        return finalStatus;
    }
}
