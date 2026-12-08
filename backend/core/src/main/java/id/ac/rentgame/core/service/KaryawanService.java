package id.ac.rentgame.core.service;

import id.ac.rentgame.core.domain.Karyawan;
import id.ac.rentgame.core.dto.FormKaryawan;
import id.ac.rentgame.core.repository.BookingSesiRepository;
import id.ac.rentgame.core.repository.KaryawanRepository;
import id.ac.rentgame.core.support.AturanBisnisException;
import id.ac.rentgame.core.support.KataSandi;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Data Master Karyawan (tb_karyawan, V5-1) — pemegang kendali akun admin.
 *
 * Dua aturan yang dijaga:
 *   1. `username` UNIQUE (dicerminkan constraint database).
 *   2. Minimal satu Admin aktif harus tersisa, supaya sistem tidak terkunci
 *      permanen karena semua akun admin dinonaktifkan atau dihapus.
 * Kata sandi selalu disimpan sebagai hash PBKDF2 (support/KataSandi).
 */
@Service
public class KaryawanService {

    private static final String ROLE_ADMIN = "Admin";
    private static final String ROLE_KASIR = "Kasir";

    private final KaryawanRepository karyawanRepo;
    private final BookingSesiRepository bookingRepo;

    public KaryawanService(KaryawanRepository karyawanRepo, BookingSesiRepository bookingRepo) {
        this.karyawanRepo = karyawanRepo;
        this.bookingRepo = bookingRepo;
    }

    @Transactional(readOnly = true)
    public List<Karyawan> semua() { return karyawanRepo.findAllByOrderByIdKaryawanAsc(); }

    /** Pencarian berdasarkan ID, nama, atau username (tidak peka huruf besar/kecil). */
    @Transactional(readOnly = true)
    public List<Karyawan> cari(String kataKunci) {
        String k = kataKunci == null ? "" : kataKunci.trim().toLowerCase(Locale.ROOT);
        if (k.isEmpty()) return semua();
        return semua().stream()
                .filter(x -> mengandung(x.getIdKaryawan(), k)
                        || mengandung(x.getNamaLengkap(), k)
                        || mengandung(x.getUsername(), k))
                .toList();
    }

    @Transactional(readOnly = true)
    public long jumlah() { return karyawanRepo.count(); }

    @Transactional(readOnly = true)
    public long jumlahAdminAktif() { return karyawanRepo.countByRoleAndStatusAktif(ROLE_ADMIN, Boolean.TRUE); }

    /** Karyawan aktif untuk pilihan "ditangani oleh" pada form booking. */
    @Transactional(readOnly = true)
    public List<Karyawan> aktif() {
        return karyawanRepo.findAllByOrderByNamaLengkapAsc().stream()
                .filter(Karyawan::isAktif)
                .toList();
    }

    @Transactional(readOnly = true)
    public FormKaryawan formUbah(String id) {
        Karyawan k = karyawanRepo.findById(id)
                .orElseThrow(() -> new AturanBisnisException("Karyawan " + id + " tidak ditemukan."));
        return FormKaryawan.dari(k);
    }

    /**
     * Verifikasi kredensial admin/kasir. Mengembalikan karyawan bila cocok.
     * Pesan gagal sengaja umum: tidak membocorkan apakah username atau kata
     * sandi yang salah.
     */
    @Transactional(readOnly = true)
    public Karyawan masuk(String username, String kataSandi) {
        String u = rapikan(username);
        if (u == null || kataSandi == null || kataSandi.isBlank()) {
            throw new AturanBisnisException("Username dan kata sandi wajib diisi.");
        }
        Karyawan k = karyawanRepo.findByUsername(u)
                .orElseThrow(() -> new AturanBisnisException("Username atau kata sandi tidak cocok."));
        if (!KataSandi.cocok(kataSandi, k.getPasswordHash())) {
            throw new AturanBisnisException("Username atau kata sandi tidak cocok.");
        }
        if (!k.isAktif()) {
            throw new AturanBisnisException("Akun " + k.getUsername() + " nonaktif. Hubungi Admin.");
        }
        return k;
    }

