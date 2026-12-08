package id.ac.rentgame.core.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * tb_jaminan_sewa — Jaminan fisik / deposit, KHUSUS Bawa Pulang (SKEMA v5).
 *
 * [V5-3] PRIMARY KEY bukan lagi `id_jaminan`, melainkan `nomor_identitas`.
 *   - KTP / SIM / Kartu Pelajar : nomor identitas asli, nominal_deposit = 0
 *   - Deposit Tunai             : nomor kuitansi `DEP-YYYYMMDD-NNN`, nominal > 0
 * Aturan kondisional itu ditegakkan CHECK `chk_jaminan_kondisional` di MySQL
 * dan dicerminkan JaminanService sebagai pesan yang bisa dibaca kasir.
 */
@Entity
@Table(name = "tb_jaminan_sewa")
public class JaminanSewa {

    @Id
    @Column(name = "nomor_identitas", length = 30, nullable = false)
    private String nomorIdentitas;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_booking", nullable = false)
    private BookingSesi booking;

    @Column(name = "jenis_jaminan", length = 25, nullable = false)
    private String jenisJaminan;

    @Column(name = "nominal_deposit", nullable = false)
    private Integer nominalDeposit = 0;

    @Column(name = "waktu_serah", nullable = false)
    private LocalDateTime waktuSerah;

    @Column(name = "waktu_ambil_balik")
    private LocalDateTime waktuAmbilBalik;

    @Column(name = "status_jaminan", length = 20, nullable = false)
    private String statusJaminan = "Ditahan";

    public String getNomorIdentitas() { return nomorIdentitas; }
    public void setNomorIdentitas(String nomorIdentitas) { this.nomorIdentitas = nomorIdentitas; }

    public BookingSesi getBooking() { return booking; }
    public void setBooking(BookingSesi booking) { this.booking = booking; }

    public String getJenisJaminan() { return jenisJaminan; }
    public void setJenisJaminan(String jenisJaminan) { this.jenisJaminan = jenisJaminan; }

    public Integer getNominalDeposit() { return nominalDeposit; }
    public void setNominalDeposit(Integer nominalDeposit) { this.nominalDeposit = nominalDeposit == null ? 0 : nominalDeposit; }

    public LocalDateTime getWaktuSerah() { return waktuSerah; }
    public void setWaktuSerah(LocalDateTime waktuSerah) { this.waktuSerah = waktuSerah; }

    public LocalDateTime getWaktuAmbilBalik() { return waktuAmbilBalik; }
    public void setWaktuAmbilBalik(LocalDateTime waktuAmbilBalik) { this.waktuAmbilBalik = waktuAmbilBalik; }

    public String getStatusJaminan() { return statusJaminan; }
    public void setStatusJaminan(String statusJaminan) { this.statusJaminan = statusJaminan; }

    public boolean isDeposit() { return "Deposit Tunai".equals(jenisJaminan); }

    /** Masking nomor identitas untuk portal Member: hanya 4 karakter terakhir. */
    public String getNomorIdentitasMasked() {
        if (nomorIdentitas == null || nomorIdentitas.isBlank()) return "";
        if (nomorIdentitas.startsWith("DEP-")) return nomorIdentitas;
        String bersih = nomorIdentitas.replaceAll("\\s", "");
        if (bersih.length() <= 4) return bersih;
        return "\u2022\u2022\u2022\u2022 \u2022\u2022\u2022\u2022 " + bersih.substring(bersih.length() - 4);
    }

    /** Nilai yang ditampilkan pada tabel: nominal bila deposit, nomor bila kartu. */
    public String getNilaiTampil() {
        if (isDeposit()) {
            return id.ac.rentgame.core.support.Format.rupiah(nominalDeposit);
        }
        return nomorIdentitas;
    }
}
