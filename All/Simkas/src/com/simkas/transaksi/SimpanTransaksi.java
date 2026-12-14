package com.simkas.transaksi;

import com.simkas.config.Database;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class SimpanTransaksi implements IPenyimpananTransaksi {
    private final Database database;
    private final int idGrup;
    private final int idPengguna;

    public SimpanTransaksi(Database database, int idGrup, int idPengguna) {
        if (database == null) {
            throw new IllegalArgumentException("Database wajib diberikan.");
        }
        this.database = database;
        this.idGrup = idGrup;
        this.idPengguna = idPengguna;
    }

    @Override
    public boolean simpan(Transaksi transaksi) {
        String sql = "INSERT INTO transaksi "
                + "(id_grup, id_pengguna, id_kategori, id_pembayaran, jenis, jumlah, tanggal_transaksi, deskripsi) "
                + "VALUES (?, ?, ?, NULL, CAST(? AS jenis_kas_enum), ?, ?, ?) RETURNING id";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idGrup);
            ps.setInt(2, idPengguna);
            ps.setLong(3, transaksi.getKategori().getIdKategori());
            ps.setString(4, transaksi.getJenis());
            ps.setBigDecimal(5, BigDecimal.valueOf(transaksi.getJumlah()));
            ps.setDate(6, Date.valueOf(transaksi.getTanggal()));
            ps.setString(7, transaksi.getKeterangan());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    transaksi.setIdTransaksi(rs.getLong("id"));
                    return true;
                }
            }
            return false;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal simpan transaksi: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean hapus(long idTransaksi) {
        cekBukanTransaksiPembayaran(idTransaksi);
        String sql = "DELETE FROM transaksi WHERE id = ? AND id_grup = ? AND id_pembayaran IS NULL";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idTransaksi);
            ps.setInt(2, idGrup);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal hapus transaksi: " + e.getMessage(), e);
        }
    }

    @Override
    public ArrayList<Transaksi> tampilkanSemua() {
        ArrayList<Transaksi> daftar = new ArrayList<>();
        String sql = "SELECT t.id, t.id_kategori, t.jenis::text AS jenis, t.jumlah, "
                + "t.tanggal_transaksi, t.deskripsi, k.nama_kategori, k.jenis::text AS jenis_kategori "
                + "FROM transaksi t "
                + "JOIN kategori k ON t.id_kategori = k.id "
                + "WHERE t.id_grup = ? "
                + "ORDER BY t.tanggal_transaksi DESC, t.id DESC";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idGrup);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    KategoriTransaksi kat = new KategoriTransaksi(
                            rs.getLong("id_kategori"),
                            rs.getString("nama_kategori"),
                            rs.getString("jenis_kategori"));
                    daftar.add(buatObjek(rs, kat));
                }
            }
            return daftar;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal tampilkan transaksi: " + e.getMessage(), e);
        }
    }

    @Override
    public Transaksi cariBerdasarkanId(long idTransaksi) {
        String sql = "SELECT t.id, t.id_kategori, t.jenis::text AS jenis, t.jumlah, "
                + "t.tanggal_transaksi, t.deskripsi, k.nama_kategori, k.jenis::text AS jenis_kategori "
                + "FROM transaksi t "
                + "JOIN kategori k ON t.id_kategori = k.id "
                + "WHERE t.id = ? AND t.id_grup = ?";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idTransaksi);
            ps.setInt(2, idGrup);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    KategoriTransaksi kat = new KategoriTransaksi(
                            rs.getLong("id_kategori"),
                            rs.getString("nama_kategori"),
                            rs.getString("jenis_kategori"));
                    return buatObjek(rs, kat);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mencari transaksi: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean ubah(Transaksi transaksi) {
        cekBukanTransaksiPembayaran(transaksi.getIdTransaksi());
        String sql = "UPDATE transaksi SET id_kategori = ?, jenis = CAST(? AS jenis_kas_enum), "
                + "jumlah = ?, tanggal_transaksi = ?, deskripsi = ? "
                + "WHERE id = ? AND id_grup = ? AND id_pembayaran IS NULL";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, transaksi.getKategori().getIdKategori());
            ps.setString(2, transaksi.getJenis());
            ps.setBigDecimal(3, BigDecimal.valueOf(transaksi.getJumlah()));
            ps.setDate(4, Date.valueOf(transaksi.getTanggal()));
            ps.setString(5, transaksi.getKeterangan());
            ps.setLong(6, transaksi.getIdTransaksi());
            ps.setInt(7, idGrup);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal ubah transaksi: " + e.getMessage(), e);
        }
    }

    @Override
    public ArrayList<KategoriTransaksi> tampilkanSemuaKategori() {
        ArrayList<KategoriTransaksi> daftar = new ArrayList<>();
        String sql = "SELECT id, nama_kategori, jenis::text AS jenis FROM kategori "
                + "WHERE id_grup = ? ORDER BY id";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idGrup);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new KategoriTransaksi(
                            rs.getLong("id"),
                            rs.getString("nama_kategori"),
                            rs.getString("jenis")));
                }
            }
            return daftar;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menampilkan kategori: " + e.getMessage(), e);
        }
    }

    private void cekBukanTransaksiPembayaran(long idTransaksi) {
        String sql = "SELECT id_pembayaran FROM transaksi WHERE id = ? AND id_grup = ?";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idTransaksi);
            ps.setInt(2, idGrup);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getObject("id_pembayaran") != null) {
                    throw new IllegalStateException(
                            "Transaksi berasal dari pembayaran terverifikasi dan tidak dapat diubah/dihapus manual.");
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memeriksa transaksi: " + e.getMessage(), e);
        }
    }

    private Transaksi buatObjek(ResultSet rs, KategoriTransaksi kategori) throws SQLException {
        long id = rs.getLong("id");
        long jumlah = rs.getBigDecimal("jumlah").longValue();
        LocalDate tanggal = rs.getObject("tanggal_transaksi", LocalDate.class);
        String keterangan = rs.getString("deskripsi");
        String jenis = rs.getString("jenis");
        if ("Pemasukan".equals(jenis)) {
            return new TransaksiPemasukan(id, kategori, jumlah, tanggal, keterangan);
        }
        if ("Pengeluaran".equals(jenis)) {
            return new TransaksiPengeluaran(id, kategori, jumlah, tanggal, keterangan);
        }
        throw new SQLException("Jenis transaksi tidak dikenal: " + jenis);
    }
}
