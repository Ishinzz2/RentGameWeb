package id.ac.rentgame.core.repository;

import id.ac.rentgame.core.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MemberRepository extends JpaRepository<Member, String> {
    List<Member> findAllByOrderByNamaLengkapAsc();
}
