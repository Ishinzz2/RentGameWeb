package id.ac.rentgame.core.service;

import java.util.List;

/**
 * View model Laporan Pendapatan & Denda.
 *
 * Semua angka dihitung dari database nyata (tidak ada angka statis di
 * template). Komponen pendapatan mengikuti ERD v2:
 *   sewa dasar     = durasi_jam x tarif_per_jam_saat_booking
 *   stik tambahan  = biaya_stik_tambahan
 *   denda overtime = denda_overtime
 *   perpanjangan   = jumlah biaya_perpanjangan seluruh riwayat booking
 */
public class RingkasanPendapatan {

    public long jumlahSesi;
    public long totalJam;

    public int sewaDasar;
    public int stik;
    public int overtime;
    public int perpanjangan;
    public int total;

    public List<BarisRekap> perJenis;
    public List<BarisRekap> perTipe;

    public long getJumlahSesi() { return jumlahSesi; }
    public long getTotalJam() { return totalJam; }
    public int getSewaDasar() { return sewaDasar; }
    public int getStik() { return stik; }
    public int getOvertime() { return overtime; }
    public int getPerpanjangan() { return perpanjangan; }
    public int getTotal() { return total; }
    public List<BarisRekap> getPerJenis() { return perJenis; }
    public List<BarisRekap> getPerTipe() { return perTipe; }

    /** Satu baris rekap (per jenis sewa atau per tipe bilik). */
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
}
