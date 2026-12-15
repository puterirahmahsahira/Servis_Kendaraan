package dao;

import db.Koneksi;
import exception.AntrianPekerjaanPenuhException;
import exception.AppException;
import exception.BatasServisPelangganException;
import exception.DataAccessException;
import exception.KendaraanSedangServisException;
import exception.ServisSudahDiambilException;
import exception.ValidationException;
import model.JenisPekerjaan;
import model.Kendaraan;
import model.Pelanggan;
import model.Servis;
import model.StatusServis;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLDataException;
import java.sql.SQLException;
import java.util.List;

/** MODUL TRANSAKSI. Aturan yang perlu bertanya ke basis data ada di sini. */
public class ServisDao extends BaseDao<Servis> {

    public static final int BATAS_ANTRIAN = 2;
    public static final int BATAS_SERVIS_PELANGGAN = 2;

    private final KendaraanDao kendaraanDao = new KendaraanDao();
    private final JenisPekerjaanDao jenisPekerjaanDao = new JenisPekerjaanDao();
    private final PelangganDao pelangganDao = new PelangganDao();

    @Override
    protected String namaTabel() {
        return "servis";
    }

    @Override
    protected String[] kolomData() {
        return new String[]{
                "kendaraan_id",
                "jenis_pekerjaan_id",
                "tanggal_masuk",
                "keluhan",
                "status",
                "biaya"
        };
    }

    @Override
    protected void isiParameter(PreparedStatement ps, Servis s) throws SQLException {
        ps.setInt(1, s.getKendaraanId());
        ps.setInt(2, s.getJenisPekerjaanId());
        ps.setString(3, s.getTanggalMasuk());
        ps.setString(4, s.getKeluhan());
        ps.setString(5, s.getStatus().name());
        ps.setDouble(6, s.getBiaya());
    }

    @Override
    protected Servis dariBaris(ResultSet r) throws SQLException {
        return new Servis(
                r.getInt("id"),
                r.getInt("kendaraan_id"),
                r.getInt("jenis_pekerjaan_id"),
                r.getString("tanggal_masuk"),
                r.getString("keluhan"),
                statusDari(r.getString("status")),
                r.getDouble("biaya")
        );
    }

    /** Teks dari basis data dinormalisasi agar variasi huruf atau istilah lama tetap terbaca. */
    private StatusServis statusDari(String teks) throws SQLException {
        if (teks == null) {
            throw new SQLDataException("status bernilai null");
        }
        String normal = teks.trim().toUpperCase();
        if ("PROSES".equals(normal)) {
            return StatusServis.DIKERJAKAN;
        }
        try {
            return StatusServis.valueOf(normal);
        } catch (IllegalArgumentException e) {
            throw new SQLDataException("status '" + teks + "' tidak dikenal", e);
        }
    }

    // ---------- pencarian khas modul servis ----------

    public List<Servis> cariKendaraan(int kendaraanId) throws DataAccessException {
        return cariDengan("kendaraan_id", kendaraanId);
    }

    /** Pencarian wajib Tema 5: mencari riwayat servis berdasarkan plat nomor. */
    public List<Servis> cariPlatNomor(String platNomor) throws DataAccessException {
        Kendaraan k = kendaraanDao.cariPlatNomor(platNomor);
        if (k == null) {
            return new java.util.ArrayList<Servis>();
        }
        return cariKendaraan(k.getId());
    }

    public List<Servis> cariJenisPekerjaan(int jenisPekerjaanId) throws DataAccessException {
        return cariDengan("jenis_pekerjaan_id", jenisPekerjaanId);
    }

    /** Menghitung jumlah servis aktif pada satu jenis pekerjaan. */
    public int antrianAktif(int jenisPekerjaanId) throws DataAccessException {
        int jumlah = 0;
        for (Servis s : cariJenisPekerjaan(jenisPekerjaanId)) {
            if (s.getStatus().aktif()) {
                jumlah++;
            }
        }
        return jumlah;
    }

