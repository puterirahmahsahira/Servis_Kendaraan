package uji;

import dao.ServisDao;
import exception.AppException;
import model.Servis;

import java.util.List;

public class UjiServisKonsol {

    public static void main(String[] args) {
        ServisDao dao = new ServisDao();

        System.out.println("=== UJI KONSOL MODUL SERVIS ===");

        try {
            // 1. Uji Tambah / Simpan Data
            System.out.println("\n--- 1. Uji Simpan Data Baru ---");
            Servis baru = new Servis(1, 1, "2026-12-01", "Ganti paslin & tune up", "Proses", 150000);
            dao.simpan(baru);
            System.out.println("Berhasil simpan data baru dengan ID: " + baru.getId());

            // 2. Uji Ambil Semua Data
            System.out.println("\n--- 2. Uji Ambil Semua Data ---");
            List<Servis> semua = dao.ambilSemua();
            for (Servis s : semua) {
                System.out.println("ID: " + s.getId()
                        + " | Kendaraan: " + s.getKendaraanId()
                        + " | Keluhan: " + s.getKeluhan()
                        + " | Status: " + s.getStatus()
                        + " | Biaya: Rp" + s.getBiaya());
            }

            // 3. Uji Cari Berdasarkan ID
            System.out.println("\n--- 3. Uji Cari Berdasarkan ID (" + baru.getId() + ") ---");
            Servis ditemukan = dao.cariId(baru.getId());
            if (ditemukan != null) {
                System.out.println("Data Ditemukan: " + ditemukan.getKeluhan() + " [" + ditemukan.getStatus() + "]");
            } else {
                System.out.println("Data tidak ditemukan.");
            }

            // 4. Uji Ubah Data
            System.out.println("\n--- 4. Uji Ubah Data ---");
            baru.setStatus("Selesai");
            baru.setBiaya(175000);
            boolean terubah = dao.ubah(baru);
            System.out.println("Status ubah data: " + (terubah ? "Berhasil diubah" : "Gagal diubah"));

            // 5. Uji Pencarian Kata Kunci (Keluhan/Status)
            System.out.println("\n--- 5. Uji Pencarian Kata Kunci 'Selesai' ---");
            List<Servis> hasilCari = dao.cariKeluhanAtauStatus("Selesai");
            for (Servis s : hasilCari) {
                System.out.println("ID: " + s.getId() + " | Status: " + s.getStatus() + " | Keluhan: " + s.getKeluhan());
            }

            // 6. Uji Hapus Data
            System.out.println("\n--- 6. Uji Hapus Data (ID: " + baru.getId() + ") ---");
            boolean terhapus = dao.hapus(baru.getId());
            System.out.println("Status hapus data: " + (terhapus ? "Berhasil dihapus" : "Gagal dihapus"));

        } catch (AppException e) {
            System.err.println("Gagal mengeksekusi pengujian: " + e.getMessage());
            e.printStackTrace();
        }
    }
}