# RUNBOOK — Menjalankan & Memverifikasi RentGameWeb

Semua perintah dijalankan dari **root workdir** (`D:\Tugas\RentGameWeb`) kecuali
disebutkan lain. Shell di mesin ini adalah git-bash (POSIX), bukan PowerShell.

## 0. Prasyarat yang sudah terverifikasi di mesin ini

| Komponen | Versi | Catatan |
|---|---|---|
| JDK | Temurin 25.0.5.1 | `JAVA_HOME=D:\Apps\Program Lang\jdk-25.0.5.1+2` |
| Maven | 3.10.2 | tidak di `PATH` global; unduh ke `.tools/` (lihat §1) |
| MySQL | 9.4.0 (Laragon) | `D:\Apps\laragon\bin\mysql\mysql-9.4.0-winx64\bin`, port 3306, user `root` tanpa password |
| Node / npm | 26.14.0 / 11.21.3 | untuk build CSS/JS |

Wrapper Maven (`backend/mvnw`) gagal mengunduh distribusi di mesin ini karena
masalah tulis ke `/tmp`. Karena itu Maven dipasang lokal di `.tools/` (di-ignore git).

## 1. Siapkan Maven lokal (sekali saja)

```bash
mkdir -p .tools
curl -sS -o .tools/maven.zip \
  https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.10.2/apache-maven-3.10.2-bin.zip
unzip -q -o .tools/maven.zip -d .tools/
export PATH="$PWD/.tools/apache-maven-3.10.2/bin:$PATH"
mvn -v
```

## 2. Siapkan database (reset bersih)

```bash
export PATH="/d/Apps/laragon/bin/mysql/mysql-9.4.0-winx64/bin:$PATH"
mysql -u root --default-character-set=utf8mb4 < database/01-schema.sql
mysql -u root --default-character-set=utf8mb4 < database/02-seed.sql
```

Verifikasi:

```bash
mysql -u root -e "
  SELECT 'member', COUNT(*) FROM db_rental_konsol_game.tb_member
  UNION ALL SELECT 'unit', COUNT(*) FROM db_rental_konsol_game.tb_unit_konsol
  UNION ALL SELECT 'game', COUNT(*) FROM db_rental_konsol_game.tb_katalog_game
  UNION ALL SELECT 'karyawan', COUNT(*) FROM db_rental_konsol_game.tb_karyawan
  UNION ALL SELECT 'booking', COUNT(*) FROM db_rental_konsol_game.tb_booking
  UNION ALL SELECT 'jaminan', COUNT(*) FROM db_rental_konsol_game.tb_jaminan_sewa
  UNION ALL SELECT 'ext', COUNT(*) FROM db_rental_konsol_game.tb_perpanjangan_sewa;"
```

Angka yang benar setelah skema v5: **8 member / 8 unit / 5 game / 3 karyawan / 12 booking / 3 jaminan / 1 perpanjangan**.

Catatan: seed memuat **1** baris `tb_perpanjangan_sewa` (`EXT-20260401`, Di Tempat).
`EXT-20260406` dari DDL kanonik sengaja tidak di-seed karena bertabrakan dengan
Dataset v2 (lihat `docs/SEED-NOTES.md`).

## 3. Build aset frontend

```bash
cd frontend
npm install --no-audit --no-fund     # sekali saja
npm run build                        # Sass -> Tailwind -> salin ke backend/app/.../static
cd ..
```

`npm run build` menjalankan tiga langkah: `build:scss` (Bootstrap dari Sass),
`build:css` (Tailwind + token + glass + komponen), lalu `sync.mjs` (menyalin
`app.css`, font, `app.js`, dan bundle Bootstrap ke resource statis).

**Jangan** menyunting `backend/app/src/main/resources/static/**` secara manual —
berkas itu akan tertimpa pada build berikutnya.

## 4. Build & jalankan backend

```bash
export PATH="$PWD/.tools/apache-maven-3.10.2/bin:$PATH"
cd backend
mvn -B -DskipTests package
java -jar app/target/rentgame-app-0.0.1-SNAPSHOT.jar
```

