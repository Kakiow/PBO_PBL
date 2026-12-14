import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import metode.MetodePembayaran;
import metode.MetodeTransfer;
import metode.MetodeTunai;
import model.Pembayaran;
import repository.InMemoryPembayaranRepository;
import repository.PembayaranRepository;
import service.PembayaranService;

/**
 * Titik masuk dan antarmuka terminal (CLI) SIMKAS - Modul Pembayaran & Verifikasi.
 */
public class Main {
    private static final NumberFormat FORMAT_RUPIAH = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    public static void main(String[] args) {
        PembayaranRepository repository = new InMemoryPembayaranRepository();
        List<MetodePembayaran> daftarMetode = List.of(
                new MetodeTunai(),
                new MetodeTransfer());
        PembayaranService service = new PembayaranService(repository, daftarMetode);

        try (Scanner scanner = new Scanner(System.in)) {
            jalankanMenu(service, scanner);
        }
    }

    private static void jalankanMenu(PembayaranService service, Scanner scanner) {
        boolean berjalan = true;
        while (berjalan) {
            System.out.println("\n====================================================");
            System.out.println(" SIMKAS CLI - Pembayaran & Verifikasi (" + service.getNamaGrup() + ")");
            System.out.println("====================================================");
            System.out.println("1. Ajukan pembayaran tagihan (Mode Anggota)");
            System.out.println("2. Lihat antrean verifikasi (Menunggu)");
            System.out.println("3. Setujui / Tolak pembayaran (Mode Bendahara)");
            System.out.println("4. Lihat riwayat verifikasi & log pemasukan kas");
            System.out.println("0. Keluar");
            System.out.print("Pilih menu: ");

            String pilihan = scanner.nextLine().trim();
            System.out.println();
            switch (pilihan) {
                case "1" -> menuBayar(service, scanner);
                case "2" -> tampilkanAntrean(service);
                case "3" -> menuVerifikasi(service, scanner);
                case "4" -> tampilkanRiwayatDanLog(service);
                case "0" -> berjalan = false;
                default -> System.out.println("[!] Pilihan tidak valid (0-4).");
            }
        }
        System.out.println("Selesai.");
    }

    private static void menuBayar(PembayaranService service, Scanner scanner) {
        System.out.println("--- Ajukan Pembayaran Tagihan ---");
        System.out.print("Nama anggota     : ");
        String nama = scanner.nextLine().trim();
        System.out.print("Judul tagihan    : ");
        String judul = scanner.nextLine().trim();
        System.out.print("Nominal (Rp)     : ");
        double nominal = bacaDouble(scanner);

        List<MetodePembayaran> metodeList = service.ambilDaftarMetode();
        System.out.println("\nPilih metode pembayaran:");
        for (int i = 0; i < metodeList.size(); i++) {
            MetodePembayaran m = metodeList.get(i);
            System.out.printf("%d. %s - %s%n", i + 1, m.getNamaMetode(), m.getDeskripsi());
        }
        System.out.print("Pilihan metode   : ");
        int idx = bacaInt(scanner) - 1;
        if (idx < 0 || idx >= metodeList.size()) {
            System.out.println("[!] Metode pembayaran tidak valid.");
            return;
        }

        MetodePembayaran metode = metodeList.get(idx);
        System.out.println("Info tujuan      : " + metode.getInstruksiTujuan(service.getInfoPembayaranGrup()));

        String bukti = "";
        if (metode.butuhBukti()) {
            System.out.print("Nama berkas bukti (jpg/png/pdf): ");
            bukti = scanner.nextLine().trim();
        }

        try {
            Pembayaran hasil = service.ajukanPembayaran(nama, judul, nominal, metode, bukti);
            System.out.println("[OK] Pembayaran #" + hasil.getIdPembayaran() + " terkirim via "
                    + hasil.getNamaMetode() + " (status: " + hasil.getStatus() + ").");
        } catch (RuntimeException e) {
            System.out.println("[GAGAL] " + e.getMessage());
        }
    }

    private static void tampilkanAntrean(PembayaranService service) {
        List<Pembayaran> antrean = service.ambilAntreanMenunggu();
        System.out.println("--- Antrean Verifikasi (Menunggu: " + antrean.size() + ") ---");
        if (antrean.isEmpty()) {
            System.out.println("Tidak ada pembayaran yang menunggu verifikasi.");
            return;
        }
        for (Pembayaran p : antrean) {
            System.out.printf("#%d | %-20s | %-21s | %12s | %-8s | %s%n",
                    p.getIdPembayaran(),
                    p.getNamaAnggota(),
                    p.getJudulTagihan(),
                    FORMAT_RUPIAH.format(p.getJumlah()),
                    p.getNamaMetode(),
                    p.getRingkasanBukti());
        }
    }

    private static void menuVerifikasi(PembayaranService service, Scanner scanner) {
        tampilkanAntrean(service);
        if (service.ambilAntreanMenunggu().isEmpty()) {
            return;
        }

        System.out.print("\nID pembayaran yang diverifikasi (0 batal): ");
        long id = bacaInt(scanner);
        if (id <= 0) {
            return;
        }

        System.out.print("Nama verifikator (Bendahara/Admin): ");
        String verifikator = scanner.nextLine().trim();
        if (verifikator.isBlank()) {
            verifikator = "Bendahara";
        }

        System.out.print("Tindakan (1 = Setujui, 2 = Tolak): ");
        String aksi = scanner.nextLine().trim();
        try {
            if ("1".equals(aksi)) {
                Pembayaran p = service.setujuiPembayaran(id, verifikator);
                System.out.println("[OK] Pembayaran #" + p.getIdPembayaran() + " DISETUJUI dan dicatat ke pemasukan kas.");
            } else if ("2".equals(aksi)) {
                System.out.print("Alasan penolakan: ");
                String alasan = scanner.nextLine().trim();
                Pembayaran p = service.tolakPembayaran(id, verifikator, alasan);
                System.out.println("[OK] Pembayaran #" + p.getIdPembayaran() + " DITOLAK: " + p.getCatatanPenolakan());
            } else {
                System.out.println("[!] Tindakan dibatalkan.");
            }
        } catch (RuntimeException e) {
            System.out.println("[GAGAL] " + e.getMessage());
        }
    }

    private static void tampilkanRiwayatDanLog(PembayaranService service) {
        System.out.println("--- Riwayat Verifikasi ---");
        List<Pembayaran> riwayat = service.ambilRiwayat();
        if (riwayat.isEmpty()) {
            System.out.println("Belum ada riwayat verifikasi.");
        } else {
            for (Pembayaran p : riwayat) {
                System.out.printf("#%d | %-20s | %-21s | %12s | %-9s | Oleh: %s%n",
                        p.getIdPembayaran(),
                        p.getNamaAnggota(),
                        p.getJudulTagihan(),
                        FORMAT_RUPIAH.format(p.getJumlah()),
                        p.getStatus(),
                        p.getDiverifikasiOleh());
                if (Pembayaran.STATUS_DITOLAK.equals(p.getStatus())) {
                    System.out.println("    Alasan: " + p.getCatatanPenolakan());
                }
            }
        }

        System.out.println("\n--- Log Pemasukan Kas ---");
        List<String> log = service.ambilLogPemasukanKas();
        if (log.isEmpty()) {
            System.out.println("Belum ada pemasukan kas yang tercatat.");
        } else {
            log.forEach(item -> System.out.println("- " + item));
        }
    }

    private static int bacaInt(Scanner scanner) {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static double bacaDouble(Scanner scanner) {
        try {
            return Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
