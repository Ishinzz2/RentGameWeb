package id.ac.rentgame.core.service;

import id.ac.rentgame.core.domain.BookingSesi;
import id.ac.rentgame.core.domain.PerpanjanganSewa;
import id.ac.rentgame.core.dto.FormPerpanjangan;
import id.ac.rentgame.core.repository.BookingSesiRepository;
import id.ac.rentgame.core.repository.PerpanjanganSewaRepository;
import id.ac.rentgame.core.support.AturanBisnisException;
import id.ac.rentgame.core.support.Konstanta;
import id.ac.rentgame.core.support.Perhitungan;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Operasi tulis Perpanjangan Sewa.
 *
 * batas_kembali_lama dan batas_kembali_baru adalah NILAI TURUNAN yang dihitung
 * di sini (tidak diinput pengguna), sesuai larangan prompt desain 0.2.
 *
 * ID PERPANJANGAN (A7 v2): tidak lagi diketik kasir. Nilai dibuat otomatis
 * berformat EXT-######## dari ID terbesar di database, lalu ditampilkan
 * read-only pada form. Yang dipilih kasir hanya BOOKING yang sedang berjalan —
 * yaitu penyewa yang benar-benar sedang menyewa.
 */
@Service
public class PerpanjanganService {

    private final PerpanjanganSewaRepository perpanjanganRepo;
    private final BookingSesiRepository bookingRepo;

    public PerpanjanganService(PerpanjanganSewaRepository perpanjanganRepo, BookingSesiRepository bookingRepo) {
        this.perpanjanganRepo = perpanjanganRepo;
        this.bookingRepo = bookingRepo;
    }

    @Transactional(readOnly = true)
    public List<PerpanjanganSewa> semua() { return perpanjanganRepo.semuanya(); }

    /** Booking berstatus Berjalan — satu-satunya yang boleh diperpanjang. */
    @Transactional(readOnly = true)
    public List<BookingSesi> bookingBerjalan() {
        return bookingRepo.findByStatus(Konstanta.STATUS_BERJALAN);
    }

    /**
     * ID perpanjangan berikutnya: EXT-######## (12 karakter, sesuai kolom).
     * Berbasis ID terbesar di database, bukan penghitung di memori.
     */
    @Transactional(readOnly = true)
    public String idPerpanjanganBaru() {
        String terakhir = perpanjanganRepo.idTerakhir();
        int nomor = 20260001;
        if (terakhir != null && terakhir.length() > 4) {
            try {
                nomor = Integer.parseInt(terakhir.substring(4)) + 1;
            } catch (NumberFormatException abaikan) {
                nomor = 20260001;
            }
        }
        return String.format("EXT-%08d", nomor);
    }

    /** Batas kembali efektif saat ini (untuk pratinjau read-only di form). */
    @Transactional(readOnly = true)
    public LocalDateTime batasSekarang(String idBooking) {
        BookingSesi b = bookingRepo.findById(idBooking)
                .orElseThrow(() -> new AturanBisnisException("Booking " + idBooking + " tidak ditemukan."));
        List<PerpanjanganSewa> riwayat = perpanjanganRepo.findByBooking_IdBooking(idBooking);
        LocalDateTime awal = Perhitungan.jadwalSelesaiAwal(b);
        if (awal == null) return null;
        return awal.plusHours(Perhitungan.totalDurasiPerpanjangan(riwayat));
    }

    @Transactional
    public void simpan(FormPerpanjangan f) {
        String id = rapikan(f.getIdPerpanjangan());
        if (id == null) id = idPerpanjanganBaru();
        if (perpanjanganRepo.existsById(id)) {
            // Nilai kiriman form sudah terpakai (mis. dua tab terbuka): pakai ID berikutnya.
            id = idPerpanjanganBaru();
            if (perpanjanganRepo.existsById(id)) {
                throw new AturanBisnisException("ID perpanjangan " + id + " sudah dipakai. Muat ulang form.");
            }
        }

        BookingSesi b = bookingRepo.findById(f.getIdBooking())
                .orElseThrow(() -> new AturanBisnisException("Booking " + f.getIdBooking() + " tidak ditemukan."));
        if (!Konstanta.STATUS_BERJALAN.equals(b.getStatusBooking())) {
            throw new AturanBisnisException("Perpanjangan hanya untuk booking berstatus Berjalan. "
                    + b.getIdBooking() + " berstatus " + b.getStatusBooking() + ".");
        }

        LocalDateTime batasLama = batasSekarang(b.getIdBooking());
        if (batasLama == null) {
            throw new AturanBisnisException("Jadwal selesai booking " + b.getIdBooking()
                    + " tidak dapat dihitung; periksa tanggal, jam, dan durasi.");
        }
        LocalDateTime batasBaru = batasLama.plusHours(f.getTambahanDurasi());

        PerpanjanganSewa p = new PerpanjanganSewa();
        p.setIdPerpanjangan(id);
        p.setBooking(b);
        p.setWaktuPengajuan(LocalDateTime.now());
        p.setTambahanDurasi(f.getTambahanDurasi());
        p.setBiayaPerpanjangan(f.getBiayaPerpanjangan());
        p.setMetodeBayar(f.getMetodeBayar());
        p.setBatasKembaliLama(batasLama);
        p.setBatasKembaliBaru(batasBaru);

        try {
            perpanjanganRepo.saveAndFlush(p);
        } catch (DataIntegrityViolationException e) {
            throw new AturanBisnisException("Perpanjangan ditolak database: "
                    + e.getMostSpecificCause().getMessage());
        }
    }

    private static String rapikan(String nilai) {
        if (nilai == null) return null;
        String t = nilai.trim();
        return t.isEmpty() ? null : t;
    }
}
