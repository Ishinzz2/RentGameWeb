# INDEX — Peta Baca Codebase

Tujuan dokumen ini: **paham codebase tanpa membaca seluruh sumber.**
Baca berurutan dari atas; berhenti begitu pertanyaanmu terjawab.

Perkiraan token dihitung dari ukuran berkas nyata (~4 karakter/token), bukan tebakan.

---

## 1. Kalau baru pertama kali: mulai dari sini

| # | Berkas | ~Token | Menjawab |
|---|---|---|---|
| 0 | [`../README.md`](../README.md) | ~1.2k | Aplikasi apa ini, cara menjalankan (3 langkah), akun awal |
| 0b | [`PORTABLE-SETUP.md`](PORTABLE-SETUP.md) | ~1.7k | Cara menjalankan tanpa memasang JDK/Maven/Node (Windows) |
| 0c | [`STATE-OF-BUILD.md`](STATE-OF-BUILD.md) | ~1.6k | Kondisi **sekarang**: versi, gate, angka DB/UI, batasan jujur |

---

## 2. Dokumen teknis (urut sesuai kebutuhan)

| # | Berkas | ~Token | Isinya |
|---|---|---|---|
| 1 | [`STRUCTURE.md`](STRUCTURE.md) | ~0.9k | Struktur folder + siapa boleh mengubah apa |
| 2 | [`ARCHITECTURE.md`](ARCHITECTURE.md) | ~1.5k | Mengapa modular, alur satu request, `open-in-view: false` |
| 3 | [`DATABASE.md`](DATABASE.md) | ~1.2k | Skema v5, perubahan yang mengikat, trigger, nilai turunan |
| 4 | [`CODEBASE-MAP.md`](CODEBASE-MAP.md) | ~2.2k | Berkas mana memegang peran apa (paket, service, template, CSS) |
| 5 | [`ROUTE-CONTRACT.md`](ROUTE-CONTRACT.md) | ~1.5k | Daftar rute GET/POST yang mengikat |
| 6 | [`ROUTES-AND-UI.md`](ROUTES-AND-UI.md) | ~2.8k | Rute + view + model attribute + hook `data-*` + fakta UI terukur |
| 7 | [`CODE-STANDARDS.md`](CODE-STANDARDS.md) | ~4.7k | Standar Java, Thymeleaf, CSS (4 lapis), JS, kontrol kanonik |
| 8 | [`DESIGN-TOKENS.md`](DESIGN-TOKENS.md) | ~2.2k | Token warna, permukaan, jarak, gerak, skala kontrol |
| 9 | [`TESTING.md`](TESTING.md) | ~0.6k | Cakupan test, aturan `standaloneSetup`, pipeline CI |
| 10 | [`RUNBOOK.md`](RUNBOOK.md) | ~1.6k | Perintah build/jalan/verifikasi + jebakan yang sudah terbukti |
| 11 | [`SCHEMA-NOTES.md`](SCHEMA-NOTES.md) | ~1.2k | Penyesuaian nullability P1–P3, risiko |
| 12 | [`SEED-NOTES.md`](SEED-NOTES.md) | ~1.7k | Isi seed, sumber tiap angka, deviasi sadar |
| 13 | [`AI-AGENT.md`](AI-AGENT.md) | ~0.5k | Aturan khusus agent (larangan, urutan kerja) |
| 14 | [`OUT-OF-SCOPE.md`](OUT-OF-SCOPE.md) | ~0.2k | Yang sengaja tidak dibangun |
| 15 | [`HISTORY.md`](HISTORY.md) | ~2.2k | Riwayat perubahan proyek |
| 16 | [`../CONTRIBUTING.md`](../CONTRIBUTING.md) | ~1.8k | Alur branch, format commit, gate wajib, DoD |

Total jalur baca penuh ≈ **25k token** — dibanding membaca seluruh sumber
(≈ 90k token: 5.3k baris Java + 3.4k template + 4.6k CSS + skema/seed), ini ~3.5x lebih hemat.

