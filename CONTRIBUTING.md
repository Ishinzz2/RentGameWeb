# CONTRIBUTING.md — RentGameWeb

Panduan kontribusi untuk **Sistem Informasi Rental Konsol Game** (project UAS).
Dokumen ini ditujukan untuk kontributor manusia **dan** AI Agent lain agar setiap
perubahan konsisten dengan arsitektur, skema database, dan design system yang sudah
ditetapkan.

> **ATURAN WAJIB — JANGAN DILEWATI**
> Setiap perubahan pada codebase yang **memengaruhi aturan, struktur folder, alur kerja,
> skema database, kontrak rute, atau design token** WAJIB disertai pembaruan file
> `CONTRIBUTING.md` **pada perubahan (commit) yang sama**.
> Tidak ada pengecualian. Pull request / commit yang mengubah salah satu hal di atas
> tanpa memperbarui `CONTRIBUTING.md` dianggap **belum selesai** dan harus ditolak.
>
> Aturan ini berlaku juga bagi AI Agent: sebelum menutup tugas, periksa apakah
> `CONTRIBUTING.md` masih akurat. Jika tidak, perbarui dulu.

---

## 1. Ringkasan Project

| Aspek | Keterangan |
|---|---|
| Nama | RentGameWeb — Neon Booth |
| Jenis | Aplikasi web operasional kasir/admin rental konsol game + portal member |
| Bahasa dokumentasi | **Bahasa Indonesia** (seluruh komentar kode, pesan UI, commit, dan dokumen) |
| Bahasa kode | Identifier, nama tabel, nama kolom, nama paket = **Inggris** |
| Backend | Java 25 · Spring Boot 4.2.0 · Spring MVC (Thymeleaf) · Spring Data JPA |
| Frontend | Thymeleaf + Bootstrap 5.3.9 (dikompilasi dari Sass) + Tailwind CSS 4.3.5 + `glass.css` |
| Database | MySQL 9.4 (Laragon) · `db_rental_konsol_game` |
| Build | Maven Wrapper (Maven 3.10.2) · npm (frontend) |
| Design source | `figma.figcraft` (tema terang) + `hasil warna-warni figma.fig` (tema gelap Neon Booth) |

**Bukan** SPA React. Render dilakukan server-side oleh Thymeleaf; JavaScript hanya
untuk interaksi ringan (tema, sidebar, hitung mundur).

---

## 2. Struktur Folder

```
RentGameWeb/
├─ backend/                     ← Maven multi-module (parent + 2 modul)
│  ├─ pom.xml                   POM induk (packaging: pom, modules: core, app)
│  ├─ mvnw / mvnw.cmd           Maven Wrapper — RUSAK di repo ini, jangan dipakai
│  │                            (gagal mengunduh distribusi; pakai Maven lokal/CI)
│  ├─ core/                     MODUL DOMAIN — tidak tahu HTTP/Thymeleaf
│  │  └─ src/main/java/id/ac/rentgame/core/
│  │     ├─ domain/             6 entity JPA = 6 tabel kanonik
│  │     ├─ repository/         Spring Data JPA (JOIN FETCH untuk relasi)
│  │     ├─ service/            baca (read-only) + tulis (transaksi CRUD)
│  │     ├─ dto/                Form* (binding + validasi Bean Validation)
│  │     └─ support/            Konstanta, Format, Perhitungan, AturanBisnisException
│  └─ app/                      MODUL PRESENTASI — aplikasi yang dijalankan
│     └─ src/main/
│        ├─ java/id/ac/rentgame/app/
│        │  ├─ RentGameApplication.java
│        │  └─ web/             controller per modul halaman
│        └─ resources/
│           ├─ application.yml
│           ├─ templates/       Thymeleaf (satu file per halaman + fragments/)
│           └─ static/assets/   HASIL BUILD — jangan disunting manual
├─ frontend/                    ← sumber gaya (single source of truth)
│  ├─ package.json              skrip build + devDependency
│  ├─ src/styles/
│  │  ├─ bootstrap.scss         Bootstrap dari Sass ($enable-important-utilities: false)
│  │  ├─ main.css               entry: urutan @layer + @theme + @source
│  │  ├─ tokens.css             token Neon Booth (terang + [data-theme="dark"])
│  │  ├─ glass.css              material kaca + fallback aksesibilitas
│  │  ├─ components.css         sidebar, badge, tabel, KPI, gauge, cetak
│  │  └─ fonts.css              @font-face font lokal
│  ├─ assets/fonts/             .woff2 (Outfit, Instrument Sans, JetBrains Mono)
│  ├─ assets/js/app.js          interaksi: tema, sidebar, hitung mundur
│  └─ scripts/sync.mjs          salin hasil build → backend static
├─ database/
│  ├─ 01-schema.sql             DDL kanonik + 3 trigger (SUMBER KEBENARAN SKEMA)
│  └─ 02-seed.sql               seed Dataset v2 + catatan kelengkapan
├─ docs/                        INDEX (peta baca agent), STATE-OF-BUILD, ROUTES-AND-UI,
│                              CODEBASE-MAP, ARCHITECTURE, DESIGN-TOKENS, RUNBOOK,
│                              SCHEMA-NOTES, SEED-NOTES
├─ figma JAVA/                  spesifikasi asli (READ-ONLY, jangan diubah)
├─ figma.figcraft               file desain tema terang (tidak di-commit)
└─ hasil warna-warni figma.fig  file desain tema gelap (tidak di-commit)
```

### Aturan kepemilikan folder (siapa boleh mengubah apa)

| Folder | Boleh diubah | Catatan |
|---|---|---|
| `frontend/src/**`, `frontend/assets/**` | Ya | Satu-satunya tempat menulis CSS/JS |
| `backend/app/src/main/resources/static/**` | **Tidak** | Hasil `npm run build`; akan tertimpa |
| `backend/core/**` | Ya | Domain/repository/service |
| `backend/app/**/web/**`, `templates/**` | Ya | Controller + view |
| `database/01-schema.sql` | Hati-hati | Perubahan skema wajib memperbarui `docs/SCHEMA-NOTES.md` |
| `figma JAVA/**` | **Tidak** | Sumber spesifikasi read-only |
| `*.fig`, `*.figcraft` | **Tidak** | Di-ignore git; dibaca via FigCraft MCP |

---

## 3. Skema Database Kanonik (v5)

9 tabel. **Nama tabel dan kolom tidak boleh diubah** dari DDL kanonik `database/01-schema.sql`.

Ciri khas v5: `tb_booking` adalah **induk tunggal** transaksi; rincian dipisah ke dua
tabel anak ber-PK bersama (`@MapsId`) menurut `jenis_sewa`. `tb_karyawan` memegang
kendali akun Admin/Kasir.

