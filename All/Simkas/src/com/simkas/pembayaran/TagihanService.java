package com.simkas.pembayaran;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class TagihanService {
    private final TagihanRepository repository;

    public TagihanService(TagihanRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("TagihanRepository wajib diberikan.");
        }
        this.repository = repository;
    }

    public long buatTagihanUntukSemua(
            int idGrup,
            String judul,
            BigDecimal jumlah,
            LocalDate tenggatWaktu,
            String deskripsi) throws SQLException {
        if (judul == null || judul.trim().isEmpty()) {
            throw new IllegalArgumentException("Judul tagihan wajib diisi.");
        }
        if (jumlah == null || jumlah.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Nominal tagihan harus lebih dari 0.");
        }
        if (tenggatWaktu == null) {
            throw new IllegalArgumentException("Tenggat waktu wajib diisi.");
        }
        String deskripsiBersih = deskripsi == null ? "" : deskripsi.trim();
        return repository.buatTagihanUntukSemua(idGrup, judul.trim(), jumlah, tenggatWaktu, deskripsiBersih);
    }

    public List<TagihanAnggotaItem> ambilTagihanAnggota(int idGrup, int idPengguna) throws SQLException {
        return repository.ambilTagihanAnggota(idGrup, idPengguna);
    }

    public List<TagihanAnggotaItem> ambilRingkasanTagihanGrup(int idGrup) throws SQLException {
        return repository.ambilRingkasanTagihanGrup(idGrup);
    }
}
