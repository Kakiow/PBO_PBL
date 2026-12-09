package backend.entities;

public abstract class Peran {

    private String namaPeran;

    public Peran(String namaPeran) {
        this.namaPeran = namaPeran;
    }

    public String getNamaPeran() {
        return namaPeran;
    }

    public abstract boolean bolehKelolaGrup();

    public abstract boolean bolehKelolaAnggota();
}