| Tabel | PK | Kolom penting |
|---|---|---|
| `tb_member` | `id_member` | `nama_lengkap`, `no_hp` (unique), `email` (NULL, unique), `alamat` (NULL), `tgl_daftar` |
| `tb_karyawan` | `id_karyawan` | `nama_lengkap`, `username` (unique), `password_hash` PBKDF2 (`pbkdf2$iter$salt$hash`), `role` ENUM(Admin,Kasir), `no_hp`, `status_aktif`, `tgl_masuk` |
| `tb_unit_konsol` | `id_unit` | `nama_konsol`, `nomor_bilik`, `tipe_bilik` ENUM(Reguler,VIP), `tarif_per_jam`, `jumlah_stik_bawaan`, `status_unit` ENUM(Tersedia,Dipakai,Maintenance) |
| `tb_katalog_game` | `id_game` | `id_unit` FK, `judul_game`, `genre`, `rating_usia`, UNIQUE(`id_unit`,`judul_game`) |
| `tb_booking` | `id_booking` | `id_member` FK, `id_unit` FK, `jenis_sewa` ENUM(Di Tempat,Bawa Pulang), **`waktu_mulai` DATETIME** (pengganti `tgl_main`+`jam_mulai`), `durasi_jam`, `tarif_per_jam_saat_booking`, `waktu_checkin`, `waktu_checkout`, `waktu_bayar`, `metode_bayar` (NULL), `status_booking` ENUM(Menunggu,Berjalan,Selesai,Batal), `id_karyawan` FK (NULL, jejak kasir) |
| `tb_sewa` | `id_booking` | **anak Bawa Pulang** (PK = FK ke `tb_booking`), `jumlah_stik_tambahan`, `biaya_stik_tambahan`, `denda_overtime` |
| `tb_main_di_tempat` | `id_booking` | **anak Di Tempat** (PK = FK ke `tb_booking`), `jumlah_stik_tambahan`, `biaya_stik_tambahan`, `denda_overtime`, `nomor_bilik_snapshot` |
| `tb_jaminan_sewa` | **`nomor_identitas`** | `id_booking` FK, `jenis_jaminan` ENUM(KTP,SIM,Kartu Pelajar/KTM,Deposit Tunai), `nominal_deposit`, `waktu_serah`, `waktu_ambil_balik`, `status_jaminan` ENUM(Ditahan,Dikembalikan,Disita/Hangus) |
| `tb_perpanjangan_sewa` | `id_perpanjangan` | `id_booking` FK, `waktu_pengajuan`, `tambahan_durasi`, `biaya_perpanjangan`, `metode_bayar`, `batas_kembali_lama`, `batas_kembali_baru` |

### 3 penyesuaian yang WAJIB dipertahankan (lihat `docs/SCHEMA-NOTES.md`)

| Kode | Perubahan | Alasan |
|---|---|---|
| P1 | `tb_member.email` NOT NULL → **NULL** | Form Member di Sub-PRD menetapkan email opsional |
| P2 | `tb_member.alamat` NOT NULL → **NULL** | Alamat opsional; Dataset v2 butuh Maya Putri alamat kosong sebagai demo peringatan lunak |
| P3 | `tb_booking.metode_bayar` NOT NULL → **NULL** | Form "Buat Booking Baru" tidak punya field `metode_bayar`; diisi saat check-out |

### Perubahan v5 yang mengikat

| Kode | Perubahan | Alasan |
|---|---|---|
| V5-1 | Tabel baru `tb_karyawan` (akun Admin/Kasir, `password_hash` PBKDF2) | Login staf berkredensial; satu-satunya jalur ber-password |
| V5-2 | `tgl_main` + `jam_mulai` DIGABUNG → `waktu_mulai DATETIME` | Satu titik waktu, tidak ada dua kolom yang bisa bertentangan |
| V5-3 | PK `tb_jaminan_sewa`: `id_jaminan` → **`nomor_identitas`** | Nomor identitas adalah identitas nyata jaminan; ID buatan dihapus |
| V5-4 | `tb_booking_sesi` dipecah → `tb_booking` (induk) + `tb_sewa` / `tb_main_di_tempat` (anak, PK bersama) | Kolom khusus per jenis sewa tidak lagi saling menganggur; trigger menjaga jenis |
| V5-5 | `tb_booking.id_karyawan` mencatat kasir yang membuat booking | Jejak audit admin↔user |

### Nilai turunan — DILARANG DISIMPAN

Dihitung di `core/support/Perhitungan.java` dan disimpan sebagai field `@Transient`:

- `jadwalSelesaiAwal` = `waktu_mulai + durasi_jam`
- `batasKembaliEfektif` = `jadwalSelesaiAwal + total durasi perpanjangan`
- `totalTagihanSesi` = `durasi_jam × tarif_per_jam_saat_booking + biaya_stik_tambahan + denda_overtime + total biaya perpanjangan`
- `sisaMenit` = selisih `batasKembaliEfektif` dengan waktu sekarang

Di template, semua nilai turunan wajib **read-only** (teks, bukan input).

### Trigger database — jangan ditimpa

`database/01-schema.sql` membuat 6 trigger:

1. `trg_jaminan_before_insert` / `trg_jaminan_before_update` — jaminan hanya sah untuk booking `Bawa Pulang`.
2. `trg_booking_before_update` — `Berjalan` butuh jaminan `Ditahan`; `Selesai` butuh semua jaminan selesai.
3. `trg_booking_before_insert` — normalisasi/penjagaan nilai induk sebelum insert.
4. `trg_sewa_cek_jenis` / `trg_main_cek_jenis` — anak hanya boleh disisipkan untuk `jenis_sewa` yang cocok
   (menyisipkan `tb_sewa` untuk booking Di Tempat ditolak `ERROR 1644`).

`spring.jpa.hibernate.ddl-auto` **harus tetap `none`**. Jangan pernah diubah ke
`update`/`create` — Hibernate akan mengabaikan trigger dan CHECK constraint.

---

## 4. Standar Penulisan Kode

### 4.1 Java (modul `core` dan `app`)

- Paket: `id.ac.rentgame.core.**` (domain/repository/service/support) dan `id.ac.rentgame.app.**` (web).
- **Lapisan:** controller → service → repository. Controller **tidak** memanggil repository langsung.
- **`core` tidak boleh** mengimpor `org.springframework.web.*` atau `thymeleaf`.
- Entity memakai **String** untuk kolom ENUM (bukan `enum` Java) agar nilai database identik dengan ERD.
- Relasi yang dibaca template wajib `JOIN FETCH` di repository (`open-in-view: false`).
- Service baca: `@Transactional(readOnly = true)`.
- Nama field Java camelCase; nama kolom eksplisit via `@Column(name = "...")`.
- Setiap class/berkas diberi JavaDoc singkat berbahasa Indonesia yang menjelaskan **alasan**, bukan mengulang nama method.

### 4.2 Thymeleaf

- Satu file per halaman di `templates/`, nama = nama view yang dikembalikan controller.
- Fragmen bersama ada di `templates/fragments/` (`head`, `sidebar`, `topbar`, `flash`).
- Halaman tulis: `member-form`/`unit-form`/`game-form` (satu berkas per entitas) dan
  `hapus.html` (dipakai bersama ketiga entitas untuk konfirmasi hapus).
- Wajib memakai fragmen, bukan menyalin markup sidebar/topbar antar halaman.
- Semua teks UI berbahasa Indonesia.
- Setiap tabel: `<caption class="visually-hidden">` + `<th scope="col">`.
- Semua `<input>` teks wajib `maxlength` persis sesuai batas kolom MySQL (10/12/15/20/30/50/100).
- Nilai turunan tidak boleh dirender sebagai input.

### 4.3 CSS / Frontend

- **Tidak ada hex langsung di template atau komponen.** Selalu rujuk token `--nb-*`.
- Urutan `@layer` di `frontend/src/styles/main.css` adalah **kontrak**:
  `theme → base → bootstrap → components → utilities`. Jangan diubah tanpa uji ulang di browser.
- `$enable-important-utilities: false` di `bootstrap.scss` **wajib tetap** — tanpanya utilitas Bootstrap akan mengalahkan Tailwind.
- Bootstrap dikompilasi dari Sass lokal, **bukan CDN**. Alasan: portabilitas workdir + kontrol layer.
- Font di-self-host di `frontend/assets/fonts/`, bukan Google Fonts CDN.
- Animasi hanya pada `transform`/`opacity`; hormati `prefers-reduced-motion`.
- Setiap material kaca wajib punya fallback (`@supports not (backdrop-filter)` + `prefers-reduced-transparency`).
- **Model sidebar v4 (berlaku, menggantikan model mockup):** sidebar adalah panel tetap
  **248 px** dengan label & judul kelompok SELALU tampil; tidak ada rail, tidak ada
  hover-expand, tidak ada `body.sidebar-collapsed`/`localStorage`. Jarak kapsul ke tepi
  viewport **14 px** (dari 24 px) sehingga konten utama mendapat **276 px** offset
  (14 + 248 + 14) alih-alih 312 px — ruang kerja bertambah **36 px** tanpa satu pun label
  terpotong (diukur: 18 label, 0 `scrollWidth > clientWidth`). Alasan: hover-expand pada
  mockup membuat menu sulit ditebak dan label hilang saat kursor keluar. `figma.figcraft`
  tetap acuan rasa visual, bukan target 1:1.
