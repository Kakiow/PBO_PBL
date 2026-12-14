package com.simkas.grouping;

public class Anggota extends Peran {
    public Anggota() {
        super("Anggota");
    }

    @Override
    public boolean bolehKelolaGrup() {
        return false;
    }

    @Override
    public boolean bolehKelolaAnggota() {
        return false;
    }

    @Override
    public boolean bolehKelolaKeuangan() {
        return false;
    }

    @Override
    public boolean bolehLihatLaporan() {
        return false;
    }
}
