 
package view; 

import dao.DonHangDAO; 
import dao.SanPhamDAO; 
import model.ChiTietDonHang; 
import model.DonHang; 
import model.SanPham; 

import javax.swing.*; 
import javax.swing.table.DefaultTableCellRenderer; 
import javax.swing.table.DefaultTableModel; 
import java.awt.*; 
import java.util.ArrayList; 
import java.util.Date; 
import java.util.List; 

public class BanHangPanel extends JPanel { 
    private JTable tblSP; 
    private JTable tblGioHang; 
    private DefaultTableModel modelSP; 
    private DefaultTableModel modelGioHang; 
    private JLabel lblTongTien; 
    private JTextField txtSoLuong; 

    private final SanPhamDAO sanPhamDAO = new SanPhamDAO(); 
    private final DonHangDAO donHangDAO = new DonHangDAO(); 

    public BanHangPanel() { 
        setLayout(new BorderLayout()); 
        setBackground(new Color(245, 247, 250)); 

        // ===== TIÊU ĐỀ ===== 
        JLabel title = new JLabel("BÁN HÀNG", SwingConstants.CENTER); 
        title.setFont(new Font("Segoe UI", Font.BOLD, 56)); 
        title.setForeground(new Color(0, 74, 173)); 
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0)); 
        add(title, BorderLayout.NORTH); 

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT); 
        split.setDividerLocation(700); 
        split.setResizeWeight(0.5); 

        // ===================== BÊN TRÁI: DANH SÁCH SẢN PHẨM ===================== 
        String[] colSP = {"Mã SP", "Tên sản phẩm", "Giá bán", "Tồn kho"}; 
        modelSP = new DefaultTableModel(colSP, 0) { 
            @Override 
            public boolean isCellEditable(int row, int column) { return false; } 
            @Override 
            public Class<?> getColumnClass(int columnIndex) { 
                switch (columnIndex) { 
                    case 2: return Double.class; // Giá bán số thô 
                    case 3: return Integer.class; // Tồn kho số thô 
                    default: return String.class; 
                } 
            } 
        }; 
        tblSP = new JTable(modelSP); 
        tblSP.setFont(new Font("Segoe UI", Font.PLAIN, 22)); 
        tblSP.setRowHeight(50); 
        tblSP.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 24)); 
        tblSP.getTableHeader().setBackground(new Color(0, 74, 173)); 
        tblSP.getTableHeader().setForeground(Color.WHITE); 

        // Renderer hiển thị tiền tệ cho cột "Giá bán" 
        tblSP.getColumnModel().getColumn(2).setCellRenderer(new CurrencyRenderer()); 

        JPanel leftPanel = new JPanel(new BorderLayout()); 
        leftPanel.add(new JScrollPane(tblSP), BorderLayout.CENTER); 

        // Panel thêm vào giỏ 
        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT)); 
        addPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); 
        JLabel lblSL = new JLabel("Số lượng:"); 
        lblSL.setFont(new Font("Segoe UI", Font.PLAIN, 22)); 
        addPanel.add(lblSL); 
        txtSoLuong = new JTextField("1", 6); 
        txtSoLuong.setFont(new Font("Segoe UI", Font.PLAIN, 22)); 
        addPanel.add(txtSoLuong); 
        JButton btnThemVaoGio = new JButton("THÊM VÀO GIỎ"); 
        btnThemVaoGio.setFont(new Font("Segoe UI", Font.BOLD, 22)); 
        btnThemVaoGio.setBackground(new Color(40, 167, 69)); 
        btnThemVaoGio.setForeground(Color.WHITE); 
        btnThemVaoGio.setFocusPainted(false); 
        btnThemVaoGio.addActionListener(e -> themVaoGioHang()); 
        addPanel.add(btnThemVaoGio); 
        leftPanel.add(addPanel, BorderLayout.SOUTH); 
        split.setLeftComponent(leftPanel); 

        // ===================== BÊN PHẢI: GIỎ HÀNG ===================== 
        String[] colGio = {"Mã SP", "Tên SP", "Số lượng", "Đơn giá", "Thành tiền"}; 
        modelGioHang = new DefaultTableModel(colGio, 0) { 
            @Override 
            public boolean isCellEditable(int row, int column) { return false; } 
            @Override 
            public Class<?> getColumnClass(int columnIndex) { 
                switch (columnIndex) { 
                    case 2: return Integer.class; // Số lượng 
                    case 3: return Double.class;  // Đơn giá 
                    case 4: return Double.class;  // Thành tiền 
                    default: return String.class; 
                } 
            } 
        }; 
        tblGioHang = new JTable(modelGioHang); 
        tblGioHang.setFont(new Font("Segoe UI", Font.PLAIN, 22)); 
        tblGioHang.setRowHeight(50); 
        tblGioHang.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 24)); 
        tblGioHang.getTableHeader().setBackground(new Color(0, 74, 173)); 
        tblGioHang.getTableHeader().setForeground(Color.WHITE); 

        // Renderer tiền tệ cho giỏ hàng: đơn giá & thành tiền 
        tblGioHang.getColumnModel().getColumn(3).setCellRenderer(new CurrencyRenderer()); 
        tblGioHang.getColumnModel().getColumn(4).setCellRenderer(new CurrencyRenderer()); 

        // Cho phép nhấn phím Delete để xóa khỏi giỏ 
        tblGioHang.getInputMap(JComponent.WHEN_FOCUSED) 
                .put(KeyStroke.getKeyStroke("DELETE"), "xoaKhoiGio"); 
        tblGioHang.getActionMap().put("xoaKhoiGio", new AbstractAction() { 
            @Override 
            public void actionPerformed(java.awt.event.ActionEvent e) { 
                xoaKhoiGioHang(); 
            } 
        }); 

        JPanel rightPanel = new JPanel(new BorderLayout()); 
        rightPanel.add(new JScrollPane(tblGioHang), BorderLayout.CENTER); 

        // Tổng tiền + nút thanh toán + nút xóa khỏi giỏ 
        JPanel bottomRight = new JPanel(new BorderLayout()); 
        bottomRight.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15)); 
        lblTongTien = new JLabel("TỔNG TIỀN: 0 ₫"); 
        lblTongTien.setFont(new Font("Segoe UI", Font.BOLD, 32)); 
        lblTongTien.setForeground(new Color(220, 53, 69)); 
        bottomRight.add(lblTongTien, BorderLayout.WEST); 

        // Panel chứa các nút bên phải 
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0)); 
        buttonPanel.setOpaque(false); 
        JButton btnXoaKhoiGio = new JButton("XÓA KHỎI GIỎ"); 
        btnXoaKhoiGio.setFont(new Font("Segoe UI", Font.BOLD, 22)); 
        btnXoaKhoiGio.setBackground(new Color(107, 114, 128)); 
        btnXoaKhoiGio.setForeground(Color.WHITE); 
        btnXoaKhoiGio.setFocusPainted(false); 
        btnXoaKhoiGio.setPreferredSize(new Dimension(220, 60)); 
        btnXoaKhoiGio.addActionListener(e -> xoaKhoiGioHang()); 
        JButton btnThanhToan = new JButton("THANH TOÁN"); 
        btnThanhToan.setFont(new Font("Segoe UI", Font.BOLD, 28)); 
        btnThanhToan.setBackground(new Color(220, 53, 69)); 
        btnThanhToan.setForeground(Color.WHITE); 
        btnThanhToan.setFocusPainted(false); 
        btnThanhToan.setPreferredSize(new Dimension(240, 70)); 
        btnThanhToan.addActionListener(e -> thanhToan()); 
        buttonPanel.add(btnXoaKhoiGio); 
        buttonPanel.add(btnThanhToan); 
        bottomRight.add(buttonPanel, BorderLayout.EAST); 
        rightPanel.add(bottomRight, BorderLayout.SOUTH); 

        split.setRightComponent(rightPanel); 
        add(split, BorderLayout.CENTER); 

        // Load dữ liệu sản phẩm lần đầu 
        loadSanPham(); 
    } 

    // ===================== RENDERER TIỀN TỆ ===================== 
    private static class CurrencyRenderer extends DefaultTableCellRenderer { 
        @Override 
        protected void setValue(Object value) { 
            if (value instanceof Number) { 
                setHorizontalAlignment(SwingConstants.RIGHT); 
                setText(String.format("%,.0f ₫", ((Number) value).doubleValue())); 
            } else { 
                super.setValue(value); 
            } 
        } 
    } 

    // Cho phép MainFrame gọi lại để refresh khi quay lại tab Bán hàng 
    public void loadSanPham() { 
        modelSP.setRowCount(0); 
        List<SanPham> list = sanPhamDAO.getAll(); 
        for (SanPham sp : list) { 
            if (sp.getSoLuongTon() > 0) { 
                modelSP.addRow(new Object[]{ 
                        sp.getMaSP(), 
                        sp.getTenSP(), 
                        sp.getGiaBan(),       // số thô 
                        sp.getSoLuongTon()    // số thô 
                }); 
            } 
        } 
    } 

    // ===================== THÊM VÀO GIỎ ===================== 
    private void themVaoGioHang() { 
        int row = tblSP.getSelectedRow(); 
        if (row == -1) { 
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm!", "Thông báo", JOptionPane.WARNING_MESSAGE); 
            return; 
        } 
        String maSP = modelSP.getValueAt(row, 0).toString(); 
        String tenSP = modelSP.getValueAt(row, 1).toString(); 
        double giaBan = ((Number) modelSP.getValueAt(row, 2)).doubleValue(); 
        int tonKho = ((Number) modelSP.getValueAt(row, 3)).intValue(); 

        int soLuong; 
        try { 
            soLuong = Integer.parseInt(txtSoLuong.getText().trim()); 
            if (soLuong <= 0) throw new NumberFormatException(); 
        } catch (NumberFormatException ex) { 
            JOptionPane.showMessageDialog(this, "Số lượng không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE); 
            return; 
        } 
        if (soLuong > tonKho) { 
            JOptionPane.showMessageDialog(this, "Không đủ hàng trong kho!\nTồn kho: " + tonKho, "Lỗi", JOptionPane.ERROR_MESSAGE); 
            return; 
        } 

        // Kiểm tra đã có trong giỏ chưa 
        for (int i = 0; i < modelGioHang.getRowCount(); i++) { 
            if (modelGioHang.getValueAt(i, 0).toString().equals(maSP)) { 
                int slHienTai = ((Number) modelGioHang.getValueAt(i, 2)).intValue(); 
                int slMoi = slHienTai + soLuong; 
                if (slMoi > tonKho) { 
                    JOptionPane.showMessageDialog(this, "Tồn kho không đủ!", "Lỗi", JOptionPane.ERROR_MESSAGE); 
                    return; 
                } 
                modelGioHang.setValueAt(slMoi, i, 2); 
                double thanhTienMoi = slMoi * giaBan; 
                modelGioHang.setValueAt(thanhTienMoi, i, 4); // lưu số thô 
                capNhatTongTien(); 
                return; 
            } 
        } 

        // Thêm mới 
        double thanhTien = soLuong * giaBan; 
        modelGioHang.addRow(new Object[]{ 
                maSP, 
                tenSP, 
                soLuong,           // số thô 
                giaBan,            // số thô 
                thanhTien          // số thô 
        }); 
        capNhatTongTien(); 
    } 

    // ===================== XÓA KHỎI GIỎ ===================== 
    private void xoaKhoiGioHang() { 
        int row = tblGioHang.getSelectedRow(); 
        if (row == -1) { 
            JOptionPane.showMessageDialog(this, 
                    "Vui lòng chọn sản phẩm trong giỏ cần xóa!", 
                    "Thông báo", JOptionPane.WARNING_MESSAGE); 
            return; 
        } 
        String tenSP = modelGioHang.getValueAt(row, 1).toString(); 
        int confirm = JOptionPane.showConfirmDialog(this, 
                "Bạn có chắc muốn xóa khỏi giỏ:\n" + tenSP + "?", 
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE); 
        if (confirm == JOptionPane.YES_OPTION) { 
            modelGioHang.removeRow(row); 
            capNhatTongTien(); // cập nhật lại tổng tiền sau khi xóa 
        } 
    } 

    private void capNhatTongTien() { 
        double tong = 0; 
        for (int i = 0; i < modelGioHang.getRowCount(); i++) { 
            Object ttObj = modelGioHang.getValueAt(i, 4); 
            if (ttObj instanceof Number) { 
                tong += ((Number) ttObj).doubleValue(); 
            } 
        } 
        lblTongTien.setText("TỔNG TIỀN: " + String.format("%,.0f ₫", tong)); 
    } 

    // ===================== THANH TOÁN ===================== 
    private void thanhToan() { 
        // 1. Giỏ hàng trống? 
        if (modelGioHang.getRowCount() == 0) { 
            JOptionPane.showMessageDialog(this, 
                    "Giỏ hàng đang trống!", 
                    "Thông báo", JOptionPane.WARNING_MESSAGE); 
            return; 
        } 

        // 2. Gom dữ liệu từ giỏ hàng 
        List<ChiTietDonHang> chiTietList = new ArrayList<>(); 
        double tongTien = 0; 
        for (int i = 0; i < modelGioHang.getRowCount(); i++) { 
            String maSP = modelGioHang.getValueAt(i, 0).toString(); 
            int soLuong = ((Number) modelGioHang.getValueAt(i, 2)).intValue(); 
            double donGia = ((Number) modelGioHang.getValueAt(i, 3)).doubleValue(); 
            double thanhTien = ((Number) modelGioHang.getValueAt(i, 4)).doubleValue(); 
            chiTietList.add(new ChiTietDonHang(null, maSP, soLuong, donGia, thanhTien)); 
            tongTien += thanhTien; 
        } 

        // 3. Mở dialog chọn/nhập thông tin khách hàng 
        ThanhToanKhachHangDialog dlg = 
                new ThanhToanKhachHangDialog( 
                        (Frame) SwingUtilities.getWindowAncestor(this), 
                        tongTien 
                ); 
        dlg.setVisible(true); 
        if (!dlg.isConfirmed()) { 
            // Người dùng bấm Hủy 
            return; 
        } 
        String maKH = dlg.getMaKHChon(); // có thể null (khách lẻ) 

        // 4. Tạo đơn hàng 
        DonHang dh = new DonHang(); 
        dh.setNgayLap(new Date()); 
        dh.setMaKH(maKH); // null = khách lẻ 
        dh.setMaNV(null); // nếu sau này có đăng nhập nhân viên thì set thêm 
        dh.setTongTien(tongTien); 
        dh.setTrangThai("Hoàn tất"); 

        // 5. Lưu đơn hàng + chi tiết 
        boolean success = donHangDAO.themDonHang(dh, chiTietList); 
        if (success) { 
            // Cập nhật tồn kho 
            for (ChiTietDonHang ct : chiTietList) { 
                sanPhamDAO.capNhatTonKho(ct.getMaSP(), ct.getSoLuong()); 
            } 
            JOptionPane.showMessageDialog(this, 
                    "Thanh toán thành công!\nTổng tiền: " + String.format("%,.0f ₫", tongTien), 
                    "Thành công", JOptionPane.INFORMATION_MESSAGE); 
            // Xóa giỏ + refresh 
            modelGioHang.setRowCount(0); 
            capNhatTongTien(); 
            loadSanPham(); 
        } else { 
            JOptionPane.showMessageDialog(this, 
                    "Thanh toán thất bại! Vui lòng thử lại.", 
                    "Lỗi", JOptionPane.ERROR_MESSAGE); 
        } 
    } 
}
