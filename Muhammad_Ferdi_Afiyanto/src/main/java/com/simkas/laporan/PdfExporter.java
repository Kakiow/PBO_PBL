package com.simkas.laporan;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

/**
 * Menulis laporan kas sebagai berkas PDF A4 memakai Apache PDFBox.
 * Tata letak mengikuti dokumen cetak SIMKAS (assets/css/print.css):
 * kop, judul, tabel ringkasan, tabel rincian, lalu footer.
 */
public final class PdfExporter {

    private static final float MM = 72f / 25.4f;

    private static final float KIRI = 16 * MM;
    private static final float KANAN = 16 * MM;
    private static final float ATAS = 17 * MM;
    private static final float BAWAH = 17 * MM;

    private static final float LEBAR = PDRectangle.A4.getWidth() - KIRI - KANAN;

    private static final int[] BIRU = {0x26, 0x3D, 0x66};
    private static final int[] ABU_GARIS = {0x9A, 0xA0, 0xA8};
    private static final int[] ABU_TEKS = {0x55, 0x55, 0x55};
    private static final int[] ABU_MUDA = {0xEE, 0xF1, 0xF6};
    private static final int[] ZEBRA = {0xFA, 0xFB, 0xFC};
    private static final int[] PUTIH = {0xFF, 0xFF, 0xFF};

    private static final PDFont FONT = PDType1Font.HELVETICA;
    private static final PDFont FONT_TEBAL = PDType1Font.HELVETICA_BOLD;
    private static final PDFont FONT_MIRING = PDType1Font.HELVETICA_OBLIQUE;

    /** Lebar kolom tabel rincian dalam mm; jumlahnya tepat selebar area cetak. */
    private static final float[] KOLOM = {10 * MM, 25 * MM, 61 * MM, 34 * MM, 22 * MM, 26 * MM};

    private final PDDocument dokumen = new PDDocument();
    private PDPage halaman;
    private PDPageContentStream isi;
    private float y;

    private PdfExporter() {
    }

    public static void tulis(Laporan laporan, Path tujuan) throws IOException {
        PdfExporter exporter = new PdfExporter();
        try {
            exporter.buat(laporan);
            exporter.dokumen.save(tujuan.toFile());
        } finally {
            exporter.dokumen.close();
        }
    }

    private void buat(Laporan laporan) throws IOException {
        dokumen.getDocumentInformation().setTitle(laporan.getMeta().getJudul());
        dokumen.getDocumentInformation().setCreator("SIMKAS");
        dokumen.getDocumentInformation().setProducer("SIMKAS Java Exporter");

        halamanBaru();
        kop(laporan);
        judul(laporan);
        ringkasan(laporan);
        tabel(laporan);
        footer(laporan);

        isi.close();
    }

    private void halamanBaru() throws IOException {
        if (isi != null) {
            isi.close();
        }
        halaman = new PDPage(PDRectangle.A4);
        dokumen.addPage(halaman);
        isi = new PDPageContentStream(dokumen, halaman);
        y = PDRectangle.A4.getHeight() - ATAS;
    }

    private void kop(Laporan laporan) throws IOException {
        float atas = y;
        float sisi = 30f;
        float x = KIRI;
        float bawah = atas - sisi;

        isi.setNonStrokingColor(0x22, 0x57, 0x80);
        bulat(x, atas, sisi, sisi, sisi * 0.28f);
        isi.fill();

        float ukuranS = sisi * 0.60f;
        float lebarS = lebar(FONT_TEBAL, ukuranS, "S");
        isi.setNonStrokingColor(PUTIH[0], PUTIH[1], PUTIH[2]);
        teks("S", FONT_TEBAL, ukuranS, x + (sisi - lebarS) / 2f, bawah + (sisi - ukuranS * 0.72f) / 2f, 0f);

        float teksX = x + sisi + 12 * 0.75f;
        isi.setNonStrokingColor(BIRU[0], BIRU[1], BIRU[2]);
        teks("SIMKAS", FONT_TEBAL, 17f, teksX, atas - 11.5f, 0.3f);

        isi.setNonStrokingColor(ABU_TEKS[0], ABU_TEKS[1], ABU_TEKS[2]);
        teks("Sistem Informasi Manajemen Kas", FONT, 8.5f, teksX, atas - 22.5f, 0.4f);

        float garisY = bawah - 6.75f;
        isi.setStrokingColor(BIRU[0], BIRU[1], BIRU[2]);
        isi.setLineWidth(2.5f);
        isi.moveTo(KIRI, garisY);
        isi.lineTo(KIRI + LEBAR, garisY);
        isi.stroke();

        y = garisY - 13.5f;
    }

