package uji;

import dao.KendaraanDao;
import exception.AppException;
import model.Kendaraan;

import java.util.List;

public class UjiKendaraanDao {

    public static void main(String[] args) {
        KendaraanDao dao = new KendaraanDao();

        try {
            Kendaraan baru = new Kendaraan();
            baru.setPlatNomor("BM9999ZZ");
            baru.setMerek("Honda Beat");
            baru.setTahun(2024);
            baru.setPelangganId(1); // pastikan id pelanggan 1 ada di tabel pelanggan
            dao.simpan(baru);
            System.out.println("[simpan       ] id dari AUTO_INCREMENT = "
                    + baru.getId());

            Kendaraan dibaca = dao.cariId(baru.getId());
            System.out.println("[cariId       ] " + dibaca.label());
            System.out.println("[cariId       ] tahun "
                    + dibaca.getTahun() + ", pelanggan_id " + dibaca.getPelangganId());

            Kendaraan lewatPlat = dao.cariPlatNomor("BM9999ZZ");
            System.out.println("[cariPlatNomor] " + lewatPlat.label());

            dibaca.setTahun(2025);
            System.out.println("[ubah         ] berhasil? " + dao.ubah(dibaca));

            List<Kendaraan> semua = dao.ambilSemua();
            System.out.println("[ambilSemua   ] jumlah baris = " + semua.size());

            List<Kendaraan> hondaBeat = dao.cariMerek("Honda Beat");
            System.out.println("[cariMerek    ] merek Honda Beat = "
                    + hondaBeat.size() + " kendaraan");
            for (Kendaraan k : hondaBeat) {
                System.out.println("                " + k.label());
            }

            List<Kendaraan> kosong = dao.cariMerek("Lamborghini");
            System.out.println("[cariMerek    ] merek Lamborghini = "
                    + kosong.size() + " kendaraan");

            System.out.println("[hapus        ] berhasil? "
                    + dao.hapus(baru.getId()));

        } catch (AppException e) {
            System.out.println(e.pesanPengguna());
            if (e.getCause() != null) {
                System.out.println("Rincian teknis: " + e.getCause().getMessage());
            }
        }

        // uji aturan validasi
        try {
            Kendaraan platKosong = new Kendaraan();
            platKosong.setPlatNomor("");
            platKosong.setMerek("Yamaha NMAX");
            platKosong.setTahun(2023);
            platKosong.setPelangganId(1);
            dao.simpan(platKosong);
            System.out.println("[validasi     ] TIDAK TERJADI - seharusnya ditolak");
        } catch (AppException e) {
            System.out.println("[validasi     ] " + e.pesanPengguna());
        }

        try {
            Kendaraan tahunSalah = new Kendaraan();
            tahunSalah.setPlatNomor("BM8888YY");
            tahunSalah.setMerek("Suzuki");
            tahunSalah.setTahun(-5);
            tahunSalah.setPelangganId(1);
            dao.simpan(tahunSalah);
            System.out.println("[validasi     ] TIDAK TERJADI - seharusnya ditolak");
        } catch (AppException e) {
            System.out.println("[validasi     ] " + e.pesanPengguna());
        }
    }
}
