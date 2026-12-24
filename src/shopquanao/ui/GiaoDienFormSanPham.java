package shopquanao.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Container;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.UIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import javax.swing.plaf.basic.BasicLabelUI;
import javax.swing.plaf.basic.BasicPanelUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicTextFieldUI;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;

/**
 * Toàn bộ phần "làm đẹp" giao diện bằng Swing/Java2D thuần (không thư viện
 * ngoài).
 *
 * Tính năng nổi bật: - Đổ bóng mềm đa lớp cho thẻ trắng (card) & nút bấm chính.
 * - Ô nhập / Combobox bo góc chuẩn HiDPI (không bị vạch | ở mép trái), có vòng
 * sáng focus mềm, placeholder mờ và icon vector bên trái (vd: kính lúp ở ô Tìm
 * tên). - Icon vector sắc nét vẽ bằng Java2D cho nút bấm, tiêu đề và logo cửa
 * sổ. - Bảng dữ liệu hiện đại: hover dòng mượt, huy hiệu (pill badge) màu
 * pastel cho Tồn kho & Kích cỡ, thanh cuộn mảnh bo tròn, header sạch.
 */
public final class GiaoDienFormSanPham {

    private GiaoDienFormSanPham() {
    }

    // ===================== BẢNG MÀU =====================
    public static final Color NEN = new Color(241, 245, 249);          // nền cửa sổ (Slate 100)
    public static final Color THE = Color.WHITE;                       // nền thẻ (card)
    public static final Color VIEN_THE = new Color(226, 232, 240);     // viền thẻ / đường kẻ (Slate 200)
    public static final Color VIEN_NHAP = new Color(203, 213, 225);    // viền ô nhập (Slate 300)
    public static final Color CHU = new Color(15, 23, 42);             // chữ chính (Slate 900)
    public static final Color CHU_PHU = new Color(100, 116, 139);      // chữ phụ (Slate 500)
    public static final Color CHU_GOI_Y = new Color(148, 163, 184);    // placeholder (Slate 400)

    public static final Color CHINH = new Color(37, 99, 235);          // xanh nhấn (Blue 600)
    public static final Color CHINH_NHAT = new Color(219, 234, 254);   // nền chọn (Blue 100)
    public static final Color CHINH_DAM = new Color(30, 64, 175);      // chữ chọn (Blue 800)
    public static final Color VONG_FOCUS = new Color(37, 99, 235, 38); // vòng sáng quanh ô focus

    public static final Color SOC = new Color(248, 250, 252);          // dòng chẵn / header bảng
    public static final Color HOVER_DONG = new Color(239, 246, 255);   // nền dòng khi rê chuột
    public static final Color DONG_CANH_BAO = new Color(255, 247, 247);// nền dịu cho dòng tồn thấp

    public static final Color DO_NHAT = new Color(254, 226, 226);      // badge đỏ nhạt
    public static final Color DO_DAM = new Color(185, 28, 28);         // badge đỏ đậm
    public static final Color VANG_NHAT = new Color(254, 243, 199);    // badge vàng nhạt
    public static final Color VANG_DAM = new Color(180, 83, 9);        // badge vàng đậm
    public static final Color XANH_LA_NHAT = new Color(220, 252, 231); // badge xanh lá nhạt
    public static final Color XANH_LA_DAM = new Color(21, 128, 61);    // badge xanh lá đậm
    public static final Color XAM_NHAT = new Color(241, 245, 249);     // badge kích cỡ

    // Đường kính cung bo góc (px). Bán kính thực = giá trị / 2
    static final int GOC_NHAP = 10;
    static final int GOC_NUT = 10;
    static final int GOC_THE = 14;

    // Khoảng thụt ngoài (logical px) để viền & vòng sáng focus nằm gọn trong clip, sạch trên HiDPI
    static final float LE_NGOAI_NHAP = 2.0f;

    // Khóa client property dùng nội bộ
    private static final String KEY_GOI_Y = "gd.goiY";
    private static final String KEY_ICON_TRAI = "gd.iconTrai";
    private static final String KEY_DONG_HOVER = "gd.dongHover";

    private static final String TEN_FONT = chonFont();
    private static boolean daCaiDat = false;

    // ===================== DANH SÁCH ICON VECTOR =====================
    public enum BieuTuong {
        THEM, SUA, XOA, LAM_MOI, TIM, DAT_LAI, CUA_HANG
    }

