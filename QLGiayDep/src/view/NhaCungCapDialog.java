package view;

import dao.NhaCungCapDAO;
import model.NhaCungCap;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class NhaCungCapDialog extends JDialog {

    private JLabel lblMaValue;
    private JTextField txtTen, txtSDT, txtDiaChi;
    private JButton btnLuu;

    private final NhaCungCap ncc;          // null = thêm, !=null = sửa
    private final NhaCungCapDAO nccDAO = new NhaCungCapDAO();

    public NhaCungCapDialog(Frame parent, NhaCungCap ncc) {
        super(parent, ncc == null ? "THÊM NHÀ CUNG CẤP" : "SỬA NHÀ CUNG CẤP", true);
        this.ncc = ncc;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        initUI();
        if (ncc != null) fillData();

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
                ncc == null ? "THÊM NHÀ CUNG CẤP MỚI" : "CẬP NHẬT NHÀ CUNG CẤP",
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

        lblMaValue = new JLabel(ncc == null ? "(sẽ tự tạo)" : ncc.getMaNCC());
        lblMaValue.setFont(txtFont);

        txtTen = new JTextField();
        txtTen.setFont(txtFont);
        txtTen.setPreferredSize(new Dimension(500, 45));

        txtSDT = new JTextField();
        txtSDT.setFont(txtFont);
        txtSDT.setPreferredSize(new Dimension(500, 45));

        txtDiaChi = new JTextField();
        txtDiaChi.setFont(txtFont);
        txtDiaChi.setPreferredSize(new Dimension(500, 45));

        int row = 0;
        addRowLabelValue(form, gbc, row++, "Mã NCC:", lblMaValue, lblFont);
        addRow(form, gbc, row++, "Tên nhà cung cấp:", txtTen, lblFont);
        addRow(form, gbc, row++, "Số điện thoại:", txtSDT, lblFont);
        addRow(form, gbc, row,   "Địa chỉ:", txtDiaChi, lblFont);

        content.add(form, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setBackground(Color.WHITE);

        btnLuu = new JButton(ncc == null ? "THÊM NHÀ CUNG CẤP" : "CẬP NHẬT");
        btnLuu.setFont(new Font("Segoe UI", Font.BOLD, 26));
        btnLuu.setBackground(new Color(34, 197, 94));
        btnLuu.setForeground(Color.WHITE);
        btnLuu.setPreferredSize(new Dimension(360, 70));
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
        panel.add(field, gbc);
    }

    private void addRowLabelValue(JPanel panel, GridBagConstraints gbc, int y,
                                  String label, JComponent comp, Font lblFont) {
        gbc.gridy = y;
        gbc.gridx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(lblFont);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        panel.add(comp, gbc);
    }

    private void fillData() {
        txtTen.setText(ncc.getTenNCC());
        txtSDT.setText(ncc.getSdt());
        txtDiaChi.setText(ncc.getDiaChi());
    }

    private void save() {
        String ten = txtTen.getText().trim();
        String sdt = txtSDT.getText().trim();
        String dc  = txtDiaChi.getText().trim();

        if (ten.isEmpty() || sdt.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập TÊN và SỐ ĐIỆN THOẠI!",
                    "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!sdt.matches("\\d{8,15}")) {
            JOptionPane.showMessageDialog(this,
                    "Số điện thoại chỉ chứa số và từ 8–15 ký tự!",
                    "SĐT không hợp lệ", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String maNCC;
        if (ncc == null) {
            maNCC = nccDAO.taoMaNCCMoi();
        } else {
            maNCC = ncc.getMaNCC();
        }

        NhaCungCap newNCC = new NhaCungCap(maNCC, ten, dc, sdt);
        boolean ok = (ncc == null) ? nccDAO.them(newNCC) : nccDAO.sua(newNCC);

        if (ok) {
            JOptionPane.showMessageDialog(this,
                    ncc == null ? "Thêm nhà cung cấp thành công!" : "Cập nhật thành công!",
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Không thể lưu nhà cung cấp! Kiểm tra lại dữ liệu hoặc kết nối CSDL.",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
