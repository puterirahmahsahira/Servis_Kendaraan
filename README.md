# Sistem Servis Kendaraan — Tim Calon CEO (Milestone 4)

Repositori proyek tim **Pemrograman Berorientasi Objek (RPL233306)** — Politeknik Negeri Bengkalis.

## Anggota Tim, Peran, dan Modul

| Anggota | Peran | Modul / Tabel |
| :--- | :--- | :--- |
| **Puteri Rahmah Sahira** (`6304250036`) | Ketua Tim & Koordinator Mutu | Transaksi `Servis` (`servis`) |
| **Nur Malasari** (`6304250072`) | Arsitek Model | Master `Jenis Pekerjaan` (`jenis_pekerjaan`) |
| **Fathir Akila Ramadhan** | Koordinator Persistensi (Basis Data) | Master `Kendaraan` (`kendaraan`) |
| **Fitria Nur Nilam Sari** | Koordinator Antarmuka | Master `Pelanggan` (`pelanggan`) |

## Struktur Repositori

```text
.
├── README.md
├── .gitignore
├── serviskendaraan.sql      # Skrip pembuatan database InnoDB + data contoh
├── sitiket.properties       # Contoh konfigurasi koneksi (sandi dikosongkan)
└── src/
    ├── db/                  # Koneksi basis data (membaca sitiket.properties)
    ├── dao/                 # BaseDao & DAO modul (termasuk transaksi FOR UPDATE)
    ├── exception/           # Hirarki AppException & aturan bisnis tema
    ├── gui/                 # BaseForm, MenuUtamaServis, dan Form tiap modul
    ├── model/               # Identifiable, BaseEntity, StatusServis, dan Entity
    ├── util/                # Catatan (pencatatan log ke sitiket.log)
    └── uji/                 # Penguji & UjiSkenarioGagalServis (19 kasus uji)
```

## Cara Menjalankan Singkat

1. Impor `serviskendaraan.sql` ke MySQL (`phpMyAdmin`) untuk membuat database `serviskendaraan` beserta tabel `InnoDB` dan data contoh.
2. Pastikan `sitiket.properties` berada sejajar dengan folder kerja / berkas `.jar` (sesuaikan `url`, `pengguna`, dan `sandi` jika perlu).
3. Sertakan pustaka `mysql-connector-j` di classpath proyek.
4. Jalankan aplikasi utama lewat `gui.MenuUtamaServis` atau jalankan pengujian terpadu lewat `uji.UjiSkenarioGagalServis`.
