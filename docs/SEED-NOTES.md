# SEED-NOTES — Status Kelengkapan Data Seed

File: `database/02-seed.sql`.
Acuan angka: `figma JAVA/prompt_sewa_bawa_pulang_figcraft.md` **Tahap 2 — Dataset v2**
(dipilih operator sebagai satu sumber kebenaran seed).

Dokumen ini mencatat **apa yang di-seed dan dari mana angkanya**, agar tidak ada nilai
yang dikarang tanpa jejak. Semua angka di §4 diukur dari database nyata setelah seed
dimuat, bukan ditulis manual.

---

## 1. Isi seed (terverifikasi)

| Tabel | Jumlah | Sumber |
|---|---|---|
| `tb_member` | **8** | 5 dari Dataset v2 + 3 pelengkap (lihat §2) |
| `tb_unit_konsol` | **8** | Dataset v2 (tabel 8 unit, `id_unit` ≠ `nomor_bilik`) |
| `tb_katalog_game` | **5** | DDL kanonik (semua `id_unit` valid) |
| `tb_karyawan` | **3** | `ADM-001` admin aktif, `KSR-001` kasir aktif, `KSR-002` kasir nonaktif |
| `tb_booking` (induk) | **12** | 5 dari Dataset v2/DDL + 7 pelengkap (lihat §2) |
| `tb_sewa` (anak) | **4** | Hanya booking `Bawa Pulang` (dijaga trigger `trg_sewa_cek_jenis`) |
| `tb_main_di_tempat` (anak) | **8** | Hanya booking `Di Tempat` (dijaga trigger `trg_main_cek_jenis`) |
| `tb_jaminan_sewa` | **3** | Dataset v2, PK = `nomor_identitas` (bukan `JMN-*`) |
| `tb_perpanjangan_sewa` | **1** | `EXT-20260401` (BKG-20260401) |

### Daftar member

| ID | Nama | Sumber | Catatan |
|---|---|---|---|
| MBR-001 | Raka Pratama | Dataset v2 / DDL | Demo sesi `Di Tempat` berjalan (PS5-03) |
| MBR-002 | Bagas Wijaya | **Pelengkap** | Penyewa PS5-01 pada tabel unit Dataset v2 |
| MBR-003 | Dimas Arya | **Pelengkap** | Penyewa PS5-04 pada tabel unit Dataset v2 |
| MBR-004 | Citra Dewi | **Pelengkap** | Penyewa XBX-01 pada tabel unit Dataset v2 |
| MBR-005 | Fajar Nugroho | Dataset v2 / DDL | Demo `Disita/Hangus` (BKG-20260380) |
| MBR-006 | Yogi Saputra | Dataset v2 / DDL | Demo `Dikembalikan` (BKG-20260375) |
| MBR-009 | Kevin Mahendra | Dataset v2 | Demo `Bawa Pulang` berjalan (BKG-20260406, KTP Ditahan) |
| MBR-010 | Maya Putri | Dataset v2 | **Alamat NULL** — demo `Alert/Peringatan-Lunak` |

---

## 2. Data pelengkap (disetujui operator)

Dataset v2 menyebut **nama** penyewa untuk PS5-01, PS5-04, dan XBX-01, serta menargetkan
**12 baris booking** dengan tab status `5 Berjalan · 3 Menunggu · 3 Selesai · 1 Batal`.
Rincian transaksinya tidak dimuat di dataset. Atas persetujuan operator, 3 baris member
dan 7 baris booking disusun wajar dengan **dua syarat yang dijaga**:

1. `status_unit` tiap unit tetap konsisten dengan tabel Dataset v2
   (PS5-01 Bagas, PS5-04 Dimas, XBX-01 Citra = `Dipakai`).
2. KPI unit (Tersedia **2**, Dipakai **5**, Maintenance **1**) dan okupansi **63%**
   tidak berubah.

| id_booking | Member | Unit | Status | Catatan |
|---|---|---|---|---|
| BKG-20260402 | MBR-002 Bagas | PS5-01 | Berjalan | Kartu Perhatian Overtime (batas 14:00 WIB) |
| BKG-20260403 | MBR-003 Dimas | PS5-04 | Berjalan | — |
| BKG-20260404 | MBR-004 Citra | XBX-01 | Berjalan | — |
| BKG-20260405 | MBR-006 Yogi | PS4-01 | Menunggu | Jadwal 06 Des 16:00 |
| BKG-20260400 | MBR-001 Raka | PS5-02 | Menunggu | Jadwal 06 Des 19:00 |
| BKG-20260399 | MBR-005 Fajar | PS5-02 | Selesai | 2 jam, Tunai |
| BKG-20260398 | MBR-009 Kevin | XBX-01 | Batal | Tidak jadi main |

