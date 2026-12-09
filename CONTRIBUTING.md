# Panduan Kontribusi

Dokumen ini hanya mengatur **cara berkontribusi pada kode**: alur branch, format commit,
gerbang pengujian, dan aturan yang tidak boleh dilanggar. Penjelasan teknis (arsitektur,
skema database, standar gaya, kontrak rute, setup portabel) berada di folder `docs/`.

| Yang dicari | Dokumen |
|---|---|
| Peta membaca codebase | [`docs/INDEX.md`](docs/INDEX.md) |
| Struktur folder & siapa boleh mengubah apa | [`docs/STRUCTURE.md`](docs/STRUCTURE.md) |
| Skema database, penyesuaian, trigger | [`docs/DATABASE.md`](docs/DATABASE.md) |
| Standar Java, Thymeleaf, CSS, JS | [`docs/CODE-STANDARDS.md`](docs/CODE-STANDARDS.md) |
| Kontrak rute GET/POST | [`docs/ROUTE-CONTRACT.md`](docs/ROUTE-CONTRACT.md) |
| Test otomatis & pipeline CI | [`docs/TESTING.md`](docs/TESTING.md) |
| Menjalankan tanpa instalasi manual | [`docs/PORTABLE-SETUP.md`](docs/PORTABLE-SETUP.md) |
| Batasan cakupan (yang sengaja tidak dibuat) | [`docs/OUT-OF-SCOPE.md`](docs/OUT-OF-SCOPE.md) |
| Catatan untuk AI agent | [`docs/AI-AGENT.md`](docs/AI-AGENT.md) |
| Riwayat perubahan proyek | [`docs/HISTORY.md`](docs/HISTORY.md) |

---

## 1. Menyiapkan lingkungan

Cara tercepat (tanpa memasang JDK/Maven secara manual): nyalakan MySQL lewat Laragon,
lalu jalankan `jalankan.bat` di root repo. Skrip itu menyiapkan JDK + Maven portabel di
folder `.tools/`, membuat database bila belum ada, membangun backend, dan membuka
`http://localhost:8080`. Rincian: [`docs/PORTABLE-SETUP.md`](docs/PORTABLE-SETUP.md).

Untuk pengembangan penuh (mengubah CSS/JS dan menjalankan test) dibutuhkan juga:

| Komponen | Versi yang dipakai | Untuk |
|---|---|---|
| JDK | 25 (Temurin) | kompilasi backend — `backend/pom.xml` menetapkan `<java.version>25</java.version>` |
| Maven | 3.10.x | build backend (`backend/mvnw` **rusak** di repo ini, jangan dipakai) |
| Node.js + npm | 22 (CI) / 26 (mesin dev) | build aset `frontend/` — minimal Node 20 |
| MySQL | 8/9 (Laragon) | database `db_rental_konsol_game` |

Verifikasi cepat: `java -version`, `mvn -v`, `node -v`, `npm -v`, `mysql --version`.

---

## 2. Alur kerja

1. **Branch dari `main`**, satu topik per branch:
   `feat/<topik>`, `fix/<topik>`, `docs/<topik>`.
2. **Perubahan kecil dan fokus.** Jangan mencampur refactor besar dengan perbaikan bug.
3. **Jalankan gerbang lokal** (bagian 4) sampai hijau.
4. **Commit** dengan format bagian 3.
5. **Merge ke `main`** setelah CI GitHub Actions hijau. Jangan push langsung ke `main`
   bila pekerjaan menyentuh lebih dari satu berkas.

---

## 3. Format pesan commit

Conventional Commits, deskripsi Bahasa Indonesia, satu baris judul maksimal ~72 karakter:

```
<tipe>(<lingkup>): <ringkasan imperatif>

<opsional: alasan dan dampak, dibungkus 72 kolom>
```

| Tipe | Dipakai untuk |
|---|---|
| `feat` | fitur/halaman/perilaku baru |
| `fix` | perbaikan bug |
| `docs` | dokumentasi saja |
| `style` | CSS/token tanpa perubahan perilaku |
| `refactor` | penataan kode tanpa perubahan perilaku |
| `test` | menambah/memperbaiki test |
| `chore` | perkakas, skrip, konfigurasi build |

Contoh: `feat(booking): tambah panel detail transaksi` ·
`fix(jaminan): tolak simpan untuk booking Di Tempat` ·
`docs: pecah CONTRIBUTING ke folder docs`.

Jangan memakai `git commit -m` untuk pesan multi-baris dari shell yang memakan karakter
khusus — tulis pesan ke berkas lalu `git commit -F <berkas>`.

---

## 4. Gerbang wajib sebelum commit

```bash
# 1) frontend — hanya bila menyentuh frontend/
cd frontend && npm ci && npm run verify

# 2) backend — selalu
cd ../backend && mvn -B -pl app -am test
```

