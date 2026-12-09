# CODEBASE-MAP — Peta Berkas & Peran

Semua angka diukur dari berkas nyata pada **2026-12-08** (`main` @ `6072800`).
Tidak ada perkiraan.

---

## 1. Backend — modul `core` (domain, tanpa HTTP)

`backend/core/src/main/java/id/ac/rentgame/core/` — **38 berkas / ~2.4k baris**

### `domain/` — 9 entity = 9 tabel skema v5

| Berkas | Baris | Tabel | Kolom | `@Transient` |
|---|---|---|---|---|
| `BookingSesi.java` | 194 | `tb_booking` (induk) | 12 | **13** |
| `Sewa.java` | 59 | `tb_sewa` (anak, Bawa Pulang) | 4 | 0 |
| `MainDiTempat.java` | 56 | `tb_main_di_tempat` (anak, Di Tempat) | 4 | 0 |
| `Karyawan.java` | 88 | `tb_karyawan` (akun admin/kasir) | 10 | 0 |
| `JaminanSewa.java` | 82 | `tb_jaminan_sewa` (PK `nomor_identitas`) | 7 | 0 |
| `KatalogGame.java` | 47 | `tb_katalog_game` | 4 | 0 |
| `Member.java` | 62 | `tb_member` | 6 | 0 |
| `PerpanjanganSewa.java` | 60 | `tb_perpanjangan_sewa` | 7 | 0 |
| `UnitKonsol.java` | 68 | `tb_unit_konsol` | 7 | 0 |

**Skema v5:** `tgl_main` + `jam_mulai` digabung menjadi `waktu_mulai DATETIME`, dan
`jumlah_stik_tambahan`/`biaya_stik_tambahan`/`denda_overtime` pindah ke tabel anak
(`tb_sewa` / `tb_main_di_tempat`, PK bersama lewat `@MapsId`).

**V7:** `tb_main_di_tempat.denda_overtime` **dihapus** — denda overtime hanya
disimpan di `tb_sewa.denda_overtime` (Bawa Pulang).

Field `@Transient` pada `BookingSesi` adalah **nilai turunan** yang tidak pernah
disimpan: `jadwalSelesaiAwal`, `batasKembaliEfektif`, `totalPerpanjangan`,
`totalDurasiPerpanjangan`, `totalTagihanSesi`, `sisaMenit`, `jumlahStikTambahan`,
`biayaStikTambahan`, `dendaOvertime`, `namaKaryawan`, dan penanda bantu lain.

### `repository/` — 6 berkas, 5 `@Query` eksplisit

| Berkas | Method | `@Query` | Catatan |
|---|---|---|---|
| `BookingSesiRepository.java` | 14 | 5 | Query wajib `JOIN FETCH` (member, unit) |
| `JaminanSewaRepository.java` | 4 | 1 | `JOIN FETCH` booking |
| `KatalogGameRepository.java` | 4 | 0 | `existsBy…` untuk cegah duplikat judul per unit |
| `MemberRepository.java` | 1 | 0 | urut nama |
| `PerpanjanganSewaRepository.java` | 2 | 1 | `JOIN FETCH` booking |
| `UnitKonsolRepository.java` | 3 | 0 | count per status/tipe |

Aturan: **`open-in-view: false`** → setiap relasi yang dibaca template wajib
di-`JOIN FETCH` di repository, bukan diakses lazy di view.

### `dto/` — 8 form, 59 anotasi validasi total

| Berkas | Field | Anotasi | Dipakai oleh |
|---|---|---|---|
| `FormBooking.java` | 9 | 11 | Admin `/bookings`, Member `/member/ajukan` |
| `FormUnit.java` | 8 | 12 | `/units` |
| `FormMember.java` | 7 | 9 | `/members`, `/member/profil` |
| `FormGame.java` | 6 | 9 | `/games` |
| `FormJaminan.java` | 5 | 5 | `/jaminan` |
| `FormPerpanjangan.java` | 5 | 8 | `/extend` |
| `FormTerimaKembali.java` | 3 | 1 | `/bookings/{id}/terima` |
| `FormMasuk.java` | 2 | 4 | `/member/masuk` |

