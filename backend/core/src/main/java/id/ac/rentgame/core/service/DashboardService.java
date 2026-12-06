package id.ac.rentgame.core.service;

import id.ac.rentgame.core.domain.BookingSesi;
import id.ac.rentgame.core.repository.JaminanSewaRepository;
import id.ac.rentgame.core.repository.UnitKonsolRepository;
import id.ac.rentgame.core.support.Konstanta;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Ringkasan Dashboard Operasional (A1).
 * Angka dihitung dari database nyata, bukan angka statis di template:
 * KPI unit, okupansi, sesi berjalan, jaminan ditahan, dan sewa bawa pulang.
 */
@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final UnitKonsolRepository unitRepo;
    private final JaminanSewaRepository jaminanRepo;
    private final BookingService bookingService;

    public DashboardService(UnitKonsolRepository unitRepo,
                            JaminanSewaRepository jaminanRepo,
                            BookingService bookingService) {
        this.unitRepo = unitRepo;
        this.jaminanRepo = jaminanRepo;
        this.bookingService = bookingService;
    }

    public RingkasanDashboard ringkas() {
        RingkasanDashboard r = new RingkasanDashboard();

        long total = unitRepo.count();
        long tersedia = unitRepo.countByStatusUnit(Konstanta.UNIT_TERSEDIA);
        long dipakai = unitRepo.countByStatusUnit(Konstanta.UNIT_DIPAKAI);
        long maintenance = unitRepo.countByStatusUnit(Konstanta.UNIT_MAINTENANCE);

        // Rincian per tipe dihitung dari status nyata tiap unit (jumlah unit kecil),
        // sehingga unit Maintenance TIDAK ikut terhitung sebagai tersedia.
        long vipSemua = 0, regulerSemua = 0;
        long vipDipakai = 0, regulerDipakai = 0;
        long vipTersedia = 0, regulerTersedia = 0;
        for (var u : unitRepo.findAll()) {
            boolean vip = Konstanta.BILIK_VIP.equals(u.getTipeBilik());
            boolean sedangDipakai = Konstanta.UNIT_DIPAKAI.equals(u.getStatusUnit());
            boolean siap = Konstanta.UNIT_TERSEDIA.equals(u.getStatusUnit());
            if (vip) {
                vipSemua++;
                if (sedangDipakai) vipDipakai++;
                if (siap) vipTersedia++;
            } else {
                regulerSemua++;
                if (sedangDipakai) regulerDipakai++;
                if (siap) regulerTersedia++;
            }
        }

        r.totalUnit = total;
        r.tersedia = tersedia;
        r.dipakai = dipakai;
        r.maintenance = maintenance;
        r.vipTotal = vipSemua;
        r.vipDipakai = vipDipakai;
        r.vipTersedia = vipTersedia;
        r.regulerTotal = regulerSemua;
        r.regulerDipakai = regulerDipakai;
        r.regulerTersedia = regulerTersedia;
        r.okupansiPersen = total == 0 ? 0 : Math.round(dipakai * 100f / total);

        List<BookingSesi> berjalan = bookingService.sesiBerjalan();
        r.sesiBerjalan = berjalan;
        r.menungguHariIni = bookingService.menunggu();
        r.overtime = bookingService.cariOvertime(berjalan, LocalDateTime.now());

        r.jaminanDitahan = jaminanRepo.countByStatusJaminan(Konstanta.JAMINAN_DITAHAN);
        r.jaminanIdentitas = jaminanRepo.countByStatusJaminan(Konstanta.JAMINAN_DITAHAN)
                - jaminanRepo.countByJenisJaminanAndStatusJaminan(Konstanta.JAMINAN_DEPOSIT, Konstanta.JAMINAN_DITAHAN);
        r.jaminanDeposit = jaminanRepo.countByJenisJaminanAndStatusJaminan(Konstanta.JAMINAN_DEPOSIT, Konstanta.JAMINAN_DITAHAN);

        r.bawaPulangBerjalan = bookingService.semua().stream()
                .filter(b -> b.isBawaPulang() && Konstanta.STATUS_BERJALAN.equals(b.getStatusBooking())).count();
        r.bawaPulangMenunggu = bookingService.semua().stream()
                .filter(b -> b.isBawaPulang() && Konstanta.STATUS_MENUNGGU.equals(b.getStatusBooking())).count();
        r.totalBooking = bookingService.jumlahSemua();
        return r;
    }
}
