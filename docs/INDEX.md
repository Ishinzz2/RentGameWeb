# INDEX — Peta Baca untuk AI Agent

Tujuan dokumen ini: **agent bisa paham codebase tanpa membaca seluruh sumber.**
Baca berurutan dari atas; berhenti begitu pertanyaanmu terjawab.

Perkiraan token dihitung dari ukuran berkas nyata (~4 karakter/token), bukan tebakan.

---

## 1. Urutan baca yang disarankan

| # | Berkas | ~Token | Jawab pertanyaan |
|---|---|---|---|
| 1 | `README.md` | ~2.0k | Apa aplikasinya, stack, cara jalan, gerbang kualitas |
| 2 | `docs/STATE-OF-BUILD.md` | ~2.2k | Kondisi **sekarang**: versi, gate, angka DB/UI, batasan yang jujur |
| 3 | `docs/ROUTES-AND-UI.md` | ~3.0k | Rute apa saja, view apa, model attribute apa, hook `data-*` apa |
| 4 | `docs/CODEBASE-MAP.md` | ~3.0k | Berkas mana memegang peran apa (paket, service, template, CSS) |
| 5 | `CONTRIBUTING.md` §2 + §5.6 + §6 | ~2.5k | Aturan kepemilikan folder, kontrak rute, larangan |
| 6 | `docs/ARCHITECTURE.md` | ~1.4k | Mengapa modular, alur satu request, mengapa `open-in-view: false` |
| 7 | `docs/DESIGN-TOKENS.md` | ~1.7k | Token warna/permukaan/kontrol/ikon |
| 8 | `docs/RUNBOOK.md` | ~1.6k | Perintah build/jalan/verifikasi + jebakan yang sudah terbukti |
| 9 | `docs/SCHEMA-NOTES.md` | ~1.3k | Penyesuaian nullability P1–P3, trigger, risiko |
| 10 | `docs/SEED-NOTES.md` | ~1.8k | Isi seed, sumber tiap angka, deviasi sadar |

Total jalur baca penuh ≈ **20k token** — dibanding membaca seluruh sumber
(≈ 90k token: 3.9k baris Java + 2.9k template + 4.5k CSS + seed/skema), ini ~4.5x lebih hemat.

---

## 2. "Saya mau mengubah X — baca apa?"

| Kebutuhan | Baca ini | Berkas yang disentuh |
|---|---|---|
| Tambah/ubah halaman | `ROUTES-AND-UI.md` §1–2 | `app/web/*Controller.java`, `templates/*.html` |
| Ubah warna / permukaan | `DESIGN-TOKENS.md` §1–2 | `frontend/src/styles/tokens.css` |
| Ubah ukuran/geometri tombol | `DESIGN-TOKENS.md` §7 + `CONTRIBUTING.md` §4.3 | `frontend/src/styles/controls.css` |
| Ubah sidebar / topbar | `CONTRIBUTING.md` §4.3 (Sidebar melayang) | `frontend/src/styles/sidebar-floating.css` |
| Ubah perilaku interaktif | `ROUTES-AND-UI.md` §4 (kontrak `data-*`) | `frontend/assets/js/app.js` |
| Ubah aturan bisnis | `ARCHITECTURE.md` §5–6 + `SCHEMA-NOTES.md` §3 | `core/service/*`, `core/support/Perhitungan.java` |
| Ubah skema database | `SCHEMA-NOTES.md` (seluruh) | `database/01-schema.sql` + `CONTRIBUTING.md` |
| Ubah angka seed | `SEED-NOTES.md` §1–4 | `database/02-seed.sql` |
| Tambah test | `CONTRIBUTING.md` §5.7 | `backend/app/src/test/java/...` |
| Ubah pipeline CI | `CONTRIBUTING.md` §5.7 | `.github/workflows/ci.yml` |

---

## 3. Fakta yang paling sering ditanyakan (jawaban langsung)

| Pertanyaan | Jawaban | Sumber |
|---|---|---|
| Berapa test? | **62** = 19 core + 43 app | `STATE-OF-BUILD.md` §3 |
| Berapa rute GET halaman? | **14** (semua `200`) | `ROUTES-AND-UI.md` §1 |
| Berapa tabel? | **6** kanonik + 3 trigger | `SCHEMA-NOTES.md` |
| Apakah ada login berkata sandi? | **Tidak.** Portal Member memilih `id_member` dari daftar, tanpa HP/sandi/OTP | `README.md` §8 |
| Nilai turunan disimpan? | **Tidak** — 7 field `@Transient` | `ARCHITECTURE.md` §5 |
| Berapa pendapatan di laporan? | **Rp 1.390.000** (11 sesi, 113 jam) | `STATE-OF-BUILD.md` §5 |
| Kenapa `-am` wajib di Maven? | Tanpa itu modul `core` tidak dibangun | `CONTRIBUTING.md` §5.7 |
| Kenapa CSS ada 4 lapis? | Urutan cascade adalah kontrak | `DESIGN-TOKENS.md` §8 |

---

## 4. Peringatan untuk agent

1. **`backend/app/src/main/resources/static/**` adalah hasil build.** Menyuntingnya
   akan tertimpa. Sumber ada di `frontend/`.
2. **`figma JAVA/`, `*.fig`, `*.figcraft` bersifat READ-ONLY.** Desain adalah acuan rasa
   visual, bukan target 1:1 (keputusan operator, `CONTRIBUTING.md` §4.3).
3. **Setiap perubahan yang memengaruhi aturan/struktur/alur/skema/token wajib
   memperbarui `CONTRIBUTING.md` pada commit yang sama.** Ini gate, bukan saran.
4. **Jangan percaya angka di dokumen lama tanpa cek.** Tiga klaim pernah usang
   (rute cetak, jumlah test, rekap VIP) dan sudah dikoreksi pada 2026-12-08 —
   lihat riwayat `CONTRIBUTING.md` §8.
