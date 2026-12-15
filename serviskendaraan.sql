CREATE DATABASE IF NOT EXISTS serviskendaraan;
USE serviskendaraan;

CREATE TABLE IF NOT EXISTS pelanggan (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    nama    VARCHAR(100) NOT NULL,
    telepon VARCHAR(20)  NOT NULL,
    alamat  VARCHAR(200) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS kendaraan (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    plat_nomor   VARCHAR(20)  NOT NULL UNIQUE,
    merek        VARCHAR(100) NOT NULL,
    tahun        INT          NOT NULL,
    pelanggan_id INT          NOT NULL,
    CONSTRAINT fk_kendaraan_pelanggan
        FOREIGN KEY (pelanggan_id) REFERENCES pelanggan (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS jenis_pekerjaan (
    id    INT AUTO_INCREMENT PRIMARY KEY,
    nama  VARCHAR(100) NOT NULL,
    biaya DOUBLE       NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS servis (
    id                 INT AUTO_INCREMENT PRIMARY KEY,
    kendaraan_id       INT          NOT NULL,
    jenis_pekerjaan_id INT          NOT NULL,
    tanggal_masuk      VARCHAR(20)  NOT NULL,
    keluhan            VARCHAR(200) NOT NULL,
    status             VARCHAR(20)  NOT NULL,
    biaya              DOUBLE       NOT NULL,
    CONSTRAINT fk_servis_kendaraan
        FOREIGN KEY (kendaraan_id) REFERENCES kendaraan (id),
    CONSTRAINT fk_servis_pekerjaan
        FOREIGN KEY (jenis_pekerjaan_id) REFERENCES jenis_pekerjaan (id)
) ENGINE=InnoDB;

INSERT INTO pelanggan (nama, telepon, alamat) VALUES
('Ahmad Fauzi', '081234567890', 'Jl. Sudirman No. 10, Bengkalis'),
('Budi Santoso', '08127000001', 'Jl. Antara No. 2, Bengkalis'),
('Siti Aminah', '08127000002', 'Jl. Bantan No. 4, Bengkalis'),
('Rahmat Hidayat', '08127000004', 'Jl. Bengkalis No. 8'),
('Dewi Lestari', '08127000005', 'Jl. Utama No. 12, Bengkalis');

INSERT INTO kendaraan (plat_nomor, merek, tahun, pelanggan_id) VALUES
('BM1234AA', 'Toyota Avanza', 1999, 1),
('BM2345BB', 'Honda Vario', 2021, 1),
('BM7642CC', 'Yamaha NMAX', 1998, 2),
('BM6304BS', 'Honda Beat Street', 2020, 3),
('BM8888DD', 'Suzuki Ertiga', 2022, 4);

INSERT INTO jenis_pekerjaan (nama, biaya) VALUES
('Servis Berkala', 150000),
('Ganti Oli Mesin', 75000),
('Tune Up Lengkap', 200000),
('Servis Rem', 100000),
('Ganti Aki', 350000);

INSERT INTO servis (kendaraan_id, jenis_pekerjaan_id, tanggal_masuk, keluhan, status, biaya) VALUES
(1, 1, '2026-12-01', 'Tarikan mesin berat', 'ANTRI', 150000),
(2, 2, '2026-12-02', 'Oli sudah waktunya ganti', 'SELESAI', 75000),
(3, 3, '2026-12-03', 'Mesin brebet saat jalan', 'DIKERJAKAN', 200000),
(4, 4, '2026-12-04', 'Rem depan berdecit', 'BATAL', 100000),
(5, 5, '2026-12-05', 'Starter tidak menyala', 'SELESAI', 350000);
