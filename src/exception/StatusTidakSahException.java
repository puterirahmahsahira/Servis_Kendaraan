package exception;

/** Aturan tema Servis Kendaraan: status hanya boleh berpindah ke arah yang diizinkan. */
public class StatusTidakSahException extends AturanBisnisException {
    public StatusTidakSahException(String dari, String ke) {
        super("status tidak dapat berubah dari " + dari + " menjadi " + ke);
    }
}
