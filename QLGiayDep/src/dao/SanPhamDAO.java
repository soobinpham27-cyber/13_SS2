package dao;

import model.SanPham;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SanPhamDAO {

    // Lấy toàn bộ sản phẩm
    public List<SanPham> getAll() {
        List<SanPham> list = new ArrayList<>();
        String sql = "SELECT maSP, tenSP, loai, giaBan, soLuongTon, maNCC FROM SanPham";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                SanPham sp = new SanPham(
                        rs.getString("maSP"),
                        rs.getString("tenSP"),
                        rs.getString("loai"),
                        rs.getDouble("giaBan"),
                        rs.getInt("soLuongTon"),
                        rs.getString("maNCC")
                );
                list.add(sp);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Thêm sản phẩm
    public boolean them(SanPham sp) {
        String sql = "INSERT INTO SanPham (maSP, tenSP, loai, giaBan, soLuongTon, maNCC) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sp.getMaSP());
            ps.setString(2, sp.getTenSP());
            ps.setString(3, sp.getLoai());
            ps.setDouble(4, sp.getGiaBan());
            ps.setInt(5, sp.getSoLuongTon());
            if (sp.getMaNCC() == null || sp.getMaNCC().isEmpty()) {
                ps.setNull(6, Types.VARCHAR);
            } else {
                ps.setString(6, sp.getMaNCC());
            }

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Sửa sản phẩm
    public boolean sua(SanPham sp) {
        String sql = "UPDATE SanPham SET tenSP = ?, loai = ?, giaBan = ?, soLuongTon = ?, maNCC = ? WHERE maSP = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, sp.getTenSP());
            ps.setString(2, sp.getLoai());
            ps.setDouble(3, sp.getGiaBan());
            ps.setInt(4, sp.getSoLuongTon());
            if (sp.getMaNCC() == null || sp.getMaNCC().isEmpty()) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, sp.getMaNCC());
            }
            ps.setString(6, sp.getMaSP());

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Xóa sản phẩm
    public boolean xoa(String maSP) {
        String sql = "DELETE FROM SanPham WHERE maSP = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maSP);
            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException icve) {
            // Sản phẩm đã tồn tại trong chi tiết đơn hàng → không xóa được
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Tìm kiếm theo mã / tên / loại
    public List<SanPham> timKiem(String keyword) {
        List<SanPham> list = new ArrayList<>();
        String sql = "SELECT maSP, tenSP, loai, giaBan, soLuongTon, maNCC FROM SanPham " +
                     "WHERE maSP LIKE ? OR tenSP LIKE ? OR loai LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String key = "%" + keyword + "%";
            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new SanPham(
                            rs.getString("maSP"),
                            rs.getString("tenSP"),
                            rs.getString("loai"),
                            rs.getDouble("giaBan"),
                            rs.getInt("soLuongTon"),
                            rs.getString("maNCC")
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Tìm theo mã
    public SanPham findById(String maSP) {
        String sql = "SELECT maSP, tenSP, loai, giaBan, soLuongTon, maNCC FROM SanPham WHERE maSP = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maSP);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new SanPham(
                            rs.getString("maSP"),
                            rs.getString("tenSP"),
                            rs.getString("loai"),
                            rs.getDouble("giaBan"),
                            rs.getInt("soLuongTon"),
                            rs.getString("maNCC")
                    );
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Cập nhật tồn kho sau khi bán
    public boolean capNhatTonKho(String maSP, int soLuongBan) {
        String sql = "UPDATE SanPham SET soLuongTon = soLuongTon - ? WHERE maSP = ? AND soLuongTon >= ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, soLuongBan);
            ps.setString(2, maSP);
            ps.setInt(3, soLuongBan);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // TẠO MÃ SP MỚI DẠNG SP001, SP002,...
    public String taoMaSPMoi() {
        String sql = "SELECT maSP FROM SanPham WHERE maSP LIKE 'SP%' ORDER BY maSP DESC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                String last = rs.getString(1);                 // ví dụ SP003
                String numberPart = last.replaceAll("\\D", ""); // "003"
                int num = Integer.parseInt(numberPart);
                return String.format("SP%03d", num + 1);       // SP004
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        // nếu chưa có sản phẩm nào
        return "SP001";
    }
}
