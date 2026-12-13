package com.simkas.laporan;

/** Identitas laporan yang tampil pada kop PDF dan XLSX. */
public class Meta {

    private final String judul;
    private final String grup;
    private final String periode;
    private final String dicetak;
    private final String oleh;

    public Meta(String judul, String grup, String periode, String dicetak, String oleh) {
        this.judul = judul;
        this.grup = grup;
        this.periode = periode;
        this.dicetak = dicetak;
        this.oleh = oleh;
    }

    public String getJudul() {
        return judul;
    }

    public String getGrup() {
        return grup;
    }

    public String getPeriode() {
        return periode;
    }

    public String getDicetak() {
        return dicetak;
    }

    public String getOleh() {
        return oleh;
    }
}
