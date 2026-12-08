package id.ac.rentgame.core.service;

import id.ac.rentgame.core.domain.BookingSesi;
import id.ac.rentgame.core.domain.Member;
import id.ac.rentgame.core.dto.FormMember;
import id.ac.rentgame.core.repository.BookingSesiRepository;
import id.ac.rentgame.core.repository.MemberRepository;
import id.ac.rentgame.core.support.AturanBisnisException;
import id.ac.rentgame.core.support.Konstanta;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Operasi tulis Data Master Member (tambah / ubah / hapus) + pembacaan daftar.
 *
 * Dua aturan yang dijaga di sini mencerminkan constraint database:
 *   1. UNIQUE(no_hp) dan UNIQUE(email)  -> pesan ramah, bukan error 500.
 *   2. FOREIGN KEY ON DELETE RESTRICT   -> member yang masih punya booking
 *      tidak boleh dihapus; jumlah booking disebutkan agar kasir tahu sebabnya.
 * Keduanya juga tetap dijaga MySQL, jadi service ini adalah lapisan pesan —
 * bukan pengganti constraint.
 *
 * INDIKATOR AKTIF (A2): member disebut AKTIF bila ia punya booking berstatus
 * `Berjalan` saat ini. Sumbernya query nyata ke tb_booking_sesi, bukan field
 * baru di database — skema tidak menyimpan status aktif.
 */
@Service
public class MemberService {

    private final MemberRepository memberRepo;
    private final BookingSesiRepository bookingRepo;

    public MemberService(MemberRepository memberRepo, BookingSesiRepository bookingRepo) {
        this.memberRepo = memberRepo;
        this.bookingRepo = bookingRepo;
    }

    @Transactional(readOnly = true)
    public List<Member> semua() {
        return memberRepo.findAllByOrderByNamaLengkapAsc();
    }

    /** Pencarian daftar member berdasarkan ID atau nama (tidak peka huruf besar/kecil). */
    @Transactional(readOnly = true)
    public List<Member> cari(String kataKunci) {
        String k = kataKunci == null ? "" : kataKunci.trim().toLowerCase(Locale.ROOT);
        if (k.isEmpty()) return semua();
        List<Member> hasil = new ArrayList<>();
        for (Member m : semua()) {
            boolean cocokId = m.getIdMember() != null
                    && m.getIdMember().toLowerCase(Locale.ROOT).contains(k);
            boolean cocokNama = m.getNamaLengkap() != null
                    && m.getNamaLengkap().toLowerCase(Locale.ROOT).contains(k);
            if (cocokId || cocokNama) hasil.add(m);
        }
        return hasil;
    }

    /**
     * ID member yang sedang menyewa (punya booking `Berjalan`).
     * Dipakai template untuk menyalakan indikator hijau di daftar member.
     */
    @Transactional(readOnly = true)
    public Set<String> idAktif() {
        Set<String> ids = new HashSet<>();
        for (BookingSesi b : bookingRepo.findByStatus(Konstanta.STATUS_BERJALAN)) {
            if (b.getMember() != null && b.getMember().getIdMember() != null) {
                ids.add(b.getMember().getIdMember());
            }
        }
        return ids;
    }

    @Transactional(readOnly = true)
    public long jumlah() {
        return memberRepo.count();
    }

    @Transactional(readOnly = true)
    public FormMember formUbah(String id) {
        Member m = memberRepo.findById(id)
                .orElseThrow(() -> new AturanBisnisException("Member " + id + " tidak ditemukan."));
        return FormMember.dari(m);
    }

    @Transactional
    public void simpan(FormMember f) {
        String id = rapikan(f.getIdMember());
        if (id == null) throw new AturanBisnisException("ID member wajib diisi.");

        Member m;
        if (f.isModeUbah()) {
            m = memberRepo.findById(id)
                    .orElseThrow(() -> new AturanBisnisException("Member " + id + " tidak ditemukan."));
        } else {
            if (memberRepo.existsById(id)) {
                throw new AturanBisnisException("ID member " + id + " sudah dipakai. Gunakan ID lain.");
            }
            m = new Member();
            m.setIdMember(id);
        }

        m.setNamaLengkap(rapikan(f.getNamaLengkap()));
        m.setNoHp(rapikan(f.getNoHp()));
        m.setEmail(rapikan(f.getEmail()));
        m.setAlamat(rapikan(f.getAlamat()));
        m.setTglDaftar(f.getTglDaftar());

        try {
            memberRepo.saveAndFlush(m);
        } catch (DataIntegrityViolationException e) {
            throw new AturanBisnisException(
                    "Nomor HP atau email sudah dipakai member lain. Periksa kembali data yang diisi.");
        }
    }

    @Transactional
    public void hapus(String id) {
        Member m = memberRepo.findById(id)
                .orElseThrow(() -> new AturanBisnisException("Member " + id + " tidak ditemukan."));

        long dipakai = bookingRepo.countByMember_IdMember(id);
        if (dipakai > 0) {
            throw new AturanBisnisException("Member " + id + " tidak dapat dihapus: masih memiliki "
                    + dipakai + " booking. Hapus atau selesaikan booking tersebut lebih dulu.");
        }

        try {
            memberRepo.delete(m);
            memberRepo.flush();
        } catch (DataIntegrityViolationException e) {
            throw new AturanBisnisException("Member " + id
                    + " masih dipakai data lain sehingga tidak dapat dihapus.");
        }
    }

    /** String kosong/spasi dianggap tidak diisi (NULL), sesuai kolom nullable P1/P2. */
    private static String rapikan(String nilai) {
        if (nilai == null) return null;
        String t = nilai.trim();
        return t.isEmpty() ? null : t;
    }
}
