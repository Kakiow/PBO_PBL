package Oktavian_Kusuma_Alghifari.PencatatanTransaksi;

public class KategoriTransaksi {
    private int idKategori;
    private String namaKategori;
    private String jenisTransaksi;

    public KategoriTransaksi(String namaKategori, String jenisTransaksi) {
        this.namaKategori = namaKategori;
        this.jenisTransaksi = jenisTransaksi;
    }

    public KategoriTransaksi(int idKategori, String namaKategori, String jenisTransaksi) {
        this.idKategori = idKategori;
        this.namaKategori = namaKategori;
        this.jenisTransaksi = jenisTransaksi;
    }

    public int getIdKategori() {
        return idKategori;
    }

    public void setIdKategori(int idKategori) {
        this.idKategori = idKategori;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public String getJenisTransaksi() {
        return jenisTransaksi;
    }

    public void setJenisTransaksi(String jenisTransaksi) {
        this.jenisTransaksi = jenisTransaksi;
    }

    @Override 
    public String toString() {
        return namaKategori;
    }
}
