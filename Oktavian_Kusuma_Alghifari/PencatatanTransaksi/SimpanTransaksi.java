package Oktavian_Kusuma_Alghifari.PencatatanTransaksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class SimpanTransaksi implements IPenyimpananTransaksi {
    private Connection koneksi;

    public SimpanTransaksi(Connection koneksi) {
        this.koneksi = koneksi;
    }

    @Override
    public boolean simpan(Transaksi transaksi) {
        String sql = "INSERT INTO transaksi " + "(id_kategori, jenis_transaksi, jumlah, tanggal, keterangan) " + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = koneksi.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, transaksi.getKategori().getIdKategori());
            ps.setString(2, transaksi.getJenis());
            ps.setLong(3, transaksi.getJumlah());
            ps.setDate(4, java.sql.Date.valueOf(transaksi.getTanggal()));
            ps.setString(5, transaksi.getKeterangan());

            int hasil = ps.executeUpdate();

            if (hasil > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        transaksi.setIdTransaksi(rs.getLong(1));
                    }
                }
                return true;
            }

            return false;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal simpan transaksi: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean hapus(long idTransaksi) {
        String sql = "DELETE FROM transaksi WHERE id_transaksi = ?";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setLong(1, idTransaksi);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal hapus transaksi: " + e.getMessage(), e);
        }
    }

    @Override
    public ArrayList<Transaksi> tampilkanSemua() {
        ArrayList<Transaksi> daftarTransaksi = new ArrayList<>();
        String sql = "SELECT t.*, " + "k.nama_kategori, " + "k.jenis_transaksi AS jenis_kategori " + "FROM transaksi t " + "JOIN kategori_transaksi k " + "ON t.id_kategori = k.id_kategori " + "ORDER BY t.id_transaksi";

        try (PreparedStatement ps = koneksi.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                KategoriTransaksi kategori = new KategoriTransaksi(rs.getLong("id_kategori"), rs.getString("nama_kategori"), rs.getString("jenis_kategori"));
                Transaksi transaksi = buatObjek(rs, kategori);
                daftarTransaksi.add(transaksi);
            }
            return daftarTransaksi;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal tampilkan transaksi: " + e.getMessage(), e);
        }
    }

    @Override
    public Transaksi cariBerdasarkanId(long idTransaksi) {
        String sql = "SELECT t.*, " + "k.nama_kategori, " + "k.jenis_transaksi AS jenis_kategori " + "FROM transaksi t " + "JOIN kategori_transaksi k " + "ON t.id_kategori = k.id_kategori " + "WHERE t.id_transaksi = ?";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setLong(1, idTransaksi);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    KategoriTransaksi kategori = new KategoriTransaksi(rs.getLong("id_kategori"), rs.getString("nama_kategori"), rs.getString("jenis_kategori"));
                    return buatObjek(rs, kategori);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari transaksi: " + e.getMessage(), e);
        }
    }

    private Transaksi buatObjek(ResultSet rs, KategoriTransaksi kategori)
    throws SQLException {
        long id = rs.getLong("id_transaksi");
        long jumlah = rs.getLong("jumlah");
        java.time.LocalDate tanggal = rs.getDate("tanggal").toLocalDate();
        String keterangan = rs.getString("keterangan");
        String jenis = rs.getString("jenis_transaksi");
        if (jenis.equals("Pemasukan")) {
            return new TransaksiPemasukan(id, kategori, jumlah, tanggal, keterangan);
        } else if (jenis.equals("Pengeluaran")) {
            return new TransaksiPengeluaran(id, kategori, jumlah, tanggal, keterangan);
        }
        throw new SQLException("Jenis transaksi tidak dikenal: " + jenis);
    }

    @Override
    public boolean ubah(Transaksi transaksi) {
        String sql = "UPDATE transaksi SET " + "id_kategori = ?, " + "jenis_transaksi = ?, " + "jumlah = ?, " + "tanggal = ?, " + "keterangan = ? " + "WHERE id_transaksi = ?";

        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setLong(1, transaksi.getKategori().getIdKategori());
            ps.setString(2, transaksi.getJenis());
            ps.setLong(3, transaksi.getJumlah());
            ps.setDate(4, java.sql.Date.valueOf(transaksi.getTanggal()));
            ps.setString(5, transaksi.getKeterangan());
            ps.setLong(6, transaksi.getIdTransaksi());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Gagal ubah transaksi: " + e.getMessage(), e);
        }
    }

    @Override
    public ArrayList<KategoriTransaksi> tampilkanSemuaKategori() {
        ArrayList<KategoriTransaksi> daftarKategori = new ArrayList<>();
        String sql = "SELECT *FROM kategori_transaksi ORDER BY id_kategori";

        try (PreparedStatement ps =koneksi.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                KategoriTransaksi kategori = new KategoriTransaksi(rs.getLong("id_kategori"), rs.getString("nama_kategori"), rs.getString("jenis_transaksi"));
                daftarKategori.add(kategori);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menampilkan kategori: " + e.getMessage(), e);
        }
        return daftarKategori;
    }
}
