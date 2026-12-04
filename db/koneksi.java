package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class koneksi {
    private static Connection koneksi;

    public static Connection buka() throws SQLException {
        if (koneksi == null || koneksi.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");

                String url = "jdbc:mysql://localhost:3306/serviskendaraan";
                String user = "root";
                String password = "";

                koneksi = DriverManager.getConnection(url, user, password);
            } catch (ClassNotFoundException e) {
                throw new SQLException("Driver JDBC MySQL tidak ditemukan!", e);
            }
        }
        return koneksi;
    }
}