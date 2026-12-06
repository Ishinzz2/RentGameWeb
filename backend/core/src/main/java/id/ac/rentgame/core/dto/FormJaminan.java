package id.ac.rentgame.core.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data form Jaminan Sewa (khusus booking Bawa Pulang).
 *
 * Aturan kondisional (Sub-PRD 2.A bagian Jaminan + prompt desain 0.3.5):
 *   - jenis 'Deposit Tunai'      -> nominalDeposit wajib > 0, nomorIdentitas kosong
 *   - jenis KTP/SIM/Kartu Pelajar -> nomorIdentitas wajib (maks 30), nominal 0
 * Validasi kondisional dijalankan JaminanService karena bergantung nilai jenis.
 */
public class FormJaminan {

    @NotBlank(message = "ID jaminan wajib diisi.")
    @Size(max = 12, message = "ID jaminan maksimal 12 karakter.")
    private String idJaminan;

    @NotBlank(message = "Booking wajib dipilih.")
    private String idBooking;

    @NotBlank(message = "Jenis jaminan wajib dipilih.")
    private String jenisJaminan;

    @Size(max = 30, message = "Nomor identitas maksimal 30 karakter.")
    private String nomorIdentitas;

    private Integer nominalDeposit = 0;

    public String getIdJaminan() { return idJaminan; }
    public void setIdJaminan(String idJaminan) { this.idJaminan = idJaminan; }

    public String getIdBooking() { return idBooking; }
    public void setIdBooking(String idBooking) { this.idBooking = idBooking; }

    public String getJenisJaminan() { return jenisJaminan; }
    public void setJenisJaminan(String jenisJaminan) { this.jenisJaminan = jenisJaminan; }

    public String getNomorIdentitas() { return nomorIdentitas; }
    public void setNomorIdentitas(String nomorIdentitas) { this.nomorIdentitas = nomorIdentitas; }

    public Integer getNominalDeposit() { return nominalDeposit; }
    public void setNominalDeposit(Integer nominalDeposit) { this.nominalDeposit = nominalDeposit; }
}
