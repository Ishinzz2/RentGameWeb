package id.ac.rentgame.core.support;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Pemformatan Rupiah, tanggal, dan waktu dalam konvensi Indonesia. */
public final class Format {

    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final String[] HARI = {"Senin","Selasa","Rabu","Kamis","Jumat","Sabtu","Minggu"};
    private static final String[] BULAN = {"Jan","Feb","Mar","Apr","Mei","Jun","Jul","Agu","Sep","Okt","Nov","Des"};
    private static final String[] BULAN_PANJANG = {"Januari","Februari","Maret","April","Mei","Juni",
            "Juli","Agustus","September","Oktober","November","Desember"};
    private static final DateTimeFormatter JAM = DateTimeFormatter.ofPattern("HH:mm");

    private Format() {}

    /** 25000 -> "Rp 25.000" */
    public static String rupiah(Integer nilai) {
        if (nilai == null) return "Rp 0";
        NumberFormat nf = NumberFormat.getIntegerInstance(ID);
        return "Rp " + nf.format(nilai);
    }

    /** "Sab, 05 Des 2026" */
    public static String tanggal(LocalDate tgl) {
        if (tgl == null) return "-";
        return HARI[tgl.getDayOfWeek().getValue() - 1].substring(0, 3) + ", "
                + String.format("%02d", tgl.getDayOfMonth()) + " " + BULAN[tgl.getMonthValue() - 1] + " "
                + tgl.getYear();
    }

    /** "01 Desember 2026" — dipakai kepala dokumen cetak (tanpa nama hari). */
    public static String tanggalPanjang(LocalDate tgl) {
        if (tgl == null) return "-";
        return String.format("%02d", tgl.getDayOfMonth()) + " "
                + BULAN_PANJANG[tgl.getMonthValue() - 1] + " " + tgl.getYear();
    }

    /** "Desember 2026" */
    public static String bulanPanjang(LocalDate tgl) {
        if (tgl == null) return "-";
        return BULAN_PANJANG[tgl.getMonthValue() - 1] + " " + tgl.getYear();
    }

    /** "Sab, 05 Des 2026 - 10:00 WIB" */
    public static String tanggalJam(LocalDateTime dt) {
        if (dt == null) return "-";
        return tanggal(dt.toLocalDate()) + " - " + dt.toLocalTime().format(JAM) + " WIB";
    }

    public static String jam(LocalTime t) {
        return t == null ? "-" : t.format(JAM);
    }

    /** "19:40:00" dari menit (bisa negatif -> "Terlambat +2 j 10 m"). */
    public static String sisaWaktu(long menit) {
        boolean terlambat = menit < 0;
        long abs = Math.abs(menit);
        long jam = abs / 60;
        long sisaMenit = abs % 60;
        if (terlambat) return "Terlambat +" + jam + " j " + sisaMenit + " m";
        return String.format("%02d:%02d:00", jam, sisaMenit);
    }
}
