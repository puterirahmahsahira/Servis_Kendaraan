package exception;

import java.sql.SQLException;

/** Basis data tidak dapat dihubungi sama sekali. Pemilik: Koordinator Mutu. */
public class KoneksiGagalException extends DataAccessException {

    public KoneksiGagalException(String alamat, SQLException penyebab) {
        super("koneksi ke " + alamat + " gagal dibuka", penyebab);
    }

    @Override
    public String pesanPengguna() {
        return "Basis data tidak dapat dihubungi. " + saran();
    }

    /** Saran ditebak dari SQLState: kode baku JDBC, sama di semua versi driver. */
    private String saran() {
        String keadaan = ((SQLException) getCause()).getSQLState();
        if ("28000".equals(keadaan)) {
            return "Nama pengguna atau kata sandi ditolak;"
                    + " periksa sitiket.properties.";
        }
        if ("42000".equals(keadaan)) {
            return "Database serviskendaraan belum dibuat; jalankan skrip SQL-nya.";
        }
        if ("08001".equals(keadaan)) {
            return "Driver MySQL tidak ditemukan; periksa pustaka Connector/J.";
        }
        return "Pastikan MySQL sudah dinyalakan, lalu coba lagi.";
    }
}
