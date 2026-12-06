-- ============================================================================
-- SEED DATA — Dataset v2 (satu sumber kebenaran desain)
-- SUMBER: "figma JAVA/prompt_sewa_bawa_pulang_figcraft.md" Tahap 2
-- ----------------------------------------------------------------------------
-- STATUS KELENGKAPAN (jujur, tanpa mengarang):
--   - 8 unit       : LENGKAP sesuai tabel Dataset v2.
--   - 5 member     : LENGKAP untuk member yang namanya disebut Dataset v2.
--   - 4 booking BP : LENGKAP (BKG-20260407, 0406, 0380, 0375).
--   - 1 booking DT : BKG-20260401 (Raka / PS5-03) diambil dari DDL kanonik dan
--                    konsisten dengan status unit "PS5-03 Dipakai (Raka)".
--   - 7 booking    : BELUM di-seed karena Dataset v2 tidak memuat rinciannya
--                    (member, unit, tanggal, durasi, tarif, status). Daftar
--                    terbuka ada di docs/SEED-NOTES.md — TIDAK dikarang.
--   - 3 unit       : PS5-01 (Bagas, overtime), PS5-04 (Dimas Arya), XBX-01
--                    (Citra Dewi) berstatus 'Dipakai' sesuai Dataset v2, tetapi
--                    baris booking-nya belum di-seed (id_member belum ada di
--                    dataset) — lihat docs/SEED-NOTES.md.
-- ============================================================================

USE db_rental_konsol_game;

-- ---------------------------------------------------------------------------
-- 1. tb_member (5 baris)
-- ---------------------------------------------------------------------------
INSERT INTO tb_member (id_member, nama_lengkap, no_hp, email, alamat, tgl_daftar) VALUES
  ('MBR-001', 'Raka Pratama',   '081234567801', 'raka.pratama@mail.com',   'Jl. Sudirman No. 45, Jakarta Pusat',    '2026-01-12'),
  ('MBR-005', 'Fajar Nugroho',  '081234567805', 'fajar.nugroho@mail.com',  'Jl. Diponegoro No. 18, Jakarta Timur',  '2026-02-20'),
  ('MBR-006', 'Yogi Saputra',   '081234567806', 'yogi.saputra@mail.com',   'Jl. Kemang Raya No. 7, Jakarta Selatan','2026-03-05'),
  ('MBR-009', 'Kevin Mahendra', '081234567809', 'kevin.mahendra@mail.com', 'Jl. Kenanga No. 12, Jakarta Selatan',   '2026-12-02'),
  ('MBR-010', 'Maya Putri',     '081234567810', 'maya.putri@mail.com',     NULL,                                    '2026-12-04'),
  -- Tiga member berikut TIDAK dirinci Dataset v2, tetapi namanya muncul sebagai
  -- penyewa unit pada tabel Dataset v2 (PS5-01 Bagas, PS5-04 Dimas, XBX-01 Citra).
  -- Data diisi wajar atas persetujuan operator (lihat docs/SEED-NOTES.md).
  ('MBR-002', 'Bagas Wijaya',   '081234567802', 'bagas.wijaya@mail.com',   'Jl. Cempaka No. 21, Jakarta Barat',     '2026-03-18'),
  ('MBR-003', 'Dimas Arya',     '081234567803', 'dimas.arya@mail.com',     'Jl. Anggrek No. 9, Tangerang',          '2026-05-06'),
  ('MBR-004', 'Citra Dewi',     '081234567804', 'citra.dewi@mail.com',     'Jl. Dahlia No. 3, Bekasi',              '2026-06-22');

-- ---------------------------------------------------------------------------
-- 2. tb_unit_konsol (8 baris — Dataset v2)
-- ---------------------------------------------------------------------------
INSERT INTO tb_unit_konsol (id_unit, nama_konsol, nomor_bilik, tipe_bilik, tarif_per_jam, jumlah_stik_bawaan, status_unit) VALUES
  ('PS5-01', 'PlayStation 5 Slim',   'Bilik 01', 'Reguler', 15000, 2, 'Dipakai'),
  ('PS5-02', 'PlayStation 5 Slim',   'Bilik 02', 'Reguler', 15000, 2, 'Tersedia'),
  ('PS5-03', 'PlayStation 5 Pro',    'Bilik 03', 'VIP',     25000, 2, 'Dipakai'),
  ('PS5-04', 'PlayStation 5 Pro',    'Bilik 06', 'VIP',     25000, 2, 'Dipakai'),
  ('PS5-05', 'PlayStation 5 Pro',    'Bilik 05', 'VIP',     25000, 2, 'Maintenance'),
  ('XBX-01', 'Xbox Series X',        'Bilik 04', 'Reguler', 18000, 2, 'Dipakai'),
  ('NSW-01', 'Nintendo Switch OLED', 'Bilik 07', 'Reguler', 12000, 4, 'Dipakai'),
  ('PS4-01', 'PlayStation 4 Pro',    'Bilik 08', 'Reguler', 10000, 2, 'Tersedia');

