package com.simkas.pembayaran;

import java.util.List;

public interface PembayaranRepository {
    String getNamaGrup();

    String getInfoPembayaranGrup();

    boolean sudahAdaPembayaranAktif(String namaAnggota, String judulTagihan);

    boolean sudahAdaPembayaranAktif(long idTagihanAnggota);

    void simpan(Pembayaran pembayaran);

    Pembayaran cariById(long idPembayaran);

    List<Pembayaran> ambilAntreanMenunggu();

    List<Pembayaran> ambilRiwayat();

    List<Pembayaran> ambilRiwayatPengguna();

    boolean sudahTercatatDiKas(long idPembayaran);

    void setujuiDenganKas(Pembayaran pembayaran, String namaVerifikator);

    void tolakDanPerbarui(Pembayaran pembayaran);
}
