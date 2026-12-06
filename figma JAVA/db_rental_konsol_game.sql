-- ============================================================================
-- DATABASE : db_rental_konsol_game
-- SUMBER   : ERD_Rental_Konsol_Game_v2.png (Sistem Rental Konsol Game)
-- DBMS     : MySQL / MariaDB (Engine: InnoDB, Charset: utf8mb4)
-- CATATAN  :
--   1. Terdiri dari 3 Tabel Master (tb_member, tb_unit_konsol, tb_katalog_game)
--      dan 3 Tabel Transaksi (tb_booking_sesi, tb_jaminan_sewa, tb_perpanjangan_sewa).
--   2. Seluruh Foreign Key menggunakan ON UPDATE CASCADE & ON DELETE RESTRICT.
--   3. Urutan CREATE TABLE mendahulukan tabel induk/master sebelum tabel anak.
--   4. Aturan bisnis Sewa Bawa Pulang (ERD v2) dijaga pada level aplikasi
--      dan diperkuat dengan Trigger SQL (BEFORE INSERT / BEFORE UPDATE).
-- ============================================================================

DROP DATABASE IF EXISTS db_rental_konsol_game;

CREATE DATABASE db_rental_konsol_game
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE db_rental_konsol_game;

-- ============================================================================
-- 1. TABEL MASTER (3 TABEL)
-- ============================================================================

