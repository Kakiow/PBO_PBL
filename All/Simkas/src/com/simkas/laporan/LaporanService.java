package com.simkas.laporan;

import com.simkas.config.Database;
import com.simkas.grouping.Grup;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class LaporanService {
    private static final String SQL = "SELECT t.tanggal_transaksi, k.nama_kategori, t.jenis::text AS jenis, "
            + "t.jumlah, t.deskripsi "
            + "FROM transaksi t JOIN kategori k ON k.id = t.id_kategori "
            + "WHERE t.id_grup = ? AND t.tanggal_transaksi BETWEEN ? AND ? "
            + "ORDER BY t.tanggal_transaksi DESC, t.id DESC";

    private final Database database;

    public LaporanService(Database database) {
        if (database == null) {
            throw new IllegalArgumentException("Database wajib diberikan.");
        }
        this.database = database;
    }

    public Laporan ambil(Grup grup, String mulai, String selesai, String namaUser, String peran)
            throws SQLException {
        if (grup == null) {
            throw new IllegalArgumentException("Tidak ada grup aktif.");
        }
        if (!bolehLihatLaporan(peran)) {
            throw new IllegalArgumentException("Peran " + peran + " tidak memiliki akses ke ekspor laporan.");
        }

        String m = Format.tanggalValid(mulai) ? mulai : Format.hariIni().withDayOfMonth(1).toString();
        String s = Format.tanggalValid(selesai) ? selesai : Format.hariIni().toString();
        if (m.compareTo(s) > 0) {
            throw new IllegalArgumentException("Tanggal mulai tidak boleh setelah tanggal selesai.");
        }

        List<Transaksi> baris = new ArrayList<>();
        Ringkasan ringkasan = new Ringkasan();

        try (Connection conn = database.connect();
             PreparedStatement stmt = conn.prepareStatement(SQL)) {
            stmt.setInt(1, grup.getId());
            stmt.setObject(2, LocalDate.parse(m), java.sql.Types.DATE);
            stmt.setObject(3, LocalDate.parse(s), java.sql.Types.DATE);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Transaksi trx = new Transaksi(
                            rs.getObject("tanggal_transaksi", LocalDate.class),
                            rs.getString("nama_kategori"),
                            rs.getString("jenis"),
                            rs.getBigDecimal("jumlah"),
                            rs.getString("deskripsi"));
                    baris.add(trx);
                    ringkasan.tambah(trx);
                }
            }
        }

        String pencetak = Format.teksAtau(namaUser, "Pengguna");
        LocalDateTime dicetak = Format.sekarang();
        Meta meta = new Meta(
                "Laporan Kas",
                grup.getNamaGrup(),
                Format.tanggalId(LocalDate.parse(m)) + " - " + Format.tanggalId(LocalDate.parse(s)),
                Format.tanggalId(dicetak),
                pencetak + " (" + Format.labelPeran(peran) + ")");
        return new Laporan(grup, meta, ringkasan, baris, m, s);
    }

    private boolean bolehLihatLaporan(String peran) {
        return "Admin".equals(peran) || "Bendahara".equals(peran);
    }

    public static String ringkas(Laporan laporan) {
        return laporan.getBaris().size() + " transaksi | Pemasukan "
                + Format.rupiah(laporan.getRingkasan().getPemasukan())
                + " | Pengeluaran " + Format.rupiah(laporan.getRingkasan().getPengeluaran())
                + " | Saldo " + Format.rupiah(laporan.getRingkasan().getSaldo());
    }
}
