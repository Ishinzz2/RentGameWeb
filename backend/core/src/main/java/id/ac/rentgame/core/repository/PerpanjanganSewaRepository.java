package id.ac.rentgame.core.repository;

import id.ac.rentgame.core.domain.PerpanjanganSewa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface PerpanjanganSewaRepository extends JpaRepository<PerpanjanganSewa, String> {

    @Query("""
           select p from PerpanjanganSewa p
             join fetch p.booking b
             join fetch b.member
            order by p.waktuPengajuan desc
           """)
    List<PerpanjanganSewa> semuanya();

    List<PerpanjanganSewa> findByBooking_IdBooking(String idBooking);

    /**
     * ID perpanjangan terbesar berformat EXT-######## — dasar pembuatan ID
     * otomatis sehingga kasir tidak perlu mengetik ID secara manual.
     */
    @Query("select max(p.idPerpanjangan) from PerpanjanganSewa p where p.idPerpanjangan like 'EXT-%'")
    String idTerakhir();
}
