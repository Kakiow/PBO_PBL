package com.simkas.laporan;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data contoh untuk mode --demo, dipakai saat database belum tersedia
 * dan untuk memeriksa hasil ekspor PDF/XLSX.
 */
public final class DataDemo {

    private DataDemo() {
    }

    public static Laporan buat() {
        Grup grup = new Grup(1, "Kelas 2G Informatika");
        List<Transaksi> baris = new ArrayList<>();

        String[] kategoriMasuk = {"Iuran Anggota", "Dana Kegiatan", "Donasi"};
        String[] kategoriKeluar = {"Konsumsi Rapat", "Alat Tulis", "Transportasi", "Dekorasi"};

        for (int i = 0; i < 45; i++) {
            LocalDate tanggal = LocalDate.of(2026, 1, 1).plusDays(i * 7L);
            boolean masuk = i % 3 != 1;
            String kategori = masuk ? kategoriMasuk[i % kategoriMasuk.length] : kategoriKeluar[i % kategoriKeluar.length];
            String deskripsi;
            if (i == 5) {
                deskripsi = "Pembelian perlengkapan rapat besar meliputi kertas, spidol, map, dan cetak undangan untuk seluruh anggota kelas";
            } else if (i % 4 == 0) {
                deskripsi = null;
            } else {
                deskripsi = (masuk ? "Setoran " : "Pembayaran ") + kategori.toLowerCase() + " pekan ke-" + (i + 1);
            }
            BigDecimal jumlah = BigDecimal.valueOf((i + 1) * 25000L + (i % 5) * 7500L);
            baris.add(new Transaksi(tanggal, kategori, masuk ? "Pemasukan" : "Pengeluaran", jumlah, deskripsi));
        }

        Ringkasan ringkasan = new Ringkasan();
        for (Transaksi transaksi : baris) {
            ringkasan.tambah(transaksi);
        }

        String mulai = "2026-01-01";
        String selesai = "2026-12-31";
        Meta meta = new Meta(
            "Laporan Kas",
            grup.getNama(),
            Format.tanggalId(LocalDate.parse(mulai)) + " - " + Format.tanggalId(LocalDate.parse(selesai)),
            Format.tanggalId(LocalDateTime.of(2026, 12, 13, 10, 30)),
            "Budi Santoso (Admin / Pengelola)"
        );

        return new Laporan(grup, meta, ringkasan, baris, mulai, selesai);
    }

    public static Laporan buatKosong() {
        Grup grup = new Grup(2, "Grup Tanpa Transaksi");
        String mulai = "2026-12-01";
        String selesai = "2026-12-31";
        Meta meta = new Meta(
            "Laporan Kas",
            grup.getNama(),
            Format.tanggalId(LocalDate.parse(mulai)) + " - " + Format.tanggalId(LocalDate.parse(selesai)),
            Format.tanggalId(LocalDateTime.of(2026, 12, 13, 10, 30)),
            "Budi Santoso (Bendahara)"
        );
        return new Laporan(grup, meta, new Ringkasan(), List.of(), mulai, selesai);
    }
}
