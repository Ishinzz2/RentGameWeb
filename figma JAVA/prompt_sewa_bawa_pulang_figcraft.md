# PROMPT TERPADU: ERD v2 + FITUR SEWA BAWA PULANG (FIGCRAFT)

## 0. PERAN, KONTEKS ERD, & ATURAN UTAMA
Kamu adalah Senior Product Designer. Gunakan gambar skema **`ERD_Rental_Konsol_Game_v2.png`** yang terlampir sebagai **sumber kebenaran struktur database** untuk memperbarui file FigCraft yang sudah ada (`01 Design System`, `02 Admin`, `03 Member`, `04 Prototype`).

Pertahankan gaya Glassmorphism "Neon Booth", sidebar floating glass, token warna, dan konvensi nama layer (`Admin/<Halaman>/<Frame>`). **Jangan membuat ulang file dan jangan menambah menu sidebar baru**; fitur Sewa Bawa Pulang ini terintegrasi ke halaman Booking & Sesi, Jaminan, Perpanjangan, Dashboard Admin, Unit, Laporan, serta seluruh portal Member (Beranda, Katalog, Ajukan Booking, Booking Saya) yang sudah ada.

### 0.1 Sinkronisasi ERD v2 (`ERD_Rental_Konsol_Game_v2.png`) dengan UI
Pastikan seluruh antarmuka mengikuti entitas, relasi, dan aturan dari `ERD_Rental_Konsol_Game_v2.png`:
- **Penanda Jenis Sewa:** Kolom baru `tb_booking_sesi.jenis_sewa` bertipe `ENUM('Di Tempat','Bawa Pulang')` dengan default `'Di Tempat'` (tepat setelah `id_unit`). **Hanya kolom ini yang ditambahkan ke skema database.**
- **Di Tempat:** Konsol dimainkan di bilik. **Tidak ada jaminan** (`tb_jaminan_sewa` tidak digunakan).
- **Bawa Pulang:** Konsol dipinjam dan dibawa keluar. **Jaminan wajib** tercatat di `tb_jaminan_sewa` (`KTP`, `SIM`, `Kartu Pelajar/KTM`, atau `Deposit Tunai`).
- **Tarif & Durasi:** Tetap memakai formula `tarif_per_jam × durasi_jam` (durasi bawa pulang dapat berupa 12, 24, 48, 72 jam, dst.). **Tidak ada tarif harian terpisah.**
- **Status Booking:** Tetap 4 nilai (`Menunggu`, `Berjalan`, `Selesai`, `Batal`). Alur serah-terima hanya ditampilkan sebagai **stepper visual turunan**, bukan status database baru.

### 0.2 Larangan Keras (Jangan Dibuat)
Dilarang menambahkan elemen di luar cakupan ERD v2:
- Biaya/alamat pengantaran, kurir, GPS/pelacakan unit.
- Tanda tangan digital, unggah foto KTP atau foto kondisi unit, checklist kelengkapan tersimpan.
- Kolom denda kerusakan terpisah atau potongan deposit parsial (kerusakan/kehilangan ditangani penuh lewat `status_jaminan = 'Disita/Hangus'`).
- Tarif harian/promo khusus bawa pulang, notifikasi WhatsApp/OTP, payment gateway.
- Input manual untuk nilai turunan (`total_tagihan`, `jadwal_selesai`, `batas_kembali_efektif`) — semua nilai turunan wajib berupa **teks read-only**.
- Jika ada hal yang terasa perlu tetapi tidak tercantum di ERD v2 maupun aturan ini, **laporkan terlebih dahulu**, jangan dibuat.

