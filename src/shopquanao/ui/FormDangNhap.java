package shopquanao.ui;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.*;
import java.awt.geom.Arc2D;
import javax.swing.*;
import shopquanao.dao.TaiKhoanDAO;
import shopquanao.model.TaiKhoan;

public class FormDangNhap extends javax.swing.JFrame {

    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
    private final char defaultEcho;

    public FormDangNhap() {
        initComponents();
        defaultEcho = txtMatKhau.getEchoChar();
        apDungStyle();
        getRootPane().setDefaultButton(btnDangNhap);
    }

    private void apDungStyle() {
        getContentPane().setBackground(new Color(0xF1F5F9));
        pnlCard.putClientProperty("FlatLaf.style", "arc: 18; background: #FFFFFF; border: 1,1,1,1,#E2E8F0,1,18");
        pnlLogo.putClientProperty("FlatLaf.style", "arc: 14; background: #2563EB");
        lblLogo.setIcon(new Icon() {
            @Override
            public int getIconWidth() {
                return 25;
            }

            @Override
            public int getIconHeight() {
                return 25;
            }

            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.translate(x, y);
                g2.drawRoundRect(3, 8, 19, 15, 4, 4);
                g2.draw(new Arc2D.Float(6, 2, 13, 12, 0, 180, Arc2D.OPEN));
                g2.dispose();
            }
        });

        txtTaiKhoan.putClientProperty("JTextField.placeholderText", "Nhập tên đăng nhập...");
        txtTaiKhoan.putClientProperty("FlatLaf.style", "arc: 12");
        txtMatKhau.putClientProperty("JTextField.placeholderText", "Nhập mật khẩu...");
        txtMatKhau.putClientProperty("FlatLaf.style", "arc: 12");

        lblThongBao.setVisible(false);
        lblThongBao.putClientProperty("FlatLaf.style", "arc: 10; background: #FEF2F2; border: 1,1,1,1,#FECACA,1,10");

        btnDangNhap.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDangNhap.putClientProperty("FlatLaf.style",
                "arc: 12; background: #2563EB; foreground: #FFFFFF; borderWidth: 0; "
                + "hoverBackground: #1D4ED8; pressedBackground: #1E40AF; "
                + "default.background: #2563EB; default.foreground: #FFFFFF; default.borderWidth: 0; "
                + "default.hoverBackground: #1D4ED8; default.pressedBackground: #1E40AF; default.boldFont: true");

        btnThoat.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnThoat.putClientProperty("FlatLaf.style",
                "arc: 12; background: #DC2626; foreground: #FFFFFF; borderWidth: 0; "
                + "hoverBackground: #B91C1C; pressedBackground: #991B1B");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated
    // Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlCard = new javax.swing.JPanel();
        pnlLogo = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        lblTitle = new javax.swing.JLabel();
        lblSub = new javax.swing.JLabel();
        lblTaiKhoan = new javax.swing.JLabel();
        txtTaiKhoan = new javax.swing.JTextField();
        lblMatKhau = new javax.swing.JLabel();
        txtMatKhau = new javax.swing.JPasswordField();
        chkHienMatKhau = new javax.swing.JCheckBox();
        lblThongBao = new javax.swing.JLabel();
        btnDangNhap = new javax.swing.JButton();
        btnThoat = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Đăng nhập - Quản lý Shop Quần Áo");
        setResizable(false);

        pnlCard.setBackground(new java.awt.Color(255, 255, 255));

        pnlLogo.setBackground(new java.awt.Color(37, 99, 235));
        pnlLogo.setPreferredSize(new java.awt.Dimension(52, 52));

        lblLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout pnlLogoLayout = new javax.swing.GroupLayout(pnlLogo);
        pnlLogo.setLayout(pnlLogoLayout);
        pnlLogoLayout.setHorizontalGroup(
                pnlLogoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(lblLogo, javax.swing.GroupLayout.DEFAULT_SIZE, 52, Short.MAX_VALUE));
        pnlLogoLayout.setVerticalGroup(
                pnlLogoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(lblLogo, javax.swing.GroupLayout.DEFAULT_SIZE, 52, Short.MAX_VALUE));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(15, 23, 42));
        lblTitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitle.setText("Đăng nhập hệ thống");

        lblSub.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSub.setForeground(new java.awt.Color(71, 85, 105));
        lblSub.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSub.setText("Hệ thống quản lý Shop Quần Áo");

        lblTaiKhoan.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTaiKhoan.setForeground(new java.awt.Color(51, 65, 85));
        lblTaiKhoan.setText("Tên đăng nhập");

        txtTaiKhoan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        lblMatKhau.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblMatKhau.setForeground(new java.awt.Color(51, 65, 85));
        lblMatKhau.setText("Mật khẩu");

        txtMatKhau.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        chkHienMatKhau.setBackground(new java.awt.Color(255, 255, 255));
        chkHienMatKhau.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        chkHienMatKhau.setForeground(new java.awt.Color(71, 85, 105));
        chkHienMatKhau.setText("Hiển thị mật khẩu");
        chkHienMatKhau.setFocusPainted(false);
        chkHienMatKhau.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkHienMatKhauActionPerformed(evt);
            }
        });

        lblThongBao.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblThongBao.setForeground(new java.awt.Color(220, 38, 38));
        lblThongBao.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        btnDangNhap.setBackground(new java.awt.Color(37, 99, 235));
        btnDangNhap.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnDangNhap.setForeground(new java.awt.Color(255, 255, 255));
        btnDangNhap.setText("Đăng nhập");
        btnDangNhap.setBorderPainted(false);
        btnDangNhap.setFocusPainted(false);
        btnDangNhap.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDangNhapActionPerformed(evt);
            }
        });

        btnThoat.setBackground(new java.awt.Color(220, 38, 38));
        btnThoat.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnThoat.setForeground(new java.awt.Color(255, 255, 255));
        btnThoat.setText("Thoát");
        btnThoat.setBorderPainted(false);
        btnThoat.setFocusPainted(false);
        btnThoat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThoatActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlCardLayout = new javax.swing.GroupLayout(pnlCard);
        pnlCard.setLayout(pnlCardLayout);
        pnlCardLayout.setHorizontalGroup(
                pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(pnlCardLayout.createSequentialGroup()
                                .addGap(28, 28, 28)
                                .addGroup(pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(pnlCardLayout.createSequentialGroup()
                                                .addGap(0, 0, Short.MAX_VALUE)
                                                .addComponent(pnlLogo, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(0, 0, Short.MAX_VALUE))
                                        .addComponent(lblTitle, javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(lblSub, javax.swing.GroupLayout.DEFAULT_SIZE, 334,
                                                Short.MAX_VALUE)
                                        .addComponent(lblTaiKhoan, javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(txtTaiKhoan)
                                        .addComponent(lblMatKhau, javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(txtMatKhau)
                                        .addComponent(chkHienMatKhau, javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(lblThongBao, javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(btnDangNhap, javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(btnThoat, javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGap(28, 28, 28)));
        pnlCardLayout.setVerticalGroup(
                pnlCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(pnlCardLayout.createSequentialGroup()
                                .addGap(28, 28, 28)
                                .addComponent(pnlLogo, javax.swing.GroupLayout.PREFERRED_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(14, 14, 14)
                                .addComponent(lblTitle)
                                .addGap(4, 4, 4)
                                .addComponent(lblSub)
                                .addGap(22, 22, 22)
                                .addComponent(lblTaiKhoan)
                                .addGap(6, 6, 6)
                                .addComponent(txtTaiKhoan, javax.swing.GroupLayout.PREFERRED_SIZE, 40,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(12, 12, 12)
                                .addComponent(lblMatKhau)
                                .addGap(6, 6, 6)
                                .addComponent(txtMatKhau, javax.swing.GroupLayout.PREFERRED_SIZE, 40,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(8, 8, 8)
                                .addComponent(chkHienMatKhau)
                                .addGap(10, 10, 10)
                                .addComponent(lblThongBao, javax.swing.GroupLayout.PREFERRED_SIZE, 34,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(btnDangNhap, javax.swing.GroupLayout.PREFERRED_SIZE, 42,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(8, 8, 8)
                                .addComponent(btnThoat, javax.swing.GroupLayout.PREFERRED_SIZE, 38,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(26, 26, 26)));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addGap(32, 32, 32)
                                .addComponent(pnlCard, javax.swing.GroupLayout.PREFERRED_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(32, 32, 32)));
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addGap(26, 26, 26)
                                .addComponent(pnlCard, javax.swing.GroupLayout.PREFERRED_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(26, 26, 26)));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void chkHienMatKhauActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_chkHienMatKhauActionPerformed
        txtMatKhau.setEchoChar(chkHienMatKhau.isSelected() ? (char) 0 : defaultEcho);
    }// GEN-LAST:event_chkHienMatKhauActionPerformed

    private void btnDangNhapActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_btnDangNhapActionPerformed
        String user = txtTaiKhoan.getText().trim();
        String pass = new String(txtMatKhau.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            lblThongBao.setText("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
            lblThongBao.setVisible(true);
            return;
        }

        TaiKhoan tk = taiKhoanDAO.dangNhap(user, pass);
        if (tk == null) {
            lblThongBao.setText("Sai tên đăng nhập hoặc mật khẩu!");
            lblThongBao.setVisible(true);
            txtMatKhau.setText("");
            txtMatKhau.requestFocus();
            return;
        }

        FormMain main = new FormMain();
        main.setTitle("Quản lý Shop Quần Áo - Xin chào " + tk.getHoTen());
        main.setVisible(true);
        dispose();
    }// GEN-LAST:event_btnDangNhapActionPerformed

    private void btnThoatActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_btnThoatActionPerformed
        System.exit(0);
    }// GEN-LAST:event_btnThoatActionPerformed

    public static void main(String[] args) {
        FlatLightLaf.setup();
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
        EventQueue.invokeLater(() -> new FormDangNhap().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDangNhap;
    private javax.swing.JButton btnThoat;
    private javax.swing.JCheckBox chkHienMatKhau;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblMatKhau;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTaiKhoan;
    private javax.swing.JLabel lblThongBao;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlCard;
    private javax.swing.JPanel pnlLogo;
    private javax.swing.JPasswordField txtMatKhau;
    private javax.swing.JTextField txtTaiKhoan;
    // End of variables declaration//GEN-END:variables
}
