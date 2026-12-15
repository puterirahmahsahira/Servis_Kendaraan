package exception;

import java.util.logging.Level;

/** Induk seluruh kesalahan aplikasi. Pemilik: Koordinator Mutu. */
public class AppException extends Exception {

    public AppException(String pesan) {
        super(pesan);
    }

    public AppException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }

    /**
     * Pesan yang aman ditampilkan kepada pengguna.
     */
    public String pesanPengguna() {
        return getMessage();
    }

    /**
     * Seberapa penting kejadian ini bagi petugas yang membaca log.
     */
    public Level tingkatCatatan() {
        return Level.SEVERE;
    }
}
