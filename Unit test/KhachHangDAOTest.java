package dao;

import model.KhachHang;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for KhachHangDAO (CRUD + search + code generation).
 */
public class KhachHangDAOTest {
    private KhachHangDAO dao;
    private final String MA_TEST = "KH_TEST_01";

    @Before
    public void setup() {
        dao = new KhachHangDAO();
        dao.xoa(MA_TEST); // cleanup if exists
    }

    @Test
    public void testThem_Find_Sua_Xoa() {
        KhachHang kh = new KhachHang(MA_TEST, "Nguyen Van Test", "Da Nang", "0900000000");
        assertTrue(dao.them(kh));

        KhachHang found = dao.findById(MA_TEST);
        assertNotNull(found);
        assertEquals("Nguyen Van Test", found.getTenKH());

        KhachHang update = new KhachHang(MA_TEST, "Le Thi Update", "Ha Noi", "0911222333");
        assertTrue(dao.sua(update));

        KhachHang after = dao.findById(MA_TEST);
        assertNotNull(after);
        assertEquals("Le Thi Update", after.getTenKH());
        assertEquals("Ha Noi", after.getDiaChi());
        assertEquals("0911222333", after.getSdt());

        List<KhachHang> list = dao.timKiem("Le Thi");
        assertTrue(list.stream().anyMatch(x -> MA_TEST.equals(x.getMaKH())));

        assertTrue(dao.xoa(MA_TEST));
        assertNull(dao.findById(MA_TEST));
    }

    @Test
    public void testThem_TrungMa_ShouldFail() {
        KhachHang a = new KhachHang(MA_TEST, "A", "Addr", "0901");
        KhachHang b = new KhachHang(MA_TEST, "B", "Addr2", "0902");
        dao.xoa(MA_TEST);
        assertTrue(dao.them(a));
        assertFalse(dao.them(b));
        assertTrue(dao.xoa(MA_TEST));
    }

    @Test
    public void testTaoMaKHMoi_Format() {
        String ma = dao.taoMaKHMoi();
        assertNotNull(ma);
        assertTrue(ma.startsWith("KH"));
    }
}
