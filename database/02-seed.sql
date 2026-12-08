-- ============================================================================
-- SEED DATA v5 — db_rental_konsol_game
-- ----------------------------------------------------------------------------
-- Skema v5: tb_karyawan (akun admin) + tb_booking (induk) + tb_sewa /
-- tb_main_di_tempat (anak) + tb_jaminan_sewa (PK = nomor_identitas).
-- Angka tetap berasal dari Dataset v2 supaya KPI & laporan tidak berubah:
--   12 booking (1 Batal -> 11 sesi sah), 113 jam, total Rp 1.390.000.
-- ============================================================================

USE db_rental_konsol_game;

-- ---------------------------------------------------------------------------
-- 1. tb_karyawan — pemegang kendali akun admin (3 baris)
--    password_hash memakai format  pbkdf2$iter$saltB64$hashB64
--    Kredensial awal (WAJIB diganti lewat menu Karyawan):
--      ADM-001 / admin   / admin123   (role Admin)
--      KSR-001 / kasir1  / kasir123   (role Kasir)
--      KSR-002 / kasir2  / kasir123   (role Kasir)
-- ---------------------------------------------------------------------------
INSERT INTO tb_karyawan
  (id_karyawan, nama_lengkap, username, password_hash, role, no_hp, status_aktif, tgl_masuk)
VALUES
  ('ADM-001', 'Rina Kartika',  'admin',  'pbkdf2$120000$0pXQ2m4bH7kR9tYv1cWz3A==$lr2m1u+FHTS/Y1JFRtBeGkBSb0nTe0XEqYlgKfEn3vc=',  'Admin', '081200000001', 1, '2026-01-05'),
  ('KSR-001', 'Bayu Saputra',  'kasir1', 'pbkdf2$120000$6dNf5jL8qS2uE4iO7gH1Bw==$2bry3Gmq0g5urdF5ksufzVh4sL9QWCEYfjgQ+H4zLTo=',  'Kasir', '081200000002', 1, '2026-02-10'),
  ('KSR-002', 'Nadia Pramesti','kasir2', 'pbkdf2$120000$9aRk3tY6vX1zM8nC5bV4DQ==$Md3KKfpxMsf6ds4oPFPPjTAqUF4eT3bd67YJQqzHuZU=', 'Kasir', '081200000003', 0, '2026-03-15');

-- ---------------------------------------------------------------------------
-- 2. tb_member (8 baris — tidak berubah dari v4)
-- ---------------------------------------------------------------------------
INSERT INTO tb_member (id_member, nama_lengkap, no_hp, email, alamat, tgl_daftar) VALUES
  ('MBR-001', 'Raka Pratama',   '081234567801', 'raka.pratama@mail.com',   'Jl. Sudirman No. 45, Jakarta Pusat',    '2026-01-12'),
  ('MBR-005', 'Fajar Nugroho',  '081234567805', 'fajar.nugroho@mail.com',  'Jl. Diponegoro No. 18, Jakarta Timur',  '2026-02-20'),
  ('MBR-006', 'Yogi Saputra',   '081234567806', 'yogi.saputra@mail.com',   'Jl. Kemang Raya No. 7, Jakarta Selatan','2026-03-05'),
  ('MBR-009', 'Kevin Mahendra', '081234567809', 'kevin.mahendra@mail.com', 'Jl. Kenanga No. 12, Jakarta Selatan',   '2026-12-02'),
  ('MBR-010', 'Maya Putri',     '081234567810', 'maya.putri@mail.com',     NULL,                                    '2026-12-04'),
  ('MBR-002', 'Bagas Wijaya',   '081234567802', 'bagas.wijaya@mail.com',   'Jl. Cempaka No. 21, Jakarta Barat',     '2026-03-18'),
  ('MBR-003', 'Dimas Arya',     '081234567803', 'dimas.arya@mail.com',     'Jl. Anggrek No. 9, Tangerang',          '2026-05-06'),
  ('MBR-004', 'Citra Dewi',     '081234567804', 'citra.dewi@mail.com',     'Jl. Dahlia No. 3, Bekasi',              '2026-06-22');

