package id.ac.rentgame.core.service;

import id.ac.rentgame.core.domain.BookingSesi;
import id.ac.rentgame.core.domain.KatalogGame;
import id.ac.rentgame.core.domain.UnitKonsol;
import id.ac.rentgame.core.repository.KatalogGameRepository;
import id.ac.rentgame.core.repository.UnitKonsolRepository;
import id.ac.rentgame.core.support.Konstanta;
import id.ac.rentgame.core.support.Perhitungan;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Laporan Pendapatan & Denda dan Laporan Inventaris & Game.
 *
 * ATURAN: booking berstatus 'Batal' TIDAK dihitung sebagai pendapatan.
 * Seluruh nilai berasal dari query database; tidak ada angka yang ditulis
 * manual di template.
 */
@Service
@Transactional(readOnly = true)
public class LaporanService {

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
    public RingkasanPendapatan pendapatan() {
        RingkasanPendapatan r = new RingkasanPendapatan();

        Map<String, RingkasanPendapatan.BarisRekap> petaJenis = new LinkedHashMap<>();
        petaJenis.put(Konstanta.JENIS_DI_TEMPAT, new RingkasanPendapatan.BarisRekap(Konstanta.JENIS_DI_TEMPAT));
        petaJenis.put(Konstanta.JENIS_BAWA_PULANG, new RingkasanPendapatan.BarisRekap(Konstanta.JENIS_BAWA_PULANG));

        Map<String, RingkasanPendapatan.BarisRekap> petaTipe = new LinkedHashMap<>();
        petaTipe.put(Konstanta.BILIK_REGULER, new RingkasanPendapatan.BarisRekap(Konstanta.BILIK_REGULER));
        petaTipe.put(Konstanta.BILIK_VIP, new RingkasanPendapatan.BarisRekap(Konstanta.BILIK_VIP));

        for (BookingSesi b : bookingService.semua()) {
            if (Konstanta.STATUS_BATAL.equals(b.getStatusBooking())) continue;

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

            RingkasanPendapatan.BarisRekap jenis = petaJenis.get(b.getJenisSewa());
            if (jenis != null) { jenis.sesi += 1; jenis.jam += jam; jenis.pendapatan += baris; }

            String tipe = b.getUnit() == null ? null : b.getUnit().getTipeBilik();
            RingkasanPendapatan.BarisRekap t = petaTipe.get(tipe);
            if (t != null) { t.sesi += 1; t.jam += jam; t.pendapatan += baris; }
        }

        r.perJenis = new ArrayList<>(petaJenis.values());
        r.perTipe = new ArrayList<>(petaTipe.values());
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
}
