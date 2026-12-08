package id.ac.rentgame.core.service;

import id.ac.rentgame.core.domain.BookingSesi;
import id.ac.rentgame.core.domain.KatalogGame;
import id.ac.rentgame.core.domain.UnitKonsol;
import id.ac.rentgame.core.repository.KatalogGameRepository;
import id.ac.rentgame.core.repository.UnitKonsolRepository;
import id.ac.rentgame.core.support.Format;
import id.ac.rentgame.core.support.Konstanta;
import id.ac.rentgame.core.support.Perhitungan;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Laporan Pendapatan & Denda dan Laporan Inventaris & Game.
 *
 * ATURAN: booking berstatus 'Batal' TIDAK dihitung sebagai pendapatan.
 * Seluruh nilai berasal dari query database; tidak ada angka yang ditulis
 * manual di template.
 *
 * PERIODE: filter memakai kolom `tgl_main` (tanggal sesi berlangsung), supaya
 * angka laporan selalu bisa direproduksi dari baris database. Pilihan yang
 * didukung: hari | bulan | tahun | semua.
 */
@Service
@Transactional(readOnly = true)
public class LaporanService {

    public static final String PERIODE_HARI  = "hari";
    public static final String PERIODE_BULAN = "bulan";
    public static final String PERIODE_TAHUN = "tahun";
    public static final String PERIODE_SEMUA = "semua";

    private final BookingService bookingService;
    private final UnitKonsolRepository unitRepo;
    private final KatalogGameRepository gameRepo;

    public LaporanService(BookingService bookingService,
                          UnitKonsolRepository unitRepo,
                          KatalogGameRepository gameRepo) {
        this.bookingService = bookingService;
        this.unitRepo = unitRepo;
        this.gameRepo = gameRepo;
    }

    // ---------------------------------------------------------------- pendapatan

    /** Default halaman laporan: tahun berjalan. */
    public RingkasanPendapatan pendapatan() { return pendapatan(PERIODE_TAHUN); }

    public RingkasanPendapatan pendapatan(String periode) {
        String p = normalisasi(periode);
        LocalDate hariIni = LocalDate.now();
        LocalDate awal = awalPeriode(p, hariIni);

        RingkasanPendapatan r = new RingkasanPendapatan();
        r.periode = p;
        r.periodeLabel = labelPeriode(p, hariIni);
        r.rentang = rentangPeriode(p, awal, hariIni);

        Map<String, RingkasanPendapatan.BarisRekap> petaJenis = new LinkedHashMap<>();
        petaJenis.put(Konstanta.JENIS_DI_TEMPAT, new RingkasanPendapatan.BarisRekap(Konstanta.JENIS_DI_TEMPAT));
        petaJenis.put(Konstanta.JENIS_BAWA_PULANG, new RingkasanPendapatan.BarisRekap(Konstanta.JENIS_BAWA_PULANG));

        Map<String, RingkasanPendapatan.BarisRekap> petaTipe = new LinkedHashMap<>();
        petaTipe.put(Konstanta.BILIK_VIP, new RingkasanPendapatan.BarisRekap(Konstanta.BILIK_VIP));
        petaTipe.put(Konstanta.BILIK_REGULER, new RingkasanPendapatan.BarisRekap(Konstanta.BILIK_REGULER));

        Map<String, RingkasanPendapatan.BarisUnit> petaUnit = new LinkedHashMap<>();
        for (UnitKonsol u : unitRepo.findAllByOrderByIdUnitAsc()) {
            petaUnit.put(u.getIdUnit(), new RingkasanPendapatan.BarisUnit(
                    u.getIdUnit(), u.getNamaKonsol(), u.getNomorBilik(), u.getTipeBilik()));
        }

        for (BookingSesi b : bookingService.semua()) {
            if (Konstanta.STATUS_BATAL.equals(b.getStatusBooking())) continue;
            if (!dalamPeriode(b.getTglMain(), p, awal, hariIni)) continue;

            int dasar = Perhitungan.sewaDasar(b);
            int stik = b.getBiayaStikTambahan() == null ? 0 : b.getBiayaStikTambahan();
            int denda = b.getDendaOvertime() == null ? 0 : b.getDendaOvertime();
            int ext = b.getTotalPerpanjangan() == null ? 0 : b.getTotalPerpanjangan();
            int baris = dasar + stik + denda + ext;
            long jam = b.getDurasiJam() == null ? 0 : b.getDurasiJam();

            r.jumlahSesi += 1;
            r.totalJam += jam;
            r.sewaDasar += dasar;
            r.stik += stik;
            r.overtime += denda;
            r.perpanjangan += ext;
            r.total += baris;

            // Estimasi bersih: hanya uang yang benar-benar sudah dibayar.
            if (Konstanta.STATUS_SELESAI.equals(b.getStatusBooking())) {
                r.sesiSelesai += 1;
                r.totalBersih += baris;
            }

            RingkasanPendapatan.BarisRekap jenis = petaJenis.get(b.getJenisSewa());
            if (jenis != null) { jenis.sesi += 1; jenis.jam += jam; jenis.pendapatan += baris; }

            String tipe = b.getUnit() == null ? null : b.getUnit().getTipeBilik();
            RingkasanPendapatan.BarisRekap t = petaTipe.get(tipe);
            if (t != null) { t.sesi += 1; t.jam += jam; t.pendapatan += baris; }

            RingkasanPendapatan.BarisUnit u = b.getUnit() == null ? null : petaUnit.get(b.getUnit().getIdUnit());
            if (u != null) { u.sesi += 1; u.jam += jam; u.omzet += baris; }
        }

        r.perJenis = new ArrayList<>(petaJenis.values());
        r.perTipe = new ArrayList<>(petaTipe.values());
        r.perUnit = new ArrayList<>(petaUnit.values());
        r.perUnit.sort(Comparator.comparingInt((RingkasanPendapatan.BarisUnit u) -> u.omzet).reversed()
                .thenComparing(u -> u.idUnit));
        return r;
    }

