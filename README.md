# Dokumentasi Tugas Pemrograman Berorientasi Objek (PBO): Kelompok 7

Repositori ini merupakan dokumentasi resmi serta wadah pengembangan tugas mata kuliah **Pemrograman Berorientasi Objek (PBO)** oleh **Kelompok 7**. Fokus utama kegiatan pada repositori ini adalah mengadaptasi fitur dari proyek *Project-Based Learning* (PBL) **SIMKAS** (Sistem Informasi Pengelolaan Kas Kelas) dan membangunnya kembali menggunakan bahasa pemrograman **Java** dengan penerapan paradigma *Object-Oriented Programming* (OOP).

---

## 1. Identitas Kelompok

Berikut adalah daftar anggota **Kelompok 7** beserta direktori kerja dan berkas laporan masing-masing:

| No. | Nama Anggota | Direktori Kerja | Berkas Laporan |
| :--- | :--- | :--- | :--- |
| 1 | Ibni Andarta | [`Ibni_Andarta/`](./Ibni_Andarta/) | [`Laporan.md`](./Ibni_Andarta/Laporan.md) |
| 2 | Muhammad Ferdi Afiyanto | [`Muhammad_Ferdi_Afiyanto/`](./Muhammad_Ferdi_Afiyanto/) | [`Laporan.md`](./Muhammad_Ferdi_Afiyanto/Laporan.md) |
| 3 | Muhammad Nur Rochman | [`Muhammad_Nur_Rochman/`](./Muhammad_Nur_Rochman/) | [`Laporan.md`](./Muhammad_Nur_Rochman/Laporan.md) |
| 4 | Oktavian Kusuma Alghifari | [`Oktavian_Kusuma_Alghifari/`](./Oktavian_Kusuma_Alghifari/) | [`Laporan.md`](./Oktavian_Kusuma_Alghifari/Laporan.md) |

---

## 2. Tujuan dan Ruang Lingkup Tugas

Tugas ini bertujuan untuk mentransformasikan logika bisnis dari aplikasi web **SIMKAS** (yang sebelumnya dibangun secara prosedural menggunakan PHP Native, PostgreSQL, CSS Native, dan JavaScript Native) ke dalam rancangan perangkat lunak berorientasi objek menggunakan **Java**.

Setiap anggota kelompok memilih satu atau lebih fitur dari proyek PBL tersebut, merancang arsitektur kelasnya, kemudian mengimplementasikannya dengan memenuhi kaidah OOP berikut:

1. **Enkapsulasi (*Encapsulation*)**
   Pembungkusan data (atribut) dan perilaku (metode) ke dalam kelas dengan pengaturan hak akses (*access modifier* seperti `private`, `protected`, dan `public`) serta penyediaan metode *getter* dan *setter* untuk menjaga integritas data.
2. **Abstraksi (*Abstraction* & *Abstract Class*)**
   Penyederhanaan sistem melalui pendefinisian `abstract class` maupun `interface` sebagai kerangka dasar bagi entitas atau proses yang memiliki karakteristik umum namun memerlukan implementasi spesifik pada kelas turunan.
3. **Pewarisan (*Inheritance*)**
   Penurunan atribut dan metode dari kelas induk (*superclass*) ke kelas anak (*subclass*) guna menghindari duplikasi kode serta membentuk hierarki objek yang terstruktur.
4. **Polimorfisme (*Polymorphism*)**
   Penerapan perilaku yang beragam pada metode yang sama melalui mekanisme *method overriding* pada kelas turunan maupun *method overloading* di dalam satu kelas.
5. **Konsep OOP Pendukung Lainnya**
   Penggunaan konstruktor (*constructor*), kata kunci `this` dan `super`, komposisi atau agregasi antarobjek, modifier `static` dan `final`, serta penanganan eksepsi (*exception handling*) sesuai kebutuhan masing-masing modul.

---

## 3. Referensi Proyek PBL (SIMKAS)

Proyek sumber yang dijadikan acuan adalah aplikasi **SIMKAS**, yang memiliki beberapa modul fungsional utama sebagai berikut:

- **Autentikasi dan Manajemen Akun**: Registrasi, proses masuk (*login*), pengaturan kata sandi, dan pengelolaan profil pengguna.
- **Manajemen Grup dan Anggota**: Pembuatan grup kas serta pengaturan peran anggota (Admin, Bendahara, dan Anggota).
- **Manajemen Tagihan**: Pembuatan, penyuntingan, penghapusan, serta penetapan sasaran dan tenggat tagihan kas.
- **Pembayaran dan Verifikasi**: Pengajuan pembayaran oleh anggota beserta mekanisme verifikasi oleh Bendahara atau Admin.
- **Pencatatan Transaksi**: Pengelolaan catatan pemasukan dan pengeluaran kas.
- **Dashboard dan Laporan Keuangan**: Ringkasan saldo, rekapitulasi pemasukan dan pengeluaran, serta penyusunan laporan berdasarkan rentang waktu.

---

## 4. Antarmuka dan Mode Eksekusi Program

Implementasi program Java pada repositori ini tidak dibatasi pada satu jenis antarmuka. Anggota kelompok dapat memilih salah satu pendekatan berikut sesuai rancangan modul masing-masing:

- **Berbasis Terminal / *Command-Line Interface* (CLI)**: Program dijalankan dan dioperasikan secara interaktif melalui terminal atau konsol teks.
- **Berbasis Antarmuka Grafis / *Graphical User Interface* (GUI / HUD)**: Program dibangun menggunakan pustaka antarmuka grafis Java (seperti Java Swing atau JavaFX) untuk menampilkan elemen visual dan interaksi pengguna.

---

## 5. Struktur Repositori

```text
PBO_PBL/
├── Ibni_Andarta/
│   └── Laporan.md
├── Muhammad_Ferdi_Afiyanto/
│   └── Laporan.md
├── Muhammad_Nur_Rochman/
│   └── Laporan.md
├── Oktavian_Kusuma_Alghifari/
│   └── Laporan.md
├── .gitignore
└── README.md
```

Setiap direktori anggota memuat kode sumber Java hasil implementasi fitur pilihan beserta berkas `Laporan.md` yang mendokumentasikan analisis, rancangan kelas, penerapan konsep OOP, dan hasil pengujian program.

---

## 6. Panduan Umum Kompilasi dan Eksekusi

Untuk menjalankan implementasi Java dari masing-masing direktori anggota melalui terminal, pastikan **Java Development Kit (JDK)** telah terpasang pada perangkat, kemudian ikuti langkah umum berikut:

1. Periksa ketersediaan kompiler dan *runtime* Java:
   ```bash
   java -version
   javac -version
   ```
2. Masuk ke direktori anggota atau direktori sumber Java terkait:
   ```bash
   cd "<Nama_Direktori_Anggota>"
   ```
3. Kompilasi berkas sumber Java dan jalankan kelas utama (sesuaikan dengan nama kelas utama pada masing-masing implementasi):
   ```bash
   javac *.java
   java <NamaKelasUtama>
   ```

Untuk rincian struktur paket, dependensi tambahan (apabila menggunakan pustaka GUI eksternal), serta petunjuk pengoperasian spesifik tiap fitur, silakan merujuk pada berkas `Laporan.md` di dalam direktori masing-masing anggota.
