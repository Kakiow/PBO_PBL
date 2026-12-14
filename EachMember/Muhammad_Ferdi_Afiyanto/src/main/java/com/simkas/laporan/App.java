package com.simkas.laporan;

import java.awt.GraphicsEnvironment;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Titik masuk aplikasi.
 *
 * Tanpa argumen aplikasi membuka GUI. Contoh pemakaian CLI:
 *
 *   java -cp "build/classes:lib/*" com.simkas.laporan.App \
 *       --grup 1 --mulai 2026-01-01 --selesai 2026-12-31 \
 *       --nama "Budi" --peran Admin --format both --out hasil
 */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            bukaGui();
            return;
        }

        Map<String, String> opsi = parse(args);
        if (opsi.containsKey("help")) {
            cetakBantuan();
            return;
        }
        if (opsi.containsKey("gui")) {
            bukaGui();
            return;
        }

        try {
            jalankan(opsi);
        } catch (Exception e) {
            System.err.println("Gagal: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void jalankan(Map<String, String> opsi) throws Exception {
        String format = opsi.getOrDefault("format", "both");
        if (!format.equals("pdf") && !format.equals("xlsx") && !format.equals("both")) {
            throw new IllegalArgumentException("--format harus pdf, xlsx, atau both.");
        }

        if (opsi.containsKey("daftar-grup")) {
            cetakGrup(new LaporanService(new Database()).daftarGrup());
            return;
        }

        Laporan laporan;
        if (opsi.containsKey("demo") || opsi.containsKey("demo-kosong")) {
            boolean kosong = opsi.containsKey("demo-kosong");
            laporan = kosong ? DataDemo.buatKosong() : DataDemo.buat();
            System.out.println(kosong
                ? "Mode demo: laporan tanpa transaksi (tanpa database)."
                : "Mode demo: memakai data contoh (tanpa database).");
        } else {
            String id = opsi.get("grup");
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("--grup wajib diisi (lihat daftar grup lewat --daftar-grup).");
            }

            long idGrup;
            try {
                idGrup = Long.parseLong(id);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("--grup harus berupa angka.");
            }

            LaporanService service = new LaporanService(new Database());
            Grup grup = service.cariGrup(idGrup);
            if (grup == null) {
                throw new IllegalArgumentException("Grup dengan id " + idGrup + " tidak ditemukan.");
            }

            laporan = service.ambil(grup, opsi.get("mulai"), opsi.get("selesai"),
                opsi.getOrDefault("nama", System.getenv().getOrDefault("USER", "Pengguna")),
                opsi.getOrDefault("peran", "Admin"));
        }

        Path folder = Path.of(opsi.getOrDefault("out", "."));
        Files.createDirectories(folder);

        System.out.println(LaporanService.ringkas(laporan));

        if (format.equals("pdf") || format.equals("both")) {
            Path berkas = folder.resolve(laporan.getNamaBerkas("pdf"));
            PdfExporter.tulis(laporan, berkas);
            System.out.println("PDF  : " + berkas.toAbsolutePath());
        }
        if (format.equals("xlsx") || format.equals("both")) {
            Path berkas = folder.resolve(laporan.getNamaBerkas("xlsx"));
            XlsxExporter.tulis(laporan, berkas);
            System.out.println("XLSX : " + berkas.toAbsolutePath());
        }
    }

    private static void cetakGrup(List<Grup> daftar) {
        if (daftar.isEmpty()) {
            System.out.println("Belum ada grup pada database.");
            return;
        }
        System.out.println("Daftar grup:");
        for (Grup grup : daftar) {
            System.out.println("  " + grup.getId() + "  " + grup.getNama());
        }
    }

    /** Format: --kunci nilai, atau --kunci untuk opsi tanpa nilai. */
    static Map<String, String> parse(String[] args) {
        Map<String, String> opsi = new HashMap<>();
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (!arg.startsWith("--")) {
                continue;
            }
            String kunci = arg.substring(2);
            if (i + 1 < args.length && !args[i + 1].startsWith("--")) {
                opsi.put(kunci, args[++i]);
            } else {
                opsi.put(kunci, "");
            }
        }
        return opsi;
    }

    private static void bukaGui() {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("Lingkungan tanpa layar (headless). Jalankan lewat CLI, contoh:");
            System.err.println("  java -cp \"build/classes:lib/*\" com.simkas.laporan.App --demo --out hasil");
            System.exit(1);
        }

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Look and feel bawaan tetap dipakai.
            }
            new LaporanFrame().setVisible(true);
        });
    }

    private static void cetakBantuan() {
        List<String> baris = new ArrayList<>(List.of(
            "Penggunaan: App [opsi]",
            "",
            "Tanpa argumen        : membuka aplikasi GUI",
            "--demo               : ekspor memakai data contoh, tanpa database",
            "--demo-kosong        : ekspor laporan tanpa transaksi, tanpa database",
            "--grup <id>          : id grup pemilik laporan (wajib untuk data asli)",
            "--daftar-grup        : tampilkan daftar grup dari database",
            "--mulai <YYYY-MM-DD> : awal periode (bawaan: tanggal 1 bulan ini)",
            "--selesai <YYYY-MM-DD>: akhir periode (bawaan: hari ini)",
            "--nama <teks>        : nama pencetak (bawaan: $USER)",
            "--peran <peran>      : Admin atau Bendahara (bawaan: Admin)",
            "--format <pdf|xlsx|both> : jenis berkas (bawaan: both)",
            "--out <folder>       : folder hasil (bawaan: folder saat ini)",
            "--gui                : buka GUI",
            "--help               : tampilkan bantuan ini"
        ));
        for (String teks : baris) {
            System.out.println(teks);
        }
    }
}
