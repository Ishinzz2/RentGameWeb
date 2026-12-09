-- ============================================================================
-- DATABASE : db_rental_konsol_game   (SKEMA v5)
-- DBMS     : MySQL 9.4 (Laragon) — InnoDB, utf8mb4 / utf8mb4_unicode_ci
-- ----------------------------------------------------------------------------
-- PERUBAHAN v5 (semua disengaja, lihat docs/SCHEMA-NOTES.md §v5):
--   [V5-1] TABEL BARU tb_karyawan -> pemegang kendali akun admin.
--   [V5-2] `jam_mulai TIME` DIHAPUS. Titik awal waktu kini satu kolom
--          `waktu_mulai DATETIME` (tanggal + jam menyatu). `tgl_main` juga
--          dihapus karena hanya tanggal dari nilai yang sama; aplikasi
--          menurunkannya lewat getter (bukan kolom).
--   [V5-3] `id_jaminan` DIGANTI `nomor_identitas` sebagai PRIMARY KEY.
--          Deposit Tunai memakai nomor kuitansi `DEP-YYYYMMDD-NNN` supaya
--          tetap NOT NULL (PK tidak boleh NULL).
--   [V5-4] TRANSAKSI DIPISAH: induk `tb_booking` + dua anak
--          `tb_sewa` (Bawa Pulang) dan `tb_main_di_tempat` (Di Tempat).
--          Jaminan & perpanjangan tetap FK ke induk (satu titik rujukan).
--   [V5-5] `tb_booking.id_karyawan` -> jejak kasir/admin yang menangani
--          (sinkronisasi keluar-masuk data admin <-> user).
-- Penyesuaian lama P1/P2/P3 dipertahankan.
-- ============================================================================

DROP DATABASE IF EXISTS db_rental_konsol_game;

CREATE DATABASE db_rental_konsol_game
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE db_rental_konsol_game;

-- ============================================================================
-- 1. TABEL MASTER
-- ============================================================================

