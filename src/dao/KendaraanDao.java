package dao;

import exception.AppException;
import exception.DataAccessException;
import exception.PlatNomorGandaException;
import model.Kendaraan;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class KendaraanDao extends BaseDao<Kendaraan> {

    @Override
    protected String namaTabel() {
        return "kendaraan";
    }

    @Override
    protected String[] kolomData() {
        // Urutan nama kolom di MySQL (tanpa kolom primary key id)
        return new String[]{"plat_nomor", "merek", "tahun", "pelanggan_id"};
    }

    @Override
    protected void isiParameter(PreparedStatement ps, Kendaraan k) throws SQLException {
        // Urutan parameter di sini WAJIB SAMA PERSIS dengan urutan di kolomData()
        ps.setString(1, k.getPlatNomor());
        ps.setString(2, k.getMerek());
        ps.setInt(3, k.getTahun());
        ps.setInt(4, k.getPelangganId());
    }

    @Override
    protected Kendaraan dariBaris(ResultSet r) throws SQLException {
        Kendaraan k = new Kendaraan();

        try {
            k.setId(r.getInt("id"));
        } catch (SQLException e) {
            k.setId(r.getInt("id_kendaraan"));
        }

        k.setPlatNomor(r.getString("plat_nomor"));
        k.setMerek(r.getString("merek"));
        k.setTahun(r.getInt("tahun"));
        k.setPelangganId(r.getInt("pelanggan_id"));

        return k;
    }

    // ---------- pencarian khas modul kendaraan (Jobsheet 13) ----------

    public Kendaraan cariPlatNomor(String platNomor) throws DataAccessException {
        List<Kendaraan> hasil = cariDengan("plat_nomor", platNomor);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    public List<Kendaraan> cariMerek(String merek) throws DataAccessException {
        return cariDengan("merek", merek);
    }

    // ---------- skenario kegagalan modul kendaraan (Jobsheet 15) ----------

    @Override
    public void simpan(Kendaraan k) throws AppException {
        k.validasi();
        String plat = k.getPlatNomor().trim();
        k.setPlatNomor(plat);
        if (cariPlatNomor(plat) != null) {
            throw new PlatNomorGandaException(plat);
        }
        super.simpan(k);
    }

    @Override
    public boolean ubah(Kendaraan k) throws AppException {
        k.validasi();
        String plat = k.getPlatNomor().trim();
        k.setPlatNomor(plat);
        Kendaraan ada = cariPlatNomor(plat);
        if (ada != null && ada.getId() != k.getId()) {
            throw new PlatNomorGandaException(plat);
        }
        return super.ubah(k);
    }
}