---

## 3. "Saya mau mengubah X — baca apa?"

| Kebutuhan | Baca ini | Berkas yang disentuh |
|---|---|---|
| Menjalankan di komputer baru | `PORTABLE-SETUP.md` | `jalankan.bat`, `scripts/portable/jalankan.ps1` |
| Tambah/ubah halaman | `ROUTE-CONTRACT.md` + `ROUTES-AND-UI.md` §1–2 | `app/web/*Controller.java`, `templates/*.html` |
| Ubah warna / permukaan | `DESIGN-TOKENS.md` §1–2 | `frontend/src/styles/tokens.css` |
| Ubah ukuran tombol/ikon | `DESIGN-TOKENS.md` §7 + `CODE-STANDARDS.md` §4.3 | `frontend/src/styles/controls.css` |
| Ubah sidebar / topbar | `CODE-STANDARDS.md` §4.3 (sidebar statis) | `frontend/src/styles/sidebar-floating.css` |
| Ubah perilaku interaktif | `ROUTES-AND-UI.md` §4 (kontrak `data-*`) | `frontend/assets/js/app.js` |
| Ubah aturan bisnis | `ARCHITECTURE.md` §5–6 + `DATABASE.md` §3 | `core/service/*`, `core/support/Perhitungan.java` |
| Ubah skema database | `DATABASE.md` + `SCHEMA-NOTES.md` | `database/01-schema.sql` + `02-seed.sql` |
| Ubah angka seed | `SEED-NOTES.md` §1–4 | `database/02-seed.sql` |
| Tambah test | `TESTING.md` | `backend/*/src/test/java/...` |
| Ubah pipeline CI | `TESTING.md` §3 | `.github/workflows/ci.yml` |

---

## 4. Fakta yang paling sering ditanyakan

| Pertanyaan | Jawaban | Sumber |
|---|---|---|
| Berapa test? | **74** = 19 core + 55 app | `STATE-OF-BUILD.md` §3 |
| Berapa rute GET halaman? | **17** (semua `200`) | `ROUTES-AND-UI.md` §1 |
| Berapa tabel? | **9** tabel + **6** trigger | `DATABASE.md` §1 |
| Apakah ada login berkata sandi? | **Staf: ya** (`/masuk/staf`, PBKDF2 di `tb_karyawan`). **Member: tidak** — pilih nama dari daftar | `DATABASE.md` §2 |
| Nilai turunan disimpan? | **Tidak** — field `@Transient` | `ARCHITECTURE.md` §5 |
| Berapa pendapatan di laporan? | **Rp 1.390.000** (11 sesi, 113 jam) | `STATE-OF-BUILD.md` §5 |
| Kenapa `-am` wajib di Maven? | Tanpa itu modul `core` tidak dibangun | `TESTING.md` §2 |
| Kenapa `static/` tidak boleh disunting? | Itu hasil build dari `frontend/` | `STRUCTURE.md` §1 |

---

## 5. Peringatan untuk agent

1. **`backend/app/src/main/resources/static/**` adalah hasil build.** Menyuntingnya
   akan tertimpa `npm run build`. Sumber ada di `frontend/`.
2. **`figma JAVA/`, `*.fig`, `*.figcraft` bersifat READ-ONLY.** Desain adalah acuan rasa
   visual, bukan target 1:1 (keputusan pemilik proyek).
3. **Dokumentasi ikut berubah.** Setiap perubahan aturan/struktur/alur/skema/rute/token
   wajib disertai pembaruan dokumen terkait di `docs/` **dan** satu baris di
   [`HISTORY.md`](HISTORY.md), pada commit yang sama.
4. **Jangan percaya angka di dokumen lama tanpa cek.** Ukur ulang; beberapa klaim
   pernah usang dan sudah dikoreksi (lihat `HISTORY.md`).
