package com.simkas.pembayaran;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

final class PembayaranMapper {
    private PembayaranMapper() {
    }

    static Pembayaran mapRow(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        long idTa = rs.getLong("id_tagihan_anggota");
        String namaAnggota = rs.getString("nama_anggota");
        String judulTagihan = rs.getString("judul_tagihan");
        double jumlah = rs.getBigDecimal("jumlah").doubleValue();
        Timestamp ts = rs.getTimestamp("tanggal_pembayaran");
        LocalDateTime waktu = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
        String metode = rs.getString("metode");
        String bukti = rs.getString("berkas_bukti");

        Pembayaran p = "Tunai".equalsIgnoreCase(metode)
                ? new PembayaranTunai(id, namaAnggota, judulTagihan, jumlah, waktu)
                : new PembayaranNonTunai(id, namaAnggota, judulTagihan, jumlah, waktu, bukti, metode);
        p.setIdTagihanAnggota(idTa);
        p.pulihkanStatusDariDb(
                rs.getString("status"),
                rs.getString("nama_verifikator"),
                rs.getString("catatan"));
        return p;
    }
}
