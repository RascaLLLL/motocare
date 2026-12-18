package motocare.repository;

/** Kegagalan membaca atau menulis penyimpanan permanen, misalnya koneksi MySQL terputus atau query gagal. */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
