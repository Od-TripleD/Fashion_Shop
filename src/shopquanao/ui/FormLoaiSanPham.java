package shopquanao.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import shopquanao.dao.LoaiSanPhamDAO;
import shopquanao.model.LoaiSanPham;

/**
 * FORM (UI): màn hình quản lý loại sản phẩm. Form KHÔNG viết SQL,
 * mọi thao tác dữ liệu đều đi qua LoaiSanPhamDAO.
 *
 * Luồng khi bấm nút "Thêm":
 * btnThem click -> them() -> docForm() (đọc ô nhập + validate -> Model)
 * -> dao.insert(Model) -> DB -> quay về them() -> thông báo -> lamMoi()
 * -> taiLai() -> dao.getAll() -> hienThiBang() vẽ lại JTable.
 */
public class FormLoaiSanPham extends JFrame {

    private final LoaiSanPhamDAO dao = new LoaiSanPhamDAO();

    // ----- Ô nhập -----
    private final JTextField txtMaLoai = new JTextField(8);
    private final JTextField txtTenLoai = new JTextField(25);
    private final JTextField txtMoTa = new JTextField(25);
    private final JTextField txtTimKiem = new JTextField(20);

    // ----- Nút -----
    private final JButton btnThem = new JButton("Thêm");
    private final JButton btnSua = new JButton("Sửa");
    private final JButton btnXoa = new JButton("Xóa");
    private final JButton btnLamMoi = new JButton("Làm mới");
    private final JButton btnTimKiem = new JButton("Tìm kiếm");

    // ----- Bảng: ô không cho sửa trực tiếp trên bảng -----
    private final DefaultTableModel tableModel =
            new DefaultTableModel(new String[]{"Mã", "Tên loại", "Mô tả"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public FormLoaiSanPham() {
        super("Quản lý loại sản phẩm");
        // Dùng DISPOSE_ON_CLOSE, KHÔNG dùng EXIT_ON_CLOSE (đóng 1 form sẽ tắt cả app)
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        initUI();
        initEvents();
        taiLai(); // mở form là hiện sẵn danh sách
        setSize(720, 480);
        setLocationRelativeTo(null);
    }

    // =================== DỰNG GIAO DIỆN ===================
    private void initUI() {
        txtMaLoai.setEditable(false); // mã tự tăng, không cho nhập
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel pnlInput = new JPanel(new GridBagLayout());
        pnlInput.setBorder(BorderFactory.createTitledBorder("Thông tin loại sản phẩm"));
        addRow(pnlInput, 0, "Mã loại:", txtMaLoai);
        addRow(pnlInput, 1, "Tên loại:", txtTenLoai);
        addRow(pnlInput, 2, "Mô tả:", txtMoTa);

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlButtons.add(btnThem);
        pnlButtons.add(btnSua);
        pnlButtons.add(btnXoa);
        pnlButtons.add(btnLamMoi);

        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.add(pnlInput, BorderLayout.CENTER);
        pnlTop.add(pnlButtons, BorderLayout.SOUTH);

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlSearch.add(new JLabel("Tên loại:"));
        pnlSearch.add(txtTimKiem);
        pnlSearch.add(btnTimKiem);

        JPanel pnlCenter = new JPanel(new BorderLayout());
        pnlCenter.add(pnlSearch, BorderLayout.NORTH);
        pnlCenter.add(new JScrollPane(table), BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(pnlTop, BorderLayout.NORTH);
        add(pnlCenter, BorderLayout.CENTER);
    }

    // Thêm 1 dòng "nhãn + ô nhập" vào panel dùng GridBagLayout
    private void addRow(JPanel p, int row, String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.gridy = row;
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        p.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        p.add(field, c);
    }

    // =================== GẮN SỰ KIỆN ===================
    private void initEvents() {
        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnLamMoi.addActionListener(e -> lamMoi());
        btnTimKiem.addActionListener(e -> timKiem());
        txtTimKiem.addActionListener(e -> timKiem()); // bấm Enter cũng tìm

        // Click 1 dòng -> đổ dữ liệu lên các ô nhập
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                doDuLieuLenO();
            }
        });
    }

    // =================== XỬ LÝ CHỨC NĂNG ===================
    private void them() {
        LoaiSanPham x = docForm();
        if (x == null) {
            return; // dữ liệu sai, đã báo lỗi rồi
        }
        try {
            dao.insert(x);
            JOptionPane.showMessageDialog(this, "Thêm thành công.");
            lamMoi();
        } catch (SQLException ex) {
            xuLyLoiSQL(ex, "Thêm");
        }
    }

