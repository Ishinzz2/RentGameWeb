# Neon Booth

Sistem informasi rental konsol game: satu aplikasi untuk kasir dan penyewa.

- **Dashboard kasir** — data member, unit konsol, katalog game, booking & sesi, jaminan,
  perpanjangan, laporan pendapatan dan inventaris (termasuk versi cetak A4).
- **Portal penyewa** — pilih nama, lihat unit dan game yang tersedia, ajukan booking,
  pantau sisa waktu, dan batalkan booking yang masih menunggu.

Dibangun dengan Spring Boot (Java 25) + Thymeleaf + Thymeleaf templates, gaya Bootstrap 5
(Sass) dan Tailwind, database MySQL. Semua aset (font, CSS, JS) sudah dibundel di repo —
tidak ada CDN dan tidak perlu koneksi internet untuk memakainya.

---

## Menjalankan dalam 3 langkah

1. Buka **Laragon**, klik **Start All** (yang dipakai hanya MySQL; Apache tidak diperlukan).
2. Klik dua kali **`jalankan.bat`** di folder proyek.
3. Browser terbuka otomatis di <http://localhost:8080>.

Saat pertama kali dijalankan, skrip mengunduh JDK 25 dan Maven ke folder `.tools/`
(sekitar 200 MB, butuh internet **sekali saja**), membuat database beserta data contoh,
lalu membangun dan menjalankan aplikasi. Semua yang diunduh disimpan di dalam folder
proyek, jadi tidak ada yang tertanam di `Program Files` atau registry.

Butuh Windows 10/11 dan sudah ada `tar` + `curl` (bawaan Windows 10 ke atas).
Rincian skrip dan opsi lain: [`docs/PORTABLE-SETUP.md`](docs/PORTABLE-SETUP.md).

### Opsi `jalankan.bat`

| Perintah | Efek |
|---|---|
| `jalankan.bat` | siapkan (bila perlu), build bila perlu, jalankan, buka browser |
| `jalankan.bat -ResetDb` | buat ulang database dari `database/*.sql` — **menghapus data lama** |
| `jalankan.bat -Rebuild` | paksa build ulang backend |
| `jalankan.bat -NoBrowser` | jalankan tanpa membuka browser |
| `jalankan.bat -Stop` | hentikan aplikasi yang sedang berjalan di port 8080 |

---

## Masuk ke aplikasi

| Peran | Halaman | Kredensial awal |
|---|---|---|
| Admin | `/masuk/staf` | `admin` / `admin123` |
| Kasir | `/masuk/staf` | `kasir1` / `kasir123` |
| Member | `/member` | pilih nama dari daftar (tanpa kata sandi) |

Akun karyawan dikelola di menu **Data Karyawan** — ganti kata sandi seed sebelum dipakai
sungguhan. Kata sandi disimpan sebagai hash PBKDF2, bukan teks biasa.

---

## Halaman yang tersedia

| Rute | Isi |
|---|---|
| `/` | Dashboard operasional: KPI, okupansi, sesi berjalan, keterlambatan |
| `/members` | Data member + pencarian ID/nama |
| `/units` | Unit konsol (tampilan grid bilik dan tabel) |
| `/games` | Katalog game per unit + 5 filter |
| `/bookings` | Booking & sesi, panel detail transaksi, check-in/check-out |
| `/bookings/baru` | Form buat booking |
| `/jaminan` | Jaminan sewa (catat, kembalikan, sita) |
| `/extend` | Perpanjangan sewa |
| `/reports/revenue` | Laporan pendapatan & denda + periode + versi cetak |
| `/reports/inventory` | Laporan inventaris & katalog + versi cetak |
| `/karyawan` | Data karyawan (akun admin/kasir) |
| `/masuk`, `/member` | Pintu masuk staf dan portal penyewa |

Daftar rute lengkap termasuk POST: [`docs/ROUTE-CONTRACT.md`](docs/ROUTE-CONTRACT.md).

---

## Struktur folder

```
RentGameWeb/
├─ jalankan.bat          mulai aplikasi (setup otomatis)
├─ scripts/portable/     skrip PowerShell yang dipanggil jalankan.bat
├─ backend/
│  ├─ core/              entity JPA, repository, service, DTO, utilitas
│  └─ app/               controller, template Thymeleaf, aset statis hasil build
├─ frontend/             SUMBER gaya (Sass/Tailwind) dan JS
├─ database/             01-schema.sql (DDL + trigger), 02-seed.sql
├─ docs/                 dokumentasi teknis
└─ .tools/               dibuat otomatis: JDK, Maven, cache Maven (tidak di-commit)
```

`backend/app/src/main/resources/static/**` adalah hasil build dari `frontend/`.
Kalau mengubah tampilan, sunting di `frontend/` lalu jalankan `npm run build`.

---

## Untuk pengembang

```bash
cd frontend && npm ci && npm run build          # aset (sekali, dan setiap CSS/JS berubah)
cd ../backend && mvn -B -pl app -am test        # 74 test: 19 core + 55 app
cd ../frontend && npm run verify                # ESLint + Stylelint + build
```

- Alur kerja dan aturan kontribusi: [`CONTRIBUTING.md`](CONTRIBUTING.md)
- Peta membaca codebase: [`docs/INDEX.md`](docs/INDEX.md)
- Arsitektur & alasan desain: [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md)
- Skema database: [`docs/DATABASE.md`](docs/DATABASE.md)

---

## Catatan

- **Tidak ada payment gateway, OTP, atau notifikasi WhatsApp/email.** Pembayaran dicatat
  manual oleh kasir saat check-out.
- **Bawa Pulang dijaga dua lapis:** trigger MySQL dan aturan di service. Unit tidak bisa
  diserahkan sebelum jaminan dicatat.
- Angka pendapatan mengikuti data contoh: 11 sesi sah, total **Rp 1.390.000**.
- Detail kondisi versi ini: [`docs/STATE-OF-BUILD.md`](docs/STATE-OF-BUILD.md).
