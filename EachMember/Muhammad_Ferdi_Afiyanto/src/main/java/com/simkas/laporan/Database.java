package com.simkas.laporan;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;

/**
 * Konfigurasi koneksi PostgreSQL.
 * Nilai diambil dari environment (DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASS,
 * DB_SSLMODE) dengan nilai bawaan yang sama seperti config/koneksi.php.
 */
public class Database {

    private final String host;
    private final String port;
    private final String nama;
    private final String pengguna;
    private final String sandi;
    private final String sslmode;

    public Database() {
        this(System.getenv());
    }

    public Database(Map<String, String> env) {
        this.host = nilai(env, "DB_HOST", "127.0.0.1");
        this.port = nilai(env, "DB_PORT", "5432");
        this.nama = nilai(env, "DB_NAME", "simkas");
        this.pengguna = nilai(env, "DB_USER", "simkas");
        this.sandi = nilai(env, "DB_PASS", "SimkasLokal2026!");
        this.sslmode = nilai(env, "DB_SSLMODE", "disable");
    }

    private static String nilai(Map<String, String> env, String kunci, String bawaan) {
        String nilai = env == null ? null : env.get(kunci);
        return (nilai == null || nilai.isBlank()) ? bawaan : nilai;
    }

    public Connection connect() throws SQLException {
        String url = "jdbc:postgresql://" + host + ":" + port + "/" + nama + "?sslmode=" + sslmode;
        return DriverManager.getConnection(url, pengguna, sandi);
    }

    public String keterangan() {
        return "jdbc:postgresql://" + host + ":" + port + "/" + nama + " (pengguna " + pengguna + ")";
    }
}
