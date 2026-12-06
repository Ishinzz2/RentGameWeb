package id.ac.rentgame.core.dto;

import id.ac.rentgame.core.domain.KatalogGame;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data form Katalog Game (tambah / ubah).
 *
 * Batas panjang mengikuti kolom MySQL pada database/01-schema.sql:
 *   id_game VARCHAR(10), id_unit VARCHAR(10) FK, judul_game VARCHAR(100),
 *   genre VARCHAR(50), rating_usia VARCHAR(10).
 * UNIQUE(id_unit, judul_game) dijaga service dengan pesan ramah.
 */
public class FormGame {

    @NotBlank(message = "ID game wajib diisi.")
    @Size(max = 10, message = "ID game maksimal 10 karakter.")
    private String idGame;

    @NotBlank(message = "Unit wajib dipilih.")
    private String idUnit;

    @NotBlank(message = "Judul game wajib diisi.")
    @Size(max = 100, message = "Judul game maksimal 100 karakter.")
    private String judulGame;

    @NotBlank(message = "Genre wajib diisi.")
    @Size(max = 50, message = "Genre maksimal 50 karakter.")
    private String genre;

    @NotBlank(message = "Rating usia wajib diisi.")
    @Size(max = 10, message = "Rating usia maksimal 10 karakter.")
    private String ratingUsia;

    private boolean modeUbah;

    public static FormGame dari(KatalogGame g) {
        FormGame f = new FormGame();
        f.idGame = g.getIdGame();
        f.idUnit = g.getUnit() == null ? null : g.getUnit().getIdUnit();
        f.judulGame = g.getJudulGame();
        f.genre = g.getGenre();
        f.ratingUsia = g.getRatingUsia();
        f.modeUbah = true;
        return f;
    }

    public String getIdGame() { return idGame; }
    public void setIdGame(String idGame) { this.idGame = idGame; }

    public String getIdUnit() { return idUnit; }
    public void setIdUnit(String idUnit) { this.idUnit = idUnit; }

    public String getJudulGame() { return judulGame; }
    public void setJudulGame(String judulGame) { this.judulGame = judulGame; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getRatingUsia() { return ratingUsia; }
    public void setRatingUsia(String ratingUsia) { this.ratingUsia = ratingUsia; }

    public boolean isModeUbah() { return modeUbah; }
    public void setModeUbah(boolean modeUbah) { this.modeUbah = modeUbah; }
}
