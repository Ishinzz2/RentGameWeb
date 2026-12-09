# STATE-OF-BUILD — Snapshot Kondisi Terverifikasi

Diukur pada **2026-12-08 05:22 (+07:00)** dari workdir `D:\Tugas\RentGameWeb`,
branch `main`, commit `6072800`, server berjalan PID 3284 di `http://localhost:8080`.
Setiap angka punya sumber; tidak ada yang dikarang.

---

## 1. Identitas build

| Item | Nilai terukur | Cara ukur |
|---|---|---|
| Branch / commit | `main` / `6072800` | `git rev-parse main` |
| Working tree | bersih (`dirty=0`) | `git status --short \| wc -l` |
| Sinkron remote | `ahead/behind = 0 / 0` | `git rev-list --left-right --count` |
| Jumlah commit | **20** | `git rev-list --count main` |
| Jar | `backend/app/target/rentgame-app-0.0.1-SNAPSHOT.jar` | `ls` |
| Server | PID 3284, port 8080 LISTENING | `netstat -ano` |

---

## 2. Versi runtime (diverifikasi dari perintah, bukan asumsi)

| Komponen | Versi |
|---|---|
| Java | Temurin **25.0.5.1** (LTS) |
| Spring Boot | **4.2.0** |
| Maven | 3.10.2 (lokal `.tools/`, `mvnw` rusak) |
| MySQL | 9.4.0 (Laragon), port 3306, DB `db_rental_konsol_game` |
| Node / npm | 26.14.0 / 11.21.3 |
| Bootstrap (Sass) | 5.3.9 |
| Tailwind CSS | 4.3.5 |
| Sass | 1.108.2 |
| ESLint / Stylelint | 9.39.5 / 16.26.1 |

---

## 3. Gerbang kualitas (semua dijalankan nyata)

| Gate | Perintah | Hasil |
|---|---|---|
| Test core | `mvn -B -pl app -am test` (ikut core) | **19 test**, 0 gagal |
| Test app | idem | **59 test**, 0 gagal |
| **Total test** | | **78**, 0 gagal, `BUILD SUCCESS` |
| Lint JS | `npx eslint .` | `rc=0` |
| Lint CSS | `npx stylelint "src/styles/**/*.css"` | `rc=0` |
| Build aset | `npm run build` | sukses, sync ke `static/` |
| CI GitHub Actions | run `47929568820` @ `6072800` | **success** — `Backend (mvn verify)` 37s, `Frontend (lint + build)` 16s |

Test `app` memakai `MockMvcBuilders.standaloneSetup` + Mockito: **tidak menyentuh
database**, sehingga CI tidak butuh service container.

---

## 4. Data seed di database (dihitung langsung dari MySQL)

| Tabel | Baris |
|---|---|
| `tb_member` | **8** |
| `tb_unit_konsol` | **8** |
| `tb_katalog_game` | **5** |
| `tb_karyawan` | **3** |
| `tb_booking` (induk) | **12** |
| `tb_sewa` (Bawa Pulang) | **4** |
| `tb_main_di_tempat` (Di Tempat) | **8** |
| `tb_jaminan_sewa` | **3** |
| `tb_perpanjangan_sewa` | **1** |

---

## 5. Angka yang benar-benar dirender (otoritas: HTML + `LaporanService`)

### Dashboard `/`

| KPI | Nilai |
|---|---|
| Tersedia | **2** |
| Dipakai | **5** |
| Maintenance | **1** |
| Okupansi (gauge) | **63%** (`--persen:63`) |
| Baris tabel "Sesi Berjalan" | **5** |

### Tab status `/bookings`

Semua **12** · Berjalan **5** · Menunggu **3** · Selesai **3** · Batal **1**.

### Laporan `/reports/revenue`

| KPI | Nilai |
|---|---|
| Sesi | **11** (113 jam) |
| Sewa Dasar | **Rp 1.343.000** |
| Stik Tambahan | **Rp 22.000** |
| Perpanjangan | **Rp 25.000** |
| Denda Overtime | **Rp 0** |
| **Total** | **Rp 1.390.000** |

| Rekap | Sesi | Jam | Pendapatan |
|---|---|---|---|
| Di Tempat | 7 | 17 | Rp 342.000 |
| Bawa Pulang | 4 | 96 | Rp 1.048.000 |
| **TOTAL** | **11** | **113** | **Rp 1.390.000** |
| Reguler | 9 | 108 | Rp 1.230.000 |
| VIP | 2 | 5 | **Rp 160.000** |

