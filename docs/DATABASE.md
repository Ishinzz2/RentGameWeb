# DATABASE — Skema Kanonik v5

Bagian ini dipindahkan dari `CONTRIBUTING.md` §3. Keputusan & alasan perubahan ada di
[`SCHEMA-NOTES.md`](SCHEMA-NOTES.md); isi seed di [`SEED-NOTES.md`](SEED-NOTES.md).

---

## 3. Skema Database Kanonik (v5)

9 tabel. **Nama tabel dan kolom tidak boleh diubah** dari DDL kanonik `database/01-schema.sql`.

Ciri khas v5: `tb_booking` adalah **induk tunggal** transaksi; rincian dipisah ke dua
tabel anak ber-PK bersama (`@MapsId`) menurut `jenis_sewa`. `tb_karyawan` memegang
kendali akun Admin/Kasir.

| Tabel | PK | Kolom penting |
|---|---|---|
| `tb_member` | `id_member` | `nama_lengkap`, `no_hp` (unique), `email` (NULL, unique), `alamat` (NULL), `tgl_daftar` |
| `tb_karyawan` | `id_karyawan` | `nama_lengkap`, `username` (unique), `password_hash` PBKDF2 (`pbkdf2$iter$salt$hash`), `role` ENUM(Admin,Kasir), `no_hp`, `status_aktif`, `tgl_masuk` |
| `tb_unit_konsol` | `id_unit` | `nama_konsol`, `nomor_bilik`, `tipe_bilik` ENUM(Reguler,VIP), `tarif_per_jam`, `jumlah_stik_bawaan`, `status_unit` ENUM(Tersedia,Dipakai,Maintenance) |
| `tb_katalog_game` | `id_game` | `id_unit` FK, `judul_game`, `genre`, `rating_usia`, UNIQUE(`id_unit`,`judul_game`) |
| `tb_booking` | `id_booking` | `id_member` FK, `id_unit` FK, `jenis_sewa` ENUM(Di Tempat,Bawa Pulang), **`waktu_mulai` DATETIME** (pengganti `tgl_main`+`jam_mulai`), `durasi_jam`, `tarif_per_jam_saat_booking`, `waktu_checkin`, `waktu_checkout`, `waktu_bayar`, `metode_bayar` (NULL), `status_booking` ENUM(Menunggu,Berjalan,Selesai,Batal), `id_karyawan` FK (NULL, jejak kasir) |
| `tb_sewa` | `id_booking` | **anak Bawa Pulang** (PK = FK ke `tb_booking`), `jumlah_stik_tambahan`, `biaya_stik_tambahan`, `denda_overtime` |
| `tb_main_di_tempat` | `id_booking` | **anak Di Tempat** (PK = FK ke `tb_booking`), `jumlah_stik_tambahan`, `biaya_stik_tambahan`, `nomor_bilik_snapshot` — **tanpa** `denda_overtime` (V7) |
| `tb_jaminan_sewa` | **`nomor_identitas`** | `id_booking` FK, `jenis_jaminan` ENUM(KTP,SIM,Kartu Pelajar/KTM,Deposit Tunai), `nominal_deposit`, `waktu_serah`, `waktu_ambil_balik`, `status_jaminan` ENUM(Ditahan,Dikembalikan,Disita/Hangus) |
| `tb_perpanjangan_sewa` | `id_perpanjangan` | `id_booking` FK, `waktu_pengajuan`, `tambahan_durasi`, `biaya_perpanjangan`, `metode_bayar`, `batas_kembali_lama`, `batas_kembali_baru` |

### 3 penyesuaian yang WAJIB dipertahankan (lihat `SCHEMA-NOTES.md`)

| Kode | Perubahan | Alasan |
|---|---|---|
| P1 | `tb_member.email` NOT NULL → **NULL** | Form Member di Sub-PRD menetapkan email opsional |
| P2 | `tb_member.alamat` NOT NULL → **NULL** | Alamat opsional; Dataset v2 butuh Maya Putri alamat kosong sebagai demo peringatan lunak |
| P3 | `tb_booking.metode_bayar` NOT NULL → **NULL** | Form "Buat Booking Baru" tidak punya field `metode_bayar`; diisi saat check-out |

### Perubahan v5 yang mengikat

| Kode | Perubahan | Alasan |
|---|---|---|
| V5-1 | Tabel baru `tb_karyawan` (akun Admin/Kasir, `password_hash` PBKDF2) | Login staf berkredensial; satu-satunya jalur ber-password |
| V5-2 | `tgl_main` + `jam_mulai` DIGABUNG → `waktu_mulai DATETIME` | Satu titik waktu, tidak ada dua kolom yang bisa bertentangan |
| V5-3 | PK `tb_jaminan_sewa`: `id_jaminan` → **`nomor_identitas`** | Nomor identitas adalah identitas nyata jaminan; ID buatan dihapus |
| V5-4 | `tb_booking_sesi` dipecah → `tb_booking` (induk) + `tb_sewa` / `tb_main_di_tempat` (anak, PK bersama) | Kolom khusus per jenis sewa tidak lagi saling menganggur; trigger menjaga jenis |
| V5-5 | `tb_booking.id_karyawan` mencatat kasir yang membuat booking | Jejak audit admin↔user |
| V7-1 | `tb_main_di_tempat.denda_overtime` **DIHAPUS** | Denda overtime hanya bermakna untuk unit yang dibawa pulang; nilainya tinggal di `tb_sewa.denda_overtime`. Booking Di Tempat selalu `0` |

### Nilai turunan — DILARANG DISIMPAN

Dihitung di `core/support/Perhitungan.java` dan disimpan sebagai field `@Transient`:

- `jadwalSelesaiAwal` = `waktu_mulai + durasi_jam`
- `batasKembaliEfektif` = `jadwalSelesaiAwal + total durasi perpanjangan`
- `totalTagihanSesi` = `durasi_jam × tarif_per_jam_saat_booking + biaya_stik_tambahan + denda_overtime + total biaya perpanjangan`
  (denda overtime hanya terisi untuk Bawa Pulang — sumbernya `tb_sewa.denda_overtime`; Di Tempat selalu `0`)
- `sisaMenit` = selisih `batasKembaliEfektif` dengan waktu sekarang

Di template, semua nilai turunan wajib **read-only** (teks, bukan input).

### Trigger database — jangan ditimpa

`database/01-schema.sql` membuat 6 trigger:

1. `trg_jaminan_before_insert` / `trg_jaminan_before_update` — jaminan hanya sah untuk booking `Bawa Pulang`.
2. `trg_booking_before_update` — `Berjalan` butuh jaminan `Ditahan`; `Selesai` butuh semua jaminan selesai.
3. `trg_booking_before_insert` — normalisasi/penjagaan nilai induk sebelum insert.
4. `trg_sewa_cek_jenis` / `trg_main_cek_jenis` — anak hanya boleh disisipkan untuk `jenis_sewa` yang cocok
   (menyisipkan `tb_sewa` untuk booking Di Tempat ditolak `ERROR 1644`).

`spring.jpa.hibernate.ddl-auto` **harus tetap `none`**. Jangan pernah diubah ke
`update`/`create` — Hibernate akan mengabaikan trigger dan CHECK constraint.

---
