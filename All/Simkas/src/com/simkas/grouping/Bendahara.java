package com.simkas.grouping;

public class Bendahara extends Peran {
    public Bendahara() {
        super("Bendahara");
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
        return true;
    }

    @Override
    public boolean bolehLihatLaporan() {
        return true;
    }
}
