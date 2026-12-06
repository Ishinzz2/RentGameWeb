package id.ac.rentgame.core.repository;

import id.ac.rentgame.core.domain.KatalogGame;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface KatalogGameRepository extends JpaRepository<KatalogGame, String> {
    List<KatalogGame> findAllByOrderByIdGameAsc();
    List<KatalogGame> findByUnit_IdUnitOrderByJudulGameAsc(String idUnit);
    boolean existsByUnit_IdUnitAndJudulGame(String idUnit, String judulGame);
    boolean existsByUnit_IdUnitAndJudulGameAndIdGameNot(String idUnit, String judulGame, String idGame);
}
