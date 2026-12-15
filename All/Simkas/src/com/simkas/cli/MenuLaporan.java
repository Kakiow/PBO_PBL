package com.simkas.cli;

import com.simkas.config.Database;
import com.simkas.laporan.Format;
import com.simkas.laporan.Laporan;
import com.simkas.laporan.LaporanService;
import com.simkas.laporan.PdfExporter;
import com.simkas.laporan.XlsxExporter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;

public class MenuLaporan {
    private final Database database;
    private final InputHelper input;

    public MenuLaporan(Database database, InputHelper input) {
        this.database = database;
        this.input = input;
    }

    public void jalankan(SesiAplikasi sesi) {
        if (!sesi.getPeran().bolehLihatLaporan()) {
            System.out.println("Menu laporan hanya dapat diakses oleh Admin atau Bendahara.");
            return;
        }

        LaporanService service = new LaporanService(database);
        LocalDate awalBulan = Format.hariIni().withDayOfMonth(1);
        LocalDate hariIni = Format.hariIni();

        input.cetakJudul("Laporan & Ekspor Kas: " + sesi.getGrup().getNamaGrup());
        try {
            LocalDate mulai = input.bacaTanggal(
                    "Tanggal mulai (YYYY-MM-DD, kosong=" + awalBulan + "): ", awalBulan);
            LocalDate selesai = input.bacaTanggal(
                    "Tanggal selesai (YYYY-MM-DD, kosong=" + hariIni + "): ", hariIni);

            Laporan laporan = service.ambil(
                    sesi.getGrup(),
                    mulai.toString(),
                    selesai.toString(),
                    sesi.getPengguna().getNama(),
                    sesi.getPeran().getNamaPeran());

            System.out.println("\nRingkasan: " + LaporanService.ringkas(laporan));
            System.out.println("Format ekspor: 1. PDF | 2. XLSX | 3. Keduanya | 0. Batal");
            String pilih = input.bacaTeks("Pilih: ");
            if ("0".equals(pilih)) {
                return;
            }

            Path folder = resolveFolderHasil();
            Files.createDirectories(folder);

            if ("1".equals(pilih) || "3".equals(pilih)) {
                Path pdf = folder.resolve(laporan.getNamaBerkas("pdf"));
                PdfExporter.tulis(laporan, pdf);
                System.out.println("PDF tersimpan : " + pdf.toAbsolutePath());
            }
            if ("2".equals(pilih) || "3".equals(pilih)) {
                Path xlsx = folder.resolve(laporan.getNamaBerkas("xlsx"));
                XlsxExporter.tulis(laporan, xlsx);
                System.out.println("XLSX tersimpan: " + xlsx.toAbsolutePath());
            }
            if (!"1".equals(pilih) && !"2".equals(pilih) && !"3".equals(pilih)) {
                System.out.println("Pilihan format tidak valid.");
            }
        } catch (SQLException | IOException | RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static Path resolveFolderHasil() {
        return Database.resolveBaseDir().resolve("hasil").toAbsolutePath().normalize();
    }
}
