package id.ac.rentgame.core.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Data form "Buat Booking Baru".
 *
 * Field mengikuti Sub-PRD 2.A bagian Booking: id_booking, id_member, id_unit,
 * tgl_main, jam_mulai, durasi_jam, jumlah_stik_tambahan, biaya_stik_tambahan.
 * jenis_sewa ditambahkan sesuai ERD v2 (ENUM 'Di Tempat' / 'Bawa Pulang').
 *
 * tarif_per_jam_saat_booking TIDAK diinput: nilainya diambil dari master unit
 * saat disimpan (snapshot tarif), sesuai aturan "tidak ada input untuk nilai
 * turunan".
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

    @NotNull(message = "Tanggal main wajib diisi.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tglMain;

    @NotNull(message = "Jam mulai wajib diisi.")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime jamMulai;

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

    public LocalDate getTglMain() { return tglMain; }
    public void setTglMain(LocalDate tglMain) { this.tglMain = tglMain; }

    public LocalTime getJamMulai() { return jamMulai; }
    public void setJamMulai(LocalTime jamMulai) { this.jamMulai = jamMulai; }

    public Integer getDurasiJam() { return durasiJam; }
    public void setDurasiJam(Integer durasiJam) { this.durasiJam = durasiJam; }

    public Integer getJumlahStikTambahan() { return jumlahStikTambahan; }
    public void setJumlahStikTambahan(Integer v) { this.jumlahStikTambahan = v; }

    public Integer getBiayaStikTambahan() { return biayaStikTambahan; }
    public void setBiayaStikTambahan(Integer v) { this.biayaStikTambahan = v; }
}
