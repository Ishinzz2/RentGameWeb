# ROUTES-AND-UI — Kontrak Rute, View, Model & Hook Interaksi

Sumber fakta: anotasi controller nyata + HTML yang dirender server pada **2026-12-08**
(`main` @ `6072800`, server PID 3284, `http://localhost:8080`).
Tidak ada rute atau atribut yang ditulis tanpa diverifikasi.

---

## 1. Rute GET halaman (14 — semuanya `200` terukur)

| # | Rute | `view` | Judul `<title>` terukur | `<h1>` | Baris tabel |
|---|---|---|---|---|---|
| 1 | `/` | `dashboard` | Dashboard Operasional · Neon Booth | Dashboard Operasional | 10 |
| 2 | `/members` | `member` | Data Member · Neon Booth | Data Member | 9 |
| 3 | `/units` | `unit` | Unit Konsol · Neon Booth | Unit Konsol | 9 |
| 4 | `/games` | `game` | Katalog Game · Neon Booth | Katalog Game | 6 |
| 5 | `/bookings` | `booking` | Booking & Sesi · Neon Booth | Booking & Sesi | 13 |
| 6 | `/bookings/baru` | `booking-form` | Buat Booking Baru · Neon Booth | Buat Booking Baru | 0 |
| 7 | `/jaminan` | `jaminan` | Jaminan Sewa · Neon Booth | Jaminan Sewa | 6 |
| 8 | `/extend` | `extend` | Perpanjangan · Neon Booth | Perpanjangan | 2 |
| 9 | `/reports/revenue` | `revenue` | Laporan Pendapatan · Neon Booth | Laporan Pendapatan & Denda | 7 |
| 10 | `/reports/inventory` | `inventory` | Laporan Inventaris · Neon Booth | Laporan Inventaris & Game | 15 |
| 11 | `/reports/revenue/cetak` | `revenue-cetak` | Cetak Laporan Pendapatan · Neon Booth | Laporan Pendapatan Rental & Denda | 7 |
| 12 | `/reports/inventory/cetak` | `inventory-cetak` | Cetak Laporan Inventaris · Neon Booth | Laporan Inventaris Unit & Katalog Game | 15 |
| 13 | `/masuk` | `masuk` | Pilih Peran · Neon Booth | — (kartu peran) | 0 |
| 14 | `/masuk/staf` | `masuk-staf` | Masuk Staf · Neon Booth | — (form login) | 0 |
| 15 | `/karyawan` | `karyawan` | Data Karyawan · Neon Booth | Data Karyawan | 3 |
| 16 | `/karyawan/baru` | `karyawan-form` | Tambah Karyawan · Neon Booth | Tambah Karyawan | 0 |
| 17 | `/member` | `member-masuk` | Pilih Peran · Neon Booth | — (kartu peran) | 0 |

Ukuran HTML terukur (byte, build v5 berjalan di `:8080`): `/` 18.886 · `/members` 15.267 ·
`/members/baru` 8.325 · `/units` 25.951 · `/games` 12.324 · `/bookings` 22.819 ·
`/bookings/baru` 11.265 · `/jaminan` 13.820 · `/extend` 11.008 · `/reports/revenue` 14.151 ·
`/reports/inventory` 13.268 · `/reports/revenue/cetak` 7.367 · `/reports/inventory/cetak` 7.657 ·
`/karyawan` 10.736 · `/karyawan/baru` 9.314 · `/masuk` 1.994 · `/masuk/staf` 1.801 · `/member` 3.242.

**Catatan penting:** `/booking-form` dan `/booking-terima` **tidak ada** (404). Rute
form booking adalah **`/bookings/baru`** dan form check-out adalah
**`/bookings/{id}/terima`**. Kesalahan ini pernah menghasilkan audit palsu — jangan
mengulang.

---

## 2. Rute tulis (22 `@PostMapping`) + aturan

| Method | Rute | Efek | Redirect |
|---|---|---|---|
| POST | `/members` | buat member | `/members` |
| POST | `/members/{id}` | ubah member (ID dari URL, bukan body) | `/members` |
| POST | `/members/{id}/hapus` | hapus (ditolak FK → flash `gagal`) | `/members` |
| POST | `/units` | buat unit | `/units` |
| POST | `/units/{id}` | ubah unit | `/units` |
| POST | `/units/{id}/hapus` | hapus unit | `/units` |
| POST | `/games` | buat game | `/games` |
| POST | `/games/{id}` | ubah game | `/games` |
| POST | `/games/{id}/hapus` | hapus game | `/games` |
| POST | `/bookings` | buat booking (status `Menunggu`) | `/bookings` |
| POST | `/bookings/{id}/serah` | check-in `Menunggu → Berjalan` | `/bookings` |
| POST | `/bookings/{id}/terima` | check-out `Berjalan → Selesai` | `/bookings` |
| POST | `/bookings/{id}/batal` | batal (`Menunggu` saja) | `/bookings` |
| POST | `/jaminan` | catat jaminan (Bawa Pulang saja) | `/jaminan` |
| POST | `/jaminan/{id}/kembalikan` | `Ditahan → Dikembalikan` | `/jaminan` |
| POST | `/jaminan/{id}/sita` | `Ditahan → Disita/Hangus` | `/jaminan` |
| POST | `/extend` | catat perpanjangan | `/extend` |
| POST | `/member/masuk` | pilih `id_member` dari daftar (tanpa kredensial) → sesi | `/member/beranda` |
| POST | `/member/keluar` | hapus sesi | `/member` |
| POST | `/member/ajukan` | ajukan booking (status `Menunggu`) | `/member/booking` |
| POST | `/member/booking/{id}/batal` | batal milik sendiri | `/member/booking` |
| POST | `/member/profil` | simpan profil | `/member/profil` |

