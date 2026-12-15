package com.simkas;

import com.simkas.auth.LoginRepositoryDB;
import com.simkas.auth.LoginService;
import com.simkas.auth.Pengguna;
import com.simkas.cli.MenuLaporan;
import com.simkas.config.Database;
import com.simkas.grouping.Grup;
import com.simkas.grouping.GrupRepositoryDB;
import com.simkas.grouping.GrupService;
import com.simkas.grouping.Peran;
import com.simkas.laporan.Laporan;
import com.simkas.laporan.LaporanService;
import com.simkas.laporan.PdfExporter;
import com.simkas.laporan.XlsxExporter;
import com.simkas.pembayaran.MetodePembayaran;
import com.simkas.pembayaran.MetodeTransfer;
import com.simkas.pembayaran.MetodeTunai;
import com.simkas.pembayaran.Pembayaran;
import com.simkas.pembayaran.PembayaranRepositoryDB;
import com.simkas.pembayaran.PembayaranService;
import com.simkas.pembayaran.TagihanAnggotaItem;
import com.simkas.pembayaran.TagihanRepositoryDB;
import com.simkas.pembayaran.TagihanService;
import com.simkas.transaksi.KategoriTransaksi;
import com.simkas.transaksi.LayananTransaksi;
import com.simkas.transaksi.ProsesPemasukan;
import com.simkas.transaksi.ProsesPengeluaran;
import com.simkas.transaksi.SimpanTransaksi;
import com.simkas.transaksi.Transaksi;
import com.simkas.transaksi.TransaksiPemasukan;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.List;

public class VerifyAllIntegration {

    public static void main(String[] args) throws Exception {
        Database db = new Database();
        testTask1DatabaseAndSeed(db);
        testTask2AuthAndGrouping(db);
        testTask3TagihanAndPembayaran(db);
        testTask4TransaksiAndLaporan(db);
        testOutputFolderResolution();
        System.out.println("ALL_TESTS_PASSED");
    }

    private static void testOutputFolderResolution() {
        Path expected = Path.of("All", "Simkas", "hasil").toAbsolutePath().normalize();
        if (Files.isDirectory(Path.of("src", "com", "simkas"))) {
            expected = Path.of("hasil").toAbsolutePath().normalize();
        }
        Path actual = MenuLaporan.resolveFolderHasil().toAbsolutePath().normalize();
        assertTrue(expected.equals(actual),
                "Folder hasil harus mengarah ke All/Simkas/hasil, dapat: " + actual);
        System.out.println("PASS: testOutputFolderResolution");
    }

    private static void testTask1DatabaseAndSeed(Database db) throws Exception {
        try (Connection conn = db.connect()) {
            assertTrue(conn != null && !conn.isClosed(), "Koneksi ke Docker pbo harus aktif");
            assertEquals(3, countRows(conn,
                    "SELECT COUNT(*) FROM pengguna WHERE email IN ('admin@gmail.com', 'bendahara@gmail.com', 'anggota@gmail.com')"),
                    "Harus ada 3 akun demo @gmail.com");
            assertEquals(1, countRows(conn, "SELECT COUNT(*) FROM grup WHERE kode_grup = 'KAS2G'"),
                    "Harus ada grup demo KAS2G");
            assertTrue(countRows(conn, "SELECT COUNT(*) FROM tagihan_anggota") >= 6,
                    "Minimal harus ada 6 baris tagihan_anggota");
        }
        System.out.println("PASS: testTask1DatabaseAndSeed");
    }

