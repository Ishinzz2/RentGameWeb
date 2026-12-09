# PORTABLE-SETUP — Menjalankan Tanpa Instalasi Manual

Tujuan: siapa pun bisa menjalankan aplikasi ini di Windows **tanpa** memasang JDK, Maven,
Node.js, atau MySQL sendiri. Semua yang diunduh ditaruh **di dalam folder proyek**, bukan
di `Program Files` atau folder pengguna.

Satu-satunya prasyarat: **MySQL yang sudah menyala** (biasanya lewat Laragon).

---

## 1. Cara pakai (3 langkah)

1. Nyalakan **Laragon** → `Start All` (Apache boleh mati; yang dipakai hanya MySQL).
2. Klik dua kali **`jalankan.bat`** di root folder proyek.
3. Tunggu. Browser terbuka sendiri di `http://localhost:8080`.

Saat pertama kali dijalankan, skrip mengunduh dua komponen ke `.tools/`:

| Komponen | Ukuran | Ditaruh di | Dipakai untuk |
|---|---|---|---|
| JDK 25 (Temurin, zip Windows x64) | zip **135 MB**, ter-ekstrak **291 MB** | `.tools/jdk-25/` | menjalankan & mengompilasi backend |
| Apache Maven 3.10.2 (zip) | zip **9 MB**, ter-ekstrak **11 MB** | `.tools/apache-maven-3.10.2/` | build backend |

Dependensi library Java diunduh Maven ke `.tools/m2/` (juga di dalam proyek), sekali saja.

> **Butuh internet pada run pertama.** Setelah `.tools/` terisi, run berikutnya tidak
> mengunduh apa pun lagi dan bisa jalan offline.

Folder `.tools/` **tidak** ikut git (`.gitignore`), jadi tidak mengotori repositori — tetapi
juga tidak ikut bila folder proyek disalin ke komputer lain. Di komputer baru, skrip akan
mengunduhnya lagi secara otomatis.

---

## 2. Yang dilakukan `jalankan.bat`

| # | Langkah | Perilaku |
|---|---|---|
| 1 | Cari `mysql.exe` | Dari **proses MySQL yang sedang berjalan** (paling akurat, lokasi Laragon apa pun), lalu `laragon.exe` yang berjalan, registry Laragon, lokasi umum (`C:\laragon`, `D:\laragon`, `%ProgramFiles%\Laragon`, `%LOCALAPPDATA%\Laragon`), XAMPP, terakhir `PATH`. Versi terbaru menang. |
| 2 | Pastikan MySQL hidup | Bila port **3306** belum `LISTENING`, skrip menyalakan `laragon.exe` lalu menunggu sampai 60 detik. Bila tetap gagal, skrip berhenti dengan pesan jelas. |
| 3 | Siapkan database | Bila `db_rental_konsol_game` **belum ada** → impor `database/01-schema.sql` + `02-seed.sql`. Bila **sudah ada** → dilewati, data Anda tidak dihapus. |
| 4 | Siapkan JDK 25 | Pakai `.tools/jdk-25` bila ada; kalau tidak, unduh dari Adoptium API dan ekstrak. |
| 5 | Siapkan Maven | Pakai `.tools/apache-maven-3.10.2` bila ada; kalau tidak, unduh dari arsip Apache dan ekstrak. |
| 6 | Build backend | `mvn -B -DskipTests package` dengan `-Dmaven.repo.local=.tools/m2`. Dilewati bila jar sudah ada (kecuali `-Rebuild`). |
| 7 | Bebaskan port 8080 | **Sebelum build** (Windows mengunci jar yang sedang dipakai): proses lama di `:8080` dihentikan agar `repackage` Maven tidak gagal. |
| 8 | Jalankan | `java -jar backend/app/target/rentgame-app-0.0.1-SNAPSHOT.jar`, lalu buka browser saat `/` menjawab `200`. |

---

## 3. Opsi baris perintah

```bat
jalankan.bat               :: setup + jalankan (paling umum)
jalankan.bat -Rebuild      :: paksa build ulang jar (mis. setelah mengubah kode Java)
jalankan.bat -ResetDb      :: impor ulang skema + seed (MENGHAPUS seluruh data)
jalankan.bat -NoBrowser    :: jalankan tanpa membuka browser
jalankan.bat -Stop         :: hentikan aplikasi yang memakai port 8080
jalankan.bat -Help         :: tampilkan bantuan
```

Nama opsi di atas adalah nama yang benar-benar dibaca
`scripts/portable/jalankan.ps1`. Alias gaya Unix (`--build`, `--reset-db`,
`--no-browser`, `--stop`, `--help`) juga diterima, tetapi pakai bentuk `-ResetDb`
agar sama dengan README.

