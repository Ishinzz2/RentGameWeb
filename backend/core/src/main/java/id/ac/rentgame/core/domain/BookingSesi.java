package id.ac.rentgame.core.domain;

import jakarta.persistence.*;
import id.ac.rentgame.core.support.Format;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * tb_booking — INDUK transaksi (SKEMA v5).
 *
 * PERUBAHAN v5 yang dijaga kelas ini:
 *   [V5-2] `tgl_main` + `jam_mulai` DIGABUNG menjadi satu kolom `waktu_mulai`
 *          (DATETIME). Getter lama `getTglMain()`/`getJamMulai()` dipertahankan
 *          sebagai turunan supaya template tidak perlu diubah serentak.
 *   [V5-4] `jumlah_stik_tambahan` / `biaya_stik_tambahan` / `denda_overtime`
 *          PINDAH ke tabel anak `tb_sewa` (Bawa Pulang) atau
 *          `tb_main_di_tempat` (Di Tempat). Di kelas ini nilainya @Transient,
 *          diisi BookingService dari anak yang sesuai agar template tetap
 *          membaca nama field yang sama.
 *   [V5-5] `id_karyawan` mencatat kasir/admin yang menangani transaksi.
 *
 * Bidang @Transient lain tetap NILAI TURUNAN (jadwal selesai, batas kembali,
 * total tagihan, sisa waktu) — tidak pernah disimpan ke database.
 */
@Entity
@Table(name = "tb_booking")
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

    /** [V5-2] titik awal waktu: tanggal + jam menyatu. */
    @Column(name = "waktu_mulai", nullable = false)
    private LocalDateTime waktuMulai;

    @Column(name = "durasi_jam", nullable = false)
    private Integer durasiJam;

    @Column(name = "tarif_per_jam_saat_booking", nullable = false)
    private Integer tarifPerJamSaatBooking;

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

    /** [V5-5] kasir/admin yang menangani (FK tb_karyawan, NULL bila belum). */
    @Column(name = "id_karyawan", length = 10)
    private String idKaryawan;

    @Column(name = "waktu_dibuat", insertable = false, updatable = false)
    private LocalDateTime waktuDibuat;

    @OneToMany(mappedBy = "booking", fetch = FetchType.LAZY)
    private List<JaminanSewa> daftarJaminan = new ArrayList<>();

    @OneToMany(mappedBy = "booking", fetch = FetchType.LAZY)
    private List<PerpanjanganSewa> daftarPerpanjangan = new ArrayList<>();

    // --- [V5-4] nilai dari tabel anak (diisi BookingService) -----------------
    @Transient private Integer jumlahStikTambahan = 0;
    @Transient private Integer biayaStikTambahan = 0;
    @Transient private Integer dendaOvertime = 0;
    /** Nama karyawan penanggung jawab (diisi BookingService, untuk tampilan). */
    @Transient private String namaKaryawan;

    // --- Nilai turunan (dihitung, tidak dipetakan ke kolom) -----------------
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

    public LocalDateTime getWaktuMulai() { return waktuMulai; }
    public void setWaktuMulai(LocalDateTime waktuMulai) { this.waktuMulai = waktuMulai; }

    /** Turunan [V5-2]: tanggal bagian dari waktu_mulai (kompatibilitas template). */
    public LocalDate getTglMain() { return waktuMulai == null ? null : waktuMulai.toLocalDate(); }

    /** Turunan [V5-2]: jam bagian dari waktu_mulai (kompatibilitas template). */
    public LocalTime getJamMulai() { return waktuMulai == null ? null : waktuMulai.toLocalTime(); }

    public Integer getDurasiJam() { return durasiJam; }
    public void setDurasiJam(Integer durasiJam) { this.durasiJam = durasiJam; }

    public Integer getTarifPerJamSaatBooking() { return tarifPerJamSaatBooking; }
    public void setTarifPerJamSaatBooking(Integer v) { this.tarifPerJamSaatBooking = v; }

    public Integer getJumlahStikTambahan() { return jumlahStikTambahan; }
    public void setJumlahStikTambahan(Integer v) { this.jumlahStikTambahan = v == null ? 0 : v; }

    public Integer getBiayaStikTambahan() { return biayaStikTambahan; }
    public void setBiayaStikTambahan(Integer v) { this.biayaStikTambahan = v == null ? 0 : v; }

    public Integer getDendaOvertime() { return dendaOvertime; }
    public void setDendaOvertime(Integer v) { this.dendaOvertime = v == null ? 0 : v; }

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

    public String getIdKaryawan() { return idKaryawan; }
    public void setIdKaryawan(String idKaryawan) { this.idKaryawan = idKaryawan; }

    public LocalDateTime getWaktuDibuat() { return waktuDibuat; }

    public String getNamaKaryawan() { return namaKaryawan; }
    public void setNamaKaryawan(String namaKaryawan) { this.namaKaryawan = namaKaryawan; }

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

    public String getBatasKembaliEfektifTeks() { return Format.tanggalJam(batasKembaliEfektif); }
    public String getJadwalSelesaiAwalTeks() { return Format.tanggalJam(jadwalSelesaiAwal); }
    public String getTotalTagihanTeks() { return Format.rupiah(totalTagihanSesi); }
    public String getTotalPerpanjanganTeks() { return Format.rupiah(totalPerpanjangan); }
    public String getSisaWaktuTeks() { return sisaMenit == null ? "-" : Format.sisaWaktu(sisaMenit); }
    public String getWaktuMulaiTeks() { return Format.tanggalJam(waktuMulai); }

    public boolean isBawaPulang() { return "Bawa Pulang".equals(jenisSewa); }
    public boolean isTerlambat() { return sisaMenit != null && sisaMenit < 0; }
    public boolean isBerjalan() { return "Berjalan".equals(statusBooking); }
    public boolean isSelesai() { return "Selesai".equals(statusBooking); }
}