### 0.3 Aturan Bisnis Database yang Wajib Tercermin di UI
1. **Blokir Check-In/Serah:** Booking `Bawa Pulang` tidak bisa masuk status `Berjalan` (Check-In/Serah Unit) sebelum ada record di `tb_jaminan_sewa` dengan `status_jaminan = 'Ditahan'`. Tombol aksi harus `disabled` dengan tooltip/penjelasan.
2. **Blokir Selesai/Terima Kembali:** Booking `Bawa Pulang` tidak bisa masuk status `Selesai` sebelum jaminannya diselesaikan (`Dikembalikan` atau `Disita/Hangus`) pada langkah yang sama di modal Terima Kembali.
3. **Isolasi Jaminan:** Pada booking `Di Tempat`, tombol **"Kelola Jaminan"** wajib disembunyikan. Dropdown/picker booking pada halaman Jaminan hanya memuat booking `Bawa Pulang` berstatus `Menunggu` atau `Berjalan`.
4. **Perubahan Status Unit (`tb_unit_konsol`):** Saat serah unit bawa pulang → `status_unit` menjadi `Dipakai`. Saat unit diterima kembali → `status_unit` menjadi `Tersedia`.
5. **Validasi Field Jaminan (`tb_jaminan_sewa`):** Jika `jenis_jaminan = 'Deposit Tunai'` → `nominal_deposit` wajib diisi (min 1) dan `nomor_identitas` kosong. Jika jenis kartu identitas (`KTP`/`SIM`/`Kartu Pelajar/KTM`) → `nomor_identitas` wajib diisi (maks 30 karakter) dan `nominal_deposit` kosong.
6. **Peringatan Lunak (Non-Blocking):** Jika `tb_member.alamat` kosong pada penyewa Bawa Pulang, tampilkan peringatan lunak: *"Alamat belum terisi. Disarankan dilengkapi untuk sewa bawa pulang."* tanpa memblokir proses.

---

## TAHAP 1 — KOMPONEN BARU (01 Design System)
Tambahkan board baru **`DS/08 Bawa Pulang`** pada halaman `01 Design System` (gaya konsisten dengan board lain):
1. **`Segmented/JenisSewa`** (2 varian): `Di Tempat` (ikon konsol) | `Bawa Pulang` (ikon tas). Terpilih = pill kaca terang + glow cyan. State: `default`, `hover`, `selected`, `disabled`.
2. **`Badge/JenisSewa`**: `Di Tempat` (kaca netral) dan `Bawa Pulang` (kaca ungu, ikon tas). Dipakai di tabel, panel detail, dashboard, dan portal member.
3. **`Stepper/SerahTerima`** (4 langkah, horizontal): `① Booking dibuat` → `② Jaminan diterima` → `③ Unit dibawa` → `④ Unit kembali & jaminan selesai`. State langkah: selesai (centang hijau), aktif (glow cyan), belum (redup), ditolak/hangus (merah saat `Disita/Hangus`).
4. **`Item/RincianSerah`** (read-only): Baris ringkasan `"Konsol: <nama> · Stik bawaan n · Stik tambahan m"` dari relasi `tb_booking_sesi` dan `tb_unit_konsol`.
5. **`Info/BatasKembali`**: Tanggal + jam lengkap (contoh: `"Sab, 05 Des 2026 · 10:00 WIB"`) + sisa waktu. Variasi: normal, mendekati jatuh tempo (kuning), terlambat (merah, `"Terlambat +2 j 10 m"`).
6. **`Teks/Masked`**: Format masking `nomor_identitas` di portal Member: `•••• •••• •••• 0003` (hanya 4 digit terakhir).
7. **`Alert/Peringatan-Lunak`** (kuning) dan **`Alert/Info`** (cyan) untuk pesan aturan bisnis 0.3.

---

## TAHAP 2 — DATASET v2 (SATU SUMBER KEBENARAN)
Gunakan data berikut sebagai satu-satunya acuan di seluruh frame (menggantikan status unit dan jaminan lama):

### Data Unit (`tb_unit_konsol` — 8 unit; `id_unit` ≠ `nomor_bilik`)
| id_unit | Konsol | Bilik | Tipe | Tarif/jam | Status |
|---|---|---|---|---|---|
| PS5-01 | PlayStation 5 Slim | 01 | Reguler | Rp 15.000 | Dipakai (Di Tempat, Bagas Wijaya, overtime) |
| PS5-02 | PlayStation 5 Slim | 02 | Reguler | Rp 15.000 | Tersedia |
| PS5-03 | PlayStation 5 Pro | 03 | VIP | Rp 25.000 | Dipakai (Di Tempat, Raka Pratama) |
| PS5-04 | PlayStation 5 Pro | 06 | VIP | Rp 25.000 | Dipakai (Di Tempat, Dimas Arya) |
| PS5-05 | PlayStation 5 Pro | 05 | VIP | Rp 25.000 | Maintenance |
| XBX-01 | Xbox Series X | 04 | Reguler | Rp 18.000 | Dipakai (Di Tempat, Citra Dewi) |
| NSW-01 | Nintendo Switch OLED | 07 | Reguler | Rp 12.000 | **Dipakai (Bawa Pulang, Kevin Mahendra)** |
| PS4-01 | PlayStation 4 Pro | 08 | Reguler | Rp 10.000 | Tersedia |

