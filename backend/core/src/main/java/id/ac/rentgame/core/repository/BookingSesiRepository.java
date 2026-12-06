package id.ac.rentgame.core.repository;

import id.ac.rentgame.core.domain.BookingSesi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

/**
 * Query memakai JOIN FETCH agar template Thymeleaf dapat membaca
 * booking.member / booking.unit tanpa LazyInitializationException.
 */
public interface BookingSesiRepository extends JpaRepository<BookingSesi, String> {

    @Query("""
           select b from BookingSesi b
             join fetch b.member
             join fetch b.unit
            order by b.tglMain desc, b.jamMulai desc
           """)
    List<BookingSesi> semuanya();

    @Query("""
           select b from BookingSesi b
             join fetch b.member
             join fetch b.unit
            where b.statusBooking = :status
            order by b.jamMulai asc
           """)
    List<BookingSesi> findByStatus(String status);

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
    java.util.Optional<BookingSesi> cariLengkap(@org.springframework.data.repository.query.Param("id") String id);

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
            order by b.tglMain desc, b.jamMulai desc
           """)
    List<BookingSesi> cariMilikMember(@org.springframework.data.repository.query.Param("idMember") String idMember);

    /** Dipakai penjaga hapus unit konsol (mencerminkan FK ON DELETE RESTRICT). */
    long countByUnit_IdUnit(String idUnit);

    /**
     * ID booking terbesar berformat BKG-######## — dasar pembuatan ID otomatis
     * pada portal Member (desain M3: "ID Booking dibuat otomatis saat dikirim").
     */
    @Query("select max(b.idBooking) from BookingSesi b where b.idBooking like 'BKG-%'")
    String idTerakhir();
}
