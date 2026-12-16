package exception;

/**
 * Skenario kegagalan modul Jenis Pekerjaan (Nur Malasari - 6304250072):
 * nama jenis pekerjaan tidak boleh ganda.
 */
public class JenisPekerjaanSudahAdaException extends AturanBisnisException {

    private final String namaPekerjaan;

    public JenisPekerjaanSudahAdaException(String namaPekerjaan) {
        super("jenis pekerjaan '" + namaPekerjaan + "' sudah terdaftar");
        this.namaPekerjaan = namaPekerjaan;
    }

    public String getNamaPekerjaan() {
        return namaPekerjaan;
    }
}
