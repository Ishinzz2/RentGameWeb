package id.ac.rentgame.app.web;

import id.ac.rentgame.core.service.LaporanService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;

import id.ac.rentgame.core.support.Format;

/** A8, A9 - Laporan Pendapatan & Denda, Laporan Inventaris & Game. */
@Controller
public class LaporanController {

    private final LaporanService laporan;

    public LaporanController(LaporanService laporan) {
        this.laporan = laporan;
    }

    @GetMapping("/reports/revenue")
    public String pendapatan(Model model) {
        model.addAttribute("r", laporan.pendapatan());
        model.addAttribute("dicetak", Format.tanggalJam(LocalDateTime.now()));
        model.addAttribute("menuAktif", "pendapatan");
        return "revenue";
    }

    @GetMapping("/reports/inventory")
    public String inventaris(Model model) {
        model.addAttribute("baris", laporan.inventaris());
        model.addAttribute("game", laporan.game());
        model.addAttribute("dicetak", Format.tanggalJam(LocalDateTime.now()));
        model.addAttribute("menuAktif", "inventaris");
        return "inventory";
    }
}