### Data Member Tambahan (`tb_member`)
- **Kevin Mahendra (`MBR-009`)**: Alamat terisi (`"Jl. Kenanga No. 12, Jakarta Selatan"`).
- **Maya Putri (`MBR-010`)**: **Alamat kosong** (untuk demo pemicu `Alert/Peringatan-Lunak`).

### Data Booking Bawa Pulang (`tb_booking_sesi` & `tb_jaminan_sewa` — Hanya 4 Transaksi Ini)
| id_booking | Member | Unit | Ambil | Durasi | Tarif | Stik tambahan | Status | Jaminan & Rincian |
|---|---|---|---|---|---|---|---|---|
| BKG-20260407 | Maya Putri | PS4-01 | 05 Des 2026 09:00 | 48 jam | Rp 10.000 | 0 | Menunggu | **Belum ada** (belum diserahkan). Jadwal kembali awal: `Sen, 07 Des 09:00`. Estimasi sewa dasar: `Rp 480.000` |
| BKG-20260406 | Kevin Mahendra | NSW-01 | 04 Des 2026 10:00 (serah 10:05) | 24 jam | Rp 12.000 | 0 | Berjalan | `JMN-20260406` · KTP · `3175010512980003` · `Ditahan` · serah 04 Des 10:05. Batas kembali efektif: `Sab, 05 Des 10:00`. Total tagihan: `Rp 288.000` |
| BKG-20260380 | Fajar Nugroho | NSW-01 | 02 Des 2026 08:00 | 14 jam | Rp 12.000 | 1 stik (`Rp 12.000`) | Selesai | `JMN-20260380` · SIM · `9912-0412-00412` · **`Disita/Hangus`**. Total: `Rp 180.000` (`168.000 + 12.000`) |
| BKG-20260375 | Yogi Saputra | PS4-01 | 01 Des 2026 13:00 | 10 jam | Rp 10.000 | 0 | Selesai | `JMN-20260375` · Deposit Tunai `Rp 500.000` · **`Dikembalikan`** (ambil balik 01 Des 23:10). Total: `Rp 100.000` |

**Pembersihan Data Lama:** Hapus seluruh data jaminan lama yang menempel pada sesi `Di Tempat` (Raka/KTP, Bagas/Deposit, Citra/KTM, Fajar/SIM `JMN-20260399`, Yogi/`JMN-20260388`).

### Sinkronisasi Angka di Frame Eksisting
1. **Dashboard Admin (`Desktop`, `Sidebar-Expanded`, `Mobile`):**
   - KPI Unit: Tersedia **2** (`0 VIP · 2 Reguler`; `PS5-02` dan `PS4-01`), Dipakai **5** (`1 overtime · 1 Bawa Pulang`), Maintenance **1** (`PS5-05`).
   - Gauge Okupansi: **63%** (`"5 dari 8 unit"`). Rincian: VIP dipakai `2/3`, Reguler dipakai `3/5`, Maintenance `1`.
   - Tabel **Sesi Berjalan (5 Aktif)**: Tambahkan baris Kevin Mahendra (badge `Bawa Pulang`, batas `"05 Des · 10:00"`, sisa `"19:40:00"`, judul kolom `"Batas Selesai / Kembali"`).
   - Kartu Stat Jaminan: `"Jaminan Ditahan: 1 Item · 1 KTP/SIM/KTM · 0 Deposit Tunai"`.
   - Kartu Stat Baru (ke-4): **`"Sewa Bawa Pulang: 1 sedang dibawa · 1 menunggu serah"`** (rapikan grid jarak; panel Perhatian overtime tetap ada).
2. **Booking & Sesi / List:**
   - Total **12 baris** urut terbaru. Halaman 1 (7 baris): `BKG-20260407`, `0406`, `0405`, `0404`, `0403`, `0402`, `0401`. Halaman 2 (5 baris): `0400`, `0399`, `0398`, `0380`, `0375`.
   - Tab Status: **Semua (12) · Berjalan (5) · Menunggu (3) · Selesai (3) · Batal (1)**.
   - Chip tanggal: `"01–05 Des 2026"`, teks footer: `"Menampilkan 1–7 dari 12 transaksi"`.
