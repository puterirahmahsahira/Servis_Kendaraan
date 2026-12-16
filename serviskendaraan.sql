-- Skrip SQL lengkap Sistem Servis Kendaraan (Tim Calon CEO - Milestone 4)
-- Mesin tabel wajib InnoDB agar transaksi (FOR UPDATE) dan foreign key berfungsi.

CREATE DATABASE IF NOT EXISTS serviskendaraan
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE serviskendaraan;

DROP TABLE IF EXISTS servis;
DROP TABLE IF EXISTS kendaraan;
DROP TABLE IF EXISTS jenis_pekerjaan;
DROP TABLE IF EXISTS pelanggan;

CREATE TABLE pelanggan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    telepon VARCHAR(20) NOT NULL,
    alamat VARCHAR(200) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE kendaraan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    plat_nomor VARCHAR(20) NOT NULL UNIQUE,
    merek VARCHAR(60) NOT NULL,
    tahun INT NOT NULL,
    pelanggan_id INT NOT NULL,
    CONSTRAINT fk_kendaraan_pelanggan
        FOREIGN KEY (pelanggan_id) REFERENCES pelanggan(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE jenis_pekerjaan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL UNIQUE,
    tarif INT NOT NULL
) ENGINE=InnoDB;

CREATE TABLE servis (
    id INT AUTO_INCREMENT PRIMARY KEY,
    kendaraan_id INT NOT NULL,
    jenis_pekerjaan_id INT NOT NULL,
    tanggal_masuk VARCHAR(20) NOT NULL,
    keluhan VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL,
    biaya DOUBLE NOT NULL DEFAULT 0,
    CONSTRAINT fk_servis_kendaraan
        FOREIGN KEY (kendaraan_id) REFERENCES kendaraan(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_servis_jenis_pekerjaan
        FOREIGN KEY (jenis_pekerjaan_id) REFERENCES jenis_pekerjaan(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;

-- Data contoh minimal 5 baris per tabel master
INSERT INTO pelanggan (nama, telepon, alamat) VALUES
    ('Budi Santoso', '081234567890', 'Jl. Jend. Sudirman No. 12, Bengkalis'),
    ('Siti Aminah', '081234567891', 'Jl. Ahmad Yani No. 5, Bengkalis'),
    ('Rahmat Hidayat', '081234567892', 'Jl. Antara No. 18, Bengkalis'),
    ('Dewi Lestari', '081234567893', 'Jl. Pattimura No. 9, Bengkalis'),
    ('Andi Pratama', '081234567894', 'Jl. Hangtuah No. 21, Bengkalis');

INSERT INTO kendaraan (plat_nomor, merek, tahun, pelanggan_id) VALUES
    ('BM1001AA', 'Honda Beat', 2021, 1),
    ('BM1002BB', 'Yamaha NMAX', 2022, 1),
    ('BM1003CC', 'Toyota Avanza', 2020, 2),
    ('BM1004DD', 'Honda Vario', 2023, 3),
    ('BM1005EE', 'Suzuki Ertiga', 2019, 4);

INSERT INTO jenis_pekerjaan (nama, tarif) VALUES
    ('Ganti Oli Standar', 65000),
    ('Servis Ringan / Tune Up', 120000),
    ('Servis Rem Lengkap', 85000),
    ('Ganti Kampas Kopling', 175000),
    ('Pembersihan Injeksi', 150000);

INSERT INTO servis (kendaraan_id, jenis_pekerjaan_id, tanggal_masuk, keluhan, status, biaya) VALUES
    (1, 1, '2026-12-08', 'Oli mesin sudah lama tidak diganti', 'DIAMBIL', 65000),
    (3, 2, '2026-12-09', 'Tarikan mesin terasa berat', 'DIKERJAKAN', 0),
    (4, 3, '2026-12-10', 'Rem depan berbunyi saat ditekan', 'MASUK', 0),
    (5, 2, '2026-12-10', 'Mesin brebet saat pagi hari', 'SELESAI', 120000);
