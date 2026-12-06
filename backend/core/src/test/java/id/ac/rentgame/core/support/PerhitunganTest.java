package id.ac.rentgame.core.support;

import id.ac.rentgame.core.domain.BookingSesi;
import id.ac.rentgame.core.domain.PerpanjanganSewa;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Memverifikasi rumus nilai turunan terhadap angka Dataset v2 yang dipakai
 * sebagai acuan mockup (prompt_sewa_bawa_pulang_figcraft.md Tahap 6).
 *
 * Semua test murni (tanpa database) sehingga tidak bergantung pada MySQL.
 */
class PerhitunganTest {

    private BookingSesi booking(String id, String jenis, int durasi, int tarif,
                                int biayaStik, int denda) {
        BookingSesi b = new BookingSesi();
        b.setIdBooking(id);
        b.setJenisSewa(jenis);
        b.setTglMain(LocalDate.of(2026, 12, 4));
        b.setJamMulai(LocalTime.of(10, 0));
        b.setDurasiJam(durasi);
        b.setTarifPerJamSaatBooking(tarif);
        b.setBiayaStikTambahan(biayaStik);
        b.setDendaOvertime(denda);
        return b;
    }

    private PerpanjanganSewa ext(int tambahanJam, int biaya) {
        PerpanjanganSewa p = new PerpanjanganSewa();
        p.setTambahanDurasi(tambahanJam);
        p.setBiayaPerpanjangan(biaya);
        return p;
    }

    @Test
    @DisplayName("BKG-20260406: 24 jam x Rp 12.000 = Rp 288.000 tanpa perpanjangan")
    void totalTagihanBawaPulangKevin() {
        BookingSesi b = booking("BKG-20260406", Konstanta.JENIS_BAWA_PULANG, 24, 12000, 0, 0);
        assertEquals(288_000, Perhitungan.totalTagihan(b, List.of()));
        assertEquals(288_000, Perhitungan.sewaDasar(b));
    }

    @Test
    @DisplayName("BKG-20260407: estimasi 48 jam x Rp 10.000 = Rp 480.000")
    void estimasiBawaPulangMaya() {
        BookingSesi b = booking("BKG-20260407", Konstanta.JENIS_BAWA_PULANG, 48, 10000, 0, 0);
        assertEquals(480_000, Perhitungan.totalTagihan(b, List.of()));
    }

    @Test
    @DisplayName("BKG-20260380: 14 x 12.000 + 1 stik 12.000 = Rp 180.000")
    void totalDenganStikTambahan() {
        BookingSesi b = booking("BKG-20260380", Konstanta.JENIS_BAWA_PULANG, 14, 12000, 12000, 0);
        assertEquals(168_000, Perhitungan.sewaDasar(b));
        assertEquals(180_000, Perhitungan.totalTagihan(b, List.of()));
    }

    @Test
    @DisplayName("BKG-20260375: 10 x 10.000 = Rp 100.000")
    void totalBawaPulangYogi() {
        BookingSesi b = booking("BKG-20260375", Konstanta.JENIS_BAWA_PULANG, 10, 10000, 0, 0);
        assertEquals(100_000, Perhitungan.totalTagihan(b, List.of()));
    }

    @Test
    @DisplayName("BKG-20260401: 2 x 25.000 + stik 10.000 + perpanjangan 25.000 = Rp 85.000")
    void totalDiTempatDenganPerpanjangan() {
        BookingSesi b = booking("BKG-20260401", Konstanta.JENIS_DI_TEMPAT, 2, 25000, 10000, 0);
        List<PerpanjanganSewa> ext = List.of(ext(1, 25_000));
        assertEquals(50_000, Perhitungan.sewaDasar(b));
        assertEquals(25_000, Perhitungan.totalBiayaPerpanjangan(ext));
        assertEquals(1, Perhitungan.totalDurasiPerpanjangan(ext));
        assertEquals(85_000, Perhitungan.totalTagihan(b, ext));
    }

    @Test
    @DisplayName("Denda overtime ikut menambah total tagihan")
    void dendaOvertimeDihitung() {
        BookingSesi b = booking("BKG-20260401", Konstanta.JENIS_DI_TEMPAT, 2, 25000, 0, 15_000);
        assertEquals(65_000, Perhitungan.totalTagihan(b, List.of()));
    }

    @Test
    @DisplayName("Jadwal selesai awal = tgl_main + jam_mulai + durasi jam")
    void jadwalSelesaiAwal() {
        BookingSesi b = booking("BKG-20260406", Konstanta.JENIS_BAWA_PULANG, 24, 12000, 0, 0);
        assertEquals(LocalDateTime.of(2026, 12, 5, 10, 0), Perhitungan.jadwalSelesaiAwal(b));
    }

    @Test
    @DisplayName("Jadwal selesai null bila data jadwal belum lengkap")
    void jadwalSelesaiNullBilaTidakLengkap() {
        BookingSesi b = new BookingSesi();
        assertNull(Perhitungan.jadwalSelesaiAwal(b));
    }
}
