# Laporan Modul Ekspor Laporan Kas SIMKAS (PDF dan XLSX)

**Nama:** Muhammad Ferdi Afiyanto  
**Kelompok:** 7  
**Mata kuliah:** Pemrograman Berorientasi Objek (PBO)  
**Modul:** Laporan dan tampilan (ekspor laporan kas ke PDF dan XLSX)  
**Proyek asal (PBL):** SIMKAS — Sistem Informasi Manajemen Kas, PHP native + PostgreSQL

---

## 1. Studi kasus

SIMKAS mencatat pemasukan dan pengeluaran kas tiap grup kelas. Admin atau Bendahara
dapat mengunduh laporan kas untuk satu periode dalam dua bentuk: **PDF** untuk dicetak
dan **XLSX** untuk diolah lagi di spreadsheet.

Pada versi PHP, alur ini dikerjakan oleh halaman web:

- `laporan/index.php` mengambil data transaksi, menghitung pemasukan/pengeluaran/saldo,
  lalu menampilkan halaman cetak.
- Tombol "Unduh PDF" membuka dialog cetak browser dengan `assets/css/print.css`.
- Tombol "Unduh XLSX" memanggil `laporan/export_xlsx.php` yang memakai `includes/xlsx.php`
  (`ZipArchive` + OOXML) untuk menulis workbook.

Modul yang saya kerjakan menulis ulang alur tersebut sebagai aplikasi Java mandiri
dengan package `com.simkas.laporan`. Database PostgreSQL tetap sama dan query-nya
identik. Yang berubah hanya lapisan pembuat berkas: browser print dan `includes/xlsx.php`
diganti Apache PDFBox dan penulis OOXML native di dalam Java. Hasilnya bisa dipakai
lewat GUI Swing maupun CLI.

---

## 2. Kondisi awal (PHP)

Inti alur lama (ringkasan dari `laporan/index.php` dan `laporan/export_xlsx.php`):

```php
// laporan/index.php
$stmt = $conn->prepare("
    SELECT t.tanggal_transaksi, k.nama_kategori, t.jenis, t.jumlah, t.deskripsi
    FROM transaksi t JOIN kategori k ON k.id = t.id_kategori
    WHERE t.id_grup = ? AND t.tanggal_transaksi BETWEEN ? AND ?
    ORDER BY t.tanggal_transaksi DESC, t.id DESC
");
$stmt->execute([$id_grup, $mulai, $selesai]);
$pemasukan = $pengeluaran = 0;
foreach ($stmt as $row) {
    if (strtolower($row['jenis']) === 'pemasukan') {
        $pemasukan += $row['jumlah'];
    } else {
        $pengeluaran += $row['jumlah'];
    }
}
$saldo = $pemasukan - $pengeluaran;
```

- **PDF**: HTML + `print.css` dikirim ke browser, lalu pengguna menekan tombol cetak.
- **XLSX**: `includes/xlsx.php` membangun XML OOXML dan mengemasnya dengan `ZipArchive`.
- **Nama berkas**: `Laporan-Kas-<slug grup>-<mulai>-sd-<selesai>.<ext>`.

Masalah yang terlihat pada kode awal beserta penyelesaiannya pada hasil Java:

| Masalah pada kode awal | Penyelesaian di Java |
| --- | --- |
| Query SQL, hitung ringkasan, format tanggal/rupiah, dan penyusunan berkas tercampur dalam halaman PHP | Dipisah menjadi `LaporanService`, `Ringkasan`, `Format`, `PdfExporter`, `XlsxExporter` (SRP) |
| PDF bergantung pada dialog cetak browser dan CSS, tidak bisa dibuat tanpa browser | `PdfExporter` menulis PDF A4 langsung dengan PDFBox |
| Pembuatan XLSX hanya ada di PHP (`ZipArchive`), tidak bisa dipakai aplikasi lain | `XlsxExporter` menulis OOXML dengan `java.util.zip`, tanpa pustaka pihak ketiga |
| Data laporan berupa array asosiatif dari query, aturan bisnis tidak terlindungi | Entitas `Transaksi`, `Laporan`, `Meta`, `Ringkasan`, `Grup` dengan atribut `private final` |
| Pemeriksaan tanggal dan peran tersebar di halaman | Validasi dipusatkan di `LaporanService.ambil()` |
| Penjumlahan uang memakai float | Semua nominal memakai `BigDecimal` |

