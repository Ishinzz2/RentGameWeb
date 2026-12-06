package id.ac.rentgame.core.service;

import id.ac.rentgame.core.domain.BookingSesi;
import id.ac.rentgame.core.domain.JaminanSewa;
import id.ac.rentgame.core.domain.Member;
import id.ac.rentgame.core.domain.PerpanjanganSewa;
import id.ac.rentgame.core.domain.UnitKonsol;
import id.ac.rentgame.core.dto.FormBooking;
import id.ac.rentgame.core.dto.FormTerimaKembali;
import id.ac.rentgame.core.repository.BookingSesiRepository;
import id.ac.rentgame.core.repository.JaminanSewaRepository;
import id.ac.rentgame.core.repository.MemberRepository;
import id.ac.rentgame.core.repository.PerpanjanganSewaRepository;
import id.ac.rentgame.core.repository.UnitKonsolRepository;
import id.ac.rentgame.core.support.AturanBisnisException;
import id.ac.rentgame.core.support.Konstanta;
import id.ac.rentgame.core.support.Perhitungan;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Operasi tulis Booking & Sesi: buat, serah unit (check-in), terima kembali
 * (check-out), dan batalkan.
 *
 * Aturan bisnis Bawa Pulang dijaga di dua lapis dan keduanya harus sepakat:
 *   1. lapisan ini  -> pesan Bahasa Indonesia yang bisa dibaca kasir,
 *   2. trigger MySQL (trg_booking_before_update) -> penjaga terakhir.
 * Karena itu urutan operasi penting: jaminan disimpan & di-flush LEBIH DULU,
 * baru status booking diubah. Kalau dibalik, trigger akan menolak.
 *
 * Perubahan status_unit juga mengikuti aturan 0.3.4:
 *   serah unit  -> Dipakai,  terima kembali -> Tersedia.
 */
@Service
public class BookingTulisService {

    private final BookingSesiRepository bookingRepo;
    private final MemberRepository memberRepo;
    private final UnitKonsolRepository unitRepo;
    private final JaminanSewaRepository jaminanRepo;
    private final PerpanjanganSewaRepository perpanjanganRepo;

    public BookingTulisService(BookingSesiRepository bookingRepo,
                               MemberRepository memberRepo,
                               UnitKonsolRepository unitRepo,
                               JaminanSewaRepository jaminanRepo,
                               PerpanjanganSewaRepository perpanjanganRepo) {
        this.bookingRepo = bookingRepo;
        this.memberRepo = memberRepo;
        this.unitRepo = unitRepo;
        this.jaminanRepo = jaminanRepo;
        this.perpanjanganRepo = perpanjanganRepo;
    }

    // ------------------------------------------------------------------ buat

    @Transactional
    public void buat(FormBooking f) {
        String id = rapikan(f.getIdBooking());
        if (id == null) throw new AturanBisnisException("ID booking wajib diisi.");
        if (bookingRepo.existsById(id)) {
            throw new AturanBisnisException("ID booking " + id + " sudah dipakai. Gunakan ID lain.");
        }

        Member member = memberRepo.findById(f.getIdMember())
                .orElseThrow(() -> new AturanBisnisException("Member " + f.getIdMember() + " tidak ditemukan."));

        UnitKonsol unit = unitRepo.findById(f.getIdUnit())
                .orElseThrow(() -> new AturanBisnisException("Unit " + f.getIdUnit() + " tidak ditemukan."));
        if (Konstanta.UNIT_MAINTENANCE.equals(unit.getStatusUnit())) {
            throw new AturanBisnisException("Unit " + unit.getIdUnit()
                    + " sedang Maintenance sehingga tidak dapat dibooking.");
        }
        // figma Admin/Booking/State-Konflik: unit yang sedang dipakai tidak bisa
        // dibooking lagi sampai sesi berjalan selesai (unit kembali Tersedia).
        if (Konstanta.UNIT_DIPAKAI.equals(unit.getStatusUnit())) {
            throw new AturanBisnisException("Unit " + unit.getIdUnit()
                    + " sedang Dipakai pada sesi lain. Pilih unit berstatus Tersedia "
                    + "atau selesaikan sesi yang berjalan lebih dulu.");
        }

        String jenis = Konstanta.JENIS_BAWA_PULANG.equals(f.getJenisSewa())
                ? Konstanta.JENIS_BAWA_PULANG : Konstanta.JENIS_DI_TEMPAT;

        BookingSesi b = new BookingSesi();
        b.setIdBooking(id);
        b.setMember(member);
        b.setUnit(unit);
        b.setJenisSewa(jenis);
        b.setTglMain(f.getTglMain());
        b.setJamMulai(f.getJamMulai());
        b.setDurasiJam(f.getDurasiJam());
        // Snapshot tarif saat booking dibuat (bukan nilai turunan yang diinput).
        b.setTarifPerJamSaatBooking(unit.getTarifPerJam());
        b.setJumlahStikTambahan(f.getJumlahStikTambahan() == null ? 0 : f.getJumlahStikTambahan());
        b.setBiayaStikTambahan(f.getBiayaStikTambahan() == null ? 0 : f.getBiayaStikTambahan());
        b.setDendaOvertime(0);
        b.setStatusBooking(Konstanta.STATUS_MENUNGGU);
        // metode_bayar tetap NULL sampai check-out (penyesuaian P3).

        try {
            bookingRepo.saveAndFlush(b);
        } catch (DataIntegrityViolationException e) {
            throw new AturanBisnisException("Booking ditolak database. Periksa tanggal, jam, durasi (> 0), dan unit.");
        }
    }

