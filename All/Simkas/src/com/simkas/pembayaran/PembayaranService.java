package com.simkas.pembayaran;

import java.util.List;

public class PembayaranService {
    private final PembayaranRepository repository;
    private final List<MetodePembayaran> daftarMetode;

    public PembayaranService(PembayaranRepository repository, List<MetodePembayaran> daftarMetode) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository wajib diberikan.");
        }
        if (daftarMetode == null || daftarMetode.isEmpty()) {
            throw new IllegalArgumentException("Minimal satu metode pembayaran harus tersedia.");
        }
        this.repository = repository;
        this.daftarMetode = List.copyOf(daftarMetode);
    }

    public String getNamaGrup() {
        return repository.getNamaGrup();
    }

    public String getInfoPembayaranGrup() {
        return repository.getInfoPembayaranGrup();
    }

    public List<MetodePembayaran> ambilDaftarMetode() {
        return daftarMetode;
    }

    public Pembayaran ajukanPembayaran(
            String namaAnggota,
            String judulTagihan,
            double jumlah,
            MetodePembayaran metode,
            String berkasBukti) {
        return ajukanPembayaran(0L, namaAnggota, judulTagihan, jumlah, metode, berkasBukti);
    }

    public Pembayaran ajukanPembayaran(
            long idTagihanAnggota,
            String namaAnggota,
            String judulTagihan,
            double jumlah,
            MetodePembayaran metode,
            String berkasBukti) {
        if (metode == null) {
            throw new IllegalArgumentException("Metode pembayaran belum dipilih.");
        }
        boolean aktif = idTagihanAnggota > 0
                ? repository.sudahAdaPembayaranAktif(idTagihanAnggota)
                : repository.sudahAdaPembayaranAktif(namaAnggota, judulTagihan);
        if (aktif) {
            throw new IllegalStateException("Tagihan ini sudah dibayar atau sedang menunggu verifikasi.");
        }

        Pembayaran pembayaran = metode.buatPembayaran(0L, namaAnggota, judulTagihan, jumlah, berkasBukti);
        pembayaran.setIdTagihanAnggota(idTagihanAnggota);
        pembayaran.validasiKelengkapan();
        repository.simpan(pembayaran);
        return pembayaran;
    }

    public Pembayaran setujuiPembayaran(long idPembayaran, String namaVerifikator) {
        Pembayaran pembayaran = ambilUntukVerifikasi(idPembayaran);
        if (repository.sudahTercatatDiKas(idPembayaran)) {
            throw new IllegalStateException("Transaksi untuk pembayaran ini sudah tercatat.");
        }
        pembayaran.setujui(namaVerifikator);
        repository.setujuiDenganKas(pembayaran, namaVerifikator);
        return pembayaran;
    }

    public Pembayaran tolakPembayaran(long idPembayaran, String namaVerifikator, String alasanPenolakan) {
        Pembayaran pembayaran = ambilUntukVerifikasi(idPembayaran);
        pembayaran.tolak(namaVerifikator, alasanPenolakan);
        repository.tolakDanPerbarui(pembayaran);
        return pembayaran;
    }

    public List<Pembayaran> ambilAntreanMenunggu() {
        return repository.ambilAntreanMenunggu();
    }

    public List<Pembayaran> ambilRiwayat() {
        return repository.ambilRiwayat();
    }

    public List<Pembayaran> ambilRiwayatPengguna() {
        return repository.ambilRiwayatPengguna();
    }

    private Pembayaran ambilUntukVerifikasi(long idPembayaran) {
        Pembayaran pembayaran = repository.cariById(idPembayaran);
        if (pembayaran == null) {
            throw new IllegalArgumentException("Pembayaran #" + idPembayaran + " tidak ditemukan.");
        }
        if (!pembayaran.masihMenunggu()) {
            throw new IllegalStateException("Pembayaran #" + idPembayaran + " sudah diproses.");
        }
        return pembayaran;
    }
}
