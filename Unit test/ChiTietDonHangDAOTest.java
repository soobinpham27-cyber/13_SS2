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
 * Unit tests for ChiTietDonHangDAO.
 * Notes:
 * - These tests exercise positive/negative paths without requiring a full UI.
 * - For positive insert that depends on product (MaSP) foreign key, see the @Ignore test and README.
 */
public class ChiTietDonHangDAOTest {
    private DonHangDAO donHangDAO;
    private ChiTietDonHangDAO chiTietDAO;

    private String generatedMaDH; // will be created in setup

    @Before
    public void setup() {
        donHangDAO = new DonHangDAO();
        chiTietDAO = new ChiTietDonHangDAO();

        // Create a fresh order (no details) to use in tests
        DonHang dh = new DonHang();
        dh.setMaDH(null);           // let DAO auto-generate DHxxx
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

    @Test
    public void testThemChiTiet_Fails_WhenForeignKeysMissing() {
        // Use non-existing product code to trigger FK failure (if FK is enforced)
        ChiTietDonHang ct = new ChiTietDonHang(
                generatedMaDH,
                "SP_NOT_EXIST_999",
                2,
                100000.0,
                200000.0
        );
        boolean ok = chiTietDAO.them(ct);
        assertFalse("Insert detail with missing FK should fail", ok);
    }

    // Uncomment and adjust product code to run a positive insertion test
    // Requires a valid existing product code in DB (e.g., "SP001")
    // @Test
    // public void testThemChiTiet_Succeeds_WithExistingFK() {
    //     String existingSP = "SP001"; // change to an existing product code in your DB
    //     ChiTietDonHang ct = new ChiTietDonHang(
    //             generatedMaDH,
    //             existingSP,
    //             1,
    //             1500000.0,
    //             1500000.0
    //     );
    //     boolean ok = chiTietDAO.them(ct);
    //     assertTrue(ok);
    //     List<ChiTietDonHang> list = chiTietDAO.getByDonHang(generatedMaDH);
    //     assertFalse(list.isEmpty());
    // }
}
