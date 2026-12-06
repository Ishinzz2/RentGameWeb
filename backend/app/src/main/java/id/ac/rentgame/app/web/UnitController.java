package id.ac.rentgame.app.web;

import id.ac.rentgame.core.dto.FormUnit;
import id.ac.rentgame.core.service.UnitService;
import id.ac.rentgame.core.support.AturanBisnisException;
import id.ac.rentgame.core.support.Format;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/** A3 — Data Master Unit Konsol: daftar, tambah, ubah, hapus. */
@Controller
@RequestMapping("/units")
public class UnitController {

    private final UnitService unitService;

    public UnitController(UnitService unitService) {
        this.unitService = unitService;
    }

    @GetMapping
    public String daftar(Model model) {
        model.addAttribute("daftar", unitService.semua());
        model.addAttribute("menuAktif", "unit");
        return "unit";
    }

    @GetMapping("/baru")
    public String baru(Model model) {
        FormUnit f = new FormUnit();
        f.setModeUbah(false);
        model.addAttribute("form", f);
        model.addAttribute("judul", "Tambah Unit Konsol");
        model.addAttribute("aksi", "/units");
        model.addAttribute("menuAktif", "unit");
        return "unit-form";
    }

    @GetMapping("/{id}/ubah")
    public String ubah(@PathVariable String id, Model model) {
        model.addAttribute("form", unitService.formUbah(id));
        model.addAttribute("judul", "Ubah Unit Konsol");
        model.addAttribute("aksi", "/units/" + id);
        model.addAttribute("menuAktif", "unit");
        return "unit-form";
    }

    @PostMapping
    public String simpanBaru(@Valid @ModelAttribute("form") FormUnit form,
                             BindingResult hasil, Model model, RedirectAttributes ra) {
        form.setModeUbah(false);
        return simpan(form, hasil, model, ra);
    }

    @PostMapping("/{id}")
    public String simpanUbah(@PathVariable String id,
                             @Valid @ModelAttribute("form") FormUnit form,
                             BindingResult hasil, Model model, RedirectAttributes ra) {
        form.setIdUnit(id);
        form.setModeUbah(true);
        return simpan(form, hasil, model, ra);
    }

    private String simpan(FormUnit form, BindingResult hasil, Model model, RedirectAttributes ra) {
        if (!hasil.hasErrors()) {
            try {
                unitService.simpan(form);
                ra.addFlashAttribute("sukses", "Unit " + form.getIdUnit() + " berhasil disimpan.");
                return "redirect:/units";
            } catch (AturanBisnisException e) {
                hasil.reject("global", e.getMessage());
            }
        }
        model.addAttribute("judul", form.isModeUbah() ? "Ubah Unit Konsol" : "Tambah Unit Konsol");
        model.addAttribute("aksi", form.isModeUbah() ? "/units/" + form.getIdUnit() : "/units");
        model.addAttribute("menuAktif", "unit");
        return "unit-form";
    }

    @GetMapping("/{id}/hapus")
    public String konfirmasiHapus(@PathVariable String id, Model model) {
        FormUnit u = unitService.formUbah(id);
        model.addAttribute("judul", "Hapus Unit Konsol");
        model.addAttribute("pesan", "Unit berikut akan dihapus permanen. Unit yang masih punya game atau riwayat booking tidak dapat dihapus (ON DELETE RESTRICT).");
        model.addAttribute("rincian", List.of(
                new String[]{"ID unit", u.getIdUnit()},
                new String[]{"Konsol", u.getNamaKonsol()},
                new String[]{"Bilik", u.getNomorBilik()},
                new String[]{"Tipe", u.getTipeBilik()},
                new String[]{"Tarif per jam", Format.rupiah(u.getTarifPerJam())},
                new String[]{"Status", u.getStatusUnit()}));
        model.addAttribute("aksiHapus", "/units/" + id + "/hapus");
        model.addAttribute("aksiBatal", "/units");
        model.addAttribute("menuAktif", "unit");
        return "hapus";
    }

    @PostMapping("/{id}/hapus")
    public String hapus(@PathVariable String id, RedirectAttributes ra) {
        try {
            unitService.hapus(id);
            ra.addFlashAttribute("sukses", "Unit " + id + " berhasil dihapus.");
        } catch (AturanBisnisException e) {
            ra.addFlashAttribute("gagal", e.getMessage());
        }
        return "redirect:/units";
    }
}
