package id.ac.rentgame.core.repository;

import id.ac.rentgame.core.domain.JaminanSewa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * SKEMA v5: PRIMARY KEY tb_jaminan_sewa adalah `nomor_identitas`
 * (id_jaminan sudah dihapus), jadi tipe ID repository tetap String tetapi
 * nilainya nomor identitas / nomor kuitansi deposit.
 */
public interface JaminanSewaRepository extends JpaRepository<JaminanSewa, String> {

    @Query("""
           select j from JaminanSewa j
             join fetch j.booking b
             join fetch b.member
             join fetch b.unit
            order by j.waktuSerah desc
           """)
    List<JaminanSewa> semuanya();

    List<JaminanSewa> findByBooking_IdBooking(String idBooking);

    long countByStatusJaminan(String statusJaminan);

    long countByJenisJaminanAndStatusJaminan(String jenisJaminan, String statusJaminan);

    /** Cek keunikan nomor identitas sebelum insert (pesan ramah, bukan error 500). */
    boolean existsByNomorIdentitas(String nomorIdentitas);

    /** Satu jaminan untuk booking + jenis tertentu (dijaga UNIQUE di database). */
    JaminanSewa findByBooking_IdBookingAndJenisJaminan(String idBooking, String jenisJaminan);
}