- **`frontend/src/styles/animasi.css` adalah satu-satunya tempat aturan gerak.** Nilainya
  diambil dari `prompt_animasi_figcraft_rental_konsol.md`: press 100 ms (scale .97),
  hover 150 ms, page 320 ms, spring 350 ms `cubic-bezier(.22,1,.36,1)`, toast masuk 300 ms
  / keluar 200 ms, shimmer skeleton 1200 ms. Hanya `transform`, `opacity`, dan warna yang
  dianimasikan — **jangan** menganimasikan `blur`.
- **Satu-satunya animasi berulang adalah shimmer skeleton.** Pulsa badge overtime hanya
  sekali (600 ms). Pelanggaran aturan ini adalah regresi.
- Umpan balik aksi dirender sebagai **toast** (`fragments/flash.html` + `animasi.css`),
  bukan banner statis: masuk dari kanan atas, auto-dismiss 3000 ms (`data-toast`).

- **Portal Member memakai penanda `body.nb-portal-member`.** Semua aturan offset portal
  (topbar `min-height: 68px` + `margin-bottom: 4px`, `main { padding-top: 4px; gap: 24px }`)
  hanya boleh aktif lewat kelas itu supaya halaman admin tidak ikut bergeser. Geometri
  acuannya `Member/*/Desktop` pada `figma.figcraft`: header 1296x68 @ (120,28), blok konten
  pertama selalu mulai **y = 124**.
- **Wrapper toast wajib `display: contents`** (`.nb-main > div:has(> .nb-toast)`). Toast
  adalah overlay pada desain (`Overlay/Toast-*`), jadi tidak boleh mengambil satu celah
  `gap` di dalam flex `.nb-main`.
- **Komponen portal Member** (M0-M5) tinggal di blok `PORTAL MEMBER` pada `components.css`:
  `.nb-masuk*` (Card/PilihPeran 560x683 r28 p32 g20; RoleSelector 2x242x86 r18),
  `.nb-peran*`, `.nb-mgrid*`, `.nb-sesi*`, `.nb-unitt*`, `.nb-catalog`/`.nb-unitcard*`,
  `.nb-ajukan`/`.nb-formstack*`/`.nb-policy`/`.nb-nextsteps`, `.nb-bookinggrid`/
  `.nb-bookinglist`/`.nb-bookingcard*`/`.nb-drawer*`, `.nb-profilgrid`/`.nb-identitas*`,
  `.nb-seg`, `.nb-jadwal`, `.nb-caption`, `.nb-divider-fade`, `.nb-table--tinggi`.
  Nilainya hasil pengukuran `figma.figcraft`, bukan taksiran — jangan diubah tanpa
  mengukur ulang di browser pada 1440x1024.
- **Label & helper field** memakai ukuran desain: label 11/16 (bukan 12/18), helper 11/16,
  input `line-height: 18px` sehingga tinggi kotak input = 44 px. Perubahan salah satu nilai
  ini akan menggeser tinggi `Card/PilihPeran` dari 683 px.

- **Halaman entry `/masuk` memakai komponen `Card/PilihPeran` yang sama** dengan portal
  Member M0 (560x683 r28 p32 g20, `RoleSelector` 2x242x86). Jangan membuat varian kedua:
  satu set kelas `.nb-masuk*` + `.nb-peran*` dipakai kedua halaman.
- **Halaman Unit punya dua tampilan** (`Admin/Unit/Grid-Bilik` + `Admin/Unit/Tabel`) yang
  dipilih lewat `data-bilik-view` pada `<body>`: `.nb-grid-bilik`/`.nb-booth*` (kartu
  306x286 r24 p20, aura 196 px per status, nomor bilik 64/68) dan tabel biasa. Toggle
  `data-bilik-toggle` + filter `data-filter-tipe` dijalankan `app.js`; jangan menambah
  logika tampilan di server.
- **Halaman cetak A4** (`revenue-cetak.html`, `inventory-cetak.html`) adalah halaman
  mandiri tanpa sidebar/topbar, memakai `.nb-paper*` (794x1123, padding 48, Letterhead
  698x88, SummaryBox 698x123 / SummaryStrip 698x64, PrintFooter 698x87 dengan Sign 200x70).
  Satu-satunya aturan `@page` berada di blok itu — jangan menambah `@page` kedua.
- **State galat** memakai `.nb-errorstate*` (`Card/ErrorState` 560x380, padding 36, gap 18,
  ikon 64) dan dirender `error.html`; jangan mengembalikan halaman error bawaan Spring.
- **Sidebar admin punya `Action/Cetak` + `Action/GantiPeran`** di kaki sidebar sesuai
  `Sidebar/Admin-Interactive`. Cetak memakai `data-aksi="cetak"` (handler di `app.js`),
  ganti peran menuju `/masuk`. Jangan menghapus salah satunya.

- **Portal Member punya lapisan mobile** (`Member/<halaman>/Mobile` 390x844) yang hanya
  aktif di `max-width: 992px`: `.nb-mobilebar` (342x68 r36, fixed 24/24, 5 tab 44x44 r16,
  tab aktif beranimasi `nb-pill-masuk` 350 ms), `.nb-scrollfade` (gradasi 128 px di tepi
  bawah), dan `.nb-sheet` (`Overlay/BottomSheet-DetailBooking-Mobile` 390x600, radius atas
  32, padding 14/24/28, gap 16, Spring 350 ms).
- **Bottom sheet tertutup WAJIB `pointer-events: none` + `visibility: hidden`.** Saat
  `prefers-reduced-motion`, sheet tidak memakai transform sehingga tetap menempati 600 px
  bawah layar; tanpa dua properti itu seluruh klik konten tertelan (regresi nyata yang
  pernah terjadi dan sudah diperbaiki).
- **Tombol Rincian dipisah per breakpoint**: `.nb-rincian-desktop` (membuka drawer kanan)
  dan `.nb-rincian-mobile` (`data-sheet-buka`). Jangan menyatukan keduanya — keduanya
  memakai jalur interaksi berbeda.
- **Kelas `.nb-*` yang ditulis di template wajib ada di `app.css`.** Sebelum commit,
  periksa silang daftar kelas template dengan hasil `npm run build`; kelas mati berarti
  kontrol terlihat aktif tetapi tidak berfungsi.

#### Lapisan tampilan v2 (`frontend/src/styles/layout-v2.css`)

`figma.figcraft` adalah **mockup**: dipakai sebagai acuan rasa visual (palet, Outfit +
Instrument Sans + JetBrains Mono, aksen violet/cyan), **bukan** target piksel 1:1.
Aturan yang mengikat lapisan ini:

- **Dimuat setelah `components.css` di layer(components)** sehingga menimpa layout mockup
  tanpa menghapus komponen yang masih dipakai. Jangan memindahkannya ke layer lain.
- **Skala & ritme sistem:** gutter 32 px, jarak blok 20/16 px, radius panel 16 / kartu 16 /
  kontrol 10–12. Semua elemen interaktif minimal **38 px** tinggi (target sentuh).
- **Kontras wajib >= 4.5:1 (WCAG AA) untuk teks normal.** Angka ini diverifikasi dengan
  komposit alpha seluruh ancestor, bukan warna elemen itu sendiri. Token yang sudah
  disetel: `--nb-text-muted: #5b6b82`, `--nb-status-{success,info,warning,danger}` versi
  lebih gelap, `--nb-id: #0369a1`.
- **Badge status memakai pasangan tinta/latar solid** (`--nb-badge-*-ink` di atas
  `--nb-badge-*-bg`), bukan `color-mix` transparan: latar transparan membuat kontras
  bergantung pada isi di belakangnya dan pernah jatuh ke 3.1:1.
- **Mesh blob hanya tekstur** (`opacity: 0.3`). Jangan menaikkannya: pada 0.55 teks muted
  turun ke 3.85:1.
