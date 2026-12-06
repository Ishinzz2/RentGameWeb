package id.ac.rentgame.core.service;

import id.ac.rentgame.core.domain.UnitKonsol;
import id.ac.rentgame.core.dto.FormUnit;
import id.ac.rentgame.core.repository.BookingSesiRepository;
import id.ac.rentgame.core.repository.KatalogGameRepository;
import id.ac.rentgame.core.repository.UnitKonsolRepository;
import id.ac.rentgame.core.support.AturanBisnisException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Operasi tulis Data Master Unit Konsol.
 *
 * Dua child table memakai ON DELETE RESTRICT terhadap tb_unit_konsol:
 * tb_katalog_game dan tb_booking_sesi. Karena itu penghapusan unit ditolak
 * bila unit masih memiliki game atau riwayat booking — pesannya menyebut
 * jumlahnya agar kasir tahu sebabnya, bukan sekadar error 500.
 */
@Service
public class UnitService {

    private final UnitKonsolRepository unitRepo;
    private final KatalogGameRepository gameRepo;
    private final BookingSesiRepository bookingRepo;

    public UnitService(UnitKonsolRepository unitRepo,
                       KatalogGameRepository gameRepo,
                       BookingSesiRepository bookingRepo) {
        this.unitRepo = unitRepo;
        this.gameRepo = gameRepo;
        this.bookingRepo = bookingRepo;
    }

    @Transactional(readOnly = true)
    public List<UnitKonsol> semua() { return unitRepo.findAllByOrderByIdUnitAsc(); }

    @Transactional(readOnly = true)
    public FormUnit formUbah(String id) {
        UnitKonsol u = unitRepo.findById(id)
                .orElseThrow(() -> new AturanBisnisException("Unit " + id + " tidak ditemukan."));
        return FormUnit.dari(u);
    }

    @Transactional
    public void simpan(FormUnit f) {
        String id = rapikan(f.getIdUnit());
        if (id == null) throw new AturanBisnisException("ID unit wajib diisi.");

        UnitKonsol u;
        if (f.isModeUbah()) {
            u = unitRepo.findById(id)
                    .orElseThrow(() -> new AturanBisnisException("Unit " + id + " tidak ditemukan."));
        } else {
            if (unitRepo.existsById(id)) {
                throw new AturanBisnisException("ID unit " + id + " sudah dipakai. Gunakan ID lain.");
            }
            u = new UnitKonsol();
            u.setIdUnit(id);
        }

        u.setNamaKonsol(rapikan(f.getNamaKonsol()));
        u.setNomorBilik(rapikan(f.getNomorBilik()));
        u.setTipeBilik(f.getTipeBilik());
        u.setTarifPerJam(f.getTarifPerJam());
        u.setJumlahStikBawaan(f.getJumlahStikBawaan());
        u.setStatusUnit(f.getStatusUnit());

        try {
            unitRepo.saveAndFlush(u);
        } catch (DataIntegrityViolationException e) {
            throw new AturanBisnisException(
                    "Data unit ditolak database. Periksa tarif (> 0), jumlah stik (>= 0), dan tipe/status yang dipilih.");
        }
    }

    @Transactional
    public void hapus(String id) {
        UnitKonsol u = unitRepo.findById(id)
                .orElseThrow(() -> new AturanBisnisException("Unit " + id + " tidak ditemukan."));

        long game = gameRepo.findByUnit_IdUnitOrderByJudulGameAsc(id).size();
        long booking = bookingRepo.countByUnit_IdUnit(id);
        if (game > 0 || booking > 0) {
            throw new AturanBisnisException("Unit " + id + " tidak dapat dihapus: masih terhubung dengan "
                    + game + " judul game dan " + booking + " booking. Pindahkan atau hapus data terkait lebih dulu.");
        }

        try {
            unitRepo.delete(u);
            unitRepo.flush();
        } catch (DataIntegrityViolationException e) {
            throw new AturanBisnisException("Unit " + id + " masih dipakai data lain sehingga tidak dapat dihapus.");
        }
    }

    private static String rapikan(String nilai) {
        if (nilai == null) return null;
        String t = nilai.trim();
        return t.isEmpty() ? null : t;
    }
}
