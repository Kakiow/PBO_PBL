package com.simkas.laporan;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Satu baris transaksi pada laporan kas. */
public class Transaksi {

    private final LocalDate tanggalTransaksi;
    private final String namaKategori;
    private final String jenis;
    private final BigDecimal jumlah;
    private final String deskripsi;

    public Transaksi(LocalDate tanggalTransaksi, String namaKategori, String jenis,
                     BigDecimal jumlah, String deskripsi) {
        this.tanggalTransaksi = tanggalTransaksi;
        this.namaKategori = namaKategori;
        this.jenis = jenis;
        this.jumlah = jumlah == null ? BigDecimal.ZERO : jumlah;
        this.deskripsi = deskripsi;
    }

    public LocalDate getTanggalTransaksi() {
        return tanggalTransaksi;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public String getJenis() {
        return jenis;
    }

    public BigDecimal getJumlah() {
        return jumlah;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    /** Deskripsi kosong memakai nama kategori, sama seperti laporan PHP. */
    public String getDeskripsiAtauKategori() {
        return Format.teksAtau(deskripsi, namaKategori == null ? "" : namaKategori);
    }

    public boolean isPemasukan() {
        return "Pemasukan".equalsIgnoreCase(jenis);
    }
}
