package com.simkas.cli;

import com.simkas.auth.Pengguna;
import com.simkas.grouping.Grup;
import com.simkas.grouping.Peran;

public class SesiAplikasi {
    private Pengguna pengguna;
    private Grup grup;
    private Peran peran;

    public Pengguna getPengguna() {
        return pengguna;
    }

    public void setPengguna(Pengguna pengguna) {
        this.pengguna = pengguna;
    }

    public Grup getGrup() {
        return grup;
    }

    public Peran getPeran() {
        return peran;
    }

    public void pilihGrup(Grup grup, Peran peran) {
        this.grup = grup;
        this.peran = peran;
    }

    public void bersihkanGrup() {
        this.grup = null;
        this.peran = null;
    }

    public void logout() {
        this.pengguna = null;
        bersihkanGrup();
    }
}
