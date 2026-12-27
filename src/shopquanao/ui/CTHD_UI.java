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
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.GeneralPath;
import java.util.logging.Level;
import java.lang.reflect.Field;
import java.util.WeakHashMap;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * Chứa toàn bộ phần làm đẹp giao diện FlatLaf, bố cục 16:9, badge trạng thái
 * và thanh tồn kho cho {@link FormChiTietHoaDon}.
 */
public final class CTHD_UI {

    private static final Color BG_CANVAS      = new Color(0xF1F5F9);
    private static final Color BORDER_SOFT    = new Color(0xE2E8F0);
    private static final Color TEXT_PRIMARY   = new Color(0x0F172A);
    private static final Color TEXT_SECONDARY = new Color(0x475569);
    private static final Color TEXT_MUTED     = new Color(0x94A3B8);
    private static final Color PRIMARY        = new Color(0x2563EB);
    private static final Color PRIMARY_DARK   = new Color(0x1D4ED8);
    private static final Color SUCCESS        = new Color(0x15803D);
    private static final Color WARNING        = new Color(0xB45309);
    private static final Color DANGER         = new Color(0xB91C1C);

    private CTHD_UI() {}

    private static final WeakHashMap<JFrame, PriceLabels> PRICE_LABELS = new WeakHashMap<>();

    /**
     * Cách gọi gọn nhất trong FormChiTietHoaDon: chỉ cần đúng 1 dòng {@code CTHD_UI.apply(this);}.
     * Tự động đọc các biến giao diện do NetBeans Design sinh ra.
     */
    @SuppressWarnings("unchecked")
    public static PriceLabels apply(FormChiTietHoaDon form) {
        PriceLabels labels = apply(
                form,
                getField(form, "pnlHeader", JPanel.class),
                getField(form, "pnlLogo", JPanel.class),
                getField(form, "jLabel1", JLabel.class),
                getField(form, "lblTrangThai", JLabel.class),
                getField(form, "lblThongTinPhu", JLabel.class),
                getField(form, "cboHoaDon", JComboBox.class),
                getField(form, "jPanel1", JPanel.class),
                getField(form, "lblListTitle", JLabel.class),
                getField(form, "lblSoDong", JLabel.class),
                getField(form, "txtTimKiem", JTextField.class),
                getField(form, "jScrollPane1", JScrollPane.class),
                getField(form, "tblChiTiet", JTable.class),
                getField(form, "lblTongSoLuong", JLabel.class),
                getField(form, "lblCapTong", JLabel.class),
                getField(form, "lblTongTien", JLabel.class),
                getField(form, "pnlEditorCard", JPanel.class),
                getField(form, "lblEditorTitle", JLabel.class),
                getField(form, "jLabel2", JLabel.class),
                getField(form, "cboSanPham", JComboBox.class),
                getField(form, "lblStockCap", JLabel.class),
                getField(form, "lblTonKho", JLabel.class),
                getField(form, "pgbTonKho", JProgressBar.class),
                getField(form, "jLabel3", JLabel.class),
                getField(form, "btnTru1", JButton.class),
                getField(form, "txtSoLuong", JTextField.class),
                getField(form, "btnCong", JButton.class),
                getField(form, "jPanel2", JPanel.class),
                getField(form, "jPanel3", JPanel.class),
                getField(form, "btnThem", JButton.class),
                getField(form, "btnSua", JButton.class),
                getField(form, "btnLamMoi", JButton.class),
                getField(form, "btnXoa", JButton.class));
        PRICE_LABELS.put(form, labels);
        return labels;
    }

    /** Cập nhật chữ ô Đơn giá trên form (dùng khi gọi {@code CTHD_UI.apply(this);}). */
    public static void setDonGia(JFrame form, String text) {
        PriceLabels labels = PRICE_LABELS.get(form);
        if (labels != null) {
            labels.lblDonGiaVal.setText(text);
        }
    }

    /** Cập nhật chữ ô Thành tiền trên form (dùng khi gọi {@code CTHD_UI.apply(this);}). */
    public static void setThanhTien(JFrame form, String text) {
        PriceLabels labels = PRICE_LABELS.get(form);
        if (labels != null) {
            labels.lblThanhTienVal.setText(text);
        }
    }

