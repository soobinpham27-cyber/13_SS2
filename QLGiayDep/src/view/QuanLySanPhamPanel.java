package view;

import dao.NhaCungCapDAO;
import dao.SanPhamDAO;
import model.NhaCungCap;
import model.SanPham;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class QuanLySanPhamPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private SanPhamDAO sanPhamDAO = new SanPhamDAO();
    private NhaCungCapDAO nhaCungCapDAO = new NhaCungCapDAO();

    public QuanLySanPhamPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));

        // ===== TIÊU ĐỀ + TÌM KIẾM =====
        JPanel north = new JPanel(new BorderLayout());
        north.setBackground(new Color(245, 247, 250));
        north.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("QUẢN LÝ SẢN PHẨM", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 60));
        title.setForeground(new Color(0, 74, 173));
        north.add(title, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        searchPanel.setBackground(new Color(245, 247, 250));
        JLabel lblSearch = new JLabel("Tìm kiếm:");
        lblSearch.setFont(new Font("Segoe UI", Font.PLAIN, 30));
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

        // ===== BẢNG SẢN PHẨM =====
        String[] cols = {"Mã SP", "Tên sản phẩm", "Loại", "Giá bán", "Tồn kho", "Nhà cung cấp"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        table.setRowHeight(60);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 28));
        table.getTableHeader().setBackground(new Color(0, 74, 173));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(147, 197, 253));

        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        // ===== NÚT CHỨC NĂNG =====
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(new Color(245, 247, 250));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(25, 60, 35, 60));

        JButton btnAdd = createButton("THÊM MỚI", new Color(34, 197, 94));
        JButton btnEdit = createButton("SỬA", new Color(251, 146, 60));
        JButton btnDelete = createButton("XÓA", new Color(239, 68, 68));
        JButton btnRefresh = createButton("LÀM MỚI", new Color(107, 114, 128));

        btnAdd.addActionListener(e -> themSanPham());
        btnEdit.addActionListener(e -> suaSanPham());
        btnDelete.addActionListener(e -> xoaSanPham());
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

    private void loadData() {
        model.setRowCount(0);
        List<SanPham> list = sanPhamDAO.getAll();
        for (SanPham sp : list) {
            String tenNCC = "";
            if (sp.getMaNCC() != null && !sp.getMaNCC().isEmpty()) {
                NhaCungCap ncc = nhaCungCapDAO.findById(sp.getMaNCC());
                if (ncc != null) tenNCC = ncc.getTenNCC();
            }
            model.addRow(new Object[]{
                    sp.getMaSP(),
                    sp.getTenSP(),
                    sp.getLoai(),
                    String.format("%,.0f ₫", sp.getGiaBan()),
                    sp.getSoLuongTon(),
                    tenNCC.isEmpty() ? "—" : tenNCC
            });
        }
    }

    private void timKiem() {
        String key = txtSearch.getText().trim();
        model.setRowCount(0);
        List<SanPham> list = key.isEmpty() ? sanPhamDAO.getAll() : sanPhamDAO.timKiem(key);
        for (SanPham sp : list) {
            String tenNCC = "";
            if (sp.getMaNCC() != null && !sp.getMaNCC().isEmpty()) {
                NhaCungCap ncc = nhaCungCapDAO.findById(sp.getMaNCC());
                if (ncc != null) tenNCC = ncc.getTenNCC();
            }
            model.addRow(new Object[]{
                    sp.getMaSP(),
                    sp.getTenSP(),
                    sp.getLoai(),
                    String.format("%,.0f ₫", sp.getGiaBan()),
                    sp.getSoLuongTon(),
                    tenNCC.isEmpty() ? "—" : tenNCC
            });
        }
    }

    // === NÚT ===
    private void themSanPham() {
        SanPhamDialog dialog =
                new SanPhamDialog((Frame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        loadData();
    }

    private void suaSanPham() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần sửa!",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String maSP = (String) model.getValueAt(row, 0);
        SanPham sp = sanPhamDAO.findById(maSP);
        if (sp != null) {
            SanPhamDialog dialog =
                    new SanPhamDialog((Frame) SwingUtilities.getWindowAncestor(this), sp);
            dialog.setVisible(true);
            loadData();
        }
    }

    private void xoaSanPham() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String maSP = (String) model.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa sản phẩm:\n" + model.getValueAt(row, 1) + " (" + maSP + ")",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            if (sanPhamDAO.xoa(maSP)) {
                JOptionPane.showMessageDialog(this, "Xóa sản phẩm thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                loadData();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Không thể xóa!\nSản phẩm này đã có trong đơn hàng.",
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
