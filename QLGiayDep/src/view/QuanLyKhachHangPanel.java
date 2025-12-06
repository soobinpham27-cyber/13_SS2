package view;

import dao.KhachHangDAO;
import model.KhachHang;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class QuanLyKhachHangPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private final KhachHangDAO khDAO = new KhachHangDAO();

    public QuanLyKhachHangPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));

        // ===== TIÊU ĐỀ + TÌM KIẾM =====
        JPanel north = new JPanel(new BorderLayout());
        north.setBackground(new Color(245, 247, 250));
        north.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("QUẢN LÝ KHÁCH HÀNG", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 60));
        title.setForeground(new Color(0, 74, 173));
        north.add(title, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        searchPanel.setBackground(new Color(245, 247, 250));
        JLabel lblSearch = new JLabel("Tìm theo tên hoặc SĐT:");
        lblSearch.setFont(new Font("Segoe UI", Font.PLAIN, 28));

        txtSearch = new JTextField(30);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 26));
        txtSearch.setPreferredSize(new Dimension(450, 55));
        txtSearch.addActionListener(e -> timKiem());

        JButton btnSearch = new JButton("TÌM");
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 28));
        btnSearch.setBackground(new Color(59, 130, 246));
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setPreferredSize(new Dimension(130, 55));
        btnSearch.addActionListener(e -> timKiem());

        searchPanel.add(lblSearch);
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);

        north.add(searchPanel, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        // ===== BẢNG =====
        String[] cols = {"Mã KH", "Tên khách hàng", "Số điện thoại", "Địa chỉ"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        table.setRowHeight(60);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 28));
        table.getTableHeader().setBackground(new Color(0, 74, 173));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(191, 219, 254));

        add(new JScrollPane(table), BorderLayout.CENTER);

        // ===== NÚT CHỨC NĂNG =====
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(new Color(245, 247, 250));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(25, 60, 35, 60));

        JButton btnAdd = createButton("THÊM MỚI", new Color(34, 197, 94));
        JButton btnEdit = createButton("SỬA", new Color(251, 146, 60));
        JButton btnDelete = createButton("XÓA", new Color(239, 68, 68));
        JButton btnRefresh = createButton("LÀM MỚI", new Color(107, 114, 128));

        btnAdd.addActionListener(e -> themKhachHang());
        btnEdit.addActionListener(e -> suaKhachHang());
        btnDelete.addActionListener(e -> xoaKhachHang());
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadData();
        });

        btnPanel.add(btnAdd);
        btnPanel.add(Box.createHorizontalStrut(40));
        btnPanel.add(btnEdit);
        btnPanel.add(Box.createHorizontalStrut(40));
        btnPanel.add(btnDelete);
        btnPanel.add(Box.createHorizontalStrut(40));
        btnPanel.add(btnRefresh);

        add(btnPanel, BorderLayout.SOUTH);

        loadData();
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 30));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(260, 80));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ===== DATA =====
    private void loadData() {
        model.setRowCount(0);
        List<KhachHang> list = khDAO.getAll();
        for (KhachHang kh : list) {
            model.addRow(new Object[]{
                    kh.getMaKH(),
                    kh.getTenKH(),
                    kh.getSdt(),
                    kh.getDiaChi()
            });
        }
    }

    private void timKiem() {
        String key = txtSearch.getText().trim();
        model.setRowCount(0);
        List<KhachHang> list = key.isEmpty() ? khDAO.getAll() : khDAO.timKiem(key);
        for (KhachHang kh : list) {
            model.addRow(new Object[]{
                    kh.getMaKH(),
                    kh.getTenKH(),
                    kh.getSdt(),
                    kh.getDiaChi()
            });
        }
    }

    // ===== CRUD =====
    private void themKhachHang() {
        KhachHangDialog dialog =
                new KhachHangDialog((Frame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        loadData();
    }

    private void suaKhachHang() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng chọn khách hàng cần sửa!",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String maKH = (String) model.getValueAt(row, 0);
        KhachHang kh = khDAO.findById(maKH);
        if (kh != null) {
            KhachHangDialog dialog =
                    new KhachHangDialog((Frame) SwingUtilities.getWindowAncestor(this), kh);
            dialog.setVisible(true);
            loadData();
        }
    }

    private void xoaKhachHang() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng chọn khách hàng cần xóa!",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String maKH = (String) model.getValueAt(row, 0);
        String ten = (String) model.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Xóa khách hàng: " + ten + " (" + maKH + ")?\n" +
                        "Lưu ý: Có thể đã liên kết với đơn hàng.",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (khDAO.xoa(maKH)) {
                JOptionPane.showMessageDialog(this, "Xóa thành công!");
                loadData();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Không thể xóa khách hàng đã có đơn hàng!",
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