    private static void testTask2AuthAndGrouping(Database db) throws Exception {
        LoginService loginService = new LoginService(new LoginRepositoryDB(db));
        Pengguna admin = loginService.login("admin@gmail.com", "password123");
        assertEquals(1, admin.getId(), "Admin harus id=1");

        boolean failedWrongPass = false;
        try {
            loginService.login("admin@gmail.com", "wrongpass");
        } catch (IllegalArgumentException expected) {
            failedWrongPass = true;
        }
        assertTrue(failedWrongPass, "Login dengan password salah harus ditolak");

        GrupService grupService = new GrupService(new GrupRepositoryDB(db));
        List<Grup> grups = grupService.tampilkanGrup(admin.getId());
        assertTrue(!grups.isEmpty() && "KAS2G".equals(grups.get(0).getKodeGrup()),
                "Grup KAS2G harus muncul untuk admin");

        Peran peranAdmin = grupService.ambilPeranPengguna(1, 1);
        Peran peranBendahara = grupService.ambilPeranPengguna(1, 2);
        Peran peranAnggota = grupService.ambilPeranPengguna(1, 3);
        assertTrue(peranAdmin.bolehKelolaGrup() && peranAdmin.bolehKelolaKeuangan(), "Admin boleh semua");
        assertTrue(!peranBendahara.bolehKelolaGrup() && peranBendahara.bolehKelolaKeuangan(),
                "Bendahara boleh keuangan tapi tidak kelola grup");
        assertTrue(!peranAnggota.bolehKelolaKeuangan() && !peranAnggota.bolehLihatLaporan(),
                "Anggota tidak boleh kelola keuangan/ekspor laporan");

        String kodeTest = "TST" + (System.currentTimeMillis() % 100000);
        Grup baru = new Grup("Grup Test Sementara", kodeTest, "Desc", "Info");
        grupService.buatGrup(baru, admin.getId());
        List<Grup> setelahBuat = grupService.tampilkanGrup(admin.getId());
        Grup dibuat = setelahBuat.stream().filter(g -> kodeTest.equals(g.getKodeGrup())).findFirst().orElse(null);
        assertTrue(dibuat != null, "Grup baru harus tersimpan");
        try (Connection conn = db.connect()) {
            assertEquals(4, countRows(conn, "SELECT COUNT(*) FROM kategori WHERE id_grup = " + dibuat.getId()),
                    "Grup baru harus punya 4 kategori default");
            SimpanTransaksi repoTmp = new SimpanTransaksi(db, dibuat.getId(), admin.getId());
            KategoriTransaksi katTmp = repoTmp.tampilkanSemuaKategori().stream()
                    .filter(k -> "Pemasukan".equals(k.getJenisTransaksi()))
                    .findFirst().orElseThrow();
            assertTrue(repoTmp.simpan(new TransaksiPemasukan(katTmp, 10000L, LocalDate.now(), "Uji hapus grup")),
                    "Simpan transaksi di grup sementara harus berhasil");
        } finally {
            if (dibuat != null) {
                grupService.hapusGrup(dibuat.getId(), admin.getId());
            }
        }
        try (Connection conn = db.connect()) {
            assertEquals(0, countRows(conn, "SELECT COUNT(*) FROM grup WHERE id = " + dibuat.getId()),
                    "Grup beserta transaksinya harus terhapus bersih");
        }
        System.out.println("PASS: testTask2AuthAndGrouping");
    }