Aturan yang mengikat:

- **ID di URL adalah otoritas.** `POST /members/{id}` memaksa `idMember = {id}` sehingga
  ID tidak bisa dibelokkan lewat body form.
- **Hapus memakai POST.** `GET .../hapus` hanya menampilkan konfirmasi (`hapus.html`).
- Pelanggaran aturan bisnis → `BindingResult` (form) atau flash `gagal` (hapus), bukan 500.
- `GET /extend/{id}/batas` tidak punya view; ia menulis flash lalu redirect `/extend`
  (dipakai untuk menampilkan batas kembali pada dropdown).

---

## 3. Model attribute per halaman (diverifikasi dari controller)

| Rute | View | Atribut model |
|---|---|---|
| `/` | `dashboard` | `ringkasan`, `sekarang`, `menuAktif` |
| `/members` | `member` | `daftar`, `judul`, `menuAktif` |
| `/members/baru` | `member-form` | `form`, `judul`, `aksi`, `menuAktif` |
| `/members/{id}/ubah` | `member-form` | `form`, `judul`, `aksi`, `menuAktif` |
| `/members/{id}/hapus` | `hapus` | `judul`, `pesan`, `rincian`, `aksiHapus`, `aksiBatal`, `menuAktif` |
| `/units` | `unit` | `daftar`, `ringkasan`, `judul`, `menuAktif` |
| `/units/baru`, `/units/{id}/ubah` | `unit-form` | `form`, `judul`, `aksi`, `menuAktif` |
| `/games` | `game` | `daftar`, `judul`, `menuAktif` |
| `/games/baru`, `/games/{id}/ubah` | `game-form` | `form`, `pilihanUnit`, `judul`, `aksi`, `menuAktif` |
| `/bookings` | `booking` | `daftar`, `jumlah*`, `statusAktif`, `sesiBerjalan`, `sekarang`, `menuAktif` |
| `/bookings/baru` | `booking-form` | `form`, `pilihanMember`, `pilihanUnit`, `judul`, `aksi`, `menuAktif` |
| `/bookings/{id}/terima` | `booking-terima` | `form`, `booking`, `jaminanDitahan`, `sewaDasar`, `judul`, `aksi` |
| `/jaminan` | `jaminan` | `form`, `daftar`, `pilihanBooking`, `menungguJaminan`, `menuAktif` |
| `/extend` | `extend` | `form`, `daftar`, `pilihanBooking`, `menuAktif` |
| `/reports/revenue` | `revenue` | `r`, `dicetak`, `menuAktif` |
| `/reports/inventory` | `inventory` | `baris`, `game`, `dicetak`, `menuAktif` |
| `/reports/revenue/cetak` | `revenue-cetak` | `r`, `dicetak` |
| `/reports/inventory/cetak` | `inventory-cetak` | `baris`, `game`, `jumlahUnit`, `jumlahTersedia`, `jumlahDipakai`, `jumlahMaintenance` |
| `/masuk` | `masuk` | `form` |
| `/member` | `member-masuk` | `form`, `judul`, `menuAktif` |
| `/member/beranda` | `member-beranda` | `member`, `sesiAktif`, `unitTersedia`, `jumlahVip`, `jumlahReguler`, `bookingTerakhir` |
| `/member/katalog` | `member-katalog` | `member`, `daftarUnit`, `gamePerUnit`, `judul`, `menuAktif` |
| `/member/ajukan` | `member-ajukan` | `member`, `form`, `pilihanUnit`, `judul`, `menuAktif` |
| `/member/booking` | `member-booking` | `member`, `daftar`, `dipilih`, `judul`, `menuAktif` |
| `/member/profil` | `member-profil` | `member`, `form`, `judul`, `menuAktif` |

**Global** (dari `HomeAdvice`): `tahun`, `hariIni` — tersedia di semua template.

Gerbang sesi portal Member: `SESI_MEMBER = "memberId"`. Bila null, kelima rute M1–M5
kembali `redirect:/member`. Tidak ada RBAC lain — portal ini **bukan** autentikasi.

---

## 4. Kontrak interaksi `data-*` (`frontend/assets/js/app.js`, 412 baris)

JS **tidak** memakai selector kelas sebagai kontrak. Semua perilaku diikat ke atribut.
Daftar lengkap yang benar-benar dibaca skrip (20 hook):

