package Oktavian_Kusuma_Alghifari.PencatatanTransaksi;

import java.util.ArrayList;

public interface IPenyimpananTransaksi {
    public abstract boolean simpan(Transaksi transaksi);
    public abstract boolean ubah(Transaksi transaksi);
    public abstract boolean hapus(long idTransaksi);
    public abstract ArrayList<Transaksi> tampilkanSemua();
    public abstract Transaksi cariBerdasarkanId(long idTransaksi);
    public abstract ArrayList<KategoriTransaksi> tampilkanSemuaKategori();
}
