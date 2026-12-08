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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Operasi tulis Jaminan Sewa (khusus Bawa Pulang) — SKEMA v5.
 *
 * [V5-3] PRIMARY KEY tabel jaminan bukan lagi `id_jaminan` buatan kasir,
 * melainkan `nomor_identitas`:
 *   - KTP / SIM / Kartu Pelajar : nomor identitas asli (maks 30), nominal 0
 *   - Deposit Tunai             : nomor kuitansi otomatis `DEP-YYYYMMDD-NNN`,
 *                                 nominal > 0
 * Konsekuensi: kasir TIDAK lagi mengetik ID jaminan. Aturan kondisional yang
 * sama tetap dijaga CHECK `chk_jaminan_kondisional` di MySQL; service ini
 * adalah lapisan pesan yang bisa dibaca manusia, bukan pengganti constraint.
 */
@Service
public class JaminanService {

    private static final DateTimeFormatter TGL_KUITANSI = DateTimeFormatter.ofPattern("yyyyMMdd");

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

    /**
     * Nomor kuitansi deposit berikutnya: DEP-YYYYMMDD-NNN.
     * Urutannya dihitung dari baris yang benar-benar ada di database pada
     * tanggal tersebut, bukan penghitung di memori.
     */
    @Transactional(readOnly = true)
    public String nomorDepositBaru() {
        String prefix = "DEP-" + LocalDate.now().format(TGL_KUITANSI) + "-";
        int urut = 1;
        for (JaminanSewa j : jaminanRepo.semuanya()) {
            String n = j.getNomorIdentitas();
            if (n == null || !n.startsWith(prefix)) continue;
            try {
                int ke = Integer.parseInt(n.substring(prefix.length()));
                if (ke >= urut) urut = ke + 1;
            } catch (NumberFormatException abaikan) {
                // nomor kuitansi tidak berpola: lewati, tidak menghalangi penyimpanan
            }
        }
        return prefix + String.format("%03d", urut);
    }

    /**
     * Catat jaminan baru. Mengembalikan `nomor_identitas` yang tersimpan
     * (kini PRIMARY KEY, menggantikan id_jaminan yang sudah dihapus) supaya
     * pesan flash di controller bisa menyebut nomor yang benar.
     */
    @Transactional
    public String simpan(FormJaminan f) {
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
            // Nomor kuitansi dibuat sistem supaya PRIMARY KEY selalu terisi.
            nomor = nomorDepositBaru();
        } else if (jenis != null && !jenis.isBlank()) {
            if (nomor == null) {
                throw new AturanBisnisException("Nomor identitas wajib diisi untuk jaminan " + jenis + ".");
            }
            if (nomor.length() > 30) {
                throw new AturanBisnisException("Nomor identitas maksimal 30 karakter.");
            }
            if (nomor.startsWith("DEP-")) {
                throw new AturanBisnisException("Awalan DEP- dipakai khusus deposit tunai. Periksa nomor identitas.");
            }
            nominal = 0;
        } else {
            throw new AturanBisnisException("Jenis jaminan wajib dipilih.");
        }

        if (jaminanRepo.existsById(nomor)) {
            throw new AturanBisnisException("Nomor identitas " + nomor
                    + " sudah tercatat sebagai jaminan. Satu nomor hanya boleh dipakai sekali.");
        }

        JaminanSewa j = new JaminanSewa();
        j.setNomorIdentitas(nomor);
        j.setBooking(booking);
        j.setJenisJaminan(jenis);
        j.setNominalDeposit(nominal);
        j.setWaktuSerah(LocalDateTime.now());
        j.setStatusJaminan(Konstanta.JAMINAN_DITAHAN);

        try {
            jaminanRepo.saveAndFlush(j);
        } catch (DataIntegrityViolationException e) {
            throw new AturanBisnisException("Jaminan ditolak database: " + e.getMostSpecificCause().getMessage());
        }
        return nomor;
    }

    /** Selesaikan satu jaminan (PK = nomor identitas). */
    @Transactional
    public void selesaikan(String nomorIdentitas, boolean sita) {
        JaminanSewa j = jaminanRepo.findById(nomorIdentitas)
                .orElseThrow(() -> new AturanBisnisException("Jaminan " + nomorIdentitas + " tidak ditemukan."));
        if (!Konstanta.JAMINAN_DITAHAN.equals(j.getStatusJaminan())) {
            throw new AturanBisnisException("Jaminan " + nomorIdentitas + " berstatus "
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