Aritmatika silang: 342.000 + 1.048.000 = 1.390.000 = 1.230.000 + 160.000 = total KPI. Konsisten.

### Booking rujukan

| ID | Nilai terukur |
|---|---|
| `BKG-20260406` | Total **Rp 288.000** (24 × 12.000), batas "Sab, 05 Des 2026 · 10:00" |
| `BKG-20260407` | Estimasi **Rp 480.000** (48 × 10.000) |
| `BKG-20260380` | Total **Rp 180.000** (14 × 12.000 + 12.000) |
| `BKG-20260375` | Total **Rp 100.000** (10 × 10.000) |

Angka mockup `Rp 3.820.000` **tidak** dipakai: ia mengasumsikan 42 sesi historis yang
tidak pernah disediakan. Seed hanya memuat 11 sesi non-Batal.

---

## 6. Rute

| Kelompok | Jumlah | Status |
|---|---|---|
| GET halaman (termasuk 2 cetak, `/masuk`, `/member`) | **14** | semua `200` |
| `@GetMapping` total | **30** | — |
| `@PostMapping` total | **22** | — |
| Rute portal Member di balik sesi | 5 (M1–M5) | `302 → /member` bila sesi kosong |

---

## 7. Ukuran codebase (diukur)

| Area | Berkas | Baris |
|---|---|---|
| Java `src/main` | 50 | **3.941** |
| Java `src/test` | 12 | **1.250** |
| Template Thymeleaf | 31 (25 halaman + 6 fragmen) | **2.893** |
| CSS sumber | 9 (+1 `bootstrap.scss`) | **4.513** |
| JS aplikasi | 1 | **350** |
| `database/01-schema.sql` | 1 | 245 |
| `database/02-seed.sql` | 1 | 192 |

---

## 8. Batasan yang jujur (belum dikerjakan)

1. **Tidak ada test yang menyentuh MySQL nyata.** Semua test `app` memakai mock;
   kandidat berikutnya adalah Testcontainers.
2. **`mvnw` tidak berfungsi** di mesin ini (gagal mengunduh distribusi). Semua perintah
   lokal memakai Maven di `.tools/`; CI memakai Maven dari `actions/setup-java`.
3. **Tanpa formatter otomatis** (Prettier). Gaya konsisten tetapi tidak ditegakkan mesin.
4. **CI memakai `actions/*@v4`** — GitHub menandai Node 20 deprecated (anotasi, bukan
   kegagalan). Naik ke `v5` belum dilakukan.
5. **`figma.figcraft` adalah acuan rasa visual, bukan target 1:1.** Konsekuensinya
   beberapa geometri mockup sengaja tidak diikuti (lihat `CODE-STANDARDS.md` §4.3).
6. **Portal Member bukan autentikasi.** Tidak ada kata sandi, OTP, atau RBAC.

---

## 9. Cara mengulang semua angka di dokumen ini

```bash
# 1) test + lint + build
cd frontend && npm run verify && cd ..
cd backend && mvn -B -pl app -am test && cd ..

# 2) data seed
mysql -u root -N -e "
SELECT 'member', COUNT(*) FROM db_rental_konsol_game.tb_member
UNION ALL SELECT 'unit', COUNT(*) FROM db_rental_konsol_game.tb_unit_konsol
UNION ALL SELECT 'game', COUNT(*) FROM db_rental_konsol_game.tb_katalog_game
UNION ALL SELECT 'booking', COUNT(*) FROM db_rental_konsol_game.tb_booking
UNION ALL SELECT 'jaminan', COUNT(*) FROM db_rental_konsol_game.tb_jaminan_sewa
UNION ALL SELECT 'ext', COUNT(*) FROM db_rental_konsol_game.tb_perpanjangan_sewa;"

# 3) angka UI (server harus hidup)
curl -sS http://localhost:8080/ | grep -oE 'nb-kpi__value">[^<]*'
curl -sS http://localhost:8080/ | grep -oE -- '--persen:[0-9]+'
curl -sS http://localhost:8080/reports/revenue | grep -oE 'nb-kpi__value"[^>]*>[^<]*'
```

Bila angka di sini berbeda dengan hasil perintah di atas, **perintah yang benar** —
perbarui dokumen ini pada commit yang sama.