- **Tabel adalah komponen kerja utama:** header sticky, tinggi baris 52 px, padding 8/12,
  `overflow: auto` dengan scrollbar tipis. Jangan menghapus `caption` (aksesibilitas).
- **Halaman cetak (`revenue-cetak.html`, `inventory-cetak.html`) tidak boleh terkena
  aturan v2** — keduanya memakai `.nb-cetak-page`/`.nb-paper` dan dikecualikan dari
  latar mesh serta sidebar.
- **`components.css` tetap sumber komponen.** Lapisan v2 hanya boleh menimpa
  tampilan/geometri, bukan menambah komponen baru dengan nama `.nb-*` lain.

- **Selector tema gelap WAJIB memakai `html[data-theme="dark"]`.** `app.js` memasang
  `data-theme` pada elemen `<html>`, bukan `data-bs-theme` pada `<body>`. Selector
  `body[data-bs-theme="dark"]` **tidak pernah cocok** (bug nyata: varian gelap monogram
  mati total). Gunakan pola `html[data-theme="dark"] body .nb-*`.
- **Blok `KOREKSI KONTRAS` adalah lapisan terakhir berkas.** Semua penimpaan kontras
  (tombol primary gelap, `.text-danger/.text-success/.text-warning`, cakram gauge) ditulis
  di sana supaya urutan cascade tidak bergantung pada posisi aturan asal. Jangan menambah
  aturan kontras di tengah berkas.
- **Utilitas warna Bootstrap ditimpa.** `.text-danger` bawaan (`#e11d48`) hanya 4.34:1 di
  tema terang dan 3.85:1 di tema gelap. Petakan ke token: `#be123c` (terang),
  `var(--nb-status-danger)` (gelap), dan setara untuk success/warning.
- **`.nb-gauge::before` harus solid `--nb-surface-1`** tanpa `backdrop-filter`: cincin
  conic-gradient di belakang label membuat kontras label tidak stabil (audit: 1.96:1).
- **Monogram memakai gradien dua violet token** (`--nb-accent` → `--nb-accent-ink`),
  bukan violet→cyan mockup: ujung cyan membuat teks putih jatuh ke 2.77:1. Varian gelap
  memakai tinta `#0e1030` di atas `--nb-accent-hover` → `#9b86ff` (>= 5.2:1).

#### Sidebar statis (`frontend/src/styles/sidebar-floating.css`)

