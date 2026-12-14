package backend.entities;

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
}
