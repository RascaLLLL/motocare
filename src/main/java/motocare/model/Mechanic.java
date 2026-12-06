package motocare.model;

public class Mechanic extends Person {
    private final String specialty;

    public Mechanic(String id, String name, String phone, String specialty) {
        super(id, name, phone);
        if (specialty == null || specialty.isBlank()) {
            throw new IllegalArgumentException("Keahlian mekanik wajib diisi.");
        }
        this.specialty = specialty.strip();
    }

    public String getSpecialty() {
        return specialty;
    }

    @Override
    public String getRole() {
        return "Mekanik";
    }
}
