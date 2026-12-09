package backend.repositories;

import backend.entities.Grup;
import backend.entities.AnggotaGrup;
import backend.interfaces.GrupRepository;
import java.sql.SQLException;
import java.util.ArrayList;

public class GrupRepositoryContoh implements GrupRepository {

    private ArrayList<Grup> daftarGrup = new ArrayList<>();
    private ArrayList<AnggotaGrup> daftarAnggota = new ArrayList<>();

    public GrupRepositoryContoh() {
        Grup grup = new Grup(
                "Grup Contoh",
                "SIMKAS01",
                "Grup untuk pengujian",
                "Pembayaran kas melalui bendahara"
        );

        grup.setId(1);
        daftarGrup.add(grup);

        AnggotaGrup anggota = new AnggotaGrup(
                1, 1, "Anggota Contoh", "Admin"
        );

        anggota.setId(1);
        daftarAnggota.add(anggota);
    }

    @Override
    public ArrayList<Grup> getGrupPengguna(int idPengguna) {
        return new ArrayList<>(daftarGrup);
    }

    @Override
    public Grup getGrup(int idGrup) {
        for (Grup grup : daftarGrup) {
            if (grup.getId() == idGrup) {
                return grup;
            }
        }
        return null;
    }

    @Override
    public void tambahGrup(Grup grup, int idPengguna) {
        grup.setId(daftarGrup.size() + 1);
        daftarGrup.add(grup);

        AnggotaGrup anggota = new AnggotaGrup(
                grup.getId(), idPengguna, "Pengguna Contoh", "Admin"
        );

        anggota.setId(daftarAnggota.size() + 1);
        daftarAnggota.add(anggota);
    }

    @Override
    public void gabungGrup(String kodeGrup, int idPengguna)
            throws SQLException {

        for (Grup grup : daftarGrup) {
            if (grup.getKodeGrup().equals(kodeGrup)) {

                AnggotaGrup anggota = new AnggotaGrup(
                        grup.getId(),
                        idPengguna,
                        "Pengguna Contoh",
                        "Anggota"
                );

                anggota.setId(daftarAnggota.size() + 1);
                daftarAnggota.add(anggota);
                return;
            }
        }

        throw new SQLException("Kode grup tidak ditemukan.");
    }

    @Override
    public void ubahGrup(Grup grup) {
        for (int i = 0; i < daftarGrup.size(); i++) {
            if (daftarGrup.get(i).getId() == grup.getId()) {
                daftarGrup.set(i, grup);
                return;
            }
        }
    }

    @Override
    public ArrayList<AnggotaGrup> getAnggota(int idGrup) {
        ArrayList<AnggotaGrup> hasil = new ArrayList<>();

        for (AnggotaGrup anggota : daftarAnggota) {
            if (anggota.getIdGrup() == idGrup) {
                hasil.add(anggota);
            }
        }

        return hasil;
    }

    @Override
    public void ubahPeran(int idAnggotaGrup, String peran) {
        for (AnggotaGrup anggota : daftarAnggota) {
            if (anggota.getId() == idAnggotaGrup) {
                anggota.setPeran(peran);
                return;
            }
        }
    }

    @Override
    public void hapusAnggota(int idAnggotaGrup) {
        daftarAnggota.removeIf(
                anggota -> anggota.getId() == idAnggotaGrup
        );
    }

    @Override
    public void hapusGrup(int idGrup) {
        daftarGrup.removeIf(grup -> grup.getId() == idGrup);

        daftarAnggota.removeIf(
                anggota -> anggota.getIdGrup() == idGrup
        );
    }
}
