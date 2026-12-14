package com.simkas.pembayaran;

import com.simkas.config.Database;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TagihanRepositoryDB implements TagihanRepository {
    private final Database database;

    public TagihanRepositoryDB(Database database) {
        if (database == null) {
            throw new IllegalArgumentException("Database wajib diberikan.");
        }
        this.database = database;
    }

    @Override
    public long buatTagihanUntukSemua(
            int idGrup,
            String judul,
            BigDecimal jumlah,
            LocalDate tenggatWaktu,
            String deskripsi) throws SQLException {
        String sqlTagihan = "INSERT INTO tagihan (id_grup, judul, jumlah, tenggat_waktu, deskripsi, sasaran_semua) "
                + "VALUES (?, ?, ?, ?, ?, TRUE) RETURNING id";
        String sqlAnggota = "INSERT INTO tagihan_anggota (id_tagihan, id_pengguna, status) "
                + "SELECT ?, ag.id_pengguna, 'Belum_Bayar'::status_tagihan_anggota_enum "
                + "FROM anggota_grup ag WHERE ag.id_grup = ?";

        try (Connection conn = database.connect()) {
            boolean autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                long idTagihan;
                try (PreparedStatement ps = conn.prepareStatement(sqlTagihan)) {
                    ps.setInt(1, idGrup);
                    ps.setString(2, judul);
                    ps.setBigDecimal(3, jumlah);
                    ps.setDate(4, Date.valueOf(tenggatWaktu));
                    ps.setString(5, deskripsi);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        idTagihan = rs.getLong("id");
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlAnggota)) {
                    ps.setLong(1, idTagihan);
                    ps.setInt(2, idGrup);
                    ps.executeUpdate();
                }
                conn.commit();
                return idTagihan;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommit);
            }
        }
    }

    @Override
    public List<TagihanAnggotaItem> ambilTagihanAnggota(int idGrup, int idPengguna) throws SQLException {
        List<TagihanAnggotaItem> hasil = new ArrayList<>();
        String sql = "SELECT ta.id AS id_tagihan_anggota, t.id AS id_tagihan, t.judul, t.jumlah, "
                + "t.tenggat_waktu, t.deskripsi, ta.status::text AS status "
                + "FROM tagihan_anggota ta "
                + "JOIN tagihan t ON t.id = ta.id_tagihan "
                + "WHERE t.id_grup = ? AND ta.id_pengguna = ? "
                + "ORDER BY t.tenggat_waktu ASC, t.id DESC";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idGrup);
            ps.setInt(2, idPengguna);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new TagihanAnggotaItem(
                            rs.getLong("id_tagihan_anggota"),
                            rs.getLong("id_tagihan"),
                            rs.getString("judul"),
                            rs.getBigDecimal("jumlah"),
                            rs.getObject("tenggat_waktu", LocalDate.class),
                            rs.getString("deskripsi"),
                            rs.getString("status")));
                }
            }
        }
        return hasil;
    }

    @Override
    public List<TagihanAnggotaItem> ambilRingkasanTagihanGrup(int idGrup) throws SQLException {
        List<TagihanAnggotaItem> hasil = new ArrayList<>();
        String sql = "SELECT t.id AS id_tagihan, t.judul, t.jumlah, t.tenggat_waktu, t.deskripsi, "
                + "SUM(CASE WHEN ta.status = 'Lunas' THEN 1 ELSE 0 END) AS total_lunas, "
                + "COUNT(ta.id) AS total_anggota "
                + "FROM tagihan t "
                + "LEFT JOIN tagihan_anggota ta ON ta.id_tagihan = t.id "
                + "WHERE t.id_grup = ? "
                + "GROUP BY t.id, t.judul, t.jumlah, t.tenggat_waktu, t.deskripsi "
                + "ORDER BY t.tenggat_waktu ASC, t.id DESC";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idGrup);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String statusRingkas = rs.getLong("total_lunas") + "/" + rs.getLong("total_anggota") + " Lunas";
                    hasil.add(new TagihanAnggotaItem(
                            0L,
                            rs.getLong("id_tagihan"),
                            rs.getString("judul"),
                            rs.getBigDecimal("jumlah"),
                            rs.getObject("tenggat_waktu", LocalDate.class),
                            rs.getString("deskripsi"),
                            statusRingkas));
                }
            }
        }
        return hasil;
    }
}