    private void sua() {
        if (txtMaLoai.getText().isEmpty()) {
            canhBao("Hãy chọn 1 dòng trong bảng để sửa.");
            return;
        }
        LoaiSanPham x = docForm();
        if (x == null) {
            return;
        }
        try {
            if (dao.update(x)) {
                JOptionPane.showMessageDialog(this, "Sửa thành công.");
                lamMoi();
            } else {
                canhBao("Không tìm thấy loại cần sửa (có thể đã bị xóa).");
            }
        } catch (SQLException ex) {
            xuLyLoiSQL(ex, "Sửa");
        }
    }

    private void xoa() {
        if (txtMaLoai.getText().isEmpty()) {
            canhBao("Hãy chọn 1 dòng trong bảng để xóa.");
            return;
        }
        int chon = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn xóa loại \"" + txtTenLoai.getText() + "\"?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (chon != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.delete(Integer.parseInt(txtMaLoai.getText()));
            JOptionPane.showMessageDialog(this, "Xóa thành công.");
            lamMoi();
        } catch (SQLException ex) {
            xuLyLoiSQL(ex, "Xóa");
        }
    }

    private void timKiem() {
        String keyword = txtTimKiem.getText().trim();
        try {
            if (keyword.isEmpty()) {
                hienThiBang(dao.getAll());
            } else {
                hienThiBang(dao.search(keyword));
            }
        } catch (SQLException ex) {
            baoLoi("Lỗi khi tìm kiếm: " + ex.getMessage());
        }
    }

    private void lamMoi() {
        txtMaLoai.setText("");
        txtTenLoai.setText("");
        txtMoTa.setText("");
        txtTimKiem.setText("");
        table.clearSelection();
        taiLai();
    }

    // =================== HÀM HỖ TRỢ ===================
    /** Tải lại toàn bộ danh sách từ DB lên bảng. */
    private void taiLai() {
        try {
            hienThiBang(dao.getAll());
        } catch (SQLException ex) {
            baoLoi("Không tải được dữ liệu: " + ex.getMessage());
        }
    }

    /** Vẽ danh sách lên JTable (xóa hết dòng cũ rồi thêm lại). */
    private void hienThiBang(List<LoaiSanPham> list) {
        tableModel.setRowCount(0);
        for (LoaiSanPham x : list) {
            tableModel.addRow(new Object[]{x.getMaLoai(), x.getTenLoai(), x.getMoTa()});
        }
    }

    /** Đổ dòng đang chọn trong bảng lên các ô nhập. */
    private void doDuLieuLenO() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        txtMaLoai.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        txtTenLoai.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        Object moTa = tableModel.getValueAt(row, 2);
        txtMoTa.setText(moTa == null ? "" : moTa.toString());
    }

    /** Đọc ô nhập, kiểm tra hợp lệ, trả về Model. Sai thì báo lỗi và trả về null. */
    private LoaiSanPham docForm() {
        String ten = txtTenLoai.getText().trim();
        String moTa = txtMoTa.getText().trim();
        if (ten.isEmpty()) {
            canhBao("Tên loại không được để trống.");
            txtTenLoai.requestFocus();
            return null;
        }
        if (ten.length() > 100) {
            canhBao("Tên loại tối đa 100 ký tự.");
            txtTenLoai.requestFocus();
            return null;
        }
        if (moTa.length() > 255) {
            canhBao("Mô tả tối đa 255 ký tự.");
            txtMoTa.requestFocus();
            return null;
        }
        LoaiSanPham x = new LoaiSanPham();
        if (!txtMaLoai.getText().isEmpty()) {
            x.setMaLoai(Integer.parseInt(txtMaLoai.getText()));
        }
        x.setTenLoai(ten);
        x.setMoTa(moTa.isEmpty() ? null : moTa);
        return x;
    }

    /** Đổi mã lỗi MySQL thành thông báo tiếng Việt dễ hiểu. */
    private void xuLyLoiSQL(SQLException ex, String thaoTac) {
        switch (ex.getErrorCode()) {
            case 1062: // vi phạm UNIQUE
                canhBao("Tên loại đã tồn tại.");
                break;
            case 1451: // đang được bảng khác tham chiếu (khóa ngoại)
                canhBao("Loại này đang có sản phẩm, không thể xóa.");
                break;
            default:
                baoLoi("Lỗi khi " + thaoTac.toLowerCase() + ": " + ex.getMessage());
        }
    }

    private void canhBao(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Thông báo", JOptionPane.WARNING_MESSAGE);
    }

    private void baoLoi(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    /** Chạy riêng form này (Shift+F6), không cần chờ FormMain. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormLoaiSanPham().setVisible(true));
    }
}