3. **Halaman Jaminan:** Chip header `1 Ditahan`, `1 Dikembalikan`, `1 Disita/Hangus`. Tampilkan **3 baris saja** (`JMN-20260406`, `JMN-20260380`, `JMN-20260375`).
4. **Unit / Inventaris:** `NSW-01` berstatus `Dipakai (dibawa pulang)`, `PS4-01` berstatus `Tersedia`.
5. **Beranda Member (`Member/Beranda` Desktop/Mobile & mock `DS/06`):** Kartu unit tersedia diubah menjadi **`"2 bilik siap dipakai (0 VIP · 2 Reguler)"`** (hapus teks lama `"8 bilik (3 VIP · 5 Reguler)"`).

---

## TAHAP 3 — HALAMAN ADMIN
1. **`Admin/Booking/Modal-Buat` (+ varian `Modal-Buat-BawaPulang`):**
   - Tambahkan `Segmented/JenisSewa` di bagian atas form (`jenis_sewa`, default `Di Tempat`).
   - Pada varian `Bawa Pulang`: ubah label menjadi `"Tanggal & Jam Ambil"` dan `"Durasi Pinjam (jam)"` dengan tombol pintas **`12 / 24 / 48 / 72 jam`** (mengisi `durasi_jam`). Tampilkan pratinjau read-only **`Jadwal Kembali Awal`** dan **`Estimasi Biaya Sewa Dasar`**.
   - Tampilkan `Alert/Info`: *"Jaminan wajib diserahkan saat serah unit."* dan `Alert/Peringatan-Lunak` jika member tidak memiliki alamat (demo: Maya Putri).
2. **`Admin/Booking/List` (+ panel detail `Admin/Booking/List-BawaPulang`):**
   - Tambahkan kolom **Jenis** (`Badge/JenisSewa`) dan filter pill **`Semua jenis · Di Tempat · Bawa Pulang`**. Baris `Bawa Pulang` menampilkan `Info/BatasKembali` di kolom jadwal.
   - Panel Detail untuk baris Kevin (`BKG-20260406`): `Badge/JenisSewa`, `Stepper/SerahTerima` (langkah ③ aktif), `Item/RincianSerah`, blok Jaminan (`JMN-20260406`, KTP, `Ditahan`), rincian tagihan read-only (Sewa Dasar `Rp 288.000`, Stik `Rp 0`, Perpanjangan `Rp 0`, Overtime `Rp 0`, **Batas Kembali Efektif** `Sab 05 Des 10:00`, **Total Tagihan Sesi `Rp 288.000`**). Tombol aksi: **Terima Kembali & Pembayaran** (utama), **Perpanjang Pinjaman**, **Kelola Jaminan**.
   - Pada baris `Di Tempat`, sembunyikan `Stepper/SerahTerima` dan tombol **Kelola Jaminan**.
3. **`Admin/Booking/Modal-SerahUnit` (Baru — Demo `BKG-20260407` Menunggu):**
   - Judul: `"Serah Unit & Terima Jaminan"`. Ringkasan booking read-only + `Item/RincianSerah`.
   - Input `tb_jaminan_sewa`: `id_jaminan`, `jenis_jaminan` (4 chip), field kondisional (`nominal_deposit` min 1 untuk Deposit Tunai; `nomor_identitas` maks 30 untuk kartu identitas), `waktu_serah` (otomatis, read-only).
   - Info: *"Unit PS4-01 menjadi Dipakai setelah serah."* Tombol **"Simpan Jaminan & Serah Unit"** (`disabled` sampai valid) dan Batal. Sertakan juga state tombol Check-In terkunci (`disabled` + tooltip `"Terima jaminan dulu"`) pada baris `BKG-20260407`.
