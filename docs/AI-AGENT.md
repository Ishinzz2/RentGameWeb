# AI-AGENT — Panduan untuk Agent

Bagian ini dipindahkan dari `CONTRIBUTING.md` §6.

---

## 6. Bagian Khusus untuk AI Agent

Baca bagian ini sebelum mengubah apa pun.

1. **Baca dulu, tulis kemudian.** Mulai dari `INDEX.md` (peta baca + perkiraan
   token) dan `STATE-OF-BUILD.md` (kondisi terverifikasi). Sebelum mengubah file,
   baca isinya. Jangan menebak nama method, nama kolom, atau id elemen.
2. **Jangan menambah library baru** tanpa persetujuan. Stack sudah dikunci:
   Spring Boot 4.2.0, Bootstrap 5.3.9 (Sass), Tailwind 4.3.5, MySQL 9.4.
3. **Jangan mengubah `ddl-auto`.** Skema dikelola `database/*.sql`.
4. **Jangan menyunting `backend/app/src/main/resources/static/**`.** Sumber ada di
   `frontend/`; jalankan `npm run build`.
5. **Jangan membuat angka statis di template.** Semua angka berasal dari service yang
   membaca database. Jika data belum ada di seed, tulis di `SEED-NOTES.md` sebagai
   terbuka — jangan dikarang.
6. **Jangan menambah entitas/tabel.** Enam tabel kanonik bersifat final.
7. **Setelah mengubah aturan, struktur, atau alur:** perbarui dokumen terkait di
   `docs/` **dan** tambahkan satu baris di `docs/HISTORY.md`, pada perubahan yang sama. Ini gate, bukan kesopanan.
8. **Verifikasi dengan bukti nyata** (output build, status HTTP, isi HTML/DB), bukan
   asumsi. Laporkan blocker apa adanya.
9. **Bahasa Indonesia** untuk seluruh dokumentasi dan komentar yang ditulis.
10. **Dokumentasi ikut berubah bersama kode.** Jika perilaku, rute, token, skema, atau
    angka data berubah, perbarui `STATE-OF-BUILD.md` / `ROUTES-AND-UI.md`
    pada commit yang sama. Angka di dokumen **wajib** bisa direproduksi dengan perintah
    di §9 dokumen tersebut; bila berbeda, perintah yang menang.
11. **Jangan percaya angka dokumen tanpa ukur ulang.** Tiga klaim pernah usang
    (rute cetak, jumlah test, rekap VIP). Ukur dulu, baru tulis.

---
