package com.simkas.grouping;

import com.simkas.config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;

public class GrupRepositoryDB implements GrupRepository {
    private final Database database;

    public GrupRepositoryDB(Database database) {
        if (database == null) {
            throw new IllegalArgumentException("Database wajib diberikan.");
        }
        this.database = database;
    }

    @Override
    public ArrayList<Grup> getGrupPengguna(int idPengguna) throws SQLException {
        ArrayList<Grup> daftar = new ArrayList<>();
        String sql = "SELECT g.* FROM grup g JOIN anggota_grup ag ON g.id = ag.id_grup "
                + "WHERE ag.id_pengguna = ? ORDER BY g.id";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPengguna);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(ambilGrup(rs));
                }
            }
        }
        return daftar;
    }

    @Override
    public Grup getGrup(int idGrup) throws SQLException {
        String sql = "SELECT * FROM grup WHERE id = ?";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idGrup);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return ambilGrup(rs);
                }
            }
        }
        return null;
    }

    @Override
    public void tambahGrup(Grup grup, int idPengguna) throws SQLException {
        String sqlGrup = "INSERT INTO grup (nama_grup, kode_grup, deskripsi, info_pembayaran) "
                + "VALUES (?, ?, ?, ?) RETURNING id";
        String sqlAnggota = "INSERT INTO anggota_grup (id_grup, id_pengguna, peran) "
                + "VALUES (?, ?, 'Admin')";
        String sqlKategori = "INSERT INTO kategori (id_grup, nama_kategori, jenis) VALUES "
                + "(?, 'Kas Masuk', 'Pemasukan'), "
                + "(?, 'Iuran Tambahan', 'Pemasukan'), "
                + "(?, 'Operasional Kelas', 'Pengeluaran'), "
                + "(?, 'Perlengkapan', 'Pengeluaran')";

        try (Connection conn = database.connect()) {
            boolean autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                int idGrup;
                try (PreparedStatement ps = conn.prepareStatement(sqlGrup)) {
                    ps.setString(1, grup.getNamaGrup());
                    ps.setString(2, grup.getKodeGrup());
                    ps.setString(3, grup.getDeskripsi());
                    ps.setString(4, grup.getInfoPembayaran());
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        idGrup = rs.getInt("id");
                        grup.setId(idGrup);
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlAnggota)) {
                    ps.setInt(1, idGrup);
                    ps.setInt(2, idPengguna);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlKategori)) {
                    for (int i = 1; i <= 4; i++) {
                        ps.setInt(i, idGrup);
                    }
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommit);
            }
        }
    }

    @Override
    public void gabungGrup(String kodeGrup, int idPengguna) throws SQLException {
        String sql = "INSERT INTO anggota_grup (id_grup, id_pengguna, peran) "
                + "SELECT id, ?, 'Anggota' FROM grup WHERE kode_grup = ?";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPengguna);
            ps.setString(2, kodeGrup);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Kode grup tidak ditemukan.");
            }
        }
    }

    @Override
    public void ubahGrup(Grup grup) throws SQLException {
        String sql = "UPDATE grup SET nama_grup = ?, deskripsi = ?, info_pembayaran = ? WHERE id = ?";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, grup.getNamaGrup());
            ps.setString(2, grup.getDeskripsi());
            ps.setString(3, grup.getInfoPembayaran());
            ps.setInt(4, grup.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public ArrayList<AnggotaGrup> getAnggota(int idGrup) throws SQLException {
        ArrayList<AnggotaGrup> daftar = new ArrayList<>();
        String sql = "SELECT ag.id, ag.id_grup, ag.id_pengguna, p.nama, ag.peran "
                + "FROM anggota_grup ag JOIN pengguna p ON ag.id_pengguna = p.id "
                + "WHERE ag.id_grup = ? ORDER BY ag.id";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idGrup);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AnggotaGrup anggota = new AnggotaGrup(
                            rs.getInt("id_grup"),
                            rs.getInt("id_pengguna"),
                            rs.getString("nama"),
                            rs.getString("peran"));
                    anggota.setId(rs.getInt("id"));
                    daftar.add(anggota);
                }
            }
        }
        return daftar;
    }

    @Override
    public void ubahPeran(int idAnggotaGrup, String peran) throws SQLException {
        String sql = "UPDATE anggota_grup SET peran = CAST(? AS peran_enum) WHERE id = ?";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, peran);
            ps.setInt(2, idAnggotaGrup);
            ps.executeUpdate();
        }
    }

    @Override
    public void hapusAnggota(int idAnggotaGrup) throws SQLException {
        String sql = "DELETE FROM anggota_grup WHERE id = ?";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAnggotaGrup);
            ps.executeUpdate();
        }
    }

    @Override
    public void hapusGrup(int idGrup) throws SQLException {
        String sqlHapusTransaksi = "DELETE FROM transaksi WHERE id_grup = ?";
        String sqlHapusGrup = "DELETE FROM grup WHERE id = ?";
        try (Connection conn = database.connect()) {
            boolean autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlHapusTransaksi)) {
                    ps.setInt(1, idGrup);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlHapusGrup)) {
                    ps.setInt(1, idGrup);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommit);
            }
        }
    }

    private Grup ambilGrup(ResultSet rs) throws SQLException {
        Grup grup = new Grup();
        grup.setId(rs.getInt("id"));
        grup.setNamaGrup(rs.getString("nama_grup"));
        grup.setKodeGrup(rs.getString("kode_grup"));
        grup.setDeskripsi(rs.getString("deskripsi"));
        grup.setInfoPembayaran(rs.getString("info_pembayaran"));
        Timestamp waktu = rs.getTimestamp("dibuat_pada");
        if (waktu != null) {
            grup.setDibuatPada(waktu.toLocalDateTime());
        }
        return grup;
    }
}
