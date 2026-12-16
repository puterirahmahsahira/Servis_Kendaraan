package dao;

import exception.AppException;
import exception.DataAccessException;
import exception.JenisPekerjaanSudahAdaException;
import model.JenisPekerjaan;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class JenisPekerjaanDao extends BaseDao<JenisPekerjaan> {

    @Override
    protected String namaTabel() {
        return "jenis_pekerjaan";
    }

    @Override
    protected String[] kolomData() {
        return new String[]{"nama", "tarif"};
    }

    @Override
    protected void isiParameter(PreparedStatement ps, JenisPekerjaan jp)
            throws SQLException {
        ps.setString(1, jp.getNama());
        ps.setInt(2, jp.getTarif());
    }

    @Override
    protected JenisPekerjaan dariBaris(ResultSet r) throws SQLException {
        JenisPekerjaan jp = new JenisPekerjaan();
        jp.setId(r.getInt("id"));
        jp.setNama(r.getString("nama"));
        jp.setTarif(r.getInt("tarif"));
        return jp;
    }

    public JenisPekerjaan cariNama(String nama) throws DataAccessException {
        List<JenisPekerjaan> hasil = cariDengan("nama", nama);
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    public List<JenisPekerjaan> cariNamaList(String nama) throws DataAccessException {
        return cariDengan("nama", nama);
    }

    @Override
    public void simpan(JenisPekerjaan jp) throws AppException {
        jp.validasi();
        String nama = jp.getNama().trim();
        if (cariNama(nama) != null) {
            throw new JenisPekerjaanSudahAdaException(nama);
        }
        jp.setNama(nama);
        super.simpan(jp);
    }

    @Override
    public boolean ubah(JenisPekerjaan jp) throws AppException {
        jp.validasi();
        String nama = jp.getNama().trim();
        JenisPekerjaan ada = cariNama(nama);
        if (ada != null && ada.getId() != jp.getId()) {
            throw new JenisPekerjaanSudahAdaException(nama);
        }
        jp.setNama(nama);
        return super.ubah(jp);
    }
}
