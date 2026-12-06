# Frontend Sub-PRD: Sistem Informasi Rental Konsol Game

* **Konteks:** Spesifikasi Antarmuka Web (*Server-Side Rendered*) untuk Project UAS — Sistem Rental Konsol Game.
* **Stack & Target Eksekusi:** Spring Boot `4.2.0` (`rent.console`) + **Thymeleaf** (`src/main/resources/templates/`) + HTML5/CSS3 (**Bootstrap 5** via CDN) + Vanilla JS minimal.
* **Prinsip Utama:** Seluruh tampilan, input formulir, label, dan interaksi UI wajib terikat 100% pada 6 tabel database kanonik tanpa menambah entitas atau fitur di luar cakupan.

---

## 1. Gambaran Sistem & Pengalaman Pengguna (UX)

Aplikasi ini adalah **Antarmuka Operasional Kasir/Admin Rental Konsol Game** yang langsung terbuka ke halaman utama tanpa layar *login*.
* **Tata Letak Global (`layout.html`):** Menggunakan *sidebar* atau *top navbar* persisten dengan 4 kelompok navigasi:
  1. **Dashboard** (`/`)
  2. **Data Master:** Member (`/members`), Unit Konsol (`/units`), Katalog Game (`/games`)
  3. **Transaksi:** Booking & Sesi (`/bookings`), Jaminan Sewa (`/jaminan`), Perpanjangan (`/extend`)
  4. **Laporan:** Pendapatan & Denda (`/reports/revenue`), Inventaris & Game (`/reports/inventory`)
* **Umpan Balik Visual:** Menampilkan notifikasi *alert* (sukses/gagal dari Spring `RedirectAttributes`), *badge* warna untuk status (`Tersedia`/`Menunggu`/`Dikembalikan` = hijau/biru, `Dipakai`/`Berjalan`/`Ditahan` = kuning/oranye, `Maintenance`/`Batal`/`Disita/Hangus` = merah), serta format mata uang **Rupiah (`Rp`)** dan format waktu lokal.

---

## 2. Peta Halaman & Fitur Wajib Ada (*In-Scope*)

### A. Dashboard Operasional (`/`)
* **Kartu Ringkasan Unit:** Jumlah unit berstatus `Tersedia`, `Dipakai`, dan `Maintenance` secara *real-time*.
* **Tabel Sesi Aktif & Terjadwal Hari Ini:** Menampilkan daftar booking berstatus `Berjalan` (lengkap dengan batas waktu selesai efektif dan hitung mundur/indikator *overtime*) serta daftar booking berstatus `Menunggu` hari ini dengan tombol aksi cepat (**Check-In** / **Check-Out**).

### B. Modul Data Master (CRUD)
1. **Manajemen Member (`/members`):**
   * **Tabel:** `id_member`, `nama_lengkap`, `no_hp`, `email`, `alamat`, `tgl_daftar`, tombol Ubah & Hapus.
   * **Form Input:** `id_member` (`maxlength="10"`, *required*), `nama_lengkap` (`maxlength="100"`, *required*), `no_hp` (`maxlength="15"`, *required*), `email` (`type="email"`, `maxlength="100"`, *optional*), `alamat` (`textarea`, *optional*), `tgl_daftar` (`type="date"`, *required*).
2. **Manajemen Unit Konsol & Bilik (`/units`):**
   * **Tabel:** `id_unit`, `nama_konsol`, `nomor_bilik`, `tipe_bilik`, `tarif_per_jam` (Rp), `jumlah_stik_bawaan`, `status_unit`, tombol Ubah & Hapus.
   * **Form Input:** `id_unit` (`maxlength="10"`, *required*), `nama_konsol` (`maxlength="50"`, *required*), `nomor_bilik` (`maxlength="20"`, *required*), `tipe_bilik` (`select`: `'Reguler'`, `'VIP'`, *required*), `tarif_per_jam` (`type="number"`, `min="1"`, *required*), `jumlah_stik_bawaan` (`type="number"`, `min="0"`, *required*), `status_unit` (`select`: `'Tersedia'`, `'Dipakai'`, `'Maintenance'`, default `'Tersedia'`).
