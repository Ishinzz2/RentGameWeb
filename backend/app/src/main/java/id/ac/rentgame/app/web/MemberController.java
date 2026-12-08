package id.ac.rentgame.app.web;

import id.ac.rentgame.core.dto.FormMember;
import id.ac.rentgame.core.service.MemberService;
import id.ac.rentgame.core.support.AturanBisnisException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * A2 — Data Master Member: daftar, tambah, ubah, hapus.
 *
 * PENCARIAN (A2 v2): parameter `q` menyaring berdasarkan ID member atau nama.
 * Pencarian dilakukan di service atas query nyata (bukan filter JS di DOM),
 * sehingga `jumlah` dan indikator aktif selalu konsisten dengan baris tampil.
 *
 * Rute tulis dipisah: POST /members (tambah) dan POST /members/{id} (ubah),
 * sehingga ID pada URL adalah otoritas dan tidak bergantung pada nilai
 * tersembunyi di form.
 */
@Controller
@RequestMapping("/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping
    public String daftar(@RequestParam(name = "q", required = false) String q, Model model) {
        model.addAttribute("q", q == null ? "" : q.trim());
        model.addAttribute("daftar", memberService.cari(q));
        model.addAttribute("jumlahSemua", memberService.jumlah());
        model.addAttribute("idAktif", memberService.idAktif());
        model.addAttribute("menuAktif", "member");
        return "member";
    }

    @GetMapping("/baru")
    public String baru(Model model) {
        FormMember f = new FormMember();
        f.setModeUbah(false);
        model.addAttribute("form", f);
        model.addAttribute("judul", "Tambah Member");
        model.addAttribute("aksi", "/members");
        model.addAttribute("menuAktif", "member");
        return "member-form";
    }

    @GetMapping("/{id}/ubah")
    public String ubah(@PathVariable String id, Model model) {
        model.addAttribute("form", memberService.formUbah(id));
        model.addAttribute("judul", "Ubah Member");
        model.addAttribute("aksi", "/members/" + id);
        model.addAttribute("menuAktif", "member");
        return "member-form";
    }

    @PostMapping
    public String simpanBaru(@Valid @ModelAttribute("form") FormMember form,
                             BindingResult hasil, Model model, RedirectAttributes ra) {
        form.setModeUbah(false);
        return simpan(form, hasil, model, ra);
    }

    @PostMapping("/{id}")
    public String simpanUbah(@PathVariable String id,
                             @Valid @ModelAttribute("form") FormMember form,
                             BindingResult hasil, Model model, RedirectAttributes ra) {
        form.setIdMember(id);
        form.setModeUbah(true);
        return simpan(form, hasil, model, ra);
    }

    private String simpan(FormMember form, BindingResult hasil, Model model, RedirectAttributes ra) {
        if (!hasil.hasErrors()) {
            try {
                memberService.simpan(form);
                ra.addFlashAttribute("sukses", "Member " + form.getIdMember() + " berhasil disimpan.");
                return "redirect:/members";
            } catch (AturanBisnisException e) {
                hasil.reject("global", e.getMessage());
            }
        }
        model.addAttribute("judul", form.isModeUbah() ? "Ubah Member" : "Tambah Member");
        model.addAttribute("aksi", form.isModeUbah() ? "/members/" + form.getIdMember() : "/members");
        model.addAttribute("menuAktif", "member");
        return "member-form";
    }

    @GetMapping("/{id}/hapus")
    public String konfirmasiHapus(@PathVariable String id, Model model) {
        FormMember m = memberService.formUbah(id);
        model.addAttribute("judul", "Hapus Member");
        model.addAttribute("pesan", "Member berikut akan dihapus permanen. Bila member masih memiliki booking, penghapusan akan ditolak database.");
        model.addAttribute("rincian", List.of(
                new String[]{"ID member", m.getIdMember()},
                new String[]{"Nama lengkap", m.getNamaLengkap()},
                new String[]{"Nomor HP", m.getNoHp()},
                new String[]{"Email", m.getEmail() == null ? "-" : m.getEmail()}));
        model.addAttribute("aksiHapus", "/members/" + id + "/hapus");
        model.addAttribute("aksiBatal", "/members");
        model.addAttribute("menuAktif", "member");
        return "hapus";
    }

    @PostMapping("/{id}/hapus")
    public String hapus(@PathVariable String id, RedirectAttributes ra) {
        try {
            memberService.hapus(id);
            ra.addFlashAttribute("sukses", "Member " + id + " berhasil dihapus.");
        } catch (AturanBisnisException e) {
            ra.addFlashAttribute("gagal", e.getMessage());
        }
        return "redirect:/members";
    }
}