4. **`Admin/Booking/Modal-TerimaKembali` (Baru — Demo `BKG-20260406` Berjalan):**
   - Judul: `"Terima Kembali Unit & Pembayaran (Check-Out)"`. Ringkasan: Batas Kembali Efektif, `Waktu Kembali` otomatis (`waktu_checkout`), status keterlambatan (`Info/BatasKembali`).
   - Input pembayaran: `denda_overtime` (min 0), `metode_bayar` (`Tunai`/`QRIS`/`Transfer Bank`, QRIS hanya label), `waktu_bayar`, serta rincian tagihan read-only (**Total Tagihan Sesi `Rp 288.000` tampil nyata**).
   - Blok **Penyelesaian Jaminan** (wajib pilih salah satu): Segmented **`Kembalikan Jaminan`** (default; mengisi `waktu_ambil_balik`, status `Dikembalikan`) atau **`Sita / Hangus`** (merah, peringatan *"tidak dapat dibatalkan"*). Buat 2 varian frame: **Kembalikan** dan **Sita/Hangus**. Info: *"Unit NSW-01 menjadi Tersedia setelah ini."*
5. **`Admin/Jaminan`:**
   - Banner info atas: *"Jaminan hanya untuk sewa Bawa Pulang."* Picker booking hanya memuat `Bawa Pulang` (`Menunggu`/`Berjalan`).
   - Panel kecil **"Menunggu Jaminan (1)"**: `BKG-20260407 · Maya Putri · PS4-01 · ambil 05 Des 09:00` dengan tombol `"Terima Jaminan"` (membuka `Modal-SerahUnit`).
   - Tabel menampilkan 3 baris sesuai Dataset v2. Tombol **Kembalikan** dan **Sita** hanya aktif untuk baris berstatus `Ditahan`. Pertahankan `Variant-Identitas` dan `Variant-Deposit`.
6. **`Admin/Perpanjangan` (+ varian `BawaPulang`):**
   - Picker booking hanya memuat status `Berjalan` dengan `Badge/JenisSewa`. Label berubah menjadi `"Perpanjang Pinjaman"` untuk Bawa Pulang.
   - Tampilkan **Batas Kembali Lama** dan pratinjau **Batas Kembali Baru** lengkap (hari, tanggal, jam). Tombol pintas **`+12 / +24 jam`** (mengisi `tambahan_durasi`), `biaya_perpanjangan` input manual (min 0). Contoh demo Kevin: `Sab 05 Des 10:00` → (+24 jam) `Min 06 Des 10:00`.
7. **`Admin/Dashboard` & `Admin/Unit`:**
   - Terapkan seluruh pembaruan angka dan kartu stat Tahap 2 butir 1. Pada `Admin/Unit` (Grid, Tabel, Kartu Bilik), unit `NSW-01` menampilkan tag `"Dibawa Pulang · kembali 05 Des 10:00"`.
8. **`Admin/Laporan/Pendapatan` & `-Cetak`:**
   - Tambahkan tabel **Rekap per Jenis Sewa** (angka lain tetap):
     - `Di Tempat`: `40` sesi · `146 jam` · `Rp 3.540.000`
     - `Bawa Pulang`: `2` sesi · `24 jam` · `Rp 280.000`
     - **`TOTAL`**: **`42` sesi · `170 jam` · `Rp 3.820.000`**
   - Pada **Laporan Inventaris**, beri tag `"Sedang dibawa pulang"` pada unit `NSW-01`.

---

## TAHAP 4 — PORTAL MEMBER (DESKTOP & MOBILE)
1. **`Member/AjukanBooking` (+ varian `BawaPulang`, sesi demo Maya Putri `MBR-010`):**
   - Tambahkan `Segmented/JenisSewa`. Varian `Bawa Pulang`: `"Tanggal & Jam Ambil di Kasir"`, pintas durasi `12/24/48/72 jam`, pratinjau read-only **Jadwal Kembali Awal** & **Estimasi Biaya Sewa Dasar** (`PS4-01`, `48 jam × Rp 10.000 = Rp 480.000`).
   - `Alert/Info`: *"Siapkan salah satu jaminan: KTP, SIM, Kartu Pelajar/KTM, atau Deposit Tunai. Kasir yang mencatat jaminan dan menentukan nominal deposit."* (**Jangan buat input jaminan di portal Member.**)
   - `Alert/Peringatan-Lunak` (alamat Maya kosong): *"Alamat belum terisi. Lengkapi di Profil Saya (disarankan untuk sewa bawa pulang)."*
   - `Member/AjukanBooking/Konfirmasi`: Tampilkan ID `BKG-20260407`, badge `Bawa Pulang`, dan panduan alur `"Datang ke kasir → serahkan jaminan → unit diserahkan"`.
