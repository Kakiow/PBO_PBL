package com.simkas.pembayaran;

import com.simkas.config.Database;
import com.simkas.laporan.Format;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class PembayaranRepositoryDB implements PembayaranRepository {
    private static final String SELECT_BASE =
            "SELECT p.id, p.id_tagihan_anggota, p.jumlah, p.metode_pembayaran::text AS metode, "
            + "p.tanggal_pembayaran, p.berkas_bukti, p.status::text AS status, "
            + "p.catatan, pemohon.nama AS nama_anggota, t.judul AS judul_tagihan, "
            + "verif.nama AS nama_verifikator "
            + "FROM pembayaran p "
            + "JOIN tagihan_anggota ta ON ta.id = p.id_tagihan_anggota "
            + "JOIN tagihan t ON t.id = ta.id_tagihan "
            + "JOIN pengguna pemohon ON pemohon.id = ta.id_pengguna "
            + "LEFT JOIN pengguna verif ON verif.id = p.diverifikasi_oleh ";

    private final Database database;
    private final int idGrup;
    private final int idPengguna;

    public PembayaranRepositoryDB(Database database, int idGrup, int idPengguna) {
        if (database == null) {
            throw new IllegalArgumentException("Database wajib diberikan.");
        }
        this.database = database;
        this.idGrup = idGrup;
        this.idPengguna = idPengguna;
    }

    @Override
    public String getNamaGrup() {
        String sql = "SELECT nama_grup FROM grup WHERE id = ?";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idGrup);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("nama_grup") : "Grup #" + idGrup;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membaca nama grup: " + e.getMessage(), e);
        }
    }

    @Override
    public String getInfoPembayaranGrup() {
        String sql = "SELECT info_pembayaran FROM grup WHERE id = ?";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idGrup);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String info = rs.getString("info_pembayaran");
                    return (info == null || info.isBlank()) ? "Belum diatur" : info;
                }
                return "Belum diatur";
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membaca info pembayaran grup: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean sudahAdaPembayaranAktif(String namaAnggota, String judulTagihan) {
        String sql = "SELECT COUNT(*) FROM tagihan_anggota ta "
                + "JOIN tagihan t ON t.id = ta.id_tagihan "
                + "WHERE t.id_grup = ? AND ta.id_pengguna = ? AND LOWER(t.judul) = LOWER(?) "
                + "AND ta.status IN ('Menunggu', 'Lunas')";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idGrup);
            ps.setInt(2, idPengguna);
            ps.setString(3, judulTagihan.trim());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memeriksa status tagihan: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean sudahAdaPembayaranAktif(long idTagihanAnggota) {
        String sql = "SELECT COUNT(*) FROM tagihan_anggota ta "
                + "JOIN tagihan t ON t.id = ta.id_tagihan "
                + "WHERE ta.id = ? AND t.id_grup = ? AND ta.id_pengguna = ? "
                + "AND ta.status IN ('Menunggu', 'Lunas')";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idTagihanAnggota);
            ps.setInt(2, idGrup);
            ps.setInt(3, idPengguna);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal memeriksa status tagihan: " + e.getMessage(), e);
        }
    }

    @Override
    public void simpan(Pembayaran pembayaran) {
        String sqlLockById = "SELECT ta.id, ta.status::text AS status FROM tagihan_anggota ta "
                + "JOIN tagihan t ON t.id = ta.id_tagihan "
                + "WHERE ta.id = ? AND t.id_grup = ? AND ta.id_pengguna = ? FOR UPDATE OF ta";
        String sqlLockByTitle = "SELECT ta.id, ta.status::text AS status FROM tagihan_anggota ta "
                + "JOIN tagihan t ON t.id = ta.id_tagihan "
                + "WHERE t.id_grup = ? AND ta.id_pengguna = ? AND LOWER(t.judul) = LOWER(?) "
                + "ORDER BY ta.id DESC LIMIT 1 FOR UPDATE OF ta";
        String sqlInsert = "INSERT INTO pembayaran "
                + "(id_tagihan_anggota, jumlah, metode_pembayaran, tanggal_pembayaran, berkas_bukti, status) "
                + "VALUES (?, ?, CAST(? AS metode_pembayaran_enum), ?, ?, 'Menunggu') RETURNING id";
        String sqlUpdateTa = "UPDATE tagihan_anggota SET status = 'Menunggu' WHERE id = ?";

        try (Connection conn = database.connect()) {
            boolean autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                long idTagihanAnggota = lockAndValidateTagihanAnggota(conn, pembayaran, sqlLockById, sqlLockByTitle);
                long idBaru;
                try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                    ps.setLong(1, idTagihanAnggota);
                    ps.setBigDecimal(2, BigDecimal.valueOf(pembayaran.getJumlah()));
                    ps.setString(3, pembayaran.getNamaMetode());
                    ps.setTimestamp(4, Timestamp.valueOf(pembayaran.getTanggalPembayaran()));
                    ps.setString(5, pembayaran.getBerkasBukti());
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        idBaru = rs.getLong("id");
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdateTa)) {
                    ps.setLong(1, idTagihanAnggota);
                    ps.executeUpdate();
                }

                conn.commit();
                pembayaran.setIdPembayaran(idBaru);
                pembayaran.setIdTagihanAnggota(idTagihanAnggota);
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommit);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan pembayaran: " + e.getMessage(), e);
        }
    }

    private long lockAndValidateTagihanAnggota(
            Connection conn,
            Pembayaran pembayaran,
            String sqlLockById,
            String sqlLockByTitle) throws SQLException {
        boolean byId = pembayaran.getIdTagihanAnggota() > 0;
        String sql = byId ? sqlLockById : sqlLockByTitle;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (byId) {
                ps.setLong(1, pembayaran.getIdTagihanAnggota());
                ps.setInt(2, idGrup);
                ps.setInt(3, idPengguna);
            } else {
                ps.setInt(1, idGrup);
                ps.setInt(2, idPengguna);
                ps.setString(3, pembayaran.getJudulTagihan());
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException(
                            "Tagihan tidak ditemukan atau bukan milik akun Anda di grup ini.");
                }
                String status = rs.getString("status");
                if ("Menunggu".equals(status) || "Lunas".equals(status)) {
                    throw new IllegalStateException(
                            "Tagihan ini sudah dibayar atau sedang menunggu verifikasi.");
                }
                return rs.getLong("id");
            }
        }
    }

    @Override
    public Pembayaran cariById(long idPembayaran) {
        String sql = SELECT_BASE + "WHERE t.id_grup = ? AND p.id = ?";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idGrup);
            ps.setLong(2, idPembayaran);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? PembayaranMapper.mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mencari pembayaran: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Pembayaran> ambilAntreanMenunggu() {
        return queryList(SELECT_BASE + "WHERE t.id_grup = ? AND p.status = 'Menunggu' ORDER BY p.id ASC", false);
    }

    @Override
    public List<Pembayaran> ambilRiwayat() {
        return queryList(SELECT_BASE + "WHERE t.id_grup = ? AND p.status <> 'Menunggu' ORDER BY p.id DESC", false);
    }

    @Override
    public List<Pembayaran> ambilRiwayatPengguna() {
        return queryList(SELECT_BASE + "WHERE t.id_grup = ? AND ta.id_pengguna = ? ORDER BY p.id DESC", true);
    }

    @Override
    public boolean sudahTercatatDiKas(long idPembayaran) {
        String sql = "SELECT COUNT(*) FROM transaksi WHERE id_pembayaran = ?";
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idPembayaran);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal cek log kas: " + e.getMessage(), e);
        }
    }

    @Override
    public void setujuiDenganKas(Pembayaran pembayaran, String namaVerifikator) {
        String sqlUpdatePembayaran = "UPDATE pembayaran SET status = 'Disetujui', diverifikasi_oleh = ?, "
                + "diverifikasi_pada = CURRENT_TIMESTAMP, catatan = NULL "
                + "WHERE id = ? AND status = 'Menunggu'";
        String sqlCariPemohon = "SELECT ta.id_pengguna, ta.id AS id_ta, t.judul "
                + "FROM pembayaran p JOIN tagihan_anggota ta ON ta.id = p.id_tagihan_anggota "
                + "JOIN tagihan t ON t.id = ta.id_tagihan WHERE p.id = ?";
        String sqlUpdateTa = "UPDATE tagihan_anggota SET status = 'Lunas' WHERE id = ?";
        String sqlCariKategori = "SELECT id FROM kategori WHERE id_grup = ? AND jenis = 'Pemasukan' "
                + "ORDER BY CASE WHEN LOWER(nama_kategori) = 'kas masuk' THEN 0 ELSE 1 END, id ASC LIMIT 1";
        String sqlInsertTransaksi = "INSERT INTO transaksi "
                + "(id_grup, id_pengguna, id_kategori, id_pembayaran, jenis, jumlah, tanggal_transaksi, deskripsi) "
                + "VALUES (?, ?, ?, ?, 'Pemasukan', ?, ?, ?)";

        try (Connection conn = database.connect()) {
            boolean autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdatePembayaran)) {
                    ps.setInt(1, idPengguna);
                    ps.setLong(2, pembayaran.getIdPembayaran());
                    if (ps.executeUpdate() == 0) {
                        throw new IllegalStateException("Pembayaran sudah diproses sebelumnya.");
                    }
                }
                long idPemohon;
                long idTa;
                String judulTagihan;
                try (PreparedStatement ps = conn.prepareStatement(sqlCariPemohon)) {
                    ps.setLong(1, pembayaran.getIdPembayaran());
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        idPemohon = rs.getLong("id_pengguna");
                        idTa = rs.getLong("id_ta");
                        judulTagihan = rs.getString("judul");
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdateTa)) {
                    ps.setLong(1, idTa);
                    ps.executeUpdate();
                }
                long idKategori;
                try (PreparedStatement ps = conn.prepareStatement(sqlCariKategori)) {
                    ps.setInt(1, idGrup);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalStateException("Kategori pemasukan untuk grup tidak ditemukan.");
                        }
                        idKategori = rs.getLong("id");
                    }
                }
                String deskripsi = "Pembayaran #" + pembayaran.getIdPembayaran() + " - "
                        + judulTagihan + " (" + pembayaran.getNamaAnggota() + ", "
                        + pembayaran.getNamaMetode() + ") disetujui oleh " + namaVerifikator;
                try (PreparedStatement ps = conn.prepareStatement(sqlInsertTransaksi)) {
                    ps.setInt(1, idGrup);
                    ps.setLong(2, idPemohon);
                    ps.setLong(3, idKategori);
                    ps.setLong(4, pembayaran.getIdPembayaran());
                    ps.setBigDecimal(5, BigDecimal.valueOf(pembayaran.getJumlah()));
                    ps.setDate(6, Date.valueOf(Format.hariIni()));
                    ps.setString(7, deskripsi);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommit);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyetujui pembayaran: " + e.getMessage(), e);
        }
    }

    @Override
    public void tolakDanPerbarui(Pembayaran pembayaran) {
        String sqlUpdatePembayaran = "UPDATE pembayaran SET status = 'Ditolak', diverifikasi_oleh = ?, "
                + "diverifikasi_pada = CURRENT_TIMESTAMP, catatan = ? "
                + "WHERE id = ? AND status = 'Menunggu'";
        String sqlUpdateTa = "UPDATE tagihan_anggota SET status = 'Ditolak' "
                + "WHERE id = (SELECT id_tagihan_anggota FROM pembayaran WHERE id = ?)";
        try (Connection conn = database.connect()) {
            boolean autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdatePembayaran)) {
                    ps.setInt(1, idPengguna);
                    ps.setString(2, pembayaran.getCatatanPenolakan());
                    ps.setLong(3, pembayaran.getIdPembayaran());
                    if (ps.executeUpdate() == 0) {
                        throw new IllegalStateException("Pembayaran sudah diproses sebelumnya.");
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdateTa)) {
                    ps.setLong(1, pembayaran.getIdPembayaran());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommit);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menolak pembayaran: " + e.getMessage(), e);
        }
    }

    private List<Pembayaran> queryList(String sql, boolean filterUser) {
        List<Pembayaran> hasil = new ArrayList<>();
        try (Connection conn = database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idGrup);
            if (filterUser) {
                ps.setInt(2, idPengguna);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(PembayaranMapper.mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal mengambil data pembayaran: " + e.getMessage(), e);
        }
        return hasil;
    }
}
