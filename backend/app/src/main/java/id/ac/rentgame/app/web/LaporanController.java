package id.ac.rentgame.app.web;

import id.ac.rentgame.core.service.LaporanService;
import id.ac.rentgame.core.support.Format;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;

/**
 * A8, A9 - Laporan Pendapatan & Denda, Laporan Inventaris & Game.
 *
 * PERIODE (A8 v2): parameter `periode` menerima hari | bulan | tahun | semua.
 * Nilai tak dikenal dinormalisasi ke `tahun` oleh service, jadi URL sembarang
 * tidak pernah menghasilkan error 500. Halaman cetak menerima parameter yang
 * sama supaya angka di layar dan di kertas selalu identik.
 */
@Controller
public class LaporanController {

    private final LaporanService laporan;

    public LaporanController(LaporanService laporan) {
        this.laporan = laporan;
    }

    @GetMapping("/reports/revenue")
    public String pendapatan(@RequestParam(name = "periode", required = false) String periode,
                             Model model) {
        model.addAttribute("r", laporan.pendapatan(periode));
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

    /** Halaman cetak A4 — figma.figcraft `Proto/A8 Cetak Pendapatan`. */
    @GetMapping("/reports/revenue/cetak")
    public String pendapatanCetak(@RequestParam(name = "periode", required = false) String periode,
                                  Model model) {
        model.addAttribute("r", laporan.pendapatan(periode));
        model.addAttribute("dicetak", Format.tanggalJam(LocalDateTime.now()));
        return "revenue-cetak";
    }

    /** Halaman cetak A4 — figma.figcraft `Admin/Laporan/Inventaris-Cetak`. */
    @GetMapping("/reports/inventory/cetak")
    public String inventarisCetak(Model model) {
        var baris = laporan.inventaris();
        var game = laporan.game();

        long tersedia = 0, dipakai = 0, maintenance = 0;
        for (var b : baris) {
            String s = b.getUnit().getStatusUnit();
            if ("Tersedia".equals(s)) tersedia++;
            else if ("Dipakai".equals(s)) dipakai++;
            else if ("Maintenance".equals(s)) maintenance++;
        }

        model.addAttribute("baris", baris);
        model.addAttribute("game", game);
        model.addAttribute("jumlahUnit", baris.size());
        model.addAttribute("jumlahTersedia", tersedia);
        model.addAttribute("jumlahDipakai", dipakai);
        model.addAttribute("jumlahMaintenance", maintenance);
        model.addAttribute("jumlahGame", game.size());
        model.addAttribute("dicetak", Format.tanggalJam(LocalDateTime.now()));
        return "inventory-cetak";
    }
}
