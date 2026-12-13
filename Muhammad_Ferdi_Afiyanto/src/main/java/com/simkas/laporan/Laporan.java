package com.simkas.laporan;

import java.util.Collections;
import java.util.List;

/** Hasil lengkap satu laporan: kop, ringkasan, dan baris transaksi. */
public class Laporan {

    private final Grup grup;
    private final Meta meta;
    private final Ringkasan ringkasan;
    private final List<Transaksi> baris;
    private final String mulai;
    private final String selesai;

    public Laporan(Grup grup, Meta meta, Ringkasan ringkasan, List<Transaksi> baris,
                   String mulai, String selesai) {
        this.grup = grup;
        this.meta = meta;
        this.ringkasan = ringkasan;
        this.baris = Collections.unmodifiableList(baris);
        this.mulai = mulai;
        this.selesai = selesai;
    }

    public Grup getGrup() {
        return grup;
    }

    public Meta getMeta() {
        return meta;
    }

    public Ringkasan getRingkasan() {
        return ringkasan;
    }

    public List<Transaksi> getBaris() {
        return baris;
    }

    public String getMulai() {
        return mulai;
    }

    public String getSelesai() {
        return selesai;
    }

    public String getNamaBerkas(String ekstensi) {
        return Format.namaBerkas(grup.getNama(), mulai, selesai, ekstensi);
    }
}