---

## 3. Struktur hasil

Semua class berada pada satu package, `com.simkas.laporan`.

| Kelompok | Class | Peran |
| --- | --- | --- |
| Entitas | `Grup`, `Transaksi`, `Meta`, `Ringkasan`, `Laporan` | Data laporan dan aturan sederhana |
| Service | `LaporanService` | Query grup & transaksi, validasi periode dan peran, menyusun `Laporan` |
| Akses database | `Database` (class bersama) | Koneksi JDBC dari environment |
| Ekspor | `PdfExporter`, `XlsxExporter` | Menulis laporan ke PDF dan XLSX |
| Pendukung | `Format` | Tanggal Indonesia, rupiah, slug, nama berkas, label peran |
| Tampilan | `LaporanFrame`, `App` | GUI Swing dan antarmuka CLI |
| Data contoh | `DataDemo` | Data demo untuk `--demo` tanpa database |

### Class diagram modul

```mermaid
classDiagram
    class App {
        +main(args) void
    }
    class LaporanFrame {
        -LaporanService service
        -JComboBox grupCombo
        -JTextField mulaiField
        -JTextField selesaiField
        -JTextField namaField
        -JComboBox peranCombo
        -JLabel status
        +LaporanFrame()
    }
    class LaporanService {
        -Database database
        +LaporanService(Database)
        +daftarGrup() List~Grup~
        +cariGrup(long) Grup
        +ambil(Grup, String, String, String, String) Laporan
        +ringkas(Laporan) String
    }
    class Database {
        -String host
        -String port
        -String nama
        -String pengguna
        -String sandi
        -String sslmode
        +Database()
        +Database(Map)
        +connect() Connection
    }
    class Grup {
        -long id
        -String nama
        +getId() long
        +getNama() String
    }
    class Transaksi {
        -LocalDate tanggalTransaksi
        -String namaKategori
        -String jenis
        -BigDecimal jumlah
        -String deskripsi
        +isPemasukan() boolean
        +getDeskripsiAtauKategori() String
    }
    class Meta {
        -String judul
        -String grup
        -String periode
        -String dicetak
        -String oleh
    }
    class Ringkasan {
        -BigDecimal pemasukan
        -BigDecimal pengeluaran
        +tambah(Transaksi) void
        +getSaldo() BigDecimal
    }
    class Laporan {
        -Grup grup
        -Meta meta
        -Ringkasan ringkasan
        -List~Transaksi~ baris
        -String mulai
        -String selesai
        +getNamaBerkas(String) String
    }
    class PdfExporter {
        +tulis(Laporan, Path)$ void
    }
    class XlsxExporter {
        +tulis(Laporan, Path)$ void
    }
    class Format {
        +tanggalId(LocalDate)$ String
        +rupiah(BigDecimal)$ String
        +namaBerkas(String, String, String, String)$ String
    }
    class DataDemo {
        +buat()$ Laporan
        +buatKosong()$ Laporan
    }

    App ..> LaporanService
    App ..> LaporanFrame
    App ..> PdfExporter
    App ..> XlsxExporter
    App ..> DataDemo
    LaporanFrame --> LaporanService
    LaporanFrame ..> PdfExporter
    LaporanFrame ..> XlsxExporter
    LaporanService --> Database
    LaporanService ..> Grup
    LaporanService ..> Transaksi
    LaporanService ..> Ringkasan
    LaporanService ..> Laporan
    Laporan *-- Grup
    Laporan *-- Meta
    Laporan *-- Ringkasan
    Laporan o-- Transaksi
    Ringkasan ..> Transaksi
    PdfExporter ..> Laporan
    XlsxExporter ..> Laporan
    DataDemo ..> Laporan
```

Keterangan: `*--` komposisi, `o--` agregasi, `-->` asosiasi, `..>` ketergantungan.

---

## 4. Kode utama

### 4.1 Entitas

Atribut semua entitas `private final` dan diisi lewat constructor. Entitas tidak
mengandung SQL. `Laporan` membungkus daftar baris agar tidak bisa diubah dari luar.

