package id.ac.rentgame.app.web;

import id.ac.rentgame.core.service.TransaksiService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** A6, A7 - Jaminan Sewa dan Perpanjangan. */
@Controller
public class TransaksiController {

    private final TransaksiService transaksi;

    public TransaksiController(TransaksiService transaksi) {
        this.transaksi = transaksi;
    }

    @GetMapping("/jaminan")
    public String jaminan(Model model) {
        model.addAttribute("daftar", transaksi.jaminan());
        model.addAttribute("menuAktif", "jaminan");
        return "jaminan";
    }

    @GetMapping("/extend")
    public String extend(Model model) {
        model.addAttribute("daftar", transaksi.perpanjangan());
        model.addAttribute("menuAktif", "extend");
        return "extend";
    }
}