Lapisan ketiga setelah `layout-v2.css`; **satu-satunya pemilik** aturan
`.nb-sidebar` / `.nb-nav` / `.nb-brand-copy` / `.nb-monogram` / `--nb-sidebar-w`.
Nama berkas dipertahankan agar riwayat tetap terbaca, tetapi **mekanisme melayang
sudah dibatalkan** (keputusan operator 2026-12-08: *"batalkan konsep floating untuk
sidebar"*). Aturan sidebar di `components.css` dan `layout-v2.css` tetap dihapus —
dua pemilik pernah membuat perilaku sidebar mati diam-diam karena cascade saling
menimpa.

Mekanisme yang berlaku:

- **Desktop (`>= 993px`) = kapsul tetap 248 px**, `position: fixed` di `left: 14px`,
  `top: 14px`, tinggi `100dvh - 28px`, radius 28, glass alpha 0.86. Label navigasi
  **selalu tampil**; tidak ada rail, tidak ada hover-expand, tidak ada `width`
  transition pada sidebar.
- **Konten digeser tetap `--nb-sidebar-w: 276px`** (14 gap + 248 lebar + 14 gap).
  Tidak ada `body.sidebar-pinned` dan tidak ada `localStorage` preferensi sidebar:
  satu-satunya keadaan sidebar di desktop adalah "terbuka".
- **Mobile (`<= 992px`) = drawer + tirai.** `body.sidebar-open` memunculkan sidebar
  (`translateX(0)`, `--nb-sidebar-w: 0`) dan `body.sidebar-open::after` menjadi scrim
  `rgba(15,23,42,.42)` + blur 3 px. Klik di luar menutup; handler-nya **hanya** di
  `app.js` (delegasi klik global) — jangan menambah handler kedua.
- **Tombol topbar `data-aksi="sidebar"` hanya bermakna di mobile**; di desktop ia
  men-toggle `sidebar-open` yang tidak berefek visual (sidebar memang selalu terbuka).
  Jangan menghidupkan kembali logika pin tanpa memperbarui bagian ini.
- **Kaki sidebar `position: sticky` + latar `--nb-float-foot-bg` (0.96).** Pada
  viewport pendek (mis. 700 px) daftar nav boleh di-scroll, tetapi Cetak / Ganti
  Peran / Tema harus selalu terlihat. Menghapus `sticky` atau latarnya membuat tombol
  tertutup isi gulir.
- **Offset dihitung, bukan ditebak:** mengubah `--nb-float-gap` atau `--nb-float-w`
  **wajib** disertai penyesuaian `--nb-sidebar-w` (kini tunggal: **276px** = 14 + 248 + 14),
  kalau tidak konten bertumpuk atau menyisakan celah. Penurunan lebar dari 264 → 248 px
  hanya boleh dilakukan bila diukur bahwa **tidak satu pun** label nav terpotong
  (`scrollWidth <= clientWidth`); pada 248 px hasil ukur menunjukkan 18/18 label utuh.
- **`backdrop-filter` dipakai di lapisan ini** (kaca alpha 0.86). Kontras **wajib**
  diukur dengan komposit alpha seluruh ancestor, ambang tetap >= 4.5:1.
- **Topbar tetap mengambang** (radius 20, glass, sticky `top: 24px`) agar bahasa visual
  konsisten, dan tetap `display: none` saat `@media print`.
- **`prefers-reduced-motion` mematikan seluruh transisi/animasi lapisan ini** (termasuk
  scrim drawer), bukan sekadar mempercepatnya.
- **Halaman cetak tidak boleh terkena lapisan ini**: `@media print` menyembunyikan
  sidebar dan topbar serta mengembalikan `margin/padding` `.nb-main` ke 0.

Kontrak JS (`frontend/assets/js/app.js`) yang mengikat lapisan ini: atribut `data-aksi`
(`tema`/`cetak`/`sidebar`) plus `data-batas`, `data-cari`, `data-bilik-toggle`,
`data-tab-unit`, `data-filter-tipe`, `data-jaminan-jenis`, `data-jaminan-field`,
`data-tambah-durasi`, `data-sheet-buka`/`data-sheet-tutup`, `data-tab-booking`,
`data-toast`/`data-toast-tutup`. Kelas CSS **bukan** kontrak JS.

#### Rasio panel laporan & kerapatan rincian (A8, A5, M5)

Tiga aturan tata letak yang ditetapkan lewat pengukuran browser, bukan perkiraan:

- **`body .nb-dash-grid--laporan` = `minmax(0, 440fr) : minmax(0, 832fr)`.** Panel
  *Rekap Omzet per Unit Konsol* **wajib lebih lebar** daripada *Rekap Omzet per Tipe
  Bilik*, karena panel kanan memuat 6 kolom (ID Unit, Nama Konsol, Bilik, Tipe,
  Total Jam, Total Omzet) sementara panel kiri hanya 4 kolom angka. Diukur pada
  viewport 1440 px: **370 px vs 699 px** (rasio 1 : 1,89). Jangan menyamakan keduanya
  atau memakai `1fr 1fr`; itu membuat kolom "Nama Konsol" membungkus ke dua baris.
- **`.nb-rincian` di panel Detail Transaksi (A5) dan kartu identitas profil (M5)**
  memakai `grid-template-columns: max-content minmax(0, 1fr)` dengan
  `column-gap: 14px` / `row-gap: 7px`, bukan tangga default `minmax(150px,220px)` +
  `gap 8px 20px`. Kolom label `max-content` membuat label menempel pada isinya
  sendiri, jadi jarak label→nilai tidak lagi melebar mengikuti kolom 220 px.
  Diukur: jarak `dt`→`dd` = **14 px** pada kedua halaman (sebelumnya 20 px + sisa
  kolom). Nilai 14 px dipilih agar tidak menempel; jangan menurunkannya di bawah 12 px.
- **Label rincian tidak boleh dipatahkan** (`white-space: nowrap` pada `dt` di kedua
  konteks itu). Bila label baru lebih panjang dari `max-content` yang muat, perlebar
  panelnya — jangan mengembalikan `wrap` atau memperkecil font.

#### Gate kualitas frontend (ESLint + Stylelint)

`frontend/package.json` menyediakan `npm run lint:js`, `npm run lint:css`, `npm run lint`
(keduanya), dan `npm run verify` (`lint` + `build`). Aturan yang diaktifkan sengaja dipilih
untuk menangkap **bug nyata** (`no-undef`, `no-unused-vars`, `eqeqeq`, `no-var`,
`prefer-const`, properti CSS tak dikenal, unit tak dikenal) — aturan kosmetik dimatikan
dengan alasan tertulis di `eslint.config.js` / `stylelint.config.js`. Perubahan pada
`frontend/` **wajib** lulus `npm run verify` sebelum commit.

#### Sistem kontrol kanonik (`frontend/src/styles/controls.css`)

Audit terukur (550+ tombol dan 388+ ikon di 30 kombinasi halaman x viewport) menemukan
`.nb-btn` punya **dua pemilik** — 16 rule di `components.css` dan 14 rule di
`layout-v2.css` — sehingga hasil render campur: tinggi 32/34/40/44 px, radius
8/9/10/12/14, padding `0 12`/`0 16`/`0 20`, ikon 16/18/36, stroke 1.0/1.6/1.7/1.8.
Seluruh aturan kontrol dicabut dari kedua berkas itu; **`controls.css` adalah pemilik
tunggal**.

Aturan yang mengikat:

- **Tangga ukuran tetap, tanpa nilai di luar daftar.** Tinggi `sm 32 / md 40 / lg 44`;
  radius `sm 8 / md 10 / lg 12`; padding horizontal `sm 12 / md 16 / lg 20`; font
  `sm 0.78rem / md 0.85rem / lg 0.9rem`. Semua lewat token `--nb-ctl-*` di
  `tokens.css`. Jangan menulis angka px langsung di aturan kontrol.
- **Satu stroke untuk seluruh UI: `1.7` pada viewBox `24`.** Tangga ikon: `14` tombol
  sm/chip, `16` tombol md, `18` nav + `.nb-icon-btn` + kartu peran, `20` tab mobile +
  KPI, `30` ilustrasi state error. Ikon di luar daftar ini = regresi.
- **Jarak ikon -> label hanya dua nilai:** `8px` untuk tombol/kartu peran, `12px` untuk
  nav, `6px` untuk chip/segmented/toggle. Satu selector **tidak boleh** muncul di dua
  grup `gap` berbeda — dulu itu terjadi dan pemenangnya ditentukan urutan berkas.
- **Baris aksi memakai `flex-direction: row-reverse` + `justify-content: flex-start`.**
  DOM tetap "aksi utama dulu" (urutan baca/fokus alami), tetapi aksi utama tampil
  **paling kanan**. Memakai `row` + `flex-end` menaruh aksi utama di kiri — cacat ini
  pernah lolos dan terukur oleh audit penempatan.
- **Varian alias dipertahankan** (`.nb-btn--aksi` = alias `sm`) supaya markup lama tetap
  sah, tetapi nilainya **wajib** merujuk token yang sama, bukan angka baru.
- **`.nb-btn--lg` wajib dipakai eksplisit** untuk tombol besar (mis. Btn/Masuk). Jangan
  membuat kelas modul (`.nb-masuk__masuk`) menetapkan tinggi sendiri — dulu kelas itu
  menetapkan 48 px di satu berkas dan 44 px di berkas lain.
- **Verifikasi wajib terukur, bukan visual:** sebelum commit, ukur `getComputedStyle`
  untuk `height`, `border-radius`, `padding`, `font-size`, ukuran `svg`, dan `stroke-width`
  pada halaman yang berubah di **dua** viewport (1440 dan 390). Target: nol varian dengan
  lebih dari satu geometri.

### 4.4 Bahasa dan Gaya Komunikasi

- **Semua** dokumentasi, komentar kode, pesan UI, nama menu, dan pesan commit memakai **Bahasa Indonesia**.
- Nama variabel, method, class, tabel, kolom, dan path URL memakai bahasa Inggris.
- Copywriting UI: kata kerja aktif, konsisten ("Simpan perubahan", bukan "Submit").

---

## 5. Alur Kerja

### 5.1 Menyiapkan environment

```bash
# Backend (butuh JDK 25 dan Maven 3.9+; ./mvnw TIDAK dipakai — wrapper rusak)
cd backend
mvn -B -DskipTests package

# Frontend (butuh Node 20+, ideal 22 seperti CI, dan npm)
cd frontend
npm ci                 # memakai package-lock.json, bukan npm install
npm run build          # Sass → Tailwind → sinkron ke backend static
```

Daftar komponen + versi terukur ada di [`README.md` §2](README.md) (README ada di root repo).

### 5.2 Menjalankan aplikasi

```bash
# 1) Siapkan database (sekali saja, akan MENGHAPUS database lama)
mysql -u root < database/01-schema.sql
mysql -u root < database/02-seed.sql

# 2) Jalankan (pakai Maven lokal; ./mvnw rusak di repo ini)
cd backend
mvn -B -pl app -am spring-boot:run
# atau: java -jar app/target/rentgame-app-0.0.1-SNAPSHOT.jar
```

Aplikasi: <http://localhost:8080>

### 5.3 Siklus perubahan gaya (CSS)

```bash
cd frontend
npm run build     # WAJIB setelah mengubah apa pun di src/styles/ atau assets/
```

`npm run build` melakukan: `bootstrap.scss` → `bs-custom.css` → Tailwind (`main.css`)
→ `scripts/sync.mjs` menyalin `app.css`, font, `app.js`, Bootstrap JS ke
`backend/app/src/main/resources/static/assets/`.

### 5.4 Format pesan commit

Conventional Commits, **deskripsi Bahasa Indonesia**:

```
<tipe>(<cakupan>): <deskripsi singkat>

<penjelasan opsional: alasan perubahan, bukan sekadar daftar file>
```

Tipe: `feat`, `fix`, `refactor`, `docs`, `style`, `test`, `build`, `chore`.
Cakupan: `core`, `app`, `frontend`, `database`, `docs`.

Contoh:

```
feat(app): tambah halaman Jaminan Sewa dengan panel menunggu jaminan
fix(core): hitung batas kembali efektif dari total durasi perpanjangan
docs: perbarui CONTRIBUTING dengan aturan layer CSS
```

### 5.5 Definition of Done

Perubahan dianggap selesai hanya jika **semua** terpenuhi:

1. `cd backend && mvn -B -q -DskipTests package` → BUILD SUCCESS (`./mvnw` tidak dipakai).
2. `cd frontend && npm run build` → sukses tanpa error (warning `@charset` dari Bootstrap diabaikan).
3. Aplikasi dijalankan dan halaman terkait dibuka → HTTP 200 dan data tampil benar.
4. Tidak ada hex langsung di template; tidak ada perubahan manual di `static/assets/`.
5. `CONTRIBUTING.md` diperbarui bila aturan/struktur/alur berubah.
6. Commit mengikuti format di 5.4.
7. Untuk perubahan yang menyentuh alur tulis (CRUD), buktikan dengan **POST nyata**
   (`curl -X POST`) lalu periksa barisnya langsung di MySQL — bukan hanya halaman GET 200.
8. Untuk penjaga `ON DELETE RESTRICT`, uji dua arah: data yang masih dipakai **ditolak**,
   data yang lepas **berhasil dihapus.

### 5.6 Kontrak rute (jangan diubah tanpa memperbarui tabel ini)

| Method | Rute | Guna |
|---|---|---|
| GET | `/` | Dashboard operasional |
| GET | `/members?q=` | Daftar member + pencarian ID/nama + indikator Aktif/Terdaftar |
| GET | `/members/baru` | Form tambah member |
| POST | `/members` | Simpan member baru |
| GET | `/members/{id}/ubah` | Form ubah member |
| POST | `/members/{id}` | Simpan perubahan member |
| GET | `/members/{id}/hapus` | Konfirmasi hapus member |
| POST | `/members/{id}/hapus` | Hapus member |
| GET/POST | `/units`, `/units/baru`, `/units/{id}`, `/units/{id}/ubah`, `/units/{id}/hapus` | Idem untuk Unit Konsol |
| GET | `/games?idGame=&idUnit=&judul=&genre=&rating=` | Katalog Game + 5 filter (bukan sort) |
| GET/POST | `/games/baru`, `/games/{id}`, `/games/{id}/ubah`, `/games/{id}/hapus` | Form & hapus Katalog Game |
| GET | `/bookings?status=&pilih=` | Booking & Sesi + filter status + Detail Transaksi (`pilih`) |
| GET | `/bookings/baru` | Form buat booking |
| POST | `/bookings` | Simpan booking baru (status Menunggu) |
| POST | `/bookings/{id}/serah` | Serah unit / check-in (Menunggu → Berjalan) |
| GET | `/bookings/{id}/terima` | Form terima kembali (check-out) |
| POST | `/bookings/{id}/terima` | Selesaikan check-out (Berjalan → Selesai) |
| POST | `/bookings/{id}/batal` | Batalkan booking berstatus Menunggu |
| GET | `/jaminan` | Jaminan Sewa (daftar + form + panel menunggu) |
| POST | `/jaminan` | Catat jaminan baru (khusus Bawa Pulang) |
| POST | `/jaminan/{id}/kembalikan` | Tandai jaminan Dikembalikan |
| POST | `/jaminan/{id}/sita` | Tandai jaminan Disita/Hangus |
| GET | `/extend` | Perpanjangan (riwayat + form) |
| POST | `/extend` | Catat perpanjangan; `idPerpanjangan` dibuat sistem (`EXT-########`), bukan diketik |
| GET | `/reports/revenue?periode=` | Laporan Pendapatan & Denda + periode `hari|bulan|tahun|semua` + Estimasi Bersih |
| GET | `/reports/inventory` | Laporan Inventaris & Game |
| GET | `/member` | Portal Member M0 - Pilih Peran / Masuk (pilih member terdaftar, **tanpa kredensial**) |
| POST | `/member/masuk` | Simpan `idMember` pilihan pada sesi web (tidak ada kata sandi/HP/OTP) |
| POST | `/member/keluar` | Hapus id_member dari sesi (Ganti Peran) |
| GET | `/member/beranda` | M1 Beranda member (sesi aktif, unit tersedia, 3 booking terakhir) |
| GET | `/member/katalog` | M2 Katalog unit + game (read-only) |
| GET | `/member/ajukan` | M3 Form ajukan booking (ID booking dibuat otomatis) |
| POST | `/member/ajukan` | Kirim permintaan booking (status Menunggu) |
| GET | `/member/booking?pilih=` | M4 Booking Saya + drawer detail read-only |
| POST | `/member/booking/{id}/batal` | Batalkan booking milik sendiri berstatus Menunggu |
| GET/POST | `/member/profil` | M5 Profil: tampilkan + simpan perubahan data member |

| GET | `/masuk` | Halaman entry "Pilih Peran" (Admin/Kasir → `/`, Member → `/member`) |
| GET | `/reports/revenue/cetak?periode=` | Versi cetak A4 Laporan Pendapatan (tanpa chrome; periode sama dengan layar) |
| GET | `/reports/inventory/cetak` | Versi cetak A4 Laporan Inventaris (tanpa chrome) |

Aturan yang mengikat rute tulis:

- **ID di URL adalah otoritas**, bukan nilai tersembunyi di form. `POST /members/{id}`
  memaksa `idMember = {id}` sehingga ID tidak bisa dibelokkan lewat body.
- **Hapus memakai POST**, bukan GET: `GET .../hapus` hanya menampilkan konfirmasi.
- Kegagalan aturan bisnis dikembalikan sebagai **pesan validasi form** (`BindingResult`)
  untuk simpan, dan **flash `gagal`** untuk hapus — tidak pernah stack trace 500.
- Semua pesan berbahasa Indonesia dan siap tampil apa adanya.
- **Rute `/member/**` bukan autentikasi, dan sejak v3 tidak meminta kredensial apa pun.**
  M0 menampilkan dropdown member terdaftar; pengguna memilih dirinya sendiri lalu sesi web
  menyimpan `id_member`. Tidak ada kata sandi, OTP, pencocokan nomor HP, atau pembuatan akun.
  Otorisasi tetap dicek di controller (booking yang dibatalkan harus milik member pada sesi).
  Menambah login sungguhan tetap **di luar cakupan** (§7).
- **ID turunan tidak diketik pengguna.** `id_perpanjangan` dibuat service (`EXT-########`
  dari ID terbesar di database) dan dirender read-only; `id_booking` pada portal Member juga
  otomatis. Kasir hanya memilih booking yang sedang berjalan.
- **Member tidak boleh mengubah nilai turunan.** Seluruh `total_tagihan`, `jadwal_selesai`,
  `batas_kembali_efektif`, dan `total_perpanjangan` dirender read-only dari `Perhitungan`.
  Pencatatan jaminan & perpanjangan tetap wewenang kasir.

Aturan khusus alur Bawa Pulang (mencerminkan trigger MySQL, jangan dilonggarkan):

- **Urutan operasi wajib:** simpan & `flush()` jaminan **lebih dulu**, baru ubah
  `status_booking`. Membalik urutan membuat `trg_booking_before_update` menolak.
- **Serah unit** menolak booking Bawa Pulang yang belum punya jaminan `Ditahan`.
- **Terima kembali** wajib menyelesaikan seluruh jaminan `Ditahan` (Kembalikan atau
  Sita) dalam transaksi yang sama, dan wajib mengisi `metode_bayar`.
- `status_unit` mengikuti aturan 0.3.4: serah → `Dipakai`, terima kembali → `Tersedia`.
- `metode_bayar` pada `tb_booking` tetap NULL sampai check-out (penyesuaian P3).
- **Booking baru hanya untuk unit `Tersedia`.** Unit `Maintenance` dan unit yang sedang
  `Dipakai` sesi lain ditolak dengan pesan validasi (mencerminkan frame
  `Admin/Booking/State-Konflik`), bukan error 500 dan bukan diam-diam lolos.
- **Dropdown unit di form (Admin `/bookings/baru` maupun Member `/member/ajukan`) hanya
  boleh menawarkan unit `Tersedia`.** Server tetap menjadi penjaga terakhir; menonaktifkan
  opsi di template saja tidak cukup bila aturan service dilonggarkan.

---

### 5.7 Pengujian Otomatis dan CI

Dua lapis verifikasi, keduanya wajib lulus sebelum pekerjaan dianggap selesai.

### Uji unit & slice (JUnit 5 + MockMvc)

| Modul | Cakupan | Jumlah |
|---|---|---|
| `core` | `Format`, `Konstanta`, `Perhitungan` (murni, tanpa Spring) | 19 test |
| `app` | 10 controller lewat `MockMvcBuilders.standaloneSetup` + Mockito | 55 test |

Aturan yang mengikat:

- **Test `app` tidak menyentuh database.** Semua service di-mock; tidak ada `@SpringBootTest`
  yang menyalakan DataSource. Test yang butuh DB nyata **harus** memakai service container
  (Testcontainers) dan tidak boleh dijalankan di job CI saat ini.
- **`MockMvcBuilders.standaloneSetup(...)` wajib dipasangi `setViewResolvers()`.** Tanpa
  resolver, view name seperti `revenue` dianggap URL dan Spring melempar
  `Circular view path [revenue]`. Jangan menghapus baris itu saat menulis test baru.
- **Validator dipasang eksplisit** (`LocalValidatorFactoryBean` + `afterPropertiesSet()`)
  pada controller yang memakai `@Valid`, supaya anotasi pada DTO benar-benar dijalankan.
- **Assertion mengikuti perilaku nyata controller.** Contoh: penolakan aturan bisnis memakai
  `hasil.reject("global", pesan)` → periksa `model().attributeHasErrors("form")`, **bukan**
  `attributeHasFieldErrors("form", "idJaminan")`.
- Perintah: `mvn -B -pl app -am test` dari `backend/`. Flag `-am` **wajib** — tanpa itu modul
  `core` tidak ikut dibangun dan kompilasi gagal.

### Pipeline CI (`.github/workflows/ci.yml`)

Dua job paralel, keduanya di `ubuntu-latest`:

| Job | Perintah | Cakupan |
|---|---|---|
| `backend` | `mvn -B --no-transfer-progress verify` | kompilasi + 62 test JUnit |
| `frontend` | `npm ci` → `npm run verify` | ESLint + Stylelint + build aset |

Aturan yang mengikat:

- **CI memakai Maven dari `setup-java`, bukan `./mvnw`.** Wrapper di repo ini rusak (tidak
  bisa mengunduh distribusi 3.10.2); memperbaikinya terpisah dari pipeline.
- **`npm ci` (bukan `npm install`)** supaya `package-lock.json` adalah sumber kebenaran versi.
- **Artefak hasil build tidak di-commit ulang oleh CI** — job hanya membuktikan
  `npm run build` selesai tanpa error.
- Trigger: push ke `main` dan `feat/**`, pull request ke `main`.

---

## 6. Bagian Khusus untuk AI Agent

Baca bagian ini sebelum mengubah apa pun.

1. **Baca dulu, tulis kemudian.** Mulai dari `docs/INDEX.md` (peta baca + perkiraan
   token) dan `docs/STATE-OF-BUILD.md` (kondisi terverifikasi). Sebelum mengubah file,
   baca isinya. Jangan menebak nama method, nama kolom, atau id elemen.
2. **Jangan menambah library baru** tanpa persetujuan. Stack sudah dikunci:
   Spring Boot 4.2.0, Bootstrap 5.3.9 (Sass), Tailwind 4.3.5, MySQL 9.4.
3. **Jangan mengubah `ddl-auto`.** Skema dikelola `database/*.sql`.
4. **Jangan menyunting `backend/app/src/main/resources/static/**`.** Sumber ada di
   `frontend/`; jalankan `npm run build`.
5. **Jangan membuat angka statis di template.** Semua angka berasal dari service yang
   membaca database. Jika data belum ada di seed, tulis di `docs/SEED-NOTES.md` sebagai
   terbuka — jangan dikarang.
6. **Jangan menambah entitas/tabel.** Enam tabel kanonik bersifat final.
7. **Setelah mengubah aturan, struktur, atau alur:** perbarui `CONTRIBUTING.md` pada
   perubahan yang sama. Ini gate, bukan kesopanan.
8. **Verifikasi dengan bukti nyata** (output build, status HTTP, isi HTML/DB), bukan
   asumsi. Laporkan blocker apa adanya.
9. **Bahasa Indonesia** untuk seluruh dokumentasi dan komentar yang ditulis.
10. **Dokumentasi ikut berubah bersama kode.** Jika perilaku, rute, token, skema, atau
    angka data berubah, perbarui `docs/STATE-OF-BUILD.md` / `docs/ROUTES-AND-UI.md`
    pada commit yang sama. Angka di dokumen **wajib** bisa direproduksi dengan perintah
    di §9 dokumen tersebut; bila berbeda, perintah yang menang.
11. **Jangan percaya angka dokumen tanpa ukur ulang.** Tiga klaim pernah usang
    (rute cetak, jumlah test, rekap VIP). Ukur dulu, baru tulis.

---

## 7. Batasan Cakupan (Out of Scope)

Hal berikut **tidak boleh** dibuat walau terasa berguna:

- Login/autentikasi sungguhan, role-based access control, kata sandi/OTP. (Portal Member
  M0 pada §5.6 **bukan** autentikasi: hanya pencocokan `id_member` + `no_hp`, sesuai desain.)
- Payment gateway, notifikasi WhatsApp/email/OTP.
- Pengantaran unit, kurir, GPS/pelacakan.
- Unggah foto KTP / foto kondisi unit, tanda tangan digital.
- Denda kerusakan terpisah atau potongan deposit parsial (kerusakan ditangani lewat
  `status_jaminan = 'Disita/Hangus'`).
- Tarif harian terpisah untuk Bawa Pulang.
- Input manual untuk nilai turunan.

Jika ada kebutuhan yang tidak tercantum di ERD v2 maupun Sub-PRD: **laporkan dulu**,
jangan dibuat.

---

## 8. Riwayat Perubahan Dokumen

| Tanggal | Perubahan |
|---|---|
| 2026-12-06 | Dokumen dibuat: struktur modular `core`+`app`, skema kanonik, 3 penyesuaian P1–P3, kontrak urutan `@layer`, alur build/jalan, aturan wajib pembaruan |
| 2026-12-06 | Tambah CRUD data master (Member/Unit/Game): paket `dto/`, fragmen `flash`, halaman `*-form` + `hapus`, kontrak rute §5.6, butir DoD 7–8 (uji POST + penjaga hapus) |
| 2026-12-06 | Tambah CRUD transaksi (booking → serah → terima kembali, jaminan, perpanjangan), lapisan animasi `animasi.css` 1:1 `prompt_animasi_figcraft`, toast menggantikan alert, kontrak rute transaksi + aturan urutan operasi Bawa Pulang |
| 2026-12-06 | Tambah Portal Member M0-M5 (`PortalMemberController`, `PortalMemberService`, `FormMasuk`, fragmen `sidebar-member`, 6 template `member-*`): geometri 1:1 `Member/*/Desktop` (M0 560x683, topbar 68, konten mulai y=124), `body.nb-portal-member`, blok CSS `PORTAL MEMBER` (62 kelas), ID booking otomatis, kontrak rute `/member/**`, dan penegasan bahwa portal ini bukan autentikasi |
| 2026-12-07 | Tambah halaman entry `/masuk` (`MasukController`, memakai ulang `Card/PilihPeran` 560x683), aksi sidebar `Action/Cetak` + `Action/GantiPeran`, tampilan `Admin/Unit/Grid-Bilik` (`data-bilik-view`, `.nb-booth*`, ViewToggle + filter tipe), halaman cetak A4 `/reports/{revenue,inventory}/cetak` (Letterhead 88, SummaryBox 123 / SummaryStrip 64, PrintFooter 87, Sign 70), state error `.nb-errorstate`, aturan booking hanya untuk unit `Tersedia`, serta kontrak rute & kelas CSS terkait 
| 2026-12-07 | Tambah lapisan mobile Portal Member (Bottom Bar 342x68 r36 + ScrollEdgeFade 128 + Bottom Sheet 390x600 r32 dengan Spring 350 ms), perbaiki bug sheet tertutup yang menelan klik (`pointer-events: none` + `visibility: hidden`), pisahkan tombol Rincian desktop/mobile, dan hidupkan handler JS toggle jaminan + chip +12/+24 jam |
| 2026-12-07 | Samakan aturan unit `Tersedia` pada dropdown form (Admin & Member) dan filter status Grid Bilik (`data-tab-unit`); perbaiki handler JS yang membaca atribut berbeda dari template |
| 2026-12-07 | **Perombakan tampilan v2**: `figma.figcraft` turun status menjadi acuan rasa visual (bukan target 1:1). Tambah `layout-v2.css` (sidebar tetap 264 px + rail 76 px, topbar sticky, panel/kartu bersistem, tabel sticky-header), token permukaan & kontras baru, badge tinta/latar solid, dan audit kontras 0 pelanggaran AA di semua halaman termasuk mode gelap |
| 2026-12-07 | **Sistem kontrol kanonik** (`controls.css`): aturan `.nb-btn`/`.nb-pill-group`/`.nb-viewtoggle`/`.nb-seg`/`.nb-icon-btn`/baris aksi dicabut dari `components.css` + `layout-v2.css` (dua pemilik -> satu pemilik), token `--nb-ctl-*`, tangga ikon 14/16/18/20/30 dengan satu stroke 1.7, baris aksi `row-reverse` (aksi utama di kanan), dan normalisasi urutan DOM 2 template Member |
| 2026-12-07 | **Sidebar melayang ber-hover**: default rail 72 px, hover/fokus melebarkan kapsul ke 248 px melayang (Spring 320 ms) tanpa reflow konten; tombol topbar menjadi *pin* (`body.sidebar-pinned` → konten 264 px, `localStorage`). Kepemilikan aturan sidebar disatukan ke `sidebar-floating.css` (aturan sidebar di `components.css`/`layout-v2.css` dihapus), `app.js` ditulis ulang ES2015+, dan gate kualitas baru ESLint + Stylelint (`npm run verify`) |
| 2026-12-07 | **Pengujian otomatis + CI**: 9 test MockMvc untuk seluruh controller `app` (43 test, `standaloneSetup` + `LocalValidatorFactoryBean`, tanpa database) melengkapi 19 test `core`; `.github/workflows/ci.yml` menjalankan `mvn verify` dan `npm run verify` pada push `main`/`feat/**` dan pull request. Seksi 5.7 mencatat aturan `-am`, `setViewResolvers`, dan assertion `global` error |
| 2026-12-08 | **Dokumentasi untuk AI agent**: tambah `README.md` dan 4 dokumen baru (`docs/INDEX.md` peta baca + perkiraan token, `docs/CODEBASE-MAP.md` peta berkas/peran, `docs/ROUTES-AND-UI.md` kontrak rute+model+`data-*`+fakta UI terukur, `docs/STATE-OF-BUILD.md` snapshot angka terverifikasi). Koreksi klaim usang: RUNBOOK (9→14 rute, 19→62 test, rute cetak terpisah), SCHEMA-NOTES (path `core/support/Perhitungan.java`), SEED-NOTES (rekap VIP `135.000`→`160.000`), ARCHITECTURE (tabel lapisan tampilan v2), DESIGN-TOKENS (+token permukaan/badge/skala kontrol) |
| 2026-12-08 | **Revisi UI v3 (11 permintaan operator)**: (1) dashboard "Sesi Berjalan" dapat tombol Lihat Semua Booking; (2) tombol tambah di sudut kanan atas dihapus dari fragmen topbar; (3) Booking & Sesi mendapat panel Detail Transaksi + tombol Check-out & Pembayaran per baris (`?pilih=`); (4) **konsep sidebar melayang dibatalkan** — sidebar statis 264 px, label selalu tampil, konten 312 px, logika rail/hover/pin + `localStorage` dihapus dari CSS & `app.js`; (5) ID Perpanjangan dibuat sistem dan read-only; (6) laporan pendapatan dapat periode (hari/bulan/tahun/semua) + baris KPI Estimasi Bersih (hanya sesi `Selesai`); (7) rekap jadi "Rekap Omzet per Tipe Bilik" (VIP/Reguler) + "Rekap Omzet per Unit Konsol" (ID Unit, Nama Konsol, Bilik, Tipe, Total Jam, Total Omzet); (8) member dapat indikator Aktif (hijau) / Terdaftar (biru) dari query `Berjalan`, subjudul "pelanggan terdaftar" dihapus; (9) chip VIP emas (`--nb-vip-*`, specificity `body .nb-chip--vip`); (10) login Admin & Member tanpa kredensial; (11) filter katalog game (idGame/unit/judul/genre/rating) & pencarian member (ID/nama); (12) halaman cetak A8 ditulis ulang sesuai `Proto/A8 Cetak Pendapatan` (Letterhead, SummaryBox, A. per Tipe, B. per Unit, tanda tangan). Gate: 19 core + 43 app test hijau, ESLint/Stylelint rc=0, 12 rute `200`. |
| 2026-12-08 | **Revisi UI v4 (kerapian tata letak)**: (1) rasio panel laporan diperbaiki lewat kelas baru `nb-dash-grid--laporan` (`440fr : 832fr`) sehingga *Rekap Omzet per Unit Konsol* lebih lebar dari *Rekap Omzet per Tipe Bilik* — diukur 370 px vs 699 px pada viewport 1440; (2) sidebar dipepetkan: `--nb-float-gap` 24 → **14 px**, `--nb-float-w` 264 → **248 px**, `--nb-sidebar-w` 312 → **276 px** sehingga konten utama bertambah 36 px (18/18 label nav tetap utuh, 0 terpotong); (3) `.nb-rincian` pada panel *Detail Transaksi* (A5) dan kartu identitas *Profil* (M5) dirapatkan ke `max-content` + `column-gap: 14px` / `row-gap: 7px` (sebelumnya jarak label→nilai melebar sisa kolom 220 px). Gate: eslint/stylelint rc=0, 43 test app + 19 test core hijau, 13 rute 200, 0 error log |
| 2026-12-08 | **Prasyarat instalasi di README**: tambah §2 `README.md` (227 baris, 11.083 B) berisi tabel komponen wajib + versi terukur dari mesin ini (JDK Temurin 25.0.5.1+2, Maven 3.10.2 lokal di `.tools/`, Node 26.14.0/CI 22, npm 11.21.3, MySQL 9.4.0 Laragon :3306, Git 2.56.1), daftar 7 dependensi frontend dari `package-lock.json`, daftar eksplisit yang TIDAK perlu dipasang (Docker/Testcontainers, Gradle, unduh font CDN), dan §2.4 cek cepat 5 perintah. Sekaligus perbaiki inkonsistensi nyata: script `package.json` `fonts` dihapus (menunjuk `scripts/fetch-fonts.mjs` yang tidak ada, `MODULE_NOT_FOUND`), `./mvnw` di §5.1/§5.2/§5.5 dan pohon struktur diganti `mvn` + catatan wrapper rusak, `npm install` -> `npm ci` |
| 2026-12-08 | **Migrasi skema v5 (database krusial)**: (1) tabel baru `tb_karyawan` (PK `id_karyawan`, `username` UNIQUE, `password_hash` PBKDF2 `pbkdf2$iter$salt$hash`, `role` Admin/Kasir, `status_aktif`) menjadi pemegang kendali akun Admin/Kasir; (2) `tb_booking_sesi` dipecah menjadi induk `tb_booking` + anak `tb_sewa` (Bawa Pulang) dan `tb_main_di_tempat` (Di Tempat) memakai PK bersama `@MapsId`; (3) kolom `jam_mulai` DIHAPUS — `tgl_main` + `jam_mulai` digabung menjadi `waktu_mulai DATETIME`; (4) PK `tb_jaminan_sewa` pindah dari `id_jaminan` ke `nomor_identitas` (Deposit Tunai memakai kuitansi `DEP-YYYYMMDD-NNN`); (5) `jumlah_stik_tambahan`/`biaya_stik_tambahan`/`denda_overtime` pindah ke tabel anak; (6) 6 trigger (`trg_booking_before_insert/update`, `trg_jaminan_before_insert/update`, `trg_sewa_cek_jenis`, `trg_main_cek_jenis`) menjaga jenis sewa dan urutan jaminan; (7) CRUD Karyawan (`/karyawan`) + login staf berkredensial (`/masuk/staf`, sesi `karyawanId`/`karyawanRole`) dengan penjaga "minimal satu Admin aktif" dan penolakan hapus bila sudah tercatat di booking; (8) `BookingTulisService` menulis induk+anak, `Perhitungan` memakai `waktu_mulai`. Gate: 19 test core + 55 test app hijau, 23 rute `200` (kecuali `/member/katalog` 302 karena gate sesi), 0 ERROR di log, uji tulis nyata ke MySQL v5 (induk+anak, jaminan PK baru, check-out denda ke tabel anak, trigger menolak anak yang salah jenis) lalu data uji dibersihkan kembali ke baseline 12/4/8/3/1/3. |