```java
public class Laporan {
    private final Grup grup;
    private final Meta meta;
    private final Ringkasan ringkasan;
    private final List<Transaksi> baris;
    private final String mulai;
    private final String selesai;

    public Laporan(Grup grup, Meta meta, Ringkasan ringkasan, List<Transaksi> baris,
                   String mulai, String selesai) {
        this.grup = grup;
        this.meta = meta;
        this.ringkasan = ringkasan;
        this.baris = Collections.unmodifiableList(baris);
        this.mulai = mulai;
        this.selesai = selesai;
    }
}
```

```java
public class Transaksi {
    private final LocalDate tanggalTransaksi;
    private final String namaKategori;
    private final String jenis;
    private final BigDecimal jumlah;
    private final String deskripsi;

    public boolean isPemasukan() {
        return "Pemasukan".equalsIgnoreCase(jenis);
    }

    public String getDeskripsiAtauKategori() {
        return Format.teksAtau(deskripsi, namaKategori == null ? "" : namaKategori);
    }
}
```

`Ringkasan` menghitung total dari baris yang sama, tanpa query `SUM` terpisah:

```java
public class Ringkasan {
    private BigDecimal pemasukan = BigDecimal.ZERO;
    private BigDecimal pengeluaran = BigDecimal.ZERO;

    public void tambah(Transaksi transaksi) {
        if (transaksi.isPemasukan()) {
            pemasukan = pemasukan.add(transaksi.getJumlah());
        } else {
            pengeluaran = pengeluaran.add(transaksi.getJumlah());
        }
    }

    public BigDecimal getSaldo() {
        return pemasukan.subtract(pengeluaran);
    }
}
```

### 4.2 Service dan akses database

`LaporanService` menerima `Database` lewat constructor. Class ini memegang query SQL,
validasi tanggal, dan pemeriksaan peran.

```java
public class LaporanService {
    private static final String SQL =
        "SELECT t.tanggal_transaksi, k.nama_kategori, t.jenis, t.jumlah, t.deskripsi "
      + "FROM transaksi t JOIN kategori k ON k.id = t.id_kategori "
      + "WHERE t.id_grup = ? AND t.tanggal_transaksi BETWEEN ? AND ? "
      + "ORDER BY t.tanggal_transaksi DESC, t.id DESC";

    private final Database database;

    public LaporanService(Database database) {
        this.database = database;
    }

    public Laporan ambil(Grup grup, String mulai, String selesai,
                         String namaUser, String peran) throws SQLException {
        if (grup == null) {
            throw new IllegalArgumentException("Tidak ada grup aktif.");
        }
        if (!bolehLihatLaporan(peran)) {
            throw new IllegalArgumentException("Peran " + peran + " tidak memiliki akses ke laporan.");
        }
        String m = Format.tanggalValid(mulai) ? mulai : Format.hariIni().withDayOfMonth(1).toString();
        String s = Format.tanggalValid(selesai) ? selesai : Format.hariIni().toString();
        if (m.compareTo(s) > 0) {
            throw new IllegalArgumentException("Tanggal mulai tidak boleh setelah tanggal selesai.");
        }
        // query, isi List<Transaksi>, tambahkan ke Ringkasan, susun Meta, lalu:
        return new Laporan(grup, meta, ringkasan, baris, m, s);
    }

    private boolean bolehLihatLaporan(String peran) {
        return "Admin".equals(peran) || "Bendahara".equals(peran);
    }
}
```

`Database` membaca konfigurasi dari environment (`DB_HOST`, `DB_PORT`, `DB_NAME`,
`DB_USER`, `DB_PASS`, `DB_SSLMODE`) dengan nilai bawaan yang sama seperti
`config/koneksi.php`.

### 4.3 Format

`Format` adalah class utilitas `final` dengan constructor `private`. Isinya helper
statis: `tanggalId()` (dua overload untuk `LocalDate` dan `LocalDateTime`), `rupiah()`,
`angkaXlsx()`, `slug()`, `namaBerkas()`, dan `labelPeran()`. Tanggal dan uang mengikuti
perilaku PHP memakai zona `Asia/Jakarta` dan `RoundingMode.HALF_UP`.

### 4.4 Ekspor PDF dan XLSX

`PdfExporter` dan `XlsxExporter` adalah class utilitas dengan method statis
`tulis(Laporan, Path)`. Keduanya hanya membaca objek `Laporan`; tidak ada query SQL.
`LaporanFrame` dan `App` memanggil keduanya, sehingga exporter terpakai di GUI dan CLI.

