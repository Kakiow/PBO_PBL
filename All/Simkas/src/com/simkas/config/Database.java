package com.simkas.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;
import java.util.Properties;

/**
 * Penyedia koneksi PostgreSQL bersama untuk seluruh modul SIMKAS.
 * Membaca config/database.properties dan mengizinkan override lewat environment variable.
 */
public class Database {
    private static final Path DEFAULT_PROPS_PATH = resolveBaseDir().resolve("config").resolve("database.properties");

    private final String url;
    private final String user;
    private final String password;

    public Database() {
        this(loadDefaultProperties(), System.getenv());
    }

    public Database(Properties props, Map<String, String> env) {
        String propUrl = props != null ? props.getProperty("db.url") : null;
        String propUser = props != null ? props.getProperty("db.user") : null;
        String propPass = props != null ? props.getProperty("db.password") : null;

        String host = valueOrNull(env, "DB_HOST");
        String port = valueOrNull(env, "DB_PORT");
        String name = valueOrNull(env, "DB_NAME");
        String ssl = valueOrNull(env, "DB_SSLMODE");
        String envUrl = valueOrNull(env, "DB_URL");

        if (envUrl != null) {
            this.url = envUrl;
        } else if (host != null || port != null || name != null || ssl != null) {
            String h = host != null ? host : "127.0.0.1";
            String p = port != null ? port : "5433";
            String n = name != null ? name : "simkas";
            String s = ssl != null ? ssl : "disable";
            this.url = "jdbc:postgresql://" + h + ":" + p + "/" + n + "?sslmode=" + s;
        } else if (propUrl != null && !propUrl.isBlank()) {
            this.url = propUrl.trim();
        } else {
            this.url = "jdbc:postgresql://127.0.0.1:5433/simkas?sslmode=disable";
        }

        String envUser = valueOrNull(env, "DB_USER");
        String envPass = valueOrNull(env, "DB_PASS");
        this.user = envUser != null ? envUser : (propUser != null && !propUser.isBlank() ? propUser.trim() : "simkas");
        this.password = envPass != null ? envPass : (propPass != null && !propPass.isBlank() ? propPass : "SimkasLokal2026!");
    }

    public Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public String keterangan() {
        return url + " (pengguna " + user + ")";
    }

    public static Path resolveBaseDir() {
        Path sub = Path.of("All", "Simkas");
        if (Files.isDirectory(sub.resolve("src"))) {
            return sub;
        }
        if (Files.isDirectory(Path.of("src", "com", "simkas"))) {
            return Path.of(".");
        }
        return sub;
    }

    private static Properties loadDefaultProperties() {
        Properties props = new Properties();
        if (Files.isRegularFile(DEFAULT_PROPS_PATH)) {
            try (InputStream in = Files.newInputStream(DEFAULT_PROPS_PATH)) {
                props.load(in);
                return props;
            } catch (IOException ignored) {
                // Jatuh ke fallback default bila gagal baca file lokal.
            }
        }
        try (InputStream in = Database.class.getResourceAsStream("/database.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException ignored) {
            // Gunakan default bawaan.
        }
        return props;
    }

    private static String valueOrNull(Map<String, String> env, String key) {
        if (env == null) {
            return null;
        }
        String value = env.get(key);
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
