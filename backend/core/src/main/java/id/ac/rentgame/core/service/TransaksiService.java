package id.ac.rentgame.core.service;

import id.ac.rentgame.core.domain.JaminanSewa;
import id.ac.rentgame.core.domain.PerpanjanganSewa;
import id.ac.rentgame.core.repository.JaminanSewaRepository;
import id.ac.rentgame.core.repository.PerpanjanganSewaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Baca data transaksi pendukung: jaminan sewa (khusus Bawa Pulang) dan
 * riwayat perpanjangan. Read-only, memakai JOIN FETCH di repository sehingga
 * relasi booking/member/unit sudah termuat saat dirender Thymeleaf.
 */
@Service
@Transactional(readOnly = true)
public class TransaksiService {

    private final JaminanSewaRepository jaminanRepo;
    private final PerpanjanganSewaRepository perpanjanganRepo;

    public TransaksiService(JaminanSewaRepository jaminanRepo,
                            PerpanjanganSewaRepository perpanjanganRepo) {
        this.jaminanRepo = jaminanRepo;
        this.perpanjanganRepo = perpanjanganRepo;
    }

    public List<JaminanSewa> jaminan() { return jaminanRepo.semuanya(); }

    public List<PerpanjanganSewa> perpanjangan() { return perpanjanganRepo.semuanya(); }
}
