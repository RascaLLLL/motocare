package motocare.model;

import java.util.Locale;

/** Satu layanan dalam katalog bengkel beserta tarifnya dalam rupiah. */
public class ServiceItem {
    private final String code;
    private String name;
    private String description;
    private long price;

    public ServiceItem(String code, String name, String description, long price) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Kode layanan wajib diisi.");
        }
        this.code = code.strip().toUpperCase(Locale.ROOT);
        setName(name);
        setDescription(description);
        setPrice(price);
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nama layanan wajib diisi.");
        }
        this.name = name.strip();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Deskripsi layanan wajib diisi.");
        }
        this.description = description.strip();
    }

    public long getPrice() {
        return price;
    }

    public void setPrice(long price) {
        if (price < 0) {
            throw new IllegalArgumentException("Tarif layanan tidak boleh negatif.");
        }
        this.price = price;
    }
}
