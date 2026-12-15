package gui;

import util.Catatan;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.GridLayout;

/**
 * Menu utama aplikasi tim Servis Kendaraan (Tim Calon CEO).
 * Membuka keempat modul: Pelanggan, Kendaraan, Jenis Pekerjaan, dan Transaksi Servis.
 */
public class MenuUtamaServis extends BaseForm {

    public MenuUtamaServis() {
        super("Servis Kendaraan - Menu Utama", 380, 310);
    }

    @Override
    protected void susunKomponen() {
        JButton btnPelanggan = new JButton("Data Pelanggan");
        JButton btnKendaraan = new JButton("Data Kendaraan");
        JButton btnJenisPekerjaan = new JButton("Jenis Pekerjaan");
        JButton btnServis = new JButton("Transaksi Servis");
        JButton btnKeluar = new JButton("Keluar");

        btnPelanggan.addActionListener(e -> new FormPelanggan().setVisible(true));
        btnKendaraan.addActionListener(e -> new FormKendaraan().setVisible(true));
        btnJenisPekerjaan.addActionListener(e -> new FormJenisPekerjaan().setVisible(true));
        btnServis.addActionListener(e -> new FormServis().setVisible(true));
        btnKeluar.addActionListener(e -> dispose());

        JPanel isi = new JPanel(new GridLayout(5, 1, 8, 8));
        isi.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        isi.add(btnPelanggan);
        isi.add(btnKendaraan);
        isi.add(btnJenisPekerjaan);
        isi.add(btnServis);
        isi.add(btnKeluar);

        JLabel judul = new JLabel("Sistem Servis Kendaraan", JLabel.CENTER);
        judul.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        setLayout(new BorderLayout());
        add(judul, BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        Catatan.pasangJaringTerakhir();
        Catatan.log().info("Servis Kendaraan dimulai");
        SwingUtilities.invokeLater(() -> new MenuUtamaServis().setVisible(true));
    }
}
