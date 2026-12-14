package com.simkas.transaksi;

public class ProsesPemasukan implements IProsesTransaksi {
    @Override
    public boolean proses(Transaksi transaksi) {
        return transaksi instanceof TransaksiPemasukan;
    }
}
