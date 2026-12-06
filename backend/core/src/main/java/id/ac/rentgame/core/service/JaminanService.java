package id.ac.rentgame.core.service;

import id.ac.rentgame.core.domain.BookingSesi;
import id.ac.rentgame.core.domain.JaminanSewa;
import id.ac.rentgame.core.dto.FormJaminan;
import id.ac.rentgame.core.repository.BookingSesiRepository;
import id.ac.rentgame.core.repository.JaminanSewaRepository;
import id.ac.rentgame.core.support.AturanBisnisException;
import id.ac.rentgame.core.support.Konstanta;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Operasi tulis Jaminan Sewa (khusus Bawa Pulang).
 *
 * Tiga aturan yang dijaga (0.3.1, 0.3.3, 0.3.5):
 *   - jaminan hanya untuk booking jenis_sewa = 'Bawa Pulang';
 *   - booking Di Tempat tidak boleh punya jaminan (trigger juga menolak);
 *   - field kondisional: Deposit Tunai -> nominal > 0 & nomor identitas kosong,
 *     kartu identitas -> nomor wajib (maks 30) & nominal 0.
 */
@Service
public class JaminanService {

    private final JaminanSewaRepository jaminanRepo;
    private final BookingSesiRepository bookingRepo;

    public JaminanService(JaminanSewaRepository jaminanRepo, BookingSesiRepository bookingRepo) {
        this.jaminanRepo = jaminanRepo;
        this.bookingRepo = bookingRepo;
    }

    @Transactional(readOnly = true)
    public List<JaminanSewa> semua() { return jaminanRepo.semuanya(); }

    /** Booking Bawa Pulang yang masih boleh menerima jaminan. */
    @Transactional(readOnly = true)
    public List<BookingSesi> bookingBawaPulangAktif() {
        return bookingRepo.semuanya().stream()
                .filter(BookingSesi::isBawaPulang)
                .filter(b -> Konstanta.STATUS_MENUNGGU.equals(b.getStatusBooking())
                        || Konstanta.STATUS_BERJALAN.equals(b.getStatusBooking()))
                .collect(Collectors.toList());
    }

    /** Booking Bawa Pulang yang menunggu jaminan (panel "Menunggu Jaminan"). */
    @Transactional(readOnly = true)
    public List<BookingSesi> menungguJaminan() {
        return bookingBawaPulangAktif().stream()
                .filter(b -> jaminanRepo.findByBooking_IdBooking(b.getIdBooking()).stream()
                        .noneMatch(j -> Konstanta.JAMINAN_DITAHAN.equals(j.getStatusJaminan())))
                .collect(Collectors.toList());
    }

    /** Jaminan berstatus Ditahan untuk satu booking (dipakai halaman check-out). */
    @Transactional(readOnly = true)
    public List<JaminanSewa> ditahanUntukBooking(String idBooking) {
        return jaminanRepo.findByBooking_IdBooking(idBooking).stream()
                .filter(j -> Konstanta.JAMINAN_DITAHAN.equals(j.getStatusJaminan()))
                .toList();
    }

    @Transactional
    public void simpan(FormJaminan f) {
        String id = rapikan(f.getIdJaminan());
        if (id == null) throw new AturanBisnisException("ID jaminan wajib diisi.");
        if (jaminanRepo.existsById(id)) {
            throw new AturanBisnisException("ID jaminan " + id + " sudah dipakai. Gunakan ID lain.");
        }

        BookingSesi booking = bookingRepo.findById(f.getIdBooking())
                .orElseThrow(() -> new AturanBisnisException("Booking " + f.getIdBooking() + " tidak ditemukan."));
        if (!booking.isBawaPulang()) {
            throw new AturanBisnisException("Booking " + booking.getIdBooking()
                    + " adalah sewa Di Tempat. Jaminan hanya berlaku untuk Bawa Pulang.");
        }
        if (!Konstanta.STATUS_MENUNGGU.equals(booking.getStatusBooking())
                && !Konstanta.STATUS_BERJALAN.equals(booking.getStatusBooking())) {
            throw new AturanBisnisException("Booking " + booking.getIdBooking() + " berstatus "
                    + booking.getStatusBooking() + "; jaminan hanya dapat dicatat untuk Menunggu/Berjalan.");
        }

        String jenis = f.getJenisJaminan();
        String nomor = rapikan(f.getNomorIdentitas());
        int nominal = f.getNominalDeposit() == null ? 0 : f.getNominalDeposit();

        if (Konstanta.JAMINAN_DEPOSIT.equals(jenis)) {
            if (nominal <= 0) {
                throw new AturanBisnisException("Deposit Tunai wajib memiliki nominal lebih besar dari 0.");
            }
            nomor = null;
        } else if (jenis != null && !jenis.isBlank()) {
            if (nomor == null) {
                throw new AturanBisnisException("Nomor identitas wajib diisi untuk jaminan " + jenis + ".");
            }
            if (nomor.length() > 30) {
                throw new AturanBisnisException("Nomor identitas maksimal 30 karakter.");
            }
            nominal = 0;
        } else {
            throw new AturanBisnisException("Jenis jaminan wajib dipilih.");
        }

        JaminanSewa j = new JaminanSewa();
        j.setIdJaminan(id);
        j.setBooking(booking);
        j.setJenisJaminan(jenis);
        j.setNomorIdentitas(nomor);
        j.setNominalDeposit(nominal);
        j.setWaktuSerah(LocalDateTime.now());
        j.setStatusJaminan(Konstanta.JAMINAN_DITAHAN);

        try {
            jaminanRepo.saveAndFlush(j);
        } catch (DataIntegrityViolationException e) {
            throw new AturanBisnisException("Jaminan ditolak database: " + e.getMostSpecificCause().getMessage());
        }
    }

    /** Selesaikan satu jaminan tanpa menutup booking (dipakai halaman Jaminan). */
    @Transactional
    public void selesaikan(String idJaminan, boolean sita) {
        JaminanSewa j = jaminanRepo.findById(idJaminan)
                .orElseThrow(() -> new AturanBisnisException("Jaminan " + idJaminan + " tidak ditemukan."));
        if (!Konstanta.JAMINAN_DITAHAN.equals(j.getStatusJaminan())) {
            throw new AturanBisnisException("Jaminan " + idJaminan + " berstatus "
                    + j.getStatusJaminan() + " sehingga tidak dapat diubah lagi.");
        }
        j.setStatusJaminan(sita ? Konstanta.JAMINAN_DISITA : Konstanta.JAMINAN_DIKEMBALIKAN);
        j.setWaktuAmbilBalik(LocalDateTime.now());
        jaminanRepo.saveAndFlush(j);
    }

    private static String rapikan(String nilai) {
        if (nilai == null) return null;
        String t = nilai.trim();
        return t.isEmpty() ? null : t;
    }
}
