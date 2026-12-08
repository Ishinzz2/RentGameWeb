# Neon Booth — Sistem Informasi Rental Konsol Game

Aplikasi operasional rental konsol game: **dashboard kasir** + **portal penyewa (Member)**.
Backend modular Spring Boot (Java 25), tampilan server-rendered Thymeleaf, aset gaya
dibangun dari sumber Sass/Tailwind di `frontend/` lalu disalin ke resource statis.

> **Status terverifikasi (2026-12-08, branch `feat/db-v5-karyawan`):** **74 test hijau**
> (19 core + 55 app) · server v5 melayani **23 rute `200`** · data seed nyata
> 8 member / 8 unit / 5 game / 3 karyawan / 12 booking (induk) + 4 `tb_sewa` + 8 `tb_main_di_tempat`.
> Skema v5 belum di-merge ke `main` sampai operator menyetujui.

---

## 1. Ringkasan teknis

| Aspek | Nilai (terukur) |
|---|---|
| Bahasa / runtime | Java 25 (Temurin 25.0.5.1) |
| Framework | Spring Boot 4.2.0 (Spring MVC + Thymeleaf + Spring Data JPA) |
| Basis data | MySQL 9.4.0 (Laragon), port 3306, DB `db_rental_konsol_game` |
| Build backend | Maven 3.10.2 (lokal di `.tools/`; `mvnw` tidak dipakai — lihat §2.1) |
| Gaya | Bootstrap 5.3.9 (Sass) + Tailwind CSS 4.3.5 + token `--nb-*` |
| JS | vanilla ES2015+, satu berkas `frontend/assets/js/app.js` (350 baris) |
| Lint | ESLint 9.39.5 + Stylelint 16.26.1 |
| Modul Maven | `core` (domain) + `app` (web), induk `rentgame-parent` |

Ukuran kode (diukur, bukan perkiraan):

| Area | Berkas | Baris |
|---|---|---|
| Java `src/main` | 50 | 3.941 |
| Java `src/test` | 12 | 1.250 |
| Template Thymeleaf | 31 (25 halaman + 6 fragmen) | 2.893 |
| CSS sumber (`frontend/src/styles/*.css`) | 9 | 4.513 |
| JS aplikasi | 1 | 350 |

---

## 2. Komponen yang wajib dipasang developer

Semua versi di bawah **dibaca langsung dari mesin pengembangan ini** (2026-12-08), bukan
dari dokumentasi vendor. Kolom *Wajib untuk* memisahkan kebutuhan menjalankan aplikasi
dari kebutuhan memenuhi gerbang kualitas.

### 2.1 Runtime, build, dan basis data (pasang manual)

| Komponen | Versi terukur | Wajib untuk | Catatan pemasangan |
|---|---|---|---|
| **JDK 25** | Temurin `25.0.5.1+2` (`JAVA_HOME=D:\Apps\Program Lang\jdk-25.0.5.1+2`) | build + run backend | `backend/pom.xml` menetapkan `<java.version>25</java.version>`. JDK 21 **tidak cukup** — kompilasi gagal. `JAVA_HOME` harus menunjuk direktori JDK (bukan `jre`). |
| **Maven 3.10.2** | Apache Maven `3.10.2` (`D:\Tugas\RentGameWeb\.tools\apache-maven-3.10.2`) | build backend | **`backend/mvnw` tidak bisa dipakai** di repo ini (wrapper gagal mengunduh distribusi). Pasang Maven 3.9+ sendiri, lalu pastikan `mvn -v`. Folder `.tools/` di-`.gitignore` — tidak ikut repo, harus dibuat/dipasang per mesin. |
| **Node.js** | `v26.14.0` di mesin ini · CI memakai `22` | build aset `frontend/` | Minimal Node 20 (Sass modern API + Tailwind 4). Target aman = **Node 22**, karena itu yang dipakai CI. |
| **npm** | `11.21.3` | memasang dependensi frontend | Ikut Node. `frontend/package-lock.json` di-commit → pakai `npm ci` agar pohon dependensi identik dengan CI. |
| **MySQL Server** | `9.4.0` (Laragon, port `3306`) | basis data | Nama DB `db_rental_konsol_game`, user `root` tanpa sandi (lihat `backend/app/src/main/resources/application.yml`). Untuk kredensial lain: buat `application-local.yml` yang sudah di-`.gitignore`. |
| **Git** | `2.56.1.windows.1` | clone, commit, push | Repo tanpa submodule. |

Tidak ada komponen di luar daftar ini yang dibutuhkan untuk build bersih.

### 2.2 Dependensi frontend (dipasang otomatis, jangan manual)

Semua diambil dari `frontend/package-lock.json` oleh `npm ci`. Jangan `npm install <paket>`
tanpa memperbarui lock, atau CI `npm ci` akan gagal.

