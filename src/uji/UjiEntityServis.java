package uji;

import exception.ValidationException;
import model.Servis;
import model.StatusServis;

public class UjiEntityServis {

    public static void main(String[] args) {
        coba("lengkap dan benar", new Servis(1, 1, 1, "2026-10-20", "Ganti oli", StatusServis.SELESAI, 75000));
        coba("ID kendaraan tidak sah", new Servis(1, 0, 1, "2026-10-20", "Ganti oli", StatusServis.SELESAI, 75000));
        coba("ID jenis pekerjaan tidak sah", new Servis(1, 1, 0, "2026-10-20", "Ganti oli", StatusServis.SELESAI, 75000));
        coba("tanggal masuk kosong", new Servis(1, 1, 1, "", "Ganti oli", StatusServis.SELESAI, 75000));
        coba("keluhan kosong", new Servis(1, 1, 1, "2026-10-20", " ", StatusServis.SELESAI, 75000));
        coba("status kosong (null)", new Servis(1, 1, 1, "2026-10-20", "Ganti oli", null, 75000));
        coba("biaya diisi sebelum SELESAI", new Servis(1, 1, 1, "2026-10-20", "Ganti oli", StatusServis.MASUK, 75000));
        coba("biaya negatif", new Servis(1, 1, 1, "2026-10-20", "Ganti oli", StatusServis.SELESAI, -5000));
    }

    private static void coba(String keterangan, Servis s) {
        try {
            s.validasi();
            System.out.println("DITERIMA : " + keterangan + " -> " + s.label());
        } catch (ValidationException e) {
            System.out.println("DITOLAK  : " + keterangan + " -> " + e.pesanPengguna());
        }
    }
}