    @Transactional
    public void simpan(FormKaryawan f) {
        String id = rapikan(f.getIdKaryawan());
        if (id == null) throw new AturanBisnisException("ID karyawan wajib diisi.");
        String username = rapikan(f.getUsername());
        if (username == null) throw new AturanBisnisException("Username wajib diisi.");

        Karyawan k;
        if (f.isModeUbah()) {
            k = karyawanRepo.findById(id)
                    .orElseThrow(() -> new AturanBisnisException("Karyawan " + id + " tidak ditemukan."));
            if (karyawanRepo.existsByUsernameAndIdKaryawanNot(username, id)) {
                throw new AturanBisnisException("Username " + username + " sudah dipakai karyawan lain.");
            }
        } else {
            if (karyawanRepo.existsById(id)) {
                throw new AturanBisnisException("ID karyawan " + id + " sudah dipakai. Gunakan ID lain.");
            }
            if (karyawanRepo.existsByUsername(username)) {
                throw new AturanBisnisException("Username " + username + " sudah dipakai. Gunakan username lain.");
            }
            k = new Karyawan();
            k.setIdKaryawan(id);
        }

        String sandi = rapikan(f.getKataSandi());
        if (!f.isModeUbah() && sandi == null) {
            throw new AturanBisnisException("Kata sandi wajib diisi untuk karyawan baru.");
        }
        if (sandi != null) {
            if (sandi.length() < 6) {
                throw new AturanBisnisException("Kata sandi minimal 6 karakter.");
            }
            k.setPasswordHash(KataSandi.hash(sandi));
        }

        String role = ROLE_ADMIN.equals(f.getRole()) ? ROLE_ADMIN : ROLE_KASIR;
        boolean aktifBaru = !Boolean.FALSE.equals(f.getStatusAktif());

        // Penjaga: jangan sampai tidak ada Admin aktif yang tersisa.
        if (f.isModeUbah() && ROLE_ADMIN.equals(k.getRole()) && (!ROLE_ADMIN.equals(role) || !aktifBaru)) {
            if (jumlahAdminAktif() <= 1 && k.isAktif()) {
                throw new AturanBisnisException("Ini satu-satunya Admin aktif. "
                        + "Angkat Admin lain atau aktifkan Admin lain sebelum mengubah akun ini.");
            }
        }

        k.setNamaLengkap(rapikan(f.getNamaLengkap()));
        k.setUsername(username);
        k.setRole(role);
        k.setNoHp(rapikan(f.getNoHp()));
        k.setStatusAktif(aktifBaru);
        k.setTglMasuk(f.getTglMasuk() == null ? LocalDate.now() : f.getTglMasuk());

        try {
            karyawanRepo.saveAndFlush(k);
        } catch (DataIntegrityViolationException e) {
            throw new AturanBisnisException("Karyawan ditolak database. Periksa username dan data yang diisi.");
        }
    }

    @Transactional
    public void hapus(String id) {
        Karyawan k = karyawanRepo.findById(id)
                .orElseThrow(() -> new AturanBisnisException("Karyawan " + id + " tidak ditemukan."));

        if (ROLE_ADMIN.equals(k.getRole()) && k.isAktif() && jumlahAdminAktif() <= 1) {
            throw new AturanBisnisException("Karyawan " + id + " adalah satu-satunya Admin aktif "
                    + "sehingga tidak dapat dihapus.");
        }

        long dipakai = bookingRepo.countByIdKaryawan(id);
        if (dipakai > 0) {
            throw new AturanBisnisException("Karyawan " + id + " tidak dapat dihapus: tercatat pada "
                    + dipakai + " booking. Nonaktifkan akun ini sebagai gantinya.");
        }

        try {
            karyawanRepo.delete(k);
            karyawanRepo.flush();
        } catch (DataIntegrityViolationException e) {
            throw new AturanBisnisException("Karyawan " + id
                    + " masih dipakai data lain sehingga tidak dapat dihapus.");
        }
    }

    private static boolean mengandung(String nilai, String kunci) {
        return nilai != null && nilai.toLowerCase(Locale.ROOT).contains(kunci);
    }

    private static String rapikan(String nilai) {
        if (nilai == null) return null;
        String t = nilai.trim();
        return t.isEmpty() ? null : t;
    }
}