    private static <T> T getField(Object obj, String fieldName, Class<T> type) {
        try {
            Field f = obj.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return type.cast(f.get(obj));
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Không tìm thấy biến giao diện: " + fieldName, ex);
        }
    }

    /** Hai nhãn giá trị được dựng bên trong jPanel2 và jPanel3. */
    public static final class PriceLabels {
        public final JLabel lblDonGiaVal;
        public final JLabel lblThanhTienVal;

        PriceLabels(JLabel lblDonGiaVal, JLabel lblThanhTienVal) {
            this.lblDonGiaVal = lblDonGiaVal;
            this.lblThanhTienVal = lblThanhTienVal;
        }
    }

    /** Thiết lập FlatLaf Light dùng trong main(). */
    public static void setupFlatLaf(Logger logger) {
        try {
            Class<?> laf = Class.forName("com.formdev.flatlaf.FlatLightLaf");
            laf.getMethod("setup").invoke(null);
            UIManager.put("Component.arc", 16);
            UIManager.put("Button.arc", 16);
            UIManager.put("TextComponent.arc", 16);
            UIManager.put("ComboBox.arc", 16);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("Component.focusWidth", 2);
            UIManager.put("Component.focusColor", new Color(0xBFDBFE));
            UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
        } catch (Exception ex) {
            logger.log(Level.INFO, "Chưa thêm FlatLaf JAR, dùng giao diện mặc định.");
        }
    }

    /** Đổi màu pill trạng thái hóa đơn theo giá trị DB. */
    public static void capNhatBadgeTrangThai(JLabel lblTrangThai, String trangThai) {
        String text = (trangThai == null || trangThai.isBlank()) ? "—" : trangThai;
        lblTrangThai.setText(text);
        switch (text) {
            case "Chờ xử lý":
                lblTrangThai.setBackground(new Color(0xFEF3C7));
                lblTrangThai.setForeground(WARNING);
                lblTrangThai.putClientProperty("FlatLaf.style",
                        "arc: 999; background: #FEF3C7; foreground: #B45309; border: 5,12,5,12");
                break;
            case "Đã thanh toán":
                lblTrangThai.setBackground(new Color(0xDCFCE7));
                lblTrangThai.setForeground(SUCCESS);
                lblTrangThai.putClientProperty("FlatLaf.style",
                        "arc: 999; background: #DCFCE7; foreground: #15803D; border: 5,12,5,12");
                break;
            case "Đã hủy":
                lblTrangThai.setBackground(new Color(0xFEE2E2));
                lblTrangThai.setForeground(DANGER);
                lblTrangThai.putClientProperty("FlatLaf.style",
                        "arc: 999; background: #FEE2E2; foreground: #B91C1C; border: 5,12,5,12");
                break;
            default:
                lblTrangThai.setBackground(new Color(0xF1F5F9));
                lblTrangThai.setForeground(TEXT_SECONDARY);
                lblTrangThai.putClientProperty("FlatLaf.style",
                        "arc: 999; background: #F1F5F9; foreground: #475569; border: 5,12,5,12");
        }
    }

    /** Cập nhật màu sắc và giá trị thanh tồn kho. */
    public static void capNhatTonKho(JLabel lblTonKho, JProgressBar pgbTonKho, int tonKho) {
        lblTonKho.setText(tonKho + " sẵn có");
        pgbTonKho.setMaximum(Math.max(30, tonKho));
        pgbTonKho.setValue(Math.max(0, tonKho));

        if (tonKho <= 0) {
            lblTonKho.setForeground(DANGER);
            pgbTonKho.putClientProperty("FlatLaf.style",
                    "arc: 999; background: #E2E8F0; foreground: #DC2626");
        } else if (tonKho < 10) {
            lblTonKho.setForeground(WARNING);
            pgbTonKho.putClientProperty("FlatLaf.style",
                    "arc: 999; background: #E2E8F0; foreground: #D97706");
        } else {
            lblTonKho.setForeground(SUCCESS);
            pgbTonKho.putClientProperty("FlatLaf.style",
                    "arc: 999; background: #E2E8F0; foreground: #16A34A");
        }
    }

