package id.ac.rentgame.app.web;

import id.ac.rentgame.core.service.DashboardService;
import id.ac.rentgame.core.service.RingkasanDashboard;
import id.ac.rentgame.core.support.Format;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;

/**
 * A1 — Dashboard Operasional.
 *
 * Seluruh angka berasal dari DashboardService (query ke MySQL nyata), bukan
 * angka statis di template. Template hanya memformat tampilan.
 */
@Controller
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        RingkasanDashboard r = dashboardService.ringkas();
        model.addAttribute("ringkasan", r);
        model.addAttribute("sekarang", Format.tanggalJam(LocalDateTime.now()));
        model.addAttribute("menuAktif", "dashboard");
        return "dashboard";
    }
}
