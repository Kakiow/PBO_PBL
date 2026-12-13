package backend.entities;

public class Pengguna {

    private int id;
    private String nama;
    private String email;
    private String hashKataSandi;
    private boolean aktif;

    public Pengguna(int id, String nama, String email,
            String hashKataSandi, boolean aktif) {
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