    // ---------------------------------------------------------------- inventaris

    public List<BarisInventaris> inventaris() {
        Map<String, Long> jumlahGame = new LinkedHashMap<>();
        for (KatalogGame g : gameRepo.findAllByOrderByIdGameAsc()) {
            if (g.getUnit() == null) continue;
            jumlahGame.merge(g.getUnit().getIdUnit(), 1L, Long::sum);
        }

        // Unit yang sedang dibawa pulang: booking Bawa Pulang berstatus Berjalan.
        Map<String, BookingSesi> dibawaPulang = new LinkedHashMap<>();
        for (BookingSesi b : bookingService.semua()) {
            if (b.isBawaPulang() && Konstanta.STATUS_BERJALAN.equals(b.getStatusBooking())) {
                dibawaPulang.put(b.getUnit().getIdUnit(), b);
            }
        }

        List<BarisInventaris> hasil = new ArrayList<>();
        for (UnitKonsol u : unitRepo.findAllByOrderByIdUnitAsc()) {
            BarisInventaris baris = new BarisInventaris();
            baris.unit = u;
            baris.jumlahGame = jumlahGame.getOrDefault(u.getIdUnit(), 0L);
            BookingSesi bp = dibawaPulang.get(u.getIdUnit());
            if (bp != null) {
                baris.catatanBawaPulang = "Dibawa pulang \u00b7 kembali " + bp.getBatasKembaliEfektifTeks();
            }
            hasil.add(baris);
        }
        return hasil;
    }

    public List<KatalogGame> game() { return gameRepo.findAllByOrderByIdGameAsc(); }

    // ---------------------------------------------------------------- periode

    /** Nilai periode tak dikenal tidak pernah melempar error: jatuh ke tahun berjalan. */
    public static String normalisasi(String periode) {
        if (periode == null) return PERIODE_TAHUN;
        String p = periode.trim().toLowerCase();
        if (PERIODE_HARI.equals(p) || PERIODE_BULAN.equals(p) || PERIODE_TAHUN.equals(p)
                || PERIODE_SEMUA.equals(p)) {
            return p;
        }
        return PERIODE_TAHUN;
    }

    private static LocalDate awalPeriode(String p, LocalDate hariIni) {
        if (PERIODE_HARI.equals(p))  return hariIni;
        if (PERIODE_BULAN.equals(p)) return hariIni.withDayOfMonth(1);
        if (PERIODE_TAHUN.equals(p)) return hariIni.withDayOfYear(1);
        return null; // semua
    }

    private static boolean dalamPeriode(LocalDate tgl, String p, LocalDate awal, LocalDate hariIni) {
        if (tgl == null) return false;
        if (PERIODE_SEMUA.equals(p)) return true;
        return !tgl.isBefore(awal) && !tgl.isAfter(hariIni);
    }

    private static String labelPeriode(String p, LocalDate hariIni) {
        if (PERIODE_HARI.equals(p))  return "Hari Ini \u00b7 " + Format.tanggal(hariIni);
        if (PERIODE_BULAN.equals(p)) return "Bulan Ini \u00b7 " + Format.bulanPanjang(hariIni);
        if (PERIODE_TAHUN.equals(p)) return "Tahun Ini \u00b7 " + hariIni.getYear();
        return "Semua Data";
    }

    private static String rentangPeriode(String p, LocalDate awal, LocalDate hariIni) {
        if (PERIODE_SEMUA.equals(p)) return "Seluruh transaksi pada database";
        if (PERIODE_HARI.equals(p))  return Format.tanggalPanjang(hariIni);
        return Format.tanggalPanjang(awal) + " s.d. " + Format.tanggalPanjang(hariIni);
    }
}