    /**
     * Áp dụng toàn bộ giao diện FlatLaf, sắp xếp bố cục 16:9 và xóa sạch text xem thử.
     * Trả về 2 nhãn giá trị {@code lblDonGiaVal} và {@code lblThanhTienVal}.
     */
    public static PriceLabels apply(
            JFrame frame,
            JPanel pnlHeader,
            JPanel pnlLogo,
            JLabel lblTitle,
            JLabel lblTrangThai,
            JLabel lblThongTinPhu,
            JComboBox<String> cboHoaDon,
            JPanel pnlLeftCard,
            JLabel lblListTitle,
            JLabel lblSoDong,
            JTextField txtTimKiem,
            JScrollPane scrollPane,
            JTable tblChiTiet,
            JLabel lblTongSoLuong,
            JLabel lblCapTong,
            JLabel lblTongTien,
            JPanel pnlEditorCard,
            JLabel lblEditorTitle,
            JLabel lblSanPhamCap,
            JComboBox<String> cboSanPham,
            JLabel lblStockCap,
            JLabel lblTonKho,
            JProgressBar pgbTonKho,
            JLabel lblSoLuongCap,
            JButton btnTru1,
            JTextField txtSoLuong,
            JButton btnCong,
            JPanel pnlDonGia,
            JPanel pnlThanhTien,
            JButton btnThem,
            JButton btnSua,
            JButton btnLamMoi,
            JButton btnXoa) {

        PriceLabels priceLabels = apDungGiaoDienFlatLaf(
                frame, pnlHeader, pnlLogo, lblTrangThai,
                lblListTitle, lblSoDong, lblEditorTitle,
                txtTimKiem, cboHoaDon, cboSanPham, pgbTonKho,
                txtSoLuong, btnTru1, btnCong,
                pnlDonGia, pnlThanhTien,
                btnThem, btnSua, btnLamMoi, btnXoa,
                lblCapTong, scrollPane, tblChiTiet);

        sapXepLaiViTri(
                frame, pnlHeader, pnlLogo, lblTitle, lblTrangThai, lblThongTinPhu, cboHoaDon,
                pnlLeftCard, lblListTitle, lblSoDong, txtTimKiem, scrollPane,
                lblTongSoLuong, lblCapTong, lblTongTien,
                pnlEditorCard, lblEditorTitle, lblSanPhamCap, cboSanPham,
                lblStockCap, lblTonKho, pgbTonKho, lblSoLuongCap,
                btnTru1, txtSoLuong, btnCong, pnlDonGia, pnlThanhTien,
                btnThem, btnSua, btnLamMoi, btnXoa);

        donSachDuLieuXemThu(
                cboHoaDon, cboSanPham, tblChiTiet,
                lblTrangThai, lblThongTinPhu, lblSoDong, lblTonKho,
                lblTongSoLuong, lblTongTien,
                priceLabels.lblDonGiaVal, priceLabels.lblThanhTienVal,
                txtSoLuong, txtTimKiem);

        frame.setSize(1280, 720);
        frame.setMinimumSize(new Dimension(1120, 640));
        frame.setLocationRelativeTo(null);
        return priceLabels;
    }

    private static void donSachDuLieuXemThu(
            JComboBox<String> cboHoaDon,
            JComboBox<String> cboSanPham,
            JTable tblChiTiet,
            JLabel lblTrangThai,
            JLabel lblThongTinPhu,
            JLabel lblSoDong,
            JLabel lblTonKho,
            JLabel lblTongSoLuong,
            JLabel lblTongTien,
            JLabel lblDonGiaVal,
            JLabel lblThanhTienVal,
            JTextField txtSoLuong,
            JTextField txtTimKiem) {

        cboHoaDon.setModel(new DefaultComboBoxModel<>());
        cboSanPham.setModel(new DefaultComboBoxModel<>());
        ((DefaultTableModel) tblChiTiet.getModel()).setRowCount(0);

        capNhatBadgeTrangThai(lblTrangThai, "—");
        lblThongTinPhu.setText("Chưa chọn hóa đơn");
        lblSoDong.setText("0 dòng");
        lblTonKho.setText("—");
        lblTongSoLuong.setText("0 sản phẩm");
        lblTongTien.setText("0 đ");
        lblDonGiaVal.setText("0 đ");
        lblThanhTienVal.setText("0 đ");
        txtSoLuong.setText("1");
        txtTimKiem.setText("");
    }

