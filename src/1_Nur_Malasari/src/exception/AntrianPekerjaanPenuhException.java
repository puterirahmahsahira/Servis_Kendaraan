package exception;

/** Aturan tema Servis Kendaraan: antrian aktif pada satu jenis pekerjaan sudah penuh. */
public class AntrianPekerjaanPenuhException extends AturanBisnisException {

    private final String namaPekerjaan;
    private final int batasAntrian;

    public AntrianPekerjaanPenuhException(String namaPekerjaan, int batasAntrian) {
        super("antrian pengerjaan untuk " + namaPekerjaan
                + " sudah penuh (maksimal " + batasAntrian + " servis aktif)");
        this.namaPekerjaan = namaPekerjaan;
        this.batasAntrian = batasAntrian;
    }

    public String getNamaPekerjaan() { return namaPekerjaan; }

    public int getBatasAntrian() { return batasAntrian; }
}