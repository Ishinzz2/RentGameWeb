package id.ac.rentgame.core.domain;

import jakarta.persistence.*;
import id.ac.rentgame.core.support.Format;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * tb_booking_sesi - Reservasi, sesi main / bawa pulang, dan pembayaran.
 *
 * Kolom metode_bayar NULL-able (penyesuaian P3): form "Buat Booking Baru"
 * tidak memiliki field metode_bayar; nilainya diisi saat check-out.
 * Lihat docs/SCHEMA-NOTES.md.
 *
 * Bidang bertanda @Transient adalah NILAI TURUNAN (tidak pernah disimpan ke
 * database) yang dihitung BookingService: jadwal selesai, batas kembali
 * efektif, total perpanjangan, total tagihan sesi, dan sisa waktu.
 */
@Entity
@Table(name = "tb_booking_sesi")
public class BookingSesi {

    @Id
    @Column(name = "id_booking", length = 12, nullable = false)
    private String idBooking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_member", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_unit", nullable = false)
    private UnitKonsol unit;

    @Column(name = "jenis_sewa", length = 15, nullable = false)
    private String jenisSewa = "Di Tempat";

    @Column(name = "tgl_main", nullable = false)
    private LocalDate tglMain;

    @Column(name = "jam_mulai", nullable = false)
    private LocalTime jamMulai;

    @Column(name = "durasi_jam", nullable = false)
    private Integer durasiJam;

    @Column(name = "tarif_per_jam_saat_booking", nullable = false)
    private Integer tarifPerJamSaatBooking;

    @Column(name = "jumlah_stik_tambahan", nullable = false)
    private Integer jumlahStikTambahan = 0;

    @Column(name = "biaya_stik_tambahan", nullable = false)
    private Integer biayaStikTambahan = 0;

    @Column(name = "denda_overtime", nullable = false)
    private Integer dendaOvertime = 0;

    @Column(name = "waktu_checkin")
    private LocalDateTime waktuCheckin;

    @Column(name = "waktu_checkout")
    private LocalDateTime waktuCheckout;

    @Column(name = "waktu_bayar")
    private LocalDateTime waktuBayar;

    @Column(name = "metode_bayar", length = 20)
    private String metodeBayar;

    @Column(name = "status_booking", length = 15, nullable = false)
    private String statusBooking = "Menunggu";

    @OneToMany(mappedBy = "booking", fetch = FetchType.LAZY)
    private List<JaminanSewa> daftarJaminan = new ArrayList<>();

    @OneToMany(mappedBy = "booking", fetch = FetchType.LAZY)
    private List<PerpanjanganSewa> daftarPerpanjangan = new ArrayList<>();

    // --- Nilai turunan (dihitung BookingService, tidak dipetakan ke kolom) ---
    @Transient private LocalDateTime jadwalSelesaiAwal;
    @Transient private LocalDateTime batasKembaliEfektif;
    @Transient private Integer totalPerpanjangan = 0;
    @Transient private Integer totalDurasiPerpanjangan = 0;
    @Transient private Integer totalTagihanSesi = 0;
    @Transient private Long sisaMenit;

    public String getIdBooking() { return idBooking; }
    public void setIdBooking(String idBooking) { this.idBooking = idBooking; }

    public Member getMember() { return member; }
    public void setMember(Member member) { this.member = member; }

    public UnitKonsol getUnit() { return unit; }
    public void setUnit(UnitKonsol unit) { this.unit = unit; }

    public String getJenisSewa() { return jenisSewa; }
    public void setJenisSewa(String jenisSewa) { this.jenisSewa = jenisSewa; }

    public LocalDate getTglMain() { return tglMain; }
    public void setTglMain(LocalDate tglMain) { this.tglMain = tglMain; }

    public LocalTime getJamMulai() { return jamMulai; }
    public void setJamMulai(LocalTime jamMulai) { this.jamMulai = jamMulai; }

    public Integer getDurasiJam() { return durasiJam; }
    public void setDurasiJam(Integer durasiJam) { this.durasiJam = durasiJam; }

    public Integer getTarifPerJamSaatBooking() { return tarifPerJamSaatBooking; }
    public void setTarifPerJamSaatBooking(Integer tarifPerJamSaatBooking) { this.tarifPerJamSaatBooking = tarifPerJamSaatBooking; }

    public Integer getJumlahStikTambahan() { return jumlahStikTambahan; }
    public void setJumlahStikTambahan(Integer jumlahStikTambahan) { this.jumlahStikTambahan = jumlahStikTambahan; }

    public Integer getBiayaStikTambahan() { return biayaStikTambahan; }
    public void setBiayaStikTambahan(Integer biayaStikTambahan) { this.biayaStikTambahan = biayaStikTambahan; }

    public Integer getDendaOvertime() { return dendaOvertime; }
    public void setDendaOvertime(Integer dendaOvertime) { this.dendaOvertime = dendaOvertime; }

    public LocalDateTime getWaktuCheckin() { return waktuCheckin; }
    public void setWaktuCheckin(LocalDateTime waktuCheckin) { this.waktuCheckin = waktuCheckin; }

    public LocalDateTime getWaktuCheckout() { return waktuCheckout; }
    public void setWaktuCheckout(LocalDateTime waktuCheckout) { this.waktuCheckout = waktuCheckout; }

    public LocalDateTime getWaktuBayar() { return waktuBayar; }
    public void setWaktuBayar(LocalDateTime waktuBayar) { this.waktuBayar = waktuBayar; }

    public String getMetodeBayar() { return metodeBayar; }
    public void setMetodeBayar(String metodeBayar) { this.metodeBayar = metodeBayar; }

    public String getStatusBooking() { return statusBooking; }
    public void setStatusBooking(String statusBooking) { this.statusBooking = statusBooking; }

    public List<JaminanSewa> getDaftarJaminan() { return daftarJaminan; }
    public List<PerpanjanganSewa> getDaftarPerpanjangan() { return daftarPerpanjangan; }

    // --- Turunan -----------------------------------------------------------
    public LocalDateTime getJadwalSelesaiAwal() { return jadwalSelesaiAwal; }
    public void setJadwalSelesaiAwal(LocalDateTime v) { this.jadwalSelesaiAwal = v; }

    public LocalDateTime getBatasKembaliEfektif() { return batasKembaliEfektif; }
    public void setBatasKembaliEfektif(LocalDateTime v) { this.batasKembaliEfektif = v; }

    public Integer getTotalPerpanjangan() { return totalPerpanjangan; }
    public void setTotalPerpanjangan(Integer v) { this.totalPerpanjangan = v; }

    public Integer getTotalDurasiPerpanjangan() { return totalDurasiPerpanjangan; }
    public void setTotalDurasiPerpanjangan(Integer v) { this.totalDurasiPerpanjangan = v; }

    public Integer getTotalTagihanSesi() { return totalTagihanSesi; }
    public void setTotalTagihanSesi(Integer v) { this.totalTagihanSesi = v; }

    public Long getSisaMenit() { return sisaMenit; }
    public void setSisaMenit(Long sisaMenit) { this.sisaMenit = sisaMenit; }

    /** Nilai turunan sebagai teks siap tampil (read-only di UI). */
    public String getBatasKembaliEfektifTeks() { return Format.tanggalJam(batasKembaliEfektif); }
    public String getJadwalSelesaiAwalTeks() { return Format.tanggalJam(jadwalSelesaiAwal); }
    public String getTotalTagihanTeks() { return Format.rupiah(totalTagihanSesi); }
    public String getTotalPerpanjanganTeks() { return Format.rupiah(totalPerpanjangan); }
    public String getSisaWaktuTeks() { return sisaMenit == null ? "-" : Format.sisaWaktu(sisaMenit); }

    public boolean isBawaPulang() { return "Bawa Pulang".equals(jenisSewa); }
    public boolean isTerlambat() { return sisaMenit != null && sisaMenit < 0; }
    public boolean isBerjalan() { return "Berjalan".equals(statusBooking); }
}
