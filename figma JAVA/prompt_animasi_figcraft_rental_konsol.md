# Prompt Animasi FigCraft — Sistem Rental Konsol Game

## Kapan dipakai
Jalankan **setelah** Prompt Revisi (Tahap 1–5) selesai. Revisi itu mengganti badge dan komponen; kalau animasi dibuat lebih dulu, interaksinya bisa hilang saat komponen diganti.

## Cara pakai
1. Buka file desain yang sama di FigCraft.
2. Salin blok **PROMPT ANIMASI** ke FigCraft. Kirim per tahap (A → E), satu tahap per pesan.
3. Setelah selesai, jalankan prototype (tombol Play) dan uji. Animasi hanya terlihat di mode Present.

---

# PROMPT ANIMASI (salin dari sini)

## 0. PERAN & KONTEKS
Kamu adalah Senior Interaction Designer. File Figma sudah berisi `01 Design System`, `02 Admin`, `03 Member`, `04 Prototype`. Tambahkan **animasi dan interaksi prototype** ke file yang ada. **Jangan mengubah tata letak, warna, atau teks** yang sudah ada, kecuali untuk menambah layer pendukung animasi (disebutkan di bawah). Pertahankan gaya Glassmorphism "Neon Booth" dan sidebar floating glass.

**Kondisi saat ini (hasil audit):** halaman `04 Prototype` sudah punya 107 koneksi, semuanya hanya `ON_CLICK`: 85 Smart Animate (0,32 s, ease-out) dan 22 Dissolve (0,22 s). **Belum ada:** hover, pressed, spring, sidebar expand/collapse, modal yang "muncul", toast, loading, transisi tab, dan interaksi form. Itu yang harus ditambahkan. Koneksi lama jangan dihapus; tingkatkan jika perlu.

## 1. PRINSIP GERAK (dari skill `apple desain` dan `premium UI`)
1. **Respons instan.** Umpan balik muncul saat ditekan (pressed), bukan saat dilepas.
2. **Spring default tanpa pantulan** (damping ratio ≈ 1,0). Pantulan hanya untuk gerak yang berasal dari gestur geser/lempar, jangan untuk tombol atau menu.
3. **Rute masuk = rute keluar.** Panel yang masuk dari kanan keluar ke kanan. Modal muncul dari pemicunya dan menutup ke sana lagi.
4. **Materialize, bukan sekadar fade.** Permukaan kaca muncul dengan scale 0,96 → 1 + opacity 0 → 1 (jangan hanya opacity).
5. **Hemat dan bermakna.** Gerak hanya untuk umpan balik, status, dan orientasi. Tidak ada dekorasi bergerak terus-menerus. Tidak ada efek loop kecuali skeleton loading.
6. **Hanya animasikan** posisi, scale, opacity, dan warna. **Hindari** menganimasikan blur pada permukaan kaca besar (berat dan tidak stabil di prototype).
7. **Abaikan** hal khas landing page dari skill premium UI: preloader, parallax, scroll-pinning, custom cursor, magnetic button. Ini aplikasi operasional, bukan situs promosi.

## TAHAP A — TOKEN GERAK & BOARD DOKUMENTASI
Buat board baru **`DS/07 Motion`** di halaman `01 Design System` (gaya sama dengan board DS lainnya, dengan blob latar dan header). Isinya tabel token berikut, dan **gunakan token ini di semua interaksi**:

| Token | Nilai di Figma | Dipakai untuk |
|---|---|---|
| Motion/Press | Smart Animate, ease-out, 100 ms | Tombol/item ditekan (scale 0,97) |
| Motion/Hover | Smart Animate, ease-out, 150 ms | Hover tombol, baris tabel, kartu |
| Motion/Fade | Dissolve, ease-in-out, 200 ms | Transisi antar-halaman yang tidak berbagi layout, mode reduced-motion |
| Motion/Page | Smart Animate, ease-out, 320 ms | Pindah menu di dalam sidebar yang sama |
| Spring/Default | Custom spring: mass 1, stiffness 300, damping 35 | Sidebar expand/collapse, modal, dropdown, tab (≈ 0,35 s, tanpa pantulan) |
| Spring/Momentum | Custom spring: mass 1, stiffness 300, damping 28 | **Hanya** drawer/bottom sheet yang berasal dari gestur geser |
| Motion/Toast | Smart Animate, ease-out, 300 ms (masuk), 200 ms (keluar) | Toast |
| Motion/Skeleton | Smart Animate, linear, 1200 ms (looping) | Shimmer pada state loading |