3. **Manajemen Katalog Game (`/games`):**
   * **Tabel:** `id_game`, Unit Konsol (`id_unit` + `nama_konsol` + `nomor_bilik`), `judul_game`, `genre`, `rating_usia`, tombol Ubah & Hapus (mendukung filter berdasarkan unit).
   * **Form Input:** `id_game` (`maxlength="10"`, *required*), `id_unit` (`select` dari master unit, *required*), `judul_game` (`maxlength="100"`, *required*), `genre` (`maxlength="50"`, *required*), `rating_usia` (`maxlength="10"`, *required*).

### C. Modul Transaksi Operasional
4. **Booking & Sesi Bermain (`/bookings`):**
   * **Form Buat Booking Baru:** `id_booking` (`maxlength="12"`, *required*), `id_member` (`select`, *required*), `id_unit` (`select` hanya menampilkan/mengizinkan unit non-`Maintenance` beserta info `tarif_per_jam` saat ini, *required*), `tgl_main` (`type="date"`, *required*), `jam_mulai` (`type="time"`, *required*), `durasi_jam` (`type="number"`, `min="1"`, *required*), `jumlah_stik_tambahan` (`type="number"`, `min="0"`, default `0`), `biaya_stik_tambahan` (`type="number"`, `min="0"`, default `0`), dan pratinjau otomatis **Estimasi Biaya Sewa Dasar** (`durasi_jam * tarif_per_jam`) serta **Jadwal Selesai Awal**.
   * **Tabel & Panel Detail Transaksi:** Menampilkan seluruh kolom transaksi ditambah nilai turunan (**Biaya Sewa Dasar**, **Total Perpanjangan**, **Batas Selesai Efektif**, dan **Total Tagihan Sesi**).
   * **Aksi Siklus Status per Baris:**
     * Status `Menunggu`: Tombol **Check-In** (mengubah ke `Berjalan`) dan tombol **Batalkan** (`Batal`).
     * Status `Berjalan`: Tombol **Tambah Durasi** (mengarah ke form perpanjangan), tombol **Kelola Jaminan**, dan modal/form **Check-Out & Pembayaran** (input `denda_overtime` `min="0"`, `metode_bayar` `select`: `'Tunai'`, `'QRIS'`, `'Transfer Bank'`, dan konfirmasi `waktu_bayar`).
5. **Pengelolaan Jaminan Sewa (`/jaminan` atau terintegrasi di detail booking):**
   * **Form Input Jaminan:** `id_jaminan` (`maxlength="12"`, *required*), `id_booking` (`select` booking aktif/menunggu, *required*), `jenis_jaminan` (`select`: `'KTP'`, `'SIM'`, `'Kartu Pelajar/KTM'`, `'Deposit Tunai'`, *required*).
   * **Logika UI Kondisional Wajib (Vanilla JS):**
     * Saat `jenis_jaminan` = `'Deposit Tunai'`: tampilkan & wajibkan input `nominal_deposit` (`type="number"`, `min="1"`), sembunyikan serta kosongkan input `nomor_identitas`.
     * Saat `jenis_jaminan` = `'KTP'` / `'SIM'` / `'Kartu Pelajar/KTM'`: tampilkan & wajibkan input `nomor_identitas` (`maxlength="30"`), sembunyikan serta kosongkan input `nominal_deposit`.
   * **Aksi Status Jaminan:** Tombol **Kembalikan** (mengisi `waktu_ambil_balik`, status menjadi `'Dikembalikan'`) dan tombol **Sita / Hangus** (status menjadi `'Disita/Hangus'`) untuk jaminan berstatus `'Ditahan'`.
6. **Perpanjangan Durasi Sewa (`/extend` atau terintegrasi di detail booking):**
   * **Form Input:** `id_perpanjangan` (`maxlength="12"`, *required*), `id_booking` (`select` khusus booking berstatus `'Berjalan'`, *required*), `tambahan_durasi` (`type="number"`, `min="1"`, *required*), `biaya_perpanjangan` (`type="number"`, `min="0"`, *required*), `metode_bayar` (`select`: `'Tunai'`, `'QRIS'`, `'Transfer Bank'`, *required*), serta tampilan info *read-only* **Batas Kembali Lama** dan pratinjau **Batas Kembali Baru** (`batas_kembali_lama + tambahan_durasi`).
   * **Tabel Riwayat Perpanjangan:** Menampilkan `id_perpanjangan`, `id_booking`, `waktu_pengajuan`, `tambahan_durasi`, `biaya_perpanjangan`, `metode_bayar`, `batas_kembali_lama`, dan `batas_kembali_baru`.

