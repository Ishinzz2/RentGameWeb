package id.ac.rentgame.core.service;

import id.ac.rentgame.core.domain.BookingSesi;
import id.ac.rentgame.core.domain.PerpanjanganSewa;
import id.ac.rentgame.core.repository.BookingSesiRepository;
import id.ac.rentgame.core.repository.PerpanjanganSewaRepository;
import id.ac.rentgame.core.support.AturanBisnisException;
import id.ac.rentgame.core.support.Konstanta;
import id.ac.rentgame.core.support.Perhitungan;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Logika baca booking + pengisian nilai turunan.
 * Semua method bersifat read-only dan memakai JOIN FETCH di repository
 * sehingga aman dipakai dengan open-in-view=false.
 */
@Service
@Transactional(readOnly = true)
public class BookingService {

    private final BookingSesiRepository bookingRepo;
    private final PerpanjanganSewaRepository perpanjanganRepo;

    public BookingService(BookingSesiRepository bookingRepo, PerpanjanganSewaRepository perpanjanganRepo) {
        this.bookingRepo = bookingRepo;
        this.perpanjanganRepo = perpanjanganRepo;
    }

    /** Semua booking, terbaru lebih dulu, sudah lengkap dengan nilai turunan. */
    public List<BookingSesi> semua() {
        return lengkapi(bookingRepo.semuanya());
    }

    /** Filter status; status null/kosong/"Semua" berarti semua data. */
    public List<BookingSesi> berdasarkanStatus(String status) {
        if (status == null || status.isBlank() || "Semua".equals(status)) return semua();
        return lengkapi(bookingRepo.findByStatus(status));
    }

    /**
     * Satu booking lengkap dengan nilai turunan — dipakai halaman
     * Detail Transaksi (A5 Panel/BookingDetail).
     */
    public BookingSesi detail(String idBooking) {
        BookingSesi b = bookingRepo.cariLengkap(idBooking)
                .orElseThrow(() -> new AturanBisnisException("Booking " + idBooking + " tidak ditemukan."));
        lengkapiSatu(b, perpanjanganRepo.findByBooking_IdBooking(idBooking), LocalDateTime.now());
        return b;
    }

    public long jumlahSemua() { return bookingRepo.count(); }

    public long jumlahBerjalan() { return bookingRepo.countByStatusBooking(Konstanta.STATUS_BERJALAN); }

    public long jumlahMenunggu() { return bookingRepo.countByStatusBooking(Konstanta.STATUS_MENUNGGU); }

    public long jumlahSelesai() { return bookingRepo.countByStatusBooking(Konstanta.STATUS_SELESAI); }

    public long jumlahBatal() { return bookingRepo.countByStatusBooking(Konstanta.STATUS_BATAL); }

    /** Sesi berjalan untuk tabel dashboard (urut jam mulai). */
    public List<BookingSesi> sesiBerjalan() {
        return lengkapi(bookingRepo.findByStatus(Konstanta.STATUS_BERJALAN));
    }

    public List<BookingSesi> menunggu() {
        return lengkapi(bookingRepo.findByStatus(Konstanta.STATUS_MENUNGGU));
    }

    /** Booking berjalan yang sudah melewati batas kembali efektif. */
    public BookingSesi cariOvertime(List<BookingSesi> sesiBerjalan, LocalDateTime sekarang) {
        for (BookingSesi b : sesiBerjalan) {
            if (b.getSisaMenit() != null && b.getSisaMenit() < 0) return b;
        }
        return null;
    }

    // -----------------------------------------------------------------------
    private List<BookingSesi> lengkapi(List<BookingSesi> daftar) {
        Map<String, List<PerpanjanganSewa>> peta = petaPerpanjangan();
        List<BookingSesi> hasil = new ArrayList<>(daftar.size());
        LocalDateTime sekarang = LocalDateTime.now();
        for (BookingSesi b : daftar) {
            lengkapiSatu(b, peta.getOrDefault(b.getIdBooking(), List.of()), sekarang);
            hasil.add(b);
        }
        return hasil;
    }

    private void lengkapiSatu(BookingSesi b, List<PerpanjanganSewa> ext, LocalDateTime sekarang) {
        b.setJadwalSelesaiAwal(Perhitungan.jadwalSelesaiAwal(b));
        b.setTotalPerpanjangan(Perhitungan.totalBiayaPerpanjangan(ext));
        b.setTotalDurasiPerpanjangan(Perhitungan.totalDurasiPerpanjangan(ext));
        b.setTotalTagihanSesi(Perhitungan.totalTagihan(b, ext));
        if (b.getJadwalSelesaiAwal() != null) {
            b.setBatasKembaliEfektif(b.getJadwalSelesaiAwal().plusHours(b.getTotalDurasiPerpanjangan()));
            b.setSisaMenit(Duration.between(sekarang, b.getBatasKembaliEfektif()).toMinutes());
        }
    }

    private Map<String, List<PerpanjanganSewa>> petaPerpanjangan() {
        Map<String, List<PerpanjanganSewa>> peta = new HashMap<>();
        for (PerpanjanganSewa p : perpanjanganRepo.semuanya()) {
            peta.computeIfAbsent(p.getBooking().getIdBooking(), k -> new ArrayList<>()).add(p);
        }
        return peta;
    }
}
