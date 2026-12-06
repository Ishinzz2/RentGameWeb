package id.ac.rentgame.core.repository;

import id.ac.rentgame.core.domain.JaminanSewa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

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
}
