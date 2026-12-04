package uji;

import gui.FormJenisPekerjaan;
import gui.FormKendaraan;
import gui.FormPelanggan;
import gui.FormServis;

import javax.swing.*;
import java.awt.*;

public class MenuUtamaTim extends JFrame {

    private JButton btnPelanggan, btnKendaraan;
    private JButton btnJenisPekerjaan, btnServis;

    public MenuUtamaTim() {
        super("Sistem Servis Kendaraan");

        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel judul = new JLabel(
                "SISTEM SERVIS KENDARAAN",
                JLabel.CENTER
        );
        judul.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel keterangan = new JLabel(
                "Silakan Pilih Menu",
                JLabel.CENTER
        );

        JPanel panelAtas = new JPanel(new GridLayout(2, 1, 5, 5));
        panelAtas.setBorder(
                BorderFactory.createEmptyBorder(20, 10, 10, 10)
        );

        panelAtas.add(judul);
        panelAtas.add(keterangan);

        JPanel panelTombol = new JPanel(new GridLayout(2, 2, 15, 15));
        panelTombol.setBorder(
                BorderFactory.createEmptyBorder(30, 50, 30, 50)
        );

        btnPelanggan = new JButton("Pelanggan");
        btnKendaraan = new JButton("Jenis Kendaraan");
        btnJenisPekerjaan = new JButton("Jenis Pekerjaan");
        btnServis = new JButton("Data Servis");

        panelTombol.add(btnPelanggan);
        panelTombol.add(btnKendaraan);
        panelTombol.add(btnJenisPekerjaan);
        panelTombol.add(btnServis);

        JLabel footer = new JLabel(
                "Aplikasi Pengelolaan Servis Kendaraan",
                JLabel.CENTER
        );

        add(panelAtas, BorderLayout.NORTH);
        add(panelTombol, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        btnPelanggan.addActionListener(e ->
                new FormPelanggan().setVisible(true)
        );

        btnKendaraan.addActionListener(e ->
                new FormKendaraan().setVisible(true)
        );

        btnJenisPekerjaan.addActionListener(e ->
                new FormJenisPekerjaan().setVisible(true)
        );

        btnServis.addActionListener(e ->
                new FormServis().setVisible(true)
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MenuUtamaTim().setVisible(true);
        });
    }
}
