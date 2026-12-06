package id.ac.rentgame.core.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * tb_jaminan_sewa - Jaminan fisik / deposit khusus sewa Bawa Pulang.
 * nomor_identitas dan nominal_deposit bersifat kondisional (CHECK di database).
 */
@Entity
@Table(name = "tb_jaminan_sewa")
public class JaminanSewa {

    @Id
    @Column(name = "id_jaminan", length = 12, nullable = false)
    private String idJaminan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_booking", nullable = false)
    private BookingSesi booking;

    @Column(name = "jenis_jaminan", length = 25, nullable = false)
    private String jenisJaminan;

    @Column(name = "nomor_identitas", length = 30)
    private String nomorIdentitas;

    @Column(name = "nominal_deposit", nullable = false)
    private Integer nominalDeposit = 0;

    @Column(name = "waktu_serah", nullable = false)
    private LocalDateTime waktuSerah;

    @Column(name = "waktu_ambil_balik")
    private LocalDateTime waktuAmbilBalik;

    @Column(name = "status_jaminan", length = 20, nullable = false)
    private String statusJaminan = "Ditahan";

    public String getIdJaminan() { return idJaminan; }
    public void setIdJaminan(String idJaminan) { this.idJaminan = idJaminan; }

    public BookingSesi getBooking() { return booking; }
    public void setBooking(BookingSesi booking) { this.booking = booking; }

    public String getJenisJaminan() { return jenisJaminan; }
    public void setJenisJaminan(String jenisJaminan) { this.jenisJaminan = jenisJaminan; }

    public String getNomorIdentitas() { return nomorIdentitas; }
    public void setNomorIdentitas(String nomorIdentitas) { this.nomorIdentitas = nomorIdentitas; }

    public Integer getNominalDeposit() { return nominalDeposit; }
    public void setNominalDeposit(Integer nominalDeposit) { this.nominalDeposit = nominalDeposit; }

    public LocalDateTime getWaktuSerah() { return waktuSerah; }
    public void setWaktuSerah(LocalDateTime waktuSerah) { this.waktuSerah = waktuSerah; }

    public LocalDateTime getWaktuAmbilBalik() { return waktuAmbilBalik; }
    public void setWaktuAmbilBalik(LocalDateTime waktuAmbilBalik) { this.waktuAmbilBalik = waktuAmbilBalik; }

    public String getStatusJaminan() { return statusJaminan; }
    public void setStatusJaminan(String statusJaminan) { this.statusJaminan = statusJaminan; }

    /** Masking nomor identitas untuk portal Member: hanya 4 karakter terakhir. */
    public String getNomorIdentitasMasked() {
        if (nomorIdentitas == null || nomorIdentitas.isBlank()) return "";
        String bersih = nomorIdentitas.replaceAll("\\s", "");
        if (bersih.length() <= 4) return bersih;
        return "\u2022\u2022\u2022\u2022 \u2022\u2022\u2022\u2022 " + bersih.substring(bersih.length() - 4);
    }
}
