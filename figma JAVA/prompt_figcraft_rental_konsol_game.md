# Prompt FigCraft — Sistem Rental Konsol Game (Admin + Member)

## Cara pakai
1. Upload ke FigCraft (jika bisa): `ERD_Rental_Konsol_Game.drawio.png`, `template desain.jpeg`, dan kelima file SKILL.md.
2. Salin seluruh blok **MASTER PROMPT** di bawah ke FigCraft.
3. Jika FigCraft tidak bisa membaca file upload, tidak masalah: isi semua file dan aturan skill sudah dirangkum di dalam prompt.
4. Minta FigCraft membangun **per bagian** (Fase 1 → 5). Jangan semuanya sekaligus.

---

# MASTER PROMPT (salin dari sini)

## 0. PERAN
Kamu adalah Senior Product Designer + UI Designer. Rancang UI lengkap **Sistem Informasi Rental Konsol Game** di Figma dengan gaya **Glassmorphism** dan **sidebar floating glass**. Sistem punya dua peran: **Admin (kasir/operator)** dan **Member (pelanggan)**. Baca seluruh konteks di bawah sebelum mulai mendesain, lalu ikuti urutan Fase di bagian 10.

## 1. RINGKASAN FILE PROJECT (pelajari dulu)

### 1.1 ERD (`ERD_Rental_Konsol_Game.drawio.png`)
Notasi Crow's Foot, 6 tabel. Biru = master, oranye = transaksi. Semua relasi 1 : 0..N, FK `ON UPDATE CASCADE`, `ON DELETE RESTRICT`.

**Master**
- `tb_member`: id_member VARCHAR(10) PK, nama_lengkap VARCHAR(100), no_hp VARCHAR(15) UNIQUE, email VARCHAR(100) UNIQUE nullable, alamat TEXT nullable, tgl_daftar DATE.
- `tb_unit_konsol`: id_unit VARCHAR(10) PK, nama_konsol VARCHAR(50), nomor_bilik VARCHAR(20), tipe_bilik ENUM(Reguler, VIP), tarif_per_jam INT >0, jumlah_stik_bawaan INT >=0, status_unit ENUM(Tersedia, Dipakai, Maintenance) default Tersedia.
- `tb_katalog_game`: id_game VARCHAR(10) PK, id_unit FK, judul_game VARCHAR(100), genre VARCHAR(50), rating_usia VARCHAR(10), UNIQUE(id_unit, judul_game).

**Transaksi**
- `tb_booking_sesi`: id_booking VARCHAR(12) PK, id_member FK, id_unit FK, tgl_main DATE, jam_mulai TIME, durasi_jam INT >0, tarif_per_jam_saat_booking INT (snapshot), jumlah_stik_tambahan INT default 0, biaya_stik_tambahan INT default 0, denda_overtime INT default 0, waktu_checkin DATETIME null, waktu_checkout DATETIME null, waktu_bayar DATETIME null, metode_bayar ENUM(Tunai, QRIS, Transfer Bank) null, status_booking ENUM(Menunggu, Berjalan, Selesai, Batal) default Menunggu.
- `tb_jaminan_sewa`: id_jaminan VARCHAR(12) PK, id_booking FK, jenis_jaminan ENUM(KTP, SIM, Kartu Pelajar/KTM, Deposit Tunai), nomor_identitas VARCHAR(30) null, nominal_deposit INT null, waktu_serah DATETIME, waktu_ambil_balik DATETIME null, status_jaminan ENUM(Ditahan, Dikembalikan, Disita/Hangus) default Ditahan. Aturan: Deposit Tunai → nominal_deposit wajib, nomor_identitas kosong; selain itu sebaliknya.
- `tb_perpanjangan_sewa`: id_perpanjangan VARCHAR(12) PK, id_booking FK, waktu_pengajuan DATETIME, tambahan_durasi INT >0 (jam), biaya_perpanjangan INT >=0, metode_bayar ENUM, batas_kembali_lama DATETIME, batas_kembali_baru DATETIME (> lama).

