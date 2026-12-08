package id.ac.rentgame.app.web;

import id.ac.rentgame.core.support.AturanBisnisException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.NoHandlerFoundException;

/**
 * Penanganan error terpusat: pelanggaran aturan bisnis dan error database
 * tampil sebagai halaman berbahasa Indonesia, bukan stack trace 500.
 *
 * Dipakai oleh jalur GET (mis. membuka /members/{id}/ubah untuk ID yang tidak
 * ada) maupun POST yang tidak sempat menangkap exception di controller.
 * Jalur POST yang sudah menangkap sendiri tetap memakai flash message.
 */
@ControllerAdvice
public class PenangananError {

    private static final Logger log = LoggerFactory.getLogger(PenangananError.class);

    @ExceptionHandler(AturanBisnisException.class)
    public String aturanBisnis(AturanBisnisException e, Model model, HttpServletRequest req) {
        model.addAttribute("judulHalaman", "Permintaan Tidak Dapat Diproses");
        model.addAttribute("pesan", e.getMessage());
        model.addAttribute("kembali", kembaliKe(req));
        return "error";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String integritasData(DataIntegrityViolationException e, Model model, HttpServletRequest req) {
        log.warn("Pelanggaran integritas data pada {}: {}", req.getRequestURI(), e.getMostSpecificCause().getMessage());
        model.addAttribute("judulHalaman", "Data Ditolak Database");
        model.addAttribute("pesan",
                "Perubahan ditolak oleh aturan database. Periksa kembali data yang diisi; "
                        + "kemungkinan ada nilai duplikat atau data yang masih dipakai transaksi lain.");
        model.addAttribute("kembali", kembaliKe(req));
        return "error";
    }

    /**
     * URL tidak dikenali. Disajikan sebagai halaman biasa agar pengguna tetap
     * punya jalan kembali, bukan halaman default container.
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public String tidakDitemukan(NoHandlerFoundException e, Model model, HttpServletRequest req) {
        model.addAttribute("judulHalaman", "Halaman Tidak Ditemukan");
        model.addAttribute("pesan", "Alamat " + e.getRequestURL() + " tidak tersedia pada aplikasi ini.");
        model.addAttribute("kembali", "/");
        return "error";
    }

    /** Menu sidebar yang paling masuk akal berdasarkan segmen pertama URL. */
    private static String kembaliKe(HttpServletRequest req) {
        String uri = req.getRequestURI();
        if (uri == null) return "/";
        if (uri.startsWith("/karyawan")) return "/karyawan";
        if (uri.startsWith("/members")) return "/members";
        if (uri.startsWith("/units")) return "/units";
        if (uri.startsWith("/games")) return "/games";
        if (uri.startsWith("/bookings")) return "/bookings";
        if (uri.startsWith("/jaminan")) return "/jaminan";
        if (uri.startsWith("/extend")) return "/extend";
        if (uri.startsWith("/reports/revenue")) return "/reports/revenue";
        if (uri.startsWith("/reports/inventory")) return "/reports/inventory";
        return "/";
    }
}
