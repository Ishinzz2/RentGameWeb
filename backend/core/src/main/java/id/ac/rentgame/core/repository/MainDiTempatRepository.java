package id.ac.rentgame.core.repository;

import id.ac.rentgame.core.domain.MainDiTempat;
import org.springframework.data.jpa.repository.JpaRepository;

/** Detail transaksi Main Di Tempat (tb_main_di_tempat, V5-4). Kunci = id_booking. */
public interface MainDiTempatRepository extends JpaRepository<MainDiTempat, String> {
}
