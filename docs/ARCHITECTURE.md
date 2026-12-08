# ARCHITECTURE — RentGameWeb

Dokumen ini menjelaskan **mengapa** struktur backend dipisah menjadi dua modul dan
bagaimana satu permintaan HTTP berjalan dari database sampai HTML.

## 1. Bentuk sistem

```
Peramban  ──HTTP──>  app (Spring MVC, Thymeleaf)  ──>  core (service)  ──>  repository  ──>  MySQL 9.4
```

Satu proses, satu port (`8080`). Tidak ada SPA terpisah, tidak ada CORS.
Aset CSS/JS adalah hasil build `frontend/` yang disalin ke `app/src/main/resources/static/`.

## 2. Mengapa modular (parent + `core` + `app`)

| Alasan | Konsekuensi praktis |
|---|---|
| Aturan bisnis harus bisa diuji tanpa web server | `mvn -pl core test` menjalankan 19 unit test logika turunan dalam < 1 detik |
| Lapisan tampilan bisa diganti tanpa menyentuh domain | `app` satu-satunya modul yang tahu Thymeleaf/HTTP |
| Mencegah controller "gemuk" | Controller hanya memanggil service dan menaruh model attribute |
| Menegakkan batas dependensi | `core` **tidak** boleh mengimpor `org.springframework.web.*` |

Pemindaian Spring dilakukan eksplisit di `RentGameApplication`:

```java
@SpringBootApplication(scanBasePackages = "id.ac.rentgame")
@EntityScan(basePackages = "id.ac.rentgame.core.domain")
@EnableJpaRepositories(basePackages = "id.ac.rentgame.core.repository")
```

Catatan versi: pada Spring Boot 4.2.0, `EntityScan` berada di
`org.springframework.boot.persistence.autoconfigure` (bukan
`org.springframework.boot.autoconfigure.domain` seperti Boot 3.x).

## 3. Alur satu permintaan (contoh `GET /`)

1. `DashboardController.dashboard()` dipanggil.
2. `DashboardService.ringkas()` menghitung dari database:
   - KPI unit: `countByStatusUnit(...)`
   - rincian VIP/Reguler: iterasi `findAll()` (jumlah unit kecil, 8 baris)
   - okupansi: `round(dipakai * 100 / total)`
   - jaminan ditahan: `countByStatusJaminan(...)`
   - sesi berjalan & menunggu: `BookingService.sesiBerjalan()/menunggu()`
3. `BookingService.lengkapi()` mengisi field `@Transient` untuk setiap booking:
   `jadwalSelesaiAwal`, `batasKembaliEfektif`, `totalPerpanjangan`,
   `totalDurasiPerpanjangan`, `totalTagihanSesi`, `sisaMenit`.
4. `RingkasanDashboard` dikirim ke `dashboard.html`, lalu dirender.

**Tidak ada angka yang ditulis manual di template.** Semua berasal dari query.

## 4. Relasi dan `open-in-view: false`

`spring.jpa.open-in-view: false` dipilih agar sesi Hibernate tidak terbuka selama
rendering. Konsekuensinya relasi **wajib** di-`JOIN FETCH` di repository untuk data
yang dibaca template:

```java
@Query("""
       select b from BookingSesi b
         join fetch b.member
         join fetch b.unit
        order by b.tglMain desc, b.jamMulai desc
       """)
List<BookingSesi> semuanya();
```

Aturan ini berlaku untuk `BookingSesiRepository`, `JaminanSewaRepository`, dan
`PerpanjanganSewaRepository`.

## 5. Nilai turunan tidak pernah disimpan

`core/support/Perhitungan.java` adalah satu-satunya tempat rumus:

| Nilai | Rumus |
|---|---|
| `jadwalSelesaiAwal` | `waktu_mulai (DATETIME) + durasi_jam` |
| `batasKembaliEfektif` | `jadwalSelesaiAwal + Σ tambahan_durasi` |
| `totalTagihanSesi` | `durasi_jam × tarif_per_jam_saat_booking + biaya_stik_tambahan + denda_overtime + Σ biaya_perpanjangan` |
| `sisaMenit` | `batasKembaliEfektif − sekarang` |

Tidak ada kolom database untuk nilai-nilai ini. Di UI semuanya teks read-only.

## 6. Aturan Bawa Pulang dijaga dua lapis

| Lapis | Lokasi | Fungsi |
|---|---|---|
| Database | 3 trigger di `database/01-schema.sql` | Menolak INSERT/UPDATE yang melanggar (`SIGNAL SQLSTATE '45000'`) |
| Aplikasi | `core/service/*`, `core/support/Konstanta.java` | Menyembunyikan aksi tidak sah, menampilkan badge/masking |

Trigger adalah otoritas terakhir. `ddl-auto: none` wajib: kalau Hibernate diminta
membuat skema, trigger dan CHECK constraint hilang.

## 7. Pemisahan tanggung jawab tampilan (4 lapis CSS)

Ada **empat lapis** CSS, masing-masing dengan satu pemilik tanggung jawab. Dua lapis
terakhir ditambahkan saat perombakan v2 dan penggantian mekanisme sidebar.

| Berkas | Baris | Peran (pemilik tunggal) |
|---|---|---|
| `main.css` | 51 | Entry: kontrak urutan `@layer` + `@theme` + `@source` |
| `tokens.css` | 267 | Semua token `--nb-*`: warna, permukaan, border, badge, skala kontrol, motion |
| `glass.css` | 114 | Material kaca + fallback (`@supports`, `prefers-reduced-transparency`) |
| `components.css` | 1.962 | Badge, tabel, panel, kartu, drawer, cetak A4 — **tanpa** aturan sidebar/tombol |
| `layout-v2.css` | 1.074 | Permukaan v2, KPI, tabel, kerangka halaman, panel detail transaksi, filter |
| `sidebar-floating.css` | 317 | **Pemilik tunggal** `.nb-sidebar` / `.nb-nav` / `.nb-brand-copy` / `.nb-main` (statis 248 px, konten 276 px) |
| `controls.css` | 484 | **Pemilik tunggal** geometri `.nb-btn` / chip (+ varian VIP emas) / segmented / `.nb-icon-btn` |
| `animasi.css` | 316 | Keyframes + `prefers-reduced-motion` |
| `fonts.css` | 29 | `@font-face` lokal (Outfit, Instrument Sans, JetBrains Mono) |
| `bootstrap.scss` | 68 | Bootstrap dari Sass, dikompilasi ke `.build/bs-custom.css` |

Urutan `@import` di `main.css` **adalah kontrak**, bukan preferensi: `tokens → glass →
components → layout-v2 → sidebar-floating → controls → animasi`. Memindahkan salah
satunya membuat aturan lama menimpa aturan baru (regresi nyata: hover-expand sidebar
pernah mati diam-diam karena tiga berkas sama-sama mendefinisikan `.nb-sidebar`, dan
`.nb-chip--vip` pernah kalah specificity dari `body .nb-chip` sehingga VIP tidak emas).

Template Thymeleaf hanya berisi struktur + kelas; tidak ada hex dan tidak ada CSS
inline baru.

## 8. Yang sengaja TIDAK dibangun

Mengikuti larangan `prompt_sewa_bawa_pulang_figcraft.md` §0.2 dan Sub-PRD §3:

- pengantaran/kurir/GPS, unggah foto KTP, tanda tangan digital
- payment gateway, notifikasi WhatsApp/OTP
- kolom denda kerusakan terpisah atau potongan deposit parsial
- input manual untuk nilai turunan
- keranjang/halaman login (aplikasi operasional kasir terbuka langsung)
