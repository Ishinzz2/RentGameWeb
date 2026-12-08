package id.ac.rentgame.core.service;

import java.util.List;

/**
 * View model Laporan Pendapatan & Denda (A8).
 *
 * Semua angka dihitung dari database nyata (tidak ada angka statis di template).
 * Komponen pendapatan mengikuti ERD v2:
 *   sewa dasar     = durasi_jam x tarif_per_jam_saat_booking
 *   stik tambahan  = biaya_stik_tambahan
 *   denda overtime = denda_overtime
 *   perpanjangan   = jumlah biaya_perpanjangan seluruh riwayat booking
 *
 * `totalBersih` adalah ESTIMASI pendapatan bersih: hanya baris berstatus
 * `Selesai` (sudah dibayar saat check-out). Booking Menunggu/Berjalan adalah
 * uang yang belum diterima, jadi tidak dihitung sebagai pendapatan bersih.
 * Skema tidak menyimpan biaya operasional, sehingga tidak ada komponen biaya
 * yang boleh dikurangkan tanpa mengarang angka.
 */
public class RingkasanPendapatan {

    /** "hari" | "bulan" | "tahun" | "semua". */
    public String periode = "tahun";
    /** Teks tampil, mis. "Tahun Ini · 2026". */
    public String periodeLabel = "Tahun Ini";
    /** Rentang tanggal siap cetak, mis. "01 Januari 2026 s.d. 08 Desember 2026". */
    public String rentang = "-";

    public long jumlahSesi;
    public long totalJam;
    public long sesiSelesai;

    public int sewaDasar;
    public int stik;
    public int overtime;
    public int perpanjangan;
    public int total;
    public int totalBersih;

    /** Rekap omzet per tipe bilik (VIP / Reguler). */
    public List<BarisRekap> perTipe;
    /** Rekap omzet per jenis sewa (Di Tempat / Bawa Pulang) — data pendukung. */
    public List<BarisRekap> perJenis;
    /** Rekap omzet per unit konsol, urut omzet tertinggi. */
    public List<BarisUnit> perUnit;

    public long getJumlahSesi() { return jumlahSesi; }
    public long getTotalJam() { return totalJam; }
    public long getSesiSelesai() { return sesiSelesai; }
    public int getSewaDasar() { return sewaDasar; }
    public int getStik() { return stik; }
    public int getOvertime() { return overtime; }
    public int getPerpanjangan() { return perpanjangan; }
    public int getTotal() { return total; }
    public int getTotalBersih() { return totalBersih; }
    public List<BarisRekap> getPerTipe() { return perTipe; }
    public List<BarisRekap> getPerJenis() { return perJenis; }
    public List<BarisUnit> getPerUnit() { return perUnit; }
    public String getPeriode() { return periode; }
    public String getPeriodeLabel() { return periodeLabel; }
    public String getRentang() { return rentang; }

    /** Satu baris rekap (per tipe bilik atau per jenis sewa). */
    public static class BarisRekap {
        public String label;
        public long sesi;
        public long jam;
        public int pendapatan;

        public BarisRekap(String label) { this.label = label; }

        public String getLabel() { return label; }
        public long getSesi() { return sesi; }
        public long getJam() { return jam; }
        public int getPendapatan() { return pendapatan; }
    }

    /** Satu baris rekap per unit konsol (kolom mengikuti A8 Laporan Pendapatan). */
    public static class BarisUnit {
        public String idUnit;
        public String namaKonsol;
        public String nomorBilik;
        public String tipeBilik;
        public long jam;
        public long sesi;
        public int omzet;

        public BarisUnit(String idUnit, String namaKonsol, String nomorBilik, String tipeBilik) {
            this.idUnit = idUnit;
            this.namaKonsol = namaKonsol;
            this.nomorBilik = nomorBilik;
            this.tipeBilik = tipeBilik;
        }

        public String getIdUnit() { return idUnit; }
        public String getNamaKonsol() { return namaKonsol; }
        public String getNomorBilik() { return nomorBilik; }
        public String getTipeBilik() { return tipeBilik; }
        public long getJam() { return jam; }
        public long getSesi() { return sesi; }
        public int getOmzet() { return omzet; }
        /** Baris kosong tetap ditampilkan (unit tanpa transaksi) — bukan angka karangan. */
        public boolean isKosong() { return sesi == 0; }
    }
}
