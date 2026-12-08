package id.ac.rentgame.core.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * tb_karyawan — pemegang kendali akun admin (V5-1).
 *
 * Kata sandi TIDAK pernah disimpan sebagai teks biasa: kolom `password_hash`
 * berisi `pbkdf2$<iterasi>$<saltB64>$<hashB64>` dan diverifikasi
 * {@code id.ac.rentgame.core.support.KataSandi}.
 */
@Entity
@Table(name = "tb_karyawan")
public class Karyawan {

    @Id
    @Column(name = "id_karyawan", length = 10, nullable = false)
    private String idKaryawan;

    @Column(name = "nama_lengkap", length = 100, nullable = false)
    private String namaLengkap;

    @Column(name = "username", length = 30, nullable = false, unique = true)
    private String username;

    @Column(name = "password_hash", length = 160, nullable = false)
    private String passwordHash;

    @Column(name = "role", length = 10, nullable = false)
    private String role = "Kasir";

    @Column(name = "no_hp", length = 15)
    private String noHp;

    @Column(name = "status_aktif", nullable = false)
    private Boolean statusAktif = Boolean.TRUE;

    @Column(name = "tgl_masuk", nullable = false)
    private LocalDate tglMasuk;

    @Column(name = "waktu_dibuat", insertable = false, updatable = false)
    private LocalDateTime waktuDibuat;

    public String getIdKaryawan() { return idKaryawan; }
    public void setIdKaryawan(String idKaryawan) { this.idKaryawan = idKaryawan; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }

    public Boolean getStatusAktif() { return statusAktif; }
    public void setStatusAktif(Boolean statusAktif) { this.statusAktif = statusAktif; }
    public boolean isAktif() { return Boolean.TRUE.equals(statusAktif); }

    public LocalDate getTglMasuk() { return tglMasuk; }
    public void setTglMasuk(LocalDate tglMasuk) { this.tglMasuk = tglMasuk; }

    public LocalDateTime getWaktuDibuat() { return waktuDibuat; }

    /** Badge kaca untuk peran (Admin = info, Kasir = netral). */
    public String getBadgeRole() {
        return "Admin".equals(role) ? "nb-badge nb-badge--info" : "nb-badge";
    }

    public String getBadgeStatus() {
        return isAktif() ? "nb-badge nb-badge--success" : "nb-badge nb-badge--danger";
    }

    public String getStatusTeks() { return isAktif() ? "Aktif" : "Nonaktif"; }
}
