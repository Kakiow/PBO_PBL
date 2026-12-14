package com.simkas.cli;

import com.simkas.grouping.AnggotaGrup;
import com.simkas.grouping.Grup;
import com.simkas.grouping.GrupService;
import java.sql.SQLException;
import java.util.List;

public class MenuGrup {
    private final GrupService grupService;
    private final InputHelper input;

    public MenuGrup(GrupService grupService, InputHelper input) {
        this.grupService = grupService;
        this.input = input;
    }

    public boolean jalankan(SesiAplikasi sesi) {
        while (true) {
            Grup grup = sesi.getGrup();
            boolean admin = sesi.getPeran().bolehKelolaGrup();

            input.cetakJudul("Menu Grup: " + grup.getNamaGrup() + " [" + sesi.getPeran().getNamaPeran() + "]");
            System.out.println("1. Lihat Detail Grup");
            System.out.println("2. Lihat Daftar Anggota");
            if (admin) {
                System.out.println("3. Ubah Detail Grup");
                System.out.println("4. Ubah Peran Anggota");
                System.out.println("5. Keluarkan Anggota");
                System.out.println("6. Hapus Grup");
            }
            System.out.println("0. Kembali");

            String pilih = input.bacaTeks("Pilih: ");
            try {
                switch (pilih) {
                    case "1":
                        tampilkanDetail(grup.getId());
                        break;
                    case "2":
                        tampilkanAnggota(grup.getId());
                        break;
                    case "3":
                        if (!admin) {
                            System.out.println("Pilihan tidak tersedia untuk peran Anda.");
                            break;
                        }
                        ubahDetail(sesi);
                        break;
                    case "4":
                        if (!admin) {
                            System.out.println("Pilihan tidak tersedia untuk peran Anda.");
                            break;
                        }
                        ubahPeran(sesi);
                        break;
                    case "5":
                        if (!admin) {
                            System.out.println("Pilihan tidak tersedia untuk peran Anda.");
                            break;
                        }
                        keluarkanAnggota(sesi);
                        break;
                    case "6":
                        if (!admin) {
                            System.out.println("Pilihan tidak tersedia untuk peran Anda.");
                            break;
                        }
                        if (hapusGrup(sesi)) {
                            return true;
                        }
                        break;
                    case "0":
                        return false;
                    default:
                        System.out.println("Pilihan tidak valid.");
                }
            } catch (SQLException | RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void tampilkanDetail(int idGrup) throws SQLException {
        Grup detail = grupService.detailGrup(idGrup);
        if (detail == null) {
            System.out.println("Grup tidak ditemukan.");
            return;
        }
        System.out.println("Nama Grup       : " + detail.getNamaGrup());
        System.out.println("Kode Grup       : " + detail.getKodeGrup());
        System.out.println("Deskripsi       : " + (detail.getDeskripsi() == null ? "-" : detail.getDeskripsi()));
        System.out.println("Info Pembayaran : " + (detail.getInfoPembayaran() == null ? "-" : detail.getInfoPembayaran()));
    }

    private void tampilkanAnggota(int idGrup) throws SQLException {
        List<AnggotaGrup> daftar = grupService.tampilkanAnggota(idGrup);
        System.out.println("Daftar Anggota (" + daftar.size() + "):");
        for (AnggotaGrup a : daftar) {
            System.out.printf("  ID=%d | %s (%s)%n", a.getId(), a.getNamaPengguna(), a.getPeran());
        }
    }

    private void ubahDetail(SesiAplikasi sesi) throws SQLException {
        Grup g = grupService.detailGrup(sesi.getGrup().getId());
        String nama = input.bacaTeks("Nama baru (kosongkan jika tetap): ");
        String deskripsi = input.bacaTeks("Deskripsi baru (kosongkan jika tetap): ");
        String info = input.bacaTeks("Info pembayaran baru (kosongkan jika tetap): ");
        if (!nama.isEmpty()) {
            g.setNamaGrup(nama);
        }
        if (!deskripsi.isEmpty()) {
            g.setDeskripsi(deskripsi);
        }
        if (!info.isEmpty()) {
            g.setInfoPembayaran(info);
        }
        grupService.ubahGrup(g, sesi.getPengguna().getId());
        sesi.pilihGrup(g, sesi.getPeran());
        System.out.println("Detail grup diperbarui.");
    }

    private void ubahPeran(SesiAplikasi sesi) throws SQLException {
        tampilkanAnggota(sesi.getGrup().getId());
        int idAnggota = (int) input.bacaLongPositif("ID AnggotaGrup: ");
        String peranBaru = input.bacaWajib("Peran baru (Admin/Bendahara/Anggota): ");
        grupService.ubahPeran(sesi.getGrup().getId(), sesi.getPengguna().getId(), idAnggota, peranBaru);
        System.out.println("Peran anggota diperbarui.");
    }

    private void keluarkanAnggota(SesiAplikasi sesi) throws SQLException {
        tampilkanAnggota(sesi.getGrup().getId());
        int idAnggota = (int) input.bacaLongPositif("ID AnggotaGrup yang dikeluarkan: ");
        grupService.keluarkanAnggota(sesi.getGrup().getId(), sesi.getPengguna().getId(), idAnggota);
        System.out.println("Anggota berhasil dikeluarkan.");
    }

    private boolean hapusGrup(SesiAplikasi sesi) throws SQLException {
        String konfirm = input.bacaTeks("Ketik HAPUS untuk konfirmasi menghapus grup: ");
        if (!"HAPUS".equals(konfirm)) {
            System.out.println("Penghapusan grup dibatalkan.");
            return false;
        }
        grupService.hapusGrup(sesi.getGrup().getId(), sesi.getPengguna().getId());
        sesi.bersihkanGrup();
        System.out.println("Grup dihapus.");
        return true;
    }
}
