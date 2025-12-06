package dao;

import model.NhaCungCap;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NhaCungCapDAO {

    // Lấy tất cả NCC
    public List<NhaCungCap> getAll() {
        List<NhaCungCap> list = new ArrayList<>();
        String sql = "SELECT maNCC, tenNCC, diaChi, sdt FROM NhaCungCap";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new NhaCungCap(
                        rs.getString("maNCC"),
                        rs.getString("tenNCC"),
                        rs.getString("diaChi"),
                        rs.getString("sdt")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Thêm NCC
    public boolean them(NhaCungCap ncc) {
        String sql = "INSERT INTO NhaCungCap (maNCC, tenNCC, diaChi, sdt) VALUES (?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ncc.getMaNCC());
            ps.setString(2, ncc.getTenNCC());
            ps.setString(3, ncc.getDiaChi());
            ps.setString(4, ncc.getSdt());

            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException icve) {
            // Trùng mã NCC
            icve.printStackTrace();
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Sửa NCC
    public boolean sua(NhaCungCap ncc) {
        String sql = "UPDATE NhaCungCap SET tenNCC = ?, diaChi = ?, sdt = ? WHERE maNCC = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ncc.getTenNCC());
            ps.setString(2, ncc.getDiaChi());
            ps.setString(3, ncc.getSdt());
            ps.setString(4, ncc.getMaNCC());

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Xóa NCC
    public boolean xoa(String maNCC) {
        String sql = "DELETE FROM NhaCungCap WHERE maNCC = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maNCC);
            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException icve) {
            // Đang bị ràng buộc FK (tồn tại sản phẩm dùng NCC này)
            icve.printStackTrace();
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Tìm theo mã
    public NhaCungCap findById(String maNCC) {
        String sql = "SELECT maNCC, tenNCC, diaChi, sdt FROM NhaCungCap WHERE maNCC = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maNCC);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new NhaCungCap(
                            rs.getString("maNCC"),
                            rs.getString("tenNCC"),
                            rs.getString("diaChi"),
                            rs.getString("sdt")
                    );
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Tìm kiếm theo mã / tên / SĐT
    public List<NhaCungCap> timKiem(String keyword) {
        List<NhaCungCap> list = new ArrayList<>();
        String sql = "SELECT maNCC, tenNCC, diaChi, sdt FROM NhaCungCap " +
                     "WHERE maNCC LIKE ? OR tenNCC LIKE ? OR sdt LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String key = "%" + keyword + "%";
            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new NhaCungCap(
                            rs.getString("maNCC"),
                            rs.getString("tenNCC"),
                            rs.getString("diaChi"),
                            rs.getString("sdt")
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Tạo mã NCC mới: NCC001, NCC002, ...
    public String taoMaNCCMoi() {
        String sql = "SELECT MAX(CAST(SUBSTRING(maNCC, 4) AS UNSIGNED)) " +
                     "FROM NhaCungCap WHERE maNCC LIKE 'NCC%'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                int max = rs.getInt(1); // nếu null => 0
                return String.format("NCC%03d", max + 1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "NCC001";
    }
}
