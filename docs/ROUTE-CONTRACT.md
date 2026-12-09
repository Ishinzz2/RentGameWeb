# ROUTE-CONTRACT — Kontrak Rute (otoritatif)

Bagian ini dipindahkan dari `CONTRIBUTING.md` §5.6. Ringkasan tampilan + ukuran HTML ada di
[`ROUTES-AND-UI.md`](ROUTES-AND-UI.md); dokumen ini adalah daftar rute yang mengikat.

---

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
| GET | `/bookings?status=&pilih=` | Booking & Sesi + filter status + Detail Transaksi (`pilih`). Aksi siklus (Check-out, Tambah Durasi, Kelola Jaminan) HANYA di panel Detail Transaksi |
| GET | `/bookings/baru` | Form buat booking |
| POST | `/bookings` | Simpan booking baru (status Menunggu) |
| POST | `/bookings/{id}/serah` | Serah unit / check-in (Menunggu → Berjalan) |
| GET | `/bookings/{id}/terima` | Form terima kembali (check-out) |
| POST | `/bookings/{id}/terima` | Selesaikan check-out (Berjalan → Selesai) |
| POST | `/bookings/{id}/batal` | Batalkan booking berstatus Menunggu |
| GET | `/jaminan?booking=` | Jaminan Sewa (daftar + form + panel menunggu); `booking` memilih baris pada form bila memang ada di daftar sah |
| POST | `/jaminan` | Catat jaminan baru (khusus Bawa Pulang) |
| POST | `/jaminan/{id}/kembalikan` | Tandai jaminan Dikembalikan |
| POST | `/jaminan/{id}/sita` | Tandai jaminan Disita/Hangus |
| GET | `/extend?booking=` | Perpanjangan (riwayat + form); `booking` memilih penyewa Berjalan bila sah, selain itu jatuh ke penyewa pertama |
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
