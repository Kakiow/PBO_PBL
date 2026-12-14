package com.simkas.transaksi;

public class ProsesPengeluaran implements IProsesTransaksi {
    @Override
    public boolean proses(Transaksi transaksi) {
        return transaksi instanceof TransaksiPengeluaran;
    }
}
