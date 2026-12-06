package id.ac.rentgame.core.dto;

import jakarta.validation.constraints.Min;

/**
 * Data form "Terima Kembali Unit (Check-Out)".
 *
 * Field mengikuti Sub-PRD 2.A bagian Booking: denda_overtime (min 0),
 * metode_bayar, dan penyelesaian jaminan. waktu_checkout / waktu_bayar diisi
 * service (waktu sekarang), bukan diinput pengguna.
 */
public class FormTerimaKembali {

    @Min(value = 0, message = "Denda overtime tidak boleh negatif.")
    private Integer dendaOvertime = 0;

    private String metodeBayar;

    /** "Kembalikan" atau "Sita" — wajib untuk booking Bawa Pulang. */
    private String aksiJaminan;

    public Integer getDendaOvertime() { return dendaOvertime; }
    public void setDendaOvertime(Integer dendaOvertime) { this.dendaOvertime = dendaOvertime; }

    public String getMetodeBayar() { return metodeBayar; }
    public void setMetodeBayar(String metodeBayar) { this.metodeBayar = metodeBayar; }

    public String getAksiJaminan() { return aksiJaminan; }
    public void setAksiJaminan(String aksiJaminan) { this.aksiJaminan = aksiJaminan; }
}
