package id.ac.rentgame.core.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** tb_katalog_game — Judul game terinstal per unit konsol. */
@Entity
@Table(name = "tb_katalog_game")
public class KatalogGame {

    @Id
    @Column(name = "id_game", length = 10, nullable = false)
    private String idGame;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_unit", nullable = false)
    private UnitKonsol unit;

    @Column(name = "judul_game", length = 100, nullable = false)
    private String judulGame;

    @Column(name = "genre", length = 50, nullable = false)
    private String genre;

    @Column(name = "rating_usia", length = 10, nullable = false)
    private String ratingUsia;

    public String getIdGame() { return idGame; }
    public void setIdGame(String idGame) { this.idGame = idGame; }

    public UnitKonsol getUnit() { return unit; }
    public void setUnit(UnitKonsol unit) { this.unit = unit; }

    public String getJudulGame() { return judulGame; }
    public void setJudulGame(String judulGame) { this.judulGame = judulGame; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getRatingUsia() { return ratingUsia; }
    public void setRatingUsia(String ratingUsia) { this.ratingUsia = ratingUsia; }
}
