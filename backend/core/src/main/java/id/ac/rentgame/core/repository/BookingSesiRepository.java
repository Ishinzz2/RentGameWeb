package id.ac.rentgame.core.repository;

import id.ac.rentgame.core.domain.BookingSesi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Query memakai JOIN FETCH agar template Thymeleaf dapat membaca
 * booking.member / booking.unit tanpa LazyInitializationException
 * (open-in-view = false).
 *
 * SKEMA v5:
 *   - Tabel induk bernama `tb_booking` (entity BookingSesi tetap, nama kelas
 *     dipertahankan agar seluruh service/template tidak perlu diubah serentak).
 *   - `tgl_main` + `jam_mulai` DIGABUNG menjadi `waktu_mulai`, sehingga seluruh
 *     pengurutan & filter yang dulu memakai dua kolom kini memakai satu kolom.
 *   - `jumlah_stik_tambahan` / `biaya_stik_tambahan` / `denda_overtime` pindah
 *     ke tabel anak; nilainya diisi BookingService, bukan di-query di sini.
 */
public interface BookingSesiRepository extends JpaRepository<BookingSesi, String> {

    @Query("""
           select b from BookingSesi b
             join fetch b.member
             join fetch b.unit
            order by b.waktuMulai desc
           """)
    List<BookingSesi> semuanya();

    @Query("""
           select b from BookingSesi b
             join fetch b.member
             join fetch b.unit
            where b.statusBooking = :status
            order by b.waktuMulai asc
           """)
    List<BookingSesi> findByStatus(@Param("status") String status);

    long countByStatusBooking(String statusBooking);
    long countByJenisSewa(String jenisSewa);

    /**
     * Satu booking lengkap (member + unit) untuk halaman detail/check-out.
     * Wajib JOIN FETCH: open-in-view=false sehingga relasi lazy tidak boleh
     * disentuh di template.
     */
    @Query("""
           select b from BookingSesi b
             join fetch b.member
             join fetch b.unit
            where b.idBooking = :id
           """)
    Optional<BookingSesi> cariLengkap(@Param("id") String id);

    /** Dipakai penjaga hapus member (mencerminkan FK ON DELETE RESTRICT). */
    long countByMember_IdMember(String idMember);

    /**
     * Seluruh booking milik satu member (portal Member: Beranda & Booking Saya).
     * JOIN FETCH wajib karena open-in-view=false.
     */
    @Query("""
           select b from BookingSesi b
             join fetch b.member
             join fetch b.unit
            where b.member.idMember = :idMember
            order by b.waktuMulai desc
           """)
    List<BookingSesi> cariMilikMember(@Param("idMember") String idMember);

    /** Dipakai penjaga hapus unit konsol (mencerminkan FK ON DELETE RESTRICT). */
    long countByUnit_IdUnit(String idUnit);

    /**
     * ID booking terbesar berformat BKG-######## — dasar pembuatan ID otomatis
     * pada portal Member (desain M3: "ID Booking dibuat otomatis saat dikirim").
     */
    @Query("select max(b.idBooking) from BookingSesi b where b.idBooking like 'BKG-%'")
    String idTerakhir();

    /** Booking yang ditangani seorang karyawan (jejak audit V5-5). */
    long countByIdKaryawan(String idKaryawan);
}