    private void judul(Laporan laporan) throws IOException {
        Meta meta = laporan.getMeta();
        float tengah = KIRI + LEBAR / 2f;

        isi.setNonStrokingColor(0x1F, 0x24, 0x30);
        teksTengah("LAPORAN KAS", FONT_TEBAL, 14f, tengah, y - 11f, 1.5f);

        isi.setNonStrokingColor(0x1F, 0x24, 0x30);
        teksTengah(meta.getGrup(), FONT_TEBAL, 12f, tengah, y - 31f, 0f);

        isi.setNonStrokingColor(0x44, 0x44, 0x44);
        teksTengah("Periode " + meta.getPeriode(), FONT, 9.5f, tengah, y - 45f, 0f);

        y = y - 45f - 4f - 10.5f;
    }

    private void ringkasan(Laporan laporan) throws IOException {
        Ringkasan ringkasan = laporan.getRingkasan();
        String[] label = {"Pemasukan", "Pengeluaran", "Saldo"};
        BigDecimal[] nilai = {ringkasan.getPemasukan(), ringkasan.getPengeluaran(), ringkasan.getSaldo()};

        float lebarSel = LEBAR / 3f;
        float tinggiKepala = 19.2f;
        float tinggiNilai = 22.2f;
        float atas = y;

        isi.setNonStrokingColor(ABU_MUDA[0], ABU_MUDA[1], ABU_MUDA[2]);
        isi.addRect(KIRI, atas - tinggiKepala, LEBAR, tinggiKepala);
        isi.fill();

        isi.setNonStrokingColor(0x1F, 0x24, 0x30);
        for (int i = 0; i < 3; i++) {
            float cx = KIRI + lebarSel * i + lebarSel / 2f;
            teksTengah(label[i].toUpperCase(), FONT_TEBAL, 8.5f, cx, atas - tinggiKepala + 6.8f, 0.6f);
        }

        isi.setNonStrokingColor(0x1F, 0x24, 0x30);
        for (int i = 0; i < 3; i++) {
            float cx = KIRI + lebarSel * i + lebarSel / 2f;
            teksTengah(Format.rupiah(nilai[i]), FONT_TEBAL, 11f,
                cx, atas - tinggiKepala - tinggiNilai + 8.2f, 0f);
        }

        isi.setStrokingColor(ABU_GARIS[0], ABU_GARIS[1], ABU_GARIS[2]);
        isi.setLineWidth(0.75f);
        isi.addRect(KIRI, atas - tinggiKepala - tinggiNilai, LEBAR, tinggiKepala + tinggiNilai);
        isi.stroke();
        for (int i = 1; i < 3; i++) {
            float x = KIRI + lebarSel * i;
            isi.moveTo(x, atas);
            isi.lineTo(x, atas - tinggiKepala - tinggiNilai);
            isi.stroke();
        }
        isi.moveTo(KIRI, atas - tinggiKepala);
        isi.lineTo(KIRI + LEBAR, atas - tinggiKepala);
        isi.stroke();

        y = atas - tinggiKepala - tinggiNilai - 12f;
    }

    private void tabel(Laporan laporan) throws IOException {
        tabelKepala();

        List<Transaksi> baris = laporan.getBaris();
        if (baris.isEmpty()) {
            barisKosong();
        } else {
            int nomor = 1;
            for (int i = 0; i < baris.size(); i++) {
                Transaksi transaksi = baris.get(i);
                List<String> deskripsi = bungkus(transaksi.getDeskripsiAtauKategori(), FONT, 9f, KOLOM[2] - 14f);
                List<String> kategori = bungkus(Format.teksAtau(transaksi.getNamaKategori(), ""), FONT, 9f, KOLOM[3] - 14f);
                float tinggiBaris = 3.75f * 2 + 9f * 1.25f * Math.max(deskripsi.size(), kategori.size());

                if (y - tinggiBaris < BAWAH) {
                    halamanBaru();
                    tabelKepala();
                }

                float atas = y;
                if (i % 2 == 1) {
                    isi.setNonStrokingColor(ZEBRA[0], ZEBRA[1], ZEBRA[2]);
                    isi.addRect(KIRI, atas - tinggiBaris, LEBAR, tinggiBaris);
                    isi.fill();
                }

                isi.setNonStrokingColor(0x1F, 0x24, 0x30);
                teksTengah(String.valueOf(nomor), FONT, 9f, KIRI + KOLOM[0] / 2f, atas - 3.75f - 7.2f, 0f);
                teks(Format.tanggalId(transaksi.getTanggalTransaksi()), FONT, 9f,
                    KIRI + KOLOM[0] + 7f, atas - 3.75f - 7.2f, 0f);
                tulisBaris(deskripsi, FONT, 9f, KIRI + KOLOM[0] + KOLOM[1] + 7f, atas - 3.75f - 7.2f);
                tulisBaris(kategori, FONT, 9f, KIRI + KOLOM[0] + KOLOM[1] + KOLOM[2] + 7f, atas - 3.75f - 7.2f);
                teks(transaksi.getJenis(), FONT, 9f,
                    KIRI + KOLOM[0] + KOLOM[1] + KOLOM[2] + KOLOM[3] + 7f, atas - 3.75f - 7.2f, 0f);
                teksRataKanan(Format.rupiah(transaksi.getJumlah()), FONT, 9f,
                    KIRI + LEBAR - 7f, atas - 3.75f - 7.2f);

                kotakBaris(atas, tinggiBaris);
                y = atas - tinggiBaris;
                nomor++;
            }
        }

        y -= 13.5f;
    }

    private void tabelKepala() throws IOException {
        String[] judul = {"No", "Tanggal", "Deskripsi", "Kategori", "Jenis", "Jumlah"};
        float tinggi = 3.75f * 2 + 8f * 1.25f;
        float atas = y;

        isi.setNonStrokingColor(ABU_MUDA[0], ABU_MUDA[1], ABU_MUDA[2]);
        isi.addRect(KIRI, atas - tinggi, LEBAR, tinggi);
        isi.fill();

        isi.setNonStrokingColor(0x1F, 0x24, 0x30);
        float x = KIRI;
        for (int i = 0; i < judul.length; i++) {
            float baseline = atas - 3.75f - 6.4f;
            if (i == 0) {
                teksTengah(judul[i].toUpperCase(), FONT_TEBAL, 8f, x + KOLOM[i] / 2f, baseline, 0.4f);
            } else if (i == judul.length - 1) {
                teksRataKanan(judul[i].toUpperCase(), FONT_TEBAL, 8f, x + KOLOM[i] - 7f, baseline, 0.4f);
            } else {
                teks(judul[i].toUpperCase(), FONT_TEBAL, 8f, x + 7f, baseline, 0.4f);
            }
            x += KOLOM[i];
        }

        kotakBaris(atas, tinggi);
        y = atas - tinggi;
    }

    private void barisKosong() throws IOException {
        float tinggi = 3.75f * 2 + 11.25f;
        if (y - tinggi < BAWAH) {
            halamanBaru();
        }
        float atas = y;

        isi.setNonStrokingColor(ABU_TEKS[0], ABU_TEKS[1], ABU_TEKS[2]);
        teksTengah("Tidak ada transaksi pada periode ini.", FONT_MIRING, 9f,
            KIRI + LEBAR / 2f, atas - 3.75f - 7.2f, 0f);

        // Satu sel gabungan: hanya garis luar, tanpa sekat kolom.
        isi.setStrokingColor(ABU_GARIS[0], ABU_GARIS[1], ABU_GARIS[2]);
        isi.setLineWidth(0.75f);
        isi.addRect(KIRI, atas - tinggi, LEBAR, tinggi);
        isi.stroke();
        y = atas - tinggi;
    }

    private void kotakBaris(float atas, float tinggi) throws IOException {
        isi.setStrokingColor(ABU_GARIS[0], ABU_GARIS[1], ABU_GARIS[2]);
        isi.setLineWidth(0.75f);
        isi.addRect(KIRI, atas - tinggi, LEBAR, tinggi);
        isi.stroke();

        float x = KIRI;
        for (int i = 0; i < KOLOM.length - 1; i++) {
            x += KOLOM[i];
            isi.moveTo(x, atas);
            isi.lineTo(x, atas - tinggi);
            isi.stroke();
        }
    }

    private void footer(Laporan laporan) throws IOException {
        Meta meta = laporan.getMeta();
        float teksKiri = 115 * MM;
        String kiri = "Dicetak pada " + meta.getDicetak() + " oleh " + meta.getOleh();
        List<String> barisKiri = bungkus(kiri, FONT, 8f, teksKiri);
        float tinggi = 6f + 9f * barisKiri.size();

        if (y - tinggi < BAWAH) {
            halamanBaru();
        }

        isi.setStrokingColor(BIRU[0], BIRU[1], BIRU[2]);
        isi.setLineWidth(1f);
        isi.moveTo(KIRI, y);
        isi.lineTo(KIRI + LEBAR, y);
        isi.stroke();

        float baseline = y - 6f - 6.4f;
        isi.setNonStrokingColor(ABU_TEKS[0], ABU_TEKS[1], ABU_TEKS[2]);
        tulisBaris(barisKiri, FONT, 8f, KIRI, baseline);
        teksRataKanan("Dokumen ini dihasilkan otomatis oleh SIMKAS.", FONT, 8f, KIRI + LEBAR, baseline);
    }

