package dao;

import model.DonHang;
import model.ChiTietDonHang;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DonHangDAO {

    /**
     * Thêm đơn hàng + danh sách chi tiết trong 1 transaction.
     * Phù hợp với CSDL:
     *  - MaDH: VARCHAR(10) (VD: DH001)
     *  - MaSP: VARCHAR(10) (VD: SP001)
     *  - MaKH: VARCHAR(10) hoặc NULL (khách lẻ)
     */
    public boolean themDonHang(DonHang dh, List<ChiTietDonHang> chiTietList) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }

            conn.setAutoCommit(false);

            // 1. Tạo mã đơn hàng nếu chưa có
            String maDH = dh.getMaDH();
            if (maDH == null || maDH.trim().isEmpty()) {
                maDH = taoMaDHMoi(conn);
                dh.setMaDH(maDH);
            }

            // 2. Thêm DonHang
            String sqlDH = "INSERT INTO DonHang (MaDH, NgayLap, MaKH, MaNV, TongTien, TrangThai) " +
                           "VALUES (?,?,?,?,?,?)";

            try (PreparedStatement psDH = conn.prepareStatement(sqlDH)) {
                Date ngayLap = dh.getNgayLap() != null ? dh.getNgayLap() : new Date();

                psDH.setString(1, maDH);
                psDH.setTimestamp(2, new Timestamp(ngayLap.getTime()));

                if (dh.getMaKH() != null && !dh.getMaKH().trim().isEmpty()) {
                    psDH.setString(3, dh.getMaKH());
                } else {
                    psDH.setNull(3, Types.VARCHAR);
                }

                if (dh.getMaNV() != null && !dh.getMaNV().trim().isEmpty()) {
                    psDH.setString(4, dh.getMaNV());
                } else {
                    psDH.setNull(4, Types.VARCHAR);
                }

                psDH.setDouble(5, dh.getTongTien());

                if (dh.getTrangThai() != null && !dh.getTrangThai().trim().isEmpty()) {
                    psDH.setString(6, dh.getTrangThai());
                } else {
                    psDH.setNull(6, Types.VARCHAR);
                }

                psDH.executeUpdate();
            }

            // 3. Thêm ChiTietDonHang
            if (chiTietList != null && !chiTietList.isEmpty()) {
                String sqlCT = "INSERT INTO ChiTietDonHang (MaDH, MaSP, SoLuong, DonGia, ThanhTien) " +
                               "VALUES (?,?,?,?,?)";

                try (PreparedStatement psCT = conn.prepareStatement(sqlCT)) {
                    for (ChiTietDonHang ct : chiTietList) {
                        psCT.setString(1, maDH);
                        psCT.setString(2, ct.getMaSP());
                        psCT.setInt(3, ct.getSoLuong());
                        psCT.setDouble(4, ct.getDonGia());
                        psCT.setDouble(5, ct.getThanhTien());
                        psCT.addBatch();
                    }
                    psCT.executeBatch();
                }
            }

            conn.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    if (!conn.isClosed()) {
                        conn.rollback();
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    if (!conn.isClosed()) {
                        conn.setAutoCommit(true);
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                } finally {
                    DatabaseConnection.closeQuietly(conn);
                }
            }
        }
    }

    // Lấy tất cả đơn hàng
    public List<DonHang> getAllDonHang() {
        List<DonHang> list = new ArrayList<>();
        String sql = "SELECT MaDH, NgayLap, MaKH, MaNV, TongTien, TrangThai " +
                     "FROM DonHang ORDER BY NgayLap DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                DonHang dh = new DonHang();
                dh.setMaDH(rs.getString("MaDH"));
                dh.setNgayLap(rs.getTimestamp("NgayLap"));
                dh.setMaKH(rs.getString("MaKH"));
                dh.setMaNV(rs.getString("MaNV"));
                dh.setTongTien(rs.getDouble("TongTien"));
                dh.setTrangThai(rs.getString("TrangThai"));
                list.add(dh);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Tìm đơn hàng theo mã
    public DonHang findById(String maDH) {
        String sql = "SELECT MaDH, NgayLap, MaKH, MaNV, TongTien, TrangThai " +
                     "FROM DonHang WHERE MaDH = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maDH);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    DonHang dh = new DonHang();
                    dh.setMaDH(rs.getString("MaDH"));
                    dh.setNgayLap(rs.getTimestamp("NgayLap"));
                    dh.setMaKH(rs.getString("MaKH"));
                    dh.setMaNV(rs.getString("MaNV"));
                    dh.setTongTien(rs.getDouble("TongTien"));
                    dh.setTrangThai(rs.getString("TrangThai"));
                    return dh;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Sinh mã đơn hàng mới dạng DH001, DH002,...
    private String taoMaDHMoi(Connection conn) throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTRING(MaDH, 3) AS UNSIGNED)) " +
                     "FROM DonHang WHERE MaDH LIKE 'DH%'";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int max = rs.getInt(1); // null => 0
                return String.format("DH%03d", max + 1);
            }
        }
        return "DH001";
    }
}
