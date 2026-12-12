package Oktavian_Kusuma_Alghifari.PencatatanTransaksi;

import java.time.LocalDate;

public class TransaksiPemasukan extends Transaksi {
    public TransaksiPemasukan(KategoriTransaksi kategori, long jumlah, LocalDate tanggal, String keterangan) {
        super(kategori, jumlah, tanggal, keterangan);
    }

    public TransaksiPemasukan(long idTransaksi, KategoriTransaksi kategori, long jumlah, LocalDate tanggal, String keterangan) {
        super(idTransaksi, kategori, jumlah, tanggal, keterangan);
    }

    @Override 
    public String getJenis() {
        return "Pemasukan";
    }
}
