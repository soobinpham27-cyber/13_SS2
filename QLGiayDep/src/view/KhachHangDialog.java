package view;

import dao.KhachHangDAO;
import model.KhachHang;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class KhachHangDialog extends JDialog {

    private JLabel lblMaKHValue;
    private JTextField txtTenKH, txtSDT, txtDiaChi;
    private JButton btnLuu;

    private final KhachHang khachHang;        // null = thêm, !=null = sửa
    private final KhachHangDAO khDAO = new KhachHangDAO();

    public KhachHangDialog(Frame parent, KhachHang kh) {
        super(parent, kh == null ? "THÊM KHÁCH HÀNG" : "SỬA KHÁCH HÀNG", true);
        this.khachHang = kh;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        initUI();
        if (khachHang != null) fillData();

        pack();
        setSize(900, 550);
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void initUI() {
        JPanel content = new JPanel(new BorderLayout(0, 25));
        content.setBorder(new EmptyBorder(25, 50, 25, 50));
        content.setBackground(Color.WHITE);
        setContentPane(content);

        JLabel lblTitle = new JLabel(
                khachHang == null ? "THÊM KHÁCH HÀNG MỚI" : "CẬP NHẬT KHÁCH HÀNG",
                SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblTitle.setForeground(new Color(30, 64, 175));
        content.add(lblTitle, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        Font lblFont = new Font("Segoe UI", Font.BOLD, 24);
        Font txtFont = new Font("Segoe UI", Font.PLAIN, 24);

        // Mã KH (hiển thị readonly)
        lblMaKHValue = new JLabel(khachHang == null ? "(sẽ tự tạo)" : khachHang.getMaKH());
        lblMaKHValue.setFont(txtFont);

        txtTenKH = new JTextField();
        txtTenKH.setFont(txtFont);

        txtSDT = new JTextField();
        txtSDT.setFont(txtFont);

        txtDiaChi = new JTextField();
        txtDiaChi.setFont(txtFont);

        int row = 0;
        addRowLabelValue(form, gbc, row++, "Mã khách hàng:", lblMaKHValue, lblFont);
        addRow(form, gbc, row++, "Tên khách hàng:", txtTenKH, lblFont);
        addRow(form, gbc, row++, "Số điện thoại:", txtSDT, lblFont);
        addRow(form, gbc, row,   "Địa chỉ:", txtDiaChi, lblFont);

        content.add(form, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setBackground(Color.WHITE);

        btnLuu = new JButton(khachHang == null ? "THÊM KHÁCH HÀNG" : "CẬP NHẬT");
        btnLuu.setFont(new Font("Segoe UI", Font.BOLD, 26));
        btnLuu.setBackground(new Color(34, 197, 94));
        btnLuu.setForeground(Color.WHITE);
        btnLuu.setPreferredSize(new Dimension(340, 70));
        btnLuu.setFocusPainted(false);
        btnLuu.addActionListener(e -> save());

        bottom.add(btnLuu);
        content.add(bottom, BorderLayout.SOUTH);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int y,
                        String label, JTextField field, Font lblFont) {
        gbc.gridy = y;
        gbc.gridx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(lblFont);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        field.setPreferredSize(new Dimension(500, 45));
        panel.add(field, gbc);
    }

    private void addRowLabelValue(JPanel panel, GridBagConstraints gbc, int y,
                                  String label, JComponent valueComp, Font lblFont) {
        gbc.gridy = y;
        gbc.gridx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(lblFont);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        panel.add(valueComp, gbc);
    }

    private void fillData() {
        txtTenKH.setText(khachHang.getTenKH());
        txtSDT.setText(khachHang.getSdt());
        txtDiaChi.setText(khachHang.getDiaChi());
    }

    private void save() {
        String ten = txtTenKH.getText().trim();
        String sdt = txtSDT.getText().trim();
        String dc = txtDiaChi.getText().trim();

        if (ten.isEmpty() || sdt.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập TÊN và SỐ ĐIỆN THOẠI!",
                    "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // kiểm tra SĐT là số
        if (!sdt.matches("\\d{8,15}")) {
            JOptionPane.showMessageDialog(this,
                    "Số điện thoại chỉ chứa số và từ 8–15 ký tự!",
                    "SĐT không hợp lệ", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String maKH;
        if (khachHang == null) {
            maKH = khDAO.taoMaKHMoi();
        } else {
            maKH = khachHang.getMaKH();
        }

        KhachHang kh = new KhachHang(maKH, ten, dc, sdt);
        boolean ok = khachHang == null ? khDAO.them(kh) : khDAO.sua(kh);

        if (ok) {
            JOptionPane.showMessageDialog(this,
                    khachHang == null ? "Thêm khách hàng thành công!" : "Cập nhật thành công!",
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Không thể lưu khách hàng! Kiểm tra lại dữ liệu hoặc kết nối CSDL.",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
