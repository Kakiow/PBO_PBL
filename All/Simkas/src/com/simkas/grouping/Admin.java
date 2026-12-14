package com.simkas.grouping;

public class Admin extends Peran {
    public Admin() {
        super("Admin");
    }

    @Override
    public boolean bolehKelolaGrup() {
        return true;
    }

    @Override
    public boolean bolehKelolaAnggota() {
        return true;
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
