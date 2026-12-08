package id.ac.rentgame.core.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data form Jaminan Sewa (khusus booking Bawa Pulang) — SKEMA v5.
 *
 * [V5-3] `id_jaminan` sudah DIHAPUS. PRIMARY KEY tabel jaminan sekarang
 * `nomor_identitas`, jadi form tidak lagi meminta ID buatan kasir.
 *
 * Aturan kondisional (tetap):
 *   - jenis 'Deposit Tunai'      -> nomorIdentitas = nomor kuitansi DEP-* (dibuat sistem), nominalDeposit > 0
 *   - jenis KTP/SIM/Kartu Pelajar -> nomorIdentitas = nomor asli (maks 30), nominal 0
 * Validasi kondisional dijalankan JaminanService karena bergantung nilai jenis.
 */
public class FormJaminan {

    @NotBlank(message = "Booking wajib dipilih.")
    private String idBooking;

    @NotBlank(message = "Jenis jaminan wajib dipilih.")
    private String jenisJaminan;

    @Size(max = 30, message = "Nomor identitas maksimal 30 karakter.")
    private String nomorIdentitas;

    private Integer nominalDeposit = 0;

    public String getIdBooking() { return idBooking; }
    public void setIdBooking(String idBooking) { this.idBooking = idBooking; }

    public String getJenisJaminan() { return jenisJaminan; }
    public void setJenisJaminan(String jenisJaminan) { this.jenisJaminan = jenisJaminan; }

    public String getNomorIdentitas() { return nomorIdentitas; }
    public void setNomorIdentitas(String nomorIdentitas) { this.nomorIdentitas = nomorIdentitas; }

    public Integer getNominalDeposit() { return nominalDeposit; }
    public void setNominalDeposit(Integer nominalDeposit) { this.nominalDeposit = nominalDeposit; }
}
