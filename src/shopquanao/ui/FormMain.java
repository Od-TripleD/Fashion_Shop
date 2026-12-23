package shopquanao.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Arc2D;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

/**
 * Màn hình chính quản lý shop quần áo.
 * Khi thành viên nào push form xong, bỏ comment dòng new Form...().setVisible(true)
 * trong hàm mở form tương ứng ở cuối file và đổi cờ sanSang = true.
 * @author TripleD
 */
public class FormMain extends JFrame {

    private static final Logger logger = Logger.getLogger(FormMain.class.getName());

    private static final Color BG_CANVAS      = new Color(0xF1F5F9);
    private static final Color TEXT_PRIMARY   = new Color(0x0F172A);
    private static final Color TEXT_SECONDARY = new Color(0x475569);
    private static final Color TEXT_MUTED     = new Color(0x64748B);
    private static final Color PRIMARY        = new Color(0x2563EB);
    private static final Color SUCCESS        = new Color(0x15803D);
    private static final Color WARNING        = new Color(0xB45309);

    public FormMain() {
        setTitle("Quản lý Shop Quần Áo");
        setDefaultCloseOperation(EXIT_ON_CLOSE); // Chỉ FormMain được dùng EXIT_ON_CLOSE
        setSize(1280, 720);
        setMinimumSize(new Dimension(1060, 640));
        setLocationRelativeTo(null);

        setJMenuBar(taoMenuBar());
        setContentPane(taoNoiDungChinh());
    }

    // ===================== MENU BAR =====================
    private JMenuBar taoMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu mnuQuanLy = new JMenu("Quản lý");
        JMenuItem miLoai = new JMenuItem("Loại sản phẩm");
        JMenuItem miKhach = new JMenuItem("Khách hàng");
        JMenuItem miSanPham = new JMenuItem("Sản phẩm");
        JMenuItem miHoaDon = new JMenuItem("Hóa đơn");
        JMenuItem miChiTiet = new JMenuItem("Chi tiết hóa đơn");

        miLoai.addActionListener(e -> moFormLoaiSanPham());
        miKhach.addActionListener(e -> moFormKhachHang());
        miSanPham.addActionListener(e -> moFormSanPham());
        miHoaDon.addActionListener(e -> moFormHoaDon());
        miChiTiet.addActionListener(e -> moFormChiTietHoaDon());

        mnuQuanLy.add(miLoai);
        mnuQuanLy.add(miKhach);
        mnuQuanLy.add(miSanPham);
        mnuQuanLy.add(miHoaDon);
        mnuQuanLy.add(miChiTiet);

        JMenu mnuHeThong = new JMenu("Hệ thống");
        JMenuItem miThoat = new JMenuItem("Thoát");
        miThoat.addActionListener(e -> System.exit(0));
        mnuHeThong.add(miThoat);