**Nilai turunan (TIDAK disimpan, hanya teks read-only di UI):**
- Biaya sewa dasar = durasi_jam × tarif_per_jam_saat_booking
- Jadwal selesai awal = tgl_main + jam_mulai + durasi_jam
- Total tagihan sesi = biaya sewa dasar + biaya_stik_tambahan + denda_overtime + SUM(biaya_perpanjangan)
- Batas selesai efektif = batas_kembali_baru perpanjangan terakhir (atau jadwal selesai awal jika belum ada)

### 1.2 Rancangan Database (`rancangan_database_rental_konsol_game_revisi.txt`)
Berisi definisi 6 tabel di atas dengan constraint lengkap (NOT NULL, UNIQUE, CHECK, DEFAULT), rumus nilai turunan, aturan yang dijaga aplikasi (status_unit jadi Dipakai saat check-in dan Tersedia saat check-out; cek jadwal bentrok pada unit yang sama; rantai batas_kembali_lama), dan 2 laporan:
1. **Laporan Pendapatan Rental & Denda per Periode**: hanya booking `Selesai`; 4 komponen (sewa dasar, perpanjangan, denda overtime, ekstra stik); omzet per tipe_bilik dan per unit.
2. **Laporan Inventaris Unit & Katalog Game Terinstal**: daftar unit + game terinstal per unit.

### 1.3 Sub-PRD Frontend (`frontend_sub_prd_sistem_rental_konsol_game.md`)
Stack: Spring Boot + Thymeleaf + Bootstrap 5 + Vanilla JS. Intinya:
- Peta halaman admin: Dashboard `/`, Member `/members`, Unit `/units`, Game `/games`, Booking & Sesi `/bookings`, Jaminan `/jaminan`, Perpanjangan `/extend`, Laporan Pendapatan `/reports/revenue`, Laporan Inventaris `/reports/inventory`.
- Navigasi 4 kelompok: Dashboard · Data Master · Transaksi · Laporan.
- Badge status: Tersedia/Menunggu/Dikembalikan = hijau/biru; Dipakai/Berjalan/Ditahan = kuning/oranye; Maintenance/Batal/Disita-Hangus = merah. Mata uang `Rp`, waktu lokal Indonesia.
- Form: setiap input teks wajib punya batas karakter sesuai kolom (10, 12, 15, 20, 30, 50, 100) — tampilkan counter karakter.
- Jaminan: pilih Deposit Tunai → tampil input nominal, sembunyikan nomor identitas; pilih KTP/SIM/KTM → tampil nomor identitas, sembunyikan nominal.
- Tombol Hapus pada member, unit, booking: ada konfirmasi, dan **disabled + tooltip** bila punya data anak.
- Laporan wajib punya mode cetak bersih (sidebar dan tombol filter hilang).
- **Out-of-scope di PRD asli**: halaman login/register/profil, self-booking pelanggan, payment gateway/QR dinamis, voucher/loyalitas, F&B, IoT/notifikasi WA, input manual `total_tagihan`/`jadwal_selesai`.

> **PERUBAHAN SCOPE (diminta pemilik project):** PRD asli hanya untuk admin. Project ini diperluas dengan **portal Member**. Aturan perluasan: (a) tidak menambah tabel/entitas baru dari 6 tabel kanonik; (b) Member = baris `tb_member`; (c) tidak ada pembayaran otomatis, upload bukti transfer, OTP, voucher, F&B, IoT; (d) kolom turunan tetap read-only. Larangan lain di PRD tetap berlaku.

