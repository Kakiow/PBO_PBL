package Oktavian_Kusuma_Alghifari.PencatatanTransaksi;

public class ProsesPemasukan implements IProsesTransaksi {
    @Override
    public boolean proses(Transaksi transaksi) {
        if (transaksi instanceof TransaksiPemasukan) {
            return true;
        }
        return false;
    }
}
