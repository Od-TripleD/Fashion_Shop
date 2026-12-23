package shopquanao.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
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

    public FormKhachHang() {
        super("Quản lý khách hàng");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        initUI();
        initEvents();
        taiLai();
        setSize(850, 560);
        setLocationRelativeTo(null);
    }

    private void initUI() {
        txtMaKH.setEditable(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel pnlInput = new JPanel(new GridBagLayout());
        pnlInput.setBorder(BorderFactory.createTitledBorder("Thông tin khách hàng"));
        addRow(pnlInput, 0, "Mã KH:", txtMaKH);
        addRow(pnlInput, 1, "Họ tên:", txtHoTen);
        addRow(pnlInput, 2, "Giới tính:", cboGioiTinh);
        addRow(pnlInput, 3, "SĐT:", txtSdt);
        addRow(pnlInput, 4, "Email:", txtEmail);
        addRow(pnlInput, 5, "Địa chỉ:", txtDiaChi);

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlButtons.add(btnThem);
        pnlButtons.add(btnSua);
        pnlButtons.add(btnXoa);
        pnlButtons.add(btnLamMoi);

        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.add(pnlInput, BorderLayout.CENTER);
        pnlTop.add(pnlButtons, BorderLayout.SOUTH);

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlSearch.add(new JLabel("Họ tên / SĐT:"));
        pnlSearch.add(txtTimKiem);
        pnlSearch.add(btnTimKiem);

        JPanel pnlCenter = new JPanel(new BorderLayout());
        pnlCenter.add(pnlSearch, BorderLayout.NORTH);
        pnlCenter.add(new JScrollPane(table), BorderLayout.CENTER);

        add(pnlTop, BorderLayout.NORTH);
        add(pnlCenter, BorderLayout.CENTER);
    }

    private void addRow(JPanel p, int row, String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 6, 3, 6);
        c.gridy = row;
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        p.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        p.add(field, c);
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