Cantumkan di board yang sama: (a) kaidah tampilan Reduced Motion (bagian 6), dan (b) padanan CSS tiap token (bagian 7).

## TAHAP B — INTERAKSI TINGKAT KOMPONEN (varian)
Buat interaksi **di dalam komponen/varian**, supaya berlaku di semua frame yang memakainya.

1. **Button** (Primary, Glass, Danger): `While hovering` → varian Hover (Motion/Hover); `While pressing` → varian Pressed (Motion/Press, scale 0,97). Varian Disabled tanpa interaksi.
2. **Sidebar/Item:** `While hovering` → Hover (putih 12%); `While pressing` → Pressed (scale 0,97); klik → Active (putih 24% + glow cyan, Motion/Hover). Item aktif berpindah dengan Smart Animate.
3. **Sidebar expand/collapse (inti):** pada Sidebar Admin dan Member: `While hovering` pada varian *Collapsed* → varian *Expanded* (Spring/Default); `Mouse leave` → kembali ke *Collapsed* dengan rute dan kurva sama. Saat expand, **sidebar melayang di atas konten** (konten tidak bergeser). Label menu muncul (opacity 0 → 1) setelah lebar mencapai kira-kira 60%, tooltip ikon hilang saat expanded. Terapkan di frame `Admin/Dashboard/Desktop` (collapsed) dan frame Member desktop.
4. **Input/Select/Textarea:** klik → varian Focus (stroke cyan 2px + glow, Motion/Hover). Klik di luar → Default.
5. **Tabs dan Filter pill:** tab aktif berpindah dengan Smart Animate (pill kaca bergeser ke tab tujuan, Spring/Default). Berlaku di `Admin/Booking/List` (Semua/Berjalan/Menunggu/Selesai/Batal) dan tab Member (Aktif/Riwayat).
6. **View toggle Grid ↔ Tabel** (`Admin/Unit/Grid-Bilik` ↔ `Admin/Unit/Tabel`): Smart Animate 320 ms.
7. **Baris tabel:** `While hovering` → baris terang (Motion/Hover), tombol aksi mencerah.
8. **Kartu KPI dan Kartu Bilik (signature):** `While hovering` → naik 4 px + glow status menguat (Motion/Hover). `While pressing` → scale 0,98.
9. **Badge Overtime:** satu kali berdenyut saat layar Dashboard muncul (glow merah 0 → 1 → redup, 600 ms). **Jangan loop**.

## TAHAP C — TRANSISI LAYAR & OVERLAY
1. **Pindah halaman lewat sidebar** (semua frame `Proto/*`): sidebar dan header berbagi nama layer yang sama antar-frame supaya Smart Animate menahannya diam. Hanya area konten yang berganti: konten lama fade-out dan konten baru fade-in + naik 12 px (Motion/Page). Pastikan ini berlaku untuk **semua** item sidebar Admin dan Member.
2. **Pilih Peran (`Proto/00 Pilih Peran`) → Dashboard/Beranda:** kartu login mengecil ke 0,96 dan memudar, dashboard masuk dengan fade 200 ms (Motion/Fade). Tombol "Ganti Peran" menjalankan kebalikannya.
3. **Modal (Buat Booking, Check-Out, Konfirmasi Hapus, Sita Jaminan, semua Modal-Form):**
   - Tambahkan di frame dasar (List) layer penampung tak terlihat bernama sama dengan modal (`Modal/...`) dan `Scrim` dengan opacity 0 dan scale 0,96. Smart Animate ke frame modal akan membuat modal **materialize** (scale 0,96 → 1, opacity 0 → 1) dan scrim muncul 0 → 40% (Spring/Default).
   - **Tutup** (tombol Batal, ikon X, klik scrim) = kebalikan persis (rute dan kurva sama), kembali ke frame dasar.
   - Pada Check-Out: tombol "Selesaikan Check-Out" → kembali ke List + **Toast sukses** (Tahap D).