        bar.add(mnuQuanLy);
        bar.add(mnuHeThong);
        return bar;
    }

    // ===================== GIAO DIỆN CHÍNH (2 + 3 CÂN ĐỐI) =====================
    private JPanel taoNoiDungChinh() {
        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBackground(BG_CANVAS);
        root.setBorder(new EmptyBorder(20, 24, 24, 24));

        // 1. Header
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.putClientProperty("FlatLaf.style",
                "arc: 22; background: #FFFFFF; border: 1,1,1,1,#E2E8F0,1,22");
        header.setBorder(new EmptyBorder(16, 22, 16, 22));

        JPanel logo = new JPanel(new GridBagLayout());
        logo.setOpaque(true);
        logo.setBackground(PRIMARY);
        logo.setPreferredSize(new Dimension(50, 50));
        logo.putClientProperty("FlatLaf.style", "arc: 14; background: #2563EB");
        logo.add(new JLabel(new NavIcon(NavIcon.Kind.SHOP, Color.WHITE, 24)));

        JLabel lblTitle = new JLabel("Hệ thống quản lý Shop Quần Áo");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(TEXT_PRIMARY);

        JLabel lblSub = new JLabel("Chọn chức năng bên dưới hoặc từ menu Quản lý để mở form");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(TEXT_SECONDARY);

        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.add(lblTitle);
        titleStack.add(Box.createVerticalStrut(3));
        titleStack.add(lblSub);

        JPanel headerLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        headerLeft.setOpaque(false);
        headerLeft.add(logo);
        headerLeft.add(titleStack);

        header.add(headerLeft, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        // 2. Body: 2 nhóm cân đối (không còn ô trống thừa)
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JLabel sec1 = taoTieuDeNhom("Nghiệp vụ bán hàng");
        JPanel rowBanHang = new JPanel(new GridLayout(1, 2, 16, 0));
        rowBanHang.setOpaque(false);
        rowBanHang.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowBanHang.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        rowBanHang.add(taoTheChucNang(
                "Chi tiết hóa đơn",
                "Thêm, sửa số lượng, xóa dòng hàng — tự đồng bộ tồn kho và tổng tiền qua Transaction.",
                NavIcon.Kind.LIST, true, true, this::moFormChiTietHoaDon));
        rowBanHang.add(taoTheChucNang(
                "Hóa đơn",
                "Lập hóa đơn mới, lọc theo trạng thái / khoảng ngày và xem doanh thu.",
                NavIcon.Kind.DOC, true, true, this::moFormHoaDon));

        JLabel sec2 = taoTieuDeNhom("Danh mục & Dữ liệu nền");
        JPanel rowDanhMuc = new JPanel(new GridLayout(1, 3, 16, 0));
        rowDanhMuc.setOpaque(false);
        rowDanhMuc.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowDanhMuc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));
        rowDanhMuc.add(taoTheChucNang(
                "Loại sản phẩm",
                "Quản lý nhóm áo, quần, váy đầm và phụ kiện.",
                NavIcon.Kind.TAG, true, false, this::moFormLoaiSanPham));
        rowDanhMuc.add(taoTheChucNang(
                "Khách hàng",
                "Quản lý họ tên, số điện thoại, email và địa chỉ.",
                NavIcon.Kind.USER, true, false, this::moFormKhachHang));
        rowDanhMuc.add(taoTheChucNang(
                "Sản phẩm",
                "Quản lý biến thể size, màu sắc, giá bán và tồn kho.",
                NavIcon.Kind.BOX, true, false, this::moFormSanPham));

        body.add(sec1);
        body.add(Box.createVerticalStrut(10));
        body.add(rowBanHang);
        body.add(Box.createVerticalStrut(22));
        body.add(sec2);
        body.add(Box.createVerticalStrut(10));
        body.add(rowDanhMuc);
        body.add(Box.createVerticalGlue());

        root.add(body, BorderLayout.CENTER);
        return root;
    }

    private JLabel taoTieuDeNhom(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(TEXT_MUTED);
        lbl.setBorder(new EmptyBorder(0, 4, 0, 0));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JPanel taoTheChucNang(String title, String desc, NavIcon.Kind iconKind,
                                  boolean sanSang, boolean noiBat, Runnable action) {
        String baseStyle = "arc: 22; background: #FFFFFF; border: 1,1,1,1,#E2E8F0,1,22";

        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setBorder(new EmptyBorder(22, 24, 20, 24));
        card.putClientProperty("FlatLaf.style", baseStyle);

        // Hàng trên: icon + badge trạng thái
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JPanel iconBox = new JPanel(new GridBagLayout());
        iconBox.setPreferredSize(new Dimension(46, 46));
        iconBox.putClientProperty("FlatLaf.style",
                sanSang ? "arc: 14; background: #EFF6FF" : "arc: 14; background: #F1F5F9");
        iconBox.add(new JLabel(new NavIcon(iconKind, sanSang ? PRIMARY : TEXT_SECONDARY, 21)));

        JLabel badge = new JLabel(sanSang ? "Sẵn sàng" : "Đang làm");
        badge.setHorizontalAlignment(SwingConstants.CENTER);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        if (sanSang) {
            badge.setForeground(SUCCESS);
            badge.putClientProperty("FlatLaf.style",
                    "arc: 999; background: #DCFCE7; foreground: #15803D; border: 4,10,4,10");
        } else {
            badge.setForeground(WARNING);
            badge.putClientProperty("FlatLaf.style",
                    "arc: 999; background: #FEF3C7; foreground: #B45309; border: 4,10,4,10");
        }

        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 10));
        badgeWrap.setOpaque(false);
        badgeWrap.add(badge);

        top.add(iconBox, BorderLayout.WEST);
        top.add(badgeWrap, BorderLayout.EAST);

        // Giữa: tiêu đề + mô tả
        JPanel mid = new JPanel();
        mid.setOpaque(false);
        mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, noiBat ? 18 : 16));
        lblTitle.setForeground(TEXT_PRIMARY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        int textWidth = noiBat ? 420 : 250;
        JLabel lblDesc = new JLabel("<html><body style='width:" + textWidth + "px'>" + desc + "</body></html>");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDesc.setForeground(TEXT_SECONDARY);
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        mid.add(lblTitle);
        mid.add(Box.createVerticalStrut(6));
        mid.add(lblDesc);

        // Dưới: nút mở (gán trực tiếp màu Swing + FlatLaf để không bị mất nền khi repaint/hover)
        JButton btnMo = new JButton(sanSang ? "Mở chức năng" : "Chưa hoàn thiện");
        btnMo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnMo.setFocusPainted(false);
        btnMo.setOpaque(true);
        btnMo.setContentAreaFilled(true);
        btnMo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnMo.setPreferredSize(new Dimension(0, 40));
        if (sanSang) {
            btnMo.setBackground(PRIMARY);
            btnMo.setForeground(Color.WHITE);
            btnMo.setBorderPainted(false);
            btnMo.putClientProperty("FlatLaf.style",
                    "arc: 14; background: #2563EB; foreground: #FFFFFF; borderWidth: 0; "
                  + "hoverBackground: #1D4ED8; pressedBackground: #1E40AF; focusedBackground: #2563EB");
        } else {
            btnMo.setBackground(new Color(0xF8FAFC));
            btnMo.setForeground(TEXT_SECONDARY);
            btnMo.setBorderPainted(true);
            btnMo.putClientProperty("FlatLaf.style",
                    "arc: 14; background: #F8FAFC; foreground: #475569; borderColor: #CBD5E1; "
                  + "hoverBackground: #F1F5F9; pressedBackground: #E2E8F0");
        }
        btnMo.addActionListener(e -> action.run());

        card.add(top, BorderLayout.NORTH);
        card.add(mid, BorderLayout.CENTER);
        card.add(btnMo, BorderLayout.SOUTH);

        MouseAdapter hoverAndClick = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }
        };
        card.addMouseListener(hoverAndClick);
        return card;
    }

    // ===================== HÀM MỞ 5 FORM (TỰ ẨN / HIỆN FORMMAIN) =====================
    private void moFormCon(JFrame child) {
        // Ép DISPOSE_ON_CLOSE để khi tắt form phụ sẽ quay lại FormMain thay vì thoát cả app
        child.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        child.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                setVisible(true);
                toFront();
                    }
        });
        setVisible(false);
        child.setVisible(true);
    }

    private void moFormLoaiSanPham() {
        try {
            moFormCon(new FormLoaiSanPham());
        } catch (Throwable ex) {
            setVisible(true);
            logger.log(Level.SEVERE, "Không mở được FormLoaiSanPham", ex);
            JOptionPane.showMessageDialog(this,
                    "Không mở được FormLoaiSanPham: " + ex.getMessage(),
                    "Lỗi mở form",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void moFormKhachHang() {
        try {
            moFormCon(new FormKhachHang());
        } catch (Throwable ex) {
            setVisible(true);
            logger.log(Level.SEVERE, "Không mở được FormKhachHang", ex);
            JOptionPane.showMessageDialog(this,
                    "Không mở được FormKhachHang: " + ex.getMessage(),
                    "Lỗi mở form",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void moFormSanPham() {
        try {
            moFormCon(new FormSanPham());
        } catch (Throwable ex) {
            setVisible(true);
            logger.log(Level.SEVERE, "Không mở được FormSanPham", ex);
            JOptionPane.showMessageDialog(this,
                    "Không mở được FormSanPham: " + ex.getMessage(),
                    "Lỗi mở form",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void moFormHoaDon() {
        try {
            moFormCon(new FormHoaDon());
        } catch (Throwable ex) {
            setVisible(true);
            logger.log(Level.SEVERE, "Không mở được FormHoaDon", ex);
            JOptionPane.showMessageDialog(this,
                    "Không mở được FormHoaDon: " + ex.getMessage(),
                    "Lỗi mở form",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void moFormChiTietHoaDon() {
        try {
            moFormCon(new FormChiTietHoaDon());
        } catch (Throwable ex) {
            setVisible(true);
            logger.log(Level.SEVERE, "Không mở được FormChiTietHoaDon", ex);
            JOptionPane.showMessageDialog(this,
                    "Không mở được FormChiTietHoaDon: " + ex.getMessage(),
                    "Lỗi mở form",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ===================== ICON VECTOR ĐƠN GIẢN =====================
    private static class NavIcon implements Icon {
        enum Kind { SHOP, TAG, USER, BOX, DOC, LIST }

        private final Kind kind;
        private final Color color;
        private final int size;

        NavIcon(Kind kind, Color color, int size) {
            this.kind = kind;
            this.color = color;
            this.size = size;
        }

        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(Math.max(1.6f, size / 11f),
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.translate(x, y);
            int s = size;

            switch (kind) {
                case SHOP -> {
                    g2.drawRoundRect(3, 8, s - 6, s - 10, 4, 4);
                    g2.draw(new Arc2D.Float(6, 2, s - 12, 12, 0, 180, Arc2D.OPEN));
                }
                case TAG -> {
                    g2.drawRoundRect(3, 3, s - 6, s - 6, 5, 5);
                    g2.fillOval(7, 7, 3, 3);
                }
                case USER -> {
                    g2.drawOval(s / 2 - 4, 3, 8, 8);
                    g2.draw(new Arc2D.Float(3, 12, s - 6, s - 8, 0, 180, Arc2D.OPEN));
                }
                case BOX -> {
                    g2.drawRoundRect(2, 5, s - 4, s - 7, 4, 4);
                    g2.drawLine(2, 9, s - 2, 9);
                    g2.drawLine(s / 2, 5, s / 2, s - 2);
                }
                case DOC -> {
                    g2.drawRoundRect(3, 2, s - 6, s - 4, 4, 4);
                    g2.drawLine(6, s / 3, s - 6, s / 3);
                    g2.drawLine(6, s / 2 + 1, s - 6, s / 2 + 1);
                    g2.drawLine(6, s - 6, s / 2 + 2, s - 6);
                }
                case LIST -> {
                    for (int i = 0; i < 3; i++) {
                        int yy = 5 + i * (s - 10) / 2;
                        g2.fillOval(2, yy - 1, 2, 2);
                        g2.drawLine(7, yy, s - 2, yy);
                    }
                }
            }
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        try {
            Class<?> laf = Class.forName("com.formdev.flatlaf.FlatLightLaf");
            laf.getMethod("setup").invoke(null);
            UIManager.put("Component.arc", 16);
            UIManager.put("Button.arc", 16);
            UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
        } catch (Exception ex) {
            logger.log(Level.INFO, "Chưa thêm FlatLaf JAR, dùng giao diện mặc định.");
        }

        java.awt.EventQueue.invokeLater(() -> new FormMain().setVisible(true));
    }
}