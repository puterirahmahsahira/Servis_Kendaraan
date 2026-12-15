package uji;

import exception.StatusTidakSahException;
import model.Servis;
import model.StatusServis;

/** Menguji aturan status servis tanpa basis data sama sekali. */
public class UjiStatusServis {

    public static void main(String[] args) {
        System.out.println("Perpindahan status (baris = dari, kolom = menjadi)");
        System.out.printf("%-12s", "");
        for (StatusServis ke : StatusServis.values()) {
            System.out.printf("%-12s", ke);
        }
        System.out.println();

        for (StatusServis dari : StatusServis.values()) {
            System.out.printf("%-12s", dari);
            for (StatusServis ke : StatusServis.values()) {
                System.out.printf("%-12s", dari.bolehMenjadi(ke) ? "boleh" : "-");
            }
            System.out.println();
        }
        System.out.println();

        Servis s = new Servis(1, 1, "2026-12-08", "Ganti oli dan servis rutin");
        System.out.println("[baru   ] status " + s.getStatus());
        coba(s, StatusServis.SELESAI);     // ditolak: melompati DIKERJAKAN
        coba(s, StatusServis.DIKERJAKAN);  // boleh
        coba(s, StatusServis.MASUK);       // ditolak: mundur
        coba(s, StatusServis.SELESAI);     // boleh
        coba(s, StatusServis.MASUK);       // ditolak: Selesai kembali ke Masuk
        coba(s, StatusServis.DIAMBIL);     // boleh
        System.out.println("[akhir  ] status " + s.getStatus());
    }

    private static void coba(Servis s, StatusServis baru) {
        try {
            s.ubahStatus(baru);
            System.out.println("[ubah   ] menjadi " + s.getStatus());
        } catch (StatusTidakSahException e) {
            System.out.println("[ditolak] " + e.pesanPengguna());
        }
    }
}
