package dao;

import exception.DataAccessException;
import model.Pelanggan;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class PelangganDao extends BaseDao<Pelanggan> {

    @Override
    protected String namaTabel() {
        return "pelanggan";
    }

    @Override
    protected String[] kolomData() {
        return new String[]{"nama", "telepon", "alamat"};
    }

    @Override
    protected void isiParameter(PreparedStatement ps, Pelanggan p) throws SQLException {
        ps.setString(1, p.getNama());
        ps.setString(2, p.getTelepon());
        ps.setString(3, p.getAlamat());
    }

    @Override
    protected Pelanggan dariBaris(ResultSet r) throws SQLException {
        Pelanggan p = new Pelanggan();
        p.setId(r.getInt("id"));
        p.setNama(r.getString("nama"));
        p.setTelepon(r.getString("telepon"));
        p.setAlamat(r.getString("alamat"));
        return p;
    }

    // ---------- pencarian khas modul pelanggan ----------

    public Pelanggan cariTelepon(String telepon) throws DataAccessException {
        List<Pelanggan> hasil = cariDengan("telepon", telepon);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    public List<Pelanggan> cariNama(String nama) throws DataAccessException {
        return cariDengan("nama", nama);
    }
}
