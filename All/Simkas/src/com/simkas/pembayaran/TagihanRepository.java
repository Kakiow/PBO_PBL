package com.simkas.pembayaran;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface TagihanRepository {
    long buatTagihanUntukSemua(
            int idGrup,
            String judul,
            BigDecimal jumlah,
            LocalDate tenggatWaktu,
            String deskripsi) throws SQLException;

    List<TagihanAnggotaItem> ambilTagihanAnggota(int idGrup, int idPengguna) throws SQLException;

    List<TagihanAnggotaItem> ambilRingkasanTagihanGrup(int idGrup) throws SQLException;
}
