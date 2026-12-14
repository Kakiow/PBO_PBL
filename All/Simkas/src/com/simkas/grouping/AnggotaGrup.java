package com.simkas.grouping;

public class AnggotaGrup {
    private int id;
    private int idGrup;
    private int idPengguna;
    private String namaPengguna;
    private String peran;

    public AnggotaGrup() {
    }

    public AnggotaGrup(int idGrup, int idPengguna, String namaPengguna, String peran) {
        this.idGrup = idGrup;
        this.idPengguna = idPengguna;
        this.namaPengguna = namaPengguna;
        this.peran = peran;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdGrup() {
        return idGrup;
    }

    public void setIdGrup(int idGrup) {
        this.idGrup = idGrup;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        this.idPengguna = idPengguna;
    }

    public String getNamaPengguna() {
        return namaPengguna;
    }

    public void setNamaPengguna(String namaPengguna) {
        this.namaPengguna = namaPengguna;
    }

    public String getPeran() {
        return peran;
    }

    public void setPeran(String peran) {
        this.peran = peran;
    }
}
