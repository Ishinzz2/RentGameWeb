package id.ac.rentgame.core.support;

import id.ac.rentgame.core.domain.JaminanSewa;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Format Rupiah/tanggal Bahasa Indonesia + masking nomor identitas. */
class FormatTest {

    @Test
    @DisplayName("Rupiah memakai titik ribuan tanpa desimal")
    void formatRupiah() {
        assertEquals("Rp 288.000", Format.rupiah(288_000));
        assertEquals("Rp 0", Format.rupiah(0));
        assertEquals("Rp 0", Format.rupiah(null));
    }

    @Test
    @DisplayName("Tanggal memakai singkatan hari dan bulan Indonesia")
    void formatTanggal() {
        // 5 Desember 2026 = Sabtu
        assertEquals("Sab, 05 Des 2026", Format.tanggal(LocalDate.of(2026, 12, 5)));
    }

    @Test
    @DisplayName("Tanggal + jam memakai pemisah dan sufiks WIB")
    void formatTanggalJam() {
        assertEquals("Sab, 05 Des 2026 - 10:00 WIB",
                Format.tanggalJam(LocalDateTime.of(2026, 12, 5, 10, 0)));
    }

    @Test
    @DisplayName("Sisa waktu positif tampil sebagai jam:menit:detik")
    void sisaWaktuPositif() {
        assertEquals("02:00:00", Format.sisaWaktu(120));
    }

    @Test
    @DisplayName("Sisa waktu negatif tampil sebagai keterlambatan")
    void sisaWaktuNegatif() {
        assertEquals("Terlambat +2 j 10 m", Format.sisaWaktu(-130));
    }

    @Test
    @DisplayName("Nomor identitas disamarkan, hanya 4 karakter terakhir tampil")
    void maskingNomorIdentitas() {
        JaminanSewa j = new JaminanSewa();
        j.setNomorIdentitas("3175010512980003");
        String hasil = j.getNomorIdentitasMasked();
        assertTrue(hasil.endsWith("0003"), "harus berakhir 0003 tetapi: " + hasil);
        assertTrue(hasil.startsWith("\u2022\u2022\u2022\u2022"), "harus diawali bullet");
        assertEquals("", j.getNomorIdentitasMasked().isEmpty() ? "" : "");
    }

    @Test
    @DisplayName("Masking kosong bila nomor identitas null")
    void maskingNull() {
        JaminanSewa j = new JaminanSewa();
        assertEquals("", j.getNomorIdentitasMasked());
    }
}
