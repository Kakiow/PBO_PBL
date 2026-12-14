package com.simkas.transaksi;

import java.time.LocalDate;

public abstract class Transaksi {
    private long idTransaksi;
    private KategoriTransaksi kategori;
    private long jumlah;
    private LocalDate tanggal;
    private String keterangan;

    public Transaksi(KategoriTransaksi kategori, long jumlah, LocalDate tanggal, String keterangan) {
        this.kategori = kategori;
        this.jumlah = jumlah;
        this.tanggal = tanggal;
        this.keterangan = keterangan;
    }

    public Transaksi(long idTransaksi, KategoriTransaksi kategori, long jumlah, LocalDate tanggal, String keterangan) {
        this.idTransaksi = idTransaksi;
        this.kategori = kategori;
        this.jumlah = jumlah;
        this.tanggal = tanggal;
        this.keterangan = keterangan;
    }

    public abstract String getJenis();

    public long getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(long idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public KategoriTransaksi getKategori() {
        return kategori;
    }

    public void setKategori(KategoriTransaksi kategori) {
        this.kategori = kategori;
    }

    public long getJumlah() {
        return jumlah;
    }

    public void setJumlah(long jumlah) {
        this.jumlah = jumlah;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    @Override
    public String toString() {
        return "[" + idTransaksi + "] " + tanggal + " | " + getJenis()
                + " | " + (kategori != null ? kategori.getNamaKategori() : "-")
                + " | Rp " + jumlah + " | " + (keterangan == null ? "" : keterangan);
    }
}
