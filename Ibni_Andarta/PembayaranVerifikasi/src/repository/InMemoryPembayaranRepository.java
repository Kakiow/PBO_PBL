package repository;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import model.Pembayaran;
import model.PembayaranNonTunai;
import model.PembayaranTunai;

/**
 * Implementasi repository in-memory dengan data awal contoh SIMKAS untuk demo terminal.
 */
public class InMemoryPembayaranRepository implements PembayaranRepository {
    private static final NumberFormat FORMAT_RUPIAH = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    private final String namaGrup = "Kas Kelas TI-2B";
    private final String infoPembayaranGrup = "BCA 1234567890 a.n. Bendahara TI-2B";
    private final Map<Long, Pembayaran> daftarPembayaran = new LinkedHashMap<>();
    private final Set<Long> idTercatatDiKas = new HashSet<>();
    private final List<String> logPemasukanKas = new ArrayList<>();
    private long urutanId = 1;

    public InMemoryPembayaranRepository() {
        isiDataContoh();
    }

    private void isiDataContoh() {
        Pembayaran p1 = new PembayaranNonTunai(
                buatIdPembayaranBaru(),
                "Muhammad Ferdi",
                "Kas Bulanan Desember",
                25000,
                LocalDateTime.now().minusHours(4),
                "bukti_ferdi.jpg",
                "Transfer");

        Pembayaran p2 = new PembayaranTunai(
                buatIdPembayaranBaru(),
                "Muhammad Nur Rochman",
                "Kas Bulanan Desember",
                25000,
                LocalDateTime.now().minusHours(2));

        Pembayaran p3 = new PembayaranNonTunai(
                buatIdPembayaranBaru(),
                "Ibni Andarta",
                "Iuran Praktikum PBO",
                50000,
                LocalDateTime.now().minusDays(1),
                "bukti_buram.jpg",
                "Transfer");
        p3.tolak("Oktavian (Bendahara)", "Foto bukti buram, nominal tidak terlihat.");

        daftarPembayaran.put(p1.getIdPembayaran(), p1);
        daftarPembayaran.put(p2.getIdPembayaran(), p2);
        daftarPembayaran.put(p3.getIdPembayaran(), p3);
    }

    @Override
    public long buatIdPembayaranBaru() {
        return urutanId++;
    }

    @Override
    public String getNamaGrup() {
        return namaGrup;
    }

    @Override
    public String getInfoPembayaranGrup() {
        return infoPembayaranGrup;
    }

    @Override
    public boolean sudahAdaPembayaranAktif(String namaAnggota, String judulTagihan) {
        return daftarPembayaran.values().stream()
                .filter(p -> p.getNamaAnggota().equalsIgnoreCase(namaAnggota.trim()))
                .filter(p -> p.getJudulTagihan().equalsIgnoreCase(judulTagihan.trim()))
                .anyMatch(p -> !Pembayaran.STATUS_DITOLAK.equals(p.getStatus()));
    }

    @Override
    public void simpan(Pembayaran pembayaran) {
        daftarPembayaran.put(pembayaran.getIdPembayaran(), pembayaran);
    }

    @Override
    public void perbarui(Pembayaran pembayaran) {
        daftarPembayaran.put(pembayaran.getIdPembayaran(), pembayaran);
    }

    @Override
    public Pembayaran cariById(long idPembayaran) {
        return daftarPembayaran.get(idPembayaran);
    }

    @Override
    public List<Pembayaran> ambilAntreanMenunggu() {
        return daftarPembayaran.values().stream()
                .filter(Pembayaran::masihMenunggu)
                .sorted(Comparator.comparingLong(Pembayaran::getIdPembayaran))
                .toList();
    }

    @Override
    public List<Pembayaran> ambilRiwayat() {
        return daftarPembayaran.values().stream()
                .filter(p -> !p.masihMenunggu())
                .sorted(Comparator.comparingLong(Pembayaran::getIdPembayaran).reversed())
                .toList();
    }

    @Override
    public boolean sudahTercatatDiKas(long idPembayaran) {
        return idTercatatDiKas.contains(idPembayaran);
    }

    @Override
    public void catatPemasukanKas(Pembayaran pembayaran, String namaVerifikator) {
        idTercatatDiKas.add(pembayaran.getIdPembayaran());
        logPemasukanKas.add(String.format(
                "Pemasukan | Iuran: %s - %s | %s | Via: %s | Verifikator: %s",
                pembayaran.getJudulTagihan(),
                pembayaran.getNamaAnggota(),
                FORMAT_RUPIAH.format(pembayaran.getJumlah()),
                pembayaran.getNamaMetode(),
                namaVerifikator));
    }

    @Override
    public List<String> ambilLogPemasukanKas() {
        return List.copyOf(logPemasukanKas);
    }
}
