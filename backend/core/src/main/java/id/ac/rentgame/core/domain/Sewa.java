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
 * tb_sewa — detail transaksi BAWA PULANG (V5-4). Kunci berbagi dengan induk
 * (`id_booking`) lewat @MapsId, sehingga satu booking hanya punya satu baris.
 */
@Entity
@Table(name = "tb_sewa")
public class Sewa {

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

    @Column(name = "perlengkapan_dibawa", length = 150)
    private String perlengkapanDibawa;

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

    public String getPerlengkapanDibawa() { return perlengkapanDibawa; }
    public void setPerlengkapanDibawa(String v) { this.perlengkapanDibawa = v; }
}