    private static void testTask3TagihanAndPembayaran(Database db) throws Exception {
        TagihanService tagihanService = new TagihanService(new TagihanRepositoryDB(db));
        String judulUji = "Kas Uji " + System.currentTimeMillis();
        long idTagihan = tagihanService.buatTagihanUntukSemua(
                1, judulUji, new BigDecimal("15000.00"), LocalDate.of(2026, 3, 31), "Uji integrasi");
        try {
            List<TagihanAnggotaItem> tagihanAnggota = tagihanService.ambilTagihanAnggota(1, 3);
            TagihanAnggotaItem itemAnggota = tagihanAnggota.stream()
                    .filter(t -> judulUji.equals(t.getJudul()))
                    .findFirst()
                    .orElse(null);
            assertTrue(itemAnggota != null && "Belum_Bayar".equals(itemAnggota.getStatus()),
                    "Anggota harus menerima tagihan baru dengan status Belum_Bayar");

            List<MetodePembayaran> metode = List.of(new MetodeTunai(), new MetodeTransfer());
            PembayaranService serviceAnggota = new PembayaranService(new PembayaranRepositoryDB(db, 1, 3), metode);
            boolean rejectedNoProof = false;
            try {
                serviceAnggota.ajukanPembayaran("Anggota Kelas", judulUji, 15000, new MetodeTransfer(), "");
            } catch (IllegalArgumentException expected) {
                rejectedNoProof = true;
            }
            assertTrue(rejectedNoProof, "Transfer tanpa bukti harus ditolak validasi polimorfik");

            Pembayaran diajukan = serviceAnggota.ajukanPembayaran(
                    itemAnggota.getIdTagihanAnggota(),
                    "Anggota Kelas", judulUji, 15000, new MetodeTransfer(), "bukti-uji.jpg");
            assertTrue(diajukan.getIdPembayaran() > 0 && "Menunggu".equals(diajukan.getStatus()),
                    "Pembayaran tersimpan di DB dengan status Menunggu");

            boolean blockedDuplicate = false;
            try {
                serviceAnggota.ajukanPembayaran(
                        itemAnggota.getIdTagihanAnggota(),
                        "Anggota Kelas", judulUji, 15000, new MetodeTunai(), "");
            } catch (IllegalStateException expected) {
                blockedDuplicate = true;
            }
            assertTrue(blockedDuplicate, "Pengajuan ganda pada tagihan_anggota yang sama harus ditolak");

            PembayaranService serviceBendahara = new PembayaranService(new PembayaranRepositoryDB(db, 1, 2), metode);

            boolean blockedWrongOwner = false;
            try {
                serviceBendahara.ajukanPembayaran(
                        itemAnggota.getIdTagihanAnggota(),
                        "Bendahara Kelas", judulUji, 15000, new MetodeTunai(), "");
            } catch (IllegalArgumentException | IllegalStateException expected) {
                blockedWrongOwner = true;
            }
            assertTrue(blockedWrongOwner, "Pengajuan memakai idTagihanAnggota milik user lain harus ditolak");

            Pembayaran disetujui = serviceBendahara.setujuiPembayaran(diajukan.getIdPembayaran(), "Bendahara Kelas");
            assertTrue("Disetujui".equals(disetujui.getStatus()), "Status pembayaran harus Disetujui");

            long idTagihanKembar = tagihanService.buatTagihanUntukSemua(
                    1, judulUji, new BigDecimal("15000.00"), LocalDate.of(2026, 4, 30), "Judul kembar");
            try {
                TagihanAnggotaItem itemKembar = tagihanService.ambilTagihanAnggota(1, 3).stream()
                        .filter(t -> t.getIdTagihan() == idTagihanKembar)
                        .findFirst()
                        .orElseThrow();
                Pembayaran bayarKembar = serviceAnggota.ajukanPembayaran(
                        itemKembar.getIdTagihanAnggota(),
                        "Anggota Kelas", judulUji, 15000, new MetodeTunai(), "");
                assertTrue(bayarKembar.getIdPembayaran() > 0,
                        "Tagihan lain dengan judul sama tetap harus bisa dibayar berdasarkan idTagihanAnggota");

                Pembayaran ditolak = serviceBendahara.tolakPembayaran(
                        bayarKembar.getIdPembayaran(), "Bendahara Kelas", "Nominal kurang jelas");
                assertTrue("Ditolak".equals(ditolak.getStatus()), "Status pembayaran harus Ditolak");
            } finally {
                try (Connection conn = db.connect();
                     PreparedStatement ps = conn.prepareStatement("DELETE FROM tagihan WHERE id = ?")) {
                    ps.setLong(1, idTagihanKembar);
                    ps.executeUpdate();
                }
            }

            try (Connection conn = db.connect()) {
                assertEquals(1, countRows(conn, "SELECT COUNT(*) FROM transaksi WHERE id_pembayaran = " + diajukan.getIdPembayaran()),
                        "Approval harus otomatis mencatat 1 transaksi kas masuk");
                assertEquals(1, countRows(conn, "SELECT COUNT(*) FROM tagihan_anggota WHERE id = "
                        + itemAnggota.getIdTagihanAnggota() + " AND status = 'Lunas'"),
                        "Status tagihan_anggota harus menjadi Lunas");

                long idTrxPembayaran;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id FROM transaksi WHERE id_pembayaran = ?")) {
                    ps.setLong(1, diajukan.getIdPembayaran());
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        idTrxPembayaran = rs.getLong("id");
                    }
                }
                SimpanTransaksi simpanTrx = new SimpanTransaksi(db, 1, 2);
                boolean blockedDeleteLinked = false;
                try {
                    simpanTrx.hapus(idTrxPembayaran);
                } catch (IllegalStateException expected) {
                    blockedDeleteLinked = true;
                }
                assertTrue(blockedDeleteLinked, "Transaksi yang tertaut ke pembayaran tidak boleh dihapus manual");

                Transaksi linkedTrx = simpanTrx.cariBerdasarkanId(idTrxPembayaran);
                boolean blockedEditLinked = false;
                try {
                    simpanTrx.ubah(linkedTrx);
                } catch (IllegalStateException expected) {
                    blockedEditLinked = true;
                }
                assertTrue(blockedEditLinked, "Transaksi yang tertaut ke pembayaran tidak boleh diubah manual");
            }
        } finally {
            try (Connection conn = db.connect()) {
                try (PreparedStatement ps1 = conn.prepareStatement(
                        "DELETE FROM transaksi WHERE id_pembayaran IN (SELECT p.id FROM pembayaran p "
                                + "JOIN tagihan_anggota ta ON ta.id = p.id_tagihan_anggota WHERE ta.id_tagihan = ?)");
                     PreparedStatement ps2 = conn.prepareStatement("DELETE FROM tagihan WHERE id = ?")) {
                    ps1.setLong(1, idTagihan);
                    ps1.executeUpdate();
                    ps2.setLong(1, idTagihan);
                    ps2.executeUpdate();
                }
            }
        }
        System.out.println("PASS: testTask3TagihanAndPembayaran");
    }

    private static void testTask4TransaksiAndLaporan(Database db) throws Exception {
        SimpanTransaksi repo = new SimpanTransaksi(db, 1, 2);
        LayananTransaksi layanan = new LayananTransaksi(repo);
        layanan.daftarkanProses("Pemasukan", new ProsesPemasukan());
        layanan.daftarkanProses("Pengeluaran", new ProsesPengeluaran());

        List<KategoriTransaksi> kategori = layanan.tampilkanKategori();
        assertTrue(kategori.size() >= 4, "Grup KAS2G harus punya 4 kategori");

        KategoriTransaksi katMasuk = kategori.stream()
                .filter(k -> "Pemasukan".equals(k.getJenisTransaksi()))
                .findFirst()
                .orElseThrow();

        String ketUji = "Transaksi Uji " + System.currentTimeMillis();
        boolean added = layanan.tambahTransaksi("Pemasukan", katMasuk, 50000L, LocalDate.now(), ketUji);
        assertTrue(added, "Tambah transaksi pemasukan harus berhasil");

        Transaksi tersimpan = layanan.tampilkanTransaksi().stream()
                .filter(t -> ketUji.equals(t.getKeterangan()))
                .findFirst()
                .orElse(null);
        assertTrue(tersimpan != null && tersimpan.getIdTransaksi() > 0, "Transaksi tersimpan harus terbaca kembali");

        try {
            Grup grup = new GrupService(new GrupRepositoryDB(db)).detailGrup(1);
            LaporanService laporanService = new LaporanService(db);

            boolean deniedAnggota = false;
            try {
                laporanService.ambil(grup, LocalDate.now().minusDays(30).toString(),
                        LocalDate.now().toString(), "Anggota", "Anggota");
            } catch (IllegalArgumentException expected) {
                deniedAnggota = true;
            }
            assertTrue(deniedAnggota, "LaporanService harus menolak peran Anggota");

            Laporan laporan = laporanService.ambil(grup, LocalDate.now().minusDays(30).toString(),
                    LocalDate.now().toString(), "Bendahara Kelas", "Bendahara");
            assertTrue(laporan.getBaris().size() >= 3, "Laporan harus memuat transaksi seed + transaksi uji");

            Path tempPdf = Files.createTempFile("simkas-test-", ".pdf");
            Path tempXlsx = Files.createTempFile("simkas-test-", ".xlsx");
            try {
                PdfExporter.tulis(laporan, tempPdf);
                XlsxExporter.tulis(laporan, tempXlsx);
                assertTrue(Files.size(tempPdf) > 500, "PDF ekspor harus tidak kosong");
                assertTrue(Files.size(tempXlsx) > 500, "XLSX ekspor harus tidak kosong");
            } finally {
                Files.deleteIfExists(tempPdf);
                Files.deleteIfExists(tempXlsx);
            }
        } finally {
            if (tersimpan != null) {
                assertTrue(layanan.hapusTransaksi(tersimpan.getIdTransaksi()),
                        "Cleanup transaksi manual uji harus berhasil");
            }
        }
        System.out.println("PASS: testTask4TransaksiAndLaporan");
    }

    private static int countRows(Connection conn, String sql) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Assertion failed: " + message);
        }
    }

    static void assertEquals(long expected, long actual, String message) {
        if (expected != actual) {
            throw new AssertionError("Assertion failed (" + message + "): expected=" + expected + ", actual=" + actual);
        }
    }
}
