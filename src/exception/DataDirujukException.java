package exception;

/** Baris yang hendak dihapus masih dirujuk tabel lain lewat kunci tamu. */
public class DataDirujukException extends AturanBisnisException {

    public DataDirujukException(String namaTabel, Throwable penyebab) {
        super("data " + namaTabel + " ini masih dipakai data lain,"
                + " jadi tidak dapat dihapus", penyebab);
    }
}
