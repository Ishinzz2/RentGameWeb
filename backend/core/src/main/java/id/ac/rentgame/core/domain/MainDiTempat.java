package id.ac.rentgame.core.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * tb_main_di_tempat — detail transaksi MAIN DI TEMPAT (V5-4).
 * Kunci berbagi dengan induk (`id_booking`) lewat @MapsId.
 */
@Entity
@Table(name = "tb_main_di_tempat")
public class MainDiTempat {

    @Id
    @Column(name = "id_booking", length = 12, nullable = false)
    private String idBooking;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_booking")
    private BookingSesi booking;

    @Column(name = "jumlah_stik_tambahan", nullable = false)
    private Integer jumlahStikTambahan = 0;

    @Column(name = "biaya_stik_tambahan", nullable = false)
    private Integer biayaStikTambahan = 0;

    @Column(name = "denda_overtime", nullable = false)
    private Integer dendaOvertime = 0;

    @Column(name = "nomor_bilik_snapshot", length = 20)
    private String nomorBilikSnapshot;

    public String getIdBooking() { return idBooking; }
    public void setIdBooking(String idBooking) { this.idBooking = idBooking; }

    public BookingSesi getBooking() { return booking; }
    public void setBooking(BookingSesi booking) { this.booking = booking; }

    public Integer getJumlahStikTambahan() { return jumlahStikTambahan; }
    public void setJumlahStikTambahan(Integer v) { this.jumlahStikTambahan = v == null ? 0 : v; }

    public Integer getBiayaStikTambahan() { return biayaStikTambahan; }
    public void setBiayaStikTambahan(Integer v) { this.biayaStikTambahan = v == null ? 0 : v; }

    public Integer getDendaOvertime() { return dendaOvertime; }
    public void setDendaOvertime(Integer v) { this.dendaOvertime = v == null ? 0 : v; }

    public String getNomorBilikSnapshot() { return nomorBilikSnapshot; }
    public void setNomorBilikSnapshot(String v) { this.nomorBilikSnapshot = v; }
}
