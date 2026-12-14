package com.simkas.auth;

public class Pengguna {
    private final int id;
    private final String nama;
    private final String email;
    private final String hashKataSandi;
    private final boolean aktif;

    public Pengguna(int id, String nama, String email, String hashKataSandi, boolean aktif) {
        this.id = id;
        this.nama = nama;
        this.email = email;
        this.hashKataSandi = hashKataSandi;
        this.aktif = aktif;
    }

    public int getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getEmail() {
        return email;
    }

    public String getHashKataSandi() {
        return hashKataSandi;
    }

    public boolean isAktif() {
        return aktif;
    }
}
