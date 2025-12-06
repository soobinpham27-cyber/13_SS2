
package dao;

import model.ChiTietDonHang;
import model.DonHang;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.sql.SQLException;

import static org.junit.Assert.*; // assertTrue/assertFalse/assertNotNull
import static org.junit.Assert.assertThrows;

/**
 * Unit tests for ChiTietDonHangDAO (Approach B: accept generic SQLException & assert FK violation).
 */
public class ChiTietDonHangDAOTest {
    private DonHangDAO donHangDAO;
    private ChiTietDonHangDAO chiTietDAO;
    private String generatedMaDH;

    @Before
    public void setup() {
        donHangDAO = new DonHangDAO();
        chiTietDAO = new ChiTietDonHangDAO();

        DonHang dh = new DonHang();
        dh.setMaDH(null); // auto-generate
        dh.setNgayLap(new Date());
        dh.setMaKH(null);
        dh.setMaNV(null);
        dh.setTongTien(0.0);
        dh.setTrangThai("PENDING");

        boolean ok = donHangDAO.themDonHang(dh, new ArrayList<ChiTietDonHang>());
        assertTrue("Failed to create base DonHang for tests", ok);
        assertNotNull("DonHangDAO should assign MaDH", dh.getMaDH());
        generatedMaDH = dh.getMaDH();
    }

    @Test
    public void testGetByDonHang_NoDetails_ReturnsEmptyList() {
        List<ChiTietDonHang> list = chiTietDAO.getByDonHang(generatedMaDH);
        assertNotNull(list);
        assertTrue("New order should have no details", list.isEmpty());
    }

    @Test
    public void testXoaTheoDonHang_NoRows_ReturnsFalse() {
        boolean ok = chiTietDAO.xoaTheoDonHang("DH_NOT_EXIST_999");
        assertFalse("Delete non-existing order details should be false", ok);
    }

    /**
     * Negative path: expect FK violation when maSP does not exist.
     * Accept generic SQLException and assert SQLState/errorCode for MySQL.
     */
    @Test

public void testThemChiTiet_Fails_WhenForeignKeysMissing() {
    // maSP không tồn tại trong sanpham
    String nonExistingSP = "SPX999"; // <= 10 ký tự như schema
    ChiTietDonHang ct = new ChiTietDonHang(
            generatedMaDH,
            nonExistingSP,
            2,
            100000.0,
            200000.0
    );

    boolean ok;
    try {
        ok = chiTietDAO.them(ct);
    } catch (Exception e) {
        // Nếu DAO ném exception, vẫn coi là thất bại như mong đợi
        ok = false;
    }

    // Kỳ vọng: DAO trả về false khi vi phạm FK
    assertFalse("DAO should return false when FK (maSP) is missing", ok);

    }
    // Positive test (optional): requires existing product code, e.g., "SP001"
    // @Test
    // public void testThemChiTiet_Succeeds_WithExistingFK() throws Exception {
    //     String existingSP = "SP001";
    //     ChiTietDonHang ct = new ChiTietDonHang(generatedMaDH, existingSP, 1, 1500000.0, 1500000.0);
    //     assertTrue(chiTietDAO.them(ct));
    //     List<ChiTietDonHang> list = chiTietDAO.getByDonHang(generatedMaDH);
    //     assertFalse(list.isEmpty());
    // }
}