---

## 4. Aset gaya (CSS/JS) — tidak perlu Node.js

Hasil build frontend sudah **di-commit** di
`backend/app/src/main/resources/static/assets/` (9 berkas: `app.css`, `app.js`,
`bootstrap.bundle.min.js`, 6 berkas font `.woff2` + `.css`). Karena itu `jalankan.bat` tidak
memerlukan Node.js sama sekali.

Node.js hanya dibutuhkan bila Anda **mengubah** `frontend/src/styles/**` atau
`frontend/assets/js/app.js`, untuk menjalankan `npm ci && npm run build`. Lihat
[`../CONTRIBUTING.md`](../CONTRIBUTING.md) bagian 4.

---

## 5. Bila bermasalah

| Gejala | Sebab nyata | Tindakan |
|---|---|---|
| `Klien MySQL tidak ditemukan` | Laragon/XAMPP tidak terpasang, atau `mysql.exe` di lokasi tak lazim | Pasang Laragon (default `C:\laragon`), atau jalankan dari terminal yang `PATH`-nya sudah memuat `mysql.exe` |
| `Port 3306 belum mendengarkan` | MySQL di Laragon belum di-Start | Buka Laragon → `Start All`, lalu jalankan ulang skrip |
| `Access denied for user 'root'` | Root MySQL diberi kata sandi | Buat `backend/app/src/main/resources/application-local.yml` berisi kredensial Anda (sudah di-`.gitignore`), atau kosongkan sandi root di Laragon |
| `Port 8080 sudah dipakai` | Instans lama masih hidup | Skrip menanganinya otomatis; bila tetap gagal, tutup manual proses Java di Task Manager |
| Unduhan gagal / lambat | Jaringan memblokir `api.adoptium.net` atau `archive.apache.org` | Unduh manual kedua zip, taruh di `.tools/` dengan nama `jdk.zip` dan `maven.zip`, jalankan ulang |
| Build gagal `release version 25 not supported` | Skrip memakai JDK di `PATH` yang lebih tua | Hapus `.tools/jdk-25` lalu jalankan ulang agar JDK 25 portabel dipakai |

Log server tampil langsung di jendela skrip. Bila perlu, arahkan ke berkas:

```bat
jalankan.bat > log.txt 2>&1
```

---

## 6. Alternatif tanpa `.bat` (jalur developer)

Bila JDK 25, Maven 3.10.x, dan MySQL 9.x sudah terpasang manual:

```bash
mysql -u root --default-character-set=utf8mb4 < database/01-schema.sql
mysql -u root --default-character-set=utf8mb4 < database/02-seed.sql
cd backend && mvn -B -DskipTests package
java -jar app/target/rentgame-app-0.0.1-SNAPSHOT.jar
```

Catatan: `backend/mvnw` **rusak** di repo ini (gagal mengunduh distribusi Maven), jadi selalu
pakai `mvn` dari instalasi Anda sendiri.

---

## 7. Bukti uji nyata (2026-12-08, mesin Windows 11)

Seluruh baris di bawah dihasilkan oleh eksekusi sungguhan, bukan perkiraan:

| Skenario | Perintah | Hasil terukur |
|---|---|---|
| Unduh + ekstrak JDK dari nol | `jalankan.ps1 -Rebuild` | `.tools/jdk.zip` 135 MB -> `.tools/jdk-25/bin/java.exe`, `java -version` = `25.0.5.1` |
| Ekstrak Maven dari zip yang sudah ada | `jalankan.ps1 -ResetDb` | `.tools/apache-maven-3.10.2/bin/mvn.cmd` terbentuk, build sukses |
| Deteksi MySQL tanpa konfigurasi | semua run | menemukan `D:\Apps\laragon\bin\mysql\mysql-9.4.0-winx64\bin\mysql.exe` dari proses `mysqld` yang berjalan |
| Impor database dari nol | `jalankan.ps1 -ResetDb` | 8 member / 3 karyawan / 12 booking / 4 sewa / 8 main / 3 jaminan, 6 trigger |
| Build backend dengan JDK+Maven portabel | `jalankan.ps1 -Rebuild` | `jar siap: 53.9 MB`, `BUILD SUCCESS` |
| Boot + probe HTTP | semua run | `[OK] aplikasi menjawab 200`, log aplikasi 0 `ERROR`/`Exception` |
| Login staf lewat runtime portabel | POST `/masuk/staf` | `302 -> /`, halaman `/karyawan` 200, 0 hash `pbkdf2` di HTML |
| Sapuan rute | 17 halaman | semuanya `200` |

Bila mengubah skrip ini, ulangi minimal: `-Help`, `-ResetDb`, `-Rebuild`, lalu sapuan rute.
