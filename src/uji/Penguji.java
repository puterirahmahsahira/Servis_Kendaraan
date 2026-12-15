package uji;

/** * Kerangka kecil untuk menguji skenario gagal. Satu kasus lulus bila yang
 * terjadi sama dengan yang diharapkan, termasuk bila yang diharapkan adalah
 *penolakan. Pemilik: Koordinator Mutu.
 */
public class Penguji {
    /** Satu langkah yang diuji. Boleh melempar exception apa pun. */
    public interface Langkah {
        void jalankan() throws Exception;
    }

    private int nomor;
    private int gagal;

    /** Lulus hanya bila langkah ditolak dengan exception berjenis tertentu. */
    public void harusDitolak(String nama, Class<? extends Exception> jenis,
                             Langkah langkah) {
        try {
            langkah.jalankan();
            catat(false, nama, "tidak ditolak");
        } catch (Exception e) {
            if (jenis.isInstance(e)) {
                catat(true, nama, e.getClass().getSimpleName());
            } else {
                catat(false, nama, "ditolak oleh " + e.getClass().getSimpleName()
                        + ", bukan " + jenis.getSimpleName());
            }
        }
    }

    /** Lulus bila langkah berjalan tanpa exception. */
    public void harusBerhasil(String nama, Langkah langkah) {
        try {
            langkah.jalankan();
            catat(true, nama, "berhasil");
        } catch (Exception e) {
            catat(false, nama, "gagal: " + e.getClass().getSimpleName());
        }
    }

    /** Lulus bila kondisinya benar; untuk memeriksa isi data sesudah penolakan. */
    public void periksa(String nama, boolean kondisi, String keadaan) {
        catat(kondisi, nama, keadaan);
    }

    private void catat(boolean lulus, String nama, String keterangan) {
        nomor++;
        if (!lulus) {
            gagal++;
        }
        System.out.printf("%2d. %s %s -> %s%n", nomor,
                lulus ? "LULUS" : "GAGAL", nama, keterangan);
    }

    /** Mencetak ringkasan. Mengembalikan true bila seluruh kasus lulus. */
    public boolean ringkasan() {
        System.out.println();
        System.out.println("Lulus " + (nomor - gagal) + " dari " + nomor
                + " kasus.");
        return gagal == 0;
    }
}
