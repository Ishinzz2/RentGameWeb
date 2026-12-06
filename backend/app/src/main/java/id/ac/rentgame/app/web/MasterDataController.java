package id.ac.rentgame.app.web;

import id.ac.rentgame.core.service.MasterDataService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** A2, A3, A4 — halaman data master (baca). */
@Controller
public class MasterDataController {

    private final MasterDataService master;

    public MasterDataController(MasterDataService master) {
        this.master = master;
    }

    @GetMapping("/members")
    public String member(Model model) {
        model.addAttribute("daftar", master.member());
        model.addAttribute("menuAktif", "member");
        return "member";
    }

    @GetMapping("/units")
    public String unit(Model model) {
        model.addAttribute("daftar", master.unit());
        model.addAttribute("menuAktif", "unit");
        return "unit";
    }

    @GetMapping("/games")
    public String game(Model model) {
        model.addAttribute("daftar", master.game());
        model.addAttribute("menuAktif", "game");
        return "game";
    }
}
