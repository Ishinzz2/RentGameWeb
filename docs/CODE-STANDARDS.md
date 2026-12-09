# CODE-STANDARDS — Standar Penulisan Kode

Bagian ini dipindahkan dari `CONTRIBUTING.md` §4. Wajib dibaca sebelum mengubah Java,
Thymeleaf, atau CSS.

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