    // ===================== FONT =====================
    private static String chonFont() {
        String[] uuTien = {"Segoe UI", "Helvetica Neue", "Roboto", "Ubuntu", "Noto Sans", "DejaVu Sans"};
        Set<String> coSan = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String ten : uuTien) {
            if (coSan.contains(ten)) {
                return ten;
            }
        }
        return Font.SANS_SERIF;
    }

    public static Font font(int kieu, int co) {
        return new Font(TEN_FONT, kieu, co);
    }

    // ===================== CÀI ĐẶT TOÀN CỤC =====================
    /**
     * Gọi 1 lần TRƯỚC khi tạo bất kỳ component nào của form (đầu constructor,
     * trước initComponents()).
     */
    public static void caiDat() {
        if (daCaiDat) {
            return;
        }
        daCaiDat = true;

        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ex) {
            // bỏ qua, giữ L&F hiện tại nếu không đổi được
        }

        javax.swing.UIDefaults macDinh = UIManager.getLookAndFeelDefaults();
        for (Object khoa : Collections.list(macDinh.keys())) {
            if (macDinh.get(khoa) instanceof FontUIResource) {
                UIManager.put(khoa, new FontUIResource(font(Font.PLAIN, 13)));
            }
        }
        UIManager.put("Button.font", new FontUIResource(font(Font.BOLD, 13)));

        // Màu chung
        UIManager.put("Label.foreground", new ColorUIResource(CHU));
        UIManager.put("Panel.background", new ColorUIResource(THE));
        UIManager.put("OptionPane.background", new ColorUIResource(THE));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(CHU));
        UIManager.put("TextField.background", new ColorUIResource(THE));
        UIManager.put("TextField.inactiveBackground", new ColorUIResource(NEN));
        UIManager.put("TextField.inactiveForeground", new ColorUIResource(CHU_PHU));
        UIManager.put("TextField.foreground", new ColorUIResource(CHU));
        UIManager.put("TextField.caretForeground", new ColorUIResource(CHINH));
        UIManager.put("TextField.selectionBackground", new ColorUIResource(new Color(191, 219, 254)));
        UIManager.put("TextField.selectionForeground", new ColorUIResource(CHU));
        UIManager.put("TextArea.caretForeground", new ColorUIResource(CHINH));
        UIManager.put("TextArea.selectionBackground", new ColorUIResource(new Color(191, 219, 254)));
        UIManager.put("TextArea.selectionForeground", new ColorUIResource(CHU));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(CHU));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(CHINH_NHAT));
        UIManager.put("TextField.border",
                new BorderUIResource(new VienBo(GOC_NHAP, new Insets(8, 12, 8, 12), LE_NGOAI_NHAP)));

        // Việt hóa nút JOptionPane
        UIManager.put("OptionPane.yesButtonText", "Có");
        UIManager.put("OptionPane.noButtonText", "Không");
        UIManager.put("OptionPane.cancelButtonText", "Hủy");
        UIManager.put("OptionPane.okButtonText", "Đồng ý");

        // Đăng ký các lớp vẽ riêng
        UIManager.put("ButtonUI", KieuNut.class.getName());
        UIManager.put("TextFieldUI", KieuONhap.class.getName());
        UIManager.put("ComboBoxUI", KieuHopChon.class.getName());
        UIManager.put("ScrollBarUI", KieuThanhCuon.class.getName());
    }

    // ===================== TIỆN ÍCH CÔNG KHAI CHO FORM =====================
    /**
     * Đặt chữ gợi ý mờ (placeholder) cho ô nhập.
     */
    public static void datGoiY(JTextField o, String goiY) {
        o.putClientProperty(KEY_GOI_Y, goiY);
        o.repaint();
    }

    /**
     * Đặt icon vector ở mép trái ô nhập (vd: kính lúp cho ô tìm kiếm).
     */
    public static void datIconTrai(JTextField o, BieuTuong loai) {
        o.putClientProperty(KEY_ICON_TRAI, loai);
        o.setBorder(new VienBo(GOC_NHAP, new Insets(8, 34, 8, 12), LE_NGOAI_NHAP));
        o.repaint();
    }

    /**
     * Gắn icon vector cho nút bấm, tự chọn màu tương phản với nền nút.
     */
    public static void ganIcon(AbstractButton nut, BieuTuong loai) {
        boolean laNutVien = nut.getBackground() instanceof UIResource;
        Color mau = laNutVien ? CHU_PHU : Color.WHITE;
        nut.setIcon(taoIcon(loai, 15, mau));
        nut.setIconTextGap(7);
    }

    /**
     * Tạo badge dạng viên thuốc cho nhãn thống kê (vd: "Tổng số: 24 sản phẩm").
     */
    public static void nhanThongKe(JLabel lbl) {
        lbl.setOpaque(false);
        lbl.setFont(font(Font.BOLD, 12));
        lbl.setForeground(CHINH_DAM);
        lbl.setBorder(new EmptyBorder(5, 12, 5, 12));
        lbl.setUI(new BasicLabelUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    khuRangCua(g2);
                    int w = c.getWidth();
                    int h = c.getHeight();
                    g2.setColor(CHINH_NHAT);
                    g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
                    veVienBo(g2, 0, 0, w, h, h, doDay(g2, 1), new Color(191, 219, 254));
                } finally {
                    g2.dispose();
                }
                super.paint(g, c);
            }
        });
    }

    /**
     * Tạo logo ứng dụng sắc nét 64x64 thay cho biểu tượng tách cà phê mặc định
     * của Java.
     */
    public static BufferedImage taoLogoUngDung() {
        int s = 64;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        khuRangCua(g2);
        g2.setPaint(new GradientPaint(0, 0, new Color(30, 58, 95), s, s, CHINH));
        g2.fill(new RoundRectangle2D.Float(2, 2, s - 4, s - 4, 18, 18));
        Icon tui = taoIcon(BieuTuong.CUA_HANG, 34, Color.WHITE);
        tui.paintIcon(null, g2, (s - 34) / 2, (s - 34) / 2);
        g2.dispose();
        return img;
    }

    /**
     * Tạo Icon vector sắc nét trên mọi mức scale HiDPI.
     */
    public static Icon taoIcon(final BieuTuong loai, final int kichThuoc, final Color mau) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    khuRangCua(g2);
                    g2.translate(x, y);
                    float s = kichThuoc;
                    float net = Math.max(1.5f, s / 9.5f);
                    g2.setColor(mau);
                    g2.setStroke(new BasicStroke(net, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    veBieuTuong(g2, loai, s);
                } finally {
                    g2.dispose();
                }
            }

            @Override
            public int getIconWidth() {
                return kichThuoc;
            }

            @Override
            public int getIconHeight() {
                return kichThuoc;
            }
        };
    }

    private static void veBieuTuong(Graphics2D g2, BieuTuong loai, float s) {
        switch (loai) {
            case THEM:
                g2.draw(new Line2D.Float(s * 0.5f, s * 0.18f, s * 0.5f, s * 0.82f));
                g2.draw(new Line2D.Float(s * 0.18f, s * 0.5f, s * 0.82f, s * 0.5f));
                break;

            case SUA: {
                Path2D.Float but = new Path2D.Float();
                but.moveTo(s * 0.2f, s * 0.8f);
                but.lineTo(s * 0.24f, s * 0.6f);
                but.lineTo(s * 0.67f, s * 0.17f);
                but.lineTo(s * 0.83f, s * 0.33f);
                but.lineTo(s * 0.4f, s * 0.76f);
                but.closePath();
                g2.draw(but);
                g2.draw(new Line2D.Float(s * 0.58f, s * 0.26f, s * 0.74f, s * 0.42f));
                break;
            }

            case XOA: {
                g2.draw(new Line2D.Float(s * 0.16f, s * 0.27f, s * 0.84f, s * 0.27f));
                g2.draw(new Line2D.Float(s * 0.36f, s * 0.16f, s * 0.64f, s * 0.16f));
                Path2D.Float thung = new Path2D.Float();
                thung.moveTo(s * 0.26f, s * 0.27f);
                thung.lineTo(s * 0.31f, s * 0.82f);
                thung.lineTo(s * 0.69f, s * 0.82f);
                thung.lineTo(s * 0.74f, s * 0.27f);
                g2.draw(thung);
                g2.draw(new Line2D.Float(s * 0.43f, s * 0.44f, s * 0.43f, s * 0.68f));
                g2.draw(new Line2D.Float(s * 0.57f, s * 0.44f, s * 0.57f, s * 0.68f));
                break;
            }

            case LAM_MOI:
            case DAT_LAI: {
                g2.draw(new java.awt.geom.Arc2D.Float(s * 0.16f, s * 0.16f, s * 0.68f, s * 0.68f,
                        40, 290, java.awt.geom.Arc2D.OPEN));
                Path2D.Float mui = new Path2D.Float();
                mui.moveTo(s * 0.68f, s * 0.12f);
                mui.lineTo(s * 0.78f, s * 0.30f);
                mui.lineTo(s * 0.58f, s * 0.32f);
                g2.draw(mui);
                break;
            }

            case TIM:
                g2.draw(new Ellipse2D.Float(s * 0.16f, s * 0.16f, s * 0.5f, s * 0.5f));
                g2.draw(new Line2D.Float(s * 0.60f, s * 0.60f, s * 0.84f, s * 0.84f));
                break;

            case CUA_HANG: {
                // Túi mua sắm tối giản
                g2.draw(new RoundRectangle2D.Float(s * 0.16f, s * 0.32f, s * 0.68f, s * 0.54f,
                        s * 0.14f, s * 0.14f));
                g2.draw(new java.awt.geom.Arc2D.Float(s * 0.33f, s * 0.14f, s * 0.34f, s * 0.34f,
                        0, 180, java.awt.geom.Arc2D.OPEN));
                break;
            }
        }
    }

    // ===================== TIỆN ÍCH VẼ =====================
    private static Color toiMau(Color c, double heSo) {
        return new Color((int) (c.getRed() * heSo), (int) (c.getGreen() * heSo), (int) (c.getBlue() * heSo));
    }

    private static Color phaTrang(Color c, double tyLe) {
        int r = (int) (c.getRed() + (255 - c.getRed()) * tyLe);
        int g = (int) (c.getGreen() + (255 - c.getGreen()) * tyLe);
        int b = (int) (c.getBlue() + (255 - c.getBlue()) * tyLe);
        return new Color(r, g, b);
    }

    static void khuRangCua(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    private static float doDay(Graphics2D g2, int pixelThietBi) {
        double heSo = Math.abs(g2.getTransform().getScaleX());
        if (heSo < 0.01) {
            heSo = 1;
        }
        return (float) (Math.max(1, Math.round(pixelThietBi * heSo)) / heSo);
    }

    static void veVienBo(Graphics2D g2, float x, float y, float w, float h, float goc, float day, Color mau) {
        Path2D.Float vanh = new Path2D.Float(Path2D.WIND_EVEN_ODD);
        vanh.append(new RoundRectangle2D.Float(x, y, w, h, goc, goc), false);
        float gocTrong = Math.max(0, goc - 2 * day);
        vanh.append(new RoundRectangle2D.Float(x + day, y + day, w - 2 * day, h - 2 * day, gocTrong, gocTrong), false);
        g2.setColor(mau);
        g2.fill(vanh);
    }

    private static boolean dangCoTieuDiem(Component c) {
        Component f = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        return f != null && SwingUtilities.isDescendingFrom(f, c);
    }

    // ===================== VIỀN BO GÓC (CÓ FOCUS HALO MỀM) =====================
    public static class VienBo extends AbstractBorder {

        private final int goc;
        private final Insets le;
        private final float leNgoai;

        public VienBo(int goc, Insets le) {
            this(goc, le, 0f);
        }

        public VienBo(int goc, Insets le, float leNgoai) {
            this.goc = goc;
            this.le = le;
            this.leNgoai = leNgoai;
        }

        int layGoc() {
            return goc;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                khuRangCua(g2);
                boolean focus = c.isEnabled() && dangCoTieuDiem(c);
                float vx = x + leNgoai;
                float vy = y + leNgoai;
                float vw = Math.max(0, w - 2 * leNgoai);
                float vh = Math.max(0, h - 2 * leNgoai);

                // Vòng sáng xanh rất dịu bao ngoài khi đang focus (giống focus ring của web)
                if (focus && leNgoai >= 1.5f) {
                    veVienBo(g2, x, y, w, h, goc + 3, leNgoai + 0.5f, VONG_FOCUS);
                }

                float day = doDay(g2, focus ? 2 : 1);
                veVienBo(g2, vx, vy, vw, vh, goc, day, focus ? CHINH : VIEN_NHAP);
            } finally {
                g2.dispose();
            }
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return (Insets) le.clone();
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(le.top, le.left, le.bottom, le.right);
            return insets;
        }
    }

    // ===================== NÚT BẤM =====================
    public static class KieuNut extends BasicButtonUI {

        public static ComponentUI createUI(JComponent c) {
            return new KieuNut();
        }

        @Override
        public void installUI(JComponent c) {
            super.installUI(c);
            AbstractButton b = (AbstractButton) c;
            b.setOpaque(false);
            b.setFocusPainted(false);
            b.setRolloverEnabled(true);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            if (b.getBorder() == null || b.getBorder() instanceof UIResource) {
                b.setBorder(new EmptyBorder(9, 18, 9, 18));
            }
        }

        private boolean laNutVien(AbstractButton b) {
            return b.getBackground() instanceof UIResource;
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            Dimension d = super.getPreferredSize(c);
            d.height = Math.max(d.height, 39);
            return d;
        }

        @Override
        public void update(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            ButtonModel m = b.getModel();
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                khuRangCua(g2);
                int w = c.getWidth();
                int h = c.getHeight();
                boolean vien = laNutVien(b);

                // Bóng nhẹ phía dưới nút đặc để có độ nổi
                if (!vien && b.isEnabled() && !m.isPressed()) {
                    Color goc = b.getBackground();
                    g2.setColor(new Color(goc.getRed(), goc.getGreen(), goc.getBlue(), m.isRollover() ? 55 : 35));
                    g2.fill(new RoundRectangle2D.Float(1, 2, w - 2, h - 2, GOC_NUT, GOC_NUT));
                }

                Color nen;
                if (vien) {
                    nen = m.isPressed() ? VIEN_THE : (m.isRollover() ? NEN : THE);
                } else {
                    Color goc = b.getBackground();
                    nen = m.isPressed() ? toiMau(goc, 0.80) : (m.isRollover() ? toiMau(goc, 0.90) : goc);
                }
                if (!b.isEnabled()) {
                    nen = vien ? SOC : phaTrang(nen, 0.6);
                }
                float leDuoi = (!vien && b.isEnabled() && !m.isPressed()) ? 1.5f : 0f;
                g2.setColor(nen);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h - leDuoi, GOC_NUT, GOC_NUT));

                if (vien) {
                    veVienBo(g2, 0, 0, w, h, GOC_NUT, doDay(g2, 1), m.isRollover() ? CHU_GOI_Y : VIEN_NHAP);
                }
                if (b.isEnabled() && b.hasFocus()) {
                    veVienBo(g2, 0, 0, w, h - leDuoi, GOC_NUT, doDay(g2, 2), new Color(147, 197, 253));
                }
            } finally {
                g2.dispose();
            }
            paint(g, c);
        }

        @Override
        protected void paintText(Graphics g, JComponent c, Rectangle vung, String chu) {
            AbstractButton b = (AbstractButton) c;
            FontMetrics fm = g.getFontMetrics();
            Color mauChu;
            if (!b.isEnabled()) {
                mauChu = CHU_PHU;
            } else if (laNutVien(b)) {
                mauChu = CHU;
            } else {
                mauChu = b.getForeground() instanceof UIResource ? Color.WHITE : b.getForeground();
            }
            g.setColor(mauChu);
            BasicGraphicsUtils.drawStringUnderlineCharAt(g, chu, b.getDisplayedMnemonicIndex(),
                    vung.x, vung.y + fm.getAscent());
        }
    }

    // ===================== Ô NHẬP LIỆU =====================
    public static class KieuONhap extends BasicTextFieldUI {

        private final FocusListener veLaiKhiDoiFocus = new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                e.getComponent().repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                e.getComponent().repaint();
            }
        };

        public static ComponentUI createUI(JComponent c) {
            return new KieuONhap();
        }

        @Override
        public void installUI(JComponent c) {
            super.installUI(c);
            JTextComponent o = (JTextComponent) c;
            o.setOpaque(false);
            o.setMargin(new Insets(0, 0, 0, 0));
        }

        @Override
        protected void installListeners() {
            super.installListeners();
            getComponent().addFocusListener(veLaiKhiDoiFocus);
        }

        @Override
        protected void uninstallListeners() {
            getComponent().removeFocusListener(veLaiKhiDoiFocus);
            super.uninstallListeners();
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            Dimension d = super.getPreferredSize(c);
            d.height = Math.max(d.height, c.getFontMetrics(c.getFont()).getHeight() + 18);
            return d;
        }

        @Override
        protected void paintSafely(Graphics g) {
            JTextComponent o = getComponent();
            if (!o.isOpaque()) {
                paintBackground(g);
            }
            super.paintSafely(g);

            Graphics2D g2 = (Graphics2D) g.create();
            try {
                khuRangCua(g2);

                // Icon vector bên trái (vd: kính lúp ở ô tìm kiếm)
                Object iconObj = o.getClientProperty(KEY_ICON_TRAI);
                if (iconObj instanceof BieuTuong) {
                    Icon ic = taoIcon((BieuTuong) iconObj, 14, CHU_GOI_Y);
                    ic.paintIcon(o, g2, 13, (o.getHeight() - 14) / 2);
                }

                // Placeholder mờ khi ô trống
                Object goiYObj = o.getClientProperty(KEY_GOI_Y);
                if (goiYObj instanceof String && o.getText().isEmpty()) {
                    String goiY = (String) goiYObj;
                    if (!goiY.isEmpty()) {
                        Insets in = o.getInsets();
                        g2.setFont(o.getFont());
                        g2.setColor(o.hasFocus() ? new Color(148, 163, 184, 150) : CHU_GOI_Y);
                        FontMetrics fm = g2.getFontMetrics();
                        int y = in.top + (o.getHeight() - in.top - in.bottom - fm.getHeight()) / 2 + fm.getAscent();
                        g2.drawString(goiY, in.left, y);
                    }
                }
            } finally {
                g2.dispose();
            }
        }

        @Override
        protected void paintBackground(Graphics g) {
            JTextComponent o = getComponent();
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                khuRangCua(g2);
                Color nen;
                if (!o.isEnabled() || !o.isEditable()) {
                    Color khongSua = UIManager.getColor("TextField.inactiveBackground");
                    nen = khongSua != null ? khongSua : NEN;
                } else {
                    nen = o.getBackground();
                }
                float thut = LE_NGOAI_NHAP + 0.5f;
                float w = Math.max(0, o.getWidth() - 2 * thut);
                float h = Math.max(0, o.getHeight() - 2 * thut);
                g2.setColor(nen);
                g2.fill(new RoundRectangle2D.Float(thut, thut, w, h, GOC_NHAP - 1, GOC_NHAP - 1));
            } finally {
                g2.dispose();
            }
        }
    }

    /**
     * Tạo kiểu cho ô nhập nhiều dòng (JTextArea nằm trong JScrollPane).
     */
    public static void oNhapNhieuDong(JScrollPane cuon, JTextArea vung) {
        cuon.setBorder(new VienBo(GOC_NHAP, new Insets(2, 2, 2, 2), LE_NGOAI_NHAP));
        cuon.getViewport().setBackground(THE);
        vung.setBorder(new EmptyBorder(8, 12, 8, 12));
        vung.setForeground(CHU);
        vung.setLineWrap(true);
        vung.setWrapStyleWord(true);
        vung.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                cuon.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                cuon.repaint();
            }
        });
    }

    // ===================== HỘP CHỌN (COMBOBOX) =====================
    public static class KieuHopChon extends BasicComboBoxUI {

        private final FocusListener veLaiKhiDoiFocus = new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                e.getComponent().repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                e.getComponent().repaint();
            }
        };

        public static ComponentUI createUI(JComponent c) {
            return new KieuHopChon();
        }

        @Override
        public void installUI(JComponent c) {
            super.installUI(c);
            comboBox.setOpaque(false);
            comboBox.setBorder(new VienBo(GOC_NHAP, new Insets(2, 2, 2, 2), LE_NGOAI_NHAP));
            comboBox.setBackground(THE);
            comboBox.setRenderer(new HienThiMuc());
        }

        @Override
        public void update(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                khuRangCua(g2);
                float thut = LE_NGOAI_NHAP + 0.5f;
                float w = Math.max(0, c.getWidth() - 2 * thut);
                float h = Math.max(0, c.getHeight() - 2 * thut);
                g2.setColor(c.isEnabled() ? c.getBackground() : NEN);
                g2.fill(new RoundRectangle2D.Float(thut, thut, w, h, GOC_NHAP - 1, GOC_NHAP - 1));
            } finally {
                g2.dispose();
            }
            paint(g, c);
        }

        @Override
        protected void installListeners() {
            super.installListeners();
            comboBox.addFocusListener(veLaiKhiDoiFocus);
        }

        @Override
        protected void uninstallListeners() {
            comboBox.removeFocusListener(veLaiKhiDoiFocus);
            super.uninstallListeners();
        }

        @Override
        protected JButton createArrowButton() {
            JButton nut = new JButton() {
                @Override
                public void paint(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    try {
                        khuRangCua(g2);
                        int cx = getWidth() / 2 - 2;
                        int cy = getHeight() / 2;
                        g2.setColor(CHU_PHU);
                        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        g2.drawPolyline(new int[]{cx - 4, cx, cx + 4}, new int[]{cy - 2, cy + 2, cy - 2}, 3);
                    } finally {
                        g2.dispose();
                    }
                }

                @Override
                public Dimension getPreferredSize() {
                    return new Dimension(28, 28);
                }
            };
            nut.setBorder(null);
            nut.setFocusable(false);
            nut.setContentAreaFilled(false);
            nut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            return nut;
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            Dimension d = super.getPreferredSize(c);
            d.height = Math.max(d.height, c.getFontMetrics(c.getFont()).getHeight() + 18);
            return d;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle vung, boolean coFocus) {
        }

        @Override
        protected ComboPopup createPopup() {
            return new BasicComboPopup(comboBox) {
                @Override
                protected void configurePopup() {
                    super.configurePopup();
                    setBorder(BorderFactory.createLineBorder(VIEN_NHAP));
                }
            };
        }
    }

    public static class HienThiMuc extends DefaultListCellRenderer {

        @Override
        public Component getListCellRendererComponent(JList<?> ds, Object giaTri, int chiSo,
                boolean duocChon, boolean coFocus) {
            super.getListCellRendererComponent(ds, giaTri, chiSo, false, false);
            if (chiSo < 0) {
                setOpaque(false);
                setForeground(CHU);
                setBorder(new EmptyBorder(6, 12, 6, 12));
            } else {
                setOpaque(true);
                setBackground(duocChon ? CHINH_NHAT : THE);
                setForeground(duocChon ? CHINH_DAM : CHU);
                setBorder(new EmptyBorder(8, 12, 8, 12));
            }
            return this;
        }
    }

    // ===================== THANH CUỘN MẢNH =====================
    public static class KieuThanhCuon extends BasicScrollBarUI {

        public static ComponentUI createUI(JComponent c) {
            return new KieuThanhCuon();
        }

        private JButton nutRong() {
            JButton nut = new JButton();
            Dimension khong = new Dimension(0, 0);
            nut.setPreferredSize(khong);
            nut.setMinimumSize(khong);
            nut.setMaximumSize(khong);
            return nut;
        }

        @Override
        protected JButton createDecreaseButton(int huong) {
            return nutRong();
        }

        @Override
        protected JButton createIncreaseButton(int huong) {
            return nutRong();
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            return new Dimension(10, 10);
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle vung) {
            g.setColor(THE);
            g.fillRect(vung.x, vung.y, vung.width, vung.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle vung) {
            if (vung.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                khuRangCua(g2);
                g2.setColor(isThumbRollover() || isDragging ? CHU_PHU : VIEN_NHAP);
                boolean doc = scrollbar.getOrientation() == javax.swing.JScrollBar.VERTICAL;
                if (doc) {
                    g2.fill(new RoundRectangle2D.Float(vung.x + 2, vung.y + 3, vung.width - 4, vung.height - 6, 6, 6));
                } else {
                    g2.fill(new RoundRectangle2D.Float(vung.x + 3, vung.y + 2, vung.width - 6, vung.height - 4, 6, 6));
                }
            } finally {
                g2.dispose();
            }
        }
    }

    // ===================== THẺ (CARD CÓ ĐỔ BÓNG MỀM) & TIÊU ĐỀ =====================
    public static class KieuThe extends BasicPanelUI {

        @Override
        public void update(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                khuRangCua(g2);
                int w = c.getWidth();
                int h = c.getHeight();
                // Đổ bóng 3 lớp siêu mềm nằm gọn trong khung panel
                g2.setColor(new Color(15, 23, 42, 6));
                g2.fill(new RoundRectangle2D.Float(0, 3, w, h - 3, GOC_THE + 2, GOC_THE + 2));
                g2.setColor(new Color(15, 23, 42, 9));
                g2.fill(new RoundRectangle2D.Float(1, 2, w - 2, h - 3, GOC_THE + 1, GOC_THE + 1));
                g2.setColor(new Color(15, 23, 42, 12));
                g2.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 3, GOC_THE, GOC_THE));

                // Nền trắng & viền mảnh của thẻ
                g2.setColor(c.getBackground());
                g2.fill(new RoundRectangle2D.Float(1f, 0.5f, w - 2f, h - 3.5f, GOC_THE - 1, GOC_THE - 1));
                veVienBo(g2, 1f, 0f, w - 2f, h - 3f, GOC_THE, doDay(g2, 1), VIEN_THE);
            } finally {
                g2.dispose();
            }
        }
    }

    public static class KieuTieuDe extends BasicPanelUI {

        @Override
        public void update(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                khuRangCua(g2);
                int w = c.getWidth();
                int h = c.getHeight();
                g2.setPaint(new GradientPaint(0, 0, c.getBackground(), w, 0, CHINH));
                g2.fillRect(0, 0, w, h);

                // Họa tiết vòng tròn mờ tạo chiều sâu hiện đại bên phải header
                g2.setColor(new Color(255, 255, 255, 16));
                g2.fill(new Ellipse2D.Float(w - 190, -75, 210, 210));
                g2.setColor(new Color(255, 255, 255, 11));
                g2.fill(new Ellipse2D.Float(w - 310, 15, 150, 150));

                // Vạch nhấn sáng dưới đáy header
                g2.setColor(new Color(56, 189, 248));
                g2.fillRect(0, h - 3, w, 3);
            } finally {
                g2.dispose();
            }
        }
    }

    public static void the(JPanel p) {
        p.setOpaque(false);
        p.setBackground(THE);
        p.setUI(new KieuThe());
    }

    public static void tieuDe(JPanel p) {
        p.setOpaque(true);
        p.setUI(new KieuTieuDe());
    }

    /**
     * Phiên bản nâng cao: gắn thêm logo túi hàng vector cạnh tiêu đề.
     */
    public static void tieuDe(JPanel p, JLabel lblTieuDe) {
        tieuDe(p);
        lblTieuDe.setFont(font(Font.BOLD, 21));
        lblTieuDe.setIcon(taoIcon(BieuTuong.CUA_HANG, 24, new Color(186, 230, 253)));
        lblTieuDe.setIconTextGap(12);
    }

    // ===================== KHUNG CUỘN BO GÓC =====================
    public static class KhungCuon extends JScrollPane {

        private static final long serialVersionUID = 1L;

        @Override
        protected void paintChildren(Graphics g) {
            super.paintChildren(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                khuRangCua(g2);
                Container cha = getParent();
                float w = getWidth();
                float h = getHeight();
                int goc = getBorder() instanceof VienBo ? ((VienBo) getBorder()).layGoc() : GOC_THE;
                Area ngoaiCung = new Area(new Rectangle2D.Float(0, 0, w, h));
                ngoaiCung.subtract(new Area(new RoundRectangle2D.Float(0, 0, w, h, goc, goc)));
                g2.setColor(cha != null ? cha.getBackground() : NEN);
                g2.fill(ngoaiCung);
                if (getBorder() != null) {
                    getBorder().paintBorder(this, g2, 0, 0, getWidth(), getHeight());
                }
            } finally {
                g2.dispose();
            }
        }
    }

    // ===================== BẢNG (HOVER + BADGE TỒN KHO & KÍCH CỠ) =====================
    /**
     * Giữ tương thích ngược nếu gọi không truyền cột kích cỡ.
     */
    public static void caiDatBang(JTable bang, int[] canLe, int cotTonKho, int nguongTonThap) {
        caiDatBang(bang, canLe, cotTonKho, nguongTonThap, -1);
    }

    /**
     * @param canLe căn lề từng cột theo thứ tự cột của model
     * @param cotTonKho chỉ số cột "Tồn kho" trong model
     * @param nguongTonThap tồn kho < mức này sẽ hiện badge đỏ + nền dòng hồng
     * nhạt @param cotKichCo chỉ số cột "Kích
     * cỡ" để vẽ badge xám nhạt (-1 để tắt)
     */
    public static void caiDatBang(final JTable bang, int[] canLe, int cotTonKho,
            int nguongTonThap, int cotKichCo) {
        bang.setBackground(THE);
        bang.setForeground(CHU);
        bang.setSelectionBackground(CHINH_NHAT);
        bang.setSelectionForeground(CHINH_DAM);
        bang.putClientProperty(KEY_DONG_HOVER, -1);

        // Hiệu ứng rê chuột (hover) mượt theo từng dòng
        bang.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int dong = bang.rowAtPoint(e.getPoint());
                Integer cu = (Integer) bang.getClientProperty(KEY_DONG_HOVER);
                if (cu == null || cu != dong) {
                    bang.putClientProperty(KEY_DONG_HOVER, dong);
                    bang.repaint();
                }
            }
        });
        bang.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                bang.putClientProperty(KEY_DONG_HOVER, -1);
                bang.repaint();
            }
        });

        JTableHeader dau = bang.getTableHeader();
        dau.setDefaultRenderer(new HienThiTieuDeBang(canLe));
        dau.setPreferredSize(new Dimension(100, 44));
        dau.setBackground(SOC);

        bang.setDefaultRenderer(Object.class,
                new HienThiOBang(canLe, cotTonKho, nguongTonThap, cotKichCo));

        JScrollPane cuon = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, bang);
        if (cuon != null) {
            cuon.setBorder(new VienBo(GOC_THE, new Insets(1, 1, 1, 1)));
            cuon.getViewport().setBackground(THE);
            JPanel goc = new JPanel();
            goc.setBackground(SOC);
            goc.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, VIEN_THE));
            cuon.setCorner(JScrollPane.UPPER_RIGHT_CORNER, goc);
        }
    }

    public static class HienThiTieuDeBang extends DefaultTableCellRenderer {

        private final int[] canLe;

        public HienThiTieuDeBang(int[] canLe) {
            this.canLe = canLe;
        }

        @Override
        public Component getTableCellRendererComponent(JTable bang, Object giaTri, boolean duocChon,
                boolean coFocus, int dong, int cot) {
            super.getTableCellRendererComponent(bang, giaTri, false, false, dong, cot);
            setOpaque(true);
            setBackground(SOC);
            setForeground(CHU_PHU);
            setFont(font(Font.BOLD, 12));
            setHorizontalAlignment(canLe[bang.convertColumnIndexToModel(cot)]);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, VIEN_THE),
                    new EmptyBorder(0, 14, 0, 14)));
            return this;
        }
    }

    public static class HienThiOBang extends DefaultTableCellRenderer {

        private final int[] canLe;
        private final int cotTonKho;
        private final int nguongTonThap;
        private final int cotKichCo;

        private String textBadge = null;
        private Color nenBadge = null;
        private Color chuBadge = null;

        public HienThiOBang(int[] canLe, int cotTonKho, int nguongTonThap, int cotKichCo) {
            this.canLe = canLe;
            this.cotTonKho = cotTonKho;
            this.nguongTonThap = nguongTonThap;
            this.cotKichCo = cotKichCo;
        }

        private Integer docSoNguyen(Object giaTri) {
            try {
                return Integer.parseInt(String.valueOf(giaTri).trim());
            } catch (NumberFormatException ex) {
                return null;
            }
        }

        @Override
        public Component getTableCellRendererComponent(JTable bang, Object giaTri, boolean duocChon,
                boolean coFocus, int dong, int cot) {
            super.getTableCellRendererComponent(bang, giaTri, duocChon, false, dong, cot);
            int dongModel = bang.convertRowIndexToModel(dong);
            int cotModel = bang.convertColumnIndexToModel(cot);
            Integer ton = docSoNguyen(bang.getModel().getValueAt(dongModel, cotTonKho));
            boolean thap = (ton != null && ton < nguongTonThap);

            Integer hoverObj = (Integer) bang.getClientProperty(KEY_DONG_HOVER);
            boolean dangHover = (hoverObj != null && hoverObj == dong);

            setHorizontalAlignment(canLe[cotModel]);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(241, 245, 249)),
                    new EmptyBorder(0, 14, 0, 14)));

            if (duocChon) {
                setBackground(CHINH_NHAT);
                setForeground(thap ? DO_DAM : CHINH_DAM);
            } else if (dangHover) {
                setBackground(thap ? new Color(254, 232, 232) : HOVER_DONG);
                setForeground(thap ? DO_DAM : CHU);
            } else {
                setBackground(thap ? DONG_CANH_BAO : (dong % 2 == 0 ? THE : SOC));
                setForeground(CHU);
            }

            setFont(bang.getFont());
            textBadge = null;
            nenBadge = null;
            chuBadge = null;

            // Vẽ huy hiệu (pill badge) cho cột Tồn kho
            if (cotModel == cotTonKho && giaTri != null) {
                textBadge = String.valueOf(giaTri);
                if (ton != null && ton < nguongTonThap) {
                    nenBadge = DO_NHAT;
                    chuBadge = DO_DAM;
                } else if (ton != null && ton < nguongTonThap * 2) {
                    nenBadge = VANG_NHAT;
                    chuBadge = VANG_DAM;
                } else {
                    nenBadge = XANH_LA_NHAT;
                    chuBadge = XANH_LA_DAM;
                }
                setText("");
            } else if (cotModel == cotKichCo && giaTri != null && !String.valueOf(giaTri).trim().isEmpty()) {
                // Vẽ huy hiệu nhỏ gọn cho cột Kích cỡ
                textBadge = String.valueOf(giaTri).trim();
                nenBadge = duocChon ? Color.WHITE : XAM_NHAT;
                chuBadge = CHU;
                setText("");
            }

            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (textBadge == null || nenBadge == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                khuRangCua(g2);
                Font f = font(Font.BOLD, 12);
                g2.setFont(f);
                FontMetrics fm = g2.getFontMetrics();
                int tw = fm.stringWidth(textBadge);
                int pw = Math.max(36, tw + 20);
                int ph = 24;
                int px = (getWidth() - pw) / 2;
                int py = (getHeight() - ph) / 2;
                g2.setColor(nenBadge);
                g2.fill(new RoundRectangle2D.Float(px, py, pw, ph, ph, ph));
                g2.setColor(chuBadge);
                g2.drawString(textBadge, px + (pw - tw) / 2, py + (ph - fm.getHeight()) / 2 + fm.getAscent());
            } finally {
                g2.dispose();
            }
        }
    }
}
