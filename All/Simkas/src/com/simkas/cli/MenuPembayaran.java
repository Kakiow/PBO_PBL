package com.simkas.cli;

import com.simkas.config.Database;
import com.simkas.laporan.Format;
import com.simkas.pembayaran.MetodePembayaran;
import com.simkas.pembayaran.MetodeTransfer;
import com.simkas.pembayaran.MetodeTunai;
import com.simkas.pembayaran.Pembayaran;
import com.simkas.pembayaran.PembayaranRepositoryDB;
import com.simkas.pembayaran.PembayaranService;
import com.simkas.pembayaran.TagihanAnggotaItem;
import com.simkas.pembayaran.TagihanRepositoryDB;
import com.simkas.pembayaran.TagihanService;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class MenuPembayaran {
    private final Database database;
    private final InputHelper input;
    private final List<MetodePembayaran> daftarMetode = List.of(new MetodeTunai(), new MetodeTransfer());

    public MenuPembayaran(Database database, InputHelper input) {
        this.database = database;
        this.input = input;
    }

    public void jalankan(SesiAplikasi sesi) {
        TagihanService tagihanService = new TagihanService(new TagihanRepositoryDB(database));
        PembayaranService pembayaranService = new PembayaranService(
                new PembayaranRepositoryDB(database, sesi.getGrup().getId(), sesi.getPengguna().getId()),
                daftarMetode);
        boolean pengelola = sesi.getPeran().bolehKelolaKeuangan();

        while (true) {
            input.cetakJudul("Tagihan & Pembayaran: " + sesi.getGrup().getNamaGrup());
            System.out.println("1. Lihat Tagihan Saya");
            System.out.println("2. Ajukan Pembayaran Tagihan");
            System.out.println("3. Riwayat Pembayaran Saya");
            if (pengelola) {
                System.out.println("4. Buat Tagihan Baru (Semua Anggota)");
                System.out.println("5. Ringkasan Tagihan Grup");
                System.out.println("6. Antrean Verifikasi & Proses (Setujui/Tolak)");
                System.out.println("7. Riwayat Semua Pembayaran Grup");
            }
            System.out.println("0. Kembali");

            String pilih = input.bacaTeks("Pilih: ");
            try {
                switch (pilih) {
                    case "1":
                        tampilkanTagihanSaya(tagihanService, sesi);
                        break;
                    case "2":
                        ajukanPembayaran(tagihanService, pembayaranService, sesi);
                        break;
                    case "3":
                        cetakDaftarPembayaran("Riwayat Pembayaran Saya", pembayaranService.ambilRiwayatPengguna());
                        break;
                    case "4":
                        if (!pengelola) {
                            System.out.println("Khusus Admin atau Bendahara.");
                            break;
                        }
                        buatTagihanBaru(tagihanService, sesi);
                        break;
                    case "5":
                        if (!pengelola) {
                            System.out.println("Khusus Admin atau Bendahara.");
                            break;
                        }
                        tampilkanRingkasanTagihanGrup(tagihanService, sesi);
                        break;
                    case "6":
                        if (!pengelola) {
                            System.out.println("Khusus Admin atau Bendahara.");
                            break;
                        }
                        prosesVerifikasi(pembayaranService, sesi);
                        break;
                    case "7":
                        if (!pengelola) {
                            System.out.println("Khusus Admin atau Bendahara.");
                            break;
                        }
                        cetakDaftarPembayaran("Riwayat Pembayaran Grup", pembayaranService.ambilRiwayat());
                        break;
                    case "0":
                        return;
                    default:
                        System.out.println("Pilihan tidak valid.");
                }
            } catch (SQLException | RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void tampilkanTagihanSaya(TagihanService tagihanService, SesiAplikasi sesi) throws SQLException {
        List<TagihanAnggotaItem> daftar = tagihanService.ambilTagihanAnggota(
                sesi.getGrup().getId(), sesi.getPengguna().getId());
        if (daftar.isEmpty()) {
            System.out.println("Belum ada tagihan pada grup ini.");
            return;
        }
        for (int i = 0; i < daftar.size(); i++) {
            TagihanAnggotaItem t = daftar.get(i);
            System.out.printf("  %d. %s | %s | Tenggat: %s | Status: %s%n",
                    i + 1, t.getJudul(), Format.rupiah(t.getJumlah()), t.getTenggatWaktu(), t.getStatus());
        }
    }

    private void ajukanPembayaran(
            TagihanService tagihanService,
            PembayaranService pembayaranService,
            SesiAplikasi sesi) throws SQLException {
        List<TagihanAnggotaItem> daftar = tagihanService.ambilTagihanAnggota(
                sesi.getGrup().getId(), sesi.getPengguna().getId());
        List<TagihanAnggotaItem> belumLunas = daftar.stream()
                .filter(t -> "Belum_Bayar".equals(t.getStatus()) || "Ditolak".equals(t.getStatus()))
                .toList();
        if (belumLunas.isEmpty()) {
            System.out.println("Tidak ada tagihan yang perlu dibayar.");
            return;
        }
        System.out.println("Pilih tagihan:");
        for (int i = 0; i < belumLunas.size(); i++) {
            TagihanAnggotaItem t = belumLunas.get(i);
            System.out.printf("  %d. %s (%s) [%s]%n",
                    i + 1, t.getJudul(), Format.rupiah(t.getJumlah()), t.getStatus());
        }
        int idxTagihan = (int) input.bacaLongPositif("Nomor tagihan: ") - 1;
        if (idxTagihan < 0 || idxTagihan >= belumLunas.size()) {
            throw new IllegalArgumentException("Nomor tagihan tidak valid.");
        }
        TagihanAnggotaItem target = belumLunas.get(idxTagihan);

        List<MetodePembayaran> metode = pembayaranService.ambilDaftarMetode();
        System.out.println("Pilih metode pembayaran:");
        for (int i = 0; i < metode.size(); i++) {
            System.out.printf("  %d. %s - %s%n",
                    i + 1, metode.get(i).getNamaMetode(), metode.get(i).getDeskripsi());
        }
        int idxMetode = (int) input.bacaLongPositif("Nomor metode: ") - 1;
        if (idxMetode < 0 || idxMetode >= metode.size()) {
            throw new IllegalArgumentException("Nomor metode tidak valid.");
        }
        MetodePembayaran metodeDipilih = metode.get(idxMetode);
        System.out.println("Instruksi: " + metodeDipilih.getInstruksiTujuan(pembayaranService.getInfoPembayaranGrup()));

        String bukti = "";
        if (metodeDipilih.butuhBukti()) {
            bukti = input.bacaWajib("Nama/path berkas bukti (.jpg/.jpeg/.png/.pdf): ");
        }

        Pembayaran hasil = pembayaranService.ajukanPembayaran(
                target.getIdTagihanAnggota(),
                sesi.getPengguna().getNama(),
                target.getJudul(),
                target.getJumlah().doubleValue(),
                metodeDipilih,
                bukti);
        System.out.println("Pembayaran #" + hasil.getIdPembayaran()
                + " berhasil diajukan (status: " + hasil.getStatus() + ").");
    }

    private void buatTagihanBaru(TagihanService tagihanService, SesiAplikasi sesi) throws SQLException {
        String judul = input.bacaWajib("Judul tagihan: ");
        BigDecimal jumlah = input.bacaBigDecimalPositif("Nominal tagihan (angka): ");
        LocalDate tenggat = input.bacaTanggal("Tenggat (YYYY-MM-DD): ", null);
        String deskripsi = input.bacaTeks("Deskripsi (opsional): ");
        long idBaru = tagihanService.buatTagihanUntukSemua(
                sesi.getGrup().getId(), judul, jumlah, tenggat, deskripsi);
        System.out.println("Tagihan #" + idBaru + " berhasil dibuat untuk semua anggota grup.");
    }

    private void tampilkanRingkasanTagihanGrup(TagihanService tagihanService, SesiAplikasi sesi) throws SQLException {
        List<TagihanAnggotaItem> ringkasan = tagihanService.ambilRingkasanTagihanGrup(sesi.getGrup().getId());
        if (ringkasan.isEmpty()) {
            System.out.println("Belum ada tagihan di grup ini.");
            return;
        }
        for (TagihanAnggotaItem t : ringkasan) {
            System.out.printf("  #%d %s | %s | Tenggat: %s | %s%n",
                    t.getIdTagihan(), t.getJudul(), Format.rupiah(t.getJumlah()),
                    t.getTenggatWaktu(), t.getStatus());
        }
    }

    private void prosesVerifikasi(PembayaranService pembayaranService, SesiAplikasi sesi) {
        List<Pembayaran> antrean = pembayaranService.ambilAntreanMenunggu();
        cetakDaftarPembayaran("Antrean Pembayaran Menunggu", antrean);
        if (antrean.isEmpty()) {
            return;
        }
        long idPembayaran;
        try {
            idPembayaran = Long.parseLong(input.bacaWajib("Masukkan ID Pembayaran (0 batal): "));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("ID Pembayaran harus berupa angka.");
        }
        if (idPembayaran == 0) {
            return;
        }
        String aksi = input.bacaWajib("Aksi (S = Setujui / T = Tolak): ").toUpperCase();
        String verifikator = sesi.getPengguna().getNama();
        if ("S".equals(aksi)) {
            Pembayaran hasil = pembayaranService.setujuiPembayaran(idPembayaran, verifikator);
            System.out.println("Pembayaran #" + hasil.getIdPembayaran() + " disetujui & tercatat ke kas.");
        } else if ("T".equals(aksi)) {
            String alasan = input.bacaWajib("Alasan penolakan: ");
            Pembayaran hasil = pembayaranService.tolakPembayaran(idPembayaran, verifikator, alasan);
            System.out.println("Pembayaran #" + hasil.getIdPembayaran() + " ditolak.");
        } else {
            System.out.println("Aksi tidak dikenal.");
        }
    }

    private void cetakDaftarPembayaran(String judul, List<Pembayaran> daftar) {
        System.out.println("\n-- " + judul + " (" + daftar.size() + ") --");
        if (daftar.isEmpty()) {
            System.out.println("  (Kosong)");
            return;
        }
        for (Pembayaran p : daftar) {
            System.out.printf("  #%d | %s | %s | %s | %s | Status: %s%n",
                    p.getIdPembayaran(),
                    p.getNamaAnggota(),
                    p.getJudulTagihan(),
                    p.getNamaMetode(),
                    Format.rupiah(BigDecimal.valueOf(p.getJumlah())),
                    p.getStatus());
            System.out.println("      Waktu: " + p.getTanggalPembayaranFormatted()
                    + " | " + p.getRingkasanBukti()
                    + (p.getCatatanPenolakan() != null ? " | Catatan: " + p.getCatatanPenolakan() : ""));
        }
    }
}
