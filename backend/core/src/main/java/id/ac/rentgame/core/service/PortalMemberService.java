package id.ac.rentgame.core.service;

import id.ac.rentgame.core.domain.BookingSesi;
import id.ac.rentgame.core.domain.KatalogGame;
import id.ac.rentgame.core.domain.Member;
import id.ac.rentgame.core.domain.UnitKonsol;
import id.ac.rentgame.core.dto.FormBooking;
import id.ac.rentgame.core.dto.FormMember;
import id.ac.rentgame.core.repository.BookingSesiRepository;
import id.ac.rentgame.core.repository.KatalogGameRepository;
import id.ac.rentgame.core.repository.MemberRepository;
import id.ac.rentgame.core.repository.PerpanjanganSewaRepository;
import id.ac.rentgame.core.repository.UnitKonsolRepository;
import id.ac.rentgame.core.support.AturanBisnisException;
import id.ac.rentgame.core.support.Konstanta;
import id.ac.rentgame.core.support.Perhitungan;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Logika baca portal Member (M0-M5).
 *
 * Portal ini TIDAK melakukan autentikasi. Member diidentifikasi lewat
 * id_member + no_hp yang sudah ada di tb_member (desain M0), lalu id-nya
 * disimpan pada sesi web oleh controller. Aturan bisnis tetap di lapisan
 * service/DB: member tidak dapat mencatat jaminan, tidak dapat memperpanjang,
 * dan hanya dapat membatalkan booking berstatus Menunggu.
 */
@Service
@Transactional(readOnly = true)
public class PortalMemberService {

    private final MemberRepository memberRepo;
    private final UnitKonsolRepository unitRepo;
    private final KatalogGameRepository gameRepo;
    private final BookingSesiRepository bookingRepo;
    private final PerpanjanganSewaRepository perpanjanganRepo;

    public PortalMemberService(MemberRepository memberRepo,
                               UnitKonsolRepository unitRepo,
                               KatalogGameRepository gameRepo,
                               BookingSesiRepository bookingRepo,
                               PerpanjanganSewaRepository perpanjanganRepo) {
        this.memberRepo = memberRepo;
        this.unitRepo = unitRepo;
        this.gameRepo = gameRepo;
        this.bookingRepo = bookingRepo;
        this.perpanjanganRepo = perpanjanganRepo;
    }

    // ------------------------------------------------------------------ masuk

    /** Cocokkan id_member + no_hp. Bukan autentikasi: hanya pencocokan data. */
    public Member cocokkan(String idMember, String noHp) {
        String id = rapikan(idMember);
        String hp = rapikan(noHp);
        if (id == null || hp == null) {
            throw new AturanBisnisException("ID member dan nomor HP wajib diisi.");
        }
        Member m = memberRepo.findById(id)
                .orElseThrow(() -> new AturanBisnisException("Member " + id + " tidak terdaftar."));
        if (!hp.equals(m.getNoHp())) {
            throw new AturanBisnisException("Nomor HP tidak cocok dengan member " + id + ".");
        }
        return m;
    }

    /**
     * Masuk tanpa kredensial (v3): member memilih dirinya dari daftar member
     * terdaftar. Tidak ada pencocokan nomor HP / kata sandi / OTP.
     */
    public Member pilih(String idMember) {
        String id = rapikan(idMember);
        if (id == null) {
            throw new AturanBisnisException("Pilih member terlebih dahulu.");
        }
        return memberRepo.findById(id)
                .orElseThrow(() -> new AturanBisnisException("Member " + id + " tidak terdaftar."));
    }

    /** Daftar member untuk dropdown "Masuk sebagai" (tanpa kredensial). */
    public List<Member> daftarMember() {
        return memberRepo.findAllByOrderByNamaLengkapAsc();
    }

    public Member member(String idMember) {
        return memberRepo.findById(idMember)
                .orElseThrow(() -> new AturanBisnisException("Member " + idMember + " tidak ditemukan."));
    }

