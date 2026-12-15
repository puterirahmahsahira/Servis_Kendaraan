package exception;

/**
 * Aturan bisnis modul Jenis Pekerjaan: nama jenis pekerjaan tidak boleh ganda.
 * Pemilik: Nur Malasari (6304250072).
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