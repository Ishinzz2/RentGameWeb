package id.ac.rentgame.app.web;

import id.ac.rentgame.core.domain.BookingSesi;
import id.ac.rentgame.core.domain.Member;
import id.ac.rentgame.core.dto.FormBooking;
import id.ac.rentgame.core.dto.FormMasuk;
import id.ac.rentgame.core.dto.FormMember;
import id.ac.rentgame.core.service.BookingTulisService;
import id.ac.rentgame.core.service.MemberService;
import id.ac.rentgame.core.service.PortalMemberService;
import id.ac.rentgame.core.support.AturanBisnisException;
import id.ac.rentgame.core.support.Konstanta;
import jakarta.servlet.http.HttpSession;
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

/**
 * Portal Member (M0-M5) sesuai frame "03 Member" pada figma.figcraft.
 *
 * SEJAK v3 TIDAK ADA KREDENSIAL: M0 menampilkan daftar member terdaftar dan
 * pengguna memilih dirinya sendiri; id_member disimpan pada sesi web. Ini
 * menggantikan pencocokan id_member + no_hp yang lama (permintaan operator:
 * "hilangkan kredensial yang dibutuhkan untuk login sebagai admin ataupun
 * user biasa untuk saat ini").
 *
 * Portal hanya boleh membaca data miliknya dan membatalkan booking berstatus
 * Menunggu; pencatatan jaminan dan perpanjangan tetap wewenang kasir.
 */
@Controller
@RequestMapping("/member")
public class PortalMemberController {

    private static final String SESI_MEMBER = "memberId";

    private final PortalMemberService portal;
    private final BookingTulisService bookingTulis;
    private final MemberService memberService;

    public PortalMemberController(PortalMemberService portal,
                                  BookingTulisService bookingTulis,
                                  MemberService memberService) {
        this.portal = portal;
        this.bookingTulis = bookingTulis;
        this.memberService = memberService;
    }

    // ------------------------------------------------------------ M0 masuk

    @GetMapping("")
    public String masuk(HttpSession sesi, Model model) {
        if (idMember(sesi) != null) return "redirect:/member/beranda";
        FormMasuk f = new FormMasuk();
        model.addAttribute("form", f);
        model.addAttribute("pilihanMember", portal.daftarMember());
        model.addAttribute("judul", "Pilih Peran");
        model.addAttribute("menuAktif", "masuk");
        return "member-masuk";
    }

    @PostMapping("/masuk")
    public String prosesMasuk(@Valid @ModelAttribute("form") FormMasuk form,
                              BindingResult hasil, HttpSession sesi,
                              Model model, RedirectAttributes ra) {
        if (!hasil.hasErrors()) {
            try {
                Member m = portal.pilih(form.getIdMember());
                sesi.setAttribute(SESI_MEMBER, m.getIdMember());
                ra.addFlashAttribute("sukses", "Selamat datang, " + m.getNamaLengkap() + ".");
                return "redirect:/member/beranda";
            } catch (AturanBisnisException e) {
                hasil.reject("global", e.getMessage());
            }
        }
        model.addAttribute("pilihanMember", portal.daftarMember());
        model.addAttribute("judul", "Pilih Peran");
        model.addAttribute("menuAktif", "masuk");
        return "member-masuk";
    }

    @PostMapping("/keluar")
    public String keluar(HttpSession sesi) {
        sesi.removeAttribute(SESI_MEMBER);
        return "redirect:/member";
    }

    // ------------------------------------------------------------ M1 beranda

    @GetMapping("/beranda")
    public String beranda(HttpSession sesi, Model model) {
        String id = idMember(sesi);
        if (id == null) return "redirect:/member";

        Member m = portal.member(id);
        List<BookingSesi> semua = portal.bookingSaya(id);

        model.addAttribute("member", m);
        model.addAttribute("sesiAktif", portal.sesiAktif(id));
        model.addAttribute("unitTersedia", portal.unitTersedia());
        model.addAttribute("jumlahVip", portal.jumlahUnitTersediaVip());
        model.addAttribute("jumlahReguler", portal.jumlahUnitTersediaReguler());
        model.addAttribute("bookingTerakhir", semua.stream().limit(5).toList());
        model.addAttribute("judul", "Beranda");
        model.addAttribute("menuAktif", "beranda");
        return "member-beranda";
    }

    // ------------------------------------------------------------ M2 katalog

    @GetMapping("/katalog")
    public String katalog(HttpSession sesi, Model model) {
        String id = idMember(sesi);
        if (id == null) return "redirect:/member";

        model.addAttribute("member", portal.member(id));
        model.addAttribute("daftarUnit", portal.semuaUnit());
        model.addAttribute("gamePerUnit", portal.gamePerUnit());
        model.addAttribute("judul", "Katalog Unit & Game");
        model.addAttribute("menuAktif", "katalog");
        return "member-katalog";
    }

    // ------------------------------------------------------ M3 ajukan booking

