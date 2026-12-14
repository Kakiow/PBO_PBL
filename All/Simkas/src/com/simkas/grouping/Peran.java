package com.simkas.grouping;

public abstract class Peran {
    private final String namaPeran;

    public Peran(String namaPeran) {
        this.namaPeran = namaPeran;
    }

    public String getNamaPeran() {
        return namaPeran;
    }

    public abstract boolean bolehKelolaGrup();

    public abstract boolean bolehKelolaAnggota();

    public abstract boolean bolehKelolaKeuangan();

    public abstract boolean bolehLihatLaporan();
}
