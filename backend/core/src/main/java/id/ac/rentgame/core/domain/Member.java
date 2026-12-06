package id.ac.rentgame.core.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * tb_member — Data pelanggan / penyewa.
 *
 * Catatan skema: email dan alamat NULL-able (penyesuaian P1/P2, lihat
 * docs/SCHEMA-NOTES.md). Nilai id_member diisi aplikasi (VARCHAR 10),
 * bukan auto-increment.
 */
@Entity
@Table(name = "tb_member")
public class Member {

    @Id
    @Column(name = "id_member", length = 10, nullable = false)
    private String idMember;

    @Column(name = "nama_lengkap", length = 100, nullable = false)
    private String namaLengkap;

    @Column(name = "no_hp", length = 15, nullable = false, unique = true)
    private String noHp;

    @Column(name = "email", length = 100, unique = true)
    private String email;

    @Column(name = "alamat", columnDefinition = "TEXT")
    private String alamat;

    @Column(name = "tgl_daftar", nullable = false)
    private LocalDate tglDaftar;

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

    /** Aturan 0.3.6 — peringatan lunak bila alamat kosong pada sewa Bawa Pulang. */
    public boolean isAlamatKosong() {
        return alamat == null || alamat.isBlank();
    }
}
