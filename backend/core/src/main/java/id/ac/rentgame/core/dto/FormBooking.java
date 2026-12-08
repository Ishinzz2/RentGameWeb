package id.ac.rentgame.core.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * Data form "Buat Booking Baru" (SKEMA v5).
 *
 * [V5-2] `tgl_main` + `jam_mulai` sudah DIHAPUS dari database dan digabung
 * menjadi satu kolom `waktu_mulai DATETIME`. Karena itu form hanya meminta
 * SATU nilai: `waktuMulai` (input HTML `datetime-local`).
 *
 * `tarif_per_jam_saat_booking` tetap bukan input: nilainya snapshot dari master
 * unit saat disimpan (aturan "tidak ada input untuk nilai turunan").
 */
public class FormBooking {

    @NotBlank(message = "ID booking wajib diisi.")
    @Size(max = 12, message = "ID booking maksimal 12 karakter.")
    private String idBooking;

    @NotBlank(message = "Member wajib dipilih.")
    private String idMember;

    @NotBlank(message = "Unit wajib dipilih.")
    private String idUnit;

    @NotBlank(message = "Jenis sewa wajib dipilih.")
    private String jenisSewa = "Di Tempat";

    /** [V5-2] tanggal + jam menyatu. */
    @NotNull(message = "Waktu mulai wajib diisi.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime waktuMulai;

    @NotNull(message = "Durasi wajib diisi.")
    @Min(value = 1, message = "Durasi minimal 1 jam.")
    private Integer durasiJam;

    @Min(value = 0, message = "Jumlah stik tambahan tidak boleh negatif.")
    private Integer jumlahStikTambahan = 0;

    @Min(value = 0, message = "Biaya stik tambahan tidak boleh negatif.")
    private Integer biayaStikTambahan = 0;

    public String getIdBooking() { return idBooking; }
    public void setIdBooking(String idBooking) { this.idBooking = idBooking; }

    public String getIdMember() { return idMember; }
    public void setIdMember(String idMember) { this.idMember = idMember; }

    public String getIdUnit() { return idUnit; }
    public void setIdUnit(String idUnit) { this.idUnit = idUnit; }

    public String getJenisSewa() { return jenisSewa; }
    public void setJenisSewa(String jenisSewa) { this.jenisSewa = jenisSewa; }

    public LocalDateTime getWaktuMulai() { return waktuMulai; }
    public void setWaktuMulai(LocalDateTime waktuMulai) { this.waktuMulai = waktuMulai; }

    public Integer getDurasiJam() { return durasiJam; }
    public void setDurasiJam(Integer durasiJam) { this.durasiJam = durasiJam; }

    public Integer getJumlahStikTambahan() { return jumlahStikTambahan; }
    public void setJumlahStikTambahan(Integer v) { this.jumlahStikTambahan = v; }

    public Integer getBiayaStikTambahan() { return biayaStikTambahan; }
    public void setBiayaStikTambahan(Integer v) { this.biayaStikTambahan = v; }
}
