package dao;

import model.NhaCungCap;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for NhaCungCapDAO.
 */
public class NhaCungCapDAOTest {
    private NhaCungCapDAO dao;
    private final String MA_TEST = "NCC_TEST_01";

    @Before
    public void setup() {
        dao = new NhaCungCapDAO();
        // Clean up if it exists
        dao.xoa(MA_TEST);
    }


@Test
public void testThem_Find_Sua_Xoa() {
    // Lấy mã NCC mới từ DAO để tránh trùng và đúng format
    String maMoi = dao.taoMaNCCMoi();
    dao.xoa(maMoi); // cleanup trước khi thêm

    // Add
    NhaCungCap ncc = new NhaCungCap(maMoi, "Đối tác Test", "Đà Nẵng", "0900000000");
    assertTrue("Thêm NCC mới phải thành công", dao.them(ncc));

    // Find
    NhaCungCap found = dao.findById(maMoi);
    assertNotNull(found);
    assertEquals("Đối tác Test", found.getTenNCC());

    // Update
    NhaCungCap update = new NhaCungCap(maMoi, "Đối tác Mới", "Hà Nội", "0911222333");
    assertTrue("Sửa NCC phải thành công", dao.sua(update));

    NhaCungCap after = dao.findById(maMoi);
    assertNotNull(after);
    assertEquals("Đối tác Mới", after.getTenNCC());
    assertEquals("Hà Nội", after.getDiaChi());
    assertEquals("0911222333", after.getSdt());

    // Search
    List<NhaCungCap> list = dao.timKiem("Đối tác");
    assertTrue("Tìm kiếm phải trả về ít nhất 1 kết quả",
            list.stream().anyMatch(x -> maMoi.equals(x.getMaNCC())));

    // Delete
    assertTrue("Xóa NCC phải thành công", dao.xoa(maMoi));
    assertNull("Sau khi xóa, findById phải trả về null", dao.findById(maMoi));
}

@Test
public void testThem_TrungMa_ShouldFail() {
    String ma = dao.taoMaNCCMoi();
    dao.xoa(ma); // cleanup

    NhaCungCap a = new NhaCungCap(ma, "A", "Addr", "0901");
    NhaCungCap b = new NhaCungCap(ma, "B", "Addr2", "0902");

    assertTrue("Thêm mới lần 1 phải thành công", dao.them(a));
    assertFalse("Thêm trùng mã phải trả về false", dao.them(b));

    // cleanup
    assertTrue(dao.xoa(ma));
}

    @Test
    public void testTaoMaNCCMoi_Format() {
        String ma = dao.taoMaNCCMoi();
        assertNotNull(ma);
        assertTrue("Mã NCC phải bắt đầu với NCC", ma.startsWith("NCC"));
    }
}
