package model;

import java.time.LocalDateTime;

/**
 * Subclass pembayaran tunai langsung ke Bendahara (tidak memerlukan unggahan bukti).
 */
public class PembayaranTunai extends Pembayaran {

    public PembayaranTunai(
            long idPembayaran,
            String namaAnggota,
            String judulTagihan,
            double jumlah,
            LocalDateTime tanggalPembayaran) {
        super(idPembayaran, namaAnggota, judulTagihan, jumlah, tanggalPembayaran, "");
    }

    @Override
    public String getNamaMetode() {
        return "Tunai";
    }

    @Override
    public boolean wajibBukti() {
        return false;
    }

    @Override
    public void validasiKelengkapan() {
        setBerkasBukti("");
    }

    @Override
    public String getRingkasanBukti() {
        return "Tidak perlu (tunai ke Bendahara)";
    }
}