### D. Modul Pelaporan Wajib (Output UAS)
7. **Laporan Pendapatan Rental & Denda per Periode (`/reports/revenue`):**
   * **Filter:** Rentang tanggal (`startDate` s.d. `endDate`, dengan tombol pintas *Hari Ini* dan *Bulan Ini*) + tombol **Cetak Laporan** (`window.print()`).
   * **Ringkasan 4 Komponen Pemasukan (hanya transaksi `Selesai`):**
     1. Total Pendapatan Sewa Dasar (`durasi_jam * tarif_per_jam_saat_booking`)
     2. Total Pendapatan Perpanjangan (`biaya_perpanjangan`)
     3. Total Pemasukan Denda Overtime (`denda_overtime`)
     4. Total Pemasukan Ekstra Stik (`biaya_stik_tambahan`)
     * *Plus* Kartu **Grand Total Pemasukan Periode**.
   * **Tabel Rekap Segmentasi:** Rekap omzet per `tipe_bilik` (`VIP` vs `Reguler`) dan rekap omzet per unit konsol (`id_unit`, `nama_konsol`, `nomor_bilik`, total jam terpakai, total omzet).
8. **Laporan Inventaris Unit Konsol & Katalog Game Terinstal (`/reports/inventory`):**
   * **Filter:** Filter opsional berdasarkan `status_unit` (`Semua`, `Tersedia`, `Dipakai`, `Maintenance`) dan `tipe_bilik` (`Semua`, `Reguler`, `VIP`) + tombol **Cetak Laporan** (`window.print()`).
   * **Tampilan Data:** Daftar seluruh unit dari `tb_unit_konsol` (`id_unit`, `nama_konsol`, `nomor_bilik`, `tipe_bilik`, `tarif_per_jam`, `jumlah_stik_bawaan`, `status_unit`) yang menampilkan daftar game terinstal (`judul_game`, `genre`, `rating_usia`) pada tiap unit (termasuk keterangan *"Belum ada game terdaftar"* jika unit belum memiliki data di `tb_katalog_game`).

---

## 3. Batasan Larangan Frontend (*Out-of-Scope*)

AI Agent **dilarang membuat elemen UI, halaman, atau komponen** untuk fitur-fitur berikut:
1. **Halaman Autentikasi & Profil User:** Tidak ada halaman `/login`, `/register`, `/forgot-password`, tombol *Logout*, atau menu manajemen akun/role admin.
2. **Halaman Publik / Self-Booking Pelanggan:** Tidak ada halaman katalog publik untuk pelanggan memesan sendiri, form unggah bukti transfer, atau input kode OTP.
3. **UI Pembayaran Otomatis & Promo:** Tidak ada tampilan QR Code dinamis *payment gateway*, input kode *voucher*/diskon, kalkulasi poin loyalitas, atau opsi split-bill.
4. **Modul F&B / Kasir Tambahan:** Tidak ada menu penjualan makanan/minuman, keranjang belanja (*cart*), atau stok barang non-konsol.
5. **Kontrol IoT & Notifikasi Eksternal:** Tidak ada tombol *remote power off* TV/konsol, tombol kirim tagihan WhatsApp/Email, maupun *widget* chat.
6. **Input Manual Kolom Turunan:** Tidak boleh ada *input field* yang mengirimkan `total_tagihan` atau `jadwal_selesai` ke *backend* untuk disimpan ke database (hanya boleh ditampilkan sebagai teks kalkulasi *read-only*).

---

## 4. Guardrail Teknis Pembuatan Template & Form

* **Validasi Atribut HTML Wajib:** Setiap `<input>` teks wajib mencantumkan `maxlength` persis sesuai batas kolom MySQL (`10`, `12`, `15`, `20`, `30`, `50`, `100`) agar pengguna tidak dapat mengetik melebihi kapasitas database.
* **Proteksi Penghapusan Data Induk:** Tombol **Hapus** pada tabel `tb_member`, `tb_unit_konsol`, dan `tb_booking_sesi` wajib menyertakan dialog konfirmasi dan dinonaktifkan (*disabled* dengan *tooltip* penjelasan) apabila entitas tersebut sudah memiliki data anak terkait (`ON DELETE RESTRICT`).
* **Dukungan Cetak Bersih (`@media print`):** Kedua halaman laporan (`/reports/revenue` dan `/reports/inventory`) wajib menyertakan aturan CSS `@media print` untuk menyembunyikan *sidebar/navbar* dan tombol filter saat dicetak ke PDF/kertas.