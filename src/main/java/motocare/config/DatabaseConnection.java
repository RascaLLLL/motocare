package motocare.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {
    private DatabaseConnection() {
    }

    public static Connection getConnection() throws IOException, SQLException {
        String configPath = System.getProperty("motocare.db.config", "database/mysql.properties");
        Properties config = new Properties();
        try (Reader reader = Files.newBufferedReader(Path.of(configPath))) {
            config.load(reader);
        }

        String url = config.getProperty("url", "").strip();
        String user = config.getProperty("user", "").strip();
        String password = config.getProperty("password");
        if (!url.startsWith("jdbc:mysql://") || user.isEmpty() || password == null) {
            throw new IOException("Isi url JDBC MySQL, user, dan password pada file konfigurasi.");
        }
        return DriverManager.getConnection(url, user, password);
    }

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
