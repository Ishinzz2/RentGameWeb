package id.ac.rentgame.core.service;

import id.ac.rentgame.core.domain.KatalogGame;
import id.ac.rentgame.core.domain.UnitKonsol;
import id.ac.rentgame.core.dto.FormGame;
import id.ac.rentgame.core.repository.KatalogGameRepository;
import id.ac.rentgame.core.repository.UnitKonsolRepository;
import id.ac.rentgame.core.support.AturanBisnisException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Data Master Katalog Game + filter katalog (A4).
 *
 * Constraint UNIQUE(id_unit, judul_game) dijaga di sini agar pengguna melihat
 * pesan jelas ("judul sudah terdaftar pada unit tersebut") alih-alih error
 * duplikat dari MySQL.
 *
 * FILTER (bukan SORT): lima kriteria yang diminta desain — idGame, unit, judul,
 * genre, rating usia. Semua bersifat "mengandung" (contains) dan tidak peka
 * huruf besar/kecil; nilai kosong berarti kriteria tersebut tidak dipakai.
 * Penyaringan dilakukan atas hasil query nyata, jadi tidak ada data karangan.
 */
@Service
public class GameService {

    private final KatalogGameRepository gameRepo;
    private final UnitKonsolRepository unitRepo;

    public GameService(KatalogGameRepository gameRepo, UnitKonsolRepository unitRepo) {
        this.gameRepo = gameRepo;
        this.unitRepo = unitRepo;
    }

    @Transactional(readOnly = true)
    public List<KatalogGame> semua() { return gameRepo.findAllByOrderByIdGameAsc(); }

    /** Filter katalog: idGame, unit, judul, genre, rating (semua opsional). */
    @Transactional(readOnly = true)
    public List<KatalogGame> cari(String idGame, String idUnit, String judul, String genre, String rating) {
        String fId = kunci(idGame);
        String fUnit = kunci(idUnit);
        String fJudul = kunci(judul);
        String fGenre = kunci(genre);
        String fRating = kunci(rating);

        if (fId.isEmpty() && fUnit.isEmpty() && fJudul.isEmpty() && fGenre.isEmpty() && fRating.isEmpty()) {
            return semua();
        }

        List<KatalogGame> hasil = new ArrayList<>();
        for (KatalogGame g : semua()) {
            if (!fId.isEmpty() && !mengandung(g.getIdGame(), fId)) continue;
            if (!fUnit.isEmpty() && !mengandung(g.getUnit() == null ? null : g.getUnit().getIdUnit(), fUnit)) continue;
            if (!fJudul.isEmpty() && !mengandung(g.getJudulGame(), fJudul)) continue;
            if (!fGenre.isEmpty() && !mengandung(g.getGenre(), fGenre)) continue;
            if (!fRating.isEmpty() && !mengandung(g.getRatingUsia(), fRating)) continue;
            hasil.add(g);
        }
        return hasil;
    }

    @Transactional(readOnly = true)
    public List<UnitKonsol> pilihanUnit() { return unitRepo.findAllByOrderByIdUnitAsc(); }

    @Transactional(readOnly = true)
    public FormGame formUbah(String id) {
        KatalogGame g = gameRepo.findById(id)
                .orElseThrow(() -> new AturanBisnisException("Game " + id + " tidak ditemukan."));
        return FormGame.dari(g);
    }

    @Transactional
    public void simpan(FormGame f) {
        String id = rapikan(f.getIdGame());
        if (id == null) throw new AturanBisnisException("ID game wajib diisi.");

        UnitKonsol unit = unitRepo.findById(f.getIdUnit())
                .orElseThrow(() -> new AturanBisnisException("Unit " + f.getIdUnit() + " tidak ditemukan."));

        String judul = rapikan(f.getJudulGame());

        KatalogGame g;
        if (f.isModeUbah()) {
            g = gameRepo.findById(id)
                    .orElseThrow(() -> new AturanBisnisException("Game " + id + " tidak ditemukan."));
            if (gameRepo.existsByUnit_IdUnitAndJudulGameAndIdGameNot(unit.getIdUnit(), judul, id)) {
                throw new AturanBisnisException("Judul \"" + judul + "\" sudah terdaftar pada unit "
                        + unit.getIdUnit() + ". Gunakan judul lain.");
            }
        } else {
            if (gameRepo.existsById(id)) {
                throw new AturanBisnisException("ID game " + id + " sudah dipakai. Gunakan ID lain.");
            }
            if (gameRepo.existsByUnit_IdUnitAndJudulGame(unit.getIdUnit(), judul)) {
                throw new AturanBisnisException("Judul \"" + judul + "\" sudah terdaftar pada unit "
                        + unit.getIdUnit() + ". Gunakan judul lain.");
            }
            g = new KatalogGame();
            g.setIdGame(id);
        }

        g.setUnit(unit);
        g.setJudulGame(judul);
        g.setGenre(rapikan(f.getGenre()));
        g.setRatingUsia(rapikan(f.getRatingUsia()));

        try {
            gameRepo.saveAndFlush(g);
        } catch (DataIntegrityViolationException e) {
            throw new AturanBisnisException("Data game ditolak database. Periksa unit dan judul yang dipilih.");
        }
    }

    @Transactional
    public void hapus(String id) {
        KatalogGame g = gameRepo.findById(id)
                .orElseThrow(() -> new AturanBisnisException("Game " + id + " tidak ditemukan."));
        try {
            gameRepo.delete(g);
            gameRepo.flush();
        } catch (DataIntegrityViolationException e) {
            throw new AturanBisnisException("Game " + id + " masih dipakai data lain sehingga tidak dapat dihapus.");
        }
    }

    private static String kunci(String nilai) {
        return nilai == null ? "" : nilai.trim().toLowerCase(Locale.ROOT);
    }

    private static boolean mengandung(String nilai, String kunci) {
        return nilai != null && nilai.toLowerCase(Locale.ROOT).contains(kunci);
    }

    private static String rapikan(String nilai) {
        if (nilai == null) return null;
        String t = nilai.trim();
        return t.isEmpty() ? null : t;
    }
}
