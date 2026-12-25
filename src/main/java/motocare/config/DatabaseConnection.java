package motocare.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Membuka koneksi JDBC ke MySQL berdasarkan file konfigurasi.
 *
 * <p>Urutan pencarian konfigurasi: system property {@code motocare.db.config} berisi path file, lalu
 * {@code mysql.properties} di classpath, yaitu {@code src/main/resources/mysql.properties}.
 */
public final class DatabaseConnection {
    private static final String CONFIG_PROPERTY = "motocare.db.config";
    private static final String CONFIG_RESOURCE = "/mysql.properties";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws IOException, SQLException {
        Properties config = loadConfig();
        String url = config.getProperty("url", "").strip();
        String user = config.getProperty("user", "").strip();
        String password = config.getProperty("password");
        if (!url.startsWith("jdbc:mysql://") || user.isEmpty() || password == null) {
            throw new IOException("Isi url JDBC MySQL, user, dan password pada file konfigurasi.");
        }
        try {
            // Mendaftarkan driver secara eksplisit karena Tomcat tidak selalu memindai driver di WEB-INF/lib.
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException exception) {
            throw new SQLException("Driver MySQL Connector/J tidak ditemukan.", exception);
        }
        return DriverManager.getConnection(url, user, password);
    }

    private static Properties loadConfig() throws IOException {
        Properties config = new Properties();
        String path = System.getProperty(CONFIG_PROPERTY);
        if (path != null && !path.isBlank()) {
            try (Reader reader = Files.newBufferedReader(Path.of(path.strip()))) {
                config.load(reader);
            }
            return config;
        }
        try (InputStream input = DatabaseConnection.class.getResourceAsStream(CONFIG_RESOURCE)) {
            if (input == null) {
                throw new IOException("File konfigurasi src/main/resources/mysql.properties belum dibuat.");
            }
            config.load(input);
        }
        return config;
    }

    /** Menguji koneksi database tanpa menjalankan Tomcat. */
    public static void main(String[] args) throws IOException, SQLException {
        try (Connection connection = getConnection()) {
            if (!connection.isValid(5)) {
                throw new SQLException("Server database tidak merespons pemeriksaan koneksi.");
            }
            System.out.printf("Koneksi JDBC berhasil. Database: %s (%s)%n",
                    connection.getCatalog(), connection.getMetaData().getDatabaseProductVersion());
        }
    }
}