| Atribut | Perilaku |
|---|---|
| `data-aksi="tema"` | balik tema terang/gelap, simpan `localStorage["nb-tema"]`; semua pemicu disinkronkan (portal member punya 2: sidebar + tab mobilebar) |
| `data-aksi="cetak"` | `window.print()` |
| `data-aksi="sidebar"` | mobile: drawer (`body.sidebar-open`); desktop: tidak ada aksi (sidebar statis) |
| `data-batas="ISO"` | hitung mundur sisa waktu; lewat batas → teks `Terlambat +Xj Ym` + `text-danger` |
| `data-cari` / `data-cari-info` | saring baris tabel pada halaman aktif |
| `data-bilik-toggle` / `data-tab-unit` | Grid Bilik vs Tabel |
| `data-filter-tipe` | saring unit per tipe bilik |
| `data-bilik-status` | status aktif Grid Bilik |
| `data-jaminan-jenis` | toggle jenis jaminan |
| `data-jaminan-field="identitas"` | field yang wajib saat KTP/SIM/KTM |
| `data-jaminan-field="deposit"` | field yang wajib saat Deposit Tunai |
| `data-tambah-durasi="12\|24"` | chip yang menambah `#tambahanDurasi` |
| `data-sheet-buka` / `data-sheet-tutup` | bottom sheet detail booking (mobile) |
| `data-tab-booking` / `data-status` | tab status "Booking Saya" |
| `data-toast="ms"` / `data-toast-tutup` | toast auto-dismiss |
| `data-modal-buka="id"` | buka `oknum .nb-scrim[data-modal="id"]` + fokus ke kontrol pertama |
| `.nb-scrim[data-modal]` | panel modal tersembunyi (`display:none`) sampai `is-tampil` dipasang |
| `data-modal-tutup` | tutup modal induk; Escape dan klik di luar dialog juga menutup |
| `.nb-modal__seksi` | kartu domain di dalam modal Check-out (Data Transaksi · Rincian Tagihan Sesi · Pembayaran & Jaminan) |

Aturan perilaku yang sudah diverifikasi di browser (bukan asumsi):

- Toggle jaminan: KTP → `identitas` wajib & `nominalDeposit` dikosongkan; Deposit Tunai
  → kebalikannya. Nilai durasi 1 → chip `+12` menjadi 16 → `+24` menjadi 40.
- Sidebar desktop **statis 248 px** (konsep floating dibatalkan): label selalu tampil,
  konten digeser `--nb-sidebar-w: 276px` (14 + 248 + 14), tidak ada hover-expand maupun
  `localStorage` pin. Ukur ulang: 18/18 label nav utuh, `scrollWidth <= clientWidth`.
- Mobile: drawer tersembunyi `x=-292` → terbuka `x=12` + scrim `rgba(15,23,42,.42)`.
- `prefers-reduced-motion: reduce` mematikan seluruh transisi/animasi lapisan sidebar.

---

## 5. Fakta UI yang diukur (bukan diklaim)

| Metrik | 1440×1024 | 390×844 |
|---|---|---|
| Varian tombol dengan >1 geometri | **0** | **0** |
| Baris aksi dengan aksi utama paling kanan | **15/15** | **15/15** |
| Ikon di luar skala 14/16/18/20/30 | **0** | **0** |
| `stroke-width` ikon | seragam **1.7** | seragam **1.7** |
| Overflow horizontal | **0 halaman** | **0 halaman** |
| Pelanggaran kontras WCAG AA | **0** | **0** |

Tangga ukuran kontrol (`controls.css`, pemilik tunggal):

| Properti | sm | md | lg |
|---|---|---|---|
| tinggi | 32 | 40 | 44 |
| radius | 8 | 10 | 12 |
| padding-x | 12 | 16 | 20 |
| font | 0.78rem | 0.85rem | 0.9rem |
| ikon | 14 | 16 | 18 |

Jarak ikon → label: **8** tombol & kartu peran · **12** nav · **6** chip/segmented/toggle.

---

## 6. Halaman cetak (terisolasi)

`/reports/revenue/cetak` dan `/reports/inventory/cetak` adalah rute **terpisah**, bukan
`window.print()` di halaman laporan.

Terukur pada build berjalan: `.nb-paper` **794×1123 px** padding 48 px, `body` latar
`rgb(238,242,250)`, `.nb-cetak__bar` tampil di layar. Pada `@media print`: `.nb-paper`
menjadi `210mm × 297mm` padding `12mm`, toolbar disembunyikan, sidebar dan topbar
`display: none`, dan `margin/padding` `.nb-main` dikembalikan ke 0.

---

## 7. Kesalahan rute yang pernah terjadi (jangan diulang)

| Gejala | Sebab sebenarnya |
|---|---|
| Audit melaporkan "baris aksi gagal" di `/booking-form` | rute itu **404**; yang diukur halaman error. Rute benar `/bookings/baru` |
| `Circular view path [revenue]` di test | `standaloneSetup` tanpa `setViewResolvers()` |
| Kompilasi `app` gagal "package does not exist" | `mvn -pl app` tanpa `-am` (modul `core` belum dibangun) |
| `curl` 404 saat cek rute | `curl` tanpa `Accept: text/html` pada beberapa jalur; gunakan `-H "Accept: text/html"` |
