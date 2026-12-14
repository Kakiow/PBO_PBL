package Oktavian_Kusuma_Alghifari.PencatatanTransaksi;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

public class TransaksiMain {
    public static void main(String[] args) {
        String url = "url pbo pbl";
        String username = "username pbo pbl";
        String password = "password db testing pbo pbl";

        try (Connection koneksi = DriverManager.getConnection(url, username, password);
            Scanner input = new Scanner(System.in)) {
            System.out.println("Berhasil");
            IPenyimpananTransaksi penyimpanan = new SimpanTransaksi(koneksi);
            LayananTransaksi layanan = new LayananTransaksi(penyimpanan);
            layanan.daftarkanProses("Pemasukan", new ProsesPemasukan());
            layanan.daftarkanProses("Pengeluaran", new ProsesPengeluaran());
            
            boolean berhasil = true;

            while (berhasil) {
                System.out.println("\n==== Menu Transaksi ====");
                System.out.println("1. Tambah transaksi");
                System.out.println("2. Tampilkan transaksi");
                System.out.println("3. Cari transaksi");
                System.out.println("4. Tampilkan Laporan");
                System.out.println("5. Keluar");
                System.out.print("Pilih menu: ");

                String pilih = input.nextLine();
                switch (pilih) {
                    case "1":
                        System.out.println("\n==== Tambah Transaksi ====");
                        System.out.println("1. Pemasukan");
                        System.out.println("2. Pengeluaran");
                        System.out.print("Pilih jenis transaksi: ");
                        String pilihJenis = input.nextLine();
                        String jenis;
                        if (pilihJenis.equals("1")) {
                            jenis = "Pemasukan";
                        } else if (pilihJenis.equals("2")) {
                            jenis = "Pengeluaran";
                        } else {
                            System.out.println("Jenis transaksi tidak valid");
                            break;
                        }

                        System.out.println("\n==== Daftar Kategori ====");
                        ArrayList<KategoriTransaksi> daftarKategori = layanan.tampilkanKategori();
                        ArrayList<KategoriTransaksi> kategoriSesuaiJenis = new ArrayList<>();

                        for (KategoriTransaksi data : daftarKategori) {
                            if (data.getJenisTransaksi().equals(jenis)) {
                                kategoriSesuaiJenis.add(data);
                            }
                        }

                        if (kategoriSesuaiJenis.isEmpty()) {
                            System.out.println("Tidak ada kategori untuk jenis transaksi ini");
                            break;
                        }

                        for (int i = 0; i < kategoriSesuaiJenis.size(); i++) {
                            System.out.println((i + 1) + ". " + kategoriSesuaiJenis.get(i).getNamaKategori());
                        }
                        System.out.print("Pilih kategori: ");
                        
                        int pilihKategori;

                        try {pilihKategori = Integer.parseInt(input.nextLine());
                        } catch (NumberFormatException e) {
                            System.out.println("Pilihan harus berupa angka");
                            break;
                        }

                        if (pilihKategori < 1 || pilihKategori > kategoriSesuaiJenis.size()) {
                            System.out.println("Pilihan tidak valid");
                            break;
                        }

                        KategoriTransaksi kategori = kategoriSesuaiJenis.get(pilihKategori - 1);

                        long jumlah;

                        try {
                            System.out.print("Masukkan jumlah: ");
                            jumlah = Long.parseLong(input.nextLine());
                        } catch (NumberFormatException e) {
                            System.out.println("jumlah harus dalam bentuk angka");
                            break;
                        }

                        if (jumlah <= 0) {
                            System.out.println("jumlah harus lebih dari 0");
                            break;
                        }

                        LocalDate tanggal;

                        try {
                            System.out.print("Masukkan tanggal: ");
                            tanggal = LocalDate.parse(input.nextLine());
                        } catch (java.time.format.DateTimeParseException e) {
                            System.out.println("Format tanggal harus YYYY-MM-DD");
                            break;
                        }

                        System.out.print("Masukkan keterangan: ");

                        String keterangan = input.nextLine();

                        boolean hasil = layanan.tambahTransaksi(jenis, kategori, jumlah, tanggal, keterangan);

                        if (hasil) {
                            System.out.println("Transaksi berhasil");
                        } else {
                            System.out.println("Transaksi gagal");
                        }
                        break;

                        case "2":
                            System.out.println("\n==== Daftar Transaksi ====");
                            ArrayList<Transaksi> daftar = layanan.tampilkanTransaksi();

                            if (daftar.isEmpty()) {
                                System.out.println("Tidak ada transaksi.");
                            }

                            for (Transaksi transaksi : daftar) {
                                System.out.println(transaksi);
                                System.out.println("-----------------------");
                            }
                            break;
                        
                        case "3":
                            System.out.println("\n==== Cari Transaksi ====");
                            System.out.println("Masukkan ID transaksi: ");
                            long id;

                            try {
                                id = Long.parseLong(input.nextLine());
                            } catch (NumberFormatException e) {
                                System.out.println("ID harus berupa angka");
                                break;
                            }

                            Transaksi cari = layanan.cariTransaksi(id);

                            if (cari != null) {
                                System.out.println(cari);
                            } else {
                                System.out.println("Transaksi tidak ditemukan");
                            }
                            break;
                        
                        case "4":
                            System.out.println("\n==== Laporan Transaksi ====");
                            LaporanTransaksi laporan = layanan.buatLaporan();
                            laporan.tampilLaporan();
                            break;
                        
                        case "5":
                            berhasil = false;
                            System.out.println("Selesai");
                            break;
                            default:
                                System.out.println("Pilihan tidak valid");
                }
            }
            
        } catch (SQLException e) {
            System.out.println("Koneksi gagal: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("Kesalahan: " + e.getMessage());
        }
    }
}
