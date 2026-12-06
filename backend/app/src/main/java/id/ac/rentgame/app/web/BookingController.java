package id.ac.rentgame.app.web;

import id.ac.rentgame.core.service.BookingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * A5 — Booking & Sesi.
 *
 * Filter status lewat query string (?status=Berjalan). Nilai yang tidak
 * dikenal diperlakukan sebagai "Semua" agar URL yang salah tidak
 * menghasilkan halaman kosong.
 */
@Controller
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/bookings")
    public String daftar(@RequestParam(name = "status", required = false) String status, Model model) {
        String dipilih = (status == null || status.isBlank()) ? "Semua" : status;
        model.addAttribute("dipilih", dipilih);
        model.addAttribute("daftar", bookingService.berdasarkanStatus(dipilih));
        model.addAttribute("jumlahSemua", bookingService.jumlahSemua());
        model.addAttribute("jumlahBerjalan", bookingService.jumlahBerjalan());
        model.addAttribute("jumlahMenunggu", bookingService.jumlahMenunggu());
        model.addAttribute("jumlahSelesai", bookingService.jumlahSelesai());
        model.addAttribute("jumlahBatal", bookingService.jumlahBatal());
        model.addAttribute("menuAktif", "booking");
        return "booking";
    }
}
