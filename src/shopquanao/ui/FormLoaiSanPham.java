package shopquanao.ui;

import java.sql.SQLException;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import shopquanao.dao.LoaiSanPhamDAO;
import shopquanao.model.LoaiSanPham;

public class FormLoaiSanPham extends JFrame {

    private final LoaiSanPhamDAO dao = new LoaiSanPhamDAO();
    private DefaultTableModel tableModel;

    public FormLoaiSanPham() {
        initComponents();
        trangTri();
        tableModel = (DefaultTableModel) table.getModel();
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        initEvents();
        taiLai();
        setSize(1050, 640);
        setLocationRelativeTo(null);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlNen = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        lblTieuDe = new javax.swing.JLabel();
        pnlThongTin = new javax.swing.JPanel();
        lblMaLoai = new javax.swing.JLabel();
        txtMaLoai = new javax.swing.JTextField();
        lblTenLoai = new javax.swing.JLabel();
        txtTenLoai = new javax.swing.JTextField();
        lblMoTa = new javax.swing.JLabel();
        spMoTa = new javax.swing.JScrollPane();
        txtMoTa = new javax.swing.JTextArea();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        pnlTimKiem = new javax.swing.JPanel();
        lblTimKiem = new javax.swing.JLabel();
        txtTimKiem = new javax.swing.JTextField();
        btnTimKiem = new javax.swing.JButton();
        lblTongSo = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Quản lý loại sản phẩm");

        pnlNen.setBackground(new java.awt.Color(241, 244, 249));

        pnlHeader.setBackground(new java.awt.Color(30, 58, 95));

        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTieuDe.setForeground(new java.awt.Color(255, 255, 255));
        lblTieuDe.setText("QUẢN LÝ LOẠI SẢN PHẨM");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(lblTieuDe)
                .addGap(24, 24, 24))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lblTieuDe)
                .addGap(20, 20, 20))
        );

        pnlThongTin.setBackground(new java.awt.Color(255, 255, 255));

        lblMaLoai.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblMaLoai.setForeground(new java.awt.Color(71, 85, 105));
        lblMaLoai.setText("Mã loại");

        txtMaLoai.setEditable(false);
        txtMaLoai.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        lblTenLoai.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblTenLoai.setForeground(new java.awt.Color(71, 85, 105));
        lblTenLoai.setText("Tên loại");

        txtTenLoai.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        lblMoTa.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblMoTa.setForeground(new java.awt.Color(71, 85, 105));
        lblMoTa.setText("Mô tả");

        txtMoTa.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtMoTa.setLineWrap(true);
        txtMoTa.setWrapStyleWord(true);
        spMoTa.setViewportView(txtMoTa);

        btnThem.setBackground(new java.awt.Color(30, 132, 73));
        btnThem.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnThem.setForeground(new java.awt.Color(255, 255, 255));
        btnThem.setText("Thêm");

        btnSua.setBackground(new java.awt.Color(29, 111, 216));
        btnSua.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnSua.setForeground(new java.awt.Color(255, 255, 255));
        btnSua.setText("Sửa");

        btnXoa.setBackground(new java.awt.Color(220, 53, 69));
        btnXoa.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnXoa.setForeground(new java.awt.Color(255, 255, 255));
        btnXoa.setText("Xóa");

        btnLamMoi.setBackground(new java.awt.Color(108, 117, 125));
        btnLamMoi.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnLamMoi.setForeground(new java.awt.Color(255, 255, 255));
        btnLamMoi.setText("Làm mới");

        javax.swing.GroupLayout pnlThongTinLayout = new javax.swing.GroupLayout(pnlThongTin);
        pnlThongTin.setLayout(pnlThongTinLayout);
        pnlThongTinLayout.setHorizontalGroup(
            pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlThongTinLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtMaLoai)
                    .addComponent(txtTenLoai)
                    .addComponent(spMoTa)
                    .addGroup(pnlThongTinLayout.createSequentialGroup()
                        .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblMaLoai)
                            .addComponent(lblTenLoai)
                            .addComponent(lblMoTa)
                            .addGroup(pnlThongTinLayout.createSequentialGroup()
                                .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnLamMoi, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(pnlThongTinLayout.createSequentialGroup()
                                .addComponent(btnThem, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnSua, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlThongTinLayout.setVerticalGroup(
            pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlThongTinLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(lblMaLoai)
                .addGap(6, 6, 6)
                .addComponent(txtMaLoai, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(lblTenLoai)
                .addGap(6, 6, 6)
                .addComponent(txtTenLoai, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(lblMoTa)
                .addGap(6, 6, 6)
                .addComponent(spMoTa, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(22, 22, 22)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnThem, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSua, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(pnlThongTinLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLamMoi, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(132, 132, 132))
        );

        pnlTimKiem.setBackground(new java.awt.Color(255, 255, 255));

        lblTimKiem.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblTimKiem.setForeground(new java.awt.Color(71, 85, 105));
        lblTimKiem.setText("Tìm tên loại");

        txtTimKiem.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        btnTimKiem.setBackground(new java.awt.Color(30, 58, 95));
        btnTimKiem.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnTimKiem.setForeground(new java.awt.Color(255, 255, 255));
        btnTimKiem.setText("Tìm kiếm");

        javax.swing.GroupLayout pnlTimKiemLayout = new javax.swing.GroupLayout(pnlTimKiem);
        pnlTimKiem.setLayout(pnlTimKiemLayout);
        pnlTimKiemLayout.setHorizontalGroup(
            pnlTimKiemLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTimKiemLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(lblTimKiem)
                .addGap(12, 12, 12)
                .addComponent(txtTimKiem)
                .addGap(12, 12, 12)
                .addComponent(btnTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18))
        );
        pnlTimKiemLayout.setVerticalGroup(
            pnlTimKiemLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTimKiemLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlTimKiemLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTimKiem)
                    .addComponent(txtTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16))
        );

        lblTongSo.setBackground(new java.awt.Color(219, 234, 254));
        lblTongSo.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTongSo.setForeground(new java.awt.Color(30, 64, 175));
        lblTongSo.setText("Tổng số: 0 loại");
        lblTongSo.setOpaque(true);

        table.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã", "Tên loại", "Mô tả"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(table);

        javax.swing.GroupLayout pnlNenLayout = new javax.swing.GroupLayout(pnlNen);
        pnlNen.setLayout(pnlNenLayout);
        pnlNenLayout.setHorizontalGroup(
            pnlNenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlNenLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(pnlThongTin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlNenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlTimKiem, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblTongSo)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 428, Short.MAX_VALUE))
                .addGap(18, 18, 18))
        );
        pnlNenLayout.setVerticalGroup(
            pnlNenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlNenLayout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlNenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlThongTin, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pnlNenLayout.createSequentialGroup()
                        .addComponent(pnlTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(lblTongSo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(jScrollPane1)))
                .addGap(18, 18, 18))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlNen, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlNen, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Vẽ nút bo góc. Muốn tròn nhiều hơn thì tăng số BO_GOC
    private static final int BO_GOC = 12;

    private void boTron(javax.swing.JButton button) {
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(java.awt.Graphics g, javax.swing.JComponent c) {
                javax.swing.ButtonModel m = ((javax.swing.JButton) c).getModel();
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                java.awt.Color mau = c.getBackground();
                g2.setColor(m.isPressed() ? mau.darker() : mau);
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), BO_GOC, BO_GOC);
                g2.dispose();
                super.paint(g, c); // vẽ chữ lên trên
            }
        });
        button.setOpaque(false);
        button.setContentAreaFilled(false);
    }

    // =================== TRANG TRÍ (chỉnh màu, viền tại đây) ===================
    private void trangTri() {
        java.awt.Color vien = new java.awt.Color(215, 222, 232);
        javax.swing.border.Border vienO = javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(vien),
                javax.swing.BorderFactory.createEmptyBorder(4, 10, 4, 10));
        for (javax.swing.JTextField t : new javax.swing.JTextField[]{txtMaLoai, txtTenLoai, txtTimKiem}) {
            t.setBorder(vienO);
        }
        txtMaLoai.setBackground(new java.awt.Color(243, 244, 246));
        txtMoTa.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10));
        spMoTa.setBorder(javax.swing.BorderFactory.createLineBorder(vien));

        for (javax.swing.JButton b : new javax.swing.JButton[]{btnThem, btnSua, btnXoa, btnLamMoi, btnTimKiem}) {
            boTron(b);
            b.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12));
            b.setFocusPainted(false);
            b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        }

        pnlThongTin.setBorder(javax.swing.BorderFactory.createLineBorder(vien));
        pnlTimKiem.setBorder(javax.swing.BorderFactory.createLineBorder(vien));
        pnlHeader.setBorder(javax.swing.BorderFactory.createMatteBorder(
                0, 0, 4, 0, new java.awt.Color(56, 189, 248)));
        lblTongSo.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 14, 4, 14));

        table.setRowHeight(34);
        table.setShowVerticalLines(false);
        table.setGridColor(vien);
        table.setSelectionBackground(new java.awt.Color(219, 234, 254));
        table.setSelectionForeground(java.awt.Color.BLACK);
        javax.swing.table.DefaultTableCellRenderer h = new javax.swing.table.DefaultTableCellRenderer();
        h.setBackground(new java.awt.Color(248, 250, 252));
        h.setForeground(new java.awt.Color(71, 85, 105));
        h.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        h.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 8));
        table.getTableHeader().setDefaultRenderer((t, value, sel, focus, row, col) -> {
            h.getTableCellRendererComponent(t, value, false, false, row, col);
            h.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
            h.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 8, 10, 8));
            return h;
        });
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        jScrollPane1.getViewport().setBackground(java.awt.Color.WHITE);
        jScrollPane1.setBorder(javax.swing.BorderFactory.createLineBorder(vien));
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
        lblTongSo.setText("Tổng số: " + list.size() + " loại");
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

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTimKiem;
    private javax.swing.JButton btnXoa;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblMaLoai;
    private javax.swing.JLabel lblMoTa;
    private javax.swing.JLabel lblTenLoai;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JLabel lblTimKiem;
    private javax.swing.JLabel lblTongSo;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlNen;
    private javax.swing.JPanel pnlThongTin;
    private javax.swing.JPanel pnlTimKiem;
    private javax.swing.JScrollPane spMoTa;
    private javax.swing.JTable table;
    private javax.swing.JTextField txtMaLoai;
    private javax.swing.JTextArea txtMoTa;
    private javax.swing.JTextField txtTenLoai;
    private javax.swing.JTextField txtTimKiem;
    // End of variables declaration//GEN-END:variables
}
