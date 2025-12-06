package dao;

import util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TaiKhoanDAO {

    public String dangNhap(String username, String password) {
        String sql = "SELECT vaiTro FROM TaiKhoan WHERE username = ? AND password = ?";

        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) {
            // Kết nối lỗi
            return null;
        }

        try (conn;
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("vaiTro"); // "admin" / "nhanvien"
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
}
