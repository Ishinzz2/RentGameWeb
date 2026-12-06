package id.ac.rentgame.core.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** tb_perpanjangan_sewa - Riwayat tambah durasi (extend). */
@Entity
@Table(name = "tb_perpanjangan_sewa")
public class PerpanjanganSewa {

    @Id
    @Column(name = "id_perpanjangan", length = 12, nullable = false)
    private String idPerpanjangan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_booking", nullable = false)
    private BookingSesi booking;

    @Column(name = "waktu_pengajuan", nullable = false)
    private LocalDateTime waktuPengajuan;

    @Column(name = "tambahan_durasi", nullable = false)
    private Integer tambahanDurasi;

    @Column(name = "biaya_perpanjangan", nullable = false)
    private Integer biayaPerpanjangan;

    @Column(name = "metode_bayar", length = 20, nullable = false)
    private String metodeBayar;

    @Column(name = "batas_kembali_lama", nullable = false)
    private LocalDateTime batasKembaliLama;

    @Column(name = "batas_kembali_baru", nullable = false)
    private LocalDateTime batasKembaliBaru;

    public String getIdPerpanjangan() { return idPerpanjangan; }
    public void setIdPerpanjangan(String idPerpanjangan) { this.idPerpanjangan = idPerpanjangan; }

    public BookingSesi getBooking() { return booking; }
    public void setBooking(BookingSesi booking) { this.booking = booking; }

    public LocalDateTime getWaktuPengajuan() { return waktuPengajuan; }
    public void setWaktuPengajuan(LocalDateTime waktuPengajuan) { this.waktuPengajuan = waktuPengajuan; }

    public Integer getTambahanDurasi() { return tambahanDurasi; }
    public void setTambahanDurasi(Integer tambahanDurasi) { this.tambahanDurasi = tambahanDurasi; }

    public Integer getBiayaPerpanjangan() { return biayaPerpanjangan; }
    public void setBiayaPerpanjangan(Integer biayaPerpanjangan) { this.biayaPerpanjangan = biayaPerpanjangan; }

    public String getMetodeBayar() { return metodeBayar; }
    public void setMetodeBayar(String metodeBayar) { this.metodeBayar = metodeBayar; }

    public LocalDateTime getBatasKembaliLama() { return batasKembaliLama; }
    public void setBatasKembaliLama(LocalDateTime batasKembaliLama) { this.batasKembaliLama = batasKembaliLama; }

    public LocalDateTime getBatasKembaliBaru() { return batasKembaliBaru; }
    public void setBatasKembaliBaru(LocalDateTime batasKembaliBaru) { this.batasKembaliBaru = batasKembaliBaru; }
}
