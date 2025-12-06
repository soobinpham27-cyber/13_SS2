package dao;

import model.SanPham;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for SanPhamDAO.
 */
public class SanPhamDAOTest {
    private SanPhamDAO dao;
    private final String MA_TEST = "SP_TEST_01";

    @Before
    public void setup() {
        dao = new SanPhamDAO();
        dao.xoa(MA_TEST); // cleanup
    }

    @Test
    public void testThem_Find_Sua_Xoa() {
        // maNCC có thể null (DAO sẽ setNull) nếu không muốn ràng buộc FK ở đây
        SanPham sp = new SanPham(MA_TEST, "Giày Test", "Sneaker", 500000.0, 10, null);
        assertTrue("Thêm SP mới phải thành công", dao.them(sp));

        SanPham found = dao.findById(MA_TEST);
        assertNotNull(found);
        assertEquals("Giày Test", found.getTenSP());

        SanPham update = new SanPham(MA_TEST, "Giày Mới", "Running", 550000.0, 8, null);
        assertTrue("Sửa SP phải thành công", dao.sua(update));

        SanPham after = dao.findById(MA_TEST);
        assertNotNull(after);
        assertEquals("Giày Mới", after.getTenSP());
        assertEquals("Running", after.getLoai());
        assertEquals(550000.0, after.getGiaBan(), 0.001);
        assertEquals(8, after.getSoLuongTon());

        List<SanPham> list = dao.timKiem("Giày");
        assertTrue(list.stream().anyMatch(x -> MA_TEST.equals(x.getMaSP())));

        assertTrue("Xóa SP phải thành công", dao.xoa(MA_TEST));
        assertNull(dao.findById(MA_TEST));
    }

    @Test
    public void testCapNhatTonKho_Decreases_WhenEnoughStock() {
        SanPham sp = new SanPham(MA_TEST, "SP Ton Kho", "Sneaker", 300000.0, 5, null);
        dao.xoa(MA_TEST);
        assertTrue(dao.them(sp));

        assertTrue(dao.capNhatTonKho(MA_TEST, 3));
        SanPham after = dao.findById(MA_TEST);
        assertNotNull(after);
        assertEquals(2, after.getSoLuongTon());

        // cleanup
        assertTrue(dao.xoa(MA_TEST));
    }

    @Test
    public void testCapNhatTonKho_Fails_WhenInsufficientStock() {
        SanPham sp = new SanPham(MA_TEST, "SP Ton Kho", "Sneaker", 300000.0, 2, null);
        dao.xoa(MA_TEST);
        assertTrue(dao.them(sp));

        assertFalse(dao.capNhatTonKho(MA_TEST, 5));
        // still 2
        SanPham after = dao.findById(MA_TEST);
        assertNotNull(after);
        assertEquals(2, after.getSoLuongTon());

        // cleanup
        assertTrue(dao.xoa(MA_TEST));
    }

    @Test
    public void testTaoMaSPMoi_Format() {
        String ma = dao.taoMaSPMoi();
        assertNotNull(ma);
        assertTrue(ma.startsWith("SP"));
    }
}
