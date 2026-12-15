package exception;

/**
 * Skenario kegagalan modul Kendaraan: plat nomor yang didaftarkan sudah dipakai
 * oleh kendaraan lain di tabel kendaraan.
 */
public class PlatNomorGandaException extends AturanBisnisException {

    private final String platNomor;

    public PlatNomorGandaException(String platNomor) {
        super("plat nomor " + platNomor + " sudah terdaftar pada kendaraan lain");
        this.platNomor = platNomor;
    }

    public String getPlatNomor() {
        return platNomor;
    }
}
