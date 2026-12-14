package com.simkas.pembayaran;

import java.time.LocalDateTime;

public class MetodeTunai implements MetodePembayaran {
    @Override
    public String getNamaMetode() {
        return "Tunai";
    }

    @Override
    public String getDeskripsi() {
        return "Bayar langsung ke Bendahara (tanpa bukti)";
    }

    @Override
    public boolean butuhBukti() {
        return false;
    }

    @Override
    public String getInstruksiTujuan(String infoPembayaranGrup) {
        return "Serahkan uang tunai langsung kepada Bendahara grup.";
    }

    @Override
    public Pembayaran buatPembayaran(
            long idPembayaran,
            String namaAnggota,
            String judulTagihan,
            double jumlah,
            String berkasBukti) {
        return new PembayaranTunai(idPembayaran, namaAnggota, judulTagihan, jumlah, LocalDateTime.now());
    }
}
