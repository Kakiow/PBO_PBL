package backend;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Database {

    public static Connection getConnection() throws SQLException {

        Properties config = new Properties();

        try (InputStream input = Database.class.getResourceAsStream("database.properties")) {

            if (input == null) {
                throw new SQLException("File database.properties tidak ditemukan.");
            }

            config.load(input);

        } catch (IOException e) {
            throw new SQLException("Gagal membaca konfigurasi database.", e);
        }

        String url = config.getProperty("db.url");
        String user = config.getProperty("db.user");
        String password = config.getProperty("db.password");

        return DriverManager.getConnection(url, user, password);
    }
}
