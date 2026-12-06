package id.ac.rentgame.core.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Form M0 "Pilih Peran / Masuk" pada portal Member.
 *
 * Ini BUKAN autentikasi: tidak ada password, tidak ada pembuatan akun. Member
 * cukup menyebut id_member dan no_hp yang sudah terdaftar di tb_member, sesuai
 * desain Member/M0-PilihPeran (Field/IDMember + Field/NomorHPTerdaftar).
 */
public class FormMasuk {

    @NotBlank(message = "ID member wajib diisi.")
    @Size(max = 10, message = "ID member maksimal 10 karakter.")
    private String idMember;

    @NotBlank(message = "Nomor HP wajib diisi.")
    @Size(max = 15, message = "Nomor HP maksimal 15 karakter.")
    private String noHp;

    public String getIdMember() { return idMember; }
    public void setIdMember(String idMember) { this.idMember = idMember; }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }
}