```java
PdfExporter.tulis(laporan, berkas);   // Apache PDFBox, A4
XlsxExporter.tulis(laporan, berkas);  // java.util.zip + OOXML, satu sheet "Laporan Kas"
```

Isi PDF: kop SIMKAS, judul, identitas grup, periode, tabel ringkasan
(Pemasukan/Pengeluaran/Saldo), tabel rincian dengan header berulang di tiap halaman,
dan footer waktu cetak + nama pencetak. Isi XLSX: kop baris 1–4, ringkasan baris 6–9,
header tabel baris 11 (dibekukan), nominal sebagai angka berformat Rupiah.

### 4.5 Tampilan

`LaporanFrame` (Swing) berisi pilihan grup, periode, nama pencetak, peran, dan tombol
**Unduh PDF** / **Unduh XLSX**. `App` menangani argumen CLI dan membuka GUI bila
dijalankan tanpa argumen. Semua akses data lewat `LaporanService`.

---

## 5. Hasil pengujian

Pengujian dijalankan di folder `Muhammad_Ferdi_Afiyanto` dengan OpenJDK 27 dan
database lokal berisi satu grup.

**1. Mode demo dengan data contoh (tanpa database)**

```text
$ ./run.sh --demo --out hasil
Mode demo: memakai data contoh (tanpa database).
45 transaksi | Pemasukan Rp 17.700.000 | Pengeluaran Rp 8.850.000 | Saldo Rp 8.850.000
PDF  : .../hasil/Laporan-Kas-Kelas-2G-Informatika-2026-01-01-sd-2026-12-31.pdf
XLSX : .../hasil/Laporan-Kas-Kelas-2G-Informatika-2026-01-01-sd-2026-12-31.xlsx
```

**2. Laporan tanpa transaksi**

```text
$ ./run.sh --demo-kosong --out hasil
0 transaksi | Pemasukan Rp 0 | Pengeluaran Rp 0 | Saldo Rp 0
PDF  : .../Laporan-Kas-Grup-Tanpa-Transaksi-2026-12-01-sd-2026-12-31.pdf
XLSX : .../Laporan-Kas-Grup-Tanpa-Transaksi-2026-12-01-sd-2026-12-31.xlsx
```

**3. Daftar grup dari database**

```text
$ ./run.sh --daftar-grup
Daftar grup:
  1  Kelas A
```

**4. Validasi ditolak**

```text
$ ./run.sh --grup 1 --mulai 2026-01-01 --selesai 2026-12-31 --peran Anggota
Gagal: Peran Anggota tidak memiliki akses ke laporan.

$ ./run.sh --grup 9999 --mulai 2026-01-01 --selesai 2026-12-31
Gagal: Grup dengan id 9999 tidak ditemukan.

$ ./run.sh --grup 1 --mulai 2026-12-31 --selesai 2026-01-01
Gagal: Tanggal mulai tidak boleh setelah tanggal selesai.

$ ./run.sh --demo --format doc
Gagal: --format harus pdf, xlsx, atau both.
```

Contoh berkas hasil mode demo tersedia di `contoh-hasil/`. Berkas PDF dan XLSX
berhasil dibuat dan bisa dibuka. GUI Swing belum saya uji secara visual.

---

## 6. Pemetaan ke spesifikasi minimal

| No | Komponen | Bukti pada modul | Status |
| --- | --- | --- | --- |
| 1 | Class | `Grup`, `Transaksi`, `Meta`, `Ringkasan`, `Laporan`, `LaporanService`, `PdfExporter`, `XlsxExporter`, `Format`, `LaporanFrame`, `App` (di luar `Database`) | Terpenuhi |
| 2 | Enkapsulasi | Semua atribut entitas `private final`, diisi lewat constructor, diakses lewat getter; `Laporan.baris` tidak bisa diubah dari luar | Terpenuhi |
| 3 | Pewarisan dan polimorfisme | `LaporanFrame extends JFrame` dan `@Override toString()` pada `Grup`; belum ada hierarki 1 class induk + 2 subclass dengan method yang dipanggil lewat tipe induk | **Belum terpenuhi** |
| 4 | Interface | Belum ada interface dengan 2 class implementasi | **Belum terpenuhi** |
| 5 | SRP | Entitas tanpa SQL; query hanya di `LaporanService`; tampilan di `LaporanFrame`/`App`; penulisan berkas di `PdfExporter`/`XlsxExporter` | Terpenuhi |
| 6 | DIP | `LaporanService` dan `LaporanFrame` membuat `new Database()` sendiri; belum ada dependensi bertipe interface/abstract class lewat constructor | **Belum terpenuhi** |
| 7 | OCP | Menambah format atau jenis laporan baru saat ini menuntut perubahan pada `App` dan `LaporanFrame` | **Belum terpenuhi** |
| 8 | Abstract class | Opsional; belum dipakai | Opsional |
| 9 | Dokumentasi | Class diagram modul dan alasan desain ada di dokumen ini | Terpenuhi |

