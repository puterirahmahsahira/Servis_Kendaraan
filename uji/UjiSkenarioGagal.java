package uji;

import dao.KendaraanDao;
import dao.ServisDao;
import exception.AppException;
import exception.DataDirujukException;
import exception.PlatNomorGandaException;
import exception.ValidationException;
import model.Kendaraan;
import model.Servis;
import util.Catatan;

import java.util.List;

/**
 * Kumpulan kasus uji skenario gagal untuk Sistem Servis Kendaraan (Tim CALON CEO).
 * Method ujiModulKendaraan() berisi kasus uji milik pemilik modul Kendaraan.
 */
public class UjiSkenarioGagal {

    private static final KendaraanDao KENDARAAN_DAO = new KendaraanDao();
    private static final ServisDao SERVIS_DAO = new ServisDao();

    public static void main(String[] args) {
        Penguji uji = new Penguji();
        try {
            ujiModulKendaraan(uji);
        } catch (AppException e) {
            uji.periksa("Skenario berjalan sampai selesai", false,
                    e.pesanPengguna());
            Catatan.kesalahan(e);
        }
        uji.ringkasan();
    }

    /** Kasus uji milik pemilik modul Kendaraan (Fathir Akila Ramadhan). */
    public static void ujiModulKendaraan(Penguji uji) throws AppException {
        // Kasus 1: validasi isian pada entity tanpa menyentuh basis data
        uji.harusDitolak("Tahun kendaraan tidak logis (1850)",
                ValidationException.class,
                () -> new Kendaraan("BM7777XX", "Honda Civic", 1850, 1).validasi());

        List<Kendaraan> awal = KENDARAAN_DAO.ambilSemua();
        if (awal.isEmpty()) {
            uji.periksa("Data kendaraan contoh tersedia", false, "tabel kendaraan kosong");
            return;
        }
        Kendaraan acuan = awal.get(0);
        int jumlahAwal = awal.size();

        // Pastikan kendaraan acuan punya minimal 1 rujukan servis agar uji hapus aman
        Servis rujukanSementara = null;
        if (SERVIS_DAO.cariKendaraan(acuan.getId()).isEmpty()) {
            rujukanSementara = new Servis(acuan.getId(), 1, "2026-12-14",
                    "Servis uji rujukan", "SELESAI", 150000);
            SERVIS_DAO.simpan(rujukanSementara);
        }

        // Kasus 2: skenario kegagalan baru modul Kendaraan (plat nomor ganda)
        uji.harusDitolak("Simpan kendaraan dengan plat nomor ganda (" + acuan.getPlatNomor() + ")",
                PlatNomorGandaException.class,
                () -> KENDARAAN_DAO.simpan(
                        new Kendaraan(acuan.getPlatNomor(), "Yamaha Mio", 2023, 1)));

        // Kasus 3: hapus baris master kendaraan yang sudah dirujuk tabel servis
        uji.harusDitolak("Hapus kendaraan " + acuan.getPlatNomor() + " yang sudah pernah diservis",
                DataDirujukException.class,
                () -> KENDARAAN_DAO.hapus(acuan.getId()));

        // Kasus 4: periksa isi tabel kendaraan tetap utuh sesudah kedua penolakan
        boolean masihAda = KENDARAAN_DAO.cariId(acuan.getId()) != null;
        int jumlahAkhir = KENDARAAN_DAO.ambilSemua().size();
        boolean tidakGanda = KENDARAAN_DAO.cariPlatNomor(acuan.getPlatNomor()) != null
                && jumlahAkhir == jumlahAwal;
        uji.periksa("Tabel kendaraan tetap utuh sesudah penolakan",
                masihAda && tidakGanda,
                "kendaraan " + acuan.getPlatNomor() + " masih ada, jumlah baris tetap " + jumlahAkhir);

        if (rujukanSementara != null && rujukanSementara.getId() > 0) {
            SERVIS_DAO.hapus(rujukanSementara.getId());
        }
    }
}
