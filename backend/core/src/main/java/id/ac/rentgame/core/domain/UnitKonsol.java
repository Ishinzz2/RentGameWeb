package id.ac.rentgame.core.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * tb_unit_konsol — Perangkat konsol & bilik.
 * tipe_bilik  : ENUM('Reguler','VIP')
 * status_unit : ENUM('Tersedia','Dipakai','Maintenance')
 * Disimpan sebagai String agar nilai ENUM database tersimpan apa adanya
 * (tanpa konverter tambahan) — lihat konstanta di support/Konstanta.java.
 */
@Entity
@Table(name = "tb_unit_konsol")
public class UnitKonsol {

    @Id
    @Column(name = "id_unit", length = 10, nullable = false)
    private String idUnit;

    @Column(name = "nama_konsol", length = 50, nullable = false)
    private String namaKonsol;

    @Column(name = "nomor_bilik", length = 20, nullable = false)
    private String nomorBilik;

    @Column(name = "tipe_bilik", length = 10, nullable = false)
    private String tipeBilik;

    @Column(name = "tarif_per_jam", nullable = false)
    private Integer tarifPerJam;

    @Column(name = "jumlah_stik_bawaan", nullable = false)
    private Integer jumlahStikBawaan;

    @Column(name = "status_unit", length = 15, nullable = false)
    private String statusUnit = "Tersedia";

    public String getIdUnit() { return idUnit; }
    public void setIdUnit(String idUnit) { this.idUnit = idUnit; }

    public String getNamaKonsol() { return namaKonsol; }
    public void setNamaKonsol(String namaKonsol) { this.namaKonsol = namaKonsol; }

    public String getNomorBilik() { return nomorBilik; }
    public void setNomorBilik(String nomorBilik) { this.nomorBilik = nomorBilik; }

    public String getTipeBilik() { return tipeBilik; }
    public void setTipeBilik(String tipeBilik) { this.tipeBilik = tipeBilik; }

    public Integer getTarifPerJam() { return tarifPerJam; }
    public void setTarifPerJam(Integer tarifPerJam) { this.tarifPerJam = tarifPerJam; }

    public Integer getJumlahStikBawaan() { return jumlahStikBawaan; }
    public void setJumlahStikBawaan(Integer jumlahStikBawaan) { this.jumlahStikBawaan = jumlahStikBawaan; }

    public String getStatusUnit() { return statusUnit; }
    public void setStatusUnit(String statusUnit) { this.statusUnit = statusUnit; }

    /** Kelas badge Bootstrap yang dipakai template (lihat DESIGN-TOKENS.md). */
    public String getBadgeKelas() {
        if ("Tersedia".equals(statusUnit)) return "nb-badge nb-badge--success";
        if ("Dipakai".equals(statusUnit)) return "nb-badge nb-badge--warning";
        return "nb-badge nb-badge--danger";
    }
}
