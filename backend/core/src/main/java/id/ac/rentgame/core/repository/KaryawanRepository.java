package id.ac.rentgame.core.repository;

import id.ac.rentgame.core.domain.Karyawan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Akses tb_karyawan (V5-1) — pemegang kendali akun admin/kasir. */
public interface KaryawanRepository extends JpaRepository<Karyawan, String> {

    List<Karyawan> findAllByOrderByIdKaryawanAsc();

    List<Karyawan> findAllByOrderByNamaLengkapAsc();

    Optional<Karyawan> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByUsernameAndIdKaryawanNot(String username, String idKaryawan);

    long countByRoleAndStatusAktif(String role, Boolean statusAktif);
}
