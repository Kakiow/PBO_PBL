package com.simkas.transaksi;

import java.util.ArrayList;

public class LaporanTransaksi {
    private final ArrayList<BarisLaporan> daftarBaris = new ArrayList<>();

    public void buatLaporan(ArrayList<Transaksi> daftarTransaksi) {
        daftarBaris.clear();
        for (Transaksi transaksi : daftarTransaksi) {
            daftarBaris.add(new BarisLaporan(transaksi));
        }
    }

    public void tampilLaporan() {
        if (daftarBaris.isEmpty()) {
            System.out.println("Tidak ada data transaksi.");
            return;
        }
        System.out.println("============= Laporan Transaksi ================");
        for (BarisLaporan baris : daftarBaris) {
            System.out.println("--------------------------------------------------");
            System.out.println("ID Transaksi : " + baris.getIdTransaksi());
            System.out.println("Jenis        : " + baris.getJenisTransaksi());
            System.out.println("Kategori     : " + baris.getNamaKategori());
            System.out.println("Jumlah       : Rp " + baris.getJumlah());
            System.out.println("Tanggal      : " + baris.getTanggal());
            System.out.println("Keterangan   : " + (baris.getKeterangan() == null ? "-" : baris.getKeterangan()));
        }
        System.out.println("==================================================");
    }

    public ArrayList<BarisLaporan> getDaftarBaris() {
        return daftarBaris;
    }
}
