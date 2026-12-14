package com.simkas.transaksi;

import java.time.LocalDate;

public class TransaksiPengeluaran extends Transaksi {
    public TransaksiPengeluaran(KategoriTransaksi kategori, long jumlah, LocalDate tanggal, String keterangan) {
        super(kategori, jumlah, tanggal, keterangan);
    }

    public TransaksiPengeluaran(long idTransaksi, KategoriTransaksi kategori, long jumlah, LocalDate tanggal, String keterangan) {
        super(idTransaksi, kategori, jumlah, tanggal, keterangan);
    }

    @Override
    public String getJenis() {
        return "Pengeluaran";
    }
}
