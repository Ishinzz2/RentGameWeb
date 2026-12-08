package id.ac.rentgame.app.web;

import id.ac.rentgame.core.domain.BookingSesi;
import id.ac.rentgame.core.dto.FormBooking;
import id.ac.rentgame.core.dto.FormTerimaKembali;
import id.ac.rentgame.core.service.BookingService;
import id.ac.rentgame.core.service.BookingTulisService;
import id.ac.rentgame.core.service.JaminanService;
import id.ac.rentgame.core.service.MemberService;
import id.ac.rentgame.core.service.UnitService;
import id.ac.rentgame.core.support.AturanBisnisException;
import id.ac.rentgame.core.support.Konstanta;
import id.ac.rentgame.core.support.Perhitungan;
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

/**
 * A5 - Booking & Sesi: daftar (filter status), DETAIL TRANSAKSI, buat,
 * serah unit (check-in), terima kembali (check-out), dan batalkan.
 *
 * DETAIL TRANSAKSI (v3): parameter `pilih` menandai baris yang sedang dibuka;
 * panel kanan menampilkan EntityCard + DerivedReadOnlyCard + tombol
 * "Check-out & Pembayaran" untuk baris itu (acuan figma `Proto/A5 Booking & Sesi`
 * -> Panel/BookingDetail). Tanpa parameter, baris pertama otomatis dipilih
 * supaya panel tidak pernah kosong saat data ada.
 */
@Controller
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final BookingTulisService tulisService;
    private final MemberService memberService;
    private final UnitService unitService;
    private final JaminanService jaminanService;

    public BookingController(BookingService bookingService,
                             BookingTulisService tulisService,
                             MemberService memberService,
                             UnitService unitService,
                             JaminanService jaminanService) {
        this.bookingService = bookingService;
        this.tulisService = tulisService;
        this.memberService = memberService;
        this.unitService = unitService;
        this.jaminanService = jaminanService;
    }

    @GetMapping
    public String daftar(@RequestParam(name = "status", required = false) String status,
                         @RequestParam(name = "pilih", required = false) String pilih,
                         Model model) {
        String dipilih = (status == null || status.isBlank()) ? "Semua" : status;
        var daftar = bookingService.berdasarkanStatus(dipilih);

        BookingSesi detail = null;
        for (BookingSesi b : daftar) {
            if (b.getIdBooking().equals(pilih)) { detail = b; break; }
        }
        if (detail == null && !daftar.isEmpty()) detail = daftar.get(0);

        model.addAttribute("dipilih", dipilih);
        model.addAttribute("daftar", daftar);
        model.addAttribute("detail", detail);
        model.addAttribute("jaminanDetail",
                detail == null ? java.util.List.of() : jaminanService.ditahanUntukBooking(detail.getIdBooking()));
        model.addAttribute("jumlahSemua", bookingService.jumlahSemua());
        model.addAttribute("jumlahBerjalan", bookingService.jumlahBerjalan());
        model.addAttribute("jumlahMenunggu", bookingService.jumlahMenunggu());
        model.addAttribute("jumlahSelesai", bookingService.jumlahSelesai());
        model.addAttribute("jumlahBatal", bookingService.jumlahBatal());
        model.addAttribute("menuAktif", "booking");
        return "booking";
    }

    // ------------------------------------------------------------------ buat

    @GetMapping("/baru")
    public String baru(Model model) {
        FormBooking f = new FormBooking();
        f.setJenisSewa(Konstanta.JENIS_DI_TEMPAT);
        f.setJumlahStikTambahan(0);
        f.setBiayaStikTambahan(0);
        model.addAttribute("form", f);
        model.addAttribute("pilihanMember", memberService.semua());
        model.addAttribute("pilihanUnit", unitService.semua());
        model.addAttribute("judul", "Buat Booking Baru");
        model.addAttribute("aksi", "/bookings");
        model.addAttribute("menuAktif", "booking");
        return "booking-form";
    }

    @PostMapping
    public String simpanBaru(@Valid @ModelAttribute("form") FormBooking form,
                             BindingResult hasil, Model model, RedirectAttributes ra) {
        if (!hasil.hasErrors()) {
            try {
                tulisService.buat(form);
                ra.addFlashAttribute("sukses", "Booking " + form.getIdBooking() + " berhasil dibuat (status Menunggu).");
                return "redirect:/bookings";
            } catch (AturanBisnisException e) {
                hasil.reject("global", e.getMessage());
            }
        }
        model.addAttribute("pilihanMember", memberService.semua());
        model.addAttribute("pilihanUnit", unitService.semua());
        model.addAttribute("judul", "Buat Booking Baru");
        model.addAttribute("aksi", "/bookings");
        model.addAttribute("menuAktif", "booking");
        return "booking-form";
    }

    // ------------------------------------------------------------ serah unit

    @PostMapping("/{id}/serah")
    public String serahUnit(@PathVariable String id, RedirectAttributes ra) {
        try {
            tulisService.serahUnit(id);
            ra.addFlashAttribute("sukses", "Unit untuk booking " + id + " diserahkan. Status menjadi Berjalan.");
        } catch (AturanBisnisException e) {
            ra.addFlashAttribute("gagal", e.getMessage());
        }
        return "redirect:/bookings";
    }

    // -------------------------------------------------------- terima kembali

    @GetMapping("/{id}/terima")
    public String formTerima(@PathVariable String id, Model model) {
        BookingSesi b = tulisService.ambil(id);
        FormTerimaKembali f = new FormTerimaKembali();
        f.setDendaOvertime(0);
        f.setAksiJaminan("Kembalikan");
        model.addAttribute("form", f);
        model.addAttribute("booking", b);
        model.addAttribute("jaminanDitahan", jaminanService.ditahanUntukBooking(id));
        model.addAttribute("sewaDasar", Perhitungan.sewaDasar(b));
        model.addAttribute("judul", "Check-out & Pembayaran");
        model.addAttribute("aksi", "/bookings/" + id + "/terima");
        model.addAttribute("menuAktif", "booking");
        return "booking-terima";
    }

    @PostMapping("/{id}/terima")
    public String terimaKembali(@PathVariable String id,
                                @Valid @ModelAttribute("form") FormTerimaKembali form,
                                BindingResult hasil, Model model, RedirectAttributes ra) {
        if (hasil.hasErrors()) {
            return formTerima(id, model);
        }
        try {
            tulisService.terimaKembali(id, form);
            ra.addFlashAttribute("sukses", "Booking " + id + " selesai. Unit kembali menjadi Tersedia.");
            return "redirect:/bookings";
        } catch (AturanBisnisException e) {
            ra.addFlashAttribute("gagal", e.getMessage());
            return "redirect:/bookings";
        }
    }

    // ---------------------------------------------------------------- batal

    @PostMapping("/{id}/batal")
    public String batalkan(@PathVariable String id, RedirectAttributes ra) {
        try {
            tulisService.batalkan(id);
            ra.addFlashAttribute("sukses", "Booking " + id + " dibatalkan.");
        } catch (AturanBisnisException e) {
            ra.addFlashAttribute("gagal", e.getMessage());
        }
        return "redirect:/bookings";
    }
}
