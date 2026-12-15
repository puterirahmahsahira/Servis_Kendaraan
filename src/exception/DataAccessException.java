package exception;

/** Operasi basis data gagal, padahal basis datanya dapat dihubungi. */
public class DataAccessException extends AppException {

    public DataAccessException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }

    @Override
    public String pesanPengguna() {
        return "Operasi basis data gagal (" + getMessage()
                + "). Kejadian ini sudah dicatat; hubungi petugas.";
    }
}