    private static PriceLabels apDungGiaoDienFlatLaf(
            JFrame frame,
            JPanel pnlHeader,
            JPanel pnlLogo,
            JLabel lblTrangThai,
            JLabel lblListTitle,
            JLabel lblSoDong,
            JLabel lblEditorTitle,
            JTextField txtTimKiem,
            JComboBox<String> cboHoaDon,
            JComboBox<String> cboSanPham,
            JProgressBar pgbTonKho,
            JTextField txtSoLuong,
            JButton btnTru1,
            JButton btnCong,
            JPanel pnlDonGia,
            JPanel pnlThanhTien,
            JButton btnThem,
            JButton btnSua,
            JButton btnLamMoi,
            JButton btnXoa,
            JLabel lblCapTong,
            JScrollPane scrollPane,
            JTable tblChiTiet) {

        frame.getContentPane().setBackground(BG_CANVAS);

        pnlHeader.putClientProperty("FlatLaf.style",
                "arc: 22; background: #FFFFFF; border: 1,1,1,1,#E2E8F0,1,22");

        pnlLogo.setOpaque(true);
        pnlLogo.setBackground(PRIMARY);
        pnlLogo.putClientProperty("FlatLaf.style", "arc: 14; background: #2563EB");
        pnlLogo.setLayout(new GridBagLayout());
        pnlLogo.add(new JLabel(new VectorIcon(VectorIcon.Kind.INVOICE, Color.WHITE, 22)));

        lblTrangThai.setHorizontalAlignment(SwingConstants.CENTER);
        lblTrangThai.setIconTextGap(6);
        capNhatBadgeTrangThai(lblTrangThai, "—");

        lblListTitle.setIcon(new VectorIcon(VectorIcon.Kind.LIST, PRIMARY, 18));
        lblListTitle.setIconTextGap(8);
        lblSoDong.setForeground(TEXT_MUTED);
        lblEditorTitle.setIcon(new VectorIcon(VectorIcon.Kind.BOX, PRIMARY, 18));
        lblEditorTitle.setIconTextGap(8);

        txtTimKiem.putClientProperty("FlatLaf.style",
                "background: #F8FAFC; borderColor: #E2E8F0; focusedBorderColor: #93C5FD");
        txtTimKiem.putClientProperty("JTextField.placeholderText", "Tìm tên sản phẩm, size, màu...");
        txtTimKiem.putClientProperty("JTextField.leadingIcon",
                new VectorIcon(VectorIcon.Kind.SEARCH, TEXT_MUTED, 15));

        trangTriComboBox(cboHoaDon, true);
        trangTriComboBox(cboSanPham, false);

        pgbTonKho.setStringPainted(false);
        pgbTonKho.setValue(0);
        pgbTonKho.putClientProperty("FlatLaf.style",
                "arc: 999; background: #E2E8F0; foreground: #16A34A");

        txtSoLuong.putClientProperty("FlatLaf.style",
                "background: #F8FAFC; borderColor: #CBD5E1; focusedBorderColor: #93C5FD");
        styleStepperButton(btnTru1, VectorIcon.Kind.MINUS);
        styleStepperButton(btnCong, VectorIcon.Kind.PLUS);

        pnlDonGia.putClientProperty("FlatLaf.style",
                "arc: 16; background: #F8FAFC; border: 1,1,1,1,#E2E8F0,1,16");
        pnlDonGia.setLayout(new BorderLayout());
        JLabel lblDonGiaVal = dungTheGia(pnlDonGia, "Đơn giá", TEXT_MUTED, TEXT_PRIMARY);

        pnlThanhTien.putClientProperty("FlatLaf.style",
                "arc: 16; background: #EFF6FF; border: 1,1,1,1,#BFDBFE,1,16");
        pnlThanhTien.setLayout(new BorderLayout());
        JLabel lblThanhTienVal = dungTheGia(pnlThanhTien, "Thành tiền", PRIMARY, PRIMARY_DARK);

        styleActionButton(btnThem, VectorIcon.Kind.PLUS, Color.WHITE,
                "background: #2563EB; foreground: #FFFFFF; borderWidth: 0; "
              + "hoverBackground: #1D4ED8; pressedBackground: #1E40AF; font: bold");
        styleActionButton(btnSua, VectorIcon.Kind.EDIT, PRIMARY,
                "background: #EFF6FF; foreground: #2563EB; borderColor: #BFDBFE; "
              + "hoverBackground: #DBEAFE; font: bold");
        styleActionButton(btnLamMoi, VectorIcon.Kind.REFRESH, TEXT_SECONDARY,
                "background: #FFFFFF; foreground: #475569; borderColor: #CBD5E1; "
              + "hoverBackground: #F8FAFC; font: bold");
        styleActionButton(btnXoa, VectorIcon.Kind.TRASH, DANGER,
                "background: #FEF2F2; foreground: #B91C1C; borderColor: #FECACA; "
              + "hoverBackground: #FEE2E2; font: bold");

        lblCapTong.setIcon(new VectorIcon(VectorIcon.Kind.WALLET, PRIMARY, 18));
        lblCapTong.setIconTextGap(6);

        trangTriBang(scrollPane, tblChiTiet);
        return new PriceLabels(lblDonGiaVal, lblThanhTienVal);
    }

