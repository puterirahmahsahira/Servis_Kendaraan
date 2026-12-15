package exception;

/**
 * Aturan tema Servis Kendaraan (modul Pelanggan):
 * satu pelanggan maksimal memiliki sejumlah servis aktif yang belum diambil.
 */
public class BatasServisPelangganException extends AturanBisnisException {

    private final String namaPelanggan;
    private final int batasMaksimal;

    public BatasServisPelangganException(String namaPelanggan, int batasMaksimal) {
        super(namaPelanggan + " sudah memiliki " + batasMaksimal
                + " servis aktif yang belum diambil (maksimal " + batasMaksimal + ")");
        this.namaPelanggan = namaPelanggan;
        this.batasMaksimal = batasMaksimal;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public int getBatasMaksimal() {
        return batasMaksimal;
    }
}
