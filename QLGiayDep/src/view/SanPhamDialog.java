package view;

import dao.NhaCungCapDAO;
import dao.SanPhamDAO;
import model.NhaCungCap;
import model.SanPham;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class SanPhamDialog extends JDialog {

    private JTextField txtTenSP;
    private JTextField txtLoai;
    private JTextField txtGia;
    private JTextField txtSoLuong;
    private JComboBox<SupplierItem> cboNCC;   // combobox chọn nhà cung cấp
    private JButton btnLuu;

    private final SanPham sanPham;        // null = thêm, != null = sửa
    private final SanPhamDAO spDAO = new SanPhamDAO();
    private final NhaCungCapDAO nccDAO = new NhaCungCapDAO();

    public SanPhamDialog(Frame parent, SanPham sp) {
        super(parent, sp == null ? "THÊM SẢN PHẨM MỚI" : "SỬA SẢN PHẨM", true);
        this.sanPham = sp;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        initUI();
        if (sanPham != null) fillData();

        pack();                            // canh theo preferred size
        setSize(900, 600);                 // form hơi cao hơn một chút
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void initUI() {
        JPanel content = new JPanel(new BorderLayout(0, 25));
        content.setBorder(new EmptyBorder(25, 50, 25, 50));
        content.setBackground(Color.WHITE);
        setContentPane(content);

        // ===== TITLE =====
        JLabel lblTitle = new JLabel(
                sanPham == null ? "THÊM SẢN PHẨM MỚI" : "SỬA SẢN PHẨM",
                SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblTitle.setForeground(new Color(30, 64, 175));
        content.add(lblTitle, BorderLayout.NORTH);

        // ===== FORM =====
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        Font lblFont = new Font("Segoe UI", Font.BOLD, 24);
        Font txtFont = new Font("Segoe UI", Font.PLAIN, 24);

        txtTenSP = createTextField(txtFont);
        txtLoai = createTextField(txtFont);
        txtGia = createTextField(txtFont);
        txtSoLuong = createTextField(txtFont);

        // Combobox nhà cung cấp
        cboNCC = new JComboBox<>();
        cboNCC.setFont(txtFont);
        cboNCC.setPreferredSize(new Dimension(500, 45));
        loadNhaCungCap();   // nạp danh sách NCC

        int row = 0;
        addRowComp(form, gbc, row++, "Tên sản phẩm:", txtTenSP, lblFont);
        addRowComp(form, gbc, row++, "Loại:", txtLoai, lblFont);
        addRowComp(form, gbc, row++, "Giá bán (VNĐ):", txtGia, lblFont);
        addRowComp(form, gbc, row++, "Số lượng tồn:", txtSoLuong, lblFont);
        addRowComp(form, gbc, row,   "Nhà cung cấp:", cboNCC, lblFont);

        content.add(form, BorderLayout.CENTER);

        // ===== BUTTON =====
        JPanel bottom = new JPanel();
        bottom.setBackground(Color.WHITE);

        btnLuu = new JButton(sanPham == null ? "THÊM SẢN PHẨM" : "CẬP NHẬT");
        btnLuu.setFont(new Font("Segoe UI", Font.BOLD, 26));
        btnLuu.setBackground(new Color(34, 197, 94));
        btnLuu.setForeground(Color.WHITE);
        btnLuu.setFocusPainted(false);
        btnLuu.setPreferredSize(new Dimension(320, 70));
        btnLuu.addActionListener(e -> save());

        bottom.add(btnLuu);
        content.add(bottom, BorderLayout.SOUTH);
    }

    private JTextField createTextField(Font font) {
        JTextField tf = new JTextField();
        tf.setFont(font);
        tf.setPreferredSize(new Dimension(500, 45));
        return tf;
    }

    private void addRowComp(JPanel panel, GridBagConstraints gbc, int y,
                            String label, JComponent comp, Font lblFont) {
        gbc.gridy = y;
        gbc.gridx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(lblFont);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        panel.add(comp, gbc);
    }

    // Nạp danh sách nhà cung cấp vào combobox
    private void loadNhaCungCap() {
        cboNCC.removeAllItems();

        // item đầu: không chọn NCC
        cboNCC.addItem(new SupplierItem(null, "— Không chọn nhà cung cấp —"));

        List<NhaCungCap> list = nccDAO.getAll();
        for (NhaCungCap ncc : list) {
            String text = ncc.getMaNCC() + " - " + ncc.getTenNCC();
            cboNCC.addItem(new SupplierItem(ncc.getMaNCC(), text));
        }
    }

    private void fillData() {
        txtTenSP.setText(sanPham.getTenSP());
        txtLoai.setText(sanPham.getLoai());
        txtGia.setText(String.valueOf((long) sanPham.getGiaBan()));
        txtSoLuong.setText(String.valueOf(sanPham.getSoLuongTon()));

        // chọn lại NCC trong combobox nếu có
        String maNCC = sanPham.getMaNCC();
        if (maNCC != null && !maNCC.isEmpty()) {
            for (int i = 0; i < cboNCC.getItemCount(); i++) {
                SupplierItem it = cboNCC.getItemAt(i);
                if (maNCC.equals(it.maNCC)) {
                    cboNCC.setSelectedIndex(i);
                    break;
                }
            }
        } else {
            cboNCC.setSelectedIndex(0); // không chọn NCC
        }
    }

    private void save() {
        String ten = txtTenSP.getText().trim();
        String loai = txtLoai.getText().trim();
        String giaStr = txtGia.getText().trim();
        String soLuongStr = txtSoLuong.getText().trim();

        if (ten.isEmpty() || giaStr.isEmpty() || soLuongStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập TÊN, GIÁ và SỐ LƯỢNG!",
                    "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double gia;
        int soLuong;
        try {
            gia = Double.parseDouble(giaStr.replace(",", ""));
            soLuong = Integer.parseInt(soLuongStr);
            if (gia < 0 || soLuong < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Giá và số lượng phải là số hợp lệ, không âm!",
                    "Sai dữ liệu", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Lấy mã SP
        String maSP;
        if (sanPham == null) {
            maSP = spDAO.taoMaSPMoi();      // auto SP001, SP002...
        } else {
            maSP = sanPham.getMaSP();
        }

        // Lấy mã NCC từ combobox (có thể null nếu không chọn)
        SupplierItem selected = (SupplierItem) cboNCC.getSelectedItem();
        String maNCC = (selected != null) ? selected.maNCC : null;

        SanPham sp = new SanPham(maSP, ten, loai, gia, soLuong, maNCC);
        boolean ok = (sanPham == null) ? spDAO.them(sp) : spDAO.sua(sp);

        if (ok) {
            JOptionPane.showMessageDialog(this,
                    sanPham == null ? "Thêm sản phẩm thành công!" : "Cập nhật sản phẩm thành công!",
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Không thể lưu sản phẩm! Kiểm tra lại dữ liệu hoặc kết nối CSDL.",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Lớp nhỏ để hiển thị trong combobox (giữ mã + text hiển thị)
    private static class SupplierItem {
        private final String maNCC;
        private final String text;

        SupplierItem(String maNCC, String text) {
            this.maNCC = maNCC;
            this.text = text;
        }

        @Override
        public String toString() {
            return text;
        }
    }
}