Baris pelengkap **tidak** memiliki jaminan dan **tidak** mengubah angka pendapatan
Dataset v2 untuk empat transaksi Bawa Pulang yang memang dirinci (0406, 0407, 0380, 0375).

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

Keduanya tidak bisa benar bersamaan: dengan `EXT-20260406`, total menjadi Rp 576.000 dan
batas kembali bergeser ke 06 Des.

**Keputusan:** `EXT-20260406` **tidak di-seed**. Hasil terverifikasi di aplikasi:
BKG-20260406 → Total Rp 288.000, batas "Sab, 05 Des 2026 - 10:00 WIB".

---

## 4. Angka acuan hasil pengukuran (bukan klaim)

Diukur dari MySQL dan dari HTML yang dirender `/`, `/bookings`, `/reports/revenue`.

| Item | Nilai terukur |
|---|---|
| Total member / unit / game / booking / jaminan / perpanjangan | 8 / 8 / 5 / 12 / 3 / 1 |
| Tab status booking | Semua **12** · Berjalan **5** · Menunggu **3** · Selesai **3** · Batal **1** |
| KPI Tersedia / Dipakai / Maintenance | **2 / 5 / 1** |
| Okupansi (gauge) | **63%** (5 dari 8) |
| Tabel "Sesi Berjalan" di dashboard | **5 baris** |
| BKG-20260406 total | **Rp 288.000** |
| BKG-20260407 estimasi | **Rp 480.000** (48 × 10.000) |
| BKG-20260380 total | **Rp 180.000** (14 × 12.000 + 12.000) |
| BKG-20260375 total | **Rp 100.000** (10 × 10.000) |
| Rekap Di Tempat | **7** sesi · **17** jam · **Rp 342.000** |
| Rekap Bawa Pulang | **4** sesi · **96** jam · **Rp 1.048.000** |
| **Total pendapatan sesi** | **11** sesi · **113** jam · **Rp 1.390.000** |
| Rekap Reguler | 9 sesi · 108 jam · Rp 1.230.000 |
| Rekap VIP | 2 sesi · 5 jam · Rp 160.000 |
| Perpanjangan tercatat | `EXT-20260401` = Rp 25.000 |

> **Koreksi 2026-12-08:** angka pada tabel ini diambil dari HTML `/reports/revenue`
> yang benar-benar dirender (otoritas `LaporanService`), bukan dari query SQL manual.
> Query manual tanpa `totalPerpanjangan` menghasilkan selisih tepat Rp 25.000 —
> itu sebabnya `Di Tempat` pernah tertulis Rp 317.000 dan VIP Rp 135.000.

Catatan penting: total pendapatan **Rp 1.390.000** berasal dari 11 sesi yang ada di
database (booking `Batal` tidak dihitung). Angka mockup `Rp 3.820.000` mengasumsikan
42 sesi historis yang tidak pernah disediakan datanya — angka itu **tidak** dikarang
ke dalam seed.

---

## 4b. Rujukan silang

Snapshot lengkap angka build (termasuk 62 test dan status CI):
[`STATE-OF-BUILD.md`](STATE-OF-BUILD.md) §4–5.

---

## 5. Cara memuat ulang seed

```bash
mysql -u root --default-character-set=utf8mb4 < database/01-schema.sql   # DROP + CREATE
mysql -u root --default-character-set=utf8mb4 < database/02-seed.sql
```

`02-seed.sql` memakai `UPDATE` bertahap untuk transisi status Bawa Pulang
(`Menunggu → Berjalan → Selesai`) agar tervalidasi oleh `trg_booking_before_update`.
Jangan mengganti urutan itu dengan `INSERT` langsung berstatus akhir — trigger akan
menolak atau aturan bisnis tidak teruji.

Verifikasi cepat:

```bash
mysql -u root -t -e "
SELECT b.jenis_sewa, COUNT(*) sesi, SUM(b.durasi_jam) jam,
       SUM(b.durasi_jam*b.tarif_per_jam_saat_booking
           + COALESCE(s.biaya_stik_tambahan, m.biaya_stik_tambahan, 0)
           + COALESCE(s.denda_overtime, 0)
           + COALESCE(p.total, 0)) pendapatan
  FROM db_rental_konsol_game.tb_booking b
  LEFT JOIN db_rental_konsol_game.tb_sewa s           ON s.id_booking = b.id_booking
  LEFT JOIN db_rental_konsol_game.tb_main_di_tempat m ON m.id_booking = b.id_booking
  LEFT JOIN (SELECT id_booking, SUM(biaya_perpanjangan) total
               FROM db_rental_konsol_game.tb_perpanjangan_sewa
              GROUP BY id_booking) p                  ON p.id_booking = b.id_booking
 WHERE b.status_booking <> 'Batal'
 GROUP BY b.jenis_sewa;"
```

Harapan: `Di Tempat 7 / 17 / 342000` dan `Bawa Pulang 4 / 96 / 1048000`.
