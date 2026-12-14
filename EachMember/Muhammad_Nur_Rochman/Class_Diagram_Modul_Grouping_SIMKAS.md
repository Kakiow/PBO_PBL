# Class Diagram Modul Grouping SIMKAS

Dokumen ini berisi class diagram untuk modul **Grouping** yang dikerjakan oleh Muhammad Nur Rochman pada proyek SIMKAS. Diagram disusun berdasarkan class Java pada folder `simkas_grouping_cli/src/backend`.

## Class Diagram

```mermaid
classDiagram
    class Grup {
        -int id
        -String namaGrup
        -String kodeGrup
        -String deskripsi
        -String infoPembayaran
        -LocalDateTime dibuatPada
        +Grup()
        +Grup(namaGrup, kodeGrup, deskripsi, infoPembayaran)
        +getId() int
        +getNamaGrup() String
        +getKodeGrup() String
        +getDeskripsi() String
        +getInfoPembayaran() String
        +getDibuatPada() LocalDateTime
    }

    class AnggotaGrup {
        -int id
        -int idGrup
        -int idPengguna
        -String namaPengguna
        -String peran
        +AnggotaGrup()
        +AnggotaGrup(idGrup, idPengguna, namaPengguna, peran)
        +getId() int
        +getIdGrup() int
        +getIdPengguna() int
        +getNamaPengguna() String
        +getPeran() String
        +setId(id) void
        +setIdGrup(idGrup) void
        +setIdPengguna(idPengguna) void
        +setNamaPengguna(namaPengguna) void
        +setPeran(peran) void
    }

    class GrupService {
        -GrupRepository grupRepository
        +GrupService(grupRepository)
        +tampilkanGrup(idPengguna) ArrayList~Grup~
        +detailGrup(idGrup) Grup
        +buatGrup(grup, idPengguna) void
        +gabungGrup(kodeGrup, idPengguna) void
        +ubahGrup(grup, idPengguna) void
        +tampilkanAnggota(idGrup) ArrayList~AnggotaGrup~
        +ubahPeran(idGrup, idPengguna, idAnggotaGrup, peran) void
        +keluarkanAnggota(idGrup, idPengguna, idAnggotaGrup) void
        +hapusGrup(idGrup, idPengguna) void
        +bolehKelolaGrup(namaPeran) boolean
        +bolehKelolaAnggota(namaPeran) boolean
        +ambilPeranPengguna(idGrup, idPengguna) Peran
    }

    class GrupRepository {
        <<interface>>
        +getGrupPengguna(idPengguna) ArrayList~Grup~
        +getGrup(idGrup) Grup
        +tambahGrup(grup, idPengguna) void
        +gabungGrup(kodeGrup, idPengguna) void
        +ubahGrup(grup) void
        +getAnggota(idGrup) ArrayList~AnggotaGrup~
        +ubahPeran(idAnggotaGrup, peran) void
        +hapusAnggota(idAnggotaGrup) void
        +hapusGrup(idGrup) void
    }

    class GrupRepositoryDB {
        +getGrupPengguna(idPengguna) ArrayList~Grup~
        +getGrup(idGrup) Grup
        +tambahGrup(grup, idPengguna) void
        +gabungGrup(kodeGrup, idPengguna) void
        +ubahGrup(grup) void
        +getAnggota(idGrup) ArrayList~AnggotaGrup~
        +ubahPeran(idAnggotaGrup, peran) void
        +hapusAnggota(idAnggotaGrup) void
        +hapusGrup(idGrup) void
        -ambilGrup(rs) Grup
    }

    class GrupRepositoryContoh {
        -ArrayList~Grup~ daftarGrup
        -ArrayList~AnggotaGrup~ daftarAnggota
        +getGrupPengguna(idPengguna) ArrayList~Grup~
        +getGrup(idGrup) Grup
        +tambahGrup(grup, idPengguna) void
        +gabungGrup(kodeGrup, idPengguna) void
        +ubahGrup(grup) void
        +getAnggota(idGrup) ArrayList~AnggotaGrup~
        +ubahPeran(idAnggotaGrup, peran) void
        +hapusAnggota(idAnggotaGrup) void
        +hapusGrup(idGrup) void
    }

    class Peran {
        <<abstract>>
        -String namaPeran
        +Peran(namaPeran)
        +getNamaPeran() String
        +bolehKelolaGrup() boolean*
        +bolehKelolaAnggota() boolean*
    }

    class Admin {
        +Admin()
        +bolehKelolaGrup() boolean
        +bolehKelolaAnggota() boolean
    }

    class Bendahara {
        +Bendahara()
        +bolehKelolaGrup() boolean
        +bolehKelolaAnggota() boolean
    }

    class Anggota {
        +Anggota()
        +bolehKelolaGrup() boolean
        +bolehKelolaAnggota() boolean
    }

    class PeranFactory {
        -Map~String, Supplier~ daftarPeran
        +buatPeran(namaPeran) Peran
    }

    GrupService --> GrupRepository : menggunakan
    GrupRepositoryDB ..|> GrupRepository : implementasi
    GrupRepositoryContoh ..|> GrupRepository : implementasi
    GrupService ..> PeranFactory : menggunakan
    PeranFactory ..> Peran : membuat
    Admin --|> Peran
    Bendahara --|> Peran
    Anggota --|> Peran
    GrupService ..> Grup : mengelola
    GrupService ..> AnggotaGrup : mengelola
    GrupRepository ..> Grup
    GrupRepository ..> AnggotaGrup
```

