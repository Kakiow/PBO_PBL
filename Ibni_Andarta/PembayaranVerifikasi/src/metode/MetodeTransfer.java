package metode;

import java.time.LocalDateTime;
import model.Pembayaran;
import model.PembayaranNonTunai;

/**
 * Implementasi metode pembayaran transfer bank grup (wajib melampirkan bukti).
 */
public class MetodeTransfer implements MetodePembayaran {

    @Override
    public String getNamaMetode() {
        return "Transfer";
    }

    @Override
    public String getDeskripsi() {
        return "Transfer bank grup (wajib bukti JPG/PNG/PDF)";
    }

    @Override
    public boolean butuhBukti() {
        return true;
    }

    @Override
    public String getInstruksiTujuan(String infoPembayaranGrup) {
        return "Kirim via Transfer ke: " + infoPembayaranGrup;
    }

    @Override
    public Pembayaran buatPembayaran(
            long idPembayaran,
            String namaAnggota,
            String judulTagihan,
            double jumlah,
            String berkasBukti) {
        return new PembayaranNonTunai(
                idPembayaran,
                namaAnggota,
                judulTagihan,
                jumlah,
                LocalDateTime.now(),
                berkasBukti,
                getNamaMetode());
    }
}
