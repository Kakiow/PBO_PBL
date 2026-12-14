package Oktavian_Kusuma_Alghifari.PencatatanTransaksi;

import java.util.ArrayList;

public class LaporanTransaksi {
    private ArrayList<BarisLaporan> daftarBaris;

    public LaporanTransaksi() {
        this.daftarBaris = new ArrayList<>();
    }

    public void buatLaporan(ArrayList<Transaksi> daftarTransaksi) {
        daftarBaris.clear();

        for (Transaksi transaksi : daftarTransaksi) {
            BarisLaporan baris = new BarisLaporan(transaksi);
            daftarBaris.add(baris);
        }
    }

    public void tampilLaporan() {
        if (daftarBaris.isEmpty()) {
            System.out.println("Tidak ada data transaksi");
            return;
        }

        System.out.println("============= Laporan Transaksi ================");

        for (BarisLaporan baris : daftarBaris) {
            System.out.println("--------------------------------------------------");
            System.out.println("ID Transaksi : " + baris.getIdTransaksi());
            System.out.println("Jenis        : " + baris.getJenisTransaksi());
            System.out.println("Kategori     : " + baris.getNamaKategori());
            System.out.println("Jumlah       : " + baris.getJumlah());
            System.out.println("Tanggal      : " + baris.getTanggal());
            System.out.println("Keterangan   : " + baris.getKeterangan());
        }
        System.out.println("======================================================");
    }

    public ArrayList<BarisLaporan> getDaftarBaris() {
        return daftarBaris;
    }
}