-- ----------------------------------------------------------------------------
-- A. tb_member (Data Pelanggan / Penyewa)
-- ----------------------------------------------------------------------------
CREATE TABLE tb_member (
  id_member    VARCHAR(10)  NOT NULL,
  nama_lengkap VARCHAR(100) NOT NULL,
  no_hp        VARCHAR(15)  NOT NULL,
  email        VARCHAR(100) NOT NULL,
  alamat       TEXT         NOT NULL,
  tgl_daftar   DATE         NOT NULL,
  CONSTRAINT pk_tb_member       PRIMARY KEY (id_member),
  CONSTRAINT uq_member_no_hp    UNIQUE (no_hp),
  CONSTRAINT uq_member_email    UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- B. tb_unit_konsol (Data Perangkat Konsol & Bilik)
-- ----------------------------------------------------------------------------
CREATE TABLE tb_unit_konsol (
  id_unit            VARCHAR(10)                              NOT NULL,
  nama_konsol        VARCHAR(50)                              NOT NULL,
  nomor_bilik        VARCHAR(20)                              NOT NULL,
  tipe_bilik         ENUM('Reguler', 'VIP')                   NOT NULL,
  tarif_per_jam      INT                                      NOT NULL,
  jumlah_stik_bawaan INT                                      NOT NULL,
  status_unit        ENUM('Tersedia', 'Dipakai', 'Maintenance') NOT NULL DEFAULT 'Tersedia',
  CONSTRAINT pk_tb_unit_konsol    PRIMARY KEY (id_unit),
  CONSTRAINT chk_unit_tarif       CHECK (tarif_per_jam > 0),
  CONSTRAINT chk_unit_stik_bawaan CHECK (jumlah_stik_bawaan >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- C. tb_katalog_game (Daftar Judul Game Terinstal per Unit Konsol)
-- ----------------------------------------------------------------------------
CREATE TABLE tb_katalog_game (
  id_game     VARCHAR(10)  NOT NULL,
  id_unit     VARCHAR(10)  NOT NULL,
  judul_game  VARCHAR(100) NOT NULL,
  genre       VARCHAR(50)  NOT NULL,
  rating_usia VARCHAR(10)  NOT NULL,
  CONSTRAINT pk_tb_katalog_game       PRIMARY KEY (id_game),
  CONSTRAINT uq_katalog_unit_judul    UNIQUE (id_unit, judul_game),
  CONSTRAINT fk_katalog_unit          FOREIGN KEY (id_unit)
    REFERENCES tb_unit_konsol (id_unit)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 2. TABEL TRANSAKSI (3 TABEL)
-- ============================================================================

-- ----------------------------------------------------------------------------
-- D. tb_booking_sesi (Reservasi, Sesi Main / Bawa Pulang, dan Pembayaran)
-- ----------------------------------------------------------------------------
CREATE TABLE tb_booking_sesi (
  id_booking                 VARCHAR(12)                                   NOT NULL,
  id_member                  VARCHAR(10)                                   NOT NULL,
  id_unit                    VARCHAR(10)                                   NOT NULL,
  jenis_sewa                 ENUM('Di Tempat', 'Bawa Pulang')              NOT NULL DEFAULT 'Di Tempat',
  tgl_main                   DATE                                          NOT NULL,
  jam_mulai                  TIME                                          NOT NULL,
  durasi_jam                 INT                                           NOT NULL,
  tarif_per_jam_saat_booking INT                                           NOT NULL,
  jumlah_stik_tambahan       INT                                           NOT NULL DEFAULT 0,
  biaya_stik_tambahan        INT                                           NOT NULL DEFAULT 0,
  denda_overtime             INT                                           NOT NULL DEFAULT 0,
  waktu_checkin              DATETIME                                      NULL,
  waktu_checkout             DATETIME                                      NULL,
  waktu_bayar                DATETIME                                      NULL,
  metode_bayar               ENUM('Tunai', 'QRIS', 'Transfer Bank')        NOT NULL,
  status_booking             ENUM('Menunggu', 'Berjalan', 'Selesai', 'Batal') NOT NULL DEFAULT 'Menunggu',
  CONSTRAINT pk_tb_booking_sesi        PRIMARY KEY (id_booking),
  CONSTRAINT fk_booking_member         FOREIGN KEY (id_member)
    REFERENCES tb_member (id_member)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,
  CONSTRAINT fk_booking_unit           FOREIGN KEY (id_unit)
    REFERENCES tb_unit_konsol (id_unit)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,
  CONSTRAINT chk_booking_durasi        CHECK (durasi_jam > 0),
  CONSTRAINT chk_booking_tarif         CHECK (tarif_per_jam_saat_booking > 0),
  CONSTRAINT chk_booking_jml_stik      CHECK (jumlah_stik_tambahan >= 0),
  CONSTRAINT chk_booking_biaya_stik    CHECK (biaya_stik_tambahan >= 0),
  CONSTRAINT chk_booking_overtime      CHECK (denda_overtime >= 0),
  CONSTRAINT chk_booking_waktu_sesi    CHECK (
    waktu_checkout IS NULL
    OR waktu_checkin IS NULL
    OR waktu_checkout >= waktu_checkin
  )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- E. tb_jaminan_sewa (Jaminan Fisik / Deposit Khusus Sewa Bawa Pulang)
-- ----------------------------------------------------------------------------
CREATE TABLE tb_jaminan_sewa (
  id_jaminan        VARCHAR(12)                                               NOT NULL,
  id_booking        VARCHAR(12)                                               NOT NULL,
  jenis_jaminan     ENUM('KTP', 'SIM', 'Kartu Pelajar/KTM', 'Deposit Tunai')  NOT NULL,
  nomor_identitas   VARCHAR(30)                                               NULL,
  nominal_deposit   INT                                                       NOT NULL DEFAULT 0,
  waktu_serah       DATETIME                                                  NOT NULL,
  waktu_ambil_balik DATETIME                                                  NULL,
  status_jaminan    ENUM('Ditahan', 'Dikembalikan', 'Disita/Hangus')          NOT NULL DEFAULT 'Ditahan',
  CONSTRAINT pk_tb_jaminan_sewa        PRIMARY KEY (id_jaminan),
  CONSTRAINT fk_jaminan_booking        FOREIGN KEY (id_booking)
    REFERENCES tb_booking_sesi (id_booking)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,
  CONSTRAINT chk_jaminan_kondisional   CHECK (
    (jenis_jaminan = 'Deposit Tunai' AND nominal_deposit > 0 AND nomor_identitas IS NULL)
    OR
    (jenis_jaminan <> 'Deposit Tunai' AND nomor_identitas IS NOT NULL AND CHAR_LENGTH(TRIM(nomor_identitas)) > 0 AND nominal_deposit = 0)
  ),
  CONSTRAINT chk_jaminan_waktu         CHECK (
    waktu_ambil_balik IS NULL
    OR waktu_ambil_balik >= waktu_serah
  )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- F. tb_perpanjangan_sewa (Riwayat Tambah Durasi / Extend)
-- ----------------------------------------------------------------------------
CREATE TABLE tb_perpanjangan_sewa (
  id_perpanjangan    VARCHAR(12)                             NOT NULL,
  id_booking         VARCHAR(12)                             NOT NULL,
  waktu_pengajuan    DATETIME                                NOT NULL,
  tambahan_durasi    INT                                     NOT NULL,
  biaya_perpanjangan INT                                     NOT NULL,
  metode_bayar       ENUM('Tunai', 'QRIS', 'Transfer Bank')  NOT NULL,
  batas_kembali_lama DATETIME                                NOT NULL,
  batas_kembali_baru DATETIME                                NOT NULL,
  CONSTRAINT pk_tb_perpanjangan_sewa   PRIMARY KEY (id_perpanjangan),
  CONSTRAINT fk_perpanjangan_booking   FOREIGN KEY (id_booking)
    REFERENCES tb_booking_sesi (id_booking)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,
  CONSTRAINT chk_perpanjangan_durasi   CHECK (tambahan_durasi > 0),
  CONSTRAINT chk_perpanjangan_biaya    CHECK (biaya_perpanjangan >= 0),
  CONSTRAINT chk_perpanjangan_batas    CHECK (batas_kembali_baru > batas_kembali_lama)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 3. TRIGGER ATURAN BISNIS SEWA BAWA PULANG (ERD v2)
-- ============================================================================
-- Aturan Bisnis yang dijaga pada level aplikasi dan diperkuat di database:
--   1. tb_jaminan_sewa HANYA berlaku untuk booking dengan jenis_sewa = 'Bawa Pulang'.
--   2. Booking 'Bawa Pulang' hanya bisa masuk status 'Berjalan' (Serah Unit / Check-In)
--      jika sudah ada record di tb_jaminan_sewa berstatus 'Ditahan'.
--   3. Booking 'Bawa Pulang' hanya bisa masuk status 'Selesai' (Terima Kembali)
--      jika sudah ada jaminan dan TIDAK ADA lagi jaminan berstatus 'Ditahan'
--      (seluruh jaminan terkait sudah 'Dikembalikan' atau 'Disita/Hangus').
-- ============================================================================

DELIMITER $$

CREATE TRIGGER trg_jaminan_before_insert
BEFORE INSERT ON tb_jaminan_sewa
FOR EACH ROW
BEGIN
  DECLARE v_jenis_sewa VARCHAR(20);

  SELECT jenis_sewa INTO v_jenis_sewa
  FROM tb_booking_sesi
  WHERE id_booking = NEW.id_booking;

  IF v_jenis_sewa IS NULL OR v_jenis_sewa <> 'Bawa Pulang' THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Aturan Bisnis: tb_jaminan_sewa hanya berlaku untuk booking dengan jenis_sewa = Bawa Pulang.';
  END IF;
END$$

CREATE TRIGGER trg_jaminan_before_update
BEFORE UPDATE ON tb_jaminan_sewa
FOR EACH ROW
BEGIN
  DECLARE v_jenis_sewa VARCHAR(20);

  SELECT jenis_sewa INTO v_jenis_sewa
  FROM tb_booking_sesi
  WHERE id_booking = NEW.id_booking;

  IF v_jenis_sewa IS NULL OR v_jenis_sewa <> 'Bawa Pulang' THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Aturan Bisnis: tb_jaminan_sewa hanya berlaku untuk booking dengan jenis_sewa = Bawa Pulang.';
  END IF;
END$$

CREATE TRIGGER trg_booking_before_update
BEFORE UPDATE ON tb_booking_sesi
FOR EACH ROW
BEGIN
  DECLARE v_cnt_ditahan INT DEFAULT 0;
  DECLARE v_cnt_total   INT DEFAULT 0;

  IF NEW.jenis_sewa = 'Bawa Pulang' THEN
    -- Blokir Check-In / Serah Unit ke status 'Berjalan' jika belum ada jaminan 'Ditahan'
    IF NEW.status_booking = 'Berjalan' AND OLD.status_booking <> 'Berjalan' THEN
      SELECT COUNT(*) INTO v_cnt_ditahan
      FROM tb_jaminan_sewa
      WHERE id_booking = NEW.id_booking
        AND status_jaminan = 'Ditahan';

      IF v_cnt_ditahan = 0 THEN
        SIGNAL SQLSTATE '45000'
          SET MESSAGE_TEXT = 'Aturan Bisnis: Booking Bawa Pulang tidak dapat Berjalan sebelum ada jaminan berstatus Ditahan.';
      END IF;
    END IF;

    -- Blokir Check-Out / Terima Kembali ke status 'Selesai' jika masih ada jaminan 'Ditahan'
    IF NEW.status_booking = 'Selesai' AND OLD.status_booking <> 'Selesai' THEN
      SELECT COUNT(*),
             SUM(CASE WHEN status_jaminan = 'Ditahan' THEN 1 ELSE 0 END)
      INTO v_cnt_total, v_cnt_ditahan
      FROM tb_jaminan_sewa
      WHERE id_booking = NEW.id_booking;

      IF v_cnt_total = 0 OR COALESCE(v_cnt_ditahan, 0) > 0 THEN
        SIGNAL SQLSTATE '45000'
          SET MESSAGE_TEXT = 'Aturan Bisnis: Booking Bawa Pulang tidak dapat Selesai sebelum semua jaminan berstatus Dikembalikan atau Disita/Hangus.';
      END IF;
    END IF;
  END IF;
END$$

DELIMITER ;

-- ============================================================================
-- 4. DATA DUMMY UJI RELASI (SKENARIO 'Di Tempat' & 'Bawa Pulang')
-- ============================================================================

-- 4.1 Data Master: tb_member (5 baris)
INSERT INTO tb_member (id_member, nama_lengkap, no_hp, email, alamat, tgl_daftar) VALUES
  ('MBR-001', 'Raka Pratama',   '081234567801', 'raka.pratama@mail.com',   'Jl. Sudirman No. 45, Jakarta Pusat',    '2026-01-12'),
  ('MBR-005', 'Fajar Nugroho',  '081234567805', 'fajar.nugroho@mail.com',  'Jl. Diponegoro No. 18, Jakarta Timur',  '2026-02-20'),
  ('MBR-006', 'Yogi Saputra',   '081234567806', 'yogi.saputra@mail.com',   'Jl. Kemang Raya No. 7, Jakarta Selatan','2026-03-05'),
  ('MBR-009', 'Kevin Mahendra', '081234567809', 'kevin.mahendra@mail.com', 'Jl. Kenanga No. 12, Jakarta Selatan',   '2026-12-02'),
  ('MBR-010', 'Maya Putri',     '081234567810', 'maya.putri@mail.com',     'Jl. Melati No. 8, Depok',               '2026-12-04');

-- 4.2 Data Master: tb_unit_konsol (5 baris — mencakup Reguler/VIP & Tersedia/Dipakai/Maintenance)
INSERT INTO tb_unit_konsol (id_unit, nama_konsol, nomor_bilik, tipe_bilik, tarif_per_jam, jumlah_stik_bawaan, status_unit) VALUES
  ('PS5-02', 'PlayStation 5 Slim',   'Bilik 02', 'Reguler', 15000, 2, 'Tersedia'),
  ('PS5-03', 'PlayStation 5 Pro',    'Bilik 03', 'VIP',     25000, 2, 'Dipakai'),
  ('PS5-05', 'PlayStation 5 Pro',    'Bilik 05', 'VIP',     25000, 2, 'Maintenance'),
  ('NSW-01', 'Nintendo Switch OLED', 'Bilik 07', 'Reguler', 12000, 4, 'Dipakai'),
  ('PS4-01', 'PlayStation 4 Pro',    'Bilik 08', 'Reguler', 10000, 2, 'Tersedia');

-- 4.3 Data Master: tb_katalog_game (5 baris — menguji FK & Composite UNIQUE id_unit + judul_game)
INSERT INTO tb_katalog_game (id_game, id_unit, judul_game, genre, rating_usia) VALUES
  ('GM-001', 'PS5-02', 'EA Sports FC 26',     'Sports', 'E'),
  ('GM-002', 'PS5-02', 'NBA 2K26',            'Sports', 'E'),
  ('GM-003', 'PS5-03', 'Spider-Man 2',        'Action', '16+'),
  ('GM-004', 'PS5-03', 'God of War Ragnarok', 'RPG',    '18+'),
  ('GM-005', 'NSW-01', 'Mario Kart 8 Deluxe', 'Party',  'E');

-- 4.4 Data Transaksi: tb_booking_sesi (6 baris — mencakup Di Tempat & Bawa Pulang)
-- Catatan: Booking Bawa Pulang dimasukkan bertahap (Menunggu -> Jaminan -> UPDATE status)
-- agar seluruh alur bisnis teruji langsung melewati trigger database!
INSERT INTO tb_booking_sesi (
  id_booking, id_member, id_unit, jenis_sewa,
  tgl_main, jam_mulai, durasi_jam, tarif_per_jam_saat_booking,
  jumlah_stik_tambahan, biaya_stik_tambahan, denda_overtime,
  waktu_checkin, waktu_checkout, waktu_bayar, metode_bayar, status_booking
) VALUES
  -- (1) Di Tempat - Berjalan (Raka, PS5-03, tanpa jaminan, ada perpanjangan +1 jam)
  ('BKG-20260401', 'MBR-001', 'PS5-03', 'Di Tempat',
   '2026-12-04', '13:00:00', 2, 25000,
   1, 10000, 0,
   '2026-12-04 13:02:00', NULL, NULL, 'QRIS', 'Berjalan'),

  -- (2) Di Tempat - Selesai (Raka, PS5-02, tanpa jaminan, ada perpanjangan +1 jam)
  ('BKG-20260382', 'MBR-001', 'PS5-02', 'Di Tempat',
   '2026-12-01', '19:00:00', 2, 15000,
   0, 0, 0,
   '2026-12-01 19:00:00', '2026-12-01 22:00:00', '2026-12-01 22:02:00', 'Tunai', 'Selesai'),

  -- (3) Bawa Pulang - Menunggu (Maya, PS4-01, 48 jam = Est Rp 480.000, BELUM ada jaminan)
  ('BKG-20260407', 'MBR-010', 'PS4-01', 'Bawa Pulang',
   '2026-12-05', '09:00:00', 48, 10000,
   0, 0, 0,
   NULL, NULL, NULL, 'Transfer Bank', 'Menunggu'),

  -- (4) Bawa Pulang - Akan masuk Berjalan setelah JMN-20260406 dicatat (Kevin, NSW-01, 24 jam = Rp 288.000)
  ('BKG-20260406', 'MBR-009', 'NSW-01', 'Bawa Pulang',
   '2026-12-04', '10:00:00', 24, 12000,
   0, 0, 0,
   '2026-12-04 10:05:00', NULL, NULL, 'Transfer Bank', 'Menunggu'),

  -- (5) Bawa Pulang - Akan masuk Selesai setelah JMN-20260380 Disita/Hangus (Fajar, NSW-01, 14 jam + 1 stik = Rp 180.000)
  ('BKG-20260380', 'MBR-005', 'NSW-01', 'Bawa Pulang',
   '2026-12-02', '08:00:00', 14, 12000,
   1, 12000, 0,
   '2026-12-02 08:00:00', '2026-12-02 22:00:00', '2026-12-02 22:05:00', 'Tunai', 'Menunggu'),

  -- (6) Bawa Pulang - Akan masuk Selesai setelah JMN-20260375 Dikembalikan (Yogi, PS4-01, 10 jam = Rp 100.000)
  ('BKG-20260375', 'MBR-006', 'PS4-01', 'Bawa Pulang',
   '2026-12-01', '13:00:00', 10, 10000,
   0, 0, 0,
   '2026-12-01 13:00:00', '2026-12-01 23:00:00', '2026-12-01 23:10:00', 'QRIS', 'Menunggu');

-- 4.5 Data Transaksi: tb_jaminan_sewa (3 baris — khusus booking 'Bawa Pulang')
INSERT INTO tb_jaminan_sewa (
  id_jaminan, id_booking, jenis_jaminan, nomor_identitas, nominal_deposit,
  waktu_serah, waktu_ambil_balik, status_jaminan
) VALUES
  ('JMN-20260406', 'BKG-20260406', 'KTP',           '3175010512980003', 0,      '2026-12-04 10:05:00', NULL,                  'Ditahan'),
  ('JMN-20260375', 'BKG-20260375', 'Deposit Tunai', NULL,               500000, '2026-12-01 13:00:00', '2026-12-01 23:10:00', 'Dikembalikan'),
  ('JMN-20260380', 'BKG-20260380', 'SIM',           '9912-0412-00412',  0,      '2026-12-02 08:00:00', NULL,                  'Disita/Hangus');

-- Jalankan transisi status Bawa Pulang melalui UPDATE (tervalidasi oleh trg_booking_before_update)
UPDATE tb_booking_sesi SET status_booking = 'Berjalan' WHERE id_booking = 'BKG-20260406';
UPDATE tb_booking_sesi SET status_booking = 'Selesai'  WHERE id_booking = 'BKG-20260380';
UPDATE tb_booking_sesi SET status_booking = 'Selesai'  WHERE id_booking = 'BKG-20260375';

-- 4.6 Data Transaksi: tb_perpanjangan_sewa (3 baris — Di Tempat & Bawa Pulang)
INSERT INTO tb_perpanjangan_sewa (
  id_perpanjangan, id_booking, waktu_pengajuan, tambahan_durasi,
  biaya_perpanjangan, metode_bayar, batas_kembali_lama, batas_kembali_baru
) VALUES
  ('EXT-20260401', 'BKG-20260401', '2026-12-04 14:10:00', 1,  25000,  'QRIS',          '2026-12-04 15:00:00', '2026-12-04 16:00:00'),
  ('EXT-20260382', 'BKG-20260382', '2026-12-01 20:30:00', 1,  15000,  'Tunai',         '2026-12-01 21:00:00', '2026-12-01 22:00:00'),
  ('EXT-20260406', 'BKG-20260406', '2026-12-04 18:00:00', 24, 288000, 'Transfer Bank', '2026-12-05 10:00:00', '2026-12-06 10:00:00');
