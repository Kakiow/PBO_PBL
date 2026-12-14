# SIMKAS - Modul Grouping (CLI)

Versi ini menggunakan Java CLI (terminal), bukan Swing/NetBeans.

## Struktur folder

```text
simkas_grouping_cli/
├── .vscode/
│   └── settings.json
├── lib/
│   ├── postgresql-42.7.15.jar
│   └── jbcrypt-0.4.jar
└── src/
    ├── Main.java
    └── backend/
        ├── Database.java
        ├── database.properties
        ├── entities/
        ├── interfaces/
        ├── repositories/
        └── services/
```

## Persiapan

1. Pastikan Java JDK sudah terpasang.
2. Pastikan PostgreSQL berjalan dan database `simkas_pbo` sudah tersedia.
3. Buka `src/backend/database.properties`, lalu sesuaikan URL, username, dan password PostgreSQL dengan komputer masing-masing.
4. Pastikan tabel dan enum SIMKAS yang digunakan modul grouping sudah dibuat di database.

## Menjalankan di VS Code

Buka folder proyek ini di VS Code. Tunggu Java Extension Pack selesai memuat proyek, lalu buka `src/Main.java` dan klik **Run**.

Alternatif melalui terminal dari folder proyek:

### macOS / Linux

```bash
mkdir -p out
javac -cp "lib/*" -d out $(find src -name "*.java")
cp src/backend/database.properties out/backend/
java -cp "out:lib/*" Main
```

### Windows (PowerShell)

```powershell
New-Item -ItemType Directory -Force out
javac -cp "lib/*" -d out (Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName })
New-Item -ItemType Directory -Force out/backend
Copy-Item src/backend/database.properties out/backend/
java -cp "out;lib/*" Main
```

## Fitur CLI

- Menampilkan grup milik pengguna.
- Membuat grup (pembuat otomatis menjadi Admin).
- Bergabung menggunakan kode grup.
- Melihat detail dan mengubah informasi grup.
- Melihat daftar anggota.
- Mengubah peran dan mengeluarkan anggota (khusus Admin).
- Menghapus grup (khusus Admin).

Saat program dijalankan, pilih **Login** jika sudah memiliki akun atau **Register** untuk membuat akun baru. Password disimpan dalam bentuk hash BCrypt. Akun baru otomatis dibuat aktif.

## Fitur autentikasi

- Register dengan nama, email, dan password.
- Validasi format email dan konfirmasi password.
- Password minimal 6 karakter dan disimpan menggunakan BCrypt.
- Login menggunakan email dan password.

Pastikan file `src/backend/database.properties` berisi konfigurasi PostgreSQL yang sesuai.
