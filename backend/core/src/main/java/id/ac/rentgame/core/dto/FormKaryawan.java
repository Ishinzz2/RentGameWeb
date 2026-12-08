package id.ac.rentgame.core.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Data form Karyawan (tb_karyawan, V5-1) — pemegang kendali akun admin.
 *
 * `kataSandi` HANYA diisi saat menambah karyawan baru atau saat ingin
 * mengganti kata sandi. Dikosongkan = kata sandi lama dipertahankan.
 * Nilai tersimpan selalu hash (lihat support/KataSandi), tidak pernah teks biasa.
 */
public class FormKaryawan {

    @NotBlank(message = "ID karyawan wajib diisi.")
    @Size(max = 10, message = "ID karyawan maksimal 10 karakter.")
    private String idKaryawan;

    @NotBlank(message = "Nama lengkap wajib diisi.")
    @Size(max = 100, message = "Nama lengkap maksimal 100 karakter.")
    private String namaLengkap;

    @NotBlank(message = "Username wajib diisi.")
    @Size(max = 30, message = "Username maksimal 30 karakter.")
    private String username;

    /** Kosong = kata sandi lama dipertahankan (mode ubah). */
    @Size(max = 100, message = "Kata sandi maksimal 100 karakter.")
    private String kataSandi;

    @NotBlank(message = "Peran wajib dipilih.")
    private String role = "Kasir";

    @Size(max = 15, message = "Nomor HP maksimal 15 karakter.")
    private String noHp;

    private Boolean statusAktif = Boolean.TRUE;

    @NotNull(message = "Tanggal masuk wajib diisi.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate tglMasuk;

    private boolean modeUbah;

    public String getIdKaryawan() { return idKaryawan; }
    public void setIdKaryawan(String idKaryawan) { this.idKaryawan = idKaryawan; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getKataSandi() { return kataSandi; }
    public void setKataSandi(String kataSandi) { this.kataSandi = kataSandi; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }

    public Boolean getStatusAktif() { return statusAktif; }
    public void setStatusAktif(Boolean statusAktif) { this.statusAktif = statusAktif; }

    public LocalDate getTglMasuk() { return tglMasuk; }
    public void setTglMasuk(LocalDate tglMasuk) { this.tglMasuk = tglMasuk; }

    public boolean isModeUbah() { return modeUbah; }
    public void setModeUbah(boolean modeUbah) { this.modeUbah = modeUbah; }

    /**
     * Isi form dari entity (mode ubah). Kata sandi sengaja TIDAK diisikan:
     * hash tersimpan tidak pernah dikirim balik ke form — kosong berarti
     * kata sandi lama dipertahankan.
     */
    public static FormKaryawan dari(id.ac.rentgame.core.domain.Karyawan k) {
        FormKaryawan f = new FormKaryawan();
        f.setIdKaryawan(k.getIdKaryawan());
        f.setNamaLengkap(k.getNamaLengkap());
        f.setUsername(k.getUsername());
        f.setRole(k.getRole());
        f.setNoHp(k.getNoHp());
        f.setStatusAktif(k.getStatusAktif());
        f.setTglMasuk(k.getTglMasuk());
        f.setModeUbah(true);
        return f;
    }
}
