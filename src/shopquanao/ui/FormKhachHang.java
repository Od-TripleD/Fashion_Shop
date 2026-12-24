package shopquanao.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;
import shopquanao.dao.KhachHangDAO;
import shopquanao.model.KhachHang;

/** FORM: quản lý khách hàng. Không viết SQL ở đây. */
public class FormKhachHang extends JFrame {

    private final KhachHangDAO dao = new KhachHangDAO();

    private final JTextField txtMaKH = new JTextField(8);
    private final JTextField txtHoTen = new JTextField(25);
    private final JComboBox<String> cboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ"});
    private final JTextField txtSdt = new JTextField(15);
    private final JTextField txtEmail = new JTextField(25);
    private final JTextField txtDiaChi = new JTextField(25);
    private final JTextField txtTimKiem = new JTextField(20);

    private final JButton btnThem = new JButton("Thêm");
    private final JButton btnSua = new JButton("Sửa");
    private final JButton btnXoa = new JButton("Xóa");
    private final JButton btnLamMoi = new JButton("Làm mới");
    private final JButton btnTimKiem = new JButton("Tìm kiếm");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Mã", "Họ tên", "Giới tính", "SĐT", "Email", "Địa chỉ"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JLabel lblTongSo = new JLabel("Tổng số: 0 khách");

    public FormKhachHang() {
        super("Quản lý khách hàng");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        initUI();
        initEvents();
        taiLai();
        setSize(1100, 720);
        setLocationRelativeTo(null);
    }

    // ----- Màu giống form Loại sản phẩm -----
    private static final Color NAVY = new Color(30, 58, 95);
    private static final Color NEN = new Color(241, 244, 249);
    private static final Color XANH_LA = new Color(31, 132, 74);
    private static final Color XANH_DUONG = new Color(29, 111, 214);
    private static final Color DO = new Color(220, 53, 69);
    private static final Color XAM = new Color(108, 117, 125);
    private static final Font FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_DAM = new Font("Segoe UI", Font.BOLD, 14);

