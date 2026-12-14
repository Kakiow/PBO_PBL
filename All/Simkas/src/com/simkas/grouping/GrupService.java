package com.simkas.grouping;

import java.sql.SQLException;
import java.util.ArrayList;

public class GrupService {
    private final GrupRepository grupRepository;

    public GrupService(GrupRepository grupRepository) {
        if (grupRepository == null) {
            throw new IllegalArgumentException("GrupRepository wajib diberikan.");
        }
        this.grupRepository = grupRepository;
    }

    public ArrayList<Grup> tampilkanGrup(int idPengguna) throws SQLException {
        return grupRepository.getGrupPengguna(idPengguna);
    }

    public Grup detailGrup(int idGrup) throws SQLException {
        return grupRepository.getGrup(idGrup);
    }

    public void buatGrup(Grup grup, int idPengguna) throws SQLException {
        if (grup.getNamaGrup() == null || grup.getNamaGrup().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama grup harus diisi.");
        }
        if (grup.getKodeGrup() == null || grup.getKodeGrup().trim().isEmpty()) {
            throw new IllegalArgumentException("Kode grup harus diisi.");
        }
        grupRepository.tambahGrup(grup, idPengguna);
    }

    public void gabungGrup(String kodeGrup, int idPengguna) throws SQLException {
        if (kodeGrup == null || kodeGrup.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode grup harus diisi.");
        }
        grupRepository.gabungGrup(kodeGrup.trim(), idPengguna);
    }

    public void ubahGrup(Grup grup, int idPengguna) throws SQLException {
        Peran peranPengguna = ambilPeranPengguna(grup.getId(), idPengguna);
        if (!peranPengguna.bolehKelolaGrup()) {
            throw new SecurityException("Hanya Admin yang boleh mengubah detail grup.");
        }
        grupRepository.ubahGrup(grup);
    }

    public ArrayList<AnggotaGrup> tampilkanAnggota(int idGrup) throws SQLException {
        return grupRepository.getAnggota(idGrup);
    }

    public void ubahPeran(int idGrup, int idPengguna, int idAnggotaGrup, String peran) throws SQLException {
        Peran peranPengguna = ambilPeranPengguna(idGrup, idPengguna);
        if (!peranPengguna.bolehKelolaAnggota()) {
            throw new SecurityException("Hanya Admin yang boleh mengubah peran anggota.");
        }
        if (peran == null || (!peran.equals("Admin") && !peran.equals("Bendahara") && !peran.equals("Anggota"))) {
            throw new IllegalArgumentException("Peran tidak valid.");
        }

        ArrayList<AnggotaGrup> daftarAnggota = grupRepository.getAnggota(idGrup);
        String peranLama = null;
        int jumlahAdmin = 0;
        for (AnggotaGrup anggota : daftarAnggota) {
            if ("Admin".equals(anggota.getPeran())) {
                jumlahAdmin++;
            }
            if (anggota.getId() == idAnggotaGrup) {
                peranLama = anggota.getPeran();
            }
        }
        if (peranLama == null) {
            throw new IllegalArgumentException("Anggota tidak ditemukan dalam grup.");
        }
        if ("Admin".equals(peran) && !"Admin".equals(peranLama) && jumlahAdmin > 0) {
            throw new IllegalArgumentException("Grup sudah memiliki Admin.");
        }
        if ("Admin".equals(peranLama) && !"Admin".equals(peran) && jumlahAdmin <= 1) {
            throw new IllegalArgumentException("Admin terakhir tidak boleh mengganti perannya.");
        }
        grupRepository.ubahPeran(idAnggotaGrup, peran);
    }

    public void keluarkanAnggota(int idGrup, int idPengguna, int idAnggotaGrup) throws SQLException {
        Peran peranPengguna = ambilPeranPengguna(idGrup, idPengguna);
        if (!peranPengguna.bolehKelolaAnggota()) {
            throw new SecurityException("Hanya Admin yang boleh mengeluarkan anggota.");
        }
        ArrayList<AnggotaGrup> daftarAnggota = grupRepository.getAnggota(idGrup);
        String peranTarget = null;
        int jumlahAdmin = 0;
        for (AnggotaGrup anggota : daftarAnggota) {
            if ("Admin".equals(anggota.getPeran())) {
                jumlahAdmin++;
            }
            if (anggota.getId() == idAnggotaGrup) {
                peranTarget = anggota.getPeran();
            }
        }
        if (peranTarget == null) {
            throw new IllegalArgumentException("Anggota tidak ditemukan dalam grup.");
        }
        if ("Admin".equals(peranTarget) && jumlahAdmin <= 1) {
            throw new IllegalArgumentException("Admin terakhir tidak boleh dikeluarkan.");
        }
        grupRepository.hapusAnggota(idAnggotaGrup);
    }

    public void hapusGrup(int idGrup, int idPengguna) throws SQLException {
        Peran peranPengguna = ambilPeranPengguna(idGrup, idPengguna);
        if (!peranPengguna.bolehKelolaGrup()) {
            throw new SecurityException("Hanya Admin yang boleh menghapus grup.");
        }
        grupRepository.hapusGrup(idGrup);
    }

    public Peran ambilPeranPengguna(int idGrup, int idPengguna) throws SQLException {
        ArrayList<AnggotaGrup> daftarAnggota = grupRepository.getAnggota(idGrup);
        for (AnggotaGrup anggota : daftarAnggota) {
            if (anggota.getIdPengguna() == idPengguna) {
                return PeranFactory.buatPeran(anggota.getPeran());
            }
        }
        throw new IllegalArgumentException("Peran pengguna tidak ditemukan dalam grup.");
    }
}
