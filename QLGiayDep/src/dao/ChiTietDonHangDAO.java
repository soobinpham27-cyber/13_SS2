package dao;

import model.ChiTietDonHang;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ChiTietDonHangDAO {

    // Lấy chi tiết theo mã đơn hàng
    public List<ChiTietDonHang> getByDonHang(String maDH) {
        List<ChiTietDonHang> list = new ArrayList<>();
        String sql = "SELECT MaDH, MaSP, SoLuong, DonGia, ThanhTien " +
                     "FROM ChiTietDonHang WHERE MaDH = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maDH);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String maDon = rs.getString("MaDH");
                    String maSP = rs.getString("MaSP");
                    int soLuong = rs.getInt("SoLuong");
                    double donGia = rs.getDouble("DonGia");
                    double thanhTien = rs.getDouble("ThanhTien");

                    ChiTietDonHang ct = new ChiTietDonHang(
                            maDon,
                            maSP,
                            soLuong,
                            donGia,
                            thanhTien
                    );
                    list.add(ct);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Thêm 1 dòng chi tiết (nếu muốn dùng lẻ)
    public boolean them(ChiTietDonHang ct) {
        String sql = "INSERT INTO ChiTietDonHang (MaDH, MaSP, SoLuong, DonGia, ThanhTien) " +
                     "VALUES (?,?,?,?,?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ct.getMaDH());
            ps.setString(2, ct.getMaSP());
            ps.setInt(3, ct.getSoLuong());
            ps.setDouble(4, ct.getDonGia());
            ps.setDouble(5, ct.getThanhTien());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Xóa chi tiết theo đơn hàng
    public boolean xoaTheoDonHang(String maDH) {
        String sql = "DELETE FROM ChiTietDonHang WHERE MaDH = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maDH);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
