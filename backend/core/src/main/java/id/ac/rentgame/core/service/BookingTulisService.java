package id.ac.rentgame.core.service;

import id.ac.rentgame.core.domain.BookingSesi;
import id.ac.rentgame.core.domain.JaminanSewa;
import id.ac.rentgame.core.domain.MainDiTempat;
import id.ac.rentgame.core.domain.Member;
import id.ac.rentgame.core.domain.PerpanjanganSewa;
import id.ac.rentgame.core.domain.Sewa;
import id.ac.rentgame.core.domain.UnitKonsol;
import id.ac.rentgame.core.dto.FormBooking;
import id.ac.rentgame.core.dto.FormTerimaKembali;
import id.ac.rentgame.core.repository.BookingSesiRepository;
import id.ac.rentgame.core.repository.JaminanSewaRepository;
import id.ac.rentgame.core.repository.MainDiTempatRepository;
import id.ac.rentgame.core.repository.MemberRepository;
import id.ac.rentgame.core.repository.PerpanjanganSewaRepository;
import id.ac.rentgame.core.repository.SewaRepository;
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
 * Operasi tulis Booking (SKEMA v5).
 *
 * PERUBAHAN v5 yang dijaga kelas ini:
 *   - `buat()` menulis DUA baris: induk `tb_booking` + anak yang sesuai
 *     jenis_sewa (`tb_sewa` untuk Bawa Pulang, `tb_main_di_tempat` untuk
 *     Di Tempat). Trigger MySQL menolak anak yang tidak cocok.
 *   - `terimaKembali()` menulis `denda_overtime` ke tabel ANAK, bukan induk.
 *   - `waktu_mulai` (DATETIME) menggantikan pasangan tgl_main + jam_mulai.
 *
 * Urutan operasi Bawa Pulang tetap: selesaikan & flush jaminan LEBIH DULU,
 * baru ubah status_booking — kalau dibalik, trg_booking_before_update menolak.
 */
@Service
public class BookingTulisService {

    private final BookingSesiRepository bookingRepo;
    private final MemberRepository memberRepo;
    private final UnitKonsolRepository unitRepo;
    private final JaminanSewaRepository jaminanRepo;
    private final PerpanjanganSewaRepository perpanjanganRepo;
    private final SewaRepository sewaRepo;
    private final MainDiTempatRepository mainRepo;

    public BookingTulisService(BookingSesiRepository bookingRepo,
                               MemberRepository memberRepo,
                               UnitKonsolRepository unitRepo,
                               JaminanSewaRepository jaminanRepo,
                               PerpanjanganSewaRepository perpanjanganRepo,
                               SewaRepository sewaRepo,
                               MainDiTempatRepository mainRepo) {
        this.bookingRepo = bookingRepo;
        this.memberRepo = memberRepo;
        this.unitRepo = unitRepo;
        this.jaminanRepo = jaminanRepo;
        this.perpanjanganRepo = perpanjanganRepo;
        this.sewaRepo = sewaRepo;
        this.mainRepo = mainRepo;
    }

    // ------------------------------------------------------------------ buat

    @Transactional
    public void buat(FormBooking f) {
        buat(f, null);
    }

