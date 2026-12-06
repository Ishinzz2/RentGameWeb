# SEED-NOTES — Status Kelengkapan Data Seed

File: `database/02-seed.sql`.
Acuan angka: `figma JAVA/prompt_sewa_bawa_pulang_figcraft.md` **Tahap 2 — Dataset v2**
(dipilih operator sebagai satu sumber kebenaran seed).

Dokumen ini mencatat **apa yang sudah di-seed dan apa yang belum**, agar tidak ada
angka yang dikarang. Bagian "terbuka" adalah pekerjaan lanjutan, bukan kelalaian.

---

## 1. Terisi lengkap

| Tabel | Jumlah | Sumber |
|---|---|---|
| `tb_member` | 5 | Dataset v2 (nama yang disebut) + DDL kanonik untuk kolom lain |
| `tb_unit_konsol` | 8 | Dataset v2 (tabel 8 unit, id_unit ≠ nomor_bilik) |
| `tb_katalog_game` | 5 | DDL kanonik (semua `id_unit` valid) |
| `tb_booking_sesi` | 5 | 4 booking Bawa Pulang Dataset v2 + 1 Di Tempat (BKG-20260401) |
| `tb_jaminan_sewa` | 3 | Dataset v2 (JMN-20260406, JMN-20260380, JMN-20260375) |
| `tb_perpanjangan_sewa` | 1 | EXT-20260401 (BKG-20260401) |

### Daftar member yang di-seed

| ID | Nama | Catatan |
|---|---|---|
| MBR-001 | Raka Pratama | Demo sesi `Di Tempat` berjalan (PS5-03) |
| MBR-005 | Fajar Nugroho | Demo `Disita/Hangus` (BKG-20260380) |
| MBR-006 | Yogi Saputra | Demo `Dikembalikan` (BKG-20260375) |
| MBR-009 | Kevin Mahendra | Demo `Bawa Pulang` berjalan (BKG-20260406, KTP Ditahan) |
| MBR-010 | Maya Putri | **Alamat NULL** — demo `Alert/Peringatan-Lunak` |

---

## 2. Terbuka (belum di-seed, sengaja)

Dataset v2 menyatakan kondisi berikut tetapi **tidak memuat rincian transaksinya**
(member, unit, tanggal, durasi, tarif, status):

| Kebutuhan | Kondisi di Dataset v2 | Yang belum ada |
|---|---|---|
| Status unit `PS5-01` = Dipakai | "Di Tempat, Bagas Wijaya, overtime" | Baris `tb_member` Bagas; baris booking BKG untuk PS5-01 |
| Status unit `PS5-04` = Dipakai | "Di Tempat, Dimas Arya" | Baris `tb_member` Dimas; baris booking BKG untuk PS5-04 |
| Status unit `XBX-01` = Dipakai | "Di Tempat, Citra Dewi" | Baris `tb_member` Citra; baris booking BKG untuk XBX-01 |
| Target 12 baris booking | Tab "Semua (12)" di mockup | 7 booking belum punya data rinci (0400, 0405, 0404, 0403, 0402, 0399, 0398) |

Akibat yang **terukur** pada aplikasi saat ini:

- KPI Tersedia = **2**, Dipakai = **5**, Maintenance = **1** → cocok dengan mockup.
  (Angka "Dipakai 5" berasal dari `status_unit` di `tb_unit_konsol`, bukan dari jumlah
  baris booking — jadi tetap benar walau 3 booking belum ada.)
- Gauge okupansi = **63%** (5 dari 8) → cocok.
- Tabel "Sesi Berjalan" hanya menampilkan **2** baris (BKG-20260401, BKG-20260406),
  bukan 5 baris seperti mockup.
- Tab "Semua" menampilkan **5** baris, bukan 12.

**Keputusan:** tidak mengarang 3 member dan 7 booking. Untuk mencapai mockup 5 sesi
berjalan / 12 booking, operator perlu menyuplai data rinci tersebut, lalu baris
ditambahkan ke `02-seed.sql` dan `docs/SEED-NOTES.md` diperbarui.

---

## 3. Deviasi sadar terhadap DDL kanonik: `EXT-20260406`

DDL kanonik memuat baris:

```
EXT-20260406 · BKG-20260406 · +24 jam · Rp 288.000 · 05 Des 10:00 → 06 Des 10:00
```

Dataset v2 menyatakan untuk `BKG-20260406` (Kevin):

- Perpanjangan **Rp 0**
- Batas Kembali Efektif **"Sab, 05 Des 2026 10:00"**
- Total Tagihan Sesi **Rp 288.000** (= 24 × 12.000)

Keduanya tidak bisa benar bersamaan: dengan `EXT-20260406`, total menjadi
Rp 576.000 dan batas kembali bergeser ke 06 Des.

**Keputusan:** `EXT-20260406` **tidak di-seed**. Hasil terverifikasi di aplikasi:
BKG-20260406 → Total Rp 288.000, batas "Sab, 05 Des 2026 - 10:00 WIB".

---

## 4. Angka acuan yang sudah diverifikasi terhadap database nyata

| Item | Nilai | Cara verifikasi |
|---|---|---|
| KPI Tersedia / Dipakai / Maintenance | 2 / 5 / 1 | Query `tb_unit_konsol` + render `/` |
| Okupansi | 63% (5/8) | Render `/` |
| BKG-20260406 total | Rp 288.000 | Render `/bookings` |
| BKG-20260407 estimasi | Rp 480.000 (48 × 10.000) | Render `/bookings` |
| BKG-20260380 total | Rp 180.000 (14 × 12.000 + 12.000) | Render `/bookings` |
| BKG-20260375 total | Rp 100.000 (10 × 10.000) | Render `/bookings` |
| Total pendapatan (tanpa Batal) | Rp 1.133.000 | Render `/reports/revenue` |

Catatan: Total pendapatan Rp 1.133.000 adalah hasil hitung dari **5 baris booking yang
ada**, bukan angka mockup `Rp 3.820.000` (mockup mengasumsikan 42 sesi). Setelah 7
booking terbuka di §2 dilengkapi, angka ini akan naik menuju nilai mockup.

---

## 5. Cara memuat ulang seed

```bash
mysql -u root < database/01-schema.sql   # DROP + CREATE (menghapus data lama)
mysql -u root < database/02-seed.sql
```

`02-seed.sql` memakai `UPDATE` bertahap untuk transisi status Bawa Pulang
(`Menunggu → Berjalan → Selesai`) agar tervalidasi oleh `trg_booking_before_update`.
Jangan mengganti urutan itu dengan `INSERT` langsung berstatus akhir — trigger
akan menolak atau aturan bisnis tidak teruji.
