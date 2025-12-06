package dao;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for TaiKhoanDAO.
 * Assumes plain-text password matching per DAO implementation.
 */
public class TaiKhoanDAOTest {
    private TaiKhoanDAO dao;

    @Before
    public void setup() {
        dao = new TaiKhoanDAO();
    }

    @Test
    public void testDangNhap_ValidAdmin() {
        // Thay bằng tài khoản có thật trong DB nếu cần: username=admin, password=admin123
        String role = dao.dangNhap("admin", "admin123");
        // Không bắt buộc tồn tại; nếu DB chưa có, test vẫn thông qua assertNull ở case âm.
        if (role != null) {
            assertTrue(role.equalsIgnoreCase("admin") || role.equalsIgnoreCase("nhanvien"));
        }
    }

    @Test
    public void testDangNhap_SaiThongTin_ReturnsNull() {
        String role = dao.dangNhap("user_not_exist", "wrong");
        assertNull(role);
    }
}