### 1.4 Template Desain (`template desain.jpeg`)
Referensi visual: dashboard "My Storage" bergaya glassmorphism — latar interior blur hangat, **sidebar ikon vertikal berbentuk kapsul melayang** di kiri, kartu kaca semi-transparan berradius besar, tab pill, search bar kapsul, grafik garis halus, panel kanan dengan gauge setengah lingkaran dan kartu statistik. Tiru **suasananya** (kaca, melayang, lembut, lega), bukan isi atau kontennya.

### 1.5 Skill Desain (pelajari dan TERAPKAN)

**A. `glassmorphism` — gaya utama.** 4 elemen: (1) transparansi `rgba` alpha 0.05–0.4; (2) blur `backdrop-filter` 8–40px; (3) border tipis `1px rgba(255,255,255,0.18)`; (4) shadow berlapis lembut. Navbar/modal memakai varian lebih pekat dan blur lebih kuat. Aksesibilitas: kontras teks ≥ 4.5:1 di atas kaca, sediakan varian frosted-solid (alpha ~0.92, tanpa blur) untuk `prefers-reduced-transparency`, dan border lebih tegas untuk `prefers-contrast: more`. Jangan taruh teks penting di kaca yang terlalu transparan.

**B. `apple desain` — prinsip rasa & hierarki.**
- Material: nav/toolbar/sheet = lapisan translusen yang melayang, konten bergulir di bawahnya. Kaca lebih pekat/gelap untuk area struktural (sidebar), lebih ringan untuk elemen interaktif. **Jangan menumpuk kaca terang di atas kaca terang.** Surface lebih besar = blur lebih kuat + shadow lebih dalam. Tepi atas kaca diberi garis terang (cahaya jatuh). Hindari garis pemisah keras; pakai fade/gradient.
- Tipografi: tracking negatif pada judul besar (~-2%), mendekati 0 pada body; line-height rapat di judul, longgar di body; hierarki dari kombinasi ukuran + berat.
- Prinsip: Simplicity (jalur umum dulu, opsi lanjutan satu level lebih dalam), Familiarity (komponen sama = perilaku dan posisi sama), Craft (semua spasi dan ukuran bernilai sengaja, kelipatan 4/8), Agency (konfirmasi hanya untuk aksi destruktif).
- Feedback 4 jenis: status, selesai, peringatan, error. Label spesifik, bukan umum. Setiap layar menjawab: di mana saya, ke mana bisa pergi, ada apa di sini, bagaimana keluar.
- Desain juga state `pressed`, `hover`, `focus`, dan versi reduced-transparency.

**C. `frontend-design` — anti-generik.** Pilih arah visual yang spesifik untuk subjek (dunia rental game: bilik, konsol, stik), bukan template default. Buat token (palet 4–6 warna bernama, tipografi 2+ peran, layout, 1 elemen signature). Boros boleh di satu tempat saja (signature), sisanya tenang. Struktur dan penomoran harus bermakna, bukan hiasan. Copywriting: bahasa pengguna, kata kerja aktif ("Simpan perubahan", bukan "Submit"), nama aksi konsisten di seluruh alur, error menjelaskan masalah + solusi, empty state mengajak bertindak. Kualitas minimum: responsif, fokus keyboard terlihat.

**D. `premium UI` — kerajinan premium (diadaptasi ke Figma).** Hierarki tipografi kontras kuat, tekstur halus (noise overlay opacity 2–5%), kedalaman lewat elemen melayang, micro-interaction berbobot. **Abaikan bagian web-only** (preloader, GSAP, Lenis, custom cursor, scroll-pinning). Ini aplikasi operasional, bukan landing page. Cukup definisikan hover/pressed state dan catatan motion pada prototype.

**E. `canvas-design` — HANYA untuk aset visual statis.** Dipakai hanya jika membuat ilustrasi latar, ikon dekoratif, atau empty-state art: komposisi bersih, teks minimal, tidak ada elemen bertumpuk atau keluar canvas, font dari daftar yang tersedia. **Tidak** dipakai untuk layout halaman aplikasi.

## 2. ARAH VISUAL (token — wajib konsisten)

