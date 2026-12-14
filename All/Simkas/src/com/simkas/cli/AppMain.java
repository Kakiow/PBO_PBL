package com.simkas.cli;

import com.simkas.auth.LoginRepositoryDB;
import com.simkas.auth.LoginService;
import com.simkas.auth.Pengguna;
import com.simkas.config.Database;
import com.simkas.grouping.Grup;
import com.simkas.grouping.GrupRepositoryDB;
import com.simkas.grouping.GrupService;
import com.simkas.grouping.Peran;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class AppMain {
    private final Database database;
    private final LoginService loginService;
    private final GrupService grupService;
    private final InputHelper input;
    private final MenuGrup menuGrup;
    private final MenuPembayaran menuPembayaran;
    private final MenuTransaksi menuTransaksi;
    private final MenuLaporan menuLaporan;

    public AppMain(Database database, Scanner scanner) {
        this.database = database;
        this.loginService = new LoginService(new LoginRepositoryDB(database));
        this.grupService = new GrupService(new GrupRepositoryDB(database));
        this.input = new InputHelper(scanner);
        this.menuGrup = new MenuGrup(grupService, input);
        this.menuPembayaran = new MenuPembayaran(database, input);
        this.menuTransaksi = new MenuTransaksi(database, input);
        this.menuLaporan = new MenuLaporan(database, input);
    }

    public static void main(String[] args) {
        Database db = new Database();
        if (!cekKoneksiAwal(db)) {
            return;
        }
        try (Scanner scanner = new Scanner(System.in)) {
            new AppMain(db, scanner).jalankan();
        }
    }

    private static boolean cekKoneksiAwal(Database db) {
        try (Connection ignored = db.connect()) {
            return true;
        } catch (SQLException e) {
            System.err.println("Gagal terhubung ke database PostgreSQL (" + db.keterangan() + ").");
            System.err.println("Pastikan Docker container 'pbo' berjalan: cd \"/Users/ibennn/Developer/pbo-docker\" && docker compose up -d");
            System.err.println("Detail: " + e.getMessage());
            return false;
        }
    }

    public void jalankan() {
        SesiAplikasi sesi = new SesiAplikasi();
        while (true) {
            if (sesi.getPengguna() == null) {
                if (!menuAuth(sesi)) {
                    System.out.println("Terima kasih telah menggunakan SIMKAS.");
                    return;
                }
            } else if (sesi.getGrup() == null) {
                menuPilihGrup(sesi);
            } else {
                menuUtamaGrup(sesi);
            }
        }
    }

    private boolean menuAuth(SesiAplikasi sesi) {
        input.cetakJudul("SIMKAS Terintegrasi (CLI)");
        System.out.println("Demo akun (@gmail.com, password: password123): admin / bendahara / anggota");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("0. Keluar");

        String pilih = input.bacaTeks("Pilih: ");
        try {
            switch (pilih) {
                case "1":
                    String email = input.bacaWajib("Email   : ");
                    String pass = input.bacaWajib("Password: ");
                    Pengguna masuk = loginService.login(email, pass);
                    sesi.setPengguna(masuk);
                    System.out.println("Selamat datang, " + masuk.getNama() + "!");
                    return true;
                case "2":
                    String nama = input.bacaWajib("Nama     : ");
                    String emailBaru = input.bacaWajib("Email    : ");
                    String passBaru = input.bacaWajib("Password (min 6): ");
                    String konf = input.bacaWajib("Konfirmasi      : ");
                    Pengguna baru = loginService.register(nama, emailBaru, passBaru, konf);
                    sesi.setPengguna(baru);
                    System.out.println("Registrasi berhasil. Selamat datang, " + baru.getNama() + "!");
                    return true;
                case "0":
                    return false;
                default:
                    System.out.println("Pilihan tidak valid.");
                    return true;
            }
        } catch (SQLException | RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
            return true;
        }
    }

    private void menuPilihGrup(SesiAplikasi sesi) {
        input.cetakJudul("Pilih / Kelola Grup (" + sesi.getPengguna().getNama() + ")");
        System.out.println("1. Pilih Grup Saya");
        System.out.println("2. Buat Grup Baru");
        System.out.println("3. Gabung Grup (Kode Grup)");
        System.out.println("9. Logout");

        String pilih = input.bacaTeks("Pilih: ");
        try {
            switch (pilih) {
                case "1":
                    pilihGrupSaya(sesi);
                    break;
                case "2":
                    String nama = input.bacaWajib("Nama grup      : ");
                    String kode = input.bacaWajib("Kode grup unik : ");
                    String desk = input.bacaTeks("Deskripsi      : ");
                    String info = input.bacaTeks("Info pembayaran: ");
                    Grup g = new Grup(nama, kode, desk, info);
                    grupService.buatGrup(g, sesi.getPengguna().getId());
                    System.out.println("Grup '" + g.getNamaGrup() + "' berhasil dibuat (Anda = Admin).");
                    break;
                case "3":
                    String kodeGabung = input.bacaWajib("Masukkan kode grup: ");
                    grupService.gabungGrup(kodeGabung, sesi.getPengguna().getId());
                    System.out.println("Berhasil bergabung ke grup.");
                    break;
                case "9":
                    sesi.logout();
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
            }
        } catch (SQLException | RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void pilihGrupSaya(SesiAplikasi sesi) throws SQLException {
        List<Grup> daftar = grupService.tampilkanGrup(sesi.getPengguna().getId());
        if (daftar.isEmpty()) {
            System.out.println("Anda belum tergabung di grup mana pun.");
            return;
        }
        System.out.println("Daftar Grup Anda:");
        for (int i = 0; i < daftar.size(); i++) {
            Grup g = daftar.get(i);
            System.out.printf("  %d. %s (Kode: %s)%n", i + 1, g.getNamaGrup(), g.getKodeGrup());
        }
        int idx = (int) input.bacaLongPositif("Pilih nomor grup: ") - 1;
        if (idx < 0 || idx >= daftar.size()) {
            throw new IllegalArgumentException("Nomor grup tidak valid.");
        }
        Grup dipilih = daftar.get(idx);
        Peran peran = grupService.ambilPeranPengguna(dipilih.getId(), sesi.getPengguna().getId());
        sesi.pilihGrup(dipilih, peran);
    }

    private void menuUtamaGrup(SesiAplikasi sesi) {
        input.cetakJudul(sesi.getGrup().getNamaGrup() + " | "
                + sesi.getPengguna().getNama() + " (" + sesi.getPeran().getNamaPeran() + ")");
        System.out.println("1. Info & Manajemen Grup");
        System.out.println("2. Tagihan & Pembayaran");
        System.out.println("3. Pencatatan Transaksi");
        if (sesi.getPeran().bolehLihatLaporan()) {
            System.out.println("4. Laporan & Ekspor PDF/XLSX");
        }
        System.out.println("8. Ganti Grup");
        System.out.println("9. Logout");

        String pilih = input.bacaTeks("Pilih: ");
        switch (pilih) {
            case "1":
                menuGrup.jalankan(sesi);
                break;
            case "2":
                menuPembayaran.jalankan(sesi);
                break;
            case "3":
                menuTransaksi.jalankan(sesi);
                break;
            case "4":
                if (sesi.getPeran().bolehLihatLaporan()) {
                    menuLaporan.jalankan(sesi);
                } else {
                    System.out.println("Menu ini khusus Admin atau Bendahara.");
                }
                break;
            case "8":
                sesi.bersihkanGrup();
                break;
            case "9":
                sesi.logout();
                break;
            default:
                System.out.println("Pilihan tidak valid.");
        }
    }
}