    /**
     * ID booking berikutnya: BKG-######## (12 karakter, sesuai kolom id_booking).
     * Berbasis ID terbesar yang ada di database, bukan penghitung di memori.
     */
    public String idBookingBaru() {
        String terakhir = bookingRepo.idTerakhir();
        int nomor = 20260001;
        if (terakhir != null && terakhir.length() > 4) {
            try {
                nomor = Integer.parseInt(terakhir.substring(4)) + 1;
            } catch (NumberFormatException abaikan) {
                nomor = 20260001;
            }
        }
        return String.format("BKG-%08d", nomor);
    }

    // ---------------------------------------------------------------- beranda

    /** Booking milik member, sudah dilengkapi nilai turunan (batas kembali, total). */
    public List<BookingSesi> bookingSaya(String idMember) {
        List<BookingSesi> daftar = bookingRepo.cariMilikMember(idMember);
        Map<String, List<id.ac.rentgame.core.domain.PerpanjanganSewa>> peta = new HashMap<>();
        for (var p : perpanjanganRepo.semuanya()) {
            peta.computeIfAbsent(p.getBooking().getIdBooking(), k -> new ArrayList<>()).add(p);
        }
        var sekarang = java.time.LocalDateTime.now();
        for (BookingSesi b : daftar) {
            var riwayat = peta.getOrDefault(b.getIdBooking(), List.of());
            b.setJadwalSelesaiAwal(Perhitungan.jadwalSelesaiAwal(b));
            b.setTotalPerpanjangan(Perhitungan.totalBiayaPerpanjangan(riwayat));
            b.setTotalDurasiPerpanjangan(Perhitungan.totalDurasiPerpanjangan(riwayat));
            b.setTotalTagihanSesi(Perhitungan.totalTagihan(b, riwayat));
            if (b.getJadwalSelesaiAwal() != null) {
                b.setBatasKembaliEfektif(b.getJadwalSelesaiAwal().plusHours(b.getTotalDurasiPerpanjangan()));
                b.setSisaMenit(java.time.Duration.between(sekarang, b.getBatasKembaliEfektif()).toMinutes());
            }
        }
        return daftar;
    }

    /** Sesi yang sedang berjalan / bawa pulang milik member (Card/SesiAktif). */
    public BookingSesi sesiAktif(String idMember) {
        for (BookingSesi b : bookingSaya(idMember)) {
            if (Konstanta.STATUS_BERJALAN.equals(b.getStatusBooking())) return b;
        }
        return null;
    }

    /**
     * Unit siap dipakai — angka yang dipakai kartu "bilik siap dipakai".
     * Dataset v2: 2 bilik (0 VIP, 2 Reguler).
     */
    public List<UnitKonsol> unitTersedia() {
        List<UnitKonsol> hasil = new ArrayList<>();
        for (UnitKonsol u : unitRepo.findAllByOrderByIdUnitAsc()) {
            if (Konstanta.UNIT_TERSEDIA.equals(u.getStatusUnit())) hasil.add(u);
        }
        return hasil;
    }

    public long jumlahUnitTersediaVip() {
        return unitTersedia().stream().filter(u -> Konstanta.BILIK_VIP.equals(u.getTipeBilik())).count();
    }

    public long jumlahUnitTersediaReguler() {
        return unitTersedia().stream().filter(u -> !Konstanta.BILIK_VIP.equals(u.getTipeBilik())).count();
    }

    // ---------------------------------------------------------------- katalog

    public List<UnitKonsol> semuaUnit() { return unitRepo.findAllByOrderByIdUnitAsc(); }

    public List<KatalogGame> semuaGame() { return gameRepo.findAllByOrderByIdGameAsc(); }

    /** Game per unit untuk halaman Katalog (satu unit bisa banyak judul). */
    public Map<String, List<KatalogGame>> gamePerUnit() {
        Map<String, List<KatalogGame>> peta = new HashMap<>();
        for (KatalogGame g : semuaGame()) {
            if (g.getUnit() == null) continue;
            peta.computeIfAbsent(g.getUnit().getIdUnit(), k -> new ArrayList<>()).add(g);
        }
        return peta;
    }

    // ------------------------------------------------------------ profil

    public FormMember formProfil(String idMember) {
        return FormMember.dari(member(idMember));
    }

    private static String rapikan(String nilai) {
        if (nilai == null) return null;
        String t = nilai.trim();
        return t.isEmpty() ? null : t;
    }
}
