package dao;

import model.KhachHang;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KhachHangDAO {

    // Lấy toàn bộ khách hàng
    public List<KhachHang> getAll() {
        List<KhachHang> list = new ArrayList<>();
        String sql = "SELECT maKH, tenKH, diaChi, sdt FROM KhachHang";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                KhachHang kh = new KhachHang(
                        rs.getString("maKH"),
                        rs.getString("tenKH"),
                        rs.getString("diaChi"),
                        rs.getString("sdt")
                );
                list.add(kh);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Thêm khách hàng
    public boolean them(KhachHang kh) {
        String sql = "INSERT INTO KhachHang (maKH, tenKH, diaChi, sdt) VALUES (?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kh.getMaKH());
            ps.setString(2, kh.getTenKH());
            ps.setString(3, kh.getDiaChi());
            ps.setString(4, kh.getSdt());

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Sửa khách hàng
    public boolean sua(KhachHang kh) {
        String sql = "UPDATE KhachHang SET tenKH = ?, diaChi = ?, sdt = ? WHERE maKH = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kh.getTenKH());
            ps.setString(2, kh.getDiaChi());
            ps.setString(3, kh.getSdt());
            ps.setString(4, kh.getMaKH());

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Xóa khách hàng
    public boolean xoa(String maKH) {
        String sql = "DELETE FROM KhachHang WHERE maKH = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maKH);
            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException icve) {
            // KH đã có đơn hàng → không xóa được
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Tìm kiếm theo mã / tên / SĐT
    public List<KhachHang> timKiem(String keyword) {
        List<KhachHang> list = new ArrayList<>();
        String sql = "SELECT maKH, tenKH, diaChi, sdt FROM KhachHang " +
                "WHERE maKH LIKE ? OR tenKH LIKE ? OR sdt LIKE ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String key = "%" + keyword + "%";
            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new KhachHang(
                            rs.getString("maKH"),
                            rs.getString("tenKH"),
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

    // Tìm theo mã
    public KhachHang findById(String maKH) {
        String sql = "SELECT maKH, tenKH, diaChi, sdt FROM KhachHang WHERE maKH = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maKH);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new KhachHang(
                            rs.getString("maKH"),
                            rs.getString("tenKH"),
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

    // Tạo mã khách hàng mới: KH001, KH002, ...
    public String taoMaKHMoi() {
        String sql = "SELECT maKH FROM KhachHang WHERE maKH LIKE 'KH%' ORDER BY maKH DESC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                String last = rs.getString(1);        // KH005
                String numStr = last.replaceAll("\\D", "");
                int num = Integer.parseInt(numStr);
                return String.format("KH%03d", num + 1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "KH001";
    }
}
