
import backend.entities.AnggotaGrup;
import backend.entities.Grup;
import backend.entities.Pengguna;

import backend.interfaces.GrupRepository;
import backend.interfaces.LoginRepository;

import backend.repositories.GrupRepositoryDB;
import backend.repositories.LoginRepositoryDB;

import backend.services.GrupService;
import backend.services.LoginService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    private static final Scanner input = new Scanner(System.in);

    private static final GrupRepository repository = new GrupRepositoryDB();

    private static final GrupService service = new GrupService(repository);

    private static final LoginRepository loginRepository = new LoginRepositoryDB();

    private static final LoginService loginService = new LoginService(loginRepository);

    public static void main(String[] args) {
        System.out.println("=================================");
        System.out.println("       SIMKAS - MODUL GROUPING");
        System.out.println("=================================");

        while (true) {
            System.out.println("\n========== AUTENTIKASI ==========");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("0. Keluar");

            int pilihan = bacaInt("Pilih menu: ");

            try {
                if (pilihan == 1) {
                    String email = bacaTeks("Email: ");
                    String password = bacaTeks("Password: ");
                    Pengguna pengguna = loginService.login(email, password);
                    System.out.println("\nLogin berhasil. Selamat datang, " + pengguna.getNama() + "!");
                    menuUtama(pengguna.getId());
                } else if (pilihan == 2) {
                    String nama = bacaTeks("Nama: ");
                    String email = bacaTeks("Email: ");
                    String password = bacaTeks("Password (minimal 6 karakter): ");
                    String konfirmasi = bacaTeks("Konfirmasi password: ");
                    Pengguna pengguna = loginService.register(nama, email, password, konfirmasi);
                    System.out.println("\nRegistrasi berhasil. Selamat datang, " + pengguna.getNama() + "!");
                    menuUtama(pengguna.getId());
                } else if (pilihan == 0) {
                    System.out.println("Program selesai.");
                    return;
                } else {
                    System.out.println("Pilihan tidak tersedia.");
                }
            } catch (SQLException | IllegalArgumentException e) {
                System.out.println("\nGagal: " + e.getMessage());
            }
        }
    }

    private static void menuUtama(int idPengguna) {

        while (true) {

            System.out.println("\n========== MENU UTAMA ==========");
            System.out.println("1. Tampilkan Grup Saya");
            System.out.println("2. Buat Grup");
            System.out.println("3. Gabung Grup");
            System.out.println("4. Detail dan Kelola Grup");
            System.out.println("0. Keluar");

            int pilihan = bacaInt("Pilih menu: ");

            try {

                switch (pilihan) {

                    case 1:
                        tampilkanGrup(idPengguna);
                        break;

                    case 2:
                        buatGrup(idPengguna);
                        break;

                    case 3:
                        gabungGrup(idPengguna);
                        break;

                    case 4:
                        pilihGrup(idPengguna);
                        break;

                    case 0:
                        System.out.println("Program selesai.");
                        return;

                    default:
                        System.out.println("Pilihan tidak tersedia.");
                }

            } catch (SQLException | IllegalArgumentException
                    | SecurityException e) {

                System.out.println("Gagal: " + e.getMessage());
            }
        }
    }

    private static void tampilkanGrup(int idPengguna)
            throws SQLException {

        ArrayList<Grup> daftar = service.tampilkanGrup(idPengguna);

        System.out.println("\n---------- DAFTAR GRUP ----------");

        if (daftar.isEmpty()) {
            System.out.println("Kamu belum tergabung dalam grup.");
            return;
        }

        for (Grup grup : daftar) {

            System.out.println("ID       : " + grup.getId());
            System.out.println("Nama     : " + grup.getNamaGrup());
            System.out.println("Kode     : " + grup.getKodeGrup());
            System.out.println("Deskripsi: " + grup.getDeskripsi());

            System.out.println("---------------------------------");
        }
    }

    private static void buatGrup(int idPengguna)
            throws SQLException {

        System.out.println("\n---------- BUAT GRUP ----------");

        String nama = bacaTeks("Nama grup: ");
        String kode = bacaTeks("Kode grup: ");
        String deskripsi = bacaTeks("Deskripsi: ");
        String info = bacaTeks("Info pembayaran: ");

        Grup grup = new Grup(
                nama,
                kode,
                deskripsi,
                info);

        service.buatGrup(grup, idPengguna);

        System.out.println(
                "Grup berhasil dibuat. Kamu otomatis menjadi Admin.");
    }

    private static void gabungGrup(int idPengguna)
            throws SQLException {

        System.out.println("\n---------- GABUNG GRUP ----------");

        String kode = bacaTeks("Masukkan kode grup: ");

        service.gabungGrup(kode, idPengguna);

        System.out.println("Berhasil bergabung ke grup.");
    }

    private static void pilihGrup(int idPengguna)
            throws SQLException {

        tampilkanGrup(idPengguna);

        int idGrup = bacaInt("Masukkan ID grup (0 untuk batal): ");

        if (idGrup == 0) {
            return;
        }

        Grup grup = service.detailGrup(idGrup);

        if (grup == null) {
            System.out.println("Grup tidak ditemukan.");
            return;
        }

        service.ambilPeranPengguna(idGrup, idPengguna);

        menuDetailGrup(grup, idPengguna);
    }

    private static void menuDetailGrup(
            Grup grup,
            int idPengguna) throws SQLException {

        while (true) {

            System.out.println("\n========== DETAIL GRUP ==========");

            System.out.println("ID              : " + grup.getId());
            System.out.println("Nama            : " + grup.getNamaGrup());
            System.out.println("Kode            : " + grup.getKodeGrup());
            System.out.println("Deskripsi       : " + grup.getDeskripsi());
            System.out.println("Info Pembayaran : " + grup.getInfoPembayaran());

            System.out.println("---------------------------------");
            System.out.println("1. Ubah Detail Grup");
            System.out.println("2. Kelola Anggota");
            System.out.println("3. Hapus Grup");
            System.out.println("0. Kembali");

            int pilihan = bacaInt("Pilih menu: ");

            switch (pilihan) {

                case 1: {

                    String nama = bacaTeks("Nama grup baru: ");
                    String deskripsi = bacaTeks("Deskripsi baru: ");
                    String info = bacaTeks("Info pembayaran baru: ");

                    grup.setNamaGrup(nama);
                    grup.setDeskripsi(deskripsi);
                    grup.setInfoPembayaran(info);

                    service.ubahGrup(grup, idPengguna);

                    System.out.println(
                            "Detail grup berhasil diperbarui.");

                    break;
                }

                case 2:
                    menuAnggota(grup.getId(), idPengguna);
                    break;

                case 3:

                    if (konfirmasi(
                            "Yakin ingin menghapus grup ini? (y/n): ")) {

                        service.hapusGrup(grup.getId(), idPengguna);

                        System.out.println("Grup berhasil dihapus.");

                        return;
                    }

                    break;

                case 0:
                    return;

                default:
                    System.out.println("Pilihan tidak tersedia.");
            }
        }
    }

    private static void menuAnggota(
            int idGrup,
            int idPengguna) throws SQLException {

        while (true) {

            tampilkanAnggota(idGrup);

            System.out.println("\n---------- KELOLA ANGGOTA ----------");
            System.out.println("1. Ubah Peran Anggota");
            System.out.println("2. Keluarkan Anggota");
            System.out.println("0. Kembali");

            int pilihan = bacaInt("Pilih menu: ");

            switch (pilihan) {

                case 1: {

                    int idAnggota = bacaInt("ID anggota grup: ");

                    System.out.println(
                            "Pilihan peran: Admin / Bendahara / Anggota");

                    String peran = bacaTeks("Peran baru: ");

                    service.ubahPeran(
                            idGrup,
                            idPengguna,
                            idAnggota,
                            peran);

                    System.out.println(
                            "Peran anggota berhasil diubah.");

                    break;
                }

                case 2: {

                    int idAnggota = bacaInt(
                            "ID anggota grup yang dikeluarkan: ");

                    if (konfirmasi(
                            "Yakin ingin mengeluarkan anggota? (y/n): ")) {

                        service.keluarkanAnggota(
                                idGrup,
                                idPengguna,
                                idAnggota);

                        System.out.println(
                                "Anggota berhasil dikeluarkan.");
                    }

                    break;
                }

                case 0:
                    return;

                default:
                    System.out.println("Pilihan tidak tersedia.");
            }
        }
    }

    private static void tampilkanAnggota(int idGrup)
            throws SQLException {

        ArrayList<AnggotaGrup> daftar = service.tampilkanAnggota(idGrup);

        System.out.println(
                "\n------------- DAFTAR ANGGOTA -------------");

        if (daftar.isEmpty()) {
            System.out.println("Belum ada anggota.");
            return;
        }

        System.out.printf(
                "%-8s %-12s %-25s %-12s%n",
                "ID",
                "ID Pengguna",
                "Nama",
                "Peran");

        for (AnggotaGrup anggota : daftar) {

            System.out.printf(
                    "%-8d %-12d %-25s %-12s%n",
                    anggota.getId(),
                    anggota.getIdPengguna(),
                    anggota.getNamaPengguna(),
                    anggota.getPeran());
        }
    }

    private static int bacaInt(String pesan) {

        while (true) {

            System.out.print(pesan);

            String nilai = input.nextLine().trim();

            try {
                return Integer.parseInt(nilai);

            } catch (NumberFormatException e) {

                System.out.println(
                        "Masukkan angka yang valid.");
            }
        }
    }

    private static String bacaTeks(String pesan) {

        System.out.print(pesan);

        return input.nextLine().trim();
    }

    private static boolean konfirmasi(String pesan) {

        System.out.print(pesan);

        return input.nextLine()
                .trim()
                .equalsIgnoreCase("y");
    }
}
