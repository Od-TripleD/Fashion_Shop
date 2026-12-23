/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package shopquanao.ui;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import shopquanao.dao.ChiTietHoaDonDAO;
import shopquanao.dao.ChiTietHoaDonDAO.ChiTietRow;
import shopquanao.util.DBConnect;

/**
 *
 * @author TripleD
 */
public class FormChiTietHoaDon extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger
            .getLogger(FormChiTietHoaDon.class.getName());
    private static final DecimalFormat MONEY_FMT;
    static {
        DecimalFormatSymbols sym = new DecimalFormatSymbols(Locale.of("vi", "VN"));
        sym.setGroupingSeparator('.');
        MONEY_FMT = new DecimalFormat("#,###", sym);
    }

    private final ChiTietHoaDonDAO dao = new ChiTietHoaDonDAO();
    private final JLabel lblDonGiaVal;
    private final JLabel lblThanhTienVal;

    private final List<Object[]> dsHoaDon = new ArrayList<>(); // [maHD, hoTen, ngayLap, trangThai, tongTien]
    private final List<Object[]> dsSanPham = new ArrayList<>(); // [maSP, tenSP, size, mauSac, giaBan, soLuongTon]
    private List<ChiTietRow> displayedRows = new ArrayList<>();

    private Integer currentMaHD = null;
    private String currentTrangThai = "";
    private ChiTietRow selectedRow = null;
    private boolean isLoading = false;

    public FormChiTietHoaDon() {
        initComponents();

        FormChiTietHoaDonStyle.PriceLabels price = FormChiTietHoaDonStyle.apply(
                this,
                pnlHeader, pnlLogo, jLabel1, lblTrangThai, lblThongTinPhu, cboHoaDon,
                jPanel1, lblListTitle, lblSoDong, txtTimKiem, jScrollPane1, tblChiTiet,
                lblTongSoLuong, lblCapTong, lblTongTien,
                pnlEditorCard, lblEditorTitle, jLabel2, cboSanPham,
                lblStockCap, lblTonKho, pgbTonKho, jLabel3,
                btnTru1, txtSoLuong, btnCong, jPanel2, jPanel3,
                btnThem, btnSua, btnLamMoi, btnXoa);
        lblDonGiaVal = price.lblDonGiaVal;
        lblThanhTienVal = price.lblThanhTienVal;

        ganSuKien();
        loadComboBoxHoaDon(null);
        loadComboBoxSanPham(null);
        hienThiHoaDonDangChon();
    }

    // ===================== GẮN SỰ KIỆN =====================
    private void ganSuKien() {
        cboHoaDon.addActionListener(e -> {
            if (!isLoading) {
                hienThiHoaDonDangChon();
            }
        });

        cboSanPham.addActionListener(e -> {
            if (!isLoading) {
                capNhatThongTinSanPhamDangChon();
            }
        });

        btnThem.addActionListener(e -> xuLyThem());
        btnSua.addActionListener(e -> xuLySua());
        btnLamMoi.addActionListener(e -> xuLyLamMoi());

        tblChiTiet.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !isLoading) {
                chonDongTrongBang();
            }
        });

        // Tự tính lại Thành tiền khi gõ số lượng
        txtSoLuong.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                capNhatThanhTien();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                capNhatThanhTien();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                capNhatThanhTien();
            }
        });

        // Tìm kiếm ngay khi gõ từ khóa
        txtTimKiem.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                if (!isLoading)
                    taiBangChiTiet();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                if (!isLoading)
                    taiBangChiTiet();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                if (!isLoading)
                    taiBangChiTiet();
            }
        });
    }

    // ===================== NẠP DỮ LIỆU =====================
    private void loadComboBoxHoaDon(Integer keepMaHD) {
        isLoading = true;
        try {
            dsHoaDon.clear();
            DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
            String sql = """
                    SELECT h.MaHD, k.HoTen, h.NgayLap, h.TrangThai, h.TongTien
                    FROM HoaDon h
                    JOIN KhachHang k ON h.MaKH = k.MaKH
                    ORDER BY h.MaHD DESC
                    """;

            int selectIdx = -1;
            try (Connection conn = DBConnect.getConnection();
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int maHD = rs.getInt("MaHD");
                    String hoTen = rs.getString("HoTen");
                    String ngayLap = rs.getString("NgayLap");
                    String trangThai = rs.getString("TrangThai");
                    long tongTien = rs.getLong("TongTien");

                    dsHoaDon.add(new Object[] { maHD, hoTen, ngayLap, trangThai, tongTien });
                    model.addElement("HD" + maHD + " — " + hoTen + " (" + trangThai + ")");
                    if (keepMaHD != null && maHD == keepMaHD) {
                        selectIdx = dsHoaDon.size() - 1;
                    }
                }
            }
            cboHoaDon.setModel(model);
            if (!dsHoaDon.isEmpty()) {
                cboHoaDon.setSelectedIndex(selectIdx >= 0 ? selectIdx : 0);
            }
        } catch (Exception ex) {
            logger.log(java.util.logging.Level.SEVERE, "Lỗi tải danh sách hóa đơn", ex);
            JOptionPane.showMessageDialog(this, "Không tải được hóa đơn: " + ex.getMessage());
        } finally {
            isLoading = false;
        }
    }

    private void loadComboBoxSanPham(Integer keepMaSP) {
        isLoading = true;
        try {
            dsSanPham.clear();
            DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
            String sql = """
                    SELECT MaSP, TenSP, Size, MauSac, GiaBan, SoLuongTon
                    FROM SanPham
                    ORDER BY TenSP ASC
                    """;

            int selectIdx = -1;
            try (Connection conn = DBConnect.getConnection();
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int maSP = rs.getInt("MaSP");
                    String tenSP = rs.getString("TenSP");
                    String size = rs.getString("Size");
                    String mauSac = rs.getString("MauSac");
                    long giaBan = rs.getLong("GiaBan");
                    int ton = rs.getInt("SoLuongTon");

                    dsSanPham.add(new Object[] { maSP, tenSP, size, mauSac, giaBan, ton });
                    model.addElement(tenSP + " • " + size + " • " + mauSac + " (tồn: " + ton + ")");
                    if (keepMaSP != null && maSP == keepMaSP) {
                        selectIdx = dsSanPham.size() - 1;
                    }
                }
            }
            cboSanPham.setModel(model);
            if (!dsSanPham.isEmpty()) {
                cboSanPham.setSelectedIndex(selectIdx >= 0 ? selectIdx : 0);
            }
        } catch (Exception ex) {
            logger.log(java.util.logging.Level.SEVERE, "Lỗi tải danh sách sản phẩm", ex);
            JOptionPane.showMessageDialog(this, "Không tải được sản phẩm: " + ex.getMessage());
        } finally {
            isLoading = false;
        }
    }

    private void hienThiHoaDonDangChon() {
        int idx = cboHoaDon.getSelectedIndex();
        selectedRow = null;
        if (idx < 0 || idx >= dsHoaDon.size()) {
            currentMaHD = null;
            currentTrangThai = "";
            FormChiTietHoaDonStyle.capNhatBadgeTrangThai(lblTrangThai, "—");
            lblThongTinPhu.setText("Chưa chọn hóa đơn");
            ((DefaultTableModel) tblChiTiet.getModel()).setRowCount(0);
            lblSoDong.setText("0 dòng");
            lblTongSoLuong.setText("0 sản phẩm");
            lblTongTien.setText("0 đ");
            capNhatTrangThaiNut();
            return;
        }

        Object[] hd = dsHoaDon.get(idx);
        currentMaHD = (int) hd[0];
        String hoTen = (String) hd[1];
        String ngayLap = (String) hd[2];
        currentTrangThai = (String) hd[3];

        FormChiTietHoaDonStyle.capNhatBadgeTrangThai(lblTrangThai, currentTrangThai);
        lblThongTinPhu.setText("Khách hàng: " + hoTen + " • Ngày lập: " + ngayLap);

        taiBangChiTiet();
        capNhatThongTinSanPhamDangChon();
        capNhatTrangThaiNut();
    }

    private void taiBangChiTiet() {
        DefaultTableModel model = (DefaultTableModel) tblChiTiet.getModel();
        model.setRowCount(0);
        displayedRows.clear();

        if (currentMaHD == null) {
            return;
        }

        try {
            displayedRows = dao.getByHoaDon(currentMaHD, txtTimKiem.getText());
            int tongSL = 0;
            long tongTien = 0;

            for (ChiTietRow r : displayedRows) {
                long thanhTien = r.getThanhTien();
                tongSL += r.soLuong;
                tongTien += thanhTien;
                model.addRow(new Object[] {
                        "#" + r.maCT,
                        r.tenSP + " (" + r.size + " • " + r.mauSac + ")",
                        r.soLuong,
                        formatMoney(r.donGia),
                        formatMoney(thanhTien)
                });
            }

            lblSoDong.setText(displayedRows.size() + " dòng");
            lblTongSoLuong.setText(tongSL + " sản phẩm");
            lblTongTien.setText(formatMoney(tongTien));
        } catch (Exception ex) {
            logger.log(java.util.logging.Level.SEVERE, "Lỗi tải chi tiết hóa đơn", ex);
            JOptionPane.showMessageDialog(this, "Không tải được chi tiết hóa đơn: " + ex.getMessage());
        }
    }

    // ===================== XỬ LÝ FORM & NÚT BẤM =====================
    private void chonDongTrongBang() {
        int row = tblChiTiet.getSelectedRow();
        if (row < 0 || row >= displayedRows.size()) {
            selectedRow = null;
            capNhatTrangThaiNut();
            return;
        }

        selectedRow = displayedRows.get(row);
        int spIdx = timIndexSanPham(selectedRow.maSP);
        if (spIdx >= 0) {
            isLoading = true;
            cboSanPham.setSelectedIndex(spIdx);
            isLoading = false;
            int ton = (int) dsSanPham.get(spIdx)[5];
            FormChiTietHoaDonStyle.capNhatTonKho(lblTonKho, pgbTonKho, ton);
        }

        // Khi sửa, giữ nguyên DonGia gốc của dòng chi tiết
        lblDonGiaVal.setText(formatMoney(selectedRow.donGia));
        txtSoLuong.setText(String.valueOf(selectedRow.soLuong));
        capNhatThanhTien();
        capNhatTrangThaiNut();
    }

    private void capNhatThongTinSanPhamDangChon() {
        int idx = cboSanPham.getSelectedIndex();
        if (idx < 0 || idx >= dsSanPham.size()) {
            lblTonKho.setText("—");
            pgbTonKho.setValue(0);
            lblDonGiaVal.setText("0 đ");
            lblThanhTienVal.setText("0 đ");
            return;
        }

        Object[] sp = dsSanPham.get(idx);
        long giaBan = (long) sp[4];
        int ton = (int) sp[5];

        FormChiTietHoaDonStyle.capNhatTonKho(lblTonKho, pgbTonKho, ton);
        long donGiaHienThi = (selectedRow != null && selectedRow.maSP == (int) sp[0])
                ? selectedRow.donGia
                : giaBan;
        lblDonGiaVal.setText(formatMoney(donGiaHienThi));
        capNhatThanhTien();
    }

    private void capNhatThanhTien() {
        int sl = parseSoLuongKhongBaoLoi();
        long donGia = layDonGiaHienTai();
        lblThanhTienVal.setText(formatMoney(sl > 0 ? donGia * sl : 0));
    }

    private void capNhatTrangThaiNut() {
        boolean editable = "Chờ xử lý".equals(currentTrangThai) && currentMaHD != null;
        boolean dangChonDong = selectedRow != null;

        btnThem.setEnabled(editable && !dangChonDong);
        btnSua.setEnabled(editable && dangChonDong);
        btnXoa.setEnabled(editable && dangChonDong);
        btnCong.setEnabled(editable);
        btnTru1.setEnabled(editable);
        txtSoLuong.setEditable(editable);
        cboSanPham.setEnabled(editable && !dangChonDong); // Sửa không cho đổi sản phẩm
    }

    private void xuLyThem() {
        if (!kiemTraHoaDonChoXuLy()) {
            return;
        }
        int spIdx = cboSanPham.getSelectedIndex();
        if (spIdx < 0 || spIdx >= dsSanPham.size()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm.");
            return;
        }
        Integer soLuong = docSoLuongHopLe();
        if (soLuong == null) {
            return;
        }

        Object[] sp = dsSanPham.get(spIdx);
        int maSP = (int) sp[0];
        long giaBan = (long) sp[4];
        int tonKho = (int) sp[5];

        if (soLuong > tonKho) {
            JOptionPane.showMessageDialog(this,
                    "Số lượng vượt tồn kho hiện tại (" + tonKho + ").");
            return;
        }

        try {
            if (dao.daTonTaiTrongHoaDon(currentMaHD, maSP)) {
                JOptionPane.showMessageDialog(this,
                        "Sản phẩm đã có trong hóa đơn, hãy chọn dòng đó và dùng \"Cập nhật SL\".");
                return;
            }

            dao.themChiTiet(currentMaHD, maSP, soLuong, giaBan);
            napLaiSauThayDoi(maSP);
            JOptionPane.showMessageDialog(this, "Đã thêm sản phẩm vào hóa đơn.");
        } catch (Exception ex) {
            logger.log(java.util.logging.Level.SEVERE, "Lỗi thêm chi tiết hóa đơn", ex);
            JOptionPane.showMessageDialog(this, "Không thêm được: " + ex.getMessage());
        }
    }

    private void xuLySua() {
        if (!kiemTraHoaDonChoXuLy()) {
            return;
        }
        if (selectedRow == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng trong bảng để sửa.");
            return;
        }
        Integer soLuongMoi = docSoLuongHopLe();
        if (soLuongMoi == null) {
            return;
        }

        int chenh = soLuongMoi - selectedRow.soLuong;
        if (chenh == 0) {
            JOptionPane.showMessageDialog(this, "Số lượng không thay đổi.");
            return;
        }

        int spIdx = timIndexSanPham(selectedRow.maSP);
        int tonKho = spIdx >= 0 ? (int) dsSanPham.get(spIdx)[5] : 0;
        if (chenh > 0 && chenh > tonKho) {
            JOptionPane.showMessageDialog(this,
                    "Tồn kho hiện tại (" + tonKho + ") không đủ để tăng thêm " + chenh + ".");
            return;
        }

        try {
            dao.suaSoLuong(selectedRow.maCT, currentMaHD, selectedRow.maSP,
                    selectedRow.soLuong, soLuongMoi);
            napLaiSauThayDoi(selectedRow.maSP);
            JOptionPane.showMessageDialog(this, "Đã cập nhật số lượng.");
        } catch (Exception ex) {
            logger.log(java.util.logging.Level.SEVERE, "Lỗi sửa số lượng", ex);
            JOptionPane.showMessageDialog(this, "Không cập nhật được: " + ex.getMessage());
        }
    }

    private void xuLyXoa() {
        if (!kiemTraHoaDonChoXuLy()) {
            return;
        }
        if (selectedRow == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng trong bảng để xóa.");
            return;
        }

        int chon = JOptionPane.showConfirmDialog(
                this,
                "Xóa sản phẩm \"" + selectedRow.tenSP + "\" (SL: " + selectedRow.soLuong + ") khỏi hóa đơn?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION);
        if (chon != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int maSP = selectedRow.maSP;
            dao.xoaChiTiet(selectedRow.maCT, currentMaHD, maSP, selectedRow.soLuong);
            napLaiSauThayDoi(maSP);
            JOptionPane.showMessageDialog(this, "Đã xóa dòng và hoàn lại tồn kho.");
        } catch (Exception ex) {
            logger.log(java.util.logging.Level.SEVERE, "Lỗi xóa chi tiết hóa đơn", ex);
            JOptionPane.showMessageDialog(this, "Không xóa được: " + ex.getMessage());
        }
    }

    private void xuLyLamMoi() {
        selectedRow = null;
        isLoading = true;
        txtTimKiem.setText("");
        txtSoLuong.setText("1");
        tblChiTiet.clearSelection();
        isLoading = false;

        Integer keepHD = currentMaHD;
        int spIdx = cboSanPham.getSelectedIndex();
        Integer keepSP = (spIdx >= 0 && spIdx < dsSanPham.size()) ? (int) dsSanPham.get(spIdx)[0] : null;

        loadComboBoxHoaDon(keepHD);
        loadComboBoxSanPham(keepSP);
        hienThiHoaDonDangChon();
    }

    private void napLaiSauThayDoi(int keepMaSP) {
        selectedRow = null;
        isLoading = true;
        tblChiTiet.clearSelection();
        txtSoLuong.setText("1");
        isLoading = false;

        loadComboBoxHoaDon(currentMaHD);
        loadComboBoxSanPham(keepMaSP);
        hienThiHoaDonDangChon();
    }

    // ===================== HỖ TRỢ KIỂM TRA & FORMAT =====================
    private boolean kiemTraHoaDonChoXuLy() {
        if (currentMaHD == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn.");
            return false;
        }
        if (!"Chờ xử lý".equals(currentTrangThai)) {
            JOptionPane.showMessageDialog(this,
                    "Hóa đơn đang ở trạng thái \"" + currentTrangThai + "\", chỉ được xem.");
            return false;
        }
        return true;
    }

    private Integer docSoLuongHopLe() {
        String raw = txtSoLuong.getText().trim();
        try {
            int sl = Integer.parseInt(raw);
            if (sl <= 0) {
                JOptionPane.showMessageDialog(this, "Số lượng phải là số nguyên lớn hơn 0.");
                txtSoLuong.requestFocus();
                return null;
            }
            return sl;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Số lượng phải là số nguyên hợp lệ.");
            txtSoLuong.requestFocus();
            return null;
        }
    }

    private int parseSoLuongKhongBaoLoi() {
        try {
            int sl = Integer.parseInt(txtSoLuong.getText().trim());
            return Math.max(sl, 0);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private long layDonGiaHienTai() {
        if (selectedRow != null) {
            return selectedRow.donGia;
        }
        int idx = cboSanPham.getSelectedIndex();
        if (idx >= 0 && idx < dsSanPham.size()) {
            return (long) dsSanPham.get(idx)[4];
        }
        return 0;
    }

    private int timIndexSanPham(int maSP) {
        for (int i = 0; i < dsSanPham.size(); i++) {
            if ((int) dsSanPham.get(i)[0] == maSP) {
                return i;
            }
        }
        return -1;
    }

    private static String formatMoney(long amount) {
        return MONEY_FMT.format(amount) + " đ";
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated
    // Code">//GEN-BEGIN:initComponents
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
                        .addGap(0, 48, Short.MAX_VALUE));
        pnlLogoLayout.setVerticalGroup(
                pnlLogoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGap(0, 47, Short.MAX_VALUE));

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
        cboHoaDon.setModel(
                new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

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
                                .addComponent(pnlLogo, javax.swing.GroupLayout.PREFERRED_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jLabel1)
                                .addGap(50, 50, 50)
                                .addComponent(lblTrangThai)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 502,
                                        Short.MAX_VALUE)
                                .addComponent(cboHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 287,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(51, 51, 51)));
        pnlHeaderLayout.setVerticalGroup(
                pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlHeaderLayout.createSequentialGroup()
                                .addContainerGap(17, Short.MAX_VALUE)
                                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING,
                                                pnlHeaderLayout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                                        .addComponent(jLabel1)
                                                        .addComponent(lblTrangThai)
                                                        .addComponent(cboHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                36, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addComponent(pnlLogo, javax.swing.GroupLayout.Alignment.TRAILING,
                                                javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblThongTinPhu)
                                .addGap(14, 14, 14)));

        pnlLogo.getAccessibleContext().setAccessibleName("");

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        lblListTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblListTitle.setText("Danh sách sản phẩm");

        lblSoDong.setText("0 dòng");

        txtTimKiem.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtTimKiem.addActionListener(this::txtTimKiemActionPerformed);

        tblChiTiet.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblChiTiet.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][] {
                        { null, null, null, null, null },
                        { null, null, null, null, null },
                        { null, null, null, null, null },
                        { null, null, null, null, null }
                },
                new String[] {
                        "Mã CT", "Sản Phẩm", "Số lượng", "Đơn giá", "Thành tiền"
                }) {
            boolean[] canEdit = new boolean[] {
                    false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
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
                                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 681,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addGap(77, 77, 77)
                                                .addComponent(lblListTitle)
                                                .addGap(18, 18, 18)
                                                .addComponent(lblSoDong)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                                        javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addComponent(txtTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, 258,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(35, 35, 35))
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addComponent(lblTongSoLuong)
                                .addGap(30, 30, 30)
                                .addComponent(lblCapTong)
                                .addGap(110, 110, 110)
                                .addComponent(lblTongTien)
                                .addGap(81, 81, 81)));
        jPanel1Layout.setVerticalGroup(
                jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(lblListTitle)
                                        .addComponent(lblSoDong)
                                        .addComponent(txtTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, 36,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(28, 28, 28)
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 440,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(31, 31, 31)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(lblTongSoLuong)
                                        .addComponent(lblCapTong)
                                        .addComponent(lblTongTien))
                                .addContainerGap(21, Short.MAX_VALUE)));

        pnlEditorCard.setBackground(new java.awt.Color(255, 255, 255));

        lblEditorTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblEditorTitle.setForeground(new java.awt.Color(15, 23, 42));
        lblEditorTitle.setText("Thêm sản phẩm vào hóa đơn");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(71, 85, 105));
        jLabel2.setText("Sản phẩm");

        cboSanPham.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cboSanPham.setForeground(new java.awt.Color(15, 23, 42));
        cboSanPham.setModel(
                new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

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
                        .addGap(0, 209, Short.MAX_VALUE));
        jPanel2Layout.setVerticalGroup(
                jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGap(0, 67, Short.MAX_VALUE));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
                jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGap(0, 197, Short.MAX_VALUE));
        jPanel3Layout.setVerticalGroup(
                jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGap(0, 65, Short.MAX_VALUE));

        javax.swing.GroupLayout pnlEditorCardLayout = new javax.swing.GroupLayout(pnlEditorCard);
        pnlEditorCard.setLayout(pnlEditorCardLayout);
        pnlEditorCardLayout.setHorizontalGroup(
                pnlEditorCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(pnlEditorCardLayout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addGap(0, 0, Short.MAX_VALUE))
                        .addGroup(pnlEditorCardLayout.createSequentialGroup()
                                .addGroup(pnlEditorCardLayout
                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(pnlEditorCardLayout.createSequentialGroup()
                                                .addGap(88, 88, 88)
                                                .addComponent(lblEditorTitle))
                                        .addGroup(pnlEditorCardLayout.createSequentialGroup()
                                                .addGap(61, 61, 61)
                                                .addComponent(jLabel2))
                                        .addGroup(pnlEditorCardLayout.createSequentialGroup()
                                                .addGap(24, 24, 24)
                                                .addComponent(btnTru1, javax.swing.GroupLayout.PREFERRED_SIZE, 44,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(18, 18, 18)
                                                .addComponent(txtSoLuong, javax.swing.GroupLayout.PREFERRED_SIZE, 300,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(18, 18, 18)
                                                .addComponent(btnCong, javax.swing.GroupLayout.PREFERRED_SIZE, 44,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(pnlEditorCardLayout.createSequentialGroup()
                                                .addGap(60, 60, 60)
                                                .addGroup(pnlEditorCardLayout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                                        .addComponent(btnThem, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(btnLamMoi, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                150, javax.swing.GroupLayout.PREFERRED_SIZE))
                                                .addGap(47, 47, 47)
                                                .addGroup(pnlEditorCardLayout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                        .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(btnSua, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                150, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                        .addGroup(pnlEditorCardLayout.createSequentialGroup()
                                                .addGap(37, 37, 37)
                                                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(40, 40, 40)
                                                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(pnlEditorCardLayout
                                                .createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                                .addComponent(pgbTonKho, javax.swing.GroupLayout.Alignment.LEADING,
                                                        javax.swing.GroupLayout.DEFAULT_SIZE, 465, Short.MAX_VALUE)
                                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlEditorCardLayout
                                                        .createSequentialGroup()
                                                        .addComponent(lblStockCap)
                                                        .addPreferredGap(
                                                                javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                                                javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                        .addComponent(lblTonKho))
                                                .addComponent(cboSanPham, javax.swing.GroupLayout.Alignment.LEADING, 0,
                                                        javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
        pnlEditorCardLayout.setVerticalGroup(
                pnlEditorCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(pnlEditorCardLayout.createSequentialGroup()
                                .addGap(38, 38, 38)
                                .addComponent(lblEditorTitle)
                                .addGap(42, 42, 42)
                                .addComponent(jLabel2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cboSanPham, javax.swing.GroupLayout.PREFERRED_SIZE, 40,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(36, 36, 36)
                                .addGroup(pnlEditorCardLayout
                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(lblStockCap)
                                        .addComponent(lblTonKho))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(pgbTonKho, javax.swing.GroupLayout.PREFERRED_SIZE, 12,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(37, 37, 37)
                                .addComponent(jLabel3)
                                .addGap(29, 29, 29)
                                .addGroup(pnlEditorCardLayout
                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(txtSoLuong, javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(btnCong, javax.swing.GroupLayout.PREFERRED_SIZE, 42,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(btnTru1, javax.swing.GroupLayout.PREFERRED_SIZE, 42,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(pnlEditorCardLayout
                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(pnlEditorCardLayout.createSequentialGroup()
                                                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(18, 18, 18)
                                                .addGroup(pnlEditorCardLayout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                                        .addComponent(btnThem, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                44, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(btnSua, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                44, javax.swing.GroupLayout.PREFERRED_SIZE))
                                                .addGap(18, 18, 18)
                                                .addGroup(pnlEditorCardLayout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                                        .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                44, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(btnLamMoi, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                44, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(pnlEditorCard, javax.swing.GroupLayout.DEFAULT_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGap(22, 22, 22))
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addContainerGap(28, Short.MAX_VALUE)
                                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(27, 27, 27)));
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(27, 27, 27)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(layout.createSequentialGroup()
                                                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addContainerGap(39, Short.MAX_VALUE))
                                        .addComponent(pnlEditorCard, javax.swing.GroupLayout.DEFAULT_SIZE,
                                                javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtTimKiemActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_txtTimKiemActionPerformed
        taiBangChiTiet();
    }// GEN-LAST:event_txtTimKiemActionPerformed

    private void btnCongActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_btnCongActionPerformed
        int sl = parseSoLuongKhongBaoLoi();
        txtSoLuong.setText(String.valueOf(sl + 1));
    }// GEN-LAST:event_btnCongActionPerformed

    private void btnTru1ActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_btnTru1ActionPerformed
        int sl = parseSoLuongKhongBaoLoi();
        txtSoLuong.setText(String.valueOf(Math.max(1, sl - 1)));
    }// GEN-LAST:event_btnTru1ActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_btnXoaActionPerformed
        xuLyXoa();
    }// GEN-LAST:event_btnXoaActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        FormChiTietHoaDonStyle.setupFlatLaf(logger);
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
}// ạdsilajdklsjakdjsakljsd