    private void tulisBaris(List<String> baris, PDFont font, float ukuran, float x, float baseline) throws IOException {
        for (int i = 0; i < baris.size(); i++) {
            teks(baris.get(i), font, ukuran, x, baseline - i * ukuran * 1.25f, 0f);
        }
    }

    private void teks(String isiTeks, PDFont font, float ukuran, float x, float baseline, float spasi) throws IOException {
        isi.beginText();
        isi.setFont(font, ukuran);
        isi.setCharacterSpacing(spasi);
        isi.newLineAtOffset(x, baseline);
        isi.showText(aman(isiTeks));
        isi.setCharacterSpacing(0f);
        isi.endText();
    }

    private void teksTengah(String isiTeks, PDFont font, float ukuran, float tengah, float baseline, float spasi) throws IOException {
        float lebar = lebar(font, ukuran, aman(isiTeks)) + spasi * Math.max(0, aman(isiTeks).length() - 1);
        teks(isiTeks, font, ukuran, tengah - lebar / 2f, baseline, spasi);
    }

    private void teksRataKanan(String isiTeks, PDFont font, float ukuran, float kanan, float baseline) throws IOException {
        teksRataKanan(isiTeks, font, ukuran, kanan, baseline, 0f);
    }

    private void teksRataKanan(String isiTeks, PDFont font, float ukuran, float kanan, float baseline, float spasi) throws IOException {
        String teksAman = aman(isiTeks);
        float lebarTeks = lebar(font, ukuran, teksAman) + spasi * Math.max(0, teksAman.length() - 1);
        teks(isiTeks, font, ukuran, kanan - lebarTeks, baseline, spasi);
    }

    private float lebar(PDFont font, float ukuran, String isiTeks) throws IOException {
        return font.getStringWidth(isiTeks) / 1000f * ukuran;
    }

    private List<String> bungkus(String isiTeks, PDFont font, float ukuran, float maksimal) throws IOException {
        List<String> hasil = new ArrayList<>();
        String teks = aman(isiTeks).trim();
        if (teks.isEmpty()) {
            hasil.add("");
            return hasil;
        }

        StringBuilder baris = new StringBuilder();
        for (String kata : teks.split("\\s+")) {
            String calon = baris.length() == 0 ? kata : baris + " " + kata;
            if (lebar(font, ukuran, calon) <= maksimal) {
                baris.setLength(0);
                baris.append(calon);
                continue;
            }
            if (baris.length() > 0) {
                hasil.add(baris.toString());
                baris.setLength(0);
            }
            if (lebar(font, ukuran, kata) <= maksimal) {
                baris.append(kata);
                continue;
            }
            StringBuilder potong = new StringBuilder();
            for (char huruf : kata.toCharArray()) {
                if (lebar(font, ukuran, potong.toString() + huruf) > maksimal && potong.length() > 0) {
                    hasil.add(potong.toString());
                    potong.setLength(0);
                }
                potong.append(huruf);
            }
            baris.append(potong);
        }
        if (baris.length() > 0) {
            hasil.add(baris.toString());
        }
        return hasil;
    }

    private void bulat(float x, float atas, float w, float h, float r) throws IOException {
        float bawah = atas - h;
        float k = 0.5523f * r;
        isi.moveTo(x + r, bawah);
        isi.lineTo(x + w - r, bawah);
        isi.curveTo(x + w - r + k, bawah, x + w, bawah + r - k, x + w, bawah + r);
        isi.lineTo(x + w, atas - r);
        isi.curveTo(x + w, atas - r + k, x + w - r + k, atas, x + w - r, atas);
        isi.lineTo(x + r, atas);
        isi.curveTo(x + r - k, atas, x, atas - r + k, x, atas - r);
        isi.lineTo(x, bawah + r);
        isi.curveTo(x, bawah + r - k, x + r - k, bawah, x + r, bawah);
        isi.closePath();
    }

    /** Font standar PDF hanya mendukung WinAnsi; karakter di luar itu diganti. */
    private String aman(String teks) {
        if (teks == null) {
            return "";
        }
        String hasil = teks
            .replace('\u2013', '-')
            .replace('\u2014', '-')
            .replace('\u2212', '-')
            .replace('\u00a0', ' ')
            .replace('\t', ' ');
        StringBuilder bersih = new StringBuilder(hasil.length());
        for (int i = 0; i < hasil.length(); i++) {
            char huruf = hasil.charAt(i);
            bersih.append(huruf < 256 ? huruf : '?');
        }
        return bersih.toString();
    }

    /** Dipakai GUI untuk memastikan folder tujuan ada sebelum menyimpan. */
    public static void siapkanFolder(Path tujuan) throws IOException {
        Path folder = tujuan.toAbsolutePath().getParent();
        if (folder != null) {
            Files.createDirectories(folder);
        }
    }
}