-- A. tb_member — Data Pelanggan / Penyewa  (P1 email NULL, P2 alamat NULL)
CREATE TABLE tb_member (
  id_member    VARCHAR(10)  NOT NULL,
  nama_lengkap VARCHAR(100) NOT NULL,
  no_hp        VARCHAR(15)  NOT NULL,
  email        VARCHAR(100) NULL,
  alamat       TEXT         NULL,
  tgl_daftar   DATE         NOT NULL,
  CONSTRAINT pk_tb_member       PRIMARY KEY (id_member),
  CONSTRAINT uq_member_no_hp    UNIQUE (no_hp),
  CONSTRAINT uq_member_email    UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- B. tb_karyawan — [V5-1] pemegang kendali akun admin/kasir
CREATE TABLE tb_karyawan (
  id_karyawan   VARCHAR(10)  NOT NULL,
  nama_lengkap  VARCHAR(100) NOT NULL,
  username      VARCHAR(30)  NOT NULL,
  password_hash VARCHAR(160) NOT NULL,   -- format: pbkdf2$iter$saltB64$hashB64
  role          ENUM('Admin', 'Kasir') NOT NULL DEFAULT 'Kasir',
  no_hp         VARCHAR(15)  NULL,
  status_aktif  TINYINT(1)   NOT NULL DEFAULT 1,
  tgl_masuk     DATE         NOT NULL,
  waktu_dibuat  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_tb_karyawan        PRIMARY KEY (id_karyawan),
  CONSTRAINT uq_karyawan_username  UNIQUE (username),
  CONSTRAINT chk_karyawan_nama     CHECK (CHAR_LENGTH(TRIM(nama_lengkap)) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- C. tb_unit_konsol — Perangkat Konsol & Bilik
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

-- D. tb_katalog_game — Judul Game Terinstal per Unit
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
-- 2. TABEL TRANSAKSI — [V5-4] induk + dua anak
-- ============================================================================

-- E. tb_booking — INDUK transaksi (identitas + siklus status + pembayaran)
CREATE TABLE tb_booking (
  id_booking                 VARCHAR(12)                                   NOT NULL,
  id_member                  VARCHAR(10)                                   NOT NULL,
  id_unit                    VARCHAR(10)                                   NOT NULL,
  jenis_sewa                 ENUM('Di Tempat', 'Bawa Pulang')              NOT NULL,
  waktu_mulai                DATETIME                                      NOT NULL,   -- [V5-2]
  durasi_jam                 INT                                           NOT NULL,
  tarif_per_jam_saat_booking INT                                           NOT NULL,
  waktu_checkin              DATETIME                                      NULL,
  waktu_checkout             DATETIME                                      NULL,
  waktu_bayar                DATETIME                                      NULL,
  metode_bayar               ENUM('Tunai', 'QRIS', 'Transfer Bank')        NULL,       -- [P3]
  status_booking             ENUM('Menunggu', 'Berjalan', 'Selesai', 'Batal') NOT NULL DEFAULT 'Menunggu',
  id_karyawan                VARCHAR(10)                                   NULL,       -- [V5-5]
  waktu_dibuat               DATETIME                                      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_tb_booking         PRIMARY KEY (id_booking),
  CONSTRAINT fk_booking_member     FOREIGN KEY (id_member)
    REFERENCES tb_member (id_member) ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_booking_unit       FOREIGN KEY (id_unit)
    REFERENCES tb_unit_konsol (id_unit) ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_booking_karyawan   FOREIGN KEY (id_karyawan)
    REFERENCES tb_karyawan (id_karyawan) ON UPDATE CASCADE ON DELETE SET NULL,
  CONSTRAINT chk_booking_durasi    CHECK (durasi_jam > 0),
  CONSTRAINT chk_booking_tarif     CHECK (tarif_per_jam_saat_booking > 0),
  CONSTRAINT chk_booking_waktu     CHECK (
    waktu_checkout IS NULL OR waktu_checkin IS NULL OR waktu_checkout >= waktu_checkin
  )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- F. tb_sewa — [V5-4] detail transaksi BAWA PULANG
CREATE TABLE tb_sewa (
  id_booking           VARCHAR(12) NOT NULL,
  jumlah_stik_tambahan INT         NOT NULL DEFAULT 0,
  biaya_stik_tambahan  INT         NOT NULL DEFAULT 0,
  denda_overtime       INT         NOT NULL DEFAULT 0,
  perlengkapan_dibawa  VARCHAR(150) NULL,
  CONSTRAINT pk_tb_sewa            PRIMARY KEY (id_booking),
  CONSTRAINT fk_sewa_booking       FOREIGN KEY (id_booking)
    REFERENCES tb_booking (id_booking) ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT chk_sewa_stik         CHECK (jumlah_stik_tambahan >= 0),
  CONSTRAINT chk_sewa_biaya_stik   CHECK (biaya_stik_tambahan >= 0),
  CONSTRAINT chk_sewa_overtime     CHECK (denda_overtime >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- G. tb_main_di_tempat — [V5-4] detail transaksi MAIN DI TEMPAT
--    [V7] `denda_overtime` DIHAPUS dari tabel ini: denda overtime hanya
--         berlaku untuk unit yang dibawa pulang (disimpan di `tb_sewa`).
CREATE TABLE tb_main_di_tempat (
  id_booking           VARCHAR(12) NOT NULL,
  jumlah_stik_tambahan INT         NOT NULL DEFAULT 0,
  biaya_stik_tambahan  INT         NOT NULL DEFAULT 0,
  nomor_bilik_snapshot VARCHAR(20) NULL,
  CONSTRAINT pk_tb_main_di_tempat      PRIMARY KEY (id_booking),
  CONSTRAINT fk_main_booking           FOREIGN KEY (id_booking)
    REFERENCES tb_booking (id_booking) ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT chk_main_stik             CHECK (jumlah_stik_tambahan >= 0),
  CONSTRAINT chk_main_biaya_stik       CHECK (biaya_stik_tambahan >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- H. tb_jaminan_sewa — [V5-3] PK = nomor_identitas (khusus Bawa Pulang)
CREATE TABLE tb_jaminan_sewa (
  nomor_identitas   VARCHAR(30)                                               NOT NULL,
  id_booking        VARCHAR(12)                                               NOT NULL,
  jenis_jaminan     ENUM('KTP', 'SIM', 'Kartu Pelajar/KTM', 'Deposit Tunai')  NOT NULL,
  nominal_deposit   INT                                                       NOT NULL DEFAULT 0,
  waktu_serah       DATETIME                                                  NOT NULL,
  waktu_ambil_balik DATETIME                                                  NULL,
  status_jaminan    ENUM('Ditahan', 'Dikembalikan', 'Disita/Hangus')          NOT NULL DEFAULT 'Ditahan',
  CONSTRAINT pk_tb_jaminan_sewa     PRIMARY KEY (nomor_identitas),
  CONSTRAINT uq_jaminan_booking_jenis UNIQUE (id_booking, jenis_jaminan),
  CONSTRAINT fk_jaminan_booking     FOREIGN KEY (id_booking)
    REFERENCES tb_booking (id_booking) ON UPDATE CASCADE ON DELETE RESTRICT,
  -- Deposit Tunai : nomor kuitansi DEP-* , nominal > 0
  -- Kartu identitas: nomor asli (bukan DEP-*) , nominal = 0
  CONSTRAINT chk_jaminan_kondisional CHECK (
    (jenis_jaminan = 'Deposit Tunai'
       AND nomor_identitas LIKE 'DEP-%'
       AND nominal_deposit > 0)
    OR
    (jenis_jaminan <> 'Deposit Tunai'
       AND nomor_identitas NOT LIKE 'DEP-%'
       AND CHAR_LENGTH(TRIM(nomor_identitas)) > 0
       AND nominal_deposit = 0)
  ),
  CONSTRAINT chk_jaminan_waktu      CHECK (
    waktu_ambil_balik IS NULL OR waktu_ambil_balik >= waktu_serah
  )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- I. tb_perpanjangan_sewa — Riwayat Tambah Durasi (FK ke induk)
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
    REFERENCES tb_booking (id_booking) ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT chk_perpanjangan_durasi   CHECK (tambahan_durasi > 0),
  CONSTRAINT chk_perpanjangan_biaya    CHECK (biaya_perpanjangan >= 0),
  CONSTRAINT chk_perpanjangan_batas    CHECK (batas_kembali_baru > batas_kembali_lama)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 3. TRIGGER ATURAN BISNIS
-- ============================================================================

DELIMITER $$

-- Anak transaksi WAJIB cocok dengan jenis_sewa induk.
CREATE TRIGGER trg_booking_before_insert
BEFORE INSERT ON tb_booking
FOR EACH ROW
BEGIN
  IF NEW.jenis_sewa NOT IN ('Di Tempat', 'Bawa Pulang') THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Aturan Bisnis: jenis_sewa hanya Di Tempat atau Bawa Pulang.';
  END IF;
END$$

-- Jaminan hanya untuk Bawa Pulang.
CREATE TRIGGER trg_jaminan_before_insert
BEFORE INSERT ON tb_jaminan_sewa
FOR EACH ROW
BEGIN
  DECLARE v_jenis VARCHAR(20);

  SELECT jenis_sewa INTO v_jenis FROM tb_booking WHERE id_booking = NEW.id_booking;

  IF v_jenis IS NULL OR v_jenis <> 'Bawa Pulang' THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Aturan Bisnis: jaminan hanya berlaku untuk booking Bawa Pulang.';
  END IF;
END$$

CREATE TRIGGER trg_jaminan_before_update
BEFORE UPDATE ON tb_jaminan_sewa
FOR EACH ROW
BEGIN
  DECLARE v_jenis VARCHAR(20);

  SELECT jenis_sewa INTO v_jenis FROM tb_booking WHERE id_booking = NEW.id_booking;

  IF v_jenis IS NULL OR v_jenis <> 'Bawa Pulang' THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Aturan Bisnis: jaminan hanya berlaku untuk booking Bawa Pulang.';
  END IF;
END$$

-- Bawa Pulang: Berjalan wajib ada jaminan Ditahan; Selesai wajib semua selesai.
CREATE TRIGGER trg_booking_before_update
BEFORE UPDATE ON tb_booking
FOR EACH ROW
BEGIN
  DECLARE v_ditahan INT DEFAULT 0;
  DECLARE v_total   INT DEFAULT 0;

  IF NEW.jenis_sewa = 'Bawa Pulang' THEN
    IF NEW.status_booking = 'Berjalan' AND OLD.status_booking <> 'Berjalan' THEN
      SELECT COUNT(*) INTO v_ditahan
      FROM tb_jaminan_sewa
      WHERE id_booking = NEW.id_booking AND status_jaminan = 'Ditahan';

      IF v_ditahan = 0 THEN
        SIGNAL SQLSTATE '45000'
          SET MESSAGE_TEXT = 'Aturan Bisnis: Bawa Pulang tidak dapat Berjalan sebelum ada jaminan Ditahan.';
      END IF;
    END IF;

    IF NEW.status_booking = 'Selesai' AND OLD.status_booking <> 'Selesai' THEN
      SELECT COUNT(*),
             COALESCE(SUM(CASE WHEN status_jaminan = 'Ditahan' THEN 1 ELSE 0 END), 0)
      INTO v_total, v_ditahan
      FROM tb_jaminan_sewa
      WHERE id_booking = NEW.id_booking;

      IF v_total = 0 OR v_ditahan > 0 THEN
        SIGNAL SQLSTATE '45000'
          SET MESSAGE_TEXT = 'Aturan Bisnis: Bawa Pulang tidak dapat Selesai sebelum semua jaminan diselesaikan.';
      END IF;
    END IF;
  END IF;
END$$

-- Satu booking hanya boleh punya SATU baris anak (sesuai jenis_sewa).
CREATE TRIGGER trg_sewa_cek_jenis
BEFORE INSERT ON tb_sewa
FOR EACH ROW
BEGIN
  DECLARE v_jenis VARCHAR(20);

  SELECT jenis_sewa INTO v_jenis FROM tb_booking WHERE id_booking = NEW.id_booking;

  IF v_jenis IS NULL OR v_jenis <> 'Bawa Pulang' THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Aturan Bisnis: tb_sewa hanya untuk booking Bawa Pulang.';
  END IF;
END$$

CREATE TRIGGER trg_main_cek_jenis
BEFORE INSERT ON tb_main_di_tempat
FOR EACH ROW
BEGIN
  DECLARE v_jenis VARCHAR(20);

  SELECT jenis_sewa INTO v_jenis FROM tb_booking WHERE id_booking = NEW.id_booking;

  IF v_jenis IS NULL OR v_jenis <> 'Di Tempat' THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Aturan Bisnis: tb_main_di_tempat hanya untuk booking Di Tempat.';
  END IF;
END$$

DELIMITER ;
