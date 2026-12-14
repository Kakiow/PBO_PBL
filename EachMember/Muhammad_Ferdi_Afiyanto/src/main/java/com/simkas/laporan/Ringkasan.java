package com.simkas.laporan;

import java.math.BigDecimal;

/** Ringkasan dihitung dari baris yang sama, tanpa query SUM terpisah. */
public class Ringkasan {

    private BigDecimal pemasukan = BigDecimal.ZERO;
    private BigDecimal pengeluaran = BigDecimal.ZERO;

    public void tambah(Transaksi transaksi) {
        if (transaksi.isPemasukan()) {
            pemasukan = pemasukan.add(transaksi.getJumlah());
        } else {
            pengeluaran = pengeluaran.add(transaksi.getJumlah());
        }
    }

    public BigDecimal getPemasukan() {
        return pemasukan;
    }

    public BigDecimal getPengeluaran() {
        return pengeluaran;
    }

    public BigDecimal getSaldo() {
        return pemasukan.subtract(pengeluaran);
    }
}