4. **Dropdown/Select** (id_unit, id_member, metode bayar): buka sebagai overlay di bawah field, muncul dari tepi atas (scale-y 0,96 → 1, opacity 0 → 1, Spring/Default), `transform-origin` di field pemicu. Tutup bila klik di luar.
5. **Drawer Detail Booking (Member Booking Saya):** desktop = masuk dari kanan, keluar ke kanan (Spring/Default). Mobile = bottom sheet naik dari bawah, keluar ke bawah (Spring/Momentum, karena berasal dari gestur geser).
6. **Mobile bottom bar:** item aktif berpindah dengan Smart Animate (Spring/Default); konten berganti dengan Motion/Page.

## TAHAP D — UMPAN BALIK STATUS & FORM
1. **Toast** (Status, Selesai, Peringatan, Error): muncul dari kanan atas (geser 24 px + opacity, Motion/Toast), otomatis hilang dengan `After delay 3000 ms` (keluar ke arah masuk). Wujud nyata: Check-In berhasil, Check-Out selesai, booking terkirim, perubahan disimpan, error jadwal bentrok.
2. **Check-In (Dashboard, tabel Menunggu Hari Ini):** klik Check-In → baris berpindah ke tabel Sesi Berjalan (Smart Animate), badge berubah Menunggu → Berjalan (warna cross-fade 200 ms), kartu KPI Tersedia/Dipakai menyesuaikan angka, lalu Toast "Check-In berhasil".
3. **Kartu Bilik berganti status** (Tersedia → Dipakai → Tersedia): warna glow berganti dengan cross-fade 300 ms.
4. **Jaminan — logika kondisional (PRD):** klik chip jenis `KTP/SIM/Kartu Pelajar/KTM` → `Admin/Jaminan/Variant-Identitas`; klik chip `Deposit Tunai` → `Admin/Jaminan/Variant-Deposit`. Field yang berganti (Nomor Identitas ↔ Nominal Deposit) menggunakan Smart Animate 200 ms (field lama memudar dan mengecil, field baru muncul dari bawah 8 px).
5. **State loading:** pada frame `State-Loading`, skeleton berkilau dengan shimmer (gradien terang bergeser kiri ke kanan, Motion/Skeleton, loop). `After delay 1500 ms` → pindah ke frame konten (Motion/Fade). Ini **satu-satunya loop** yang diperbolehkan.
6. **State error → Muat Ulang:** klik tombol Muat Ulang → State-Loading → frame konten.
7. **Ajukan Booking (Member):** klik kartu unit pilihan cepat → kartu terpilih menyala (Motion/Hover) dan panel Pratinjau Estimasi berganti isi (cross-fade 200 ms). Kirim Permintaan Booking → `Member/AjukanBooking/Konfirmasi` (Smart Animate, centang masuk dengan scale 0,8 → 1).
8. **Gauge Okupansi (Dashboard):** saat layar muncul, busur terisi dari 0% ke 50% selama 600 ms ease-out dan angka persen naik bersamaan. Jika Smart Animate tidak bisa menganimasikan busur dengan baik, gunakan teknik rotasi/mask. Bila tetap tidak memungkinkan, gunakan fade-in + angka langsung tampil, dan laporkan.

