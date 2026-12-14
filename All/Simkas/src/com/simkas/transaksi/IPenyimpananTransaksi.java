package com.simkas.transaksi;

import java.util.ArrayList;

public interface IPenyimpananTransaksi {
    boolean simpan(Transaksi transaksi);

    boolean ubah(Transaksi transaksi);

    boolean hapus(long idTransaksi);

    ArrayList<Transaksi> tampilkanSemua();

    Transaksi cariBerdasarkanId(long idTransaksi);

    ArrayList<KategoriTransaksi> tampilkanSemuaKategori();
}
