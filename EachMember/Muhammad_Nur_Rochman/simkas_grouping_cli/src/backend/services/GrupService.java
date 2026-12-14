package backend.services;

import backend.entities.Grup;
import backend.entities.AnggotaGrup;
import backend.interfaces.GrupRepository;
import backend.entities.Peran;
import backend.entities.PeranFactory;
import java.sql.SQLException;
import java.util.ArrayList;

public class GrupService {

    private GrupRepository grupRepository;

    public GrupService(GrupRepository grupRepository) {
        this.grupRepository = grupRepository;
    }

    public ArrayList<Grup> tampilkanGrup(int idPengguna)
            throws SQLException {

        return grupRepository.getGrupPengguna(idPengguna);
    }

    public Grup detailGrup(int idGrup) throws SQLException {
        return grupRepository.getGrup(idGrup);
    }

    public void buatGrup(Grup grup, int idPengguna)
            throws SQLException {

        if (grup.getNamaGrup() == null
                || grup.getNamaGrup().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Nama grup harus diisi."
            );
        }

        if (grup.getKodeGrup() == null
                || grup.getKodeGrup().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Kode grup harus diisi."
            );
        }

        grupRepository.tambahGrup(grup, idPengguna);
    }

    public void gabungGrup(String kodeGrup, int idPengguna)
            throws SQLException {

        if (kodeGrup == null || kodeGrup.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Kode grup harus diisi."
            );
        }

        grupRepository.gabungGrup(kodeGrup, idPengguna);
    }

    public void ubahGrup(
            Grup grup,
            int idPengguna
    ) throws SQLException {

        Peran peranPengguna = ambilPeranPengguna(
                grup.getId(),
                idPengguna
        );

        if (!peranPengguna.bolehKelolaGrup()) {
            throw new SecurityException(
                    "Hanya Admin yang boleh mengubah detail grup."
            );
        }

        grupRepository.ubahGrup(grup);
    }

    public ArrayList<AnggotaGrup> tampilkanAnggota(int idGrup)
            throws SQLException {

        return grupRepository.getAnggota(idGrup);
    }

    public void ubahPeran(
            int idGrup,
            int idPengguna,
            int idAnggotaGrup,
            String peran
    ) throws SQLException {

        Peran peranPengguna = ambilPeranPengguna(
                idGrup, idPengguna
        );

        if (!peranPengguna.bolehKelolaAnggota()) {
            throw new SecurityException(
                    "Hanya Admin yang boleh mengubah peran anggota."
            );
        }

        if (peran == null
                || (!peran.equals("Admin")
                && !peran.equals("Bendahara")
                && !peran.equals("Anggota"))) {
            throw new IllegalArgumentException("Peran tidak valid.");
        }

        ArrayList<AnggotaGrup> daftarAnggota
                = grupRepository.getAnggota(idGrup);

        String peranLama = null;
        int jumlahAdmin = 0;

        for (AnggotaGrup anggota : daftarAnggota) {

            if (anggota.getPeran().equals("Admin")) {
                jumlahAdmin++;
            }

            if (anggota.getId() == idAnggotaGrup) {
                peranLama = anggota.getPeran();
            }
        }

        if (peranLama == null) {
            throw new IllegalArgumentException(
                    "Anggota tidak ditemukan dalam grup."
            );
        }

        if (peran.equals("Admin")
                && !peranLama.equals("Admin")
                && jumlahAdmin > 0) {
            throw new IllegalArgumentException(
                    "Grup sudah memiliki Admin."
            );
        }

        if (peranLama.equals("Admin")
                && !peran.equals("Admin")
                && jumlahAdmin <= 1) {
            throw new IllegalArgumentException(
                    "Admin terakhir tidak boleh mengganti perannya."
            );
        }

        grupRepository.ubahPeran(idAnggotaGrup, peran);
    }

    public void keluarkanAnggota(
            int idGrup,
            int idPengguna,
            int idAnggotaGrup
    ) throws SQLException {

        Peran peranPengguna = ambilPeranPengguna(
                idGrup, idPengguna
        );

        if (!peranPengguna.bolehKelolaAnggota()) {
            throw new SecurityException(
                    "Hanya Admin yang boleh mengeluarkan anggota."
            );
        }

        ArrayList<AnggotaGrup> daftarAnggota
                = grupRepository.getAnggota(idGrup);

        String peranTarget = null;
        int jumlahAdmin = 0;

        for (AnggotaGrup anggota : daftarAnggota) {

            if (anggota.getPeran().equals("Admin")) {
                jumlahAdmin++;
            }

            if (anggota.getId() == idAnggotaGrup) {
                peranTarget = anggota.getPeran();
            }
        }

        if (peranTarget == null) {
            throw new IllegalArgumentException(
                    "Anggota tidak ditemukan dalam grup."
            );
        }

        if (peranTarget.equals("Admin") && jumlahAdmin <= 1) {
            throw new IllegalArgumentException(
                    "Admin terakhir tidak boleh dikeluarkan."
            );
        }

        grupRepository.hapusAnggota(idAnggotaGrup);
    }

    public void hapusGrup(
            int idGrup,
            int idPengguna
    ) throws SQLException {

        Peran peranPengguna = ambilPeranPengguna(
                idGrup, idPengguna
        );

        if (!peranPengguna.bolehKelolaGrup()) {
            throw new SecurityException(
                    "Hanya Admin yang boleh menghapus grup."
            );
        }

        grupRepository.hapusGrup(idGrup);
    }

    public boolean bolehKelolaGrup(String namaPeran) {
        Peran peran = PeranFactory.buatPeran(namaPeran);
        return peran.bolehKelolaGrup();
    }

    public boolean bolehKelolaAnggota(String namaPeran) {
        Peran peran = PeranFactory.buatPeran(namaPeran);
        return peran.bolehKelolaAnggota();
    }

    public Peran ambilPeranPengguna(int idGrup, int idPengguna)
            throws SQLException {

        ArrayList<AnggotaGrup> daftarAnggota
                = grupRepository.getAnggota(idGrup);

        for (AnggotaGrup anggota : daftarAnggota) {
            if (anggota.getIdPengguna() == idPengguna) {
                return PeranFactory.buatPeran(anggota.getPeran());
            }
        }

        throw new IllegalArgumentException(
                "Peran pengguna tidak ditemukan dalam grup."
        );
    }
}