    /** `idKaryawan` dicatat sebagai jejak kasir/admin yang membuat booking (V5-5). */
    @Transactional
    public void buat(FormBooking f, String idKaryawan) {
        String id = rapikan(f.getIdBooking());
        if (id == null) throw new AturanBisnisException("ID booking wajib diisi.");
        if (bookingRepo.existsById(id)) {
            throw new AturanBisnisException("ID booking " + id + " sudah dipakai. Gunakan ID lain.");
        }
        if (f.getWaktuMulai() == null) {
            throw new AturanBisnisException("Waktu mulai wajib diisi (tanggal dan jam).");
        }

        Member member = memberRepo.findById(f.getIdMember())
                .orElseThrow(() -> new AturanBisnisException("Member " + f.getIdMember() + " tidak ditemukan."));

        UnitKonsol unit = unitRepo.findById(f.getIdUnit())
                .orElseThrow(() -> new AturanBisnisException("Unit " + f.getIdUnit() + " tidak ditemukan."));
        if (Konstanta.UNIT_MAINTENANCE.equals(unit.getStatusUnit())) {
            throw new AturanBisnisException("Unit " + unit.getIdUnit()
                    + " sedang Maintenance sehingga tidak dapat dibooking.");
        }
        if (Konstanta.UNIT_DIPAKAI.equals(unit.getStatusUnit())) {
            throw new AturanBisnisException("Unit " + unit.getIdUnit()
                    + " sedang Dipakai pada sesi lain. Pilih unit berstatus Tersedia "
                    + "atau selesaikan sesi yang berjalan lebih dulu.");
        }

        String jenis = Konstanta.JENIS_BAWA_PULANG.equals(f.getJenisSewa())
                ? Konstanta.JENIS_BAWA_PULANG : Konstanta.JENIS_DI_TEMPAT;

        int stikJumlah = f.getJumlahStikTambahan() == null ? 0 : f.getJumlahStikTambahan();
        int stikBiaya = f.getBiayaStikTambahan() == null ? 0 : f.getBiayaStikTambahan();

        BookingSesi b = new BookingSesi();
        b.setIdBooking(id);
        b.setMember(member);
        b.setUnit(unit);
        b.setJenisSewa(jenis);
        b.setWaktuMulai(f.getWaktuMulai());
        b.setDurasiJam(f.getDurasiJam());
        b.setTarifPerJamSaatBooking(unit.getTarifPerJam());
        b.setDendaOvertime(0);
        b.setStatusBooking(Konstanta.STATUS_MENUNGGU);
        b.setIdKaryawan(rapikan(idKaryawan));

        try {
            bookingRepo.saveAndFlush(b);

            // Anak transaksi (V5-4) — wajib tepat satu, sesuai jenis_sewa.
            if (Konstanta.JENIS_BAWA_PULANG.equals(jenis)) {
                Sewa s = new Sewa();
                s.setBooking(b);
                s.setJumlahStikTambahan(stikJumlah);
                s.setBiayaStikTambahan(stikBiaya);
                sewaRepo.saveAndFlush(s);
            } else {
                MainDiTempat m = new MainDiTempat();
                m.setBooking(b);
                m.setJumlahStikTambahan(stikJumlah);
                m.setBiayaStikTambahan(stikBiaya);
                m.setNomorBilikSnapshot(unit.getNomorBilik());
                mainRepo.saveAndFlush(m);
            }
        } catch (DataIntegrityViolationException e) {
            throw new AturanBisnisException("Booking ditolak database: " + akar(e));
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
        int denda = f.getDendaOvertime() == null ? 0 : f.getDendaOvertime();

        // 1) Selesaikan jaminan LEBIH DULU (flush) agar trigger mengizinkan Selesai.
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

        // 2) Denda overtime disimpan di tabel ANAK (V5-4), bukan induk.
        simpanDenda(b, denda, sekarang);

        // 3) Tutup sesi.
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

    /** Menulis denda ke tb_sewa / tb_main_di_tempat sesuai jenis sewa. */
    private void simpanDenda(BookingSesi b, int denda, LocalDateTime kapan) {
        if (b.isBawaPulang()) {
            Sewa s = sewaRepo.findById(b.getIdBooking()).orElseGet(() -> {
                Sewa baru = new Sewa();
                baru.setBooking(b);
                return baru;
            });
            s.setDendaOvertime(denda);
            sewaRepo.saveAndFlush(s);
        } else {
            MainDiTempat m = mainRepo.findById(b.getIdBooking()).orElseGet(() -> {
                MainDiTempat baru = new MainDiTempat();
                baru.setBooking(b);
                baru.setNomorBilikSnapshot(b.getUnit() == null ? null : b.getUnit().getNomorBilik());
                return baru;
            });
            m.setDendaOvertime(denda);
            mainRepo.saveAndFlush(m);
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
     * Nilai anak (stik/denda) dan turunan diisi di sini karena template
     * merendernya sebagai teks read-only.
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

        if (b.isBawaPulang()) {
            sewaRepo.findById(b.getIdBooking()).ifPresent(s -> {
                b.setJumlahStikTambahan(s.getJumlahStikTambahan());
                b.setBiayaStikTambahan(s.getBiayaStikTambahan());
                b.setDendaOvertime(s.getDendaOvertime());
            });
        } else {
            mainRepo.findById(b.getIdBooking()).ifPresent(m -> {
                b.setJumlahStikTambahan(m.getJumlahStikTambahan());
                b.setBiayaStikTambahan(m.getBiayaStikTambahan());
                b.setDendaOvertime(m.getDendaOvertime());
            });
        }

        b.setJadwalSelesaiAwal(Perhitungan.jadwalSelesaiAwal(b));
        b.setTotalPerpanjangan(Perhitungan.totalBiayaPerpanjangan(riwayat));
        b.setTotalDurasiPerpanjangan(Perhitungan.totalDurasiPerpanjangan(riwayat));
        b.setTotalTagihanSesi(Perhitungan.totalTagihan(b, riwayat));
        if (b.getJadwalSelesaiAwal() != null) {
            b.setBatasKembaliEfektif(b.getJadwalSelesaiAwal().plusHours(b.getTotalDurasiPerpanjangan()));
            b.setSisaMenit(java.time.Duration.between(LocalDateTime.now(), b.getBatasKembaliEfektif()).toMinutes());
        }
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
