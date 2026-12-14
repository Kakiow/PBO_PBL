package Oktavian_Kusuma_Alghifari.PencatatanTransaksi;

import java.time.LocalDate;

public class BarisLaporan {
    private long idTransaksi;
    private String jenisTransaksi;
    private String namaKategori;
    private long jumlah;
    private LocalDate tanggal;
    private String keterangan;

    public BarisLaporan(Transaksi transaksi) {
        this.idTransaksi = transaksi.getIdTransaksi();
        this.jenisTransaksi = transaksi.getJenis();
        this.namaKategori = transaksi.getKategori().getNamaKategori();
        this.jumlah = transaksi.getJumlah();
        this.tanggal = transaksi.getTanggal();
        this.keterangan = transaksi.getKeterangan();
    }

    public long getIdTransaksi() {
        return idTransaksi;
    }

    public String getJenisTransaksi() {
        return jenisTransaksi;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public long getJumlah() {
        return jumlah;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public String getKeterangan() {
        return keterangan;
    }
}
