package gui;

import dao.JenisPekerjaanDao;
import dao.KendaraanDao;
import dao.ServisDao;
import exception.AppException;
import model.JenisPekerjaan;
import model.Kendaraan;
import model.Servis;
import model.StatusServis;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/** MODUL TRANSAKSI. Form ini hanya mengumpulkan pilihan dan isian pengguna. */
public class FormServis extends BaseForm {

    private final ServisDao dao = new ServisDao();
    private final KendaraanDao kendaraanDao = new KendaraanDao();
    private final JenisPekerjaanDao jenisPekerjaanDao = new JenisPekerjaanDao();

    private JComboBox<Kendaraan> cmbKendaraan;
    private JComboBox<JenisPekerjaan> cmbJenisPekerjaan;
    private JTextField txtKeluhan;
    private JLabel lblAntrian;
    private GenericTableModel<Servis> model;
    private JTable tabel;
    private Map<Integer, Kendaraan> petaKendaraan;
    private Map<Integer, JenisPekerjaan> petaJenisPekerjaan;

    public FormServis() {
        super("Servis Kendaraan - Transaksi Servis", 860, 500);
        muatPilihan();
        muatTabel();
    }

    @Override
    protected void susunKomponen() {
        petaKendaraan = new HashMap<Integer, Kendaraan>();
        petaJenisPekerjaan = new HashMap<Integer, JenisPekerjaan>();

        cmbKendaraan = new JComboBox<Kendaraan>();
        cmbJenisPekerjaan = new JComboBox<JenisPekerjaan>();
        txtKeluhan = new JTextField(20);
        lblAntrian = new JLabel(" ");
        cmbJenisPekerjaan.addActionListener(e -> perbaruiAntrian());

        String[] label = {"Kendaraan", "Jenis Pekerjaan", "Keluhan", "Antrian Aktif"};
        JComponent[] isian = {cmbKendaraan, cmbJenisPekerjaan, txtKeluhan, lblAntrian};

        String[] kolom = {"No", "Kendaraan", "Jenis Pekerjaan", "Tgl Masuk", "Keluhan", "Status", "Biaya"};
        model = new GenericTableModel<Servis>(kolom,
                s -> new Object[]{
                        s.getId(),
                        namaKendaraan(s.getKendaraanId()),
                        namaPekerjaan(s.getJenisPekerjaanId()),
                        s.getTanggalMasuk(),
                        s.getKeluhan(),
                        s.getStatus(),
                        "Rp " + (long) s.getBiaya()
                });

        tabel = new JTable(model);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton btnDaftar = new JButton("Daftar Servis");
        JButton btnKerjakan = new JButton("Kerjakan");
        JButton btnSelesai = new JButton("Selesai");
        JButton btnDiambil = new JButton("Diambil");
        JButton btnMuat = new JButton("Muat ulang");

        btnDaftar.addActionListener(e -> daftarServis());
        btnKerjakan.addActionListener(e -> ubahStatus(StatusServis.DIKERJAKAN));
        btnSelesai.addActionListener(e -> ubahStatus(StatusServis.SELESAI));
        btnDiambil.addActionListener(e -> ubahStatus(StatusServis.DIAMBIL));
        btnMuat.addActionListener(e -> {
            muatPilihan();
            muatTabel();
        });

        JPanel panelTombol = new JPanel();
        panelTombol.add(btnDaftar);
        panelTombol.add(btnKerjakan);
        panelTombol.add(btnSelesai);
        panelTombol.add(btnDiambil);
        panelTombol.add(btnMuat);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(panelIsian("Servis Baru", label, isian), BorderLayout.CENTER);
        atas.add(panelTombol, BorderLayout.SOUTH);

        setLayout(new BorderLayout(8, 8));
        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
    }

    private void muatPilihan() {
        try {
            cmbKendaraan.removeAllItems();
            petaKendaraan.clear();
            for (Kendaraan k : kendaraanDao.ambilSemua()) {
                cmbKendaraan.addItem(k);
                petaKendaraan.put(k.getId(), k);
            }

            cmbJenisPekerjaan.removeAllItems();
            petaJenisPekerjaan.clear();
            for (JenisPekerjaan jp : jenisPekerjaanDao.ambilSemua()) {
                cmbJenisPekerjaan.addItem(jp);
                petaJenisPekerjaan.put(jp.getId(), jp);
            }
        } catch (AppException e) {
            tampilkanKesalahan(e);
        }
    }

    private void muatTabel() {
        try {
            model.isiUlang(dao.ambilSemua());
            perbaruiAntrian();
        } catch (AppException e) {
            tampilkanKesalahan(e);
        }
    }

    private String namaKendaraan(int id) {
        Kendaraan k = petaKendaraan.get(id);
        return k == null ? "#" + id : k.getPlatNomor() + " (" + k.getMerek() + ")";
    }

    private String namaPekerjaan(int id) {
        JenisPekerjaan jp = petaJenisPekerjaan.get(id);
        return jp == null ? "#" + id : jp.getNama();
    }

    private void perbaruiAntrian() {
        JenisPekerjaan jp = (JenisPekerjaan) cmbJenisPekerjaan.getSelectedItem();
        if (jp == null) {
            lblAntrian.setText(" ");
            return;
        }
        try {
            int aktif = dao.antrianAktif(jp.getId());
            lblAntrian.setText(aktif + " dari maksimal " + ServisDao.BATAS_ANTRIAN);
        } catch (AppException e) {
            lblAntrian.setText("tidak terbaca");
        }
    }

    private void daftarServis() {
        Kendaraan k = (Kendaraan) cmbKendaraan.getSelectedItem();
        JenisPekerjaan jp = (JenisPekerjaan) cmbJenisPekerjaan.getSelectedItem();
        if (k == null || jp == null) {
            pesan("Pilih kendaraan dan jenis pekerjaan lebih dahulu.");
            return;
        }
        try {
            String tglHariIni = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            Servis baru = new Servis(k.getId(), jp.getId(), tglHariIni, txtKeluhan.getText());
            dao.simpan(baru);
            pesan("Servis tersimpan dengan nomor " + baru.getId() + ".");
            txtKeluhan.setText("");
            muatTabel();
        } catch (AppException e) {
            tampilkanKesalahan(e);
        }
    }

    private void ubahStatus(StatusServis baru) {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            pesan("Pilih dulu satu baris di tabel.");
            return;
        }
        Servis dipilih = model.baris(baris);
        if (baru == StatusServis.SELESAI) {
            JenisPekerjaan jp = petaJenisPekerjaan.get(dipilih.getJenisPekerjaanId());
            if (jp != null) {
                dipilih.setBiaya(jp.getTarif());
            }
        }
        try {
            dao.ubahStatus(dipilih, baru);
            muatTabel();
        } catch (AppException e) {
            tampilkanKesalahan(e);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormServis().setVisible(true));
    }
}