| Paket | Versi di `package.json` | Peran |
|---|---|---|
| `bootstrap` | `5.3.9` | grid + komponen dasar, dikompilasi ulang lewat Sass (`build:scss`) |
| `sass` | `1.108.2` | kompilasi `src/styles/bootstrap.scss` → `.build/bs-custom.css` |
| `tailwindcss`, `@tailwindcss/cli` | `4.3.5` | `build:css` → `.build/main.css` (minified) |
| `eslint`, `@eslint/js` | `^9.39.5` | `npm run lint:js` |
| `stylelint`, `stylelint-config-standard` | `^16.26.1`, `^36.0.1` | `npm run lint:css` |

### 2.3 Yang TIDAK perlu dipasang

- **Docker / Testcontainers** — test memakai `standaloneSetup` + Mockito, tanpa database.
- **Gradle / Ant** — proyek Maven murni (`backend/pom.xml` parent + 2 modul).
- **Google Fonts atau koneksi internet untuk font** — 3 keluarga font (Outfit, Instrument
  Sans, JetBrains Mono) sudah di-self-host sebagai `.woff2` di `frontend/assets/fonts/` dan
  **di-commit** (6 berkas, ±107 KB). Tidak ada langkah unduh font.
- **Payment gateway, WhatsApp/OTP, layanan pengiriman** — memang tidak dibangun (§8).

### 2.4 Cek cepat setelah semua terpasang

```bash
java -version      # harus 25.x
mvn -v             # harus 3.10.x  (mvnw TIDAK dipakai)
node -v            # >= 20, ideal 22
npm -v
mysql --version    # 9.x
```

Kalau kelima perintah itu menjawab, langkah di §3 dijamin bisa diikuti apa adanya.

---

## 3. Menjalankan (jalur yang sudah terbukti di mesin ini)

```bash
# 0) dari root workdir
export PATH="$PWD/.tools/apache-maven-3.10.2/bin:$PATH"

# 1) database (reset bersih)
mysql -u root --default-character-set=utf8mb4 < database/01-schema.sql
mysql -u root --default-character-set=utf8mb4 < database/02-seed.sql

# 2) aset gaya (wajib setelah mengubah CSS/JS)
cd frontend && npm ci && npm run build && cd ..

# 3) backend
cd backend && mvn -B -DskipTests package && cd ..
java -jar backend/app/target/rentgame-app-0.0.1-SNAPSHOT.jar
```

Aplikasi melayani **http://localhost:8080**. Rincian lengkap, jebakan build, dan cara
memverifikasi angka ada di [`docs/RUNBOOK.md`](docs/RUNBOOK.md).

### Gerbang kualitas (wajib lulus sebelum commit)

```bash
cd frontend && npm run verify          # ESLint + Stylelint + build
cd ../backend && mvn -B -pl app -am test   # 19 test core + 55 test app
```

`-am` wajib: tanpa itu modul `core` tidak dibangun dan `app` gagal kompilasi.

---

## 4. Struktur repositori

```
RentGameWeb/
├─ backend/          Maven multi-module (parent + core + app)
│  ├─ core/          domain JPA, repository, service, DTO, utilitas (tanpa HTTP)
│  └─ app/           controller, template Thymeleaf, aset statis hasil build
├─ frontend/         SUMBER gaya & JS (satu-satunya tempat menyunting CSS/JS)
├─ database/         01-schema.sql (DDL + 3 trigger), 02-seed.sql
├─ docs/             dokumentasi teknis (lihat docs/INDEX.md)
├─ .github/workflows/ci.yml   gate otomatis GitHub Actions
├─ CONTRIBUTING.md   aturan kontribusi + kontrak rute + DoD (WAJIB dibaca agent)
└─ figma JAVA/, *.fig, *.figcraft   spesifikasi & desain asli (READ-ONLY)
```

Aturan kepemilikan folder (ringkas): `backend/app/src/main/resources/static/**` adalah
**hasil build** — jangan disunting manual. Sumbernya `frontend/`.

---

## 5. Peta halaman (14 rute, semua `200`)

| Rute | Halaman | Template |
|---|---|---|
| `/` | Dashboard operasional (KPI + gauge + sesi berjalan) | `dashboard.html` |
| `/members` | Data member | `member.html` |
| `/units` | Unit konsol (Grid Bilik / Tabel) | `unit.html` |
| `/games` | Katalog game per unit | `game.html` |
| `/bookings` | Booking & Sesi + filter status | `booking.html` |
| `/bookings/baru` | Form buat booking | `booking-form.html` |
| `/jaminan` | Jaminan sewa (catat / kembalikan / sita) | `jaminan.html` |
| `/extend` | Perpanjangan sewa | `extend.html` |
| `/reports/revenue` | Laporan pendapatan & denda | `revenue.html` |
| `/reports/inventory` | Laporan inventaris & game | `inventory.html` |
| `/reports/revenue/cetak` | Versi cetak A4 (tanpa chrome) | `revenue-cetak.html` |
| `/reports/inventory/cetak` | Versi cetak A4 (tanpa chrome) | `inventory-cetak.html` |
| `/masuk` | Entry "Pilih Peran" (Admin/Kasir vs Member) | `masuk.html` |
| `/member` | Portal Member M0 (pilih member dari daftar, tanpa kredensial) | `member-masuk.html` |