## Penjelasan Class

| Class | Keterangan |
|---|---|
| `Grup` | Menyimpan data grup seperti nama, kode, deskripsi, informasi pembayaran, dan waktu dibuat. |
| `AnggotaGrup` | Menyimpan data keanggotaan pengguna di dalam grup beserta perannya. |
| `GrupService` | Menangani proses grouping, mulai dari menampilkan, membuat, bergabung, mengubah, hingga menghapus grup dan mengelola anggota. Class ini juga memeriksa hak akses berdasarkan peran pengguna. |
| `GrupRepository` | Interface yang menetapkan operasi pengelolaan data grup dan anggota. |
| `GrupRepositoryDB` | Implementasi `GrupRepository` yang mengakses data melalui database. |
| `GrupRepositoryContoh` | Implementasi `GrupRepository` yang menggunakan data contoh untuk pengujian. |
| `Peran` | Abstract class yang menjadi dasar untuk menentukan hak akses pengguna. |
| `Admin` | Implementasi peran Admin. |
| `Bendahara` | Implementasi peran Bendahara. |
| `Anggota` | Implementasi peran Anggota. |
| `PeranFactory` | Membuat objek peran berdasarkan nama peran yang diterima. |

## Alur Hubungan Antar-Class

1. `Main` menggunakan `GrupService` untuk menjalankan fitur grouping.
2. `GrupService` berkomunikasi dengan `GrupRepository` untuk mengambil atau mengubah data.
3. `GrupRepositoryDB` menjalankan operasi data grup dan anggota ke database. `GrupRepositoryContoh` disediakan sebagai implementasi dengan data contoh.
4. Data grup direpresentasikan oleh class `Grup`, sedangkan data keanggotaan direpresentasikan oleh `AnggotaGrup`.
5. Saat memeriksa hak akses, `GrupService` meminta `PeranFactory` membuat objek peran, yaitu `Admin`, `Bendahara`, atau `Anggota`.

## Cakupan Modul

Class diagram ini berfokus pada modul Grouping: pengelolaan grup, keanggotaan, perubahan peran, pengeluaran anggota, penghapusan grup, dan pemeriksaan hak akses. Class autentikasi Login/Register tidak dimasukkan karena bukan bagian utama modul Grouping.
