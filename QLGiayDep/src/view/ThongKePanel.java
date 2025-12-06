package view;

import util.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DecimalFormat;

public class ThongKePanel extends JPanel {

    private JLabel lblDoanhThuHomNay, lblTongDon, lblSanPhamBanChay, lblKhachMoi;

    public ThongKePanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));

        // Tiêu đề
        JLabel title = new JLabel("THỐNG KÊ DOANH THU", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 70));
        title.setForeground(new Color(30, 58, 138));
        title.setBorder(BorderFactory.createEmptyBorder(40, 0, 30, 0));
        add(title, BorderLayout.NORTH);

        // Grid 2x2
        JPanel grid = new JPanel(new GridLayout(2, 2, 50, 50));
        grid.setBackground(new Color(245, 247, 250));
        grid.setBorder(BorderFactory.createEmptyBorder(50, 100, 100, 100));

        lblDoanhThuHomNay = createStatLabel("DOANH THU HÔM NAY", "0 ₫", new Color(34, 197, 94));
        lblTongDon = createStatLabel("TỔNG ĐƠN HÀNG", "0 đơn", new Color(59, 130, 246));
        lblSanPhamBanChay = createStatLabel("SẢN PHẨM BÁN CHẠY", "Chưa có", new Color(245, 158, 11));
        lblKhachMoi = createStatLabel("KHÁCH HÀNG MỚI", "0 khách", new Color(220, 53, 69));

        grid.add(lblDoanhThuHomNay);
        grid.add(lblTongDon);
        grid.add(lblSanPhamBanChay);
        grid.add(lblKhachMoi);

        add(grid, BorderLayout.CENTER);

        // Load dữ liệu lần đầu
        loadThongKe();

        // Cập nhật tự động mỗi 30 giây
        Timer timer = new Timer(30000, e -> loadThongKe());
        timer.start();
    }

    // Tạo một panel chứa title + value, trả về JLabel để add vào grid
    private JLabel createStatLabel(String titleText, String valueText, Color color) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(color, 10, true));
        panel.setPreferredSize(new Dimension(400, 220));

        JLabel lblTitle = new JLabel(titleText, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 34));
        lblTitle.setForeground(color);

        JLabel lblValue = new JLabel(valueText, SwingConstants.CENTER);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 62));
        lblValue.setForeground(color);

        panel.add(lblTitle, BorderLayout.NORTH);
        panel.add(lblValue, BorderLayout.CENTER);

        // Trả về một JLabel chứa panel để có thể add trực tiếp vào GridLayout
        JLabel wrapper = new JLabel();
        wrapper.setLayout(new BorderLayout());
        wrapper.add(panel, BorderLayout.CENTER);
        return wrapper;
    }

    private void loadThongKe() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sqlDoanhThu = "SELECT COALESCE(SUM(TongTien), 0) FROM DonHang WHERE DATE(NgayLap) = CURDATE()";
            String sqlDonHang = "SELECT COUNT(*) FROM DonHang WHERE DATE(NgayLap) = CURDATE()";
            String sqlBestSeller = """
                SELECT sp.tenSP 
                FROM ChiTietDonHang ct 
                JOIN SanPham sp ON ct.MaSP = sp.maSP 
                JOIN DonHang dh ON ct.MaDH = dh.MaDH 
                WHERE DATE(dh.NgayLap) = CURDATE() 
                GROUP BY sp.maSP 
                ORDER BY SUM(ct.SoLuong) DESC 
                LIMIT 1
                """;
            String sqlKhachMoi = "SELECT COUNT(DISTINCT MaKH) FROM DonHang WHERE DATE(NgayLap) = CURDATE() AND MaKH NOT LIKE 'KH000'";

            PreparedStatement ps1 = conn.prepareStatement(sqlDoanhThu);
            PreparedStatement ps2 = conn.prepareStatement(sqlDonHang);
            PreparedStatement ps3 = conn.prepareStatement(sqlBestSeller);
            PreparedStatement ps4 = conn.prepareStatement(sqlKhachMoi);

            ResultSet rs1 = ps1.executeQuery();
            double doanhThu = rs1.next() ? rs1.getDouble(1) : 0;

            ResultSet rs2 = ps2.executeQuery();
            int soDon = rs2.next() ? rs2.getInt(1) : 0;

            ResultSet rs3 = ps3.executeQuery();
            String spBanChay = rs3.next() ? rs3.getString(1) : "Chưa có";

            ResultSet rs4 = ps4.executeQuery();
            int khMoi = rs4.next() ? rs4.getInt(1) : 0;

            DecimalFormat df = new DecimalFormat("###,###,###");

            // Cập nhật giao diện
            SwingUtilities.invokeLater(() -> {
                ((JLabel)((JPanel)lblDoanhThuHomNay.getComponent(0)).getComponent(1)).setText(df.format(doanhThu) + " ₫");
                ((JLabel)((JPanel)lblTongDon.getComponent(0)).getComponent(1)).setText(soDon + " đơn");
                ((JLabel)((JPanel)lblSanPhamBanChay.getComponent(0)).getComponent(1)).setText(spBanChay);
                ((JLabel)((JPanel)lblKhachMoi.getComponent(0)).getComponent(1)).setText(khMoi + " khách");
            });

            ps1.close(); ps2.close(); ps3.close(); ps4.close();

        } catch (Exception e) {
            e.printStackTrace();
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(this, "Lỗi tải thống kê: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            });
        }
    }
}