## TAHAP E — QA, REDUCED MOTION, HANDOFF
1. **Starting points (flow):** pastikan ada flow yang jelas: `Entry → Admin`, `Entry → Member`, `Admin: Booking (buat → check-in → check-out → toast)`, `Admin: Jaminan (toggle jenis)`, `Admin: Laporan → Cetak`, `Member: Ajukan Booking → Konfirmasi → Booking Saya`.
2. **Uji dan laporkan:** jalankan seluruh flow. Laporkan tautan mati, loop tak sengaja, interaksi yang tidak bisa diwujudkan di Figma, beserta solusi cadangannya (tabel: interaksi → status OK/diganti/ditunda).
3. **Reduced Motion (catatan dan spesifikasi):** Figma tidak bisa mendeteksi preferensi sistem. Dokumentasikan di `DS/07 Motion`: untuk `prefers-reduced-motion`, semua slide dan spring diganti **Dissolve 200 ms tanpa transform**; pulsa dan shimmer dimatikan (diganti blok statis); untuk `prefers-reduced-transparency`, pakai Variable Mode "Reduced Transparency" yang sudah ada. Buat satu **flow cadangan** "Reduced Motion" yang memakai hanya Dissolve 200 ms untuk alur utama Admin dan Member.
4. **Handoff CSS (anotasi di `DS/07 Motion`):** karena implementasi akhir adalah Thymeleaf + Bootstrap 5 + CSS, sertakan padanan token, misalnya:

| Token | CSS |
|---|---|
| Motion/Press | `transition: transform 100ms ease-out` + `:active { transform: scale(.97) }` |
| Motion/Hover | `transition: background-color, box-shadow, transform 150ms ease-out` |
| Spring/Default | `transition-duration: 350ms; transition-timing-function: cubic-bezier(.22, 1, .36, 1)` (pendekatan spring tanpa pantulan) |
| Modal masuk | dari `opacity:0; transform:scale(.96)` ke `opacity:1; transform:scale(1)` |
| Skeleton | `@keyframes shimmer` 1200 ms linear infinite |
| Reduced motion | `@media (prefers-reduced-motion: reduce) { * { transition-duration: 1ms; animation: none } }` |
| Reduced transparency | `@media (prefers-reduced-transparency: reduce) { .glass { backdrop-filter: none; background: rgba(255,255,255,.92) } }` |

## 8. ATURAN KERAS
- Jangan menambah fitur atau layar di luar PRD (tanpa login, payment gateway, voucher, F&B, IoT, input manual `total_tagihan`/`jadwal_selesai`).
- Tidak ada animasi bergerak terus-menerus selain shimmer skeleton.
- Semua durasi dan kurva berasal dari token Tahap A. Tidak ada nilai acak.
- Teks, warna, dan tata letak yang sudah ada tidak berubah.
- Jika ada interaksi yang tidak bisa dibuat di Figma, **laporkan dan jangan memalsukannya**.

## CHECKLIST AKHIR (jawab satu per satu)
- [ ] Board `DS/07 Motion` ada, dengan 8 token, aturan reduced-motion, dan tabel CSS
- [ ] Tombol, item sidebar, input, tab, baris tabel, dan kartu punya hover/pressed/focus
- [ ] Sidebar expand/collapse saat hover memakai Spring/Default, melayang di atas konten
- [ ] Semua modal "muncul" (scale + opacity + scrim) dan menutup lewat rute yang sama
- [ ] Dropdown, drawer, dan bottom sheet punya animasi masuk dan keluar simetris
- [ ] Toast muncul dan hilang otomatis; Check-In/Check-Out memicu perubahan status dan toast
- [ ] Toggle jenis jaminan (Identitas ↔ Deposit) beranimasi
- [ ] State loading punya shimmer dan berpindah ke konten
- [ ] Semua item sidebar di semua frame Prototype tersambung (A1–A9, M0–M5)
- [ ] Flow Reduced Motion tersedia
- [ ] Tabel hasil uji (tautan mati, interaksi yang diganti) dilaporkan

Mulai dari **Tahap A**. Sebelum mengubah apa pun, ringkas dalam 5 baris apa yang akan kamu kerjakan di tahap itu, lalu kerjakan.

# AKHIR PROMPT ANIMASI
