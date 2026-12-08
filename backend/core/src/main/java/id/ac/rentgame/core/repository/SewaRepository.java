package id.ac.rentgame.core.repository;

import id.ac.rentgame.core.domain.Sewa;
import org.springframework.data.jpa.repository.JpaRepository;

/** Detail transaksi Bawa Pulang (tb_sewa, V5-4). Kunci = id_booking. */
public interface SewaRepository extends JpaRepository<Sewa, String> {
}
