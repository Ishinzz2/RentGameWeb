package id.ac.rentgame.core.dto;

import id.ac.rentgame.core.domain.UnitKonsol;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Data form Unit Konsol (tambah / ubah).
 *
 * Batas panjang mengikuti kolom MySQL pada database/01-schema.sql:
 *   id_unit VARCHAR(10), nama_konsol VARCHAR(50), nomor_bilik VARCHAR(20),
 *   tipe_bilik ENUM(Reguler,VIP), tarif_per_jam INT > 0,
 *   jumlah_stik_bawaan INT >= 0, status_unit ENUM(Tersedia,Dipakai,Maintenance).
 */
public class FormUnit {

    @NotBlank(message = "ID unit wajib diisi.")
    @Size(max = 10, message = "ID unit maksimal 10 karakter.")
    private String idUnit;

    @NotBlank(message = "Nama konsol wajib diisi.")
    @Size(max = 50, message = "Nama konsol maksimal 50 karakter.")
    private String namaKonsol;

    @NotBlank(message = "Nomor bilik wajib diisi.")
    @Size(max = 20, message = "Nomor bilik maksimal 20 karakter.")
    private String nomorBilik;

    @NotBlank(message = "Tipe bilik wajib dipilih.")
    private String tipeBilik;

    @NotNull(message = "Tarif per jam wajib diisi.")
    @Min(value = 1, message = "Tarif per jam harus lebih besar dari 0.")
    private Integer tarifPerJam;

    @NotNull(message = "Jumlah stik bawaan wajib diisi.")
    @Min(value = 0, message = "Jumlah stik bawaan tidak boleh negatif.")
    private Integer jumlahStikBawaan;

    @NotBlank(message = "Status unit wajib dipilih.")
    private String statusUnit = "Tersedia";

    private boolean modeUbah;

    public static FormUnit dari(UnitKonsol u) {
        FormUnit f = new FormUnit();
        f.idUnit = u.getIdUnit();
        f.namaKonsol = u.getNamaKonsol();
        f.nomorBilik = u.getNomorBilik();
        f.tipeBilik = u.getTipeBilik();
        f.tarifPerJam = u.getTarifPerJam();
        f.jumlahStikBawaan = u.getJumlahStikBawaan();
        f.statusUnit = u.getStatusUnit();
        f.modeUbah = true;
        return f;
    }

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

    public boolean isModeUbah() { return modeUbah; }
    public void setModeUbah(boolean modeUbah) { this.modeUbah = modeUbah; }
}