    private static void styleStepperButton(JButton btn, VectorIcon.Kind iconKind) {
        btn.setText("");
        btn.setIcon(new VectorIcon(iconKind, TEXT_PRIMARY, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("FlatLaf.style",
                "background: #FFFFFF; borderColor: #CBD5E1; hoverBackground: #F8FAFC");
    }

    private static void styleActionButton(JButton btn, VectorIcon.Kind iconKind, Color iconColor, String style) {
        btn.setIcon(new VectorIcon(iconKind, iconColor, 14));
        btn.setIconTextGap(7);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("FlatLaf.style", style);
    }

    private static JLabel dungTheGia(JPanel panel, String caption, Color capColor, Color valColor) {
        panel.removeAll();
        panel.setBorder(new EmptyBorder(10, 14, 10, 14));
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel lblCap = new JLabel(caption);
        lblCap.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblCap.setForeground(capColor);

        JLabel lblVal = new JLabel("0 đ");
        lblVal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblVal.setForeground(valColor);

        box.add(lblCap);
        box.add(Box.createVerticalStrut(4));
        box.add(lblVal);
        panel.add(box, BorderLayout.CENTER);
        return lblVal;
    }

    private static void trangTriBang(JScrollPane scrollPane, JTable tblChiTiet) {
        tblChiTiet.setShowVerticalLines(false);
        tblChiTiet.setShowHorizontalLines(true);
        tblChiTiet.setGridColor(new Color(0xF1F5F9));
        tblChiTiet.setRowHeight(46);
        tblChiTiet.setSelectionBackground(new Color(0xEFF6FF));
        tblChiTiet.setSelectionForeground(TEXT_PRIMARY);
        tblChiTiet.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblChiTiet.setFillsViewportHeight(true);

        JTableHeader header = tblChiTiet.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setForeground(TEXT_SECONDARY);
        header.setBackground(new Color(0xF8FAFC));
        header.setPreferredSize(new Dimension(0, 40));
        header.setReorderingAllowed(false);

        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_SOFT, 1, true));
        scrollPane.getViewport().setBackground(Color.WHITE);

        tblChiTiet.getColumnModel().getColumn(0).setPreferredWidth(68);
        tblChiTiet.getColumnModel().getColumn(1).setPreferredWidth(280);
        tblChiTiet.getColumnModel().getColumn(2).setPreferredWidth(80);
        tblChiTiet.getColumnModel().getColumn(3).setPreferredWidth(110);
        tblChiTiet.getColumnModel().getColumn(4).setPreferredWidth(120);

        tblChiTiet.getColumnModel().getColumn(0).setCellRenderer(new CellTextRenderer(SwingConstants.CENTER, TEXT_MUTED, false));
        tblChiTiet.getColumnModel().getColumn(1).setCellRenderer(new CellTextRenderer(SwingConstants.LEFT, TEXT_PRIMARY, true));
        tblChiTiet.getColumnModel().getColumn(2).setCellRenderer(new CellTextRenderer(SwingConstants.CENTER, TEXT_PRIMARY, true));
        tblChiTiet.getColumnModel().getColumn(3).setCellRenderer(new CellTextRenderer(SwingConstants.RIGHT, TEXT_SECONDARY, false));
        tblChiTiet.getColumnModel().getColumn(4).setCellRenderer(new CellTextRenderer(SwingConstants.RIGHT, PRIMARY_DARK, true));
    }

