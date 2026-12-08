package id.ac.rentgame.core.support;

/**
 * Nilai ENUM database sebagai konstanta bertipe String.
 * Sengaja tidak memakai enum Java agar nilai yang tersimpan di MySQL
 * identik dengan yang ada di dokumen ERD v2 (tanpa konverter tambahan).
 */
public final class Konstanta {

    private Konstanta() {}

    // jenis_sewa
    public static final String JENIS_DI_TEMPAT  = "Di Tempat";
    public static final String JENIS_BAWA_PULANG = "Bawa Pulang";

    // status_booking
    public static final String STATUS_MENUNGGU = "Menunggu";
    public static final String STATUS_BERJALAN = "Berjalan";
    public static final String STATUS_SELESAI  = "Selesai";
    public static final String STATUS_BATAL    = "Batal";

    // status_unit
    public static final String UNIT_TERSEDIA    = "Tersedia";
    public static final String UNIT_DIPAKAI     = "Dipakai";
    public static final String UNIT_MAINTENANCE = "Maintenance";

    // tipe_bilik
    public static final String BILIK_REGULER = "Reguler";
    public static final String BILIK_VIP     = "VIP";

    // jenis_jaminan
    public static final String JAMINAN_KTP     = "KTP";
    public static final String JAMINAN_SIM     = "SIM";
    public static final String JAMINAN_KTM     = "Kartu Pelajar/KTM";
    public static final String JAMINAN_DEPOSIT = "Deposit Tunai";

    // status_jaminan
    public static final String JAMINAN_DITAHAN      = "Ditahan";
    public static final String JAMINAN_DIKEMBALIKAN = "Dikembalikan";
    public static final String JAMINAN_DISITA       = "Disita/Hangus";

    // metode_bayar
    public static final String BAYAR_TUNAI   = "Tunai";
    public static final String BAYAR_QRIS    = "QRIS";
    public static final String BAYAR_TRANSFER = "Transfer Bank";

    /** Kelas badge kaca untuk status booking (aturan: titik warna + teks terang). */
    public static String badgeBooking(String status) {
        if (STATUS_SELESAI.equals(status))  return "nb-badge nb-badge--success";
        if (STATUS_MENUNGGU.equals(status)) return "nb-badge nb-badge--info";
        if (STATUS_BERJALAN.equals(status)) return "nb-badge nb-badge--warning";
        return "nb-badge nb-badge--danger";
    }

    public static String badgeJaminan(String status) {
        if (JAMINAN_DIKEMBALIKAN.equals(status)) return "nb-badge nb-badge--success";
        if (JAMINAN_DITAHAN.equals(status))      return "nb-badge nb-badge--warning";
        return "nb-badge nb-badge--danger";
    }

    public static String badgeUnit(String status) {
        if (UNIT_TERSEDIA.equals(status))  return "nb-badge nb-badge--success";
        if (UNIT_DIPAKAI.equals(status))   return "nb-badge nb-badge--warning";
        return "nb-badge nb-badge--danger";
    }

    /**
     * Kelas chip untuk nilai `tipe_bilik` / jenis sewa.
     * VIP memakai chip emas (permintaan operator: "warnai logo VIP menjadi emas");
     * Reguler memakai chip netral bawaan. Nilai lain jatuh ke chip netral.
     */
    public static String chipTipe(String tipe) {
        if (BILIK_VIP.equals(tipe)) return "nb-chip nb-chip--vip";
        return "nb-chip";
    }
}
