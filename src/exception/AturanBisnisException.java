package exception;

import java.util.logging.Level;

/**
 * Induk seluruh pelanggaran aturan bisnis: isiannya sah, tetapi keadaan data
 * saat ini tidak mengizinkan operasinya. Pemilik: Koordinator Mutu.
 */
public abstract class AturanBisnisException extends AppException {

    protected AturanBisnisException(String pesan) {
        super(pesan);
    }
    protected AturanBisnisException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }

    @Override
    public String pesanPengguna() {
        return "Ditolak: " + getMessage();
    }

    /** Aturan yang bekerja bukan kerusakan, tetapi patut dicatat. */
    @Override
    public Level tingkatCatatan() {
        return Level.INFO;
    }
}
