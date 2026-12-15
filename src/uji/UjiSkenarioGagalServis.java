package uji;

import dao.JenisPekerjaanDao;
import dao.KendaraanDao;
import dao.PelangganDao;
import dao.ServisDao;
import exception.AntrianPekerjaanPenuhException;
import exception.AppException;
import exception.BatasServisPelangganException;
import exception.DataDirujukException;
import exception.JenisPekerjaanSudahAdaException;
import exception.KendaraanSedangServisException;
import exception.PlatNomorGandaException;
import exception.ServisSudahDiambilException;
import exception.StatusTidakSahException;
import exception.ValidationException;
import model.JenisPekerjaan;
import model.Kendaraan;
import model.Pelanggan;
import model.Servis;
import model.StatusServis;
import util.Catatan;

import java.util.concurrent.CountDownLatch;

/**
 * Seluruh skenario gagal Tim Calon CEO - Servis Kendaraan (19 kasus dari 4 modul anggota).
 * Setiap kasus menyatakan hasil yang diharapkan, termasuk penolakan dan keutuhan tabel.
 */
public class UjiSkenarioGagalServis {

    private static final ServisDao DAO = new ServisDao();
    private static final PelangganDao PELANGGAN_DAO = new PelangganDao();
    private static final KendaraanDao KENDARAAN_DAO = new KendaraanDao();
    private static final JenisPekerjaanDao PEKERJAAN_DAO = new JenisPekerjaanDao();

    public static void main(String[] args) throws InterruptedException {
        Penguji uji = new Penguji();
        try {
            ujiPelanggan(uji);
            ujiKendaraan(uji);
            ujiJenisPekerjaan(uji);
            ujiServis(uji);
        } catch (AppException e) {
            uji.periksa("Skenario berjalan sampai selesai", false,
                    e.pesanPengguna());
            Catatan.kesalahan(e);
        }
        uji.ringkasan();
    }

    /** Kasus 1-4: Modul Pelanggan (Fitria Nur Nilam Sari). */
    private static void ujiPelanggan(Penguji uji) throws AppException {
        // Kasus 1: validasi isian entitas Pelanggan tanpa menyentuh basis data
        uji.harusDitolak("Telepon pelanggan kurang dari 10 angka",
                ValidationException.class,
                () -> new Pelanggan("Tes Pelanggan", "08123", "Bengkalis").validasi());

        Pelanggan pB = pastikanPelanggan("Pelanggan Uji B", "08120000002", "Bengkalis");
        Kendaraan kB1 = pastikanKendaraan("BM9003UJI", "Honda Brio", 2021, pB.getId());
        Kendaraan kB2 = pastikanKendaraan("BM9004UJI", "Suzuki Ertiga", 2022, pB.getId());
        Kendaraan kB3 = pastikanKendaraan("BM9005UJI", "Daihatsu Sigra", 2023, pB.getId());
        JenisPekerjaan jp1 = pastikanPekerjaan("Servis Rem Uji", 60000);
        JenisPekerjaan jp2 = pastikanPekerjaan("Ganti Filter Uji", 45000);
        bersihkanServisUji(jp1, jp2, kB1, kB2, kB3);

        daftar(kB1, jp1, "Kampas rem");
        daftar(kB2, jp2, "Filter udara");

        // Kasus 2: batas servis aktif per pelanggan (maksimal 2)
        uji.harusDitolak("Pelanggan B melebihi batas 2 servis aktif",
                BatasServisPelangganException.class,
                () -> daftar(kB3, jp2, "Filter oli rembes"));

        // Kasus 3: penolakan kunci tamu saat menghapus pelanggan yang punya kendaraan
        uji.harusDitolak("Hapus pelanggan yang masih memiliki kendaraan",
                DataDirujukException.class,
                () -> PELANGGAN_DAO.hapus(pB.getId()));

        // Kasus 4: periksa isi tabel sesudah penolakan
        boolean masihAda = PELANGGAN_DAO.cariId(pB.getId()) != null;
        int aktifB = DAO.servisAktifPelanggan(pB.getId());
        boolean kB3Kosong = DAO.cariKendaraan(kB3.getId()).isEmpty();
        uji.periksa("Data pelanggan tetap utuh dan servis aktif tidak melampaui batas",
                masihAda && aktifB == ServisDao.BATAS_SERVIS_PELANGGAN && kB3Kosong,
                "pelanggan ada=" + masihAda + ", servis aktif=" + aktifB);
    }

