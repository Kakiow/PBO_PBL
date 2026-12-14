package com.simkas.grouping;

import java.time.LocalDateTime;

public class Grup {
    private int id;
    private String namaGrup;
    private String kodeGrup;
    private String deskripsi;
    private String infoPembayaran;
    private LocalDateTime dibuatPada;

    public Grup() {
    }

    public Grup(String namaGrup, String kodeGrup, String deskripsi, String infoPembayaran) {
        this.namaGrup = namaGrup;
        this.kodeGrup = kodeGrup;
        this.deskripsi = deskripsi;
        this.infoPembayaran = infoPembayaran;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNamaGrup() {
        return namaGrup;
    }

    public void setNamaGrup(String namaGrup) {
        this.namaGrup = namaGrup;
    }

    public String getKodeGrup() {
        return kodeGrup;
    }

    public void setKodeGrup(String kodeGrup) {
        this.kodeGrup = kodeGrup;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public String getInfoPembayaran() {
        return infoPembayaran;
    }

    public void setInfoPembayaran(String infoPembayaran) {
        this.infoPembayaran = infoPembayaran;
    }

    public LocalDateTime getDibuatPada() {
        return dibuatPada;
    }

    public void setDibuatPada(LocalDateTime dibuatPada) {
        this.dibuatPada = dibuatPada;
    }
}
