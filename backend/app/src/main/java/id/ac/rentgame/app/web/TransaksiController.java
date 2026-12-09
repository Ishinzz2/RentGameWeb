package id.ac.rentgame.app.web;

import id.ac.rentgame.core.domain.BookingSesi;
import id.ac.rentgame.core.dto.FormJaminan;
import id.ac.rentgame.core.dto.FormPerpanjangan;
import id.ac.rentgame.core.service.JaminanService;
import id.ac.rentgame.core.service.PerpanjanganService;
import id.ac.rentgame.core.support.AturanBisnisException;
import id.ac.rentgame.core.support.Format;
import id.ac.rentgame.core.support.Konstanta;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * A6 - Jaminan Sewa dan A7 - Perpanjangan.
 *
 * Halaman Jaminan hanya memuat booking Bawa Pulang (Menunggu/Berjalan),
 * sesuai aturan isolasi jaminan 0.3.3.
 *
 * PERPANJANGAN (A7 v3): ID perpanjangan TIDAK lagi diketik kasir. Nilainya
 * dibuat service (EXT-########) dan ditampilkan read-only; yang dipilih kasir
 * hanya booking berstatus Berjalan, yaitu penyewa yang benar-benar sedang
 * menyewa (hasil query nyata, bukan daftar karangan).
 */
@Controller
public class TransaksiController {

    private final JaminanService jaminanService;
    private final PerpanjanganService perpanjanganService;

    public TransaksiController(JaminanService jaminanService,
                              PerpanjanganService perpanjanganService) {
        this.jaminanService = jaminanService;
        this.perpanjanganService = perpanjanganService;
    }

    // -------------------------------------------------------------- jaminan

    @GetMapping("/jaminan")
    public String jaminan(@RequestParam(name = "booking", required = false) String booking, Model model) {
        FormJaminan f = new FormJaminan();
        f.setJenisJaminan(Konstanta.JAMINAN_KTP);
        f.setNominalDeposit(0);

        List<BookingSesi> pilihan = jaminanService.bookingBawaPulangAktif();
        // Tombol "Kelola Jaminan" di A5 mengirim ?booking=<id>. Nilai hanya
        // dipakai bila memang ada di daftar sah (hasil query), bukan dipercaya
        // begitu saja dari URL.
        if (booking != null && pilihan.stream().anyMatch(b -> b.getIdBooking().equals(booking))) {
            f.setIdBooking(booking);
        }

        model.addAttribute("form", f);
        model.addAttribute("daftar", jaminanService.semua());
        model.addAttribute("pilihanBooking", pilihan);
        model.addAttribute("menungguJaminan", jaminanService.menungguJaminan());
        model.addAttribute("menuAktif", "jaminan");
        return "jaminan";
    }

    @PostMapping("/jaminan")
    public String simpanJaminan(@Valid @ModelAttribute("form") FormJaminan form,
                                BindingResult hasil, Model model, RedirectAttributes ra) {
        if (!hasil.hasErrors()) {
            try {
                String nomor = jaminanService.simpan(form);
                ra.addFlashAttribute("sukses", "Jaminan " + nomor + " tercatat (Ditahan).");
                return "redirect:/jaminan";
            } catch (AturanBisnisException e) {
                hasil.reject("global", e.getMessage());
            }
        }
        model.addAttribute("daftar", jaminanService.semua());
        model.addAttribute("pilihanBooking", jaminanService.bookingBawaPulangAktif());
        model.addAttribute("menungguJaminan", jaminanService.menungguJaminan());
        model.addAttribute("menuAktif", "jaminan");
        return "jaminan";
    }

    @PostMapping("/jaminan/{id}/kembalikan")
    public String kembalikanJaminan(@PathVariable String id, RedirectAttributes ra) {
        try {
            jaminanService.selesaikan(id, false);
            ra.addFlashAttribute("sukses", "Jaminan " + id + " ditandai Dikembalikan.");
        } catch (AturanBisnisException e) {
            ra.addFlashAttribute("gagal", e.getMessage());
        }
        return "redirect:/jaminan";
    }

    @PostMapping("/jaminan/{id}/sita")
    public String sitaJaminan(@PathVariable String id, RedirectAttributes ra) {
        try {
            jaminanService.selesaikan(id, true);
            ra.addFlashAttribute("sukses", "Jaminan " + id + " ditandai Disita/Hangus.");
        } catch (AturanBisnisException e) {
            ra.addFlashAttribute("gagal", e.getMessage());
        }
        return "redirect:/jaminan";
    }

    // ---------------------------------------------------------- perpanjangan

    @GetMapping("/extend")
    public String extend(@RequestParam(name = "booking", required = false) String booking, Model model) {
        FormPerpanjangan f = new FormPerpanjangan();
        f.setIdPerpanjangan(perpanjanganService.idPerpanjanganBaru());
        f.setTambahanDurasi(1);
        f.setBiayaPerpanjangan(0);
        f.setMetodeBayar(Konstanta.BAYAR_TUNAI);

        List<BookingSesi> berjalan = perpanjanganService.bookingBerjalan();
        // Tombol "Tambah Durasi" di A5 mengirim ?booking=<id>; nilainya hanya
        // dipakai bila booking itu benar-benar berstatus Berjalan.
        boolean dipilihDariUrl = booking != null
                && berjalan.stream().anyMatch(b -> b.getIdBooking().equals(booking));
        if (dipilihDariUrl) {
            f.setIdBooking(booking);
        } else if (!berjalan.isEmpty()) {
            // Default pilihan = penyewa yang sedang berjalan pertama, supaya kasir
            // tidak perlu memilih ulang saat hanya ada satu sesi aktif.
            f.setIdBooking(berjalan.get(0).getIdBooking());
        }

        model.addAttribute("form", f);
        model.addAttribute("daftar", perpanjanganService.semua());
        model.addAttribute("pilihanBooking", berjalan);
        model.addAttribute("menuAktif", "extend");
        return "extend";
    }

    @PostMapping("/extend")
    public String simpanPerpanjangan(@Valid @ModelAttribute("form") FormPerpanjangan form,
                                     BindingResult hasil, Model model, RedirectAttributes ra) {
        if (!hasil.hasErrors()) {
            try {
                perpanjanganService.simpan(form);
                ra.addFlashAttribute("sukses", "Perpanjangan " + form.getIdPerpanjangan() + " tercatat.");
                return "redirect:/extend";
            } catch (AturanBisnisException e) {
                hasil.reject("global", e.getMessage());
            }
        }
        // Form ditampilkan ulang dengan ID baru: ID yang dikirim mungkin sudah
        // terpakai oleh transaksi lain di tab berbeda.
        form.setIdPerpanjangan(perpanjanganService.idPerpanjanganBaru());
        model.addAttribute("daftar", perpanjanganService.semua());
        model.addAttribute("pilihanBooking", perpanjanganService.bookingBerjalan());
        model.addAttribute("menuAktif", "extend");
        return "extend";
    }

    /** Pratinjau batas kembali (dipakai halaman jaminan untuk info read-only). */
    @GetMapping("/extend/{id}/batas")
    public String batas(@PathVariable String id, RedirectAttributes ra) {
        try {
            var batas = perpanjanganService.batasSekarang(id);
            ra.addFlashAttribute("sukses", "Batas kembali efektif " + id + ": " + Format.tanggalJam(batas));
        } catch (AturanBisnisException e) {
            ra.addFlashAttribute("gagal", e.getMessage());
        }
        return "redirect:/extend";
    }
}
