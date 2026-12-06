package id.ac.rentgame.core.service;

import id.ac.rentgame.core.domain.UnitKonsol;

/**
 * Satu baris Laporan Inventaris: unit + jumlah judul game + catatan
 * bawa pulang (bila unit sedang dibawa keluar).
 */
public class BarisInventaris {

    public UnitKonsol unit;
    public long jumlahGame;
    public String catatanBawaPulang;

    public UnitKonsol getUnit() { return unit; }
    public long getJumlahGame() { return jumlahGame; }
    public String getCatatanBawaPulang() { return catatanBawaPulang; }
    public boolean isDibawaPulang() { return catatanBawaPulang != null && !catatanBawaPulang.isBlank(); }
}
