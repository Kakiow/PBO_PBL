package Oktavian_Kusuma_Alghifari.PencatatanTransaksi;

public class ProsesPengeluaran implements IProsesTransaksi {
    @Override
    public boolean proses(Transaksi transaksi) {
        if (transaksi instanceof TransaksiPengeluaran) {
            return true;
        }
        return false;
    }
}
