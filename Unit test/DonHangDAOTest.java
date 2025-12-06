package dao;

import model.ChiTietDonHang;
import model.DonHang;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for DonHangDAO.
 */
public class DonHangDAOTest {
    private DonHangDAO dao;

    @Before
    public void setup() {
        dao = new DonHangDAO();
    }

    @Test
    public void testThemDonHang_NoDetails_AutoGenerateMaDH() {
        DonHang dh = new DonHang();
        dh.setMaDH(null); // let DAO generate
        dh.setNgayLap(new Date());
        dh.setMaKH(null);
        dh.setMaNV(null);
        dh.setTongTien(0.0);
        dh.setTrangThai("PENDING");

        boolean ok = dao.themDonHang(dh, new ArrayList<ChiTietDonHang>());
        assertTrue(ok);
        assertNotNull("MaDH phải được gán sau khi thêm", dh.getMaDH());

        DonHang got = dao.findById(dh.getMaDH());
        assertNotNull("FindById phải trả về đơn vừa thêm", got);
        assertEquals("PENDING", got.getTrangThai());
    }

    @Test
    public void testThemDonHang_WithDetails() {
        DonHang dh = new DonHang();
        dh.setMaDH(null);
        dh.setNgayLap(new Date());
        dh.setMaKH(null);
        dh.setMaNV(null);
        dh.setTongTien(200000.0);
        dh.setTrangThai("PENDING");

        List<ChiTietDonHang> details = new ArrayList<>();
        // Using a non-existing product code may cause FK failure; in that case, expect false.
        details.add(new ChiTietDonHang(null, "SP_NOT_EXIST_999", 2, 100000.0, 200000.0));

        boolean ok = dao.themDonHang(dh, details);
        if (!ok) {
            // If FK is enforced, the transaction should roll back and dh.getMaDH() may or may not be set.
            assertNull("When transaction fails, order should not be persisted", dao.findById(dh.getMaDH()));
        } else {
            assertNotNull(dh.getMaDH());
            assertNotNull(dao.findById(dh.getMaDH()));
        }
    }

    @Test
    public void testGetAllDonHang_ReturnsList() {
        assertNotNull(dao.getAllDonHang());
    }
}
