package view;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private String vaiTro;
    private BanHangPanel banHangPanel;   // giữ instance để reload

    public MainFrame(String vaiTro) {
        this.vaiTro = vaiTro;

        // Look & Feel
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            e.printStackTrace();
        }

        setTitle("HỆ THỐNG QUẢN LÝ GIÀY DÉP - " + vaiTro.toUpperCase());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // MENU BAR
        setJMenuBar(createMenuBar());

        // TAB
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 22));
        tabbedPane.setBackground(new Color(0, 74, 173));
        tabbedPane.setForeground(Color.WHITE);

        // Tạo panel 1 lần
        banHangPanel = new BanHangPanel();
        QuanLySanPhamPanel qlSP = new QuanLySanPhamPanel();
        QuanLyKhachHangPanel qlKH = new QuanLyKhachHangPanel();
        QuanLyNhaCungCapPanel qlNCC = new QuanLyNhaCungCapPanel();

        tabbedPane.addTab("  Bán hàng  ", banHangPanel);
        tabbedPane.addTab("  Quản lý sản phẩm  ", qlSP);
        tabbedPane.addTab("  Quản lý khách hàng  ", qlKH);
        tabbedPane.addTab("  Quản lý nhà cung cấp  ", qlNCC);

        if ("admin".equalsIgnoreCase(vaiTro)) {
            tabbedPane.addTab("  Thống kê  ", new ThongKePanel());
        }

        // Khi chọn lại tab Bán hàng → load lại danh sách sản phẩm từ DB
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedComponent() == banHangPanel) {
                banHangPanel.loadSanPham();
            }
        });

        add(tabbedPane);
        setLocationRelativeTo(null);
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();
        bar.setBackground(new Color(15, 23, 42));
        bar.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));

        JMenu heThong = new JMenu("Hệ thống");
        heThong.setForeground(Color.WHITE);
        heThong.setFont(new Font("Segoe UI", Font.PLAIN, 18));

        JMenuItem mDangXuat = new JMenuItem("Đăng xuất");
        mDangXuat.addActionListener(e -> {
            int opt = JOptionPane.showConfirmDialog(this,
                    "Bạn có chắc muốn đăng xuất?",
                    "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (opt == JOptionPane.YES_OPTION) {
                dispose();
                SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
            }
        });

        JMenuItem mThoat = new JMenuItem("Thoát chương trình");
        mThoat.addActionListener(e -> {
            int opt = JOptionPane.showConfirmDialog(this,
                    "Thoát khỏi chương trình?",
                    "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (opt == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        heThong.add(mDangXuat);
        heThong.addSeparator();
        heThong.add(mThoat);

        // label vai trò bên phải
        JLabel lblRole = new JLabel("  Vai trò: " + vaiTro + "  ");
        lblRole.setForeground(Color.WHITE);
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        bar.add(heThong);
        bar.add(Box.createHorizontalGlue());
        bar.add(lblRole);

        return bar;
    }
}
