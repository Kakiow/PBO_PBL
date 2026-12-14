package com.simkas.cli;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class InputHelper {
    private final Scanner scanner;

    public InputHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    public String bacaTeks(String prompt) {
        System.out.print(prompt);
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "";
    }

    public String bacaWajib(String prompt) {
        String nilai = bacaTeks(prompt);
        if (nilai.isEmpty()) {
            throw new IllegalArgumentException("Input tidak boleh kosong.");
        }
        return nilai;
    }

    public long bacaLongPositif(String prompt) {
        String teks = bacaWajib(prompt);
        try {
            long angka = Long.parseLong(teks);
            if (angka <= 0) {
                throw new IllegalArgumentException("Angka harus lebih dari 0.");
            }
            return angka;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Input harus berupa angka bulat.");
        }
    }

    public BigDecimal bacaBigDecimalPositif(String prompt) {
        String teks = bacaWajib(prompt);
        try {
            BigDecimal nilai = new BigDecimal(teks);
            if (nilai.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Nominal harus lebih dari 0.");
            }
            return nilai;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Nominal harus berupa angka valid.");
        }
    }

    public LocalDate bacaTanggal(String prompt, LocalDate defaultJikaKosong) {
        String teks = bacaTeks(prompt);
        if (teks.isEmpty() && defaultJikaKosong != null) {
            return defaultJikaKosong;
        }
        try {
            return LocalDate.parse(teks);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format tanggal harus YYYY-MM-DD.");
        }
    }

    public void cetakJudul(String judul) {
        System.out.println("\n=== " + judul + " ===");
    }
}
