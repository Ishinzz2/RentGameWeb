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
  UNION ALL SELECT 'booking', COUNT(*) FROM db_rental_konsol_game.tb_booking_sesi
  UNION ALL SELECT 'jaminan', COUNT(*) FROM db_rental_konsol_game.tb_jaminan_sewa
  UNION ALL SELECT 'ext', COUNT(*) FROM db_rental_konsol_game.tb_perpanjangan_sewa;"
```

Angka yang benar untuk Dataset v2: **5 / 8 / 5 / 5 / 3 / 1**.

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

## 5. Jalankan unit test

```bash
cd backend
export PATH="/d/Tugas/RentGameWeb/.tools/apache-maven-3.10.2/bin:$PATH"
mvn -B -pl core test
```

Harapan: `Tests run: 19, Failures: 0, Errors: 0` pada tiga kelas
(`PerhitunganTest`, `FormatTest`, `KonstantaTest`).

## 6. Verifikasi 9 rute (bukti HTTP)

```bash
D="C:/Users/Izhin/AppData/Local/hermes/cache/scratch"
for p in / /members /units /games /bookings /jaminan /extend /reports/revenue /reports/inventory; do
  printf "%-22s " "$p"
  curl -sS -o /dev/null -w "http=%{http_code}\n" --max-time 30 "http://localhost:8080$p"
done
```

Semua harus `http=200`.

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

Halaman `/reports/revenue` dan `/reports/inventory` sudah memakai `@media print`
di `components.css` (sidebar, tombol, mesh disembunyikan; permukaan kaca jadi putih).
Gunakan `Ctrl+P` dari peramban — tidak ada rute cetak terpisah.