    /** Kasus 5-9: Modul Kendaraan (Fathir Akila Ramadhan). */
    private static void ujiKendaraan(Penguji uji) throws AppException {
        // Kasus 5: validasi isian entitas Kendaraan tanpa menyentuh basis data
        uji.harusDitolak("Tahun kendaraan tidak logis (1850)",
                ValidationException.class,
                () -> new Kendaraan("BM7777XX", "Honda Civic", 1850, 1).validasi());

        Pelanggan pA = pastikanPelanggan("Pelanggan Uji A", "08120000001", "Bengkalis");
        Kendaraan kA1 = pastikanKendaraan("BM9001UJI", "Toyota Avanza", 2020, pA.getId());
        JenisPekerjaan jp1 = pastikanPekerjaan("Servis Rem Uji", 60000);
        JenisPekerjaan jp2 = pastikanPekerjaan("Ganti Filter Uji", 45000);
        bersihkanServisUji(jp1, jp2, kA1);

        int jumlahAwal = KENDARAAN_DAO.ambilSemua().size();

        // Kasus 6: skenario kegagalan baru modul Kendaraan (plat nomor ganda)
        uji.harusDitolak("Simpan kendaraan dengan plat nomor ganda (" + kA1.getPlatNomor() + ")",
                PlatNomorGandaException.class,
                () -> KENDARAAN_DAO.simpan(
                        new Kendaraan(kA1.getPlatNomor(), "Yamaha Mio", 2023, pA.getId())));

        daftar(kA1, jp1, "Rem depan bunyi");

        // Kasus 7: satu kendaraan hanya boleh punya satu servis aktif
        uji.harusDitolak("Kendaraan " + kA1.getPlatNomor() + " mendaftar servis lagi saat masih aktif",
                KendaraanSedangServisException.class,
                () -> daftar(kA1, jp2, "Keluhan ganda"));

        // Kasus 8: penolakan kunci tamu saat menghapus kendaraan yang dirujuk servis
        uji.harusDitolak("Hapus kendaraan " + kA1.getPlatNomor() + " yang masih dirujuk servis",
                DataDirujukException.class,
                () -> KENDARAAN_DAO.hapus(kA1.getId()));

        // Kasus 9: periksa isi tabel kendaraan dan servis tetap utuh sesudah penolakan
        boolean masihAda = KENDARAAN_DAO.cariId(kA1.getId()) != null;
        int jumlahAkhir = KENDARAAN_DAO.ambilSemua().size();
        int servisKa1 = DAO.cariKendaraan(kA1.getId()).size();
        uji.periksa("Tabel kendaraan tetap utuh sesudah penolakan",
                masihAda && jumlahAkhir == jumlahAwal && servisKa1 == 1,
                "jumlah kendaraan=" + jumlahAkhir + ", servis kA1=" + servisKa1);
    }

