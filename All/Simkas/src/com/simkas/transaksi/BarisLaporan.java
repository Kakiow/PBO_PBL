package com.simkas.transaksi;

import java.time.LocalDate;

public class BarisLaporan {
    private final long idTransaksi;
    private final String jenisTransaksi;
    private final String namaKategori;
    private final long jumlah;
    private final LocalDate tanggal;
    private final String keterangan;

    public BarisLaporan(Transaksi transaksi) {
        this.idTransaksi = transaksi.getIdTransaksi();
        this.jenisTransaksi = transaksi.getJenis();
        this.namaKategori = transaksi.getKategori().getNamaKategori();
        this.jumlah = transaksi.getJumlah();
        this.tanggal = transaksi.getTanggal();
        this.keterangan = transaksi.getKeterangan();
    }

    public long getIdTransaksi() {
        return idTransaksi;
    }

    public String getJenisTransaksi() {
        return jenisTransaksi;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public long getJumlah() {
        return jumlah;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public String getKeterangan() {
        return keterangan;
    }
}
