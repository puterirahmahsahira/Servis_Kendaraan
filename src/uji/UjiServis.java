package uji;

import dao.JenisPekerjaanDao;
import dao.KendaraanDao;
import dao.PelangganDao;
import dao.ServisDao;
import exception.AntrianPekerjaanPenuhException;
import exception.AppException;
import exception.BatasServisPelangganException;
import exception.KendaraanSedangServisException;
import exception.StatusTidakSahException;
import model.JenisPekerjaan;
import model.Kendaraan;
import model.Pelanggan;
import model.Servis;
import model.StatusServis;

/**
 * Menguji keempat aturan bisnis tim Servis Kendaraan pada basis data serviskendaraan:
 * 1. KendaraanSedangServisException (Fathir - Modul Kendaraan)
 * 2. AntrianPekerjaanPenuhException (Sari - Modul Jenis Pekerjaan)
 * 3. BatasServisPelangganException (Nilam - Modul Pelanggan)
 * 4. StatusTidakSahException (Putri - Ketua Tim / Modul Servis)
 */
public class UjiServis {

    private static final ServisDao DAO = new ServisDao();
    private static final PelangganDao PELANGGAN_DAO = new PelangganDao();
    private static final KendaraanDao KENDARAAN_DAO = new KendaraanDao();
    private static final JenisPekerjaanDao PEKERJAAN_DAO = new JenisPekerjaanDao();

    public static void main(String[] args) {
        try {
            // Siapkan data master khusus uji agar tidak mengganggu data servis utama (#5, #6, dst.)
            Pelanggan pA = pastikanPelanggan("Pelanggan Uji A", "08120000001", "Bengkalis");
            Pelanggan pB = pastikanPelanggan("Pelanggan Uji B", "08120000002", "Bengkalis");

            Kendaraan kA1 = pastikanKendaraan("BM9001UJI", "Toyota Avanza", 2020, pA.getId());
            Kendaraan kA2 = pastikanKendaraan("BM9002UJI", "Honda Jazz", 2021, pA.getId());
            Kendaraan kB1 = pastikanKendaraan("BM9003UJI", "Honda Brio", 2021, pB.getId());
            Kendaraan kB2 = pastikanKendaraan("BM9004UJI", "Suzuki Ertiga", 2022, pB.getId());
            Kendaraan kB3 = pastikanKendaraan("BM9005UJI", "Daihatsu Sigra", 2023, pB.getId());

            JenisPekerjaan jp1 = pastikanPekerjaan("Servis Rem Uji", 60000);
            JenisPekerjaan jp2 = pastikanPekerjaan("Ganti Filter Uji", 45000);

            // Bersihkan sisa uji sebelumnya pada kedua jenis pekerjaan uji supaya keluaran selalu sama
            for (Servis lama : DAO.cariJenisPekerjaan(jp1.getId())) {
                DAO.hapus(lama.getId());
            }
            for (Servis lama : DAO.cariJenisPekerjaan(jp2.getId())) {
                DAO.hapus(lama.getId());
            }

            System.out.println("[awal     ] " + jp1.label()
                    + ", batas antrian " + ServisDao.BATAS_ANTRIAN
                    + ", batas pelanggan " + ServisDao.BATAS_SERVIS_PELANGGAN);

            Servis s1 = daftar(kA1, jp1, "Rem depan bunyi");
            daftar(kA1, jp1, "Keluhan ganda");           // aturan 1 (Fathir): kendaraan masih aktif

            Servis s2 = daftar(kB1, jp1, "Ganti kampas rem");
            daftar(kB2, jp1, "Minyak rem habis");        // aturan 2 (Sari): antrian jp1 penuh (2 dari 2)

            daftar(kB2, jp2, "Filter udara kotor");      // diterima di jp2 -> Pelanggan Uji B kini punya 2 servis aktif
            daftar(kB3, jp2, "Filter oli rembes");       // aturan 3 (Nilam): Pelanggan Uji B melebihi batas (2 aktif)

            // Aturan 4 (milik Putri): urutan perpindahan status pada s1
            ubah("BM9001UJI", s1, StatusServis.SELESAI, 0);              // ditolak: melompati DIKERJAKAN
            ubah("BM9001UJI", s1, StatusServis.DIKERJAKAN, 0);           // boleh
            ubah("BM9001UJI", s1, StatusServis.MASUK, 0);                // ditolak: mundur ke MASUK
            ubah("BM9001UJI", s1, StatusServis.SELESAI, jp1.getTarif()); // boleh + isi biaya
            ubah("BM9001UJI", s1, StatusServis.MASUK, 0);                // ditolak: SELESAI kembali ke MASUK
            ubah("BM9001UJI", s1, StatusServis.DIAMBIL, 0);              // boleh -> antrian jp1 kembali tersedia

            // Setelah s1 DIAMBIL, slot jp1 kembali longgar sehingga kA2 diterima
            daftar(kA2, jp1, "Cek piringan rem");

            System.out.println("[akhir    ] antrian aktif " + jp1.getNama()
                    + " = " + DAO.antrianAktif(jp1.getId())
                    + " dari " + ServisDao.BATAS_ANTRIAN);
        } catch (AppException e) {
            System.out.println(e.pesanPengguna());
        }
    }

    private static Pelanggan pastikanPelanggan(String nama, String telepon, String alamat)
            throws AppException {
        try {
            Pelanggan p = PELANGGAN_DAO.cariNama(nama);
            if (p == null) {
                p = new Pelanggan(nama, telepon, alamat);
                PELANGGAN_DAO.simpan(p);
            }
            return p;
        } catch (AppException e) {
            java.util.List<Pelanggan> semua = PELANGGAN_DAO.ambilSemua();
            if (!semua.isEmpty()) {
                return semua.get(0);
            }
            throw e;
        }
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

    private static Servis daftar(Kendaraan k, JenisPekerjaan jp, String keluhan)
            throws AppException {
        Servis baru = new Servis(k.getId(), jp.getId(), "2026-12-08", keluhan);
        try {
            DAO.simpan(baru);
            System.out.println("[daftar   ] " + k.getPlatNomor()
                    + " tersimpan di " + jp.getNama()
                    + " (antrian " + DAO.antrianAktif(jp.getId())
                    + "/" + ServisDao.BATAS_ANTRIAN + ")");
        } catch (KendaraanSedangServisException e) {
            System.out.println("[kendaraan] " + e.pesanPengguna());
        } catch (AntrianPekerjaanPenuhException e) {
            System.out.println("[antrian  ] " + e.pesanPengguna());
        } catch (BatasServisPelangganException e) {
            System.out.println("[pelanggan] " + e.pesanPengguna());
        }
        return baru;
    }

    private static void ubah(String labelKendaraan, Servis s, StatusServis baru, double biaya)
            throws AppException {
        if (baru == StatusServis.SELESAI) {
            s.setBiaya(biaya);
        }
        try {
            DAO.ubahStatus(s, baru);
            System.out.println("[status   ] milik " + labelKendaraan + " menjadi " + baru);
        } catch (StatusTidakSahException e) {
            System.out.println("[status   ] " + e.pesanPengguna());
        }
    }
}
