package metode;

import model.Pembayaran;

/**
 * Kontrak strategi metode pembayaran (Interface untuk OCP & DIP).
 * Penambahan metode baru cukup membuat class baru yang mengimplementasikan interface ini.
 */
public interface MetodePembayaran {
    String getNamaMetode();

    String getDeskripsi();

    boolean butuhBukti();

    String getInstruksiTujuan(String infoPembayaranGrup);

    Pembayaran buatPembayaran(
            long idPembayaran,
            String namaAnggota,
            String judulTagihan,
            double jumlah,
            String berkasBukti);
}
