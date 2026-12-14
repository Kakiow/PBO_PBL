package com.simkas.pembayaran;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class Pembayaran {
    public static final String STATUS_MENUNGGU = "Menunggu";
    public static final String STATUS_DISETUJUI = "Disetujui";
    public static final String STATUS_DITOLAK = "Ditolak";

    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    private long idPembayaran;
    private long idTagihanAnggota;
    private final String namaAnggota;
    private final String judulTagihan;
    private final double jumlah;
    private final LocalDateTime tanggalPembayaran;
    private String berkasBukti;
    private String status;
    private String diverifikasiOleh;
    private String catatanPenolakan;

    protected Pembayaran(
            long idPembayaran,
            String namaAnggota,
            String judulTagihan,
            double jumlah,
            LocalDateTime tanggalPembayaran,
            String berkasBukti) {
        if (namaAnggota == null || namaAnggota.isBlank()) {
            throw new IllegalArgumentException("Nama anggota wajib diisi.");
        }
        if (judulTagihan == null || judulTagihan.isBlank()) {
            throw new IllegalArgumentException("Judul tagihan wajib diisi.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pembayaran harus lebih dari 0.");
        }
        this.idPembayaran = idPembayaran;
        this.namaAnggota = namaAnggota.trim();
        this.judulTagihan = judulTagihan.trim();
        this.jumlah = jumlah;
        this.tanggalPembayaran = tanggalPembayaran != null ? tanggalPembayaran : LocalDateTime.now();
        this.berkasBukti = berkasBukti != null ? berkasBukti.trim() : "";
        this.status = STATUS_MENUNGGU;
    }

    public abstract String getNamaMetode();

    public abstract boolean wajibBukti();

    public abstract void validasiKelengkapan();

    public abstract String getRingkasanBukti();

    public long getIdPembayaran() {
        return idPembayaran;
    }

    public void setIdPembayaran(long idPembayaran) {
        this.idPembayaran = idPembayaran;
    }

    public long getIdTagihanAnggota() {
        return idTagihanAnggota;
    }

    public void setIdTagihanAnggota(long idTagihanAnggota) {
        this.idTagihanAnggota = idTagihanAnggota;
    }

    public String getNamaAnggota() {
        return namaAnggota;
    }

    public String getJudulTagihan() {
        return judulTagihan;
    }

    public double getJumlah() {
        return jumlah;
    }

    public LocalDateTime getTanggalPembayaran() {
        return tanggalPembayaran;
    }

    public String getTanggalPembayaranFormatted() {
        return tanggalPembayaran.format(FORMAT_WAKTU);
    }

    public String getBerkasBukti() {
        return berkasBukti;
    }

    protected void setBerkasBukti(String berkasBukti) {
        this.berkasBukti = berkasBukti != null ? berkasBukti.trim() : "";
    }

    public String getStatus() {
        return status;
    }

    public String getDiverifikasiOleh() {
        return diverifikasiOleh;
    }

    public String getCatatanPenolakan() {
        return catatanPenolakan;
    }

    public boolean masihMenunggu() {
        return STATUS_MENUNGGU.equals(status);
    }

    public void pulihkanStatusDariDb(String statusDb, String verifikatorDb, String catatanDb) {
        this.status = statusDb;
        this.diverifikasiOleh = verifikatorDb;
        this.catatanPenolakan = catatanDb;
    }

    public void setujui(String namaVerifikator) {
        if (!masihMenunggu()) {
            throw new IllegalStateException("Pembayaran ini sudah diproses dengan status: " + status);
        }
        if (namaVerifikator == null || namaVerifikator.isBlank()) {
            throw new IllegalArgumentException("Nama verifikator tidak boleh kosong.");
        }
        this.status = STATUS_DISETUJUI;
        this.diverifikasiOleh = namaVerifikator.trim();
        this.catatanPenolakan = null;
    }

    public void tolak(String namaVerifikator, String alasan) {
        if (!masihMenunggu()) {
            throw new IllegalStateException("Pembayaran ini sudah diproses dengan status: " + status);
        }
        if (namaVerifikator == null || namaVerifikator.isBlank()) {
            throw new IllegalArgumentException("Nama verifikator tidak boleh kosong.");
        }
        String catatan = alasan == null ? "" : alasan.trim();
        if (catatan.isEmpty()) {
            throw new IllegalArgumentException("Alasan penolakan wajib diisi.");
        }
        if (catatan.length() > 200) {
            catatan = catatan.substring(0, 200);
        }
        this.status = STATUS_DITOLAK;
        this.diverifikasiOleh = namaVerifikator.trim();
        this.catatanPenolakan = catatan;
    }
}
