package com.simkas.pembayaran;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TagihanAnggotaItem {
    private final long idTagihanAnggota;
    private final long idTagihan;
    private final String judul;
    private final BigDecimal jumlah;
    private final LocalDate tenggatWaktu;
    private final String deskripsi;
    private final String status;

    public TagihanAnggotaItem(
            long idTagihanAnggota,
            long idTagihan,
            String judul,
            BigDecimal jumlah,
            LocalDate tenggatWaktu,
            String deskripsi,
            String status) {
        this.idTagihanAnggota = idTagihanAnggota;
        this.idTagihan = idTagihan;
        this.judul = judul;
        this.jumlah = jumlah;
        this.tenggatWaktu = tenggatWaktu;
        this.deskripsi = deskripsi;
        this.status = status;
    }

    public long getIdTagihanAnggota() {
        return idTagihanAnggota;
    }

    public long getIdTagihan() {
        return idTagihan;
    }

    public String getJudul() {
        return judul;
    }

    public BigDecimal getJumlah() {
        return jumlah;
    }

    public LocalDate getTenggatWaktu() {
        return tenggatWaktu;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public String getStatus() {
        return status;
    }
}
