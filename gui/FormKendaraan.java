package gui;

import dao.KendaraanDao;
import exception.AppException;
import exception.ValidationException;
import model.Kendaraan;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class FormKendaraan extends BaseForm {

    private final KendaraanDao dao = new KendaraanDao();

    // Jangan diberi nilai awal di sini - BaseForm memanggil susunKomponen() di konstruktor
    private JTextField txtPlatNomor;
    private JTextField txtMerek;
    private JTextField txtTahun;
    private JTextField txtPelangganId;
    private JTextField txtCariMerek;

    private GenericTableModel<Kendaraan> model;
    private JTable tabel;
    private int idTerpilih;

    public FormKendaraan() {
        super("Sistem Servis - Data Kendaraan", 760, 460);
        muatTabel();
    }

    @Override
    protected void susunKomponen() {
        txtPlatNomor = new JTextField();
        txtMerek = new JTextField();
        txtTahun = new JTextField();
        txtPelangganId = new JTextField();
        txtCariMerek = new JTextField(14);

        String[] label = {"Plat Nomor", "Merek", "Tahun", "ID Pelanggan"};
        JComponent[] isian = {txtPlatNomor, txtMerek, txtTahun, txtPelangganId};

        String[] kolom = {"Plat Nomor", "Merek", "Tahun", "ID Pelanggan"};
        model = new GenericTableModel<Kendaraan>(kolom,
                k -> new Object[]{k.getPlatNomor(), k.getMerek(),
                        k.getTahun(), k.getPelangganId()});
        tabel = new JTable(model);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabel.getSelectedRow() >= 0) {
                pilihBaris(model.baris(tabel.getSelectedRow()));
            }
        });

        JButton btnBaru = new JButton("Baru");
        JButton btnSimpan = new JButton("Simpan");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");

        btnBaru.addActionListener(e -> kosongkanIsian());
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());

        JPanel panelTombol = new JPanel();
        panelTombol.add(btnBaru);
        panelTombol.add(btnSimpan);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);

        JButton btnCari = new JButton("Cari merek");
        JButton btnSemua = new JButton("Tampilkan semua");
        btnCari.addActionListener(e -> cariMerek());
        btnSemua.addActionListener(e -> {
            txtCariMerek.setText("");
            muatTabel();
        });

        JPanel panelCari = new JPanel();
        panelCari.add(new JLabel("Merek:"));
        panelCari.add(txtCariMerek);
        panelCari.add(btnCari);
        panelCari.add(btnSemua);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(panelIsian("Isian Kendaraan", label, isian), BorderLayout.CENTER);
        atas.add(panelTombol, BorderLayout.SOUTH);

        setLayout(new BorderLayout(8, 8));
        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(panelCari, BorderLayout.SOUTH);
    }

    private Kendaraan dariIsian() throws ValidationException {
        Kendaraan k = new Kendaraan();
        k.setId(idTerpilih);
        k.setPlatNomor(txtPlatNomor.getText());
        k.setMerek(txtMerek.getText());

        String tahunTeks = txtTahun.getText().trim();
        if (tahunTeks.isEmpty()) {
            throw new ValidationException("tahun", "tidak boleh kosong");
        }
        try {
            k.setTahun(Integer.parseInt(tahunTeks));
        } catch (NumberFormatException e) {
            throw new ValidationException("tahun", "harus berupa angka");
        }

        String pelangganTeks = txtPelangganId.getText().trim();
        if (pelangganTeks.isEmpty()) {
            throw new ValidationException("ID pelanggan", "tidak boleh kosong");
        }
        try {
            k.setPelangganId(Integer.parseInt(pelangganTeks));
        } catch (NumberFormatException e) {
            throw new ValidationException("ID pelanggan", "harus berupa angka");
        }

        return k;
    }

    private void muatTabel() {
        try {
            model.isiUlang(dao.ambilSemua());
        } catch (AppException e) {
            tampilkanKesalahan(e);
        }
    }

    private void cariMerek() {
        String merek = txtCariMerek.getText().trim();
        if (merek.isEmpty()) {
            muatTabel();
            return;
        }
        try {
            List<Kendaraan> hasil = dao.cariMerek(merek);
            model.isiUlang(hasil);
            if (hasil.isEmpty()) {
                pesan("Tidak ada kendaraan bermerek " + merek + ".");
            }
        } catch (AppException e) {
            tampilkanKesalahan(e);
        }
    }

    private void pilihBaris(Kendaraan k) {
        idTerpilih = k.getId();
        txtPlatNomor.setText(k.getPlatNomor());
        txtMerek.setText(k.getMerek());
        txtTahun.setText(String.valueOf(k.getTahun()));
        txtPelangganId.setText(String.valueOf(k.getPelangganId()));
    }

    private void kosongkanIsian() {
        idTerpilih = 0;
        txtPlatNomor.setText("");
        txtMerek.setText("");
        txtTahun.setText("");
        txtPelangganId.setText("");
        tabel.clearSelection();
        txtPlatNomor.requestFocus();
    }

    private void simpan() {
        try {
            Kendaraan k = dariIsian();
            dao.simpan(k);
            pesan("Tersimpan dengan id " + k.getId() + ".");
            kosongkanIsian();
            muatTabel();
        } catch (AppException e) {
            tampilkanKesalahan(e);
        }
    }

    private void ubah() {
        if (idTerpilih == 0) {
            pesan("Pilih baris kendaraan pada tabel terlebih dahulu.");
            return;
        }
        try {
            Kendaraan k = dariIsian();
            if (dao.ubah(k)) {
                pesan("Perubahan disimpan.");
                kosongkanIsian();
                muatTabel();
            } else {
                pesan("Data kendaraan tidak ditemukan.");
            }
        } catch (AppException e) {
            tampilkanKesalahan(e);
        }
    }

    private void hapus() {
        if (idTerpilih == 0) {
            pesan("Pilih baris kendaraan pada tabel terlebih dahulu.");
            return;
        }
        if (!konfirmasi("Hapus data kendaraan ini?")) {
            return;
        }
        try {
            if (dao.hapus(idTerpilih)) {
                pesan("Data kendaraan dihapus.");
                kosongkanIsian();
                muatTabel();
            } else {
                pesan("Data kendaraan tidak ditemukan.");
            }
        } catch (AppException e) {
            tampilkanKesalahan(e);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new FormKendaraan().setVisible(true);
            }
        });
    }
}
