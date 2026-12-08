package id.ac.rentgame.core.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Form M0 "Pilih Peran / Masuk" pada portal Member.
 *
 * SEJAK v3: tidak ada kredensial sama sekali. Member cukup MEMILIH dirinya dari
 * daftar member terdaftar (dropdown), lalu sesi web menyimpan id_member.
 * Nomor HP tetap dibaca untuk ditampilkan sebagai konfirmasi, tetapi tidak
 * pernah dicocokkan sebagai kata sandi — riwayat pencocokan id+hp dihapus
 * atas permintaan operator ("hilangkan kredensial yang dibutuhkan untuk login").
 */
public class FormMasuk {

    @NotBlank(message = "Pilih member terlebih dahulu.")
    @Size(max = 10, message = "ID member maksimal 10 karakter.")
    private String idMember;

    /** Hanya untuk tampilan konfirmasi; tidak divalidasi, tidak dicocokkan. */
    private String noHp;

    public String getIdMember() { return idMember; }
    public void setIdMember(String idMember) { this.idMember = idMember; }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }
}
