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

    /**
     * Halaman cetak A4 — figma.figcraft `Admin/Laporan/Pendapatan-Cetak`
     * (794x1123, padding 48). Halaman ini putih bersih, tanpa sidebar/topbar:
     * chrome aplikasi disembunyikan lewat @media print dan tombol "Cetak".
     */
    @GetMapping("/reports/revenue/cetak")
    public String pendapatanCetak(Model model) {
        model.addAttribute("r", laporan.pendapatan());
        model.addAttribute("dicetak", Format.tanggalJam(LocalDateTime.now()));
        return "revenue-cetak";
    }

    /** Halaman cetak A4 — figma.figcraft `Admin/Laporan/Inventaris-Cetak`. */
    @GetMapping("/reports/inventory/cetak")
    public String inventarisCetak(Model model) {
        var baris = laporan.inventaris();
        var game = laporan.game();

        // SummaryBox halaman cetak: seluruh angka dihitung dari data nyata,
        // tidak ada angka statis di template (aturan CONTRIBUTING §6 butir 5).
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
