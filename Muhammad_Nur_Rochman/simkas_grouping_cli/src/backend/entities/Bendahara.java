package backend.entities;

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
}
