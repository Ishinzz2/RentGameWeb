package id.ac.rentgame.core.service;

import id.ac.rentgame.core.domain.KatalogGame;
import id.ac.rentgame.core.domain.Member;
import id.ac.rentgame.core.domain.UnitKonsol;
import id.ac.rentgame.core.repository.KatalogGameRepository;
import id.ac.rentgame.core.repository.MemberRepository;
import id.ac.rentgame.core.repository.UnitKonsolRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Baca data master (member, unit konsol, katalog game) — read-only. */
@Service
@Transactional(readOnly = true)
public class MasterDataService {

    private final MemberRepository memberRepo;
    private final UnitKonsolRepository unitRepo;
    private final KatalogGameRepository gameRepo;

    public MasterDataService(MemberRepository memberRepo,
                             UnitKonsolRepository unitRepo,
                             KatalogGameRepository gameRepo) {
        this.memberRepo = memberRepo;
        this.unitRepo = unitRepo;
        this.gameRepo = gameRepo;
    }

    public List<Member> member() { return memberRepo.findAllByOrderByNamaLengkapAsc(); }

    public List<UnitKonsol> unit() { return unitRepo.findAllByOrderByIdUnitAsc(); }

    public List<KatalogGame> game() { return gameRepo.findAllByOrderByIdGameAsc(); }
}