### `service/` — 14 berkas, 93 method publik

**Baca saja (`@Transactional(readOnly = true)`):**

| Berkas | Baris | Peran |
|---|---|---|
| `DashboardService.java` | 91 | KPI, gauge, sesi berjalan, overtime |
| `BookingService.java` | 101 | Daftar/filter booking + `lengkapi()` nilai turunan |
| `LaporanService.java` | 115 | Pendapatan (Batal dikecualikan) + inventaris |
| `PortalMemberService.java` | 174 | Semua query portal Member |
| `MemberService.java` / `UnitService.java` / `GameService.java` | 109 / 105 / 102 | CRUD master (baca + tulis) |
| `JaminanService.java` | 144 | Daftar jaminan + tulis |
| `PerpanjanganService.java` | 102 | Riwayat + tulis |
| `TransaksiService.java` | 33 | Helper pilihan booking |
| `RingkasanDashboard.java` / `RingkasanPendapatan.java` / `BarisInventaris.java` | 62 / 53 / 19 | View model (field publik + getter) |

**Penulis (method `@Transactional` tanpa `readOnly`)** — hanya 6 berkas:
`BookingTulisService` (`buat`, `serahUnit`, `terimaKembali`, `batalkan`),
`GameService` (`simpan`, `hapus`), `JaminanService` (`simpan`, `selesaikan`),
`MemberService` (`simpan`, `hapus`), `PerpanjanganService` (`simpan`),
`UnitService` (`simpan`, `hapus`).

### `support/` — 4 berkas

| Berkas | Baris | Peran |
|---|---|---|
| `Konstanta.java` | 66 | 21 konstanta ENUM (jenis sewa, status, jaminan, bayar) |
| `Format.java` | 54 | Rupiah + tanggal Indonesia |
| `Perhitungan.java` | 61 | **satu-satunya** tempat rumus turunan |
| `AturanBisnisException.java` | 17 | dilempar → ditangkap `PenangananError` |

---

## 2. Backend — modul `app` (presentasi)

`backend/app/src/main/java/id/ac/rentgame/app/` — **12 berkas / ~1.2k baris**

| Berkas | Baris | Peta rute |
|---|---|---|
| `RentGameApplication.java` | 23 | `@EntityScan` + `@EnableJpaRepositories` eksplisit |
| `web/DashboardController.java` | 35 | `GET /` |
| `web/MemberController.java` | 121 | `/members/**` |
| `web/UnitController.java` | 118 | `/units/**` |
| `web/GameController.java` | 122 | `/games/**` |
| `web/BookingController.java` | 168 | `/bookings/**` |
| `web/TransaksiController.java` | 141 | `/jaminan`, `/extend` |
| `web/LaporanController.java` | 77 | `/reports/**` (4 rute termasuk cetak) |
| `web/PortalMemberController.java` | 262 | `/member/**` (11 rute) |
| `web/KaryawanController.java` | 144 | `/karyawan/**` (CRUD akun admin/kasir) |
| `web/MasukController.java` | 85 | `/masuk`, `/masuk/staf`, `/masuk/keluar` |
| `web/HomeAdvice.java` | 25 | `@ModelAttribute tahun`, `hariIni` |
| `web/PenangananError.java` | 71 | 3 handler error → `error.html` |

Total anotasi mapping: **35 `@GetMapping`** + **27 `@PostMapping`**.

---

## 3. Template Thymeleaf — 34 berkas / 3.356 baris

**28 halaman** (satu per view) + **6 fragmen**.

| Kelompok | Berkas |
|---|---|
| Admin inti | `dashboard`, `member`, `unit`, `game`, `booking`, `jaminan`, `extend` |
| Form | `member-form`, `unit-form`, `game-form`, `booking-form`, `booking-terima` |
| Laporan | `revenue`, `inventory`, `revenue-cetak`, `inventory-cetak` |
| Portal Member | `member-masuk`, `member-beranda`, `member-katalog`, `member-ajukan`, `member-booking`, `member-profil` |
| Karyawan (v5) | `karyawan`, `karyawan-form`, `masuk-staf` |
| Lain | `masuk`, `hapus` (dipakai 4 modul), `error` |
| Fragmen | `head`, `sidebar`, `sidebar-member`, `topbar`, `flash`, `mobilebar-member` |

