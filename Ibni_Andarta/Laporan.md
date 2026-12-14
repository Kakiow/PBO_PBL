# Laporan Modul Pembayaran & Verifikasi (SIMKAS - Java OOP CLI)

- **Nama:** Ibni Andarta
- **Modul:** Pembayaran & Verifikasi (`tagihan/bayar.php` + `pembayaran/index.php`)
- **Antarmuka:** Terminal / *Command-Line Interface* (CLI)

---

## 1. Diagram Class Modul

```mermaid
classDiagram
    class Pembayaran {
        <<abstract>>
        -long idPembayaran
        -String namaAnggota
        -String judulTagihan
        -double jumlah
        -LocalDateTime tanggalPembayaran
        -String berkasBukti
        -String status
        -String diverifikasiOleh
        -String catatanPenolakan
        +getNamaMetode()* String
        +wajibBukti()* boolean
        +validasiKelengkapan()* void
        +getRingkasanBukti()* String
        +setujui(String verifikator) void
        +tolak(String verifikator, String alasan) void
    }

    class PembayaranTunai {
        +getNamaMetode() String
        +wajibBukti() boolean
        +validasiKelengkapan() void
        +getRingkasanBukti() String
    }

    class PembayaranNonTunai {
        -String namaKanal
        +getNamaMetode() String
        +wajibBukti() boolean
        +validasiKelengkapan() void
        +getRingkasanBukti() String
    }

    class MetodePembayaran {
        <<interface>>
        +getNamaMetode() String
        +getDeskripsi() String
        +butuhBukti() boolean
        +getInstruksiTujuan(String infoGrup) String
        +buatPembayaran(long id, String nama, String judul, double jumlah, String bukti) Pembayaran
    }

    class MetodeTunai
    class MetodeTransfer

    class PembayaranRepository {
        <<interface>>
        +simpan(Pembayaran p) void
        +perbarui(Pembayaran p) void
        +cariById(long id) Pembayaran
        +ambilAntreanMenunggu() List~Pembayaran~
        +ambilRiwayat() List~Pembayaran~
        +catatPemasukanKas(Pembayaran p, String verifikator) void
    }

    class InMemoryPembayaranRepository

    class PembayaranService {
        -PembayaranRepository repository
        -List~MetodePembayaran~ daftarMetode
        +ajukanPembayaran(...) Pembayaran
        +setujuiPembayaran(long id, String verifikator) Pembayaran
        +tolakPembayaran(long id, String verifikator, String alasan) Pembayaran
    }

    class Main

    Pembayaran <|-- PembayaranTunai
    Pembayaran <|-- PembayaranNonTunai
    MetodePembayaran <|.. MetodeTunai
    MetodePembayaran <|.. MetodeTransfer
    PembayaranRepository <|.. InMemoryPembayaranRepository
    PembayaranService --> PembayaranRepository
    PembayaranService --> MetodePembayaran
    Main --> PembayaranService
```

---

## 2. Alasan Desain OOP & SOLID (10 File)

- **`abstract class Pembayaran` -> `PembayaranTunai` & `PembayaranNonTunai` (`model/`):** Dipakai sebagai induk karena kedua jenis pembayaran berbagi data dan siklus verifikasi (`Menunggu` -> `Disetujui`/`Ditolak`), tetapi berbeda pada aturan validasi bukti. Pemanggilan `validasiKelengkapan()` dan `getRingkasanBukti()` berjalan secara polimorfik tanpa `if`/`switch` jenis.
- **`interface MetodePembayaran` -> `MetodeTunai` & `MetodeTransfer` (`metode/`):** Dipilih sebagai interface strategi karena setiap kanal bayar mendefinisikan instruksi tujuan dan pembuatan objek `Pembayaran` masing-masing. Penambahan metode baru (misalnya `MetodeQris`) saat demo OCP tidak mengubah `PembayaranService`.
- **`interface PembayaranRepository` -> `InMemoryPembayaranRepository` (`repository/`):** Memisahkan akses penyimpanan data dan pencatatan pemasukan kas dari entitas maupun logika bisnis (SRP). Saat terintegrasi penuh, implementasi ini dapat diganti ke JDBC/PostgreSQL tanpa mengubah service.
- **`PembayaranService` (`service/`) & `Main` (`Main.java`):** `PembayaranService` menerima `PembayaranRepository` dan `List<MetodePembayaran>` lewat constructor (DIP) dan hanya mengurus logika bisnis, sementara `Main` hanya menangani menu dan input terminal (SRP).
- **Enkapsulasi Penuh:** Seluruh atribut bersifat `private` tanpa properti `public`, dan perubahan status pembayaran hanya terjadi melalui method `setujui()` serta `tolak()` yang memvalidasi aturan bisnis.

---

## 3. Cara Kompilasi, Menjalankan, dan Demo OCP

```bash
cd "Ibni_Andarta/PembayaranVerifikasi"
mkdir -p out
javac -d out src/model/*.java src/metode/*.java src/repository/*.java src/service/*.java src/*.java
java -cp out Main
```

### Skenario Demo OCP (Tambah 1 Jenis Baru)
1. Buat 1 file baru `src/metode/MetodeQris.java` yang mengimplementasikan `MetodePembayaran` (mengembalikan `new PembayaranNonTunai(..., "QRIS")`).
2. Tambahkan `new MetodeQris()` ke `daftarMetode` di `src/Main.java`.
3. `PembayaranService`, `Pembayaran`, dan `PembayaranRepository` tidak perlu diubah sama sekali, namun pilihan QRIS langsung tampil dan tervalidasi di menu terminal.