`-am` wajib: tanpa itu modul `core` tidak dibangun dan `app` gagal kompilasi.
`npm run verify` menjalankan ESLint + Stylelint + build. Rincian cakupan test dan job CI:
[`docs/TESTING.md`](docs/TESTING.md).

Commit yang tidak lulus kedua gerbang di atas **belum selesai**.

---

## 5. Aturan yang tidak boleh dilanggar

Rincian teknis tiap aturan ada di `docs/`; ringkasannya:

1. **`backend/app/src/main/resources/static/**` adalah hasil build.** Sumber CSS/JS hanya
   di `frontend/`. Menyunting `static/` akan tertimpa `npm run build`.
2. **`ddl-auto: none`.** Skema dikelola `database/*.sql`. Mengubahnya ke `update`/`create`
   akan menghapus trigger dan CHECK constraint di MySQL.
3. **Nilai turunan tidak pernah disimpan** (`jadwalSelesaiAwal`, `batasKembaliEfektif`,
   `totalTagihanSesi`, `sisaMenit`) — dihitung `core/support/Perhitungan.java`, dipetakan
   sebagai field `@Transient`, dirender read-only.
4. **`open-in-view: false`.** Relasi yang dibaca template wajib `JOIN FETCH` di repository.
5. **ID di URL adalah otoritas** pada rute tulis, bukan nilai tersembunyi di form.
6. **Server penjaga terakhir.** Dropdown hanya menawarkan data sah, tetapi service tetap
   menolak input tidak sah dengan pesan yang bisa dibaca kasir — bukan error 500.
7. **Bahasa:** UI, dokumentasi, komentar, dan pesan commit memakai Bahasa Indonesia;
   nama variabel/kelas/tabel/kolom/URL memakai bahasa Inggris.
8. **Dokumentasi ikut berubah.** Setiap perubahan yang memengaruhi aturan, struktur folder,
   alur kerja, skema database, kontrak rute, atau design token **wajib** disertai pembaruan
   dokumen terkait di `docs/` **dan** satu baris baru di [`docs/HISTORY.md`](docs/HISTORY.md),
   pada commit yang sama. Commit/PR tanpa itu dianggap belum selesai dan harus ditolak.
9. **`figma JAVA/`, `*.fig`, `*.figcraft` bersifat read-only.** Desain adalah acuan rasa
   visual, bukan target 1:1 (keputusan pemilik proyek).

---

## 6. Menambah halaman atau fitur baru

1. Tentukan rute + nama view, lalu **perbarui** [`docs/ROUTE-CONTRACT.md`](docs/ROUTE-CONTRACT.md).
2. Tulis DTO di `core/dto/` dengan anotasi validasi; jangan menaruh validasi di template saja.
3. Tulis method service di `core/service/` — controller **tidak** memanggil repository langsung.
4. Tulis controller di `app/web/`; tambahkan model attribute yang dibutuhkan template.
5. Tulis template di `app/src/main/resources/templates/`, pakai fragmen `head`, `sidebar`,
   `topbar`, `flash`, dan token `--nb-*` (tanpa hex langsung).
6. Tambah test `MockMvc` di `app/src/test/java/...` — pasang `setViewResolvers()` dan
   `LocalValidatorFactoryBean` (lihat [`docs/TESTING.md`](docs/TESTING.md)).
7. Bila menyentuh gaya: sunting `frontend/src/styles/*.css`, lalu `npm run build`.

---

## 7. Definition of Done

- [ ] Perilaku yang diminta benar-benar ada di halaman yang dirender (dicek lewat HTTP nyata,
      bukan hanya "kode sudah ditulis").
- [ ] `mvn -B -pl app -am test` hijau; `npm run verify` hijau bila `frontend/` tersentuh.
- [ ] Tidak ada rujukan ke kolom/tabel/route yang sudah tidak ada.
- [ ] Tidak ada nilai turunan yang menjadi input atau tersimpan di database.
- [ ] Dokumen terkait di `docs/` + `docs/HISTORY.md` diperbarui pada commit yang sama.
- [ ] Pesan commit mengikuti bagian 3.

---

## 8. Checklist review

1. Apakah perubahan menyentuh aturan bisnis? Bandingkan dengan
   [`docs/DATABASE.md`](docs/DATABASE.md) dan `core/support/Perhitungan.java`.
2. Apakah query baru memakai `JOIN FETCH` untuk relasi yang dipakai template?
3. Apakah pesan error memakai Bahasa Indonesia dan tidak membocorkan stack trace?
4. Apakah tombol/aksi destruktif punya konfirmasi dan penjagaan di service?
5. Apakah angka di dokumen masih sesuai kenyataan? Ukur ulang, jangan menyalin dari commit lama.
