package dao;

import db.Koneksi;
import exception.AppException;
import exception.DataAccessException;
import exception.DataDirujukException;
import model.BaseEntity;
import util.Catatan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLDataException;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

public abstract class BaseDao<T extends BaseEntity> {

    // ---------- kontrak wajib diisi oleh setiap DAO turunan ----------

    protected abstract String namaTabel();

    protected abstract String[] kolomData();

    protected abstract void isiParameter(PreparedStatement ps, T objek)
            throws SQLException;

    protected abstract T dariBaris(ResultSet r) throws SQLException;

    // ---------- operasi CRUD bersama ----------

    public void simpan(T objek) throws AppException {
        objek.validasi();
        try (Connection c = Koneksi.buka()) {
            sisipkan(c, objek);
        } catch (SQLException e) {
            throw new DataAccessException("gagal menyimpan data " + namaTabel(), e);
        }
    }

    public boolean ubah(T objek) throws AppException {
        objek.validasi();
        String sql = lihatSqlUpdate();
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, objek);
            ps.setInt(kolomData().length + 1, objek.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("gagal mengubah data " + namaTabel(), e);
        }
    }

    public boolean hapus(int id) throws AppException {
        String sql = "DELETE FROM " + namaTabel() + " WHERE id = ?";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            // SQLState kelas 23: pelanggaran integritas. Pada DELETE, satu-satunya
            // sebabnya adalah kunci tamu: baris ini masih dirujuk tabel lain.
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                throw new DataDirujukException(namaTabel(), e);
            }
            throw new DataAccessException("gagal menghapus data " + namaTabel(), e);
        }
    }

    public List<T> ambilSemua() throws DataAccessException {
        String sql = "SELECT * FROM " + namaTabel() + " ORDER BY id";
        List<T> hasil = new ArrayList<T>();
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                try {
                    hasil.add(dariBaris(r));
                } catch (SQLDataException e) {
                    // Daftar untuk ditampilkan: baris rusak dilewati dan dicatat.
                    Catatan.log().log(Level.WARNING, "baris " + namaTabel()
                            + " id " + r.getInt("id") + " dilewati", e);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("gagal mengambil data " + namaTabel(), e);
        }
        return hasil;
    }

    public T cariId(int id) throws DataAccessException {
        String sql = "SELECT * FROM " + namaTabel() + " WHERE id = ?";
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? dariBaris(r) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("gagal mencari data " + namaTabel(), e);
        }
    }

    /**
     * Mencari seluruh baris yang satu kolomnya bernilai tertentu.
     *
     * protected, bukan public: yang boleh memakainya hanya DAO turunan, yang
     * membungkusnya menjadi method bernama jelas seperti cariTujuan.
     */
    protected List<T> cariDengan(String kolom, Object nilai)
            throws DataAccessException {
        if (!kolomDiizinkan(kolom)) {
            throw new DataAccessException("kolom '" + kolom
                    + "' bukan milik tabel " + namaTabel(), null);
        }
        String sql = "SELECT * FROM " + namaTabel()
                + " WHERE " + kolom + " = ? ORDER BY id";
        List<T> hasil = new ArrayList<T>();
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, nilai);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    hasil.add(dariBaris(r));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("gagal mencari data " + namaTabel(), e);
        }
        return hasil;
    }

    // ---------- untuk DAO yang memakai transaksi ----------

    /**
     * Menyisipkan satu baris memakai koneksi milik pemanggil, sehingga ikut
     * transaksi pemanggil: baru tersimpan permanen saat pemanggil commit.
     */
    protected void sisipkan(Connection c, T objek) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(lihatSqlInsert(),
                Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(ps, objek);
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    objek.setId(kunci.getInt(1));
                }
            }
        }
    }

    /**
     * Membaca satu baris sekaligus menguncinya. Transaksi lain yang mengunci
     * baris yang sama menunggu sampai transaksi c di-commit atau di-rollback.
     */
    protected T kunci(Connection c, int id) throws SQLException {
        String sql = "SELECT * FROM " + namaTabel() + " WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? dariBaris(r) : null;
            }
        }
    }

    /** Hanya nama kolom yang ditulis sendiri oleh DAO turunan yang diizinkan. */
    private boolean kolomDiizinkan(String kolom) {
        for (String k : kolomData()) {
            if (k.equals(kolom)) {
                return true;
            }
        }
        return false;
    }

    // ---------- penyusun SQL otomatis ----------

    public String lihatSqlInsert() {
        String[] kolom = kolomData();
        StringBuilder daftarKolom = new StringBuilder();
        StringBuilder tandaTanya = new StringBuilder();
        for (int i = 0; i < kolom.length; i++) {
            if (i > 0) {
                daftarKolom.append(", ");
                tandaTanya.append(", ");
            }
            daftarKolom.append(kolom[i]);
            tandaTanya.append("?");
        }
        return "INSERT INTO " + namaTabel()
                + " (" + daftarKolom + ") VALUES (" + tandaTanya + ")";
    }

    public String lihatSqlUpdate() {
        String[] kolom = kolomData();
        StringBuilder bagianSet = new StringBuilder();
        for (int i = 0; i < kolom.length; i++) {
            if (i > 0) {
                bagianSet.append(", ");
            }
            bagianSet.append(kolom[i]).append(" = ?");
        }
        return "UPDATE " + namaTabel()
                + " SET " + bagianSet + " WHERE id = ?";
    }
}
