package id.ac.rentgame.core.service;

import id.ac.rentgame.core.domain.BookingSesi;
import id.ac.rentgame.core.domain.MainDiTempat;
import id.ac.rentgame.core.domain.PerpanjanganSewa;
import id.ac.rentgame.core.domain.Sewa;
import id.ac.rentgame.core.repository.BookingSesiRepository;
import id.ac.rentgame.core.repository.KaryawanRepository;
import id.ac.rentgame.core.repository.MainDiTempatRepository;
import id.ac.rentgame.core.repository.PerpanjanganSewaRepository;
import id.ac.rentgame.core.repository.SewaRepository;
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
 * Logika baca booking + pengisian nilai turunan (SKEMA v5).
 *
 * SKEMA v5 memindahkan `jumlah_stik_tambahan` / `biaya_stik_tambahan` /
 * `denda_overtime` ke tabel anak (`tb_sewa` untuk Bawa Pulang,
 * `tb_main_di_tempat` untuk Di Tempat). Karena itu setiap booking wajib
 * "dilengkapi" dari anaknya sebelum template membacanya — kalau tidak,
 * total tagihan akan tampil Rp 0.
 *
 * Semua method read-only; JOIN FETCH di repository menjaga open-in-view=false.
 */
@Service
@Transactional(readOnly = true)
public class BookingService {

    private final BookingSesiRepository bookingRepo;
    private final PerpanjanganSewaRepository perpanjanganRepo;
    private final SewaRepository sewaRepo;
    private final MainDiTempatRepository mainRepo;
    private final KaryawanRepository karyawanRepo;

    public BookingService(BookingSesiRepository bookingRepo,
                          PerpanjanganSewaRepository perpanjanganRepo,
                          SewaRepository sewaRepo,
                          MainDiTempatRepository mainRepo,
                          KaryawanRepository karyawanRepo) {
        this.bookingRepo = bookingRepo;
        this.perpanjanganRepo = perpanjanganRepo;
        this.sewaRepo = sewaRepo;
        this.mainRepo = mainRepo;
        this.karyawanRepo = karyawanRepo;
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

    /** Satu booking lengkap dengan nilai turunan — halaman Detail Transaksi (A5). */
    public BookingSesi detail(String idBooking) {
        BookingSesi b = bookingRepo.cariLengkap(idBooking)
                .orElseThrow(() -> new AturanBisnisException("Booking " + idBooking + " tidak ditemukan."));
        lengkapiSatu(b, perpanjanganRepo.findByBooking_IdBooking(idBooking),
                petaSewa(), petaMain(), petaNamaKaryawan(), LocalDateTime.now());
        return b;
    }

    public long jumlahSemua() { return bookingRepo.count(); }
    public long jumlahBerjalan() { return bookingRepo.countByStatusBooking(Konstanta.STATUS_BERJALAN); }
    public long jumlahMenunggu() { return bookingRepo.countByStatusBooking(Konstanta.STATUS_MENUNGGU); }
    public long jumlahSelesai() { return bookingRepo.countByStatusBooking(Konstanta.STATUS_SELESAI); }
    public long jumlahBatal() { return bookingRepo.countByStatusBooking(Konstanta.STATUS_BATAL); }

    /** Sesi berjalan untuk tabel dashboard (urut waktu mulai). */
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
        Map<String, List<PerpanjanganSewa>> petaExt = petaPerpanjangan();
        Map<String, Sewa> petaSewa = petaSewa();
        Map<String, MainDiTempat> petaMain = petaMain();
        Map<String, String> petaNama = petaNamaKaryawan();
        List<BookingSesi> hasil = new ArrayList<>(daftar.size());
        LocalDateTime sekarang = LocalDateTime.now();
        for (BookingSesi b : daftar) {
            lengkapiSatu(b, petaExt.getOrDefault(b.getIdBooking(), List.of()),
                    petaSewa, petaMain, petaNama, sekarang);
            hasil.add(b);
        }
        return hasil;
    }

    private void lengkapiSatu(BookingSesi b,
                              List<PerpanjanganSewa> ext,
                              Map<String, Sewa> petaSewa,
                              Map<String, MainDiTempat> petaMain,
                              Map<String, String> petaNama,
                              LocalDateTime sekarang) {
        // 1) nilai dari tabel anak (V5-4)
        Sewa s = petaSewa.get(b.getIdBooking());
        MainDiTempat m = petaMain.get(b.getIdBooking());
        if (s != null) {
            b.setJumlahStikTambahan(s.getJumlahStikTambahan());
            b.setBiayaStikTambahan(s.getBiayaStikTambahan());
            b.setDendaOvertime(s.getDendaOvertime());
        } else if (m != null) {
            b.setJumlahStikTambahan(m.getJumlahStikTambahan());
            b.setBiayaStikTambahan(m.getBiayaStikTambahan());
            // [V7] tb_main_di_tempat tidak lagi punya denda_overtime: denda
            // overtime hanya berlaku untuk Bawa Pulang (tinggal di tb_sewa).
            b.setDendaOvertime(0);
        }

        // 2) jejak karyawan (V5-5)
        if (b.getIdKaryawan() != null) {
            b.setNamaKaryawan(petaNama.get(b.getIdKaryawan()));
        }

        // 3) nilai turunan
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

    private Map<String, Sewa> petaSewa() {
        Map<String, Sewa> peta = new HashMap<>();
        for (Sewa s : sewaRepo.findAll()) peta.put(s.getIdBooking(), s);
        return peta;
    }

    private Map<String, MainDiTempat> petaMain() {
        Map<String, MainDiTempat> peta = new HashMap<>();
        for (MainDiTempat m : mainRepo.findAll()) peta.put(m.getIdBooking(), m);
        return peta;
    }

    private Map<String, String> petaNamaKaryawan() {
        Map<String, String> peta = new HashMap<>();
        karyawanRepo.findAll().forEach(k -> peta.put(k.getIdKaryawan(), k.getNamaLengkap()));
        return peta;
    }
}