    /** Kasus 10-14: Modul Jenis Pekerjaan (Nur Malasari). */
    private static void ujiJenisPekerjaan(Penguji uji) throws AppException {
        // Kasus 10: validasi isian entitas JenisPekerjaan tanpa menyentuh basis data
        uji.harusDitolak("Tarif jenis pekerjaan negatif",
                ValidationException.class,
                () -> new JenisPekerjaan("Tune Up Uji", -5000).validasi());

        Pelanggan pA = pastikanPelanggan("Pelanggan Uji A", "08120000001", "Bengkalis");
        Pelanggan pB = pastikanPelanggan("Pelanggan Uji B", "08120000002", "Bengkalis");
        Pelanggan pC = pastikanPelanggan("Pelanggan Uji C", "08120000003", "Bengkalis");
        Kendaraan kA1 = pastikanKendaraan("BM9001UJI", "Toyota Avanza", 2020, pA.getId());
        Kendaraan kB1 = pastikanKendaraan("BM9003UJI", "Honda Brio", 2021, pB.getId());
        Kendaraan kC1 = pastikanKendaraan("BM9006UJI", "Mitsubishi Xpander", 2023, pC.getId());
        JenisPekerjaan jp1 = pastikanPekerjaan("Servis Rem Uji", 60000);
        JenisPekerjaan jp2 = pastikanPekerjaan("Ganti Filter Uji", 45000);
        bersihkanServisUji(jp1, jp2, kA1, kB1, kC1);

        int jumlahAwal = PEKERJAAN_DAO.ambilSemua().size();

        // Kasus 11: skenario kegagalan baru modul Jenis Pekerjaan (nama ganda)
        uji.harusDitolak("Simpan jenis pekerjaan dengan nama ganda (" + jp1.getNama() + ")",
                JenisPekerjaanSudahAdaException.class,
                () -> PEKERJAAN_DAO.simpan(new JenisPekerjaan(jp1.getNama(), 75000)));

        daftar(kA1, jp1, "Cek rem 1");
        daftar(kB1, jp1, "Cek rem 2");

        // Kasus 12: batas antrian aktif pada satu jenis pekerjaan (maksimal 2)
        uji.harusDitolak("Pendaftaran servis saat antrian " + jp1.getNama() + " penuh (2/2)",
                AntrianPekerjaanPenuhException.class,
                () -> daftar(kC1, jp1, "Minyak rem habis"));

        // Kasus 13: penolakan kunci tamu saat menghapus jenis pekerjaan yang dirujuk servis
        uji.harusDitolak("Hapus jenis pekerjaan " + jp1.getNama() + " yang masih dirujuk servis",
                DataDirujukException.class,
                () -> PEKERJAAN_DAO.hapus(jp1.getId()));

        // Kasus 14: periksa isi tabel jenis pekerjaan dan antrian tetap utuh sesudah penolakan
        boolean masihAda = PEKERJAAN_DAO.cariId(jp1.getId()) != null;
        int jumlahAkhir = PEKERJAAN_DAO.ambilSemua().size();
        int aktifJp1 = DAO.antrianAktif(jp1.getId());
        uji.periksa("Tabel jenis pekerjaan dan antrian tetap utuh sesudah penolakan",
                masihAda && jumlahAkhir == jumlahAwal && aktifJp1 == ServisDao.BATAS_ANTRIAN,
                "jumlah jenis pekerjaan=" + jumlahAkhir + ", antrian aktif=" + aktifJp1);
    }

    /** Kasus 15-19: Modul Transaksi Servis (Puteri Rahmah Sahira). */
    private static void ujiServis(Penguji uji) throws AppException, InterruptedException {
        // Kasus 15: validasi biaya sebelum status mencapai SELESAI
        uji.harusDitolak("Biaya servis diisi sebelum status mencapai SELESAI",
                ValidationException.class, () -> {
                    Servis s = new Servis(1, 1, "2026-12-10", "Cek rem");
                    s.setBiaya(50000);
                    s.validasi();
                });

        // Kasus 16: aturan urutan perpindahan status
        uji.harusDitolak("Status servis MASUK melompat langsung ke SELESAI",
                StatusTidakSahException.class, () -> {
                    Servis s = new Servis(1, 1, "2026-12-10", "Tune up");
                    s.ubahStatus(StatusServis.SELESAI);
                });

        Pelanggan pA = pastikanPelanggan("Pelanggan Uji A", "08120000001", "Bengkalis");
        Pelanggan pB = pastikanPelanggan("Pelanggan Uji B", "08120000002", "Bengkalis");
        Pelanggan pC = pastikanPelanggan("Pelanggan Uji C", "08120000003", "Bengkalis");
        Kendaraan kA1 = pastikanKendaraan("BM9001UJI", "Toyota Avanza", 2020, pA.getId());
        Kendaraan kA2 = pastikanKendaraan("BM9002UJI", "Honda Jazz", 2021, pA.getId());
        Kendaraan kB1 = pastikanKendaraan("BM9003UJI", "Honda Brio", 2021, pB.getId());
        Kendaraan kC1 = pastikanKendaraan("BM9006UJI", "Mitsubishi Xpander", 2023, pC.getId());
        JenisPekerjaan jp1 = pastikanPekerjaan("Servis Rem Uji", 60000);
        JenisPekerjaan jp2 = pastikanPekerjaan("Ganti Filter Uji", 45000);
        bersihkanServisUji(jp1, jp2, kA1, kA2, kB1, kC1);

        // Kasus 17: skenario kegagalan baru modul Servis (servis sudah DIAMBIL)
        Servis s1 = new Servis(kA1.getId(), jp2.getId(), "2026-12-10", "Cek filter");
        DAO.simpan(s1);
        DAO.ubahStatus(s1, StatusServis.DIKERJAKAN);
        s1.setBiaya(jp2.getTarif());
        DAO.ubahStatus(s1, StatusServis.SELESAI);
        DAO.ubahStatus(s1, StatusServis.DIAMBIL);
        uji.harusDitolak("Mengubah status servis yang sudah DIAMBIL",
                ServisSudahDiambilException.class,
                () -> DAO.ubahStatus(s1, StatusServis.DIKERJAKAN));

        // Kasus 18 & 19: uji dua petugas bersamaan pada slot antrian terakhir + cek isi tabel
        daftar(kA2, jp1, "Cek rem awal"); // tersisa 1 slot antrian (1 dari 2)
        String[] hasil = daftarBersamaan(jp1, kB1, kC1);
        int tersimpan = 0;
        for (String h : hasil) {
            if ("tersimpan".equals(h)) {
                tersimpan++;
            }
        }
        int aktif = DAO.antrianAktif(jp1.getId());
        int barisJp1 = DAO.cariJenisPekerjaan(jp1.getId()).size();

        uji.periksa("Dua petugas mendaftar bersamaan di slot antrian terakhir",
                tersimpan == 1 && aktif == ServisDao.BATAS_ANTRIAN,
                tersimpan + " tersimpan, " + (hasil.length - tersimpan)
                        + " ditolak, antrian " + aktif + " dari " + ServisDao.BATAS_ANTRIAN);

        uji.periksa("Penolakan transaksi servis tidak menambah baris rusak",
                aktif == ServisDao.BATAS_ANTRIAN && barisJp1 == ServisDao.BATAS_ANTRIAN,
                "antrian aktif " + aktif + ", baris servis " + barisJp1);
    }

