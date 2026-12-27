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

public class FormMain extends JFrame {

    private static final Logger logger = Logger.getLogger(FormMain.class.getName());

    private static final Color BG_CANVAS = new Color(0xF1F5F9);
    private static final Color TEXT_PRIMARY = new Color(0x0F172A);
    private static final Color TEXT_SECTION = new Color(0x334155);
    private static final Color TEXT_SECONDARY = new Color(0x475569);
    private static final Color PRIMARY = new Color(0x2563EB);
    private static final Color PRIMARY_HOVER = new Color(0x1D4ED8);
    private static final Color SUCCESS = new Color(0x15803D);
    private static final Color WARNING = new Color(0xB45309);

    public FormMain() {
        setTitle("Quản lý Shop Quần Áo");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 700);
        setMinimumSize(new Dimension(1020, 680));
        setLocationRelativeTo(null);

        setJMenuBar(taoMenuBar());
        setContentPane(taoNoiDungChinh());
    }

    private JMenuBar taoMenuBar() {
        JMenuBar bar = new JMenuBar();
        bar.setBorder(new EmptyBorder(2, 6, 2, 6));

        JMenu mnuQuanLy = new JMenu("Quản lý");
        JMenuItem miLoai = new JMenuItem("Loại sản phẩm");
        JMenuItem miKhach = new JMenuItem("Khách hàng");
        JMenuItem miSanPham = new JMenuItem("Sản phẩm");
        JMenuItem miHoaDon = new JMenuItem("Hóa đơn");
        JMenuItem miChiTiet = new JMenuItem("Chi tiết hóa đơn");

        miLoai.addActionListener(e -> moAnToan(FormLoaiSanPham.class));
        miKhach.addActionListener(e -> moAnToan(FormKhachHang.class));
        miSanPham.addActionListener(e -> moAnToan(FormSanPham.class));
        miHoaDon.addActionListener(e -> moAnToan(FormHoaDon.class));
        miChiTiet.addActionListener(e -> moAnToan(FormChiTietHoaDon.class));

        mnuQuanLy.add(miLoai);
        mnuQuanLy.add(miKhach);
        mnuQuanLy.add(miSanPham);
        mnuQuanLy.addSeparator();
        mnuQuanLy.add(miHoaDon);
        mnuQuanLy.add(miChiTiet);

        JMenu mnuHeThong = new JMenu("Hệ thống");
        JMenuItem miDangXuat = new JMenuItem("Đăng xuất");
        JMenuItem miThoat = new JMenuItem("Thoát");

        miDangXuat.addActionListener(e -> {
            int chon = JOptionPane.showConfirmDialog(
                    this,
                    "Bạn có chắc chắn muốn đăng xuất?",
                    "Xác nhận đăng xuất",
                    JOptionPane.YES_NO_OPTION);
            if (chon == JOptionPane.YES_OPTION) {
                new FormDangNhap().setVisible(true);
                dispose();
            }
        });
        miThoat.addActionListener(e -> System.exit(0));

        mnuHeThong.add(miDangXuat);
        mnuHeThong.addSeparator();
        mnuHeThong.add(miThoat);

        bar.add(mnuQuanLy);
        bar.add(mnuHeThong);
        return bar;
    }

    private JPanel taoNoiDungChinh() {
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(BG_CANVAS);
        root.setBorder(new EmptyBorder(18, 28, 22, 28));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.putClientProperty("FlatLaf.style",
                "arc: 18; background: #FFFFFF; border: 1,1,1,1,#E2E8F0,1,18");

        JPanel headerInner = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        headerInner.setOpaque(false);
        headerInner.setBorder(new EmptyBorder(16, 22, 16, 22));

        JPanel logo = new JPanel(new GridBagLayout());
        logo.setPreferredSize(new Dimension(50, 50));
        logo.putClientProperty("FlatLaf.style", "arc: 14; background: #2563EB");
        logo.add(new JLabel(new NavIcon(NavIcon.Kind.SHOP, Color.WHITE, 24)));

        JLabel lblTitle = new JLabel("Hệ thống quản lý Shop Quần Áo");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 21));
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

        headerInner.add(logo);
        headerInner.add(titleStack);
        header.add(headerInner, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        // Body
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JPanel rowBanHang = new JPanel(new GridLayout(1, 2, 18, 0));
        rowBanHang.setOpaque(false);
        rowBanHang.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowBanHang.setPreferredSize(new Dimension(0, 200));
        rowBanHang.setMaximumSize(new Dimension(Integer.MAX_VALUE, 225));
        rowBanHang.add(taoTheChucNang(
                "Chi tiết hóa đơn",
                "Thêm, sửa số lượng, xóa dòng hàng — tự đồng bộ tồn kho và tổng tiền qua Transaction.",
                NavIcon.Kind.LIST, true, true, () -> moAnToan(FormChiTietHoaDon.class)));
        rowBanHang.add(taoTheChucNang(
                "Hóa đơn",
                "Lập hóa đơn mới, lọc theo trạng thái / khoảng ngày và xem doanh thu.",
                NavIcon.Kind.DOC, true, true, () -> moAnToan(FormHoaDon.class)));

        JPanel rowDanhMuc = new JPanel(new GridLayout(1, 3, 18, 0));
        rowDanhMuc.setOpaque(false);
        rowDanhMuc.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowDanhMuc.setPreferredSize(new Dimension(0, 195));
        rowDanhMuc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        rowDanhMuc.add(taoTheChucNang(
                "Loại sản phẩm",
                "Quản lý nhóm áo, quần, váy đầm và phụ kiện.",
                NavIcon.Kind.TAG, true, false, () -> moAnToan(FormLoaiSanPham.class)));
        rowDanhMuc.add(taoTheChucNang(
                "Khách hàng",
                "Quản lý họ tên, số điện thoại, email và địa chỉ.",
                NavIcon.Kind.USER, true, false, () -> moAnToan(FormKhachHang.class)));
        rowDanhMuc.add(taoTheChucNang(
                "Sản phẩm",
                "Quản lý biến thể size, màu sắc, giá bán và tồn kho.",
                NavIcon.Kind.BOX, true, false, () -> moAnToan(FormSanPham.class)));

        body.add(taoTieuDeNhom("Nghiệp vụ bán hàng"));
        body.add(Box.createVerticalStrut(10));
        body.add(rowBanHang);
        body.add(Box.createVerticalStrut(20));
        body.add(taoTieuDeNhom("Danh mục & Dữ liệu nền"));
        body.add(Box.createVerticalStrut(10));
        body.add(rowDanhMuc);
        body.add(Box.createVerticalGlue());

        root.add(body, BorderLayout.CENTER);
        return root;
    }

    private JLabel taoTieuDeNhom(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(TEXT_SECTION);
        lbl.setBorder(new EmptyBorder(0, 4, 0, 0));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JPanel taoTheChucNang(String title, String desc, NavIcon.Kind iconKind,
            boolean sanSang, boolean noiBat, Runnable action) {
        String baseStyle = "arc: 18; background: #FFFFFF; border: 1,1,1,1,#E2E8F0,1,18";
        String hoverStyle = "arc: 18; background: #FFFFFF; border: 1,1,1,1,#93C5FD,1,18";

        JPanel card = new JPanel(new BorderLayout());
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.putClientProperty("FlatLaf.style", baseStyle);

        JPanel inner = new JPanel(new BorderLayout(0, 10));
        inner.setOpaque(false);
        inner.setBorder(new EmptyBorder(18, 22, 18, 22));
        card.add(inner, BorderLayout.CENTER);

        // Hàng trên: icon + badge "Sẵn sàng"
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JPanel iconBox = new JPanel(new GridBagLayout());
        iconBox.setPreferredSize(new Dimension(46, 46));
        iconBox.putClientProperty("FlatLaf.style",
                sanSang ? "arc: 12; background: #EFF6FF" : "arc: 12; background: #F1F5F9");
        iconBox.add(new JLabel(new NavIcon(iconKind, sanSang ? PRIMARY : TEXT_SECONDARY, 21)));

        JLabel badge = new JLabel(sanSang ? "Sẵn sàng" : "Đang làm");
        badge.setHorizontalAlignment(SwingConstants.CENTER);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setForeground(sanSang ? SUCCESS : WARNING);
        badge.putClientProperty("FlatLaf.style", sanSang
                ? "arc: 999; background: #DCFCE7; foreground: #15803D; border: 4,10,4,10"
                : "arc: 999; background: #FEF3C7; foreground: #B45309; border: 4,10,4,10");

        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        badgeWrap.setOpaque(false);
        badgeWrap.add(badge);

        top.add(iconBox, BorderLayout.WEST);
        top.add(badgeWrap, BorderLayout.EAST);

        // Giữa: tiêu đề + mô tả (dùng JLabel HTML để không bị ẩn chữ)
        JPanel mid = new JPanel(new BorderLayout(0, 5));
        mid.setOpaque(false);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, noiBat ? 18 : 16));
        lblTitle.setForeground(TEXT_PRIMARY);

        JLabel lblDesc = new JLabel("<html>" + desc + "</html>");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDesc.setForeground(TEXT_SECONDARY);
        lblDesc.setVerticalAlignment(SwingConstants.TOP);

        mid.add(lblTitle, BorderLayout.NORTH);
        mid.add(lblDesc, BorderLayout.CENTER);

        // Dưới: nút mở chức năng
        JButton btnMo = new JButton(sanSang ? "Mở chức năng" : "Chưa hoàn thiện");
        btnMo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnMo.setFocusPainted(false);
        btnMo.setOpaque(true);
        btnMo.setContentAreaFilled(true);
        btnMo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnMo.setPreferredSize(new Dimension(0, 42));
        if (sanSang) {
            btnMo.setBackground(PRIMARY);
            btnMo.setForeground(Color.WHITE);
            btnMo.setBorderPainted(false);
            btnMo.putClientProperty("FlatLaf.style",
                    "arc: 12; background: #2563EB; foreground: #FFFFFF; borderWidth: 0; "
                    + "hoverBackground: #1D4ED8; pressedBackground: #1E40AF; focusedBackground: #2563EB");
        } else {
            btnMo.setBackground(new Color(0xF8FAFC));
            btnMo.setForeground(TEXT_SECONDARY);
            btnMo.setBorderPainted(true);
            btnMo.putClientProperty("FlatLaf.style",
                    "arc: 12; background: #F8FAFC; foreground: #475569; borderColor: #CBD5E1; "
                    + "hoverBackground: #F1F5F9; pressedBackground: #E2E8F0");
        }
        btnMo.addActionListener(e -> action.run());

        inner.add(top, BorderLayout.NORTH);
        inner.add(mid, BorderLayout.CENTER);
        inner.add(btnMo, BorderLayout.SOUTH);

        MouseAdapter hoverAndClick = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.putClientProperty("FlatLaf.style", hoverStyle);
                if (sanSang && e.getSource() == btnMo) {
                    btnMo.setBackground(PRIMARY_HOVER);
                }
                card.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.putClientProperty("FlatLaf.style", baseStyle);
                if (sanSang && e.getSource() == btnMo) {
                    btnMo.setBackground(PRIMARY);
                }
                card.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getSource() != btnMo) {
                    action.run();
                }
            }
        };
        card.addMouseListener(hoverAndClick);
        inner.addMouseListener(hoverAndClick);
        lblTitle.addMouseListener(hoverAndClick);
        lblDesc.addMouseListener(hoverAndClick);
        btnMo.addMouseListener(hoverAndClick);
        return card;
    }

    private void moFormCon(JFrame child) {
        child.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        child.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                setVisible(true);
                revalidate();
                repaint();
                toFront();
            }
        });
        setVisible(false);
        child.setVisible(true);
    }

    private void moAnToan(Class<? extends JFrame> cls) {
        try {
            moFormCon(cls.getDeclaredConstructor().newInstance());
        } catch (Throwable ex) {
            setVisible(true);
            logger.log(Level.SEVERE, "Không mở được " + cls.getSimpleName(), ex);
            JOptionPane.showMessageDialog(this,
                    "Không mở được " + cls.getSimpleName() + ": " + ex.getMessage(),
                    "Lỗi mở form", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class NavIcon implements Icon {

        enum Kind {
            SHOP, TAG, USER, BOX, DOC, LIST
        }
        private final Kind kind;
        private final Color color;
        private final int size;

        NavIcon(Kind kind, Color color, int size) {
            this.kind = kind;
            this.color = color;
            this.size = size;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(Math.max(1.7f, size / 11f),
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
            UIManager.put("Button.arc", 12);
            UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
        } catch (Exception ex) {
            logger.log(Level.INFO, "Chưa thêm FlatLaf JAR, dùng giao diện mặc định.");
        }
        java.awt.EventQueue.invokeLater(() -> new FormDangNhap().setVisible(true));
    }
}
