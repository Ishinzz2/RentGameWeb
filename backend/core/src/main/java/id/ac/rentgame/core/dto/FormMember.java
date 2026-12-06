package id.ac.rentgame.core.dto;

import id.ac.rentgame.core.domain.Member;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Data form Member (tambah / ubah).
 *
 * Batas panjang mengikuti kolom MySQL pada database/01-schema.sql:
 *   id_member VARCHAR(10), nama_lengkap VARCHAR(100), no_hp VARCHAR(15),
 *   email VARCHAR(100), alamat TEXT, tgl_daftar DATE.
 * email dan alamat opsional (penyesuaian P1/P2, lihat docs/SCHEMA-NOTES.md).
 */
public class FormMember {

    @NotBlank(message = "ID member wajib diisi.")
    @Size(max = 10, message = "ID member maksimal 10 karakter.")
    private String idMember;

    @NotBlank(message = "Nama lengkap wajib diisi.")
    @Size(max = 100, message = "Nama lengkap maksimal 100 karakter.")
    private String namaLengkap;

    @NotBlank(message = "Nomor HP wajib diisi.")
    @Size(max = 15, message = "Nomor HP maksimal 15 karakter.")
    private String noHp;

    @Email(message = "Format email tidak valid.")
    @Size(max = 100, message = "Email maksimal 100 karakter.")
    private String email;

    private String alamat;

    @NotNull(message = "Tanggal daftar wajib diisi.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tglDaftar;

    /** true bila form sedang menyunting data yang sudah ada (ID tidak boleh diubah). */
    private boolean modeUbah;

    public static FormMember dari(Member m) {
        FormMember f = new FormMember();
        f.idMember = m.getIdMember();
        f.namaLengkap = m.getNamaLengkap();
        f.noHp = m.getNoHp();
        f.email = m.getEmail();
        f.alamat = m.getAlamat();
        f.tglDaftar = m.getTglDaftar();
        f.modeUbah = true;
        return f;
    }

    public String getIdMember() { return idMember; }
    public void setIdMember(String idMember) { this.idMember = idMember; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    public LocalDate getTglDaftar() { return tglDaftar; }
    public void setTglDaftar(LocalDate tglDaftar) { this.tglDaftar = tglDaftar; }

    public boolean isModeUbah() { return modeUbah; }
    public void setModeUbah(boolean modeUbah) { this.modeUbah = modeUbah; }
}
