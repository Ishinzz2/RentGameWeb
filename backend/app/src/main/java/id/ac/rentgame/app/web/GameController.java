package id.ac.rentgame.app.web;

import id.ac.rentgame.core.dto.FormGame;
import id.ac.rentgame.core.service.GameService;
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
 * A4 — Data Master Katalog Game: daftar, filter, tambah, ubah, hapus.
 *
 * FILTER (A4 v2): lima kriteria sesuai permintaan — ID game, unit, judul,
 * genre, rating usia. Ini FILTER (menyaring), bukan SORT; nilai kosong berarti
 * kriteria tidak dipakai. Semua parameter dipertahankan di form agar hasil
 * saringan bisa dibagikan lewat URL.
 */
@Controller
@RequestMapping("/games")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping
    public String daftar(@RequestParam(name = "idGame", required = false) String idGame,
                         @RequestParam(name = "idUnit", required = false) String idUnit,
                         @RequestParam(name = "judul", required = false) String judul,
                         @RequestParam(name = "genre", required = false) String genre,
                         @RequestParam(name = "rating", required = false) String rating,
                         Model model) {
        model.addAttribute("daftar", gameService.cari(idGame, idUnit, judul, genre, rating));
        model.addAttribute("jumlahSemua", gameService.semua().size());
        model.addAttribute("pilihanUnit", gameService.pilihanUnit());
        model.addAttribute("fIdGame", kosong(idGame));
        model.addAttribute("fIdUnit", kosong(idUnit));
        model.addAttribute("fJudul", kosong(judul));
        model.addAttribute("fGenre", kosong(genre));
        model.addAttribute("fRating", kosong(rating));
        model.addAttribute("menuAktif", "game");
        return "game";
    }

    @GetMapping("/baru")
    public String baru(Model model) {
        FormGame f = new FormGame();
        f.setModeUbah(false);
        model.addAttribute("form", f);
        model.addAttribute("pilihanUnit", gameService.pilihanUnit());
        model.addAttribute("judul", "Tambah Game");
        model.addAttribute("aksi", "/games");
        model.addAttribute("menuAktif", "game");
        return "game-form";
    }

    @GetMapping("/{id}/ubah")
    public String ubah(@PathVariable String id, Model model) {
        model.addAttribute("form", gameService.formUbah(id));
        model.addAttribute("pilihanUnit", gameService.pilihanUnit());
        model.addAttribute("judul", "Ubah Game");
        model.addAttribute("aksi", "/games/" + id);
        model.addAttribute("menuAktif", "game");
        return "game-form";
    }

    @PostMapping
    public String simpanBaru(@Valid @ModelAttribute("form") FormGame form,
                             BindingResult hasil, Model model, RedirectAttributes ra) {
        form.setModeUbah(false);
        return simpan(form, hasil, model, ra);
    }

    @PostMapping("/{id}")
    public String simpanUbah(@PathVariable String id,
                             @Valid @ModelAttribute("form") FormGame form,
                             BindingResult hasil, Model model, RedirectAttributes ra) {
        form.setIdGame(id);
        form.setModeUbah(true);
        return simpan(form, hasil, model, ra);
    }

    private String simpan(FormGame form, BindingResult hasil, Model model, RedirectAttributes ra) {
        if (!hasil.hasErrors()) {
            try {
                gameService.simpan(form);
                ra.addFlashAttribute("sukses", "Game " + form.getIdGame() + " berhasil disimpan.");
                return "redirect:/games";
            } catch (AturanBisnisException e) {
                hasil.reject("global", e.getMessage());
            }
        }
        model.addAttribute("pilihanUnit", gameService.pilihanUnit());
        model.addAttribute("judul", form.isModeUbah() ? "Ubah Game" : "Tambah Game");
        model.addAttribute("aksi", form.isModeUbah() ? "/games/" + form.getIdGame() : "/games");
        model.addAttribute("menuAktif", "game");
        return "game-form";
    }

    @GetMapping("/{id}/hapus")
    public String konfirmasiHapus(@PathVariable String id, Model model) {
        FormGame g = gameService.formUbah(id);
        model.addAttribute("judul", "Hapus Game");
        model.addAttribute("pesan", "Judul game berikut akan dihapus dari katalog unit. Tindakan ini tidak dapat dibatalkan.");
        model.addAttribute("rincian", List.of(
                new String[]{"ID game", g.getIdGame()},
                new String[]{"Unit", g.getIdUnit()},
                new String[]{"Judul", g.getJudulGame()},
                new String[]{"Genre", g.getGenre()},
                new String[]{"Rating usia", g.getRatingUsia()}));
        model.addAttribute("aksiHapus", "/games/" + id + "/hapus");
        model.addAttribute("aksiBatal", "/games");
        model.addAttribute("menuAktif", "game");
        return "hapus";
    }

    @PostMapping("/{id}/hapus")
    public String hapus(@PathVariable String id, RedirectAttributes ra) {
        try {
            gameService.hapus(id);
            ra.addFlashAttribute("sukses", "Game " + id + " berhasil dihapus.");
        } catch (AturanBisnisException e) {
            ra.addFlashAttribute("gagal", e.getMessage());
        }
        return "redirect:/games";
    }

    private static String kosong(String nilai) {
        return nilai == null ? "" : nilai.trim();
    }
}