Portal Member lanjutan (perlu sesi `memberId`): `/member/beranda`, `/member/katalog`,
`/member/ajukan`, `/member/booking`, `/member/profil`.
Kontrak rute lengkap (termasuk POST) ada di [`CONTRIBUTING.md` §5.6](CONTRIBUTING.md).

---

## 6. Aturan bisnis yang mengikat

1. **Nilai turunan tidak pernah disimpan.** `jadwalSelesaiAwal`, `batasKembaliEfektif`,
   `totalTagihanSesi`, `sisaMenit` dihitung di `core/support/Perhitungan.java` dan
   dipetakan sebagai field `@Transient`. Tidak ada kolom database untuk nilai ini.
2. **Bawa Pulang dijaga dua lapis**: 3 trigger MySQL (`trg_*`) + cermin aturan di service.
   `Berjalan` wajib jaminan `Ditahan`; `Selesai` wajib semua jaminan selesai.
3. **`ddl-auto: none`** — skema dikelola `database/*.sql`. Mengubahnya akan menghapus
   trigger dan CHECK constraint.
4. **`open-in-view: false`** — semua query yang dibaca template wajib `JOIN FETCH`.
5. **Server penjaga terakhir.** Dropdown hanya menawarkan unit `Tersedia`, tetapi service
   tetap menolak bila unit tidak sah.
6. **Angka di template selalu dari query.** Tidak ada angka statis di HTML.

---

## 7. Dokumentasi

| Dokumen | Isi |
|---|---|
| [`docs/INDEX.md`](docs/INDEX.md) | **Peta baca untuk AI agent** — urutan baca + perkiraan token |
| [`docs/CODEBASE-MAP.md`](docs/CODEBASE-MAP.md) | Peta berkas per paket + peran + ukuran |
| [`docs/ROUTES-AND-UI.md`](docs/ROUTES-AND-UI.md) | Kontrak rute, template, model attribute, hook `data-*`, fakta UI terukur |
| [`docs/STATE-OF-BUILD.md`](docs/STATE-OF-BUILD.md) | Snapshot kondisi terverifikasi: versi, gate, angka DB/UI, batasan |
| [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) | Mengapa modular, alur request, lapisan tampilan |
| [`docs/DESIGN-TOKENS.md`](docs/DESIGN-TOKENS.md) | Token warna/kaca/jarak/gerak + skala kontrol |
| [`docs/RUNBOOK.md`](docs/RUNBOOK.md) | Menjalankan, verifikasi rute, jebakan yang sudah terbukti |
| [`docs/SCHEMA-NOTES.md`](docs/SCHEMA-NOTES.md) | Penyesuaian nullability P1–P3 + risiko |
| [`docs/SEED-NOTES.md`](docs/SEED-NOTES.md) | Isi seed, sumber angka, deviasi sadar |
| [`CONTRIBUTING.md`](CONTRIBUTING.md) | Aturan kontribusi, struktur folder, kontrak rute, DoD |

---

## 8. Yang sengaja TIDAK dibangun

Mengikuti `figma JAVA/prompt_sewa_bawa_pulang_figcraft.md` §0.2 dan Sub-PRD §3:

- autentikasi berkata sandi / OTP / RBAC — portal Member hanya **memilih**
  `id_member` yang sudah terdaftar (tanpa HP, sandi, atau OTP)
- payment gateway, notifikasi WhatsApp/email
- pengantaran/kurir/GPS, unggah foto KTP, tanda tangan digital
- denda kerusakan terpisah atau potongan deposit parsial (kerusakan → `Disita/Hangus`)
- input manual untuk nilai turunan (semua read-only)

---

## 9. Status & batasan yang jujur

- **Test** mencakup controller (`standaloneSetup` + Mockito) dan utilitas murni.
  Belum ada test yang menyentuh MySQL nyata (kandidat: Testcontainers).
- **`mvnw` rusak** di mesin ini (gagal mengunduh distribusi) → selalu pakai Maven di
  `.tools/`. CI memakai Maven dari `actions/setup-java`.
- **`figma.figcraft` adalah acuan rasa visual, bukan target 1:1.** Keputusan ini
  terdokumentasi di `CONTRIBUTING.md` §4.3.
- Angka pendapatan mengikuti data seed (11 sesi, **Rp 1.390.000**), bukan angka mockup
  `Rp 3.820.000` yang mengasumsikan 42 sesi historis yang tidak pernah disediakan.

Detail angka & cara mengukurnya: [`docs/STATE-OF-BUILD.md`](docs/STATE-OF-BUILD.md).
