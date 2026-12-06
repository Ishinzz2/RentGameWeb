package id.ac.rentgame.core.repository;

import id.ac.rentgame.core.domain.UnitKonsol;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UnitKonsolRepository extends JpaRepository<UnitKonsol, String> {
    List<UnitKonsol> findAllByOrderByIdUnitAsc();
    long countByStatusUnit(String statusUnit);
    long countByTipeBilikAndStatusUnit(String tipeBilik, String statusUnit);
}
