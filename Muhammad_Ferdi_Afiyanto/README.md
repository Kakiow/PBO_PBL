# SIMKAS — Ekspor Laporan (Java)

Salinan fitur **Unduh PDF** dan **Unduh XLSX** dari aplikasi PHP SIMKAS, ditulis ulang
sebagai aplikasi Java mandiri. Data tetap diambil dari database PostgreSQL yang sama;
yang berubah hanya lapisan pembuat berkasnya: bukan lagi browser print + `includes/xlsx.php`,
melainkan Apache PDFBox dan penulis OOXML native di dalam Java.

## Yang disalin dari versi PHP

| Bagian | PHP | Java |
| --- | --- | --- |
| Query laporan | `laporan/index.php`, `laporan/export_xlsx.php` | `LaporanService` (SQL identik) |
| Perhitungan ringkasan | loop atas baris yang sama | `Ringkasan` |
| Format tanggal & rupiah | `tanggal_id()`, `rupiah()` | `Format` |
| PDF | dialog cetak browser + `assets/css/print.css` | `PdfExporter` (PDFBox, A4) |
| XLSX | `includes/xlsx.php` (ZipArchive + OOXML) | `XlsxExporter` (`java.util.zip` + OOXML) |
| Nama berkas | `Laporan-Kas-<grup>-<mulai>-sd-<selesai>` | sama |

Isi PDF mengikuti dokumen cetak: kop SIMKAS, judul, identitas grup, periode,
tabel ringkasan (Pemasukan/Pengeluaran/Saldo), tabel rincian dengan header berulang
di setiap halaman, dan footer waktu cetak + nama pencetak. Isi XLSX mengikuti
workbook PHP: satu sheet "Laporan Kas", kop di baris 1–4, ringkasan baris 6–9,
header tabel di baris 11 (dibekukan), nominal sebagai angka berformat Rupiah.

## Kebutuhan

- JDK 17 atau lebih baru (diuji dengan OpenJDK 27).
- PostgreSQL yang sama dengan aplikasi PHP.
- Library sudah disertakan di `lib/`: PDFBox 2.0.35, FontBox, Commons Logging,
  driver PostgreSQL JDBC. Tidak perlu Maven/Gradle dan tidak perlu internet.

## Build

```bash
cd /PBO_PBL/Muhammad_Ferdi_Afiyanto
./build.sh
```

## Menjalankan GUI

```bash
./run.sh
```

Pilih grup, isi periode (`YYYY-MM-DD`), nama pencetak, dan peran, lalu klik
**Unduh PDF** atau **Unduh XLSX**. Nama berkas bawaan sama dengan versi PHP.

## Menjalankan lewat CLI

```bash
./run.sh --daftar-grup
./run.sh --grup 1 --mulai 2026-01-01 --selesai 2026-12-31 \
         --nama "Budi" --peran Admin --format both --out hasil
./run.sh --demo --out hasil          # data contoh, tanpa database
```

Opsi lengkap: `./run.sh --help`.

Contoh keluaran dari `--demo` tersedia di `contoh-hasil/` (satu PDF dan satu XLSX)
agar hasilnya bisa langsung dibuka tanpa menyiapkan database.

## Konfigurasi database

Sama seperti `config/koneksi.php`, dibaca dari environment:

| Variabel | Bawaan |
| --- | --- |
| `DB_HOST` | `127.0.0.1` |
| `DB_PORT` | `5432` |
| `DB_NAME` | `simkas` |
| `DB_USER` | `simkas` |
| `DB_PASS` | `SimkasLokal2026!` |
| `DB_SSLMODE` | `disable` |

Contoh:

```bash
DB_USER=postgres DB_PASS=rahasia ./run.sh --daftar-grup
```

## Struktur

```text
deepseek attempt/
├── build.sh, run.sh
├── contoh-hasil/             contoh PDF & XLSX dari data demo
├── lib/                      pdfbox, fontbox, commons-logging, postgresql
└── src/main/java/com/simkas/laporan/
    ├── App.java              entry point CLI + GUI
    ├── Database.java         koneksi JDBC dari environment
    ├── LaporanService.java   query grup & transaksi, validasi periode
    ├── Laporan.java, Meta.java, Transaksi.java, Ringkasan.java, Grup.java
    ├── Format.java           tanggal Indonesia, rupiah, nama berkas
    ├── PdfExporter.java      PDF A4 dengan PDFBox
    ├── XlsxExporter.java     XLSX OOXML dengan java.util.zip
    ├── LaporanFrame.java     GUI Swing
    └── DataDemo.java         data contoh untuk --demo
```

## Catatan

- Aplikasi Java ini tidak memakai sesi/login PHP. Grup dipilih langsung dan peran
  diisi manual; aturan akses tetap dijaga (hanya Admin/Bendahara yang boleh membuat
  laporan), sama seperti `cek_role()` pada menu Laporan.
- Berbeda dari PHP yang mengandalkan dialog cetak browser, PDF di sini dibuat
  langsung oleh aplikasi sehingga hasilnya tidak bergantung pada browser.
- Font PDF memakai Helvetica standar (WinAnsi). Karakter di luar Latin-1 diganti `?`;
  teks Indonesia sehari-hari tidak terpengaruh.
- Seluruh nominal dihitung dengan `BigDecimal` agar tidak ada pembulatan biner.
