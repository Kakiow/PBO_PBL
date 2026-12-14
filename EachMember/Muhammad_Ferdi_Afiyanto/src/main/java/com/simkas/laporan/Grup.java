package com.simkas.laporan;

/** Grup kas pemilik laporan. */
public class Grup {

    private final long id;
    private final String nama;

    public Grup(long id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    public long getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    @Override
    public String toString() {
        return nama;
    }
}