-- ---------------------------------------------------------------------------
-- 3. tb_unit_konsol (8 baris)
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
-- 4. tb_katalog_game (5 baris)
-- ---------------------------------------------------------------------------
INSERT INTO tb_katalog_game (id_game, id_unit, judul_game, genre, rating_usia) VALUES
  ('GM-001', 'PS5-02', 'EA Sports FC 26',     'Sports', 'E'),
  ('GM-002', 'PS5-02', 'NBA 2K26',            'Sports', 'E'),
  ('GM-003', 'PS5-03', 'Spider-Man 2',        'Action', '16+'),
  ('GM-004', 'PS5-03', 'God of War Ragnarok', 'RPG',    '18+'),
  ('GM-005', 'NSW-01', 'Mario Kart 8 Deluxe', 'Party',  'E');

-- ---------------------------------------------------------------------------
-- 5. tb_booking — INDUK 12 transaksi (waktu_mulai = tanggal + jam menyatu)
--    id_karyawan menandai kasir yang menangani (jejak sinkronisasi admin).
-- ---------------------------------------------------------------------------
INSERT INTO tb_booking
  (id_booking, id_member, id_unit, jenis_sewa, waktu_mulai, durasi_jam,
   tarif_per_jam_saat_booking, waktu_checkin, waktu_checkout, waktu_bayar,
   metode_bayar, status_booking, id_karyawan)
VALUES
  ('BKG-20260401', 'MBR-001', 'PS5-03', 'Di Tempat',   '2026-12-04 13:00:00',  2, 25000, '2026-12-04 13:02:00', NULL,                  NULL,                  'QRIS',          'Berjalan', 'KSR-001'),
  ('BKG-20260402', 'MBR-002', 'PS5-01', 'Di Tempat',   '2026-12-04 12:00:00',  2, 15000, '2026-12-04 12:01:00', NULL,                  NULL,                  'QRIS',          'Berjalan', 'KSR-001'),
  ('BKG-20260403', 'MBR-003', 'PS5-04', 'Di Tempat',   '2026-12-04 11:00:00',  3, 25000, '2026-12-04 11:02:00', NULL,                  NULL,                  'Tunai',         'Berjalan', 'KSR-002'),
  ('BKG-20260404', 'MBR-004', 'XBX-01', 'Di Tempat',   '2026-12-04 08:00:00',  4, 18000, '2026-12-04 08:00:00', NULL,                  NULL,                  'QRIS',          'Berjalan', 'KSR-002'),
  ('BKG-20260405', 'MBR-006', 'PS4-01', 'Di Tempat',   '2026-12-06 16:00:00',  2, 10000, NULL,                  NULL,                  NULL,                  NULL,            'Menunggu', NULL),
  ('BKG-20260400', 'MBR-001', 'PS5-02', 'Di Tempat',   '2026-12-06 19:00:00',  2, 15000, NULL,                  NULL,                  NULL,                  NULL,            'Menunggu', NULL),
  ('BKG-20260399', 'MBR-005', 'PS5-02', 'Di Tempat',   '2026-12-02 10:00:00',  2, 15000, '2026-12-02 10:00:00', '2026-12-02 12:05:00', '2026-12-02 12:06:00', 'Tunai',  'Selesai',  'KSR-001'),
  ('BKG-20260398', 'MBR-009', 'XBX-01', 'Di Tempat',   '2026-12-01 13:00:00',  1, 18000, NULL,                  NULL,                  NULL,                  NULL,            'Batal',    NULL),
  ('BKG-20260407', 'MBR-010', 'PS4-01', 'Bawa Pulang', '2026-12-05 09:00:00', 48, 10000, NULL,                  NULL,                  NULL,                  'Transfer Bank', 'Menunggu', 'KSR-001'),
  ('BKG-20260406', 'MBR-009', 'NSW-01', 'Bawa Pulang', '2026-12-04 10:00:00', 24, 12000, '2026-12-04 10:05:00', NULL,                  NULL,                  'Transfer Bank', 'Berjalan', 'KSR-001'),
  ('BKG-20260380', 'MBR-005', 'NSW-01', 'Bawa Pulang', '2026-12-02 08:00:00', 14, 12000, '2026-12-02 08:00:00', '2026-12-02 22:00:00', '2026-12-02 22:05:00', 'Tunai',  'Selesai',  'KSR-002'),
  ('BKG-20260375', 'MBR-006', 'PS4-01', 'Bawa Pulang', '2026-12-01 13:00:00', 10, 10000, '2026-12-01 13:00:00', '2026-12-01 23:00:00', '2026-12-01 23:10:00', 'QRIS',   'Selesai',  'KSR-001');

-- ---------------------------------------------------------------------------
-- 6. tb_main_di_tempat — 8 transaksi Di Tempat (anak)
-- ---------------------------------------------------------------------------
INSERT INTO tb_main_di_tempat
  (id_booking, jumlah_stik_tambahan, biaya_stik_tambahan, denda_overtime, nomor_bilik_snapshot)
VALUES
  ('BKG-20260401', 1, 10000, 0, 'Bilik 03'),
  ('BKG-20260402', 0,     0, 0, 'Bilik 01'),
  ('BKG-20260403', 0,     0, 0, 'Bilik 06'),
  ('BKG-20260404', 0,     0, 0, 'Bilik 04'),
  ('BKG-20260405', 0,     0, 0, 'Bilik 08'),
  ('BKG-20260400', 0,     0, 0, 'Bilik 02'),
  ('BKG-20260399', 0,     0, 0, 'Bilik 02'),
  ('BKG-20260398', 0,     0, 0, 'Bilik 04');

-- ---------------------------------------------------------------------------
-- 7. tb_sewa — 4 transaksi Bawa Pulang (anak)
-- ---------------------------------------------------------------------------
INSERT INTO tb_sewa
  (id_booking, jumlah_stik_tambahan, biaya_stik_tambahan, denda_overtime, perlengkapan_dibawa)
VALUES
  ('BKG-20260407', 0,     0, 0, 'Unit PS4-01 + 2 stik'),
  ('BKG-20260406', 0,     0, 0, 'Unit NSW-01 + 4 stik'),
  ('BKG-20260380', 1, 12000, 0, 'Unit NSW-01 + 4 stik + 1 stik tambahan'),
  ('BKG-20260375', 0,     0, 0, 'Unit PS4-01 + 2 stik');

-- ---------------------------------------------------------------------------
-- 8. tb_jaminan_sewa — PK = nomor_identitas
--    Deposit Tunai memakai nomor kuitansi DEP-YYYYMMDD-NNN.
-- ---------------------------------------------------------------------------
INSERT INTO tb_jaminan_sewa
  (nomor_identitas, id_booking, jenis_jaminan, nominal_deposit,
   waktu_serah, waktu_ambil_balik, status_jaminan)
VALUES
  ('3175010512980003',  'BKG-20260406', 'KTP',           0,      '2026-12-04 10:05:00', NULL,                  'Ditahan'),
  ('DEP-20261201-001',  'BKG-20260375', 'Deposit Tunai', 500000, '2026-12-01 13:00:00', '2026-12-01 23:10:00', 'Dikembalikan'),
  ('9912-0412-00412',   'BKG-20260380', 'SIM',           0,      '2026-12-02 08:00:00', NULL,                  'Disita/Hangus');

-- ---------------------------------------------------------------------------
-- 9. tb_perpanjangan_sewa (1 baris)
-- ---------------------------------------------------------------------------
INSERT INTO tb_perpanjangan_sewa
  (id_perpanjangan, id_booking, waktu_pengajuan, tambahan_durasi,
   biaya_perpanjangan, metode_bayar, batas_kembali_lama, batas_kembali_baru)
VALUES
  ('EXT-20260401', 'BKG-20260401', '2026-12-04 14:10:00', 1, 25000, 'QRIS',
   '2026-12-04 15:00:00', '2026-12-04 16:00:00');