Catatan: komponen 3, 4, 6, dan 7 belum ada di kode saat laporan ini ditulis. Bagian
"Rencana perbaikan" di bawah menjelaskan perubahan yang diperlukan agar keempat
komponen tersebut terpenuhi.

---

## 7. Alasan desain

- **Entitas dipisah dari service dan exporter.** `Transaksi`, `Laporan`, `Meta`, dan
  `Ringkasan` hanya menyimpan data dan aturan sederhana. Perubahan database atau
  perubahan tampilan berkas tidak menyentuh entitas.
- **`LaporanService` memegang query dan validasi.** Semua aturan (peran Admin/Bendahara,
  periode yang valid, urutan tanggal) ada di satu tempat, sehingga GUI dan CLI memakai
  aturan yang sama.
- **`Format` berupa class utilitas statis.** Format tanggal, rupiah, dan nama berkas
  dipakai beberapa class tanpa perlu objek; constructor `private` mencegah pembuatan
  objek yang tidak berguna.
- **`PdfExporter` dan `XlsxExporter` dipisah.** Keduanya punya tanggung jawab berbeda
  (PDF A4 vs workbook OOXML). Memisahkannya menjaga setiap class tetap pendek dan mudah
  diuji.
- **`BigDecimal` untuk uang.** Menghindari kesalahan pembulatan biner pada perhitungan
  saldo.
- **`DataDemo` terpisah dari service.** Data contoh bisa dipakai tanpa database, sehingga
  ekspor PDF/XLSX tetap bisa diperiksa walaupun database belum siap.

---

## 8. Rencana perbaikan

Perubahan berikut diperlukan agar modul memenuhi spesifikasi minimal:

1. **Hierarki laporan (komponen 3 dan 8).** Buat `abstract class Laporan` atau class
   induk `PenyusunLaporan` dengan subclass `LaporanKas` dan `LaporanKosong`, lalu
   panggil method-nya lewat tipe induk.
2. **Interface ekspor (komponen 4).** Buat `interface EksporLaporan` dengan method
   `tulis(Laporan, Path)` dan dua implementasi: `PdfExporter` dan `XlsxExporter`.
   `LaporanFrame` dan `App` memanggil lewat tipe `EksporLaporan`.
3. **Dependensi lewat constructor (komponen 6).** Buat `interface LaporanRepository`
   dengan implementasi `DatabaseLaporanRepository`. `LaporanService` menerima
   `LaporanRepository` lewat constructor, sehingga bisa diuji dengan stub tanpa
   database.
4. **Tambah jenis baru tanpa mengubah pemakai (komponen 7).** Dengan `EksporLaporan`,
   format baru (misalnya CSV) cukup ditambah sebagai class baru. Pengguna memilih
   implementasi dari daftar, dan `LaporanFrame`/`App` tidak berubah.

---

## 9. Cara menjalankan

Kebutuhan: JDK 17 atau lebih baru (diuji dengan OpenJDK 27). Library sudah ada di
`lib/`: PDFBox 2.0.35, FontBox, Commons Logging, driver PostgreSQL JDBC.

```bash
cd Muhammad_Ferdi_Afiyanto
./build.sh
./run.sh                                              # GUI
./run.sh --demo --out hasil                           # CLI, data contoh tanpa database
./run.sh --grup 1 --mulai 2026-01-01 --selesai 2026-12-31 \
         --nama "Budi" --peran Admin --format both --out hasil
./run.sh --daftar-grup
./run.sh --help
```

Konfigurasi database dibaca dari environment: `DB_HOST`, `DB_PORT`, `DB_NAME`,
`DB_USER`, `DB_PASS`, `DB_SSLMODE`.
