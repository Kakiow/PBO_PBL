package com.simkas.cli;

import com.simkas.config.Database;
import com.simkas.transaksi.KategoriTransaksi;
import com.simkas.transaksi.LayananTransaksi;
import com.simkas.transaksi.ProsesPemasukan;
import com.simkas.transaksi.ProsesPengeluaran;
import com.simkas.transaksi.SimpanTransaksi;
import com.simkas.transaksi.Transaksi;
import com.simkas.transaksi.TransaksiPemasukan;
import com.simkas.transaksi.TransaksiPengeluaran;
import java.time.LocalDate;
import java.util.List;

public class MenuTransaksi {
    private final Database database;
    private final InputHelper input;

    public MenuTransaksi(Database database, InputHelper input) {
        this.database = database;
        this.input = input;
    }

    public void jalankan(SesiAplikasi sesi) {
        LayananTransaksi layanan = new LayananTransaksi(
                new SimpanTransaksi(database, sesi.getGrup().getId(), sesi.getPengguna().getId()));
        layanan.daftarkanProses("Pemasukan", new ProsesPemasukan());
        layanan.daftarkanProses("Pengeluaran", new ProsesPengeluaran());
        boolean pengelola = sesi.getPeran().bolehKelolaKeuangan();

        while (true) {
            input.cetakJudul("Pencatatan Transaksi: " + sesi.getGrup().getNamaGrup());
            System.out.println("1. Tampilkan Daftar Transaksi");
            System.out.println("2. Cari Transaksi (ID)");
            System.out.println("3. Ringkasan Laporan Transaksi (Terminal)");
            if (pengelola) {
                System.out.println("4. Tambah Transaksi Baru");
                System.out.println("5. Ubah Transaksi Manual");
                System.out.println("6. Hapus Transaksi Manual");
            }
            System.out.println("0. Kembali");

            String pilih = input.bacaTeks("Pilih: ");
            try {
                switch (pilih) {
                    case "1":
                        tampilkanDaftar(layanan);
                        break;
                    case "2":
                        cariTransaksi(layanan);
                        break;
                    case "3":
                        layanan.buatLaporan().tampilLaporan();
                        break;
                    case "4":
                        if (!pengelola) {
                            System.out.println("Khusus Admin atau Bendahara.");
                            break;
                        }
                        tambahTransaksi(layanan);
                        break;
                    case "5":
                        if (!pengelola) {
                            System.out.println("Khusus Admin atau Bendahara.");
                            break;
                        }
                        ubahTransaksi(layanan);
                        break;
                    case "6":
                        if (!pengelola) {
                            System.out.println("Khusus Admin atau Bendahara.");
                            break;
                        }
                        hapusTransaksi(layanan);
                        break;
                    case "0":
                        return;
                    default:
                        System.out.println("Pilihan tidak valid.");
                }
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void tampilkanDaftar(LayananTransaksi layanan) {
        List<Transaksi> daftar = layanan.tampilkanTransaksi();
        if (daftar.isEmpty()) {
            System.out.println("Belum ada transaksi pada grup ini.");
            return;
        }
        for (Transaksi t : daftar) {
            System.out.println("  " + t);
        }
    }

    private void cariTransaksi(LayananTransaksi layanan) {
        long id = input.bacaLongPositif("ID Transaksi: ");
        Transaksi t = layanan.cariTransaksi(id);
        System.out.println(t != null ? t : "Transaksi tidak ditemukan.");
    }

    private void tambahTransaksi(LayananTransaksi layanan) {
        System.out.println("Jenis: 1. Pemasukan | 2. Pengeluaran");
        String pilihJenis = input.bacaWajib("Pilih jenis: ");
        String jenis = "1".equals(pilihJenis) ? "Pemasukan" : ("2".equals(pilihJenis) ? "Pengeluaran" : null);
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis transaksi tidak valid.");
        }

        KategoriTransaksi kategori = pilihKategori(layanan, jenis);
        long jumlah = input.bacaLongPositif("Jumlah (angka bulat): ");
        LocalDate tanggal = input.bacaTanggal("Tanggal (YYYY-MM-DD, kosong=hari ini): ", LocalDate.now());
        String keterangan = input.bacaTeks("Keterangan: ");

        if (layanan.tambahTransaksi(jenis, kategori, jumlah, tanggal, keterangan)) {
            System.out.println("Transaksi berhasil disimpan.");
        } else {
            System.out.println("Transaksi gagal disimpan.");
        }
    }

    private void ubahTransaksi(LayananTransaksi layanan) {
        tampilkanDaftar(layanan);
        long id = input.bacaLongPositif("ID Transaksi yang diubah: ");
        Transaksi lama = layanan.cariTransaksi(id);
        if (lama == null) {
            throw new IllegalArgumentException("Transaksi tidak ditemukan.");
        }

        KategoriTransaksi kategori = pilihKategori(layanan, lama.getJenis());
        long jumlah = input.bacaLongPositif("Jumlah baru: ");
        LocalDate tanggal = input.bacaTanggal("Tanggal baru (YYYY-MM-DD): ", lama.getTanggal());
        String keterangan = input.bacaTeks("Keterangan baru: ");
        if (keterangan.isEmpty()) {
            keterangan = lama.getKeterangan();
        }

        Transaksi baru = "Pemasukan".equals(lama.getJenis())
                ? new TransaksiPemasukan(id, kategori, jumlah, tanggal, keterangan)
                : new TransaksiPengeluaran(id, kategori, jumlah, tanggal, keterangan);
        System.out.println(layanan.ubahTransaksi(baru) ? "Transaksi diperbarui." : "Gagal memperbarui.");
    }

    private void hapusTransaksi(LayananTransaksi layanan) {
        tampilkanDaftar(layanan);
        long id = input.bacaLongPositif("ID Transaksi yang dihapus: ");
        System.out.println(layanan.hapusTransaksi(id) ? "Transaksi dihapus." : "Transaksi tidak ditemukan.");
    }

    private KategoriTransaksi pilihKategori(LayananTransaksi layanan, String jenis) {
        List<KategoriTransaksi> sesuai = layanan.tampilkanKategori().stream()
                .filter(k -> jenis.equals(k.getJenisTransaksi()))
                .toList();
        if (sesuai.isEmpty()) {
            throw new IllegalStateException("Tidak ada kategori untuk jenis " + jenis + ".");
        }
        System.out.println("Pilih kategori:");
        for (int i = 0; i < sesuai.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, sesuai.get(i).getNamaKategori());
        }
        int idx = (int) input.bacaLongPositif("Nomor kategori: ") - 1;
        if (idx < 0 || idx >= sesuai.size()) {
            throw new IllegalArgumentException("Pilihan kategori tidak valid.");
        }
        return sesuai.get(idx);
    }
}
