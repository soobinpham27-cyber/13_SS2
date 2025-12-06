package view;

import dao.TaiKhoanDAO;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private JTextField txtUser = new JTextField(20);
    private JPasswordField txtPass = new JPasswordField(20);

    public LoginFrame() {
        // Look & Feel
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            e.printStackTrace();
        }

        setTitle("ĐĂNG NHẬP HỆ THỐNG QUẢN LÝ GIÀY DÉP");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // FULL MÀN HÌNH
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(6, 1, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));
        panel.setBackground(new Color(30, 58, 138));

        JLabel title = new JLabel("QUẢN LÝ GIÀY DÉP", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 42)); // to hơn chút vì full màn hình
        title.setForeground(Color.WHITE);
        panel.add(title);

        JLabel sub = new JLabel("Đăng nhập để tiếp tục", SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        sub.setForeground(new Color(209, 213, 219));
        panel.add(sub);

        // USER
        txtUser.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        txtUser.setText("admin");
        panel.add(createRoundedField(txtUser, "Tài khoản"));

        // PASS
        txtPass.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        txtPass.setText("admin123");
        panel.add(createRoundedField(txtPass, "Mật khẩu"));

        // BUTTON
        JButton btnLogin = new JButton("ĐĂNG NHẬP");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 28));
        btnLogin.setBackground(new Color(16, 185, 129));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setPreferredSize(new Dimension(260, 70));
        btnLogin.addActionListener(e -> dangNhap());
        panel.add(btnLogin);

        // TEXT nhỏ dưới
        JLabel footer = new JLabel("Nhóm 13 - Hệ thống quản lý giày dép", SwingConstants.CENTER);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        footer.setForeground(new Color(156, 163, 175));
        panel.add(footer);

        add(panel, gbc);
        getContentPane().setBackground(new Color(30, 58, 138));
    }

    private JPanel createRoundedField(JTextField field, String hint) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(255, 255, 255, 0));

        JLabel lbl = new JLabel(hint);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        lbl.setForeground(new Color(209, 213, 219));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(new Color(255, 255, 255, 0));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.WHITE, 2),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));
        field.setForeground(Color.WHITE);
        field.setBackground(new Color(255, 255, 255, 40));
        field.setCaretColor(Color.WHITE);

        wrapper.add(field, BorderLayout.CENTER);

        p.add(lbl, BorderLayout.NORTH);
        p.add(wrapper, BorderLayout.CENTER);
        return p;
    }

    private void dangNhap() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đủ tài khoản và mật khẩu!",
                    "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String vaiTro = new TaiKhoanDAO().dangNhap(user, pass);
        if (vaiTro != null) {
            JOptionPane.showMessageDialog(this,
                    "Đăng nhập thành công!\nXin chào " + user,
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);

            dispose();
            SwingUtilities.invokeLater(() -> new MainFrame(vaiTro).setVisible(true));
        } else {
            JOptionPane.showMessageDialog(this,
                    "Sai tài khoản hoặc mật khẩu!",
                    "Đăng nhập thất bại", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
