package model;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Subclass pembayaran non-tunai (Transfer, QRIS, E-Wallet, dll.) yang wajib melampirkan berkas bukti.
 */
public class PembayaranNonTunai extends Pembayaran {
    private static final Set<String> EKSTENSI_VALID = Set.of(".jpg", ".jpeg", ".png", ".pdf");

    private final String namaKanal;

    public PembayaranNonTunai(
            long idPembayaran,
            String namaAnggota,
            String judulTagihan,
            double jumlah,
            LocalDateTime tanggalPembayaran,
            String berkasBukti,
            String namaKanal) {
        super(idPembayaran, namaAnggota, judulTagihan, jumlah, tanggalPembayaran, berkasBukti);
        this.namaKanal = namaKanal != null && !namaKanal.isBlank() ? namaKanal.trim() : "Non-Tunai";
    }

    @Override
    public String getNamaMetode() {
        return namaKanal;
    }

    @Override
    public boolean wajibBukti() {
        return true;
    }

    @Override
    public void validasiKelengkapan() {
        String bukti = getBerkasBukti();
        if (bukti.isEmpty()) {
            throw new IllegalArgumentException("Bukti pembayaran wajib dilampirkan untuk metode " + namaKanal + ".");
        }
        String lower = bukti.toLowerCase();
        boolean formatValid = EKSTENSI_VALID.stream().anyMatch(lower::endsWith);
        if (!formatValid) {
            throw new IllegalArgumentException("Format bukti harus JPG, JPEG, PNG, atau PDF.");
        }
    }

    @Override
    public String getRingkasanBukti() {
        return "Berkas: " + getBerkasBukti() + " [" + namaKanal + "]";
    }
}