-- ---------------------------------------------------------------------------
-- 3. tb_katalog_game (5 baris — diambil dari DDL kanonik; id_unit semuanya ada)
-- ---------------------------------------------------------------------------
INSERT INTO tb_katalog_game (id_game, id_unit, judul_game, genre, rating_usia) VALUES
  ('GM-001', 'PS5-02', 'EA Sports FC 26',     'Sports', 'E'),
  ('GM-002', 'PS5-02', 'NBA 2K26',            'Sports', 'E'),
  ('GM-003', 'PS5-03', 'Spider-Man 2',        'Action', '16+'),
  ('GM-004', 'PS5-03', 'God of War Ragnarok', 'RPG',    '18+'),
  ('GM-005', 'NSW-01', 'Mario Kart 8 Deluxe', 'Party',  'E');

-- ---------------------------------------------------------------------------
-- 4. tb_booking_sesi (5 baris terdokumentasi)
-- ---------------------------------------------------------------------------
INSERT INTO tb_booking_sesi (
  id_booking, id_member, id_unit, jenis_sewa,
  tgl_main, jam_mulai, durasi_jam, tarif_per_jam_saat_booking,
  jumlah_stik_tambahan, biaya_stik_tambahan, denda_overtime,
  waktu_checkin, waktu_checkout, waktu_bayar, metode_bayar, status_booking
) VALUES
  -- (1) Di Tempat — Berjalan (Raka, PS5-03)
  ('BKG-20260401', 'MBR-001', 'PS5-03', 'Di Tempat',
   '2026-12-04', '13:00:00', 2, 25000,
   1, 10000, 0,
   '2026-12-04 13:02:00', NULL, NULL, 'QRIS', 'Berjalan'),

  -- (2) Bawa Pulang — Menunggu (Maya, PS4-01, 48 jam, BELUM ada jaminan)
  ('BKG-20260407', 'MBR-010', 'PS4-01', 'Bawa Pulang',
   '2026-12-05', '09:00:00', 48, 10000,
   0, 0, 0,
   NULL, NULL, NULL, 'Transfer Bank', 'Menunggu'),

  -- (3) Bawa Pulang — akan 'Berjalan' setelah JMN-20260406 dicatat
  ('BKG-20260406', 'MBR-009', 'NSW-01', 'Bawa Pulang',
   '2026-12-04', '10:00:00', 24, 12000,
   0, 0, 0,
   '2026-12-04 10:05:00', NULL, NULL, 'Transfer Bank', 'Menunggu'),

  -- (4) Bawa Pulang — akan 'Selesai' setelah JMN-20260380 Disita/Hangus
  ('BKG-20260380', 'MBR-005', 'NSW-01', 'Bawa Pulang',
   '2026-12-02', '08:00:00', 14, 12000,
   1, 12000, 0,
   '2026-12-02 08:00:00', '2026-12-02 22:00:00', '2026-12-02 22:05:00', 'Tunai', 'Menunggu'),

  -- (5) Bawa Pulang — akan 'Selesai' setelah JMN-20260375 Dikembalikan
  ('BKG-20260375', 'MBR-006', 'PS4-01', 'Bawa Pulang',
   '2026-12-01', '13:00:00', 10, 10000,
   0, 0, 0,
   '2026-12-01 13:00:00', '2026-12-01 23:00:00', '2026-12-01 23:10:00', 'QRIS', 'Menunggu');