2. **`Member/BookingSaya` (+ `Detail-BawaPulang`, sesi demo Kevin Mahendra `MBR-009`):**
   - Tampilkan `Badge/JenisSewa` di setiap baris/kartu. Drawer/bottom sheet detail untuk `BKG-20260406`: `Stepper/SerahTerima` (langkah ③), `Info/BatasKembali` (sisa `19:40:00`), rincian tagihan read-only (`Total Rp 288.000`), blok Jaminan (`KTP`, `Teks/Masked` `•••• •••• •••• 0003`, status `Ditahan`).
   - Teks catatan: *"Untuk perpanjangan, hubungi kasir."* (**Jangan buat tombol perpanjang di portal Member.**) Tombol Batalkan hanya muncul untuk status `Menunggu`.
3. **`Member/Katalog`:** Unit `NSW-01` menampilkan `"Dipakai · kembali 05 Des"` (tanpa nama peminjam). Tombol `"Ajukan Booking"` tetap satu.
4. **`Member/Beranda` (+ varian baru `Member/Beranda/BawaPulang`):**
   - Perbarui kartu ketersediaan unit menjadi `"2 bilik siap dipakai (0 VIP · 2 Reguler)"`. Sesi demo Raka Pratama tetap `Di Tempat` tanpa Stepper/jaminan.
   - Varian `Member/Beranda/BawaPulang` (demo Kevin `MBR-009`, `BKG-20260406`): Badge `Berjalan` + `Bawa Pulang`, unit `NSW-01 · Nintendo Switch OLED · Bilik 07`, `Info/BatasKembali` `"Sab, 05 Des 2026 · 10:00 WIB"` (sisa `19:40:00`), jaminan `KTP · •••• •••• •••• 0003 · Ditahan`, teks peringatan tepat waktu, dan tautan `"Lihat detail"` menuju `Member/BookingSaya/Detail-BawaPulang`. Tambahkan `Badge/JenisSewa` di daftar `"3 booking terakhir"`.

---

## TAHAP 5 — STATE & PROTOTYPE
1. Tambahkan Empty State untuk panel `"Menunggu Jaminan"` (`"Tidak ada booking yang menunggu jaminan"`) dan filter `Bawa Pulang` di `Booking/List` (`"Belum ada sewa bawa pulang pada periode ini"`).
2. **Prototipe Flow Admin:** `Booking/List → Modal-Buat-BawaPulang → (toast) → Modal-SerahUnit (BKG-20260407) → List-BawaPulang (Berjalan) → Perpanjangan/BawaPulang → Modal-TerimaKembali (Kembalikan) → (toast) → List` + cabang kedua `Modal-TerimaKembali (Sita/Hangus)`.
3. **Prototipe Flow Member:** `AjukanBooking/BawaPulang → Konfirmasi → BookingSaya → Detail-BawaPulang` + `Beranda/BawaPulang → Detail-BawaPulang`.
4. Sambungkan seluruh frame baru ke navigasi dan periksa agar tidak ada tautan mati.

---

## TAHAP 6 — VERIFIKASI AKHIR
Setelah semua tahap selesai, laporkan verifikasi hitung dan checklist berikut:
- `BKG-20260406`: `24 × 12.000 = Rp 288.000`
- `BKG-20260407` (estimasi): `48 × 10.000 = Rp 480.000`
- `BKG-20260380`: `14 × 12.000 + 12.000 = Rp 180.000`
- `BKG-20260375`: `10 × 10.000 = Rp 100.000`
- Omzet Bawa Pulang: `180.000 + 100.000 = Rp 280.000` | Omzet Di Tempat: `Rp 3.540.000` | Total: `Rp 3.820.000`
- Okupansi: `5 ÷ 8 = 62,5% → 63%` | Tab status: `5 + 3 + 3 + 1 = 12`
- Pastikan seluruh aturan bisnis 0.3, larangan 0.2, masking nomor identitas member, serta kesesuaian penuh dengan `ERD_Rental_Konsol_Game_v2.png` terpenuhi.

**Instruksi Eksekusi:**
Mulai kerjakan dari **Tahap 1** terlebih dahulu. Sebelum memodifikasi kanvas, tuliskan ringkasan 5 baris rencana kerja untuk Tahap 1, lalu langsung eksekusi di FigCraft.