**Konsep:** "Neon Booth" — bilik gaming malam hari yang dilihat lewat kaca: latar gradient mesh gelap bersuhu dingin dengan cahaya warna berpendar di belakang panel kaca.

**Latar (canvas):** gradient mesh blur dengan 3–4 blob warna di atas dasar gelap, ditambah noise 3%. Jangan pakai foto eksternal.

| Token | Hex | Pemakaian |
|---|---|---|
| bg-deep | `#0E1030` | dasar latar |
| glow-violet | `#6C4BFF` | blob latar, aksen utama |
| glow-cyan | `#27D3E6` | blob latar, aksen sekunder, link |
| glow-coral | `#FF7A59` | blob latar kecil, highlight |
| text-hi | `#FFFFFF` | judul, angka |
| text-mid | `#C9CDF2` | label, teks sekunder (jaga kontras ≥ 4.5:1) |

**Status:** hijau `#3DDC97` (Tersedia, Selesai, Dikembalikan), biru `#5AA9FF` (Menunggu), kuning/oranye `#FFB547` (Dipakai, Berjalan, Ditahan), merah `#FF5C6C` (Maintenance, Batal, Disita/Hangus). Badge = pill kaca kecil dengan titik warna + teks putih, bukan teks berwarna di atas kaca.

**Kaca (buat sebagai Figma styles/variables):**
- `glass/card`: fill putih 14%, blur 28, stroke putih 22% 1px, radius 24, shadow `0 8 32 rgba(0,0,0,.25)`, garis terang atas (inner stroke gradient putih 40% → 0%).
- `glass/panel` (kartu besar, tabel): fill putih 18%, blur 36, radius 28.
- `glass/sidebar`: fill `#0E1030` 45% + putih 8%, blur 40, stroke putih 20%, radius 36, shadow lebih dalam.
- `glass/modal`: fill putih 24%, blur 40, radius 28, scrim hitam 40% + blur 4.
- `glass/input`: fill putih 10%, stroke putih 20%; fokus: stroke `#27D3E6` 2px.
- `glass/solid-fallback`: fill putih 92%, tanpa blur (varian reduced-transparency).

**Tipografi:** Display/judul **Outfit** (SemiBold, tracking -2%) · Body/UI **Instrument Sans** (Regular/Medium) · ID, kode booking, dan angka Rupiah **JetBrains Mono**. Skala: 32/24/20/16/14/12; body 14–16.
**Spasi:** grid 8px, gap kartu 24, padding kartu 24, radius 24–36. **Ikon:** satu set outline stroke 1.75 (mis. Lucide).
**Signature:** kartu unit konsol berbentuk "bilik": menampilkan nomor bilik besar + indikator status berpendar halus (glow sesuai status). Ini satu-satunya elemen yang boleh "berlebihan"; sisanya tenang.

## 3. SIDEBAR FLOATING GLASS (wajib)
- Bentuk kapsul vertikal **melayang**, tidak menempel tepi: jarak 24px dari kiri, atas, dan bawah; radius 36; style `glass/sidebar`.
- **Collapsed** (default): lebar 72, hanya ikon (40×40) dengan tooltip. Logo/monogram di atas, aksi bawah (Cetak/Keluar-peran) dipisah garis fade, bukan garis keras.
- **Expanded**: lebar 248, ikon + label + judul grup kecil (Data Master, Transaksi, Laporan). Animasi lebar spring cepat tanpa overshoot; tampilkan juga frame state terpisah.
- **Item aktif**: pill kaca lebih terang (putih 24%) + glow tipis `#27D3E6`; **hover**: putih 12%; **pressed**: scale 0.97.
- Konten utama berada di sebelah kanan sidebar dan **tidak tertutup** olehnya (margin kiri = 24 + lebar sidebar + 24).
- **Sidebar Admin** (4 grup): Dashboard · Data Master (Member, Unit Konsol, Katalog Game) · Transaksi (Booking & Sesi, Jaminan Sewa, Perpanjangan) · Laporan (Pendapatan & Denda, Inventaris & Game).
- **Sidebar Member** (lebih ringkas): Beranda · Katalog Unit · Ajukan Booking · Booking Saya · Profil Saya.
- Untuk mobile (390px): sidebar berubah jadi **floating glass bottom bar** (kapsul melayang 5 ikon).

## 4. FRAME & STRUKTUR FILE FIGMA
- Desktop 1440×1024, mobile 390×844 (hanya halaman Member + Dashboard Admin).
- Halaman Figma: `00 Cover & Catatan` · `01 Design System` · `02 Admin` · `03 Member` · `04 Prototype`.
- Pakai **Auto Layout**, **Variables** (warna, spacing, radius), **Components + Variants** (Button, Input, Select, Badge, Card, Table, Modal, Toast, Sidebar). Nama layer rapi: `Admin/Booking/List`, `Member/Beranda`.
- Pakai data contoh Indonesia yang realistis (mis. member `MBR-001`, unit `PS5-01`, `Bilik 3`, `Rp 15.000`), konsisten antar halaman.

## 5. HALAMAN ADMIN (semua bound ke 6 tabel)

**A1 Dashboard (`/`)** — 3 kartu ringkasan unit (Tersedia/Dipakai/Maintenance, angka besar + glow status); tabel **Sesi Berjalan** (id_booking, member, unit/bilik, batas selesai efektif, hitung mundur atau badge *Overtime* merah, tombol **Check-Out**); tabel **Menunggu Hari Ini** (tombol **Check-In**, **Batalkan**); panel kanan gaya template: ringkasan okupansi unit (gauge setengah lingkaran) + 3 stat singkat.

**A2 Member (`/members`)** — tabel: id_member, nama_lengkap, no_hp, email, alamat, tgl_daftar, Ubah, Hapus. Search + tombol "Tambah member". Form (modal): id_member (10), nama_lengkap (100), no_hp (15), email (100, opsional, type email), alamat (opsional), tgl_daftar (date). Counter karakter di tiap input.

**A3 Unit Konsol (`/units`)** — tabel: id_unit, nama_konsol, nomor_bilik, tipe_bilik (badge Reguler/VIP), tarif_per_jam (Rp), jumlah_stik_bawaan, status_unit (badge). Form: id_unit (10), nama_konsol (50), nomor_bilik (20), tipe_bilik (select), tarif (min 1), stik (min 0), status (default Tersedia). Tampilkan juga tampilan grid "kartu bilik" (signature) sebagai toggle tabel/grid.

**A4 Katalog Game (`/games`)** — tabel: id_game, unit (id_unit + nama_konsol + nomor_bilik), judul_game, genre, rating_usia; filter berdasarkan unit. Form: id_game (10), id_unit (select), judul_game (100), genre (50), rating_usia (10). Error state untuk duplikat judul pada unit yang sama.

**A5 Booking & Sesi (`/bookings`)** — tabel + panel detail kanan. Kolom: id_booking, member, unit, tgl_main, jam_mulai, durasi, status + nilai turunan (Biaya Sewa Dasar, Total Perpanjangan, Batas Selesai Efektif, Total Tagihan Sesi — semua read-only). Form buat booking: id_booking (12), id_member (select), id_unit (select; unit Maintenance disabled; tampil tarif), tgl_main, jam_mulai, durasi_jam (min 1), jumlah_stik_tambahan, biaya_stik_tambahan; **pratinjau read-only** Estimasi Biaya Sewa Dasar dan Jadwal Selesai Awal. Aksi per status: Menunggu → Check-In, Batalkan; Berjalan → Tambah Durasi, Kelola Jaminan, **Check-Out & Pembayaran** (modal: denda_overtime, metode_bayar Tunai/QRIS/Transfer Bank — QRIS hanya sebagai pilihan label, tanpa QR dinamis —, waktu_bayar). Tombol Hapus disabled + tooltip bila punya data anak. Desain juga state konflik jadwal bentrok.

**A6 Jaminan Sewa (`/jaminan`)** — form: id_jaminan (12), id_booking (select booking aktif/menunggu), jenis_jaminan; kondisional nominal_deposit vs nomor_identitas (30) — buat dua variant form. Tabel dengan aksi **Kembalikan** dan **Sita/Hangus** untuk status Ditahan (dengan konfirmasi).

**A7 Perpanjangan (`/extend`)** — form: id_perpanjangan (12), id_booking (hanya Berjalan), tambahan_durasi (min 1), biaya_perpanjangan (min 0), metode_bayar; info read-only **Batas Kembali Lama** dan pratinjau **Batas Kembali Baru**. Tabel riwayat: id_perpanjangan, id_booking, waktu_pengajuan, tambahan_durasi, biaya, metode, batas lama, batas baru.

**A8 Laporan Pendapatan (`/reports/revenue`)** — filter rentang tanggal + tombol pintas *Hari Ini*, *Bulan Ini*; tombol **Cetak Laporan**. 4 kartu komponen (Sewa Dasar, Perpanjangan, Denda Overtime, Ekstra Stik) + kartu besar **Grand Total Pemasukan**; tabel omzet per tipe_bilik (VIP vs Reguler); tabel omzet per unit (id_unit, nama_konsol, nomor_bilik, total jam, total omzet). Buat **frame versi cetak** (putih bersih, tanpa sidebar/filter).

**A9 Laporan Inventaris (`/reports/inventory`)** — filter status_unit dan tipe_bilik + Cetak. Daftar unit dengan game terinstal (judul, genre, rating); jika kosong tampil "Belum ada game terdaftar". Frame versi cetak juga.

## 6. HALAMAN MEMBER (portal baru)

> Tanpa tabel login baru. Layar masuk hanya memilih peran, dan Member mengenali diri dengan **id_member + no_hp** (dua kolom yang sudah ada). Tanpa register, tanpa lupa-password, tanpa OTP.

**M0 Pilih Peran / Masuk** — satu kartu kaca di tengah: pilih **Admin** atau **Member**; untuk Member: input id_member (10) + no_hp (15), tombol "Masuk". Error: "ID member atau nomor HP tidak cocok. Periksa lagi atau tanyakan ke kasir."

**M1 Beranda Member** — sapaan nama; kartu **Sesi Aktif/Berikutnya** (unit, bilik, waktu, hitung mundur sisa waktu, status badge); ringkasan unit Tersedia saat ini; 3 booking terakhir.

**M2 Katalog Unit & Game** — grid kartu bilik (signature): nama_konsol, nomor_bilik, tipe_bilik, tarif_per_jam, jumlah_stik_bawaan, status_unit, daftar game terinstal (judul, genre, rating_usia). Filter tipe_bilik, status, genre; search judul game. Read-only.

**M3 Ajukan Booking** — form: id_unit (hanya non-Maintenance, tampil tarif), tgl_main, jam_mulai, durasi_jam, jumlah_stik_tambahan; **pratinjau read-only** Estimasi Biaya Sewa Dasar + Jadwal Selesai Awal. Hasil: booking dengan status **Menunggu** (menunggu check-in oleh kasir). Pesan konfirmasi: "Permintaan terkirim. Datang ke kasir untuk check-in dan serahkan jaminan." Tidak ada pembayaran online, upload bukti, atau OTP. (id_booking dibuat otomatis oleh sistem dan ditampilkan setelah dikirim; tidak ada input.)

**M4 Booking Saya** — tab *Aktif* / *Riwayat*; tabel/kartu: id_booking, unit, tgl, jam, durasi, status. Detail (drawer kaca): rincian tagihan read-only (Sewa Dasar, Ekstra Stik, Perpanjangan, Denda Overtime, **Total Tagihan**), status & jenis jaminan, riwayat perpanjangan. Tombol **Batalkan** hanya untuk status Menunggu.

