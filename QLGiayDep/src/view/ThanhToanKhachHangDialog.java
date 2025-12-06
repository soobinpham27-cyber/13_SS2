package view;

import dao.KhachHangDAO;
import model.KhachHang;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ThanhToanKhachHangDialog extends JDialog {

    private final KhachHangDAO khDAO = new KhachHangDAO();

    private JRadioButton rdoKhachLe;
    private JRadioButton rdoKhachCu;
    private JRadioButton rdoKhachMoi;

    private JTextField txtMaKH;
    private JTextField txtTenKH;
    private JTextField txtSDT;
    private JTextField txtDiaChi;

    private JLabel lblTongTien;

    private boolean confirmed = false;
    // null = khách lẻ
    private String maKHChon = null;

    public ThanhToanKhachHangDialog(Frame parent, double tongTien) {
        super(parent, "Thông tin khách hàng", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        initUI(tongTien);

        pack();
        setSize(820, 580);
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void initUI(double tongTien) {
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBorder(new EmptyBorder(20, 30, 20, 30));
        content.setBackground(Color.WHITE);
        setContentPane(content);

        // ===== TRÊN: TIÊU ĐỀ + TỔNG TIỀN =====
        JPanel north = new JPanel(new BorderLayout());
        north.setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("THÔNG TIN KHÁCH HÀNG KHI THANH TOÁN",
                SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(new Color(30, 64, 175));

        lblTongTien = new JLabel("TỔNG TIỀN: " + String.format("%,.0f ₫", tongTien),
                SwingConstants.CENTER);
        lblTongTien.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTongTien.setForeground(new Color(220, 53, 69));
        lblTongTien.setBorder(new EmptyBorder(10, 0, 0, 0));

        north.add(lblTitle, BorderLayout.NORTH);
        north.add(lblTongTien, BorderLayout.SOUTH);

        content.add(north, BorderLayout.NORTH);

        // ===== GIỮA: RADIO + FORM =====
        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setBackground(Color.WHITE);

        // --- Radio group ---
        JPanel modePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        modePanel.setBackground(Color.WHITE);

        rdoKhachLe  = new JRadioButton("Khách lẻ");
        rdoKhachCu  = new JRadioButton("Khách đã có (nhập mã KH)");
        rdoKhachMoi = new JRadioButton("Khách mới (tạo mới)");

        ButtonGroup group = new ButtonGroup();
        group.add(rdoKhachLe);
        group.add(rdoKhachCu);
        group.add(rdoKhachMoi);

        Font rFont = new Font("Segoe UI", Font.PLAIN, 18);
        rdoKhachLe.setFont(rFont);
        rdoKhachCu.setFont(rFont);
        rdoKhachMoi.setFont(rFont);

        rdoKhachLe.setBackground(Color.WHITE);
        rdoKhachCu.setBackground(Color.WHITE);
        rdoKhachMoi.setBackground(Color.WHITE);

        rdoKhachLe.setSelected(true);

        modePanel.add(rdoKhachLe);
        modePanel.add(rdoKhachCu);
        modePanel.add(rdoKhachMoi);

        center.add(modePanel, BorderLayout.NORTH);

        // --- Form ---
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(248, 250, 252));
        form.setBorder(new EmptyBorder(20, 40, 20, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        txtMaKH = new JTextField();
        txtTenKH = new JTextField();
        txtSDT = new JTextField();
        txtDiaChi = new JTextField();

        Font lblFont = new Font("Segoe UI", Font.PLAIN, 20);
        Font txtFont = new Font("Segoe UI", Font.PLAIN, 20);

        txtMaKH.setFont(txtFont);
        txtTenKH.setFont(txtFont);
        txtSDT.setFont(txtFont);
        txtDiaChi.setFont(txtFont);

        int row = 0;
        addRow(form, gbc, row++, "Mã khách hàng:", txtMaKH, lblFont);
        addRow(form, gbc, row++, "Tên khách hàng:", txtTenKH, lblFont);
        addRow(form, gbc, row++, "Số điện thoại:", txtSDT, lblFont);
        addRow(form, gbc, row,   "Địa chỉ:", txtDiaChi, lblFont);

        center.add(form, BorderLayout.CENTER);

        content.add(center, BorderLayout.CENTER);

        // Cập nhật enable/disable theo lựa chọn
        rdoKhachLe.addActionListener(e -> updateMode());
        rdoKhachCu.addActionListener(e -> updateMode());
        rdoKhachMoi.addActionListener(e -> updateMode());
        updateMode();

        // ===== DƯỚI: NÚT XÁC NHẬN / HỦY =====
        JPanel bottom = new JPanel();
        bottom.setBackground(Color.WHITE);

        JButton btnOK = new JButton("XÁC NHẬN");
        btnOK.setFont(new Font("Segoe UI", Font.BOLD, 24));
        btnOK.setBackground(new Color(34, 197, 94));
        btnOK.setForeground(Color.WHITE);
        btnOK.setPreferredSize(new Dimension(200, 60));
        btnOK.setFocusPainted(false);
        btnOK.addActionListener(e -> onConfirm());

        JButton btnCancel = new JButton("HỦY");
        btnCancel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        btnCancel.setBackground(new Color(107, 114, 128));
        btnCancel.setForeground(Color.WHITE);
        btnCancel.setPreferredSize(new Dimension(160, 60));
        btnCancel.setFocusPainted(false);
        btnCancel.addActionListener(e -> {
            confirmed = false;
            dispose();
        });

        bottom.add(btnOK);
        bottom.add(Box.createHorizontalStrut(20));
        bottom.add(btnCancel);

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
        field.setPreferredSize(new Dimension(420, 40));
        panel.add(field, gbc);
    }

    // Bật/tắt các ô theo loại khách
    private void updateMode() {
        if (rdoKhachLe.isSelected()) {
            // Khách lẻ: không lưu vào bảng KhachHang, nhưng cho phép nhập tên/SĐT nếu muốn
            txtMaKH.setText("");
            txtMaKH.setEnabled(false);

            txtTenKH.setEnabled(true);
            txtSDT.setEnabled(true);
            txtDiaChi.setEnabled(true);

        } else if (rdoKhachCu.isSelected()) {
            // Khách cũ: chỉ cho nhập mã KH, các ô còn lại khóa
            txtMaKH.setEnabled(true);
            txtTenKH.setText("");
            txtSDT.setText("");
            txtDiaChi.setText("");

            txtTenKH.setEnabled(false);
            txtSDT.setEnabled(false);
            txtDiaChi.setEnabled(false);

        } else {
            // Khách mới: mã tự tạo, cho nhập thông tin
            txtMaKH.setText("(tự tạo)");
            txtMaKH.setEnabled(false);

            txtTenKH.setEnabled(true);
            txtSDT.setEnabled(true);
            txtDiaChi.setEnabled(true);
        }
    }

    private void onConfirm() {
        if (rdoKhachLe.isSelected()) {
            // Khách lẻ: không gắn với bản ghi KhachHang nào
            maKHChon = null;
            confirmed = true;
            dispose();
            return;
        }

        if (rdoKhachCu.isSelected()) {
            String ma = txtMaKH.getText().trim();
            if (ma.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Vui lòng nhập MÃ KHÁCH HÀNG!",
                        "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
                return;
            }

            KhachHang kh = khDAO.findById(ma);
            if (kh == null) {
                JOptionPane.showMessageDialog(this,
                        "Không tìm thấy khách hàng với mã: " + ma,
                        "Không tồn tại", JOptionPane.ERROR_MESSAGE);
                return;
            }

            maKHChon = ma;
            confirmed = true;
            dispose();
            return;
        }

        if (rdoKhachMoi.isSelected()) {
            String ten = txtTenKH.getText().trim();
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

            String maMoi = khDAO.taoMaKHMoi();
            KhachHang kh = new KhachHang(maMoi, ten, dc, sdt);
            if (!khDAO.them(kh)) {
                JOptionPane.showMessageDialog(this,
                        "Không thể tạo khách hàng mới! Vui lòng thử lại.",
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            maKHChon = maMoi;
            confirmed = true;
            dispose();
        }
    }

    // Getter cho BanHangPanel
    public boolean isConfirmed() {
        return confirmed;
    }

    public String getMaKHChon() {
        return maKHChon;
    }
}
