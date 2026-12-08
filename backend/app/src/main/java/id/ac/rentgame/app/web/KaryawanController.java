package id.ac.rentgame.app.web;

import id.ac.rentgame.core.dto.FormKaryawan;
import id.ac.rentgame.core.service.KaryawanService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

/**
 * A10 — Data Master Karyawan (tb_karyawan, SKEMA v5).
 *
 * Tabel ini pemegang kendali akun Admin/Kasir: setiap baris menyimpan
 * `username` unik dan `password_hash` PBKDF2 (tidak pernah teks biasa).
 *
 * Rute tulis dipisah seperti Member/Unit: POST /karyawan (tambah) dan
 * POST /karyawan/{id} (ubah), sehingga ID pada URL adalah otoritas dan tidak
 * bergantung pada nilai tersembunyi di form.
 *
 * Dua penjaga bisnis dipertahankan di controller+service:
 *   - username unik (dicerminkan constraint database);
 *   - minimal satu Admin aktif tersisa, agar sistem tidak terkunci permanen.
 *
 * Parameter `q` menyaring berdasarkan ID, nama, atau username — dijalankan
 * di service atas data nyata, bukan filter DOM.
 */
@Controller
@RequestMapping("/karyawan")
public class KaryawanController {

    private final KaryawanService karyawanService;

    public KaryawanController(KaryawanService karyawanService) {
        this.karyawanService = karyawanService;
    }

    @GetMapping
    public String daftar(@RequestParam(name = "q", required = false) String q, Model model) {
        model.addAttribute("q", q == null ? "" : q.trim());
        model.addAttribute("daftar", karyawanService.cari(q));
        model.addAttribute("jumlah", karyawanService.jumlah());
        model.addAttribute("jumlahAdminAktif", karyawanService.jumlahAdminAktif());
        model.addAttribute("menuAktif", "karyawan");
        return "karyawan";
    }

    @GetMapping("/baru")
    public String baru(Model model) {
        FormKaryawan f = new FormKaryawan();
        f.setModeUbah(false);
        f.setStatusAktif(Boolean.TRUE);
        f.setTglMasuk(LocalDate.now());
        model.addAttribute("form", f);
        model.addAttribute("judul", "Tambah Karyawan");
        model.addAttribute("aksi", "/karyawan");
        model.addAttribute("menuAktif", "karyawan");
        return "karyawan-form";
    }

    @GetMapping("/{id}/ubah")
    public String ubah(@PathVariable String id, Model model) {
        model.addAttribute("form", karyawanService.formUbah(id));
        model.addAttribute("judul", "Ubah Karyawan");
        model.addAttribute("aksi", "/karyawan/" + id);
        model.addAttribute("menuAktif", "karyawan");
        return "karyawan-form";
    }

    @PostMapping
    public String simpanBaru(@Valid @ModelAttribute("form") FormKaryawan form,
                             BindingResult hasil, Model model, RedirectAttributes ra) {
        form.setModeUbah(false);
        return simpan(form, hasil, model, ra);
    }

    @PostMapping("/{id}")
    public String simpanUbah(@PathVariable String id,
                             @Valid @ModelAttribute("form") FormKaryawan form,
                             BindingResult hasil, Model model, RedirectAttributes ra) {
        form.setIdKaryawan(id);
        form.setModeUbah(true);
        return simpan(form, hasil, model, ra);
    }

    private String simpan(FormKaryawan form, BindingResult hasil, Model model, RedirectAttributes ra) {
        if (!hasil.hasErrors()) {
            try {
                karyawanService.simpan(form);
                ra.addFlashAttribute("sukses", "Karyawan " + form.getIdKaryawan() + " berhasil disimpan.");
                return "redirect:/karyawan";
            } catch (AturanBisnisException e) {
                hasil.reject("global", e.getMessage());
            }
        }
        model.addAttribute("judul", form.isModeUbah() ? "Ubah Karyawan" : "Tambah Karyawan");
        model.addAttribute("aksi", form.isModeUbah() ? "/karyawan/" + form.getIdKaryawan() : "/karyawan");
        model.addAttribute("menuAktif", "karyawan");
        return "karyawan-form";
    }

    @GetMapping("/{id}/hapus")
    public String konfirmasiHapus(@PathVariable String id, Model model) {
        FormKaryawan k = karyawanService.formUbah(id);
        model.addAttribute("judul", "Hapus Karyawan");
        model.addAttribute("pesan", "Akun karyawan berikut akan dihapus permanen. Akun yang sudah tercatat "
                + "pada riwayat booking ditolak database (ON DELETE RESTRICT) — nonaktifkan saja bila demikian.");
        model.addAttribute("rincian", List.of(
                new String[]{"ID karyawan", k.getIdKaryawan()},
                new String[]{"Nama lengkap", k.getNamaLengkap()},
                new String[]{"Username", k.getUsername()},
                new String[]{"Peran", k.getRole()},
                new String[]{"Nomor HP", k.getNoHp() == null ? "-" : k.getNoHp()},
                new String[]{"Status", Boolean.FALSE.equals(k.getStatusAktif()) ? "Nonaktif" : "Aktif"},
                new String[]{"Tanggal masuk", Format.tanggal(k.getTglMasuk())}));
        model.addAttribute("aksiHapus", "/karyawan/" + id + "/hapus");
        model.addAttribute("aksiBatal", "/karyawan");
        model.addAttribute("menuAktif", "karyawan");
        return "hapus";
    }

    @PostMapping("/{id}/hapus")
    public String hapus(@PathVariable String id, RedirectAttributes ra) {
        try {
            karyawanService.hapus(id);
            ra.addFlashAttribute("sukses", "Karyawan " + id + " berhasil dihapus.");
        } catch (AturanBisnisException e) {
            ra.addFlashAttribute("gagal", e.getMessage());
        }
        return "redirect:/karyawan";
    }
}