    /** Menghitung jumlah servis aktif (belum DIAMBIL) milik satu pelanggan. */
    public int servisAktifPelanggan(int pelangganId) throws DataAccessException {
        int jumlah = 0;
        for (Kendaraan k : kendaraanDao.cariPelanggan(pelangganId)) {
            for (Servis s : cariKendaraan(k.getId())) {
                if (s.getStatus().aktif()) {
                    jumlah++;
                }
            }
        }
        return jumlah;
    }

    // ---------- aturan bisnis ----------

    @Override
    public void simpan(Servis s) throws AppException {
        s.validasi();
        try (Connection c = Koneksi.buka()) {
            c.setAutoCommit(false);
            try {
                // Baris jenis pekerjaan dikunci sampai commit atau rollback agar
                // dua petugas tidak membaca antrian aktif yang sama secara bersamaan.
                JenisPekerjaan pekerjaan = jenisPekerjaanDao.kunci(c, s.getJenisPekerjaanId());
                if (pekerjaan == null) {
                    throw new ValidationException("jenis pekerjaan", "tidak ditemukan");
                }
                periksaAturan(s, pekerjaan);
                sisipkan(c, s);
                c.commit();
            } catch (AppException | SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("gagal menyimpan data servis", e);
        }
    }

    /** Memeriksa seluruh aturan bisnis servis sebelum menyisipkan ke basis data. */
    private void periksaAturan(Servis s, JenisPekerjaan pekerjaan) throws AppException {
        Kendaraan kendaraan = kendaraanDao.cariId(s.getKendaraanId());
        if (kendaraan == null) {
            throw new ValidationException("kendaraan", "tidak ditemukan");
        }

        // Aturan 1 (Modul Kendaraan): satu kendaraan hanya boleh punya satu servis aktif.
        for (Servis lain : cariKendaraan(kendaraan.getId())) {
            if (lain.getStatus().aktif()) {
                throw new KendaraanSedangServisException(kendaraan.getPlatNomor());
            }
        }

        // Aturan 2 (Modul Jenis Pekerjaan - Sari): antrian aktif pada satu jenis pekerjaan tidak boleh melebihi batas.
        if (antrianAktif(pekerjaan.getId()) >= BATAS_ANTRIAN) {
            throw new AntrianPekerjaanPenuhException(pekerjaan.getNama(), BATAS_ANTRIAN);
        }

        // Aturan 3 (Modul Pelanggan - Nilam): satu pelanggan tidak boleh melebihi batas servis aktif yang belum diambil.
        if (servisAktifPelanggan(kendaraan.getPelangganId()) >= BATAS_SERVIS_PELANGGAN) {
            Pelanggan pelanggan = pelangganDao.cariId(kendaraan.getPelangganId());
            String namaPelanggan = (pelanggan != null)
                    ? pelanggan.getNama()
                    : "Pelanggan #" + kendaraan.getPelangganId();
            throw new BatasServisPelangganException(namaPelanggan, BATAS_SERVIS_PELANGGAN);
        }
    }

    /**
     * Aturan status (StatusTidakSahException) dijaga di entity Servis.
     * Di sini perubahan selalu dihitung dari keadaan terkini di basis data,
     * bukan dari objek yang kebetulan ada di layar.
     */
    public void ubahStatus(Servis dariLayar, StatusServis baru) throws AppException {
        Servis terkini = cariId(dariLayar.getId());
        if (terkini == null) {
            throw new ValidationException("servis", "tidak ditemukan");
        }
        if (terkini.getStatus() == StatusServis.DIAMBIL) {
            throw new ServisSudahDiambilException(terkini.getId());
        }
        terkini.ubahStatus(baru);
        if (baru == StatusServis.SELESAI && dariLayar.getBiaya() > 0) {
            terkini.setBiaya(dariLayar.getBiaya());
        }
        ubah(terkini);
    }
              }
