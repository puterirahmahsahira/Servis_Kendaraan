package exception;

/** Aturan tema Servis_Kendaraan: satu kendaraan, satu servis aktif pada saat bersamaan. */
public class KendaraanSedangServisException extends AturanBisnisException {

    private final String platNomor;

    public KendaraanSedangServisException(String platNomor) {
        super("kendaraan dengan plat nomor " + platNomor
                + " masih memiliki servis aktif yang belum selesai");
        this.platNomor = platNomor;
    }

    public String getPlatNomor() {
        return platNomor;
    }
}
