-- ============================================================================
-- DATABASE : db_rental_konsol_game
-- SUMBER   : "figma JAVA/db_rental_konsol_game.sql" (ERD_Rental_Konsol_Game_v2.png)
-- DBMS     : MySQL 9.4 (Laragon) — InnoDB, utf8mb4 / utf8mb4_unicode_ci
-- ----------------------------------------------------------------------------
-- PENYESUAIAN TERHADAP DDL KANONIK (hanya 3, semuanya WAJIB; lihat
-- docs/SCHEMA-NOTES.md untuk alasan lengkap):
--   [P1] tb_member.email  : NOT NULL  -> NULL
--        Alasan: Sub-PRD §2.A menetapkan email OPSIONAL pada form Member.
--   [P2] tb_member.alamat : NOT NULL  -> NULL
--        Alasan: Sub-PRD §2.A menetapkan alamat OPSIONAL, dan Dataset v2
--                mewajibkan alamat Maya Putri (MBR-010) KOSONG sebagai demo
--                Alert/Peringatan-Lunak.
--   [P3] tb_booking_sesi.metode_bayar : NOT NULL -> NULL
--        Alasan: form "Buat Booking Baru" pada Sub-PRD §2.A TIDAK memiliki
--                field metode_bayar; nilai baru terisi saat Check-Out.
--                Tanpa penyesuaian ini, INSERT booking mustahil dilakukan
--                dari alur yang didokumentasikan.
-- Semua ENUM, CHECK, FOREIGN KEY, dan TRIGGER dipertahankan PERSIS.
-- ============================================================================

DROP DATABASE IF EXISTS db_rental_konsol_game;

CREATE DATABASE db_rental_konsol_game
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE db_rental_konsol_game;

-- ============================================================================
-- 1. TABEL MASTER (3 TABEL)
-- ============================================================================

-- A. tb_member — Data Pelanggan / Penyewa
CREATE TABLE tb_member (
  id_member    VARCHAR(10)  NOT NULL,
  nama_lengkap VARCHAR(100) NOT NULL,
  no_hp        VARCHAR(15)  NOT NULL,
  email        VARCHAR(100) NULL,                -- [P1]
  alamat       TEXT         NULL,                -- [P2]
  tgl_daftar   DATE         NOT NULL,
  CONSTRAINT pk_tb_member       PRIMARY KEY (id_member),
  CONSTRAINT uq_member_no_hp    UNIQUE (no_hp),
  CONSTRAINT uq_member_email    UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- B. tb_unit_konsol — Perangkat Konsol & Bilik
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

-- C. tb_katalog_game — Judul Game Terinstal per Unit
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

-- D. tb_booking_sesi — Reservasi, Sesi Main / Bawa Pulang, dan Pembayaran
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
  metode_bayar               ENUM('Tunai', 'QRIS', 'Transfer Bank')        NULL,   -- [P3]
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

-- E. tb_jaminan_sewa — Jaminan Fisik / Deposit (KHUSUS Bawa Pulang)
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

-- F. tb_perpanjangan_sewa — Riwayat Tambah Durasi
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
--   1. tb_jaminan_sewa HANYA berlaku untuk booking jenis_sewa = 'Bawa Pulang'.
--   2. Booking 'Bawa Pulang' hanya bisa 'Berjalan' bila sudah ada jaminan 'Ditahan'.
--   3. Booking 'Bawa Pulang' hanya bisa 'Selesai' bila tidak ada lagi jaminan
--      berstatus 'Ditahan'.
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
    -- Blokir Serah Unit -> 'Berjalan' bila belum ada jaminan 'Ditahan'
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

    -- Blokir Terima Kembali -> 'Selesai' bila masih ada jaminan 'Ditahan'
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
