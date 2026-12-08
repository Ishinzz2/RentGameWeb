package id.ac.rentgame.app.web;

import id.ac.rentgame.core.domain.Karyawan;
import id.ac.rentgame.core.dto.FormLoginKaryawan;
import id.ac.rentgame.core.dto.FormMasuk;
import id.ac.rentgame.core.service.KaryawanService;
import id.ac.rentgame.core.support.AturanBisnisException;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Halaman entry aplikasi.
 *
 * DUA pintu masuk (SKEMA v5):
 *   1. GET /masuk — "Pilih Peran" TANPA kredensial (permintaan operator v3).
 *      Kartu Admin/Kasir menuju dashboard, kartu Member menuju portal member.
 *   2. GET|POST /masuk/staf — login staf BERKREDENSIAL memakai tb_karyawan
 *      (username + kata sandi PBKDF2 lewat support/KataSandi). Ini tabel yang
 *      memegang kendali akun admin, sehingga verifikasi nyata diperlukan.
 *
 * Setelah login staf, sesi web menyimpan `karyawanId` + `karyawanRole`
 * (konstanta SESI_KARYAWAN / SESI_ROLE) sebagai jejak "ditangani oleh".
 */
@Controller
public class MasukController {

    public static final String SESI_KARYAWAN = "karyawanId";
    public static final String SESI_ROLE = "karyawanRole";

    private final KaryawanService karyawanService;

    public MasukController(KaryawanService karyawanService) {
        this.karyawanService = karyawanService;
    }

    @GetMapping("/masuk")
    public String pilihPeran(Model model) {
        model.addAttribute("form", new FormMasuk());
        return "masuk";
    }

    // ------------------------------------------------------ login staf (v5)

    @GetMapping("/masuk/staf")
    public String formStaf(HttpSession sesi, Model model) {
        if (sesi.getAttribute(SESI_KARYAWAN) != null) return "redirect:/";
        model.addAttribute("form", new FormLoginKaryawan());
        return "masuk-staf";
    }

    @PostMapping("/masuk/staf")
    public String prosesStaf(@Valid @ModelAttribute("form") FormLoginKaryawan form,
                             BindingResult hasil, HttpSession sesi, RedirectAttributes ra) {
        if (!hasil.hasErrors()) {
            try {
                Karyawan k = karyawanService.masuk(form.getUsername(), form.getKataSandi());
                sesi.setAttribute(SESI_KARYAWAN, k.getIdKaryawan());
                sesi.setAttribute(SESI_ROLE, k.getRole());
                ra.addFlashAttribute("sukses",
                        "Selamat datang, " + k.getNamaLengkap() + " (" + k.getRole() + ").");
                return "redirect:/";
            } catch (AturanBisnisException e) {
                hasil.reject("global", e.getMessage());
            }
        }
        return "masuk-staf";
    }

    /** Keluar dari sesi staf; halaman pilih peran dipakai kembali. */
    @PostMapping("/masuk/keluar")
    public String keluar(HttpSession sesi, RedirectAttributes ra) {
        sesi.removeAttribute(SESI_KARYAWAN);
        sesi.removeAttribute(SESI_ROLE);
        ra.addFlashAttribute("sukses", "Sesi staf diakhiri.");
        return "redirect:/masuk";
    }
}
