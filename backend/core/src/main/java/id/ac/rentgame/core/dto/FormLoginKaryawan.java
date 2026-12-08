package id.ac.rentgame.core.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Form login admin/kasir (tb_karyawan). Satu-satunya form berkredensial. */
public class FormLoginKaryawan {

    @NotBlank(message = "Username wajib diisi.")
    @Size(max = 30, message = "Username maksimal 30 karakter.")
    private String username;

    @NotBlank(message = "Kata sandi wajib diisi.")
    @Size(max = 100, message = "Kata sandi maksimal 100 karakter.")
    private String kataSandi;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getKataSandi() { return kataSandi; }
    public void setKataSandi(String kataSandi) { this.kataSandi = kataSandi; }
}
