package id.ac.rentgame.core.support;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Badge status harus memetakan ENUM database ke kelas warna yang benar
 * (hijau = selesai/tersedia, biru = menunggu, kuning = berjalan/dipakai,
 * merah = batal/maintenance/disita).
 */
class KonstantaTest {

    @Test
    @DisplayName("Badge booking: Menunggu biru, Berjalan kuning, Selesai hijau, Batal merah")
    void badgeBooking() {
        assertEquals("nb-badge nb-badge--info", Konstanta.badgeBooking(Konstanta.STATUS_MENUNGGU));
        assertEquals("nb-badge nb-badge--warning", Konstanta.badgeBooking(Konstanta.STATUS_BERJALAN));
        assertEquals("nb-badge nb-badge--success", Konstanta.badgeBooking(Konstanta.STATUS_SELESAI));
        assertEquals("nb-badge nb-badge--danger", Konstanta.badgeBooking(Konstanta.STATUS_BATAL));
    }

    @Test
    @DisplayName("Badge unit: Tersedia hijau, Dipakai kuning, Maintenance merah")
    void badgeUnit() {
        assertEquals("nb-badge nb-badge--success", Konstanta.badgeUnit(Konstanta.UNIT_TERSEDIA));
        assertEquals("nb-badge nb-badge--warning", Konstanta.badgeUnit(Konstanta.UNIT_DIPAKAI));
        assertEquals("nb-badge nb-badge--danger", Konstanta.badgeUnit(Konstanta.UNIT_MAINTENANCE));
    }

    @Test
    @DisplayName("Badge jaminan: Ditahan kuning, Dikembalikan hijau, Disita merah")
    void badgeJaminan() {
        assertEquals("nb-badge nb-badge--warning", Konstanta.badgeJaminan(Konstanta.JAMINAN_DITAHAN));
        assertEquals("nb-badge nb-badge--success", Konstanta.badgeJaminan(Konstanta.JAMINAN_DIKEMBALIKAN));
        assertEquals("nb-badge nb-badge--danger", Konstanta.badgeJaminan(Konstanta.JAMINAN_DISITA));
    }

    @Test
    @DisplayName("Nilai ENUM identik dengan skema database")
    void nilaiEnumSesuaiSkema() {
        assertEquals("Di Tempat", Konstanta.JENIS_DI_TEMPAT);
        assertEquals("Bawa Pulang", Konstanta.JENIS_BAWA_PULANG);
        assertEquals("Kartu Pelajar/KTM", Konstanta.JAMINAN_KTM);
        assertEquals("Disita/Hangus", Konstanta.JAMINAN_DISITA);
        assertEquals("Transfer Bank", Konstanta.BAYAR_TRANSFER);
        assertTrue(Konstanta.JENIS_BAWA_PULANG.length() <= 15);
    }
}