    // ------------------------------------------------------------ serah unit

    @Transactional
    public void serahUnit(String idBooking) {
        BookingSesi b = ambil(idBooking);
        if (!Konstanta.STATUS_MENUNGGU.equals(b.getStatusBooking())) {
            throw new AturanBisnisException("Booking " + idBooking + " berstatus "
                    + b.getStatusBooking() + ", bukan Menunggu. Serah unit tidak dapat dilakukan.");
        }

        if (b.isBawaPulang()) {
            boolean adaDitahan = jaminanRepo.findByBooking_IdBooking(idBooking).stream()
                    .anyMatch(j -> Konstanta.JAMINAN_DITAHAN.equals(j.getStatusJaminan()));
            if (!adaDitahan) {
                throw new AturanBisnisException("Booking Bawa Pulang " + idBooking
                        + " belum memiliki jaminan berstatus Ditahan. Catat jaminan terlebih dahulu.");
            }
        }

        b.setWaktuCheckin(LocalDateTime.now());
        b.setStatusBooking(Konstanta.STATUS_BERJALAN);
        ubahStatusUnit(b.getUnit(), Konstanta.UNIT_DIPAKAI);

        try {
            bookingRepo.saveAndFlush(b);
        } catch (DataIntegrityViolationException e) {
            throw new AturanBisnisException("Serah unit ditolak database: " + akar(e));
        }
    }

    // -------------------------------------------------------- terima kembali

    @Transactional
    public void terimaKembali(String idBooking, FormTerimaKembali f) {
        BookingSesi b = ambil(idBooking);
        if (!Konstanta.STATUS_BERJALAN.equals(b.getStatusBooking())) {
            throw new AturanBisnisException("Booking " + idBooking + " berstatus "
                    + b.getStatusBooking() + ", bukan Berjalan. Terima kembali tidak dapat dilakukan.");
        }
        if (f.getMetodeBayar() == null || f.getMetodeBayar().isBlank()) {
            throw new AturanBisnisException("Metode bayar wajib dipilih saat check-out.");
        }

        LocalDateTime sekarang = LocalDateTime.now();

        // 1) Selesaikan seluruh jaminan yang masih Ditahan LEBIH DULU (flush),
        //    supaya trigger trg_booking_before_update mengizinkan status Selesai.
        if (b.isBawaPulang()) {
            List<JaminanSewa> ditahan = jaminanRepo.findByBooking_IdBooking(idBooking).stream()
                    .filter(j -> Konstanta.JAMINAN_DITAHAN.equals(j.getStatusJaminan()))
                    .toList();
            if (ditahan.isEmpty()) {
                throw new AturanBisnisException("Booking Bawa Pulang " + idBooking
                        + " tidak memiliki jaminan Ditahan; tidak ada yang dapat diselesaikan.");
            }
            String aksi = f.getAksiJaminan();
            boolean sita = "Sita".equalsIgnoreCase(aksi) || "Disita/Hangus".equalsIgnoreCase(aksi);
            for (JaminanSewa j : ditahan) {
                j.setStatusJaminan(sita ? Konstanta.JAMINAN_DISITA : Konstanta.JAMINAN_DIKEMBALIKAN);
                j.setWaktuAmbilBalik(sekarang);
                jaminanRepo.save(j);
            }
            jaminanRepo.flush();
        }

        // 2) Tutup sesi.
        b.setDendaOvertime(f.getDendaOvertime() == null ? 0 : f.getDendaOvertime());
        b.setMetodeBayar(f.getMetodeBayar());
        b.setWaktuCheckout(sekarang);
        b.setWaktuBayar(sekarang);
        b.setStatusBooking(Konstanta.STATUS_SELESAI);
        ubahStatusUnit(b.getUnit(), Konstanta.UNIT_TERSEDIA);

        try {
            bookingRepo.saveAndFlush(b);
        } catch (DataIntegrityViolationException e) {
            throw new AturanBisnisException("Terima kembali ditolak database: " + akar(e));
        }
    }

