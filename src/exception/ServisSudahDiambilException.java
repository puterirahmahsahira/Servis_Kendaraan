package exception;

/**
 * Aturan tema Servis Kendaraan (modul Servis):
 * servis yang sudah berstatus DIAMBIL bersifat final dan tidak dapat diubah lagi.
 */
public class ServisSudahDiambilException extends AturanBisnisException {

    public ServisSudahDiambilException(int idServis) {
        super("servis #" + idServis + " sudah berstatus DIAMBIL dan tidak dapat diubah lagi");
    }
}
