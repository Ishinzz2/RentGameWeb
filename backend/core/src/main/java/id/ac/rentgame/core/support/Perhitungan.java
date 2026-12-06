package id.ac.rentgame.core.support;

import id.ac.rentgame.core.domain.BookingSesi;
import id.ac.rentgame.core.domain.PerpanjanganSewa;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Perhitungan nilai turunan booking (tidak pernah disimpan ke database).
 *
 * Rumus mengikuti ERD v2 / prompt_sewa_bawa_pulang_figcraft.md:
 *   jadwal selesai      = tgl_main + jam_mulai + durasi_jam
 *   batas kembali       = jadwal selesai + total durasi perpanjangan
 *   total tagihan sesi  = durasi_jam x tarif_per_jam_saat_booking
 *                         + biaya_stik_tambahan + denda_overtime
 *                         + total biaya perpanjangan
 * Tidak ada tarif harian terpisah untuk Bawa Pulang.
 */
public final class Perhitungan {

    private Perhitungan() {}

    public static LocalDateTime jadwalSelesaiAwal(BookingSesi b) {
        if (b.getTglMain() == null || b.getJamMulai() == null || b.getDurasiJam() == null) return null;
        return LocalDateTime.of(b.getTglMain(), b.getJamMulai()).plusHours(b.getDurasiJam());
    }

    public static int totalBiayaPerpanjangan(List<PerpanjanganSewa> daftar) {
        int total = 0;
        if (daftar == null) return 0;
        for (PerpanjanganSewa p : daftar) {
            if (p.getBiayaPerpanjangan() != null) total += p.getBiayaPerpanjangan();
        }
        return total;
    }

    public static int totalDurasiPerpanjangan(List<PerpanjanganSewa> daftar) {
        int total = 0;
        if (daftar == null) return 0;
        for (PerpanjanganSewa p : daftar) {
            if (p.getTambahanDurasi() != null) total += p.getTambahanDurasi();
        }
        return total;
    }

    /** Sewa dasar + stik + denda overtime + seluruh biaya perpanjangan. */
    public static int totalTagihan(BookingSesi b, List<PerpanjanganSewa> perpanjangan) {
        int sewaDasar = (b.getDurasiJam() == null ? 0 : b.getDurasiJam())
                * (b.getTarifPerJamSaatBooking() == null ? 0 : b.getTarifPerJamSaatBooking());
        int stik = b.getBiayaStikTambahan() == null ? 0 : b.getBiayaStikTambahan();
        int denda = b.getDendaOvertime() == null ? 0 : b.getDendaOvertime();
        return sewaDasar + stik + denda + totalBiayaPerpanjangan(perpanjangan);
    }

    /** Sewa dasar saja (dipakai panel rincian tagihan). */
    public static int sewaDasar(BookingSesi b) {
        if (b.getDurasiJam() == null || b.getTarifPerJamSaatBooking() == null) return 0;
        return b.getDurasiJam() * b.getTarifPerJamSaatBooking();
    }
}
