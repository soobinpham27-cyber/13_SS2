package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // === THÔNG TIN KẾT NỐI CSDL ===
    // TÊN DATABASE phải trùng với db.sql: shoe_shop
    private static final String URL =
            "jdbc:mysql://localhost:3306/shoe_shop"
            + "?useUnicode=true&characterEncoding=UTF-8"
            + "&useSSL=false&serverTimezone=UTC"
            + "&allowPublicKeyRetrieval=true";

    // Tài khoản MySQL – chỉnh cho đúng với máy bạn
    private static final String USER = "root";    // hoặc "root"
    private static final String PASSWORD = "123456";   // mật khẩu tương ứng

    /**
     * Mỗi lần gọi sẽ tạo MỘT kết nối mới.
     * Các DAO dùng try-with-resources sẽ tự đóng connection.
     */
    public static Connection getConnection() {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Kết nối CSDL thành công!");
            return conn;
        } catch (SQLException e) {
            System.out.println("Kết nối CSDL thất bại!");
            e.printStackTrace();
            return null;
        }
    }

    // Đóng kết nối im lặng
    public static void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
                System.out.println("Đã đóng kết nối CSDL.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // Test nhanh
    public static void main(String[] args) {
        Connection c = getConnection();
        closeQuietly(c);
    }
}
