package uji;

import dao.JenisPekerjaanDao;
import dao.ServisDao;
import exception.AppException;
import model.JenisPekerjaan;
import model.Servis;

public class UjiBacaServis {
    public static void main(String[] args) {
        ServisDao dao = new ServisDao();
        JenisPekerjaanDao jpDao = new JenisPekerjaanDao();
        try {
            for (Servis s : dao.ambilSemua()) {
                System.out.println("[baca   ] " + s.label()
                        + ", kendaraan id " + s.getKendaraanId()
                        + ", pekerjaan id " + s.getJenisPekerjaanId());
            }
            for (JenisPekerjaan jp : jpDao.ambilSemua()) {
                System.out.println("[antrian] " + jp.getNama()
                        + " aktif " + dao.antrianAktif(jp.getId())
                        + " dari maksimal " + ServisDao.BATAS_ANTRIAN);
            }
        } catch (AppException e) {
            System.out.println(e.pesanPengguna());
            if (e.getCause() != null) {
                System.out.println("Rincian teknis: " + e.getCause().getMessage());
            }
        }
    }
}
