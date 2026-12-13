package com.simkas.laporan;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;

/**
 * Kumpulan format tampilan yang mengikuti helper PHP SIMKAS
 * (tanggal_id, rupiah, xlsx_nama_berkas).
 */
public final class Format {

    public static final ZoneId ZONA = ZoneId.of("Asia/Jakarta");

    private static final String[] BULAN = {
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    };

    private Format() {
    }

    /** "2026-10-24" yang benar-benar ada; menolak "abc" atau "2026-13-40". */
    public static boolean tanggalValid(String nilai) {
        if (nilai == null) {
            return false;
        }
        try {
            LocalDate.parse(nilai);
            return nilai.length() == 10;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /** "2026-10-24" -> "24 Okt 2026". */
    public static String tanggalId(LocalDate tanggal) {
        if (tanggal == null) {
            return "-";
        }
        return tanggal.getDayOfMonth() + " " + BULAN[tanggal.getMonthValue() - 1] + " " + tanggal.getYear();
    }

    /** "24 Okt 2026, 14.05". */
    public static String tanggalId(LocalDateTime waktu) {
        if (waktu == null) {
            return "-";
        }
        String jam = String.format("%02d.%02d", waktu.getHour(), waktu.getMinute());
        return tanggalId(waktu.toLocalDate()) + ", " + jam;
    }

    public static LocalDate hariIni() {
        return LocalDate.now(ZONA);
    }

    public static LocalDateTime sekarang() {
        return LocalDateTime.now(ZONA);
    }

    /** Rp 1.250.000 — pembulatan setengah ke atas seperti number_format PHP. */
    public static String rupiah(BigDecimal nilai) {
        BigDecimal angka = (nilai == null ? BigDecimal.ZERO : nilai).setScale(0, RoundingMode.HALF_UP);
        String digit = angka.abs().toPlainString();
        StringBuilder hasil = new StringBuilder();

        for (int i = 0; i < digit.length(); i++) {
            if (i > 0 && (digit.length() - i) % 3 == 0) {
                hasil.append('.');
            }
            hasil.append(digit.charAt(i));
        }

        return (angka.signum() < 0 ? "-" : "") + "Rp " + hasil;
    }

    /** Angka untuk sel XLSX: dua desimal lalu nol di belakang dibuang. */
    public static String angkaXlsx(BigDecimal nilai) {
        BigDecimal angka = (nilai == null ? BigDecimal.ZERO : nilai).setScale(2, RoundingMode.HALF_UP);
        if (angka.signum() == 0) {
            return "0";
        }
        return angka.stripTrailingZeros().toPlainString();
    }

    /** Nama grup -> bagian nama berkas yang aman. */
    public static String slug(String teks) {
        String slug = (teks == null ? "" : teks).replaceAll("[^A-Za-z0-9]+", "-");
        slug = slug.replaceAll("^-+", "").replaceAll("-+$", "");
        return slug.isEmpty() ? "Grup" : slug;
    }

    /** Laporan-Kas-Grup-2026-01-01-sd-2026-12-31.xlsx */
    public static String namaBerkas(String namaGrup, String mulai, String selesai, String ekstensi) {
        return "Laporan-Kas-" + slug(namaGrup) + "-" + mulai + "-sd-" + selesai + "." + ekstensi;
    }

    public static String labelPeran(String peran) {
        if ("Admin".equals(peran)) {
            return "Admin / Pengelola";
        }
        if ("Bendahara".equals(peran)) {
            return "Bendahara";
        }
        if ("Anggota".equals(peran)) {
            return "Anggota";
        }
        return "Belum ada grup";
    }

    public static String teksAtau(Object utama, String cadangan) {
        String teks = utama == null ? "" : utama.toString().trim();
        return teks.isEmpty() ? cadangan : teks;
    }
}
