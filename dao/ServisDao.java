package dao;

import db.Koneksi;
import exception.AppException;
import exception.DataAccessException;
import model.Servis;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ServisDao extends BaseDao<Servis> {

    @Override
    protected String namaTabel() {
        return "servis";
    }

    @Override
    protected String[] kolomData() {
        return new String[] {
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
        ps.setString(5, s.getStatus());
        ps.setDouble(6, s.getBiaya());
    }

    @Override
    protected Servis dariBaris(ResultSet r) throws SQLException {
        Servis s = new Servis();
        s.setId(r.getInt("id"));
        s.setKendaraanId(r.getInt("kendaraan_id"));
        s.setJenisPekerjaanId(r.getInt("jenis_pekerjaan_id"));
        s.setTanggalMasuk(r.getString("tanggal_masuk"));
        s.setKeluhan(r.getString("keluhan"));
        s.setStatus(r.getString("status"));
        s.setBiaya(r.getDouble("biaya"));
        return s;
    }

    public List<Servis> cariKeluhanAtauStatus(String kataKunci) throws AppException {
        String pola = "%" + kataKunci.trim() + "%";
        String sql = "SELECT id, kendaraan_id, jenis_pekerjaan_id, tanggal_masuk, keluhan, status, biaya "
                + "FROM " + namaTabel()
                + " WHERE keluhan LIKE ? OR status LIKE ? ORDER BY id DESC";
        List<Servis> hasil = new ArrayList<>();
        try (Connection conn = Koneksi.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(dariBaris(rs));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAccessException("mencari data servis", e);
        }
    }
}
