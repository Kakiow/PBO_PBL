package Oktavian_Kusuma_Alghifari.PencatatanTransaksi;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class LayananTransaksi {
    private IPenyimpananTransaksi penyimpanan;
    private Map<String, IProsesTransaksi> daftarProses;

    public LayananTransaksi(IPenyimpananTransaksi penyimpanan) {
        this.penyimpanan = penyimpanan;
        this.daftarProses = new HashMap<>();
    }

    public boolean tambahTransaksi(String jenis, KategoriTransaksi kategori, long jumlah, LocalDate tanggal, String keterangan) {
        IProsesTransaksi proses = daftarProses.get(jenis);

        if (proses == null) {
            return false;
        }

        if (!kategori.getJenisTransaksi().equals(jenis)) {
            return false;
        }
        Transaksi transaksi;
        if (jenis.equals("Pemasukan")) {
            transaksi = new TransaksiPemasukan(kategori, jumlah, tanggal, keterangan);
        } else if (jenis.equals("Pengeluaran")) {
            transaksi = new TransaksiPengeluaran(kategori, jumlah, tanggal, keterangan);
        } else {
            return false;
        }
        if (!proses.proses(transaksi)) {
            return false;
        }

        return penyimpanan.simpan(transaksi);
    }

    public boolean ubahTransaksi(Transaksi transaksi) {
        return penyimpanan.ubah(transaksi);
    }

    public boolean hapusTransaksi(long idTransaksi) {
        return penyimpanan.hapus(idTransaksi);
    }

    public ArrayList<Transaksi> tampilkanTransaksi() {
        return penyimpanan.tampilkanSemua();
    }

    public Transaksi cariTransaksi(long idTransaksi) {
        return penyimpanan.cariBerdasarkanId(idTransaksi);
    }

    public LaporanTransaksi buatLaporan() {
        LaporanTransaksi laporan = new LaporanTransaksi();
        laporan.buatLaporan(penyimpanan.tampilkanSemua());
        return laporan;
    }

    public void daftarkanProses(String jenis, IProsesTransaksi proses) {
        daftarProses.put(jenis, proses);
    }

    public ArrayList<KategoriTransaksi> tampilkanKategori() {
        return penyimpanan.tampilkanSemuaKategori();
    }
}
