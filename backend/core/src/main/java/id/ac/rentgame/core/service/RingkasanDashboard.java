package id.ac.rentgame.core.service;

import id.ac.rentgame.core.domain.BookingSesi;

import java.util.List;

/**
 * View model Dashboard Operasional. Field publik + getter agar mudah dibaca
 * Thymeleaf (th:text="${ringkasan.tersedia}").
 */
public class RingkasanDashboard {

    public long totalUnit;
    public long tersedia;
    public long dipakai;
    public long maintenance;
    public long vipTotal;
    public long vipDipakai;
    public long vipTersedia;
    public long regulerTotal;
    public long regulerDipakai;
    public long regulerTersedia;
    public long okupansiPersen;
    public long totalBooking;

    public List<BookingSesi> sesiBerjalan;
    public List<BookingSesi> menungguHariIni;
    public BookingSesi overtime;

    public long jaminanDitahan;
    public long jaminanIdentitas;
    public long jaminanDeposit;
    public long bawaPulangBerjalan;
    public long bawaPulangMenunggu;

    public long getTotalUnit() { return totalUnit; }
    public long getTersedia() { return tersedia; }
    public long getDipakai() { return dipakai; }
    public long getMaintenance() { return maintenance; }
    public long getVipTotal() { return vipTotal; }
    public long getVipDipakai() { return vipDipakai; }
    public long getVipTersedia() { return vipTersedia; }
    public long getRegulerTotal() { return regulerTotal; }
    public long getRegulerDipakai() { return regulerDipakai; }
    public long getRegulerTersedia() { return regulerTersedia; }
    public long getOkupansiPersen() { return okupansiPersen; }
    public long getTotalBooking() { return totalBooking; }

    public List<BookingSesi> getSesiBerjalan() { return sesiBerjalan; }
    public List<BookingSesi> getMenungguHariIni() { return menungguHariIni; }
    public BookingSesi getOvertime() { return overtime; }

    public long getJaminanDitahan() { return jaminanDitahan; }
    public long getJaminanIdentitas() { return jaminanIdentitas; }
    public long getJaminanDeposit() { return jaminanDeposit; }
    public long getBawaPulangBerjalan() { return bawaPulangBerjalan; }
    public long getBawaPulangMenunggu() { return bawaPulangMenunggu; }

    public boolean isAdaOvertime() { return overtime != null; }
    public boolean isAdaSesiBerjalan() { return sesiBerjalan != null && !sesiBerjalan.isEmpty(); }
    public boolean isAdaMenunggu() { return menungguHariIni != null && !menungguHariIni.isEmpty(); }
}