    private static void trangTriComboBox(JComboBox<String> cbo, boolean highlightBorder) {
        cbo.setOpaque(false);
        cbo.setBackground(Color.WHITE);
        cbo.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton btn = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(new Color(0x64748B));
                        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2;
                        g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                        g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                        g2.dispose();
                    }
                };
                btn.setContentAreaFilled(false);
                btn.setBorderPainted(false);
                btn.setFocusPainted(false);
                btn.setOpaque(false);
                return btn;
            }

            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = c.getWidth();
                int h = c.getHeight();
                int arc = 16;

                g2.setColor(highlightBorder || c.hasFocus() ? new Color(0xBFDBFE) : new Color(0xE2E8F0));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, arc + 2, arc + 2);

                g2.setColor(Color.WHITE);
                g2.fillRoundRect(2, 2, w - 5, h - 5, arc, arc);

                g2.setColor(new Color(0x94A3B8));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(2, 2, w - 5, h - 5, arc, arc);
                g2.dispose();
                super.paint(g, c);
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {}

            @Override
            public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
                // Tránh Swing tự đổi màu nền xanh / chữ trắng khi combobox có focus
                super.paintCurrentValue(g, bounds, false);
            }
        });
        cbo.setBorder(new EmptyBorder(4, 10, 4, 8));
        cbo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                lbl.setBorder(new EmptyBorder(6, 10, 6, 10));
                lbl.setForeground(TEXT_PRIMARY);
                if (index == -1) {
                    lbl.setOpaque(false);
                } else {
                    lbl.setOpaque(true);
                    lbl.setBackground(isSelected ? new Color(0xEFF6FF) : Color.WHITE);
                }
                return lbl;
            }
        });
    }

    private static void sapXepLaiViTri(
            JFrame frame,
            JPanel pnlHeader,
            JPanel pnlLogo,
            JLabel lblTitle,
            JLabel lblTrangThai,
            JLabel lblThongTinPhu,
            JComboBox<String> cboHoaDon,
            JPanel pnlLeftCard,
            JLabel lblListTitle,
            JLabel lblSoDong,
            JTextField txtTimKiem,
            JScrollPane scrollPane,
            JLabel lblTongSoLuong,
            JLabel lblCapTong,
            JLabel lblTongTien,
            JPanel pnlEditorCard,
            JLabel lblEditorTitle,
            JLabel lblSanPhamCap,
            JComboBox<String> cboSanPham,
            JLabel lblStockCap,
            JLabel lblTonKho,
            JProgressBar pgbTonKho,
            JLabel lblSoLuongCap,
            JButton btnTru1,
            JTextField txtSoLuong,
            JButton btnCong,
            JPanel pnlDonGia,
            JPanel pnlThanhTien,
            JButton btnThem,
            JButton btnSua,
            JButton btnLamMoi,
            JButton btnXoa) {

        pnlLeftCard.putClientProperty("FlatLaf.style",
                "arc: 22; background: #FFFFFF; border: 1,1,1,1,#E2E8F0,1,22");
        pnlEditorCard.putClientProperty("FlatLaf.style",
                "arc: 22; background: #FFFFFF; border: 1,1,1,1,#E2E8F0,1,22");

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(BG_CANVAS);
        root.setBorder(new EmptyBorder(14, 18, 14, 18));

        // Header
        pnlHeader.removeAll();
        pnlHeader.setLayout(new BorderLayout(16, 0));
        pnlHeader.setBorder(new EmptyBorder(12, 18, 12, 18));

        Dimension logoSize = new Dimension(46, 46);
        pnlLogo.setPreferredSize(logoSize);
        pnlLogo.setMinimumSize(logoSize);
        pnlLogo.setMaximumSize(logoSize);

        JPanel titleLine = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleLine.setOpaque(false);
        titleLine.add(lblTitle);
        titleLine.add(lblTrangThai);
        titleLine.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblThongTinPhu.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblThongTinPhu.setBorder(new EmptyBorder(3, 10, 0, 0));

        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.add(titleLine);
        titleStack.add(lblThongTinPhu);

        JPanel headerLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        headerLeft.setOpaque(false);
        headerLeft.add(pnlLogo);
        headerLeft.add(titleStack);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        headerRight.setOpaque(false);
        cboHoaDon.setPreferredSize(new Dimension(340, 38));
        headerRight.add(cboHoaDon);

        pnlHeader.add(headerLeft, BorderLayout.WEST);
        pnlHeader.add(headerRight, BorderLayout.EAST);
        root.add(pnlHeader, BorderLayout.NORTH);

        // Hai cột: bảng 65% — khu nhập 35%
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = 0;
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1.0;

        // Card trái
        pnlLeftCard.removeAll();
        pnlLeftCard.setLayout(new BorderLayout(0, 12));
        pnlLeftCard.setBorder(new EmptyBorder(16, 18, 14, 18));

        JPanel tblTop = new JPanel(new BorderLayout(12, 0));
        tblTop.setOpaque(false);
        JPanel tblTitleWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        tblTitleWrap.setOpaque(false);
        tblTitleWrap.add(lblListTitle);
        tblTitleWrap.add(lblSoDong);
        txtTimKiem.setPreferredSize(new Dimension(265, 36));
        tblTop.add(tblTitleWrap, BorderLayout.WEST);
        tblTop.add(txtTimKiem, BorderLayout.EAST);

        JPanel tblFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 4));
        tblFooter.setOpaque(false);
        tblFooter.add(lblTongSoLuong);
        tblFooter.add(lblCapTong);
        tblFooter.add(lblTongTien);

        pnlLeftCard.add(tblTop, BorderLayout.NORTH);
        pnlLeftCard.add(scrollPane, BorderLayout.CENTER);
        pnlLeftCard.add(tblFooter, BorderLayout.SOUTH);

        gc.gridx = 0;
        gc.weightx = 0.65;
        gc.insets = new Insets(0, 0, 0, 14);
        grid.add(pnlLeftCard, gc);

        // Card phải
        pnlEditorCard.removeAll();
        pnlEditorCard.setLayout(new BorderLayout());
        pnlEditorCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        pnlEditorCard.setPreferredSize(new Dimension(400, 0));

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        lblEditorTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblSanPhamCap.setAlignmentX(Component.LEFT_ALIGNMENT);
        cboSanPham.setAlignmentX(Component.LEFT_ALIGNMENT);
        cboSanPham.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        cboSanPham.setPreferredSize(new Dimension(0, 40));

        JPanel stockRow = new JPanel(new BorderLayout());
        stockRow.setOpaque(false);
        stockRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        stockRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        stockRow.add(lblStockCap, BorderLayout.WEST);
        stockRow.add(lblTonKho, BorderLayout.EAST);

        pgbTonKho.setAlignmentX(Component.LEFT_ALIGNMENT);
        pgbTonKho.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));
        pgbTonKho.setPreferredSize(new Dimension(0, 10));

        lblSoLuongCap.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel stepper = new JPanel(new BorderLayout(8, 0));
        stepper.setOpaque(false);
        stepper.setAlignmentX(Component.LEFT_ALIGNMENT);
        stepper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnTru1.setPreferredSize(new Dimension(44, 42));
        btnCong.setPreferredSize(new Dimension(44, 42));
        stepper.add(btnTru1, BorderLayout.WEST);
        stepper.add(txtSoLuong, BorderLayout.CENTER);
        stepper.add(btnCong, BorderLayout.EAST);

        JPanel priceRow = new JPanel(new GridLayout(1, 2, 12, 0));
        priceRow.setOpaque(false);
        priceRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        priceRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        priceRow.add(pnlDonGia);
        priceRow.add(pnlThanhTien);

        body.add(lblEditorTitle);
        body.add(Box.createVerticalStrut(18));
        body.add(lblSanPhamCap);
        body.add(Box.createVerticalStrut(8));
        body.add(cboSanPham);
        body.add(Box.createVerticalStrut(16));
        body.add(stockRow);
        body.add(Box.createVerticalStrut(8));
        body.add(pgbTonKho);
        body.add(Box.createVerticalStrut(20));
        body.add(lblSoLuongCap);
        body.add(Box.createVerticalStrut(8));
        body.add(stepper);
        body.add(Box.createVerticalStrut(18));
        body.add(priceRow);

        JPanel actions = new JPanel(new GridLayout(2, 2, 10, 10));
        actions.setOpaque(false);
        actions.setBorder(new EmptyBorder(16, 0, 0, 0));
        btnThem.setPreferredSize(new Dimension(0, 44));
        btnSua.setPreferredSize(new Dimension(0, 44));
        btnLamMoi.setPreferredSize(new Dimension(0, 42));
        btnXoa.setPreferredSize(new Dimension(0, 42));
        actions.add(btnThem);
        actions.add(btnSua);
        actions.add(btnLamMoi);
        actions.add(btnXoa);

        pnlEditorCard.add(body, BorderLayout.CENTER);
        pnlEditorCard.add(actions, BorderLayout.SOUTH);

        gc.gridx = 1;
        gc.weightx = 0.35;
        gc.insets = new Insets(0, 0, 0, 0);
        grid.add(pnlEditorCard, gc);

        root.add(grid, BorderLayout.CENTER);
        frame.setContentPane(root);
        frame.revalidate();
        frame.repaint();
    }

    private static class CellTextRenderer extends DefaultTableCellRenderer {
        private final int align;
        private final Color color;
        private final boolean bold;

        CellTextRenderer(int align, Color color, boolean bold) {
            this.align = align;
            this.color = color;
            this.bold = bold;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, false, row, column);
            lbl.setHorizontalAlignment(align);
            lbl.setForeground(color);
            lbl.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, 13));
            lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
            return lbl;
        }
    }

    private static class VectorIcon implements Icon {
        enum Kind { INVOICE, SEARCH, PLUS, MINUS, EDIT, TRASH, REFRESH, LIST, BOX, WALLET }

        private final Kind kind;
        private final Color color;
        private final int size;

        VectorIcon(Kind kind, Color color, int size) {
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
            g2.setStroke(new BasicStroke(Math.max(1.5f, size / 10f),
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.translate(x, y);
            int s = size;

            switch (kind) {
                case INVOICE:
                    g2.drawRoundRect(3, 2, s - 6, s - 4, 5, 5);
                    g2.drawLine(6, s / 3, s - 6, s / 3);
                    g2.drawLine(6, s / 2 + 1, s - 6, s / 2 + 1);
                    g2.drawLine(6, s - 6, s / 2 + 2, s - 6);
                    break;
                case SEARCH:
                    int r = s * 5 / 8;
                    g2.drawOval(2, 2, r, r);
                    g2.drawLine(r + 1, r + 1, s - 2, s - 2);
                    break;
                case PLUS:
                    g2.drawLine(s / 2, 3, s / 2, s - 3);
                    g2.drawLine(3, s / 2, s - 3, s / 2);
                    break;
                case MINUS:
                    g2.drawLine(3, s / 2, s - 3, s / 2);
                    break;
                case EDIT:
                    GeneralPath p = new GeneralPath();
                    p.moveTo(3, s - 3);
                    p.lineTo(4, s - 7);
                    p.lineTo(s - 6, 3);
                    p.lineTo(s - 3, 6);
                    p.lineTo(7, s - 4);
                    p.closePath();
                    g2.draw(p);
                    break;
                case TRASH:
                    g2.drawLine(2, 4, s - 2, 4);
                    g2.drawLine(s / 2 - 2, 2, s / 2 + 2, 2);
                    g2.drawRoundRect(4, 4, s - 8, s - 6, 3, 3);
                    g2.drawLine(s / 2, 7, s / 2, s - 5);
                    break;
                case REFRESH:
                    g2.draw(new Arc2D.Float(2, 2, s - 4, s - 4, 40, 275, Arc2D.OPEN));
                    g2.drawLine(s - 3, 3, s - 3, 7);
                    g2.drawLine(s - 3, 7, s - 7, 7);
                    break;
                case LIST:
                    for (int i = 0; i < 3; i++) {
                        int yy = 4 + i * (s - 8) / 2;
                        g2.fillOval(2, yy - 1, 2, 2);
                        g2.drawLine(6, yy, s - 2, yy);
                    }
                    break;
                case BOX:
                    g2.drawRoundRect(2, 5, s - 4, s - 7, 4, 4);
                    g2.drawLine(2, 8, s - 2, 8);
                    g2.drawLine(s / 2, 5, s / 2, s - 2);
                    break;
                case WALLET:
                    g2.drawRoundRect(2, 4, s - 4, s - 7, 5, 5);
                    g2.drawRoundRect(s / 2 + 1, s / 2 - 2, s / 2 - 2, 5, 3, 3);
                    g2.fillOval(s - 6, s / 2, 2, 2);
                    break;
            }
            g2.dispose();
        }
    }
}