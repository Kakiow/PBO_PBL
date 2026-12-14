package com.simkas.pembayaran;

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