Aplikasi melayani `http://localhost:8080`.

Bila build gagal dengan `Unable to rename ...jar to ...jar.original`, artinya jar
sedang dipakai proses yang berjalan. Hentikan dulu:

```bash
PID=$(netstat -ano | grep ":8080" | grep LISTENING | head -1 | awk '{print $NF}')
powershell -NoProfile -Command "Stop-Process -Id $PID -Force"
```

## 5. Jalankan test

```bash
cd backend
export PATH="/d/Tugas/RentGameWeb/.tools/apache-maven-3.10.2/bin:$PATH"
mvn -B -pl app -am test
```

Harapan: **`Tests run: 62, Failures: 0, Errors: 0`** — 19 test `core`
(`FormatTest` 7, `KonstantaTest` 4, `PerhitunganTest` 8) + 43 test `app`
(9 kelas `*ControllerTest` via `MockMvcBuilders.standaloneSetup` + Mockito).

`-am` **wajib**: tanpa itu modul `core` tidak dibangun dan `app` gagal kompilasi
(`package id.ac.rentgame.core.dto does not exist`).

## 6. Verifikasi 14 rute halaman (bukti HTTP)

```bash
D="C:/Users/Izhin/AppData/Local/hermes/cache/scratch"
for p in / /members /units /games /bookings /bookings/baru /jaminan /extend \
         /reports/revenue /reports/inventory /reports/revenue/cetak \
         /reports/inventory/cetak /masuk /member; do
  printf "%-30s " "$p"
  curl -sS -H "Accept: text/html" -o /dev/null -w "http=%{http_code}\n" --max-time 30 "http://localhost:8080$p"
done
```

Semua harus `http=200`.

**Rute yang TIDAK ada:** `/booking-form` dan `/booking-terima` → `404`. Form booking
adalah `/bookings/baru`; form check-out adalah `/bookings/{id}/terima`. Pernah menjadi
sumber audit palsu — jangan diulang.

Bukti angka (harus cocok dengan Dataset v2):

```bash
curl -sS http://localhost:8080/ -o "$D/dash.html"
grep -oE '<div class="nb-kpi__value">[^<]+' "$D/dash.html"
# harapan: 2, 5, 1, 1 / 1   lalu gauge 63%
```

## 7. Jebakan yang sudah terbukti (jangan terulang)

| Gejala | Sebab | Solusi |
|---|---|---|
| `pom.xml ... in comment after two dashes` | deretan `----` di dalam komentar XML | pakai `====` sebagai garis |
| `cannot find symbol: class EntityScan` | paket pindah di Boot 4.2 | `org.springframework.boot.persistence.autoconfigure.EntityScan` |
| `variable dipakai is already defined` | nama variabel lokal bentrok dengan field | ganti nama variabel lokal |
| `curl: (23) client returned ERROR on write` | output diarahkan ke path MSYS (`/tmp`, `.build-log/x`) | tulis ke path native (`C:/...`) |
| `unzip: cannot find /tmp/maven.zip` | `unzip` native tidak mengenal path MSYS | unduh ke path native |
| Aset 404 setelah build | `sync.mjs` belum dijalankan | `npm run build` |
| Tema gelap tidak aktif | tombol tema butuh `app.js` | pastikan `/assets/js/app.js` 200 |

## 8. Cetak laporan

Ada **dua jalur**:

1. **Rute cetak terpisah (dipakai tombol "Cetak Laporan"):**
   `/reports/revenue/cetak` dan `/reports/inventory/cetak`. Halaman ini tanpa sidebar
   dan topbar; `.nb-paper` terukur 794×1123 px (A4 @96dpi, padding 48 px) di layar dan
   `210mm × 297mm` padding `12mm` saat `@media print`.
2. `Ctrl+P` dari halaman laporan biasa: `@media print` di `components.css` +
   `sidebar-floating.css` menyembunyikan chrome (sidebar, topbar, mesh, tombol) dan
   memutihkan permukaan kaca.

Keduanya sah; tombol di UI mengarah ke jalur (1).
