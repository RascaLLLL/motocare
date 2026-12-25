package motocare.model;

/** Identitas dasar orang di bengkel. Diwarisi {@link Customer} dan {@link Mechanic}. */
public abstract class Person {
    private final String id;
    private String name;
    private String phone;

    protected Person(String id, String name, String phone) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID wajib diisi.");
        }
        this.id = id.strip();
        setName(name);
        setPhone(phone);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        String value = name == null ? "" : name.replaceAll("(?U)^\\s+|\\s+$", "");
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Nama lengkap wajib diisi.");
        }
        this.name = value;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        String value = phone == null ? "" : phone.strip();
        if (!validatePhone(value)) {
            throw new IllegalArgumentException(
                    "Nomor telepon harus berisi 8–15 angka. Tanda + boleh ditulis di awal.");
        }
        this.phone = value;
    }

    protected boolean validatePhone(String phone) {
        return phone != null && phone.matches("\\+?[0-9]{8,15}");
    }

    /** Peran orang ini di bengkel, ditentukan oleh setiap subclass. */
    public abstract String getRole();
}
