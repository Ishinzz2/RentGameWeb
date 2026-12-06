package id.ac.rentgame.app.web;

import id.ac.rentgame.core.dto.FormMasuk;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Halaman entry "Pilih Peran" — layar pertama seluruh aplikasi.
 *
 * Acuan desain: figma.figcraft `Proto/00 Pilih Peran` dan
 * `Member/M0-PilihPeran/Desktop` (keduanya identik: Card/PilihPeran 560x683).
 *
 * Halaman ini BUKAN autentikasi berkata sandi:
 *  - peran Admin/Kasir langsung menuju dashboard operasional (`/`);
 *  - peran Member mengirim form ke `POST /member/masuk` yang mencocokkan
 *    id_member + no_hp yang sudah terdaftar.
 * Karena itu tidak ada field password, OTP, atau pembayaran di sini.
 */
@Controller
public class MasukController {

    @GetMapping("/masuk")
    public String pilihPeran(Model model) {
        model.addAttribute("form", new FormMasuk());
        return "masuk";
    }
}
