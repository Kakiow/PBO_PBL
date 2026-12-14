package repository;

import java.util.List;
import model.Pembayaran;

/**
 * Kontrak penyimpanan data pembayaran dan catatan pemasukan kas (SRP & DIP).
 */
public interface PembayaranRepository {
    long buatIdPembayaranBaru();

    String getNamaGrup();

    String getInfoPembayaranGrup();

    boolean sudahAdaPembayaranAktif(String namaAnggota, String judulTagihan);

    void simpan(Pembayaran pembayaran);

    void perbarui(Pembayaran pembayaran);

    Pembayaran cariById(long idPembayaran);

    List<Pembayaran> ambilAntreanMenunggu();

    List<Pembayaran> ambilRiwayat();

    boolean sudahTercatatDiKas(long idPembayaran);

    void catatPemasukanKas(Pembayaran pembayaran, String namaVerifikator);

    List<String> ambilLogPemasukanKas();
}