    // ---------------------------------------------------------------- batal

    @Transactional
    public void batalkan(String idBooking) {
        BookingSesi b = ambil(idBooking);
        if (!Konstanta.STATUS_MENUNGGU.equals(b.getStatusBooking())) {
            throw new AturanBisnisException("Hanya booking berstatus Menunggu yang dapat dibatalkan. "
                    + idBooking + " berstatus " + b.getStatusBooking() + ".");
        }
        b.setStatusBooking(Konstanta.STATUS_BATAL);
        bookingRepo.saveAndFlush(b);
    }

    // ---------------------------------------------------------------- bantu

    /**
     * Booking lengkap + nilai turunan untuk halaman check-out.
     * Nilai turunan (@Transient) diisi di sini karena template merendernya
     * sebagai teks read-only (batas kembali, total tagihan, sisa waktu).
     */
    @Transactional(readOnly = true)
    public BookingSesi ambil(String idBooking) {
        BookingSesi b = bookingRepo.cariLengkap(idBooking)
                .orElseThrow(() -> new AturanBisnisException("Booking " + idBooking + " tidak ditemukan."));
        lengkapi(b);
        return b;
    }

    private void lengkapi(BookingSesi b) {
        List<PerpanjanganSewa> riwayat = perpanjanganRepo.findByBooking_IdBooking(b.getIdBooking());
        b.setJadwalSelesaiAwal(Perhitungan.jadwalSelesaiAwal(b));
        b.setTotalPerpanjangan(Perhitungan.totalBiayaPerpanjangan(riwayat));
        b.setTotalDurasiPerpanjangan(Perhitungan.totalDurasiPerpanjangan(riwayat));
        b.setTotalTagihanSesi(Perhitungan.totalTagihan(b, riwayat));
        if (b.getJadwalSelesaiAwal() != null) {
            b.setBatasKembaliEfektif(b.getJadwalSelesaiAwal().plusHours(b.getTotalDurasiPerpanjangan()));
            b.setSisaMenit(java.time.Duration.between(LocalDateTime.now(), b.getBatasKembaliEfektif()).toMinutes());
        }
    }

    /** Nilai turunan untuk pratinjau di form (tidak disimpan). */
    @Transactional(readOnly = true)
    public int totalTagihan(BookingSesi b) {
        return Perhitungan.totalTagihan(b, perpanjanganRepo.findByBooking_IdBooking(b.getIdBooking()));
    }

    private void ubahStatusUnit(UnitKonsol unit, String status) {
        if (unit == null) return;
        unit.setStatusUnit(status);
        unitRepo.save(unit);
    }

    private static String akar(DataIntegrityViolationException e) {
        String m = e.getMostSpecificCause().getMessage();
        return m == null ? "aturan database menolak perubahan." : m;
    }

    private static String rapikan(String nilai) {
        if (nilai == null) return null;
        String t = nilai.trim();
        return t.isEmpty() ? null : t;
    }
}