**M5 Profil Saya** — data tb_member; id_member dan tgl_daftar read-only; nama_lengkap, no_hp, email, alamat bisa diubah dengan counter karakter. Tanpa ganti password, tanpa pengaturan akun.

## 7. KOMPONEN & STATE WAJIB
Button (primary/glass/danger/disabled), Input/Select/Textarea/Date/Time (default, focus, error, disabled + helper & counter), Badge status (4 warna), Kartu ringkasan, Kartu bilik, Tabel (header kaca, baris hover, kosong), Modal (form, konfirmasi hapus), Toast (sukses/gagal), Tooltip, Pagination, Filter bar, Tabs, Empty state, Skeleton loading, Sidebar (collapsed/expanded/item states/mobile bar).
Setiap halaman daftar punya state: **normal, kosong, loading, error**. Teks error menjelaskan masalah + cara memperbaiki.

## 8. ATURAN KERAS (jangan dilanggar)
1. Hanya field dari 6 tabel kanonik — jangan tambah entitas, kolom, atau fitur baru.
2. `total_tagihan` dan `jadwal_selesai` **tidak pernah** berupa input; hanya teks kalkulasi read-only.
3. Tidak ada: payment gateway/QR dinamis, voucher/diskon/poin, split-bill, F&B/cart, IoT/remote power, tombol kirim WhatsApp/Email, chat widget, halaman register/lupa-password.
4. Batas karakter input mengikuti kolom DB (10/12/15/20/30/50/100).
5. Hapus pada member/unit/booking: konfirmasi + disabled bila punya data anak.
6. Teks pada kaca wajib kontras ≥ 4.5:1; sediakan varian solid-fallback.
7. Jangan tumpuk kaca terang di atas kaca terang; kartu di atas panel memakai alpha lebih rendah atau stroke saja.
8. Semua label dalam Bahasa Indonesia, kata kerja aktif, nama aksi konsisten ("Simpan", "Check-In", "Check-Out").

## 9. CHECKLIST SEBELUM MENYERAHKAN
- [ ] Token warna/tipografi/kaca dibuat sebagai Variables dan Styles
- [ ] Sidebar floating glass punya state collapsed, expanded, aktif/hover/pressed, dan versi mobile
- [ ] Semua 9 halaman admin + 6 layar member selesai, termasuk modal
- [ ] Setiap form: field, batas karakter, required/opsional sesuai bagian 5–6
- [ ] Nilai turunan hanya read-only
- [ ] Frame versi cetak untuk 2 laporan
- [ ] Kontras teks teruji, ada varian reduced-transparency
- [ ] Prototype: Pilih Peran → Dashboard Admin → Booking → Check-Out; Pilih Peran → Beranda Member → Ajukan Booking → Booking Saya

## 10. URUTAN KERJA (kerjakan per fase, minta konfirmasi tiap fase)
1. **Fase 1 — Design System:** latar mesh, token, glass styles, tipografi, ikon, komponen dasar, sidebar semua state.
2. **Fase 2 — Admin inti:** Dashboard, Booking & Sesi (+ modal Check-Out), Unit, Member.
3. **Fase 3 — Admin lanjutan:** Game, Jaminan, Perpanjangan, 2 Laporan (+ versi cetak).
4. **Fase 4 — Member:** M0–M5, versi desktop dan mobile.
5. **Fase 5 — Prototype & rapikan:** koneksi alur, rename layer, cek checklist bagian 9.

Mulai dari **Fase 1**. Sebelum membuat apa pun, ringkas dalam 5 baris apa yang kamu pahami dari konteks ini (peran, gaya, sidebar, batasan, urutan), lalu langsung kerjakan.

# AKHIR MASTER PROMPT
