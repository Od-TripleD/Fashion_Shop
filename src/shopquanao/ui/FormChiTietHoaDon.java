/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package shopquanao.ui;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.GeneralPath;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 *
 * @author TripleD
 */
public class FormChiTietHoaDon extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(FormChiTietHoaDon.class.getName());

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

    private static final DecimalFormat MONEY_FMT;
    static {
        DecimalFormatSymbols sym = new DecimalFormatSymbols(Locale.of("vi", "VN"));
        sym.setGroupingSeparator('.');
        MONEY_FMT = new DecimalFormat("#,###", sym);
    }

    private final Map<Integer, HoaDonItem> dsHoaDon = new LinkedHashMap<>();
    private final List<SanPhamItem> dsSanPham = new ArrayList<>();
    private final List<ChiTietItem> displayedRows = new ArrayList<>();
    private int nextMaCT = 25;
    private HoaDonItem currentHD;
    private ChiTietItem selectedCT;

    private JLabel lblDonGiaVal;
    private JLabel lblThanhTienVal;

    public FormChiTietHoaDon() {
        initComponents();
        khoiTaoDuLieuMau();
        apDungGiaoDienFlatLaf();
        sapXepLaiViTri();
        ganSuKienBoSung();

        if (cboHoaDon.getItemCount() > 0) {
            cboHoaDon.setSelectedIndex(0);
            chonHoaDon(timHoaDonDangChon());
        }

        setSize(1280, 720);
        setMinimumSize(new Dimension(1120, 640));
        setLocationRelativeTo(null);
    }

    private void apDungGiaoDienFlatLaf() {
        getContentPane().setBackground(BG_CANVAS);

        pnlHeader.putClientProperty("FlatLaf.style",
                "arc: 22; background: #FFFFFF; border: 1,1,1,1,#E2E8F0,1,22");
        jPanel1.putClientProperty("FlatLaf.style",
                "arc: 22; background: #FFFFFF; border: 1,1,1,1,#E2E8F0,1,22");
        pnlEditorCard.putClientProperty("FlatLaf.style",
                "arc: 22; background: #FFFFFF; border: 1,1,1,1,#E2E8F0,1,22");

        pnlLogo.putClientProperty("FlatLaf.style", "arc: 16; background: #2563EB");
        pnlLogo.setLayout(new GridBagLayout());
        pnlLogo.add(new JLabel(new VectorIcon(VectorIcon.Kind.INVOICE, Color.WHITE, 22)));

        lblTrangThai.setHorizontalAlignment(SwingConstants.CENTER);
        lblTrangThai.setIconTextGap(6);
        lblTrangThai.putClientProperty("FlatLaf.style",
                "arc: 999; background: #FEF3C7; foreground: #B45309; border: 5,12,5,12");

        lblListTitle.setIcon(new VectorIcon(VectorIcon.Kind.LIST, PRIMARY, 18));
        lblListTitle.setIconTextGap(8);
        lblSoDong.setForeground(TEXT_MUTED);
        lblEditorTitle.setIcon(new VectorIcon(VectorIcon.Kind.BOX, PRIMARY, 18));
        lblEditorTitle.setIconTextGap(8);

        txtTimKiem.putClientProperty("FlatLaf.style",
                "arc: 16; background: #F8FAFC; borderColor: #E2E8F0; focusedBorderColor: #93C5FD");
        txtTimKiem.putClientProperty("JTextField.placeholderText", "Tìm tên sản phẩm, size, màu...");
        txtTimKiem.putClientProperty("JTextField.leadingIcon",
                new VectorIcon(VectorIcon.Kind.SEARCH, TEXT_MUTED, 15));

        trangTriComboBox(cboHoaDon, true);
        cboHoaDon.setModel(new DefaultComboBoxModel<>(
                dsHoaDon.values().stream().map(HoaDonItem::toString).toArray(String[]::new)));

        trangTriComboBox(cboSanPham, false);
        cboSanPham.setModel(new DefaultComboBoxModel<>(
                dsSanPham.stream().map(SanPhamItem::toString).toArray(String[]::new)));

        pgbTonKho.setStringPainted(false);
        pgbTonKho.setMaximum(30);
        pgbTonKho.putClientProperty("FlatLaf.style",
                "arc: 999; background: #E2E8F0; foreground: #16A34A");

        txtSoLuong.putClientProperty("FlatLaf.style",
                "arc: 14; background: #F8FAFC; borderColor: #CBD5E1; focusedBorderColor: #93C5FD");
        btnTru1.setText("");
        btnTru1.setIcon(new VectorIcon(VectorIcon.Kind.MINUS, TEXT_PRIMARY, 14));
        btnTru1.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnTru1.putClientProperty("FlatLaf.style",
                "arc: 14; background: #FFFFFF; borderColor: #CBD5E1; hoverBackground: #F8FAFC");

        btnCong.setText("");
        btnCong.setIcon(new VectorIcon(VectorIcon.Kind.PLUS, TEXT_PRIMARY, 14));
        btnCong.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCong.putClientProperty("FlatLaf.style",
                "arc: 14; background: #FFFFFF; borderColor: #CBD5E1; hoverBackground: #F8FAFC");

        jPanel2.putClientProperty("FlatLaf.style",
                "arc: 16; background: #F8FAFC; border: 1,1,1,1,#E2E8F0,1,16");
        jPanel2.setLayout(new BorderLayout());
        lblDonGiaVal = dungTheGia(jPanel2, "Đơn giá", TEXT_MUTED, TEXT_PRIMARY);

        jPanel3.putClientProperty("FlatLaf.style",
                "arc: 16; background: #EFF6FF; border: 1,1,1,1,#BFDBFE,1,16");
        jPanel3.setLayout(new BorderLayout());
        lblThanhTienVal = dungTheGia(jPanel3, "Thành tiền", PRIMARY, PRIMARY_DARK);

        btnThem.setIcon(new VectorIcon(VectorIcon.Kind.PLUS, Color.WHITE, 14));
        btnThem.setIconTextGap(7);
        btnThem.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnThem.putClientProperty("FlatLaf.style",
                "arc: 16; background: #2563EB; foreground: #FFFFFF; borderWidth: 0; "
              + "hoverBackground: #1D4ED8; pressedBackground: #1E40AF; font: bold");

        btnSua.setIcon(new VectorIcon(VectorIcon.Kind.EDIT, PRIMARY, 14));
        btnSua.setIconTextGap(7);
        btnSua.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSua.putClientProperty("FlatLaf.style",
                "arc: 16; background: #EFF6FF; foreground: #2563EB; borderColor: #BFDBFE; "
              + "hoverBackground: #DBEAFE; font: bold");

        btnLamMoi.setIcon(new VectorIcon(VectorIcon.Kind.REFRESH, TEXT_SECONDARY, 14));
        btnLamMoi.setIconTextGap(7);
        btnLamMoi.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLamMoi.putClientProperty("FlatLaf.style",
                "arc: 16; background: #FFFFFF; foreground: #475569; borderColor: #CBD5E1; "
              + "hoverBackground: #F8FAFC; font: bold");

        btnXoa.setIcon(new VectorIcon(VectorIcon.Kind.TRASH, DANGER, 14));
        btnXoa.setIconTextGap(7);
        btnXoa.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnXoa.putClientProperty("FlatLaf.style",
                "arc: 16; background: #FEF2F2; foreground: #B91C1C; borderColor: #FECACA; "
              + "hoverBackground: #FEE2E2; font: bold");

        lblCapTong.setIcon(new VectorIcon(VectorIcon.Kind.WALLET, PRIMARY, 18));
        lblCapTong.setIconTextGap(6);

        trangTriBang();
    }
    
    private void sapXepLaiViTri() {
        // 1. Nền cửa sổ chính: chừa lề 14-18px đều 4 phía
        javax.swing.JPanel root = new javax.swing.JPanel(new BorderLayout(0, 14));
        root.setBackground(BG_CANVAS);
        root.setBorder(new EmptyBorder(14, 18, 14, 18));

        // 2. Header: Logo xanh + (Tiêu đề + Badge / Thông tin phụ) bên trái, ComboBox bên phải
        pnlHeader.removeAll();
        pnlHeader.setLayout(new BorderLayout(16, 0));
        pnlHeader.setBorder(new EmptyBorder(12, 18, 12, 18));

        pnlLogo.setOpaque(true);
        pnlLogo.setBackground(PRIMARY);
        pnlLogo.setPreferredSize(new Dimension(46, 46));
        pnlLogo.setMinimumSize(new Dimension(46, 46));
        pnlLogo.setMaximumSize(new Dimension(46, 46));
        pnlLogo.putClientProperty("FlatLaf.style", "arc: 14; background: #2563EB");

        javax.swing.JPanel titleLine = new javax.swing.JPanel(
                new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));
        titleLine.setOpaque(false);
        titleLine.add(jLabel1);
        titleLine.add(lblTrangThai);

        javax.swing.JPanel titleStack = new javax.swing.JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleLine.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblThongTinPhu.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblThongTinPhu.setBorder(new EmptyBorder(3, 10, 0, 0));
        titleStack.add(titleLine);
        titleStack.add(lblThongTinPhu);

        javax.swing.JPanel headerLeft = new javax.swing.JPanel(
                new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 12, 0));
        headerLeft.setOpaque(false);
        headerLeft.add(pnlLogo);
        headerLeft.add(titleStack);

        javax.swing.JPanel headerRight = new javax.swing.JPanel(
                new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 6));
        headerRight.setOpaque(false);
        cboHoaDon.setPreferredSize(new Dimension(300, 38));
        headerRight.add(cboHoaDon);

        pnlHeader.add(headerLeft, BorderLayout.WEST);
        pnlHeader.add(headerRight, BorderLayout.EAST);
        root.add(pnlHeader, BorderLayout.NORTH);

        // 3. Chia 2 cột cân đối: Bảng 65% — Nhập liệu 35%
        javax.swing.JPanel grid = new javax.swing.JPanel(new java.awt.GridBagLayout());
        grid.setOpaque(false);
        java.awt.GridBagConstraints gc = new java.awt.GridBagConstraints();
        gc.gridy = 0;
        gc.fill = java.awt.GridBagConstraints.BOTH;
        gc.weighty = 1.0;

        // ---- Card trái (jPanel1) ----
        jPanel1.removeAll();
        jPanel1.setLayout(new BorderLayout(0, 12));
        jPanel1.setBorder(new EmptyBorder(16, 18, 14, 18));

        javax.swing.JPanel tblTop = new javax.swing.JPanel(new BorderLayout(12, 0));
        tblTop.setOpaque(false);
        javax.swing.JPanel tblTitleWrap = new javax.swing.JPanel(
                new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 6));
        tblTitleWrap.setOpaque(false);
        tblTitleWrap.add(lblListTitle);
        tblTitleWrap.add(lblSoDong);
        txtTimKiem.setPreferredSize(new Dimension(265, 36));
        tblTop.add(tblTitleWrap, BorderLayout.WEST);
        tblTop.add(txtTimKiem, BorderLayout.EAST);

        javax.swing.JPanel tblFooter = new javax.swing.JPanel(
                new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 14, 4));
        tblFooter.setOpaque(false);
        tblFooter.add(lblTongSoLuong);
        tblFooter.add(lblCapTong);
        tblFooter.add(lblTongTien);

        jPanel1.add(tblTop, BorderLayout.NORTH);
        jPanel1.add(jScrollPane1, BorderLayout.CENTER);
        jPanel1.add(tblFooter, BorderLayout.SOUTH);

        gc.gridx = 0;
        gc.weightx = 0.65;
        gc.insets = new java.awt.Insets(0, 0, 0, 14);
        grid.add(jPanel1, gc);

        // ---- Card phải (pnlEditorCard) ----
        pnlEditorCard.removeAll();
        pnlEditorCard.setLayout(new BorderLayout());
        pnlEditorCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        pnlEditorCard.setPreferredSize(new Dimension(400, 0));

        javax.swing.JPanel body = new javax.swing.JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        lblEditorTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        jLabel2.setAlignmentX(Component.LEFT_ALIGNMENT);
        cboSanPham.setAlignmentX(Component.LEFT_ALIGNMENT);
        cboSanPham.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        cboSanPham.setPreferredSize(new Dimension(0, 40));

        javax.swing.JPanel stockRow = new javax.swing.JPanel(new BorderLayout());
        stockRow.setOpaque(false);
        stockRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        stockRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        stockRow.add(lblStockCap, BorderLayout.WEST);
        stockRow.add(lblTonKho, BorderLayout.EAST);

        pgbTonKho.setAlignmentX(Component.LEFT_ALIGNMENT);
        pgbTonKho.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));
        pgbTonKho.setPreferredSize(new Dimension(0, 10));

        jLabel3.setAlignmentX(Component.LEFT_ALIGNMENT);

        javax.swing.JPanel stepper = new javax.swing.JPanel(new BorderLayout(8, 0));
        stepper.setOpaque(false);
        stepper.setAlignmentX(Component.LEFT_ALIGNMENT);
        stepper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnTru1.setPreferredSize(new Dimension(44, 42));
        btnCong.setPreferredSize(new Dimension(44, 42));
        stepper.add(btnTru1, BorderLayout.WEST);
        stepper.add(txtSoLuong, BorderLayout.CENTER);
        stepper.add(btnCong, BorderLayout.EAST);

        javax.swing.JPanel priceRow = new javax.swing.JPanel(new java.awt.GridLayout(1, 2, 12, 0));
        priceRow.setOpaque(false);
        priceRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        priceRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        priceRow.add(jPanel2);
        priceRow.add(jPanel3);

        body.add(lblEditorTitle);
        body.add(Box.createVerticalStrut(18));
        body.add(jLabel2);
        body.add(Box.createVerticalStrut(8));
        body.add(cboSanPham);
        body.add(Box.createVerticalStrut(16));
        body.add(stockRow);
        body.add(Box.createVerticalStrut(8));
        body.add(pgbTonKho);
        body.add(Box.createVerticalStrut(20));
        body.add(jLabel3);
        body.add(Box.createVerticalStrut(8));
        body.add(stepper);
        body.add(Box.createVerticalStrut(18));
        body.add(priceRow);

        javax.swing.JPanel actions = new javax.swing.JPanel(new java.awt.GridLayout(2, 2, 10, 10));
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
        gc.insets = new java.awt.Insets(0, 0, 0, 0);
        grid.add(pnlEditorCard, gc);

        root.add(grid, BorderLayout.CENTER);
        setContentPane(root);
        revalidate();
        repaint();
    }

    private JLabel dungTheGia(javax.swing.JPanel panel, String caption, Color capColor, Color valColor) {
        panel.removeAll();
        panel.setBorder(new EmptyBorder(10, 14, 10, 14));
        javax.swing.JPanel box = new javax.swing.JPanel();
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

    private void trangTriBang() {
        tblChiTiet.setShowVerticalLines(false);
        tblChiTiet.setShowHorizontalLines(true);
        tblChiTiet.setGridColor(new Color(0xF1F5F9));
        tblChiTiet.setRowHeight(46);
        tblChiTiet.setSelectionBackground(new Color(0xEFF6FF));
        tblChiTiet.setSelectionForeground(TEXT_PRIMARY);
        tblChiTiet.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblChiTiet.setFillsViewportHeight(true);

        JTableHeader header = tblChiTiet.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setForeground(TEXT_SECONDARY);
        header.setBackground(new Color(0xF8FAFC));
        header.setPreferredSize(new Dimension(0, 40));
        header.setReorderingAllowed(false);

        jScrollPane1.setBorder(BorderFactory.createLineBorder(BORDER_SOFT, 1, true));
        jScrollPane1.getViewport().setBackground(Color.WHITE);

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

    private void trangTriComboBox(JComboBox<String> cbo, boolean isHoaDon) {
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

                g2.setColor(isHoaDon || c.hasFocus() ? new Color(0xBFDBFE) : new Color(0xE2E8F0));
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
            public void paintCurrentValueBackground(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {}
            
            @Override
            public void paintCurrentValue(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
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
                String text = value == null ? "" : value.toString();
                lbl.setBorder(new EmptyBorder(6, 10, 6, 10));
                lbl.setIconTextGap(8);
                Color dot = isHoaDon ? statusDotColor(text) : swatchColor(text);
                lbl.setIcon(new DotIcon(dot, 9));

                if (index == -1) {
                    // Ô đang hiển thị trên ComboBox: luôn chữ tối trên nền trắng
                    lbl.setOpaque(false);
                    lbl.setForeground(TEXT_PRIMARY);
                } else if (isSelected) {
                    // Dòng đang hover / chọn trong danh sách xổ xuống
                    lbl.setOpaque(true);
                    lbl.setBackground(new Color(0xEFF6FF));
                    lbl.setForeground(TEXT_PRIMARY);
                } else {
                    // Dòng bình thường trong danh sách xổ xuống
                    lbl.setOpaque(true);
                    lbl.setBackground(Color.WHITE);
                    lbl.setForeground(TEXT_PRIMARY);
                }
                return lbl;
            }
        });
    }

    private void khoiTaoDuLieuMau() {
        SanPhamItem sp1 = new SanPhamItem(1, "Áo thun basic cổ tròn", "M", "Trắng", 150_000, 18);
        SanPhamItem sp2 = new SanPhamItem(2, "Áo thun basic cổ tròn", "L", "Đen", 150_000, 20);
        SanPhamItem sp3 = new SanPhamItem(8, "Áo khoác jean", "L", "Xanh", 369_000, 15);
        SanPhamItem sp4 = new SanPhamItem(9, "Áo khoác bomber", "M", "Rêu", 399_000, 12);
        SanPhamItem sp5 = new SanPhamItem(10, "Áo hoodie nỉ bông", "XL", "Xám", 359_000, 8);
        SanPhamItem sp6 = new SanPhamItem(15, "Quần jean slim fit", "30", "Xanh đậm", 388_000, 14);
        dsSanPham.addAll(List.of(sp1, sp2, sp3, sp4, sp5, sp6));

        HoaDonItem hd8 = new HoaDonItem(8, "Bùi Thị Lan", "2026-11-18", "Chờ xử lý");
        hd8.chiTiets.add(new ChiTietItem(15, sp3, 1, 369_000));
        hd8.chiTiets.add(new ChiTietItem(16, sp2, 2, 150_000));

        HoaDonItem hd12 = new HoaDonItem(12, "Trần Thị Bình", "2026-12-10", "Chờ xử lý");
        hd12.chiTiets.add(new ChiTietItem(23, sp1, 1, 150_000));
        hd12.chiTiets.add(new ChiTietItem(24, sp6, 1, 388_000));

        HoaDonItem hd1 = new HoaDonItem(1, "Nguyễn Văn An", "2026-11-02", "Đã thanh toán");
        hd1.chiTiets.add(new ChiTietItem(1, sp4, 1, 399_000));
        hd1.chiTiets.add(new ChiTietItem(2, sp1, 1, 150_000));
        hd1.chiTiets.add(new ChiTietItem(3, sp2, 1, 80_000));

        HoaDonItem hd10 = new HoaDonItem(10, "Ngô Thanh Minh", "2026-11-25", "Đã hủy");
        hd10.chiTiets.add(new ChiTietItem(19, sp5, 1, 359_000));
        hd10.chiTiets.add(new ChiTietItem(20, sp1, 1, 80_000));

        dsHoaDon.put(hd8.maHD, hd8);
        dsHoaDon.put(hd12.maHD, hd12);
        dsHoaDon.put(hd1.maHD, hd1);
        dsHoaDon.put(hd10.maHD, hd10);
    }

    private void ganSuKienBoSung() {
        cboHoaDon.addActionListener(e -> chonHoaDon(timHoaDonDangChon()));
        cboSanPham.addActionListener(e -> capNhatPreviewGiaVaKho());

        txtSoLuong.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { capNhatPreviewGiaVaKho(); }
            @Override public void removeUpdate(DocumentEvent e) { capNhatPreviewGiaVaKho(); }
            @Override public void changedUpdate(DocumentEvent e) { capNhatPreviewGiaVaKho(); }
        });

        txtTimKiem.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { taiLaiBang(); }
            @Override public void removeUpdate(DocumentEvent e) { taiLaiBang(); }
            @Override public void changedUpdate(DocumentEvent e) { taiLaiBang(); }
        });

        btnThem.addActionListener(e -> themDong());
        btnSua.addActionListener(e -> suaSoLuong());
        btnLamMoi.addActionListener(e -> lamMoiForm());

        tblChiTiet.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblChiTiet.getSelectedRow();
                if (row >= 0 && row < displayedRows.size()) {
                    selectedCT = displayedRows.get(row);
                    int spIdx = dsSanPham.indexOf(selectedCT.sanPham);
                    if (spIdx >= 0) cboSanPham.setSelectedIndex(spIdx);
                    txtSoLuong.setText(String.valueOf(selectedCT.soLuong));
                    lblEditorTitle.setText("Sửa số lượng dòng #" + selectedCT.maCT);
                    capNhatTrangThaiNut();
                    capNhatPreviewGiaVaKho();
                }
            }
        });
    }

    private HoaDonItem timHoaDonDangChon() {
        int idx = cboHoaDon.getSelectedIndex();
        if (idx < 0) return null;
        return new ArrayList<>(dsHoaDon.values()).get(idx);
    }

    private SanPhamItem timSanPhamDangChon() {
        int idx = cboSanPham.getSelectedIndex();
        if (idx < 0 || idx >= dsSanPham.size()) return null;
        return dsSanPham.get(idx);
    }

    private boolean isEditableOrder() {
        return currentHD != null && "Chờ xử lý".equals(currentHD.trangThai);
    }

    private void chonHoaDon(HoaDonItem hd) {
        if (hd == null) return;
        currentHD = hd;
        selectedCT = null;

        lblThongTinPhu.setText("Khách hàng: " + hd.tenKH + "  •  Ngày lập: " + hd.ngayLap);
        lblTrangThai.setText(hd.trangThai);
        if ("Chờ xử lý".equals(hd.trangThai)) {
            lblTrangThai.setIcon(new DotIcon(WARNING, 8));
            lblTrangThai.putClientProperty("FlatLaf.style",
                    "arc: 999; background: #FEF3C7; foreground: #B45309; border: 5,12,5,12");
        } else if ("Đã thanh toán".equals(hd.trangThai)) {
            lblTrangThai.setIcon(new DotIcon(SUCCESS, 8));
            lblTrangThai.putClientProperty("FlatLaf.style",
                    "arc: 999; background: #DCFCE7; foreground: #15803D; border: 5,12,5,12");
        } else {
            lblTrangThai.setIcon(new DotIcon(DANGER, 8));
            lblTrangThai.putClientProperty("FlatLaf.style",
                    "arc: 999; background: #FEE2E2; foreground: #B91C1C; border: 5,12,5,12");
        }

        txtTimKiem.setText("");
        lamMoiForm();
        taiLaiBang();
    }

    private void taiLaiBang() {
        if (currentHD == null) return;
        String kw = txtTimKiem.getText().trim().toLowerCase(Locale.ROOT);
        DefaultTableModel model = (DefaultTableModel) tblChiTiet.getModel();
        model.setRowCount(0);
        displayedRows.clear();

        for (ChiTietItem ct : currentHD.chiTiets) {
            String full = (ct.sanPham.tenSP + " " + ct.sanPham.size + " " + ct.sanPham.mauSac)
                    .toLowerCase(Locale.ROOT);
            if (kw.isEmpty() || full.contains(kw)) {
                displayedRows.add(ct);
                model.addRow(new Object[]{
                    "#" + ct.maCT,
                    ct.sanPham.tenSP + " (" + ct.sanPham.size + " · " + ct.sanPham.mauSac + ")",
                    ct.soLuong,
                    formatMoney(ct.donGia),
                    formatMoney(ct.thanhTien())
                });
            }
        }
        lblSoDong.setText(displayedRows.size() + " dòng");

        long tong = 0;
        int tongSL = 0;
        for (ChiTietItem ct : currentHD.chiTiets) {
            tong += ct.thanhTien();
            tongSL += ct.soLuong;
        }
        lblTongSoLuong.setText(tongSL + " sản phẩm");
        lblTongTien.setText(formatMoney(tong));
    }

    private void lamMoiForm() {
        selectedCT = null;
        tblChiTiet.clearSelection();
        lblEditorTitle.setText("Thêm sản phẩm vào hóa đơn");
        txtSoLuong.setText("1");
        capNhatTrangThaiNut();
        capNhatPreviewGiaVaKho();
    }

    private void capNhatTrangThaiNut() {
        boolean editable = isEditableOrder();
        boolean hasSelection = selectedCT != null;
        cboSanPham.setEnabled(editable && !hasSelection);
        txtSoLuong.setEnabled(editable);
        btnTru1.setEnabled(editable);
        btnCong.setEnabled(editable);
        btnThem.setEnabled(editable && !hasSelection);
        btnSua.setEnabled(editable && hasSelection);
        btnXoa.setEnabled(editable && hasSelection);
    }

    private void capNhatPreviewGiaVaKho() {
        SanPhamItem sp = timSanPhamDangChon();
        if (sp == null) return;
        int sl = parseSoLuong();
        long donGia = selectedCT != null ? selectedCT.donGia : sp.giaBan;
        long thanhTien = sl > 0 ? donGia * sl : 0;

        lblDonGiaVal.setText(formatMoney(donGia));
        lblThanhTienVal.setText(formatMoney(thanhTien));

        pgbTonKho.setValue(Math.min(pgbTonKho.getMaximum(), sp.soLuongTon));
        if (sp.soLuongTon < 10) {
            lblTonKho.setForeground(DANGER);
            lblTonKho.setText(sp.soLuongTon + " (sắp hết)");
            pgbTonKho.putClientProperty("FlatLaf.style",
                    "arc: 999; background: #E2E8F0; foreground: #DC2626");
        } else if (sp.soLuongTon < 16) {
            lblTonKho.setForeground(WARNING);
            lblTonKho.setText(sp.soLuongTon + " sẵn có");
            pgbTonKho.putClientProperty("FlatLaf.style",
                    "arc: 999; background: #E2E8F0; foreground: #D97706");
        } else {
            lblTonKho.setForeground(SUCCESS);
            lblTonKho.setText(sp.soLuongTon + " sẵn có");
            pgbTonKho.putClientProperty("FlatLaf.style",
                    "arc: 999; background: #E2E8F0; foreground: #16A34A");
        }
    }

    private void themDong() {
        if (!isEditableOrder()) return;
        SanPhamItem sp = timSanPhamDangChon();
        if (sp == null) return;
        int sl = parseSoLuong();
        if (sl <= 0) {
            JOptionPane.showMessageDialog(this, "Số lượng phải là số nguyên lớn hơn 0.");
            return;
        }
        for (ChiTietItem ct : currentHD.chiTiets) {
            if (ct.sanPham.maSP == sp.maSP) {
                JOptionPane.showMessageDialog(this, "Sản phẩm đã có trong hóa đơn, hãy dùng Cập nhật SL.");
                return;
            }
        }
        if (sl > sp.soLuongTon) {
            JOptionPane.showMessageDialog(this, "Vượt tồn kho! Chỉ còn " + sp.soLuongTon + " sản phẩm.");
            return;
        }
        sp.soLuongTon -= sl;
        currentHD.chiTiets.add(new ChiTietItem(nextMaCT++, sp, sl, sp.giaBan));
        capNhatModelSanPham(sp);
        taiLaiBang();
        lamMoiForm();
    }

    private void suaSoLuong() {
        if (!isEditableOrder() || selectedCT == null) return;
        int slMoi = parseSoLuong();
        if (slMoi <= 0) {
            JOptionPane.showMessageDialog(this, "Số lượng phải là số nguyên lớn hơn 0.");
            return;
        }
        int chenh = slMoi - selectedCT.soLuong;
        if (chenh > 0 && chenh > selectedCT.sanPham.soLuongTon) {
            JOptionPane.showMessageDialog(this, "Không đủ tồn kho để tăng thêm " + chenh + " cái.");
            return;
        }
        selectedCT.sanPham.soLuongTon -= chenh;
        selectedCT.soLuong = slMoi;
        capNhatModelSanPham(selectedCT.sanPham);
        taiLaiBang();
        lamMoiForm();
    }

    private void xoaDong() {
        if (!isEditableOrder() || selectedCT == null) return;
        int chon = JOptionPane.showConfirmDialog(this,
                "Xóa \"" + selectedCT.sanPham.tenSP + "\" khỏi hóa đơn HD" + currentHD.maHD + "?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (chon != JOptionPane.YES_OPTION) return;
        selectedCT.sanPham.soLuongTon += selectedCT.soLuong;
        SanPhamItem sp = selectedCT.sanPham;
        currentHD.chiTiets.remove(selectedCT);
        capNhatModelSanPham(sp);
        taiLaiBang();
        lamMoiForm();
    }

    private void capNhatModelSanPham(SanPhamItem keep) {
        int idx = dsSanPham.indexOf(keep);
        cboSanPham.setModel(new DefaultComboBoxModel<>(
                dsSanPham.stream().map(SanPhamItem::toString).toArray(String[]::new)));
        if (idx >= 0) cboSanPham.setSelectedIndex(idx);
    }

    private int parseSoLuong() {
        try {
            return Integer.parseInt(txtSoLuong.getText().trim());
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private static String formatMoney(long value) {
        return MONEY_FMT.format(value) + " đ";
    }

    private static Color statusDotColor(String text) {
        if (text.contains("Đã thanh toán")) return SUCCESS;
        if (text.contains("Đã hủy")) return DANGER;
        return WARNING;
    }

    private static Color swatchColor(String text) {
        String m = text.toLowerCase(Locale.ROOT);
        if (m.contains("trắng")) return new Color(0xE2E8F0);
        if (m.contains("đen")) return new Color(0x1E293B);
        if (m.contains("xanh đậm")) return new Color(0x1E3A8A);
        if (m.contains("xanh")) return new Color(0x2563EB);
        if (m.contains("rêu")) return new Color(0x4D7C0F);
        if (m.contains("xám")) return new Color(0x94A3B8);
        return new Color(0xA855F7);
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

    private static class DotIcon implements Icon {
        private final Color color;
        private final int size;

        DotIcon(Color color, int size) {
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
            g2.fillOval(x, y, size, size);
            g2.dispose();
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
            float stroke = Math.max(1.5f, size / 10f);
            g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.translate(x, y);
            int s = size;

            switch (kind) {
                case INVOICE -> {
                    g2.drawRoundRect(3, 2, s - 6, s - 4, 5, 5);
                    g2.drawLine(6, s / 3, s - 6, s / 3);
                    g2.drawLine(6, s / 2 + 1, s - 6, s / 2 + 1);
                    g2.drawLine(6, s - 6, s / 2 + 2, s - 6);
                }
                case SEARCH -> {
                    int r = s * 5 / 8;
                    g2.drawOval(2, 2, r, r);
                    g2.drawLine(r + 1, r + 1, s - 2, s - 2);
                }
                case PLUS -> {
                    g2.drawLine(s / 2, 3, s / 2, s - 3);
                    g2.drawLine(3, s / 2, s - 3, s / 2);
                }
                case MINUS -> g2.drawLine(3, s / 2, s - 3, s / 2);
                case EDIT -> {
                    GeneralPath p = new GeneralPath();
                    p.moveTo(3, s - 3);
                    p.lineTo(4, s - 7);
                    p.lineTo(s - 6, 3);
                    p.lineTo(s - 3, 6);
                    p.lineTo(7, s - 4);
                    p.closePath();
                    g2.draw(p);
                }
                case TRASH -> {
                    g2.drawLine(2, 4, s - 2, 4);
                    g2.drawLine(s / 2 - 2, 2, s / 2 + 2, 2);
                    g2.drawRoundRect(4, 4, s - 8, s - 6, 3, 3);
                    g2.drawLine(s / 2, 7, s / 2, s - 5);
                }
                case REFRESH -> {
                    g2.draw(new Arc2D.Float(2, 2, s - 4, s - 4, 40, 275, Arc2D.OPEN));
                    g2.drawLine(s - 3, 3, s - 3, 7);
                    g2.drawLine(s - 3, 7, s - 7, 7);
                }
                case LIST -> {
                    for (int i = 0; i < 3; i++) {
                        int yy = 4 + i * (s - 8) / 2;
                        g2.fillOval(2, yy - 1, 2, 2);
                        g2.drawLine(6, yy, s - 2, yy);
                    }
                }
                case BOX -> {
                    g2.drawRoundRect(2, 5, s - 4, s - 7, 4, 4);
                    g2.drawLine(2, 8, s - 2, 8);
                    g2.drawLine(s / 2, 5, s / 2, s - 2);
                }
                case WALLET -> {
                    g2.drawRoundRect(2, 4, s - 4, s - 7, 5, 5);
                    g2.drawRoundRect(s / 2 + 1, s / 2 - 2, s / 2 - 2, 5, 3, 3);
                    g2.fillOval(s - 6, s / 2, 2, 2);
                }
            }
            g2.dispose();
        }
    }

    private static class SanPhamItem {
        final int maSP;
        final String tenSP;
        final String size;
        final String mauSac;
        final long giaBan;
        int soLuongTon;

        SanPhamItem(int maSP, String tenSP, String size, String mauSac, long giaBan, int soLuongTon) {
            this.maSP = maSP;
            this.tenSP = tenSP;
            this.size = size;
            this.mauSac = mauSac;
            this.giaBan = giaBan;
            this.soLuongTon = soLuongTon;
        }

        @Override public String toString() {
            return tenSP + " • " + size + " • " + mauSac + " (tồn: " + soLuongTon + ")";
        }
    }

    private static class ChiTietItem {
        final int maCT;
        final SanPhamItem sanPham;
        int soLuong;
        final long donGia;

        ChiTietItem(int maCT, SanPhamItem sanPham, int soLuong, long donGia) {
            this.maCT = maCT;
            this.sanPham = sanPham;
            this.soLuong = soLuong;
            this.donGia = donGia;
        }

        long thanhTien() { return donGia * soLuong; }
    }

    private static class HoaDonItem {
        final int maHD;
        final String tenKH;
        final String ngayLap;
        final String trangThai;
        final List<ChiTietItem> chiTiets = new ArrayList<>();

        HoaDonItem(int maHD, String tenKH, String ngayLap, String trangThai) {
            this.maHD = maHD;
            this.tenKH = tenKH;
            this.ngayLap = ngayLap;
            this.trangThai = trangThai;
        }

        @Override public String toString() {
            return "HD" + maHD + " — " + tenKH + " (" + trangThai + ")";
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        pnlLogo = new javax.swing.JPanel();
        lblTrangThai = new javax.swing.JLabel();
        lblThongTinPhu = new javax.swing.JLabel();
        cboHoaDon = new javax.swing.JComboBox<>();
        jPanel1 = new javax.swing.JPanel();
        lblListTitle = new javax.swing.JLabel();
        lblSoDong = new javax.swing.JLabel();
        txtTimKiem = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblChiTiet = new javax.swing.JTable();
        lblTongSoLuong = new javax.swing.JLabel();
        lblCapTong = new javax.swing.JLabel();
        lblTongTien = new javax.swing.JLabel();
        pnlEditorCard = new javax.swing.JPanel();
        lblEditorTitle = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        cboSanPham = new javax.swing.JComboBox<>();
        lblStockCap = new javax.swing.JLabel();
        lblTonKho = new javax.swing.JLabel();
        pgbTonKho = new javax.swing.JProgressBar();
        jLabel3 = new javax.swing.JLabel();
        btnCong = new javax.swing.JButton();
        btnTru1 = new javax.swing.JButton();
        txtSoLuong = new javax.swing.JTextField();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Quản lý chi tiết hóa đơn");

        pnlHeader.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 19)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(15, 23, 42));
        jLabel1.setText("Chi tiết hóa đơn");

        pnlLogo.setBackground(new java.awt.Color(37, 99, 235));

        javax.swing.GroupLayout pnlLogoLayout = new javax.swing.GroupLayout(pnlLogo);
        pnlLogo.setLayout(pnlLogoLayout);
        pnlLogoLayout.setHorizontalGroup(
            pnlLogoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 48, Short.MAX_VALUE)
        );
        pnlLogoLayout.setVerticalGroup(
            pnlLogoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 47, Short.MAX_VALUE)
        );

        lblTrangThai.setBackground(new java.awt.Color(254, 243, 199));
        lblTrangThai.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTrangThai.setForeground(new java.awt.Color(180, 83, 9));
        lblTrangThai.setText("Chờ xử lý");
        lblTrangThai.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 12));
        lblTrangThai.setOpaque(true);

        lblThongTinPhu.setForeground(new java.awt.Color(71, 85, 105));
        lblThongTinPhu.setText("Khách hàng: Bùi Thị Lan • Ngày lập: 2026-11-18");

        cboHoaDon.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        cboHoaDon.setForeground(new java.awt.Color(15, 23, 42));
        cboHoaDon.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(279, 279, 279)
                .addComponent(lblThongTinPhu)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(81, 81, 81)
                .addComponent(pnlLogo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel1)
                .addGap(50, 50, 50)
                .addComponent(lblTrangThai)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 502, Short.MAX_VALUE)
                .addComponent(cboHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 287, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(51, 51, 51))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlHeaderLayout.createSequentialGroup()
                .addContainerGap(17, Short.MAX_VALUE)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel1)
                        .addComponent(lblTrangThai)
                        .addComponent(cboHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(pnlLogo, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblThongTinPhu)
                .addGap(14, 14, 14))
        );

        pnlLogo.getAccessibleContext().setAccessibleName("");

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        lblListTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblListTitle.setText("Danh sách sản phẩm");

        lblSoDong.setText("0 dòng");

        txtTimKiem.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtTimKiem.addActionListener(this::txtTimKiemActionPerformed);

        tblChiTiet.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblChiTiet.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Mã CT", "Sản Phẩm", "Số lượng", "Đơn giá", "Thành tiền"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblChiTiet.setRowHeight(42);
        jScrollPane1.setViewportView(tblChiTiet);
        if (tblChiTiet.getColumnModel().getColumnCount() > 0) {
            tblChiTiet.getColumnModel().getColumn(0).setResizable(false);
            tblChiTiet.getColumnModel().getColumn(1).setResizable(false);
            tblChiTiet.getColumnModel().getColumn(2).setResizable(false);
            tblChiTiet.getColumnModel().getColumn(3).setResizable(false);
            tblChiTiet.getColumnModel().getColumn(4).setResizable(false);
        }

        lblTongSoLuong.setForeground(new java.awt.Color(71, 85, 105));
        lblTongSoLuong.setText("0 sản phẩm");

        lblCapTong.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblCapTong.setForeground(new java.awt.Color(71, 85, 105));
        lblCapTong.setText("Tổng tiền:");

        lblTongTien.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTongTien.setForeground(new java.awt.Color(37, 99, 235));
        lblTongTien.setText("0 đ");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap(17, Short.MAX_VALUE)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 681, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(77, 77, 77)
                        .addComponent(lblListTitle)
                        .addGap(18, 18, 18)
                        .addComponent(lblSoDong)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(txtTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, 258, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(35, 35, 35))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(lblTongSoLuong)
                .addGap(30, 30, 30)
                .addComponent(lblCapTong)
                .addGap(110, 110, 110)
                .addComponent(lblTongTien)
                .addGap(81, 81, 81))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblListTitle)
                    .addComponent(lblSoDong)
                    .addComponent(txtTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(28, 28, 28)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 440, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(31, 31, 31)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTongSoLuong)
                    .addComponent(lblCapTong)
                    .addComponent(lblTongTien))
                .addContainerGap(21, Short.MAX_VALUE))
        );

        pnlEditorCard.setBackground(new java.awt.Color(255, 255, 255));

        lblEditorTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblEditorTitle.setForeground(new java.awt.Color(15, 23, 42));
        lblEditorTitle.setText("Thêm sản phẩm vào hóa đơn");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(71, 85, 105));
        jLabel2.setText("Sản phẩm");

        cboSanPham.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cboSanPham.setForeground(new java.awt.Color(15, 23, 42));
        cboSanPham.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblStockCap.setForeground(new java.awt.Color(71, 85, 105));
        lblStockCap.setText("Tồn kho hiện tại:");

        lblTonKho.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTonKho.setForeground(new java.awt.Color(21, 128, 61));
        lblTonKho.setText("15 sẵn có");

        pgbTonKho.setForeground(new java.awt.Color(22, 163, 74));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(71, 85, 105));
        jLabel3.setText("Số lượng");

        btnCong.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnCong.setForeground(new java.awt.Color(15, 23, 42));
        btnCong.setText("+");
        btnCong.addActionListener(this::btnCongActionPerformed);

        btnTru1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnTru1.setForeground(new java.awt.Color(15, 23, 42));
        btnTru1.setText("-");
        btnTru1.addActionListener(this::btnTru1ActionPerformed);

        txtSoLuong.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        txtSoLuong.setForeground(new java.awt.Color(15, 23, 42));
        txtSoLuong.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtSoLuong.setText("1");

        btnThem.setBackground(new java.awt.Color(37, 99, 235));
        btnThem.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnThem.setForeground(new java.awt.Color(255, 255, 255));
        btnThem.setText("Thêm dòng");

        btnSua.setBackground(new java.awt.Color(239, 246, 255));
        btnSua.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSua.setForeground(new java.awt.Color(37, 99, 235));
        btnSua.setText("Cập nhật SL");

        btnXoa.setBackground(new java.awt.Color(254, 242, 242));
        btnXoa.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnXoa.setForeground(new java.awt.Color(185, 28, 28));
        btnXoa.setText("Xóa dòng");
        btnXoa.addActionListener(this::btnXoaActionPerformed);

        btnLamMoi.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnLamMoi.setForeground(new java.awt.Color(71, 85, 105));
        btnLamMoi.setText("Làm mới");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 209, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 67, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 197, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 65, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout pnlEditorCardLayout = new javax.swing.GroupLayout(pnlEditorCard);
        pnlEditorCard.setLayout(pnlEditorCardLayout);
        pnlEditorCardLayout.setHorizontalGroup(
            pnlEditorCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEditorCardLayout.createSequentialGroup()
                .addComponent(jLabel3)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(pnlEditorCardLayout.createSequentialGroup()
                .addGroup(pnlEditorCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlEditorCardLayout.createSequentialGroup()
                        .addGap(88, 88, 88)
                        .addComponent(lblEditorTitle))
                    .addGroup(pnlEditorCardLayout.createSequentialGroup()
                        .addGap(61, 61, 61)
                        .addComponent(jLabel2))
                    .addGroup(pnlEditorCardLayout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(btnTru1, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(txtSoLuong, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnCong, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlEditorCardLayout.createSequentialGroup()
                        .addGap(60, 60, 60)
                        .addGroup(pnlEditorCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnThem, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnLamMoi, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(47, 47, 47)
                        .addGroup(pnlEditorCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnSua, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(pnlEditorCardLayout.createSequentialGroup()
                        .addGap(37, 37, 37)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(40, 40, 40)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlEditorCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(pgbTonKho, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 465, Short.MAX_VALUE)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlEditorCardLayout.createSequentialGroup()
                            .addComponent(lblStockCap)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblTonKho))
                        .addComponent(cboSanPham, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlEditorCardLayout.setVerticalGroup(
            pnlEditorCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEditorCardLayout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addComponent(lblEditorTitle)
                .addGap(42, 42, 42)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(cboSanPham, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(36, 36, 36)
                .addGroup(pnlEditorCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblStockCap)
                    .addComponent(lblTonKho))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(pgbTonKho, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(37, 37, 37)
                .addComponent(jLabel3)
                .addGap(29, 29, 29)
                .addGroup(pnlEditorCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtSoLuong, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCong, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTru1, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlEditorCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlEditorCardLayout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(pnlEditorCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnThem, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnSua, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(pnlEditorCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnLamMoi, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(pnlEditorCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(22, 22, 22))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(28, Short.MAX_VALUE)
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(39, Short.MAX_VALUE))
                    .addComponent(pnlEditorCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtTimKiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTimKiemActionPerformed
        taiLaiBang();
    }//GEN-LAST:event_txtTimKiemActionPerformed

    private void btnCongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCongActionPerformed
        int val = parseSoLuong();
        if (val <= 0) val = 0;
        txtSoLuong.setText(String.valueOf(val + 1));
    }//GEN-LAST:event_btnCongActionPerformed

    private void btnTru1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTru1ActionPerformed
        int val = parseSoLuong();
        if (val <= 1) val = 1;
        else val--;
        txtSoLuong.setText(String.valueOf(val));
    }//GEN-LAST:event_btnTru1ActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        xoaDong();
    }//GEN-LAST:event_btnXoaActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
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
            logger.log(java.util.logging.Level.INFO, "Chưa thêm FlatLaf JAR, dùng giao diện mặc định.");
        }

        java.awt.EventQueue.invokeLater(() -> new FormChiTietHoaDon().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCong;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTru1;
    private javax.swing.JButton btnXoa;
    private javax.swing.JComboBox<String> cboHoaDon;
    private javax.swing.JComboBox<String> cboSanPham;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCapTong;
    private javax.swing.JLabel lblEditorTitle;
    private javax.swing.JLabel lblListTitle;
    private javax.swing.JLabel lblSoDong;
    private javax.swing.JLabel lblStockCap;
    private javax.swing.JLabel lblThongTinPhu;
    private javax.swing.JLabel lblTonKho;
    private javax.swing.JLabel lblTongSoLuong;
    private javax.swing.JLabel lblTongTien;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JProgressBar pgbTonKho;
    private javax.swing.JPanel pnlEditorCard;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlLogo;
    private javax.swing.JTable tblChiTiet;
    private javax.swing.JTextField txtSoLuong;
    private javax.swing.JTextField txtTimKiem;
    // End of variables declaration//GEN-END:variables
}
