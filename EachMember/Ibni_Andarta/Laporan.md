# Laporan Modul Pembayaran & Verifikasi (SIMKAS - Java OOP CLI)

- **Nama:** Ibni Andarta
- **Modul:** Tagihan, Pembayaran, dan Verifikasi (`tagihan/bayar.php` & `pembayaran/index.php`)
- **Lokasi Kode Terintegrasi:** `All/Simkas/src/com/simkas/pembayaran/` (14 file) & `All/Simkas/src/com/simkas/cli/MenuPembayaran.java` (1 file)

---

## 1. Class Diagram Modul (15 Class/Interface)

![Class Diagram Modul Tagihan, Pembayaran, dan Verifikasi](./mermaid-diagram.svg)

---

## 2. Alasan Desain OOP & SOLID (Sesuai Komponen 9)

- **`abstract class Pembayaran` → `PembayaranTunai` & `PembayaranNonTunai`:** Dipilih sebagai `abstract class` karena kedua jenis pembayaran berbagi atribut data dan siklus verifikasi (`setujui()`, `tolak()`), namun berbeda pada aturan validasi bukti. Pemanggilan `validasiKelengkapan()` dan `getRingkasanBukti()` berjalan secara polimorfik lewat tipe induk `Pembayaran` tanpa `if`/`switch` jenis.
- **`interface MetodePembayaran` → `MetodeTunai` & `MetodeTransfer`:** Dipilih sebagai `interface` karena hanya menetapkan kontrak perilaku kanal bayar (instruksi tujuan, kebutuhan bukti, dan pembuatan objek `Pembayaran`) tanpa menyimpan state bersama. Penambahan metode baru (misalnya `MetodeQris`) tidak memerlukan perubahan pada `PembayaranService` maupun alur `MenuPembayaran` (OCP).
- **`interface PembayaranRepository` & `TagihanRepository` → `PembayaranRepositoryDB` & `TagihanRepositoryDB`:** Dipakai sebagai `interface` agar kontrak akses database dipisah per domain (ISP) dan terlepas dari detail JDBC PostgreSQL. `PembayaranService` serta `TagihanService` menerima interface tersebut lewat constructor sehingga tidak bergantung pada class database konkret (DIP).
- **Pemisahan `PembayaranService`, `TagihanService`, `PembayaranMapper`, `TagihanAnggotaItem`, dan `MenuPembayaran`:** Logika bisnis (`Service`), eksekusi SQL/transaksi (`RepositoryDB`), konversi baris `ResultSet` (`PembayaranMapper`), DTO tagihan (`TagihanAnggotaItem`), dan antarmuka CLI (`MenuPembayaran`) dipisah sesuai SRP agar tidak ada SQL di entitas maupun file tampilan.
- **Enkapsulasi & Polimorfisme Statis:** Seluruh atribut entitas bersifat `private` tanpa properti `public`, dan perubahan status pembayaran hanya terjadi melalui `setujui()`/`tolak()` yang tervalidasi. *Method overloading* diterapkan pada `ajukanPembayaran(...)` di `PembayaranService` serta `sudahAdaPembayaranAktif(...)` di `PembayaranRepository`.

---

## 3. Pemetaan Spesifikasi Minimal & Cara Menjalankan (`All/Simkas`)

| Komponen Panduan | Penerapan pada Modul di `All/Simkas` |
|---|---|
| **Class (≥ 3 konkret)** | 11 class konkret (`PembayaranTunai`, `PembayaranNonTunai`, `MetodeTunai`, `MetodeTransfer`, `PembayaranService`, `TagihanService`, `PembayaranRepositoryDB`, `TagihanRepositoryDB`, `PembayaranMapper`, `TagihanAnggotaItem`, `MenuPembayaran`). |
| **Enkapsulasi** | Semua field `private`; akses melalui constructor, getter, dan method bisnis `setujui()` / `tolak()`. |
| **Pewarisan & Polimorfisme** | `Pembayaran` → `PembayaranTunai`, `PembayaranNonTunai` (*overriding* 4 abstract method, dipanggil lewat tipe `Pembayaran`); *overloading* di `ajukanPembayaran(...)` dan `sudahAdaPembayaranAktif(...)`. |
| **Interface (≥ 1 + 2 impl)** | `MetodePembayaran` (`MetodeTunai`, `MetodeTransfer`), serta `PembayaranRepository` & `TagihanRepository`. |
| **SRP & DIP** | Pemisahan Model–Service–Repository–Mapper–CLI (SRP); `PembayaranService` & `TagihanService` menerima interface repository/metode lewat constructor dari `MenuPembayaran` (DIP). |
| **OCP & Demo Tambah Jenis** | Tambah `MetodeQris implements MetodePembayaran` di `com.simkas.pembayaran` dan daftarkan `new MetodeQris()` di `MenuPembayaran.daftarMetode` tanpa mengubah `PembayaranService`. |

```bash
# Kompilasi dan jalankan aplikasi terintegrasi (pastikan PostgreSQL aktif)
cd "All/Simkas"
./build.sh
./run.sh
```