Berkas terbesar: `dashboard.html` 246 baris, `jaminan.html` 176, `member-booking.html` 150.

---

## 4. Frontend — sumber gaya & JS

### CSS (9 berkas / 4.513 baris) — urutan `@import` adalah kontrak

| Berkas | Baris | Peran |
|---|---|---|
| `main.css` | 51 | Entry: `@layer` + `@theme` + `@source` |
| `tokens.css` | 267 | Semua token `--nb-*` (terang + `[data-theme="dark"]`) |
| `glass.css` | 114 | Material kaca + fallback `@supports` |
| `components.css` | 1.962 | Badge, tabel, panel, kartu, drawer, cetak A4 |
| `layout-v2.css` | 1.074 | Permukaan v2, KPI, tabel, kerangka, panel detail transaksi |
| `sidebar-floating.css` | 317 | **Pemilik tunggal** `.nb-sidebar`/`.nb-nav`/`.nb-main` (statis 248 px) |
| `controls.css` | 484 | **Pemilik tunggal** geometri tombol/chip (+ VIP emas)/ikon |
| `animasi.css` | 316 | Keyframes + `prefers-reduced-motion` |
| `fonts.css` | 29 | `@font-face` lokal (Outfit, Instrument Sans, JetBrains Mono) |

Tambah `bootstrap.scss` (68 baris) → dikompilasi ke `.build/bs-custom.css`.

### JS

| Berkas | Baris | Peran |
|---|---|---|
| `frontend/assets/js/app.js` | 350 | Vanilla ES2015+. Kontrak: **atribut `data-*`**, bukan kelas CSS |

### Skrip build

| Berkas | Peran |
|---|---|
| `frontend/scripts/sync.mjs` | Salin `app.css`, font, `app.js`, bundle Bootstrap → resource statis |
| `frontend/scripts/fetch-fonts.mjs` | Unduh font (sekali saja) |
| `frontend/eslint.config.js` / `stylelint.config.js` | Konfigurasi lint (flat config) |

---

## 5. Basis data

| Berkas | Baris | Isi |
|---|---|---|
| `database/01-schema.sql` | 245 | 6 tabel + `CHECK` + FK + **3 trigger** (`trg_jaminan_before_insert`, `trg_jaminan_before_update`, `trg_booking_before_update`) |
| `database/02-seed.sql` | 192 | 8 member · 8 unit · 5 game · 12 booking · 3 jaminan · 1 perpanjangan |

---

## 6. Test — 12 berkas / 1.250 baris / 62 test

| Modul | Berkas | Test |
|---|---|---|
| `core` | `FormatTest` (7), `KonstantaTest` (4), `PerhitunganTest` (8) | **19** |
| `app` | `BookingControllerTest` (6), `DashboardControllerTest` (1), `GameControllerTest` (3), `LaporanControllerTest` (4), `MasukControllerTest` (1), `MemberControllerTest` (4), `PortalMemberControllerTest` (9), `TransaksiControllerTest` (10), `UnitControllerTest` (5) | **43** |

---

## 7. Berkas konfigurasi & otomasi

| Berkas | Peran |
|---|---|
| `backend/pom.xml` | Parent: Spring Boot 4.2.0, Java 25, modules `core`+`app` |
| `backend/app/src/main/resources/application.yml` | DataSource MySQL, `ddl-auto: none`, `open-in-view: false`, port 8080 |
| `.github/workflows/ci.yml` | 2 job: `mvn verify` (JDK 25) + `npm run verify` (Node 22) |
| `.gitignore` | mengecualikan `.tools/`, `.build/`, `.build-log/`, `*.fig`, `*.figcraft` |