    private void initUI() {
        txtMaKH.setEditable(false);

        // Thanh tiêu đề
        JLabel lblTieuDe = new JLabel("QUẢN LÝ KHÁCH HÀNG");
        lblTieuDe.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTieuDe.setForeground(Color.WHITE);
        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 20));
        pnlHeader.setBackground(NAVY);
        pnlHeader.add(lblTieuDe);

        // Cột trái: ô nhập và nút
        JPanel pnlFields = new JPanel(new GridLayout(0, 1, 0, 4));
        pnlFields.setOpaque(false);
        themO(pnlFields, "Mã khách hàng", txtMaKH);
        themO(pnlFields, "Họ tên", txtHoTen);
        themO(pnlFields, "Giới tính", cboGioiTinh);
        themO(pnlFields, "Số điện thoại", txtSdt);
        themO(pnlFields, "Email", txtEmail);
        themO(pnlFields, "Địa chỉ", txtDiaChi);
        txtMaKH.setBackground(new Color(242, 242, 242));
        cboGioiTinh.setBackground(Color.WHITE);

        JPanel pnlButtons = new JPanel(new GridLayout(2, 2, 10, 10));
        pnlButtons.setOpaque(false);
        pnlButtons.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        toMauNut(btnThem, XANH_LA);
        toMauNut(btnSua, XANH_DUONG);
        toMauNut(btnXoa, DO);
        toMauNut(btnLamMoi, XAM);
        pnlButtons.add(btnThem);
        pnlButtons.add(btnSua);
        pnlButtons.add(btnXoa);
        pnlButtons.add(btnLamMoi);

        JPanel pnlForm = new JPanel(new BorderLayout());
        pnlForm.setOpaque(false);
        pnlForm.add(pnlFields, BorderLayout.NORTH);
        pnlForm.add(pnlButtons, BorderLayout.CENTER);

        JPanel pnlLeft = new JPanel(new BorderLayout());
        pnlLeft.setBackground(Color.WHITE);
        pnlLeft.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        pnlLeft.setPreferredSize(new Dimension(320, 0));
        pnlLeft.add(pnlForm, BorderLayout.NORTH);

        // Cột phải: tìm kiếm, tổng số, bảng
        JLabel lblTim = new JLabel("Tìm tên / SĐT");
        lblTim.setFont(FONT);
        txtTimKiem.setFont(FONT);
        toMauNut(btnTimKiem, NAVY);
        btnTimKiem.setPreferredSize(new Dimension(130, 36));
        JPanel pnlSearch = new JPanel(new BorderLayout(12, 0));
        pnlSearch.setBackground(Color.WHITE);
        pnlSearch.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        pnlSearch.add(lblTim, BorderLayout.WEST);
        pnlSearch.add(txtTimKiem, BorderLayout.CENTER);
        pnlSearch.add(btnTimKiem, BorderLayout.EAST);

        lblTongSo.setFont(FONT_DAM);
        lblTongSo.setForeground(new Color(30, 64, 175));
        lblTongSo.setBackground(new Color(220, 232, 252));
        lblTongSo.setOpaque(true);
        lblTongSo.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        JPanel pnlTongSo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 14));
        pnlTongSo.setOpaque(false);
        pnlTongSo.add(lblTongSo);

        JPanel pnlRightTop = new JPanel(new BorderLayout());
        pnlRightTop.setOpaque(false);
        pnlRightTop.add(pnlSearch, BorderLayout.NORTH);
        pnlRightTop.add(pnlTongSo, BorderLayout.SOUTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel pnlRight = new JPanel(new BorderLayout());
        pnlRight.setOpaque(false);
        pnlRight.add(pnlRightTop, BorderLayout.NORTH);
        pnlRight.add(scroll, BorderLayout.CENTER);

        JPanel pnlBody = new JPanel(new BorderLayout(18, 0));
        pnlBody.setBackground(NEN);
        pnlBody.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        pnlBody.add(pnlLeft, BorderLayout.WEST);
        pnlBody.add(pnlRight, BorderLayout.CENTER);

        add(pnlHeader, BorderLayout.NORTH);
        add(pnlBody, BorderLayout.CENTER);
    }

    // Nhãn nằm trên, ô nhập nằm dưới
    private void themO(JPanel p, String nhan, JComponent o) {
        JLabel lbl = new JLabel(nhan);
        lbl.setFont(FONT);
        lbl.setVerticalAlignment(SwingConstants.BOTTOM);
        o.setFont(FONT);
        o.setPreferredSize(new Dimension(280, 32));
        p.add(lbl);
        p.add(o);
    }

    // BasicButtonUI để Windows không đè mất màu nền của nút
    private void toMauNut(JButton b, Color mau) {
        b.setUI(new BasicButtonUI());
        b.setBackground(mau);
        b.setForeground(Color.WHITE);
        b.setFont(FONT_DAM);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(130, 38));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void initEvents() {
        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnLamMoi.addActionListener(e -> lamMoi());
        btnTimKiem.addActionListener(e -> timKiem());
        txtTimKiem.addActionListener(e -> timKiem());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                doDuLieuLenO();
            }
        });
    }

    private void them() {
        KhachHang x = docForm();
        if (x == null) {
            return;
        }
        try {
            dao.insert(x);
            JOptionPane.showMessageDialog(this, "Thêm thành công.");
            lamMoi();
        } catch (SQLException ex) {
            xuLyLoiSQL(ex, "thêm");
        }
    }

    private void sua() {
        if (txtMaKH.getText().isEmpty()) {
            canhBao("Hãy chọn 1 dòng trong bảng để sửa.");
            return;
        }
        KhachHang x = docForm();
        if (x == null) {
            return;
        }
        try {
            if (dao.update(x)) {
                JOptionPane.showMessageDialog(this, "Sửa thành công.");
                lamMoi();
            } else {
                canhBao("Không tìm thấy khách cần sửa.");
            }
        } catch (SQLException ex) {
            xuLyLoiSQL(ex, "sửa");
        }
    }

    private void xoa() {
        if (txtMaKH.getText().isEmpty()) {
            canhBao("Hãy chọn 1 dòng trong bảng để xóa.");
            return;
        }
        int chon = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn xóa khách \"" + txtHoTen.getText() + "\"?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (chon != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.delete(Integer.parseInt(txtMaKH.getText()));
            JOptionPane.showMessageDialog(this, "Xóa thành công.");
            lamMoi();
        } catch (SQLException ex) {
            xuLyLoiSQL(ex, "xóa");
        }
    }

    private void timKiem() {
        String keyword = txtTimKiem.getText().trim();
        try {
            hienThiBang(keyword.isEmpty() ? dao.getAll() : dao.search(keyword));
        } catch (SQLException ex) {
            baoLoi("Lỗi khi tìm kiếm: " + ex.getMessage());
        }
    }

    private void lamMoi() {
        txtMaKH.setText("");
        txtHoTen.setText("");
        cboGioiTinh.setSelectedIndex(0);
        txtSdt.setText("");
        txtEmail.setText("");
        txtDiaChi.setText("");
        txtTimKiem.setText("");
        table.clearSelection();
        taiLai();
    }

    private void taiLai() {
        try {
            hienThiBang(dao.getAll());
        } catch (SQLException ex) {
            baoLoi("Không tải được dữ liệu: " + ex.getMessage());
        }
    }

    private void hienThiBang(List<KhachHang> list) {
        tableModel.setRowCount(0);
        lblTongSo.setText("Tổng số: " + list.size() + " khách");
        for (KhachHang x : list) {
            tableModel.addRow(new Object[]{x.getMaKH(), x.getHoTen(), x.getGioiTinh(),
                x.getSdt(), x.getEmail(), x.getDiaChi()});
        }
    }

    private void doDuLieuLenO() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        txtMaKH.setText(layO(row, 0));
        txtHoTen.setText(layO(row, 1));
        cboGioiTinh.setSelectedItem(layO(row, 2));
        txtSdt.setText(layO(row, 3));
        txtEmail.setText(layO(row, 4));
        txtDiaChi.setText(layO(row, 5));
    }

    // Đọc 1 ô của bảng, NULL thì trả về chuỗi rỗng
    private String layO(int row, int column) {
        Object value = tableModel.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    /** Đọc ô nhập và kiểm tra. Sai thì báo lỗi, trả về null. */
    private KhachHang docForm() {
        String hoTen = txtHoTen.getText().trim();
        String sdt = txtSdt.getText().trim();
        String email = txtEmail.getText().trim();
        String diaChi = txtDiaChi.getText().trim();

        if (hoTen.isEmpty()) {
            canhBao("Họ tên không được để trống.");
            txtHoTen.requestFocus();
            return null;
        }
        if (!sdt.matches("^0[0-9]{9}$")) {
            canhBao("SĐT phải gồm đúng 10 chữ số và bắt đầu bằng 0.");
            txtSdt.requestFocus();
            return null;
        }
        if (!email.isEmpty() && !(email.contains("@") && email.contains("."))) {
            canhBao("Email phải có ký tự @ và dấu chấm.");
            txtEmail.requestFocus();
            return null;
        }

        int maKH = txtMaKH.getText().isEmpty() ? 0 : Integer.parseInt(txtMaKH.getText());
        return new KhachHang(maKH, hoTen, (String) cboGioiTinh.getSelectedItem(), sdt,
                email.isEmpty() ? null : email, diaChi.isEmpty() ? null : diaChi);
    }

    private void xuLyLoiSQL(SQLException ex, String thaoTac) {
        switch (ex.getErrorCode()) {
            case 1062:
                canhBao("Số điện thoại đã tồn tại.");
                break;
            case 1451:
                canhBao("Khách hàng này đã có hóa đơn, không thể xóa.");
                break;
            case 1406:
                canhBao("Dữ liệu nhập quá dài, hãy rút ngắn lại.");
                break;
            default:
                baoLoi("Lỗi khi " + thaoTac + ": " + ex.getMessage());
        }
    }

    private void canhBao(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Thông báo", JOptionPane.WARNING_MESSAGE);
    }

    private void baoLoi(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormKhachHang().setVisible(true));
    }
}
