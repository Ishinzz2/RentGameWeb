package id.ac.rentgame.core.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Data form Perpanjangan Sewa.
 *
 * Field mengikuti Sub-PRD 2.A bagian Perpanjangan: id_perpanjangan, id_booking
 * (hanya booking berstatus 'Berjalan'), tambahan_durasi, biaya_perpanjangan,
 * metode_bayar. batas_kembali_lama / batas_kembali_baru dihitung service
 * (nilai turunan, tidak diinput).
 *
 * SEJAK A7 v2: id_perpanjangan TIDAK lagi diketik pengguna. Nilainya dibuat
 * otomatis oleh PerpanjanganService (EXT-########) dan ditampilkan read-only
 * pada form. Kolom validasi hanya membatasi panjang bila nilainya dikirim.
 */
public class FormPerpanjangan {

    @Size(max = 12, message = "ID perpanjangan maksimal 12 karakter.")
    private String idPerpanjangan;

    @NotBlank(message = "Booking wajib dipilih.")
    private String idBooking;

    @NotNull(message = "Tambahan durasi wajib diisi.")
    @Min(value = 1, message = "Tambahan durasi minimal 1 jam.")
    private Integer tambahanDurasi;

    @NotNull(message = "Biaya perpanjangan wajib diisi.")
    @Min(value = 0, message = "Biaya perpanjangan tidak boleh negatif.")
    private Integer biayaPerpanjangan;

    @NotBlank(message = "Metode bayar wajib dipilih.")
    private String metodeBayar;

    public String getIdPerpanjangan() { return idPerpanjangan; }
    public void setIdPerpanjangan(String idPerpanjangan) { this.idPerpanjangan = idPerpanjangan; }

    public String getIdBooking() { return idBooking; }
    public void setIdBooking(String idBooking) { this.idBooking = idBooking; }

    public Integer getTambahanDurasi() { return tambahanDurasi; }
    public void setTambahanDurasi(Integer tambahanDurasi) { this.tambahanDurasi = tambahanDurasi; }

    public Integer getBiayaPerpanjangan() { return biayaPerpanjangan; }
    public void setBiayaPerpanjangan(Integer biayaPerpanjangan) { this.biayaPerpanjangan = biayaPerpanjangan; }

    public String getMetodeBayar() { return metodeBayar; }
    public void setMetodeBayar(String metodeBayar) { this.metodeBayar = metodeBayar; }
}