    private static String[] daftarBersamaan(JenisPekerjaan jp, Kendaraan... daftarKendaraan)
            throws InterruptedException {
        CountDownLatch aba = new CountDownLatch(1);
        String[] hasil = new String[daftarKendaraan.length];
        Thread[] petugas = new Thread[daftarKendaraan.length];
        for (int i = 0; i < daftarKendaraan.length; i++) {
            final int k = i;
            petugas[i] = new Thread(() -> {
                try {
                    aba.await();
                    daftar(daftarKendaraan[k], jp, "Servis bersamaan");
                    hasil[k] = "tersimpan";
                } catch (Exception e) {
                    hasil[k] = e.getClass().getSimpleName();
                }
            });
            petugas[i].start();
        }
        aba.countDown();
        for (Thread t : petugas) {
            t.join();
        }
        return hasil;
    }

    // ---------- pembantu ----------

    private static void daftar(Kendaraan k, JenisPekerjaan jp, String keluhan) throws AppException {
        DAO.simpan(new Servis(k.getId(), jp.getId(), "2026-12-10", keluhan));
    }

    private static void bersihkanServisUji(JenisPekerjaan jp1, JenisPekerjaan jp2,
                                           Kendaraan... daftarKendaraan) throws AppException {
        for (Servis lama : DAO.cariJenisPekerjaan(jp1.getId())) {
            DAO.hapus(lama.getId());
        }
        for (Servis lama : DAO.cariJenisPekerjaan(jp2.getId())) {
            DAO.hapus(lama.getId());
        }
        for (Kendaraan k : daftarKendaraan) {
            for (Servis lama : DAO.cariKendaraan(k.getId())) {
                DAO.hapus(lama.getId());
            }
        }
    }

    private static Pelanggan pastikanPelanggan(String nama, String telepon, String alamat)
            throws AppException {
        Pelanggan p = PELANGGAN_DAO.cariNama(nama);
        if (p == null) {
            p = new Pelanggan(nama, telepon, alamat);
            PELANGGAN_DAO.simpan(p);
        }
        return p;
    }

    private static Kendaraan pastikanKendaraan(String plat, String merek, int tahun, int pelangganId)
            throws AppException {
        Kendaraan k = KENDARAAN_DAO.cariPlatNomor(plat);
        if (k == null) {
            k = new Kendaraan(plat, merek, tahun, pelangganId);
            KENDARAAN_DAO.simpan(k);
        } else if (k.getPelangganId() != pelangganId) {
            k.setPelangganId(pelangganId);
            KENDARAAN_DAO.ubah(k);
        }
        return k;
    }

    private static JenisPekerjaan pastikanPekerjaan(String nama, int tarif) throws AppException {
        JenisPekerjaan jp = PEKERJAAN_DAO.cariNama(nama);
        if (jp == null) {
            jp = new JenisPekerjaan(nama, tarif);
            PEKERJAAN_DAO.simpan(jp);
        }
        return jp;
    }
}