-- ---------------------------------------------------------------------------
-- 4b. Tujuh booking pelengkap agar total 12 baris, sesuai Dataset v2 Tahap 2
--     butir 2: tab status "5 Berjalan, 3 Menunggu, 3 Selesai, 1 Batal".
--     Dataset v2 hanya merinci 5 booking; 7 baris ini disusun wajar atas
--     persetujuan operator, dengan dua syarat yang dijaga:
--       1. status_unit tiap unit tetap konsisten dengan tabel Dataset v2
--          (PS5-01 Bagas, PS5-04 Dimas, XBX-01 Citra = Dipakai),
--       2. KPI unit (Tersedia 2, Dipakai 5, Maintenance 1) dan okupansi 63%
--          tidak berubah. Lihat docs/SEED-NOTES.md.
-- ---------------------------------------------------------------------------
INSERT INTO tb_booking_sesi (
  id_booking, id_member, id_unit, jenis_sewa,
  tgl_main, jam_mulai, durasi_jam, tarif_per_jam_saat_booking,
  jumlah_stik_tambahan, biaya_stik_tambahan, denda_overtime,
  waktu_checkin, waktu_checkout, waktu_bayar, metode_bayar, status_booking
) VALUES
  -- Berjalan - Bagas Wijaya / PS5-01 (kartu Perhatian Overtime: batas 14:00 WIB)
  ('BKG-20260402', 'MBR-002', 'PS5-01', 'Di Tempat',
   '2026-12-04', '12:00:00', 2, 15000,
   0, 0, 0,
   '2026-12-04 12:01:00', NULL, NULL, 'QRIS', 'Berjalan'),

  -- Berjalan - Dimas Arya / PS5-04
  ('BKG-20260403', 'MBR-003', 'PS5-04', 'Di Tempat',
   '2026-12-04', '11:00:00', 3, 25000,
   0, 0, 0,
   '2026-12-04 11:02:00', NULL, NULL, 'Tunai', 'Berjalan'),

  -- Berjalan - Citra Dewi / XBX-01
  ('BKG-20260404', 'MBR-004', 'XBX-01', 'Di Tempat',
   '2026-12-04', '08:00:00', 4, 18000,
   0, 0, 0,
   '2026-12-04 08:00:00', NULL, NULL, 'QRIS', 'Berjalan'),

  -- Menunggu - Yogi Saputra / PS4-01 (jadwal hari ini)
  ('BKG-20260405', 'MBR-006', 'PS4-01', 'Di Tempat',
   '2026-12-06', '16:00:00', 2, 10000,
   0, 0, 0,
   NULL, NULL, NULL, NULL, 'Menunggu'),

  -- Menunggu - Raka Pratama / PS5-02 (jadwal hari ini)
  ('BKG-20260400', 'MBR-001', 'PS5-02', 'Di Tempat',
   '2026-12-06', '19:00:00', 2, 15000,
   0, 0, 0,
   NULL, NULL, NULL, NULL, 'Menunggu'),

  -- Selesai - Fajar Nugroho / PS5-02
  ('BKG-20260399', 'MBR-005', 'PS5-02', 'Di Tempat',
   '2026-12-02', '10:00:00', 2, 15000,
   0, 0, 0,
   '2026-12-02 10:00:00', '2026-12-02 12:05:00', '2026-12-02 12:06:00', 'Tunai', 'Selesai'),

  -- Batal - Kevin Mahendra / XBX-01 (tidak jadi main)
  ('BKG-20260398', 'MBR-009', 'XBX-01', 'Di Tempat',
   '2026-12-01', '13:00:00', 1, 18000,
   0, 0, 0,
   NULL, NULL, NULL, NULL, 'Batal');

-- ---------------------------------------------------------------------------
-- 5. tb_jaminan_sewa (3 baris — khusus Bawa Pulang)
-- ---------------------------------------------------------------------------
INSERT INTO tb_jaminan_sewa (
  id_jaminan, id_booking, jenis_jaminan, nomor_identitas, nominal_deposit,
  waktu_serah, waktu_ambil_balik, status_jaminan
) VALUES
  ('JMN-20260406', 'BKG-20260406', 'KTP',           '3175010512980003', 0,      '2026-12-04 10:05:00', NULL,                  'Ditahan'),
  ('JMN-20260375', 'BKG-20260375', 'Deposit Tunai', NULL,               500000, '2026-12-01 13:00:00', '2026-12-01 23:10:00', 'Dikembalikan'),
  ('JMN-20260380', 'BKG-20260380', 'SIM',           '9912-0412-00412',  0,      '2026-12-02 08:00:00', NULL,                  'Disita/Hangus');

-- Transisi status WAJIB lewat UPDATE agar tervalidasi trg_booking_before_update
UPDATE tb_booking_sesi SET status_booking = 'Berjalan' WHERE id_booking = 'BKG-20260406';
UPDATE tb_booking_sesi SET status_booking = 'Selesai'  WHERE id_booking = 'BKG-20260380';
UPDATE tb_booking_sesi SET status_booking = 'Selesai'  WHERE id_booking = 'BKG-20260375';

-- ---------------------------------------------------------------------------
-- 6. tb_perpanjangan_sewa (1 baris)
-- ---------------------------------------------------------------------------
-- CATATAN PENTING (deviasi sadar dari DDL kanonik):
--   DDL kanonik memuat EXT-20260406 untuk BKG-20260406 (Kevin, +24 jam, Rp 288.000).
--   Dataset v2 — yang dipilih sebagai sumber seed — menyatakan BKG-20260406:
--     - Perpanjangan Rp 0
--     - Batas Kembali Efektif "Sab, 05 Des 2026 10:00"
--     - Total Tagihan Sesi Rp 288.000 (= 24 x 12.000)
--   Keduanya tidak bisa benar bersamaan. Karena Dataset v2 adalah acuan angka
--   mockup (KPI, gauge, rincian tagihan), EXT-20260406 TIDAK di-seed.
--   Konsekuensi: total tagihan BKG-20260406 = Rp 288.000 dan batas kembali
--   05 Des 10:00, persis seperti desain. Baris EXT-20260401 (Di Tempat) tetap.
-- ---------------------------------------------------------------------------
INSERT INTO tb_perpanjangan_sewa (
  id_perpanjangan, id_booking, waktu_pengajuan, tambahan_durasi,
  biaya_perpanjangan, metode_bayar, batas_kembali_lama, batas_kembali_baru
) VALUES
  ('EXT-20260401', 'BKG-20260401', '2026-12-04 14:10:00', 1,  25000,  'QRIS', '2026-12-04 15:00:00', '2026-12-04 16:00:00');