    @GetMapping("/ajukan")
    public String ajukan(HttpSession sesi, Model model) {
        String id = idMember(sesi);
        if (id == null) return "redirect:/member";

        FormBooking f = new FormBooking();
        f.setIdMember(id);
        f.setIdBooking(portal.idBookingBaru());
        f.setJenisSewa(Konstanta.JENIS_DI_TEMPAT);
        f.setJumlahStikTambahan(0);
        f.setBiayaStikTambahan(0);

        model.addAttribute("member", portal.member(id));
        model.addAttribute("form", f);
        model.addAttribute("pilihanUnit", portal.semuaUnit());
        model.addAttribute("judul", "Ajukan Booking");
        model.addAttribute("menuAktif", "ajukan");
        return "member-ajukan";
    }

    @PostMapping("/ajukan")
    public String simpanAjuan(@Valid @ModelAttribute("form") FormBooking form,
                              BindingResult hasil, HttpSession sesi, Model model,
                              RedirectAttributes ra) {
        String id = idMember(sesi);
        if (id == null) return "redirect:/member";

        form.setIdMember(id);

        if (!hasil.hasErrors()) {
            try {
                bookingTulis.buat(form);
                ra.addFlashAttribute("sukses",
                        "Booking " + form.getIdBooking() + " terkirim. Datang ke kasir untuk serah unit.");
                return "redirect:/member/booking";
            } catch (AturanBisnisException e) {
                hasil.reject("global", e.getMessage());
            }
        }
        model.addAttribute("member", portal.member(id));
        model.addAttribute("pilihanUnit", portal.semuaUnit());
        model.addAttribute("judul", "Ajukan Booking");
        model.addAttribute("menuAktif", "ajukan");
        return "member-ajukan";
    }

    // ---------------------------------------------------- M4 booking saya

    @GetMapping("/booking")
    public String bookingSaya(HttpSession sesi,
                              @org.springframework.web.bind.annotation.RequestParam(name = "pilih", required = false)
                              String pilih,
                              Model model) {
        String id = idMember(sesi);
        if (id == null) return "redirect:/member";

        List<BookingSesi> daftar = portal.bookingSaya(id);
        BookingSesi dipilih = null;
        for (BookingSesi b : daftar) {
            if (b.getIdBooking().equals(pilih)) { dipilih = b; break; }
        }
        if (dipilih == null && !daftar.isEmpty()) dipilih = daftar.get(0);

        model.addAttribute("member", portal.member(id));
        model.addAttribute("daftar", daftar);
        model.addAttribute("dipilih", dipilih);
        model.addAttribute("judul", "Booking Saya");
        model.addAttribute("menuAktif", "booking");
        return "member-booking";
    }

    @PostMapping("/booking/{idBooking}/batal")
    public String batalkan(@PathVariable String idBooking, HttpSession sesi, RedirectAttributes ra) {
        String id = idMember(sesi);
        if (id == null) return "redirect:/member";
        try {
            BookingSesi b = bookingTulis.ambil(idBooking);
            if (b.getMember() == null || !id.equals(b.getMember().getIdMember())) {
                throw new AturanBisnisException("Booking " + idBooking + " bukan milik member ini.");
            }
            bookingTulis.batalkan(idBooking);
            ra.addFlashAttribute("sukses", "Booking " + idBooking + " dibatalkan.");
        } catch (AturanBisnisException e) {
            ra.addFlashAttribute("gagal", e.getMessage());
        }
        return "redirect:/member/booking";
    }

    // ------------------------------------------------------------ M5 profil

    @GetMapping("/profil")
    public String profil(HttpSession sesi, Model model) {
        String id = idMember(sesi);
        if (id == null) return "redirect:/member";

        model.addAttribute("member", portal.member(id));
        model.addAttribute("form", portal.formProfil(id));
        model.addAttribute("judul", "Profil Saya");
        model.addAttribute("menuAktif", "profil");
        return "member-profil";
    }

    @PostMapping("/profil")
    public String simpanProfil(@Valid @ModelAttribute("form") FormMember form,
                               BindingResult hasil, HttpSession sesi, Model model,
                               RedirectAttributes ra) {
        String id = idMember(sesi);
        if (id == null) return "redirect:/member";

        form.setIdMember(id);
        form.setModeUbah(true);

        if (!hasil.hasErrors()) {
            try {
                memberService.simpan(form);
                ra.addFlashAttribute("sukses", "Perubahan profil disimpan.");
                return "redirect:/member/profil";
            } catch (AturanBisnisException e) {
                hasil.reject("global", e.getMessage());
            }
        }
        model.addAttribute("member", portal.member(id));
        model.addAttribute("judul", "Profil Saya");
        model.addAttribute("menuAktif", "profil");
        return "member-profil";
    }

    // ---------------------------------------------------------------- bantu

    private static String idMember(HttpSession sesi) {
        if (sesi == null) return null;
        Object v = sesi.getAttribute(SESI_MEMBER);
        return v == null ? null : v.toString();
    }
}
