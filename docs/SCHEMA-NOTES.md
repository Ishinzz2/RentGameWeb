# SCHEMA-NOTES — Catatan Skema Database

Sumber kebenaran skema: `database/01-schema.sql`.
Sumber asli: `figma JAVA/db_rental_konsol_game.sql` (DDL kanonik dari
`ERD_Rental_Konsol_Game_v2.png`).

Prinsip: **nama tabel, nama kolom, ENUM, CHECK, FOREIGN KEY, dan TRIGGER tidak diubah.**
Hanya nullability tiga kolom yang disesuaikan agar alur yang didokumentasikan di
Sub-PRD bisa benar-benar dijalankan.

---

## 1. Penyesuaian yang dilakukan (P1–P3)

### P1 — `tb_member.email`: `NOT NULL` → `NULL`

| Sumber | Isi |
|---|---|
| DDL kanonik | `email VARCHAR(100) NOT NULL` |
| Sub-PRD §2.A | `email` (`type="email"`, `maxlength="100"`, **optional**) |
| `rancangan_database_..._revisi.txt` | `email : VARCHAR(100) NULL, UNIQUE` |

**Keputusan:** `NULL`. Dua dari tiga dokumen menyatakan opsional; memaksa NOT NULL
membuat form Member tidak bisa disimpan tanpa email.

### P2 — `tb_member.alamat`: `NOT NULL` → `NULL`

| Sumber | Isi |
|---|---|
| DDL kanonik | `alamat TEXT NOT NULL` |
| Sub-PRD §2.A | `alamat` (`textarea`, **optional**) |
| `prompt_sewa_bawa_pulang_figcraft.md` | Maya Putri (`MBR-010`) **alamat kosong** untuk demo `Alert/Peringatan-Lunak` |

**Keputusan:** `NULL`. Tanpa ini, skenario demo peringatan lunak tidak bisa di-seed.

### P3 — `tb_booking_sesi.metode_bayar`: `NOT NULL` → `NULL`

| Sumber | Isi |
|---|---|
| DDL kanonik | `metode_bayar ENUM(...) NOT NULL` |
| Sub-PRD §2.A "Form Buat Booking Baru" | field: `id_booking`, `id_member`, `id_unit`, `tgl_main`, `jam_mulai`, `durasi_jam`, `jumlah_stik_tambahan`, `biaya_stik_tambahan` — **tidak ada `metode_bayar`** |
| Sub-PRD §2.A "Check-Out & Pembayaran" | `metode_bayar` (`select`) diisi **saat check-out** |

**Keputusan:** `NULL`. Ini temuan paling penting: dengan DDL apa adanya, INSERT booking
dari form yang ditetapkan PRD **mustahil** (kolom NOT NULL tanpa nilai). Nilai
`metode_bayar` terisi saat check-out; untuk booking yang belum dibayar nilainya `NULL`.

**Catatan:** pada data seed, semua booking sudah memiliki `metode_bayar` karena
mencerminkan transaksi yang sudah berjalan/selesai — konsisten dengan Dataset v2.

---

## 2. Yang TIDAK diubah

- `CHECK` constraint seluruh tabel (tarif > 0, stik ≥ 0, denda ≥ 0, jaminan kondisional,
  batas perpanjangan naik).
- Tiga `TRIGGER` aturan Bawa Pulang.
- `ON UPDATE CASCADE` / `ON DELETE RESTRICT` pada seluruh FK.
- Seluruh `ENUM` dan nilai-nilainya.
- Engine `InnoDB`, charset `utf8mb4`, collation `utf8mb4_unicode_ci`.

---

## 3. Risiko yang harus dijaga

### 3.1 `ddl-auto` harus `none`

`backend/app/src/main/resources/application.yml` menetapkan `spring.jpa.hibernate.ddl-auto: none`.
Jika diubah ke `update`/`create`:

- Hibernate akan membuat kolom versinya sendiri dan **mengabaikan** CHECK constraint.
- Trigger `trg_*` tetap ada di database tetapi skema bisa bergeser tanpa terlihat.

### 3.2 Cermin aturan bisnis di aplikasi

Trigger database adalah otoritas terakhir. Aplikasi wajib menampilkan pesan yang ramah
ketika trigger menolak (SQLSTATE `45000`), bukan membiarkan 500 Internal Server Error.

Aturan yang dicerminkan:

| Aturan | Trigger | Perilaku UI |
|---|---|---|
| Jaminan hanya untuk `Bawa Pulang` | `trg_jaminan_before_insert/update` | Tombol "Kelola Jaminan" disembunyikan untuk `Di Tempat` |
| `Berjalan` butuh jaminan `Ditahan` | `trg_booking_before_update` | Tombol Check-In `disabled` + tooltip "Terima jaminan dulu" |
| `Selesai` butuh semua jaminan selesai | `trg_booking_before_update` | Modal Terima Kembali mewajibkan pilih Kembalikan / Sita |

### 3.3 Nilai turunan tidak boleh disimpan

`jadwalSelesaiAwal`, `batasKembaliEfektif`, `totalTagihanSesi`, `sisaMenit` dihitung
di `core/support/Perhitungan.java` dan hanya ada sebagai field `@Transient`
(7 field `@Transient` pada `BookingSesi`).
Menambahkannya sebagai kolom berarti melanggar aturan ERD v2.

### 3.4 Rujukan silang

- Peta 6 tabel + 3 trigger + jumlah seed: [`STATE-OF-BUILD.md`](STATE-OF-BUILD.md) §4.
- Nilai terukur yang bergantung pada skema: [`STATE-OF-BUILD.md`](STATE-OF-BUILD.md) §5.
- Alasan modular & `open-in-view: false`: [`ARCHITECTURE.md`](ARCHITECTURE.md) §4.

---

## 4. Perintah operasional

```bash
# Buat ulang database dari nol (MENGHAPUS seluruh data lama)
mysql -u root < database/01-schema.sql

# Isi seed Dataset v2
mysql -u root < database/02-seed.sql

# Verifikasi trigger terpasang
mysql -u root -e "SHOW TRIGGERS FROM db_rental_konsol_game\G"

# Verifikasi nullability
mysql -u root -e "SELECT COLUMN_NAME, IS_NULLABLE FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA='db_rental_konsol_game' AND TABLE_NAME IN ('tb_member','tb_booking_sesi')
  AND COLUMN_NAME IN ('email','alamat','metode_bayar');"
```
