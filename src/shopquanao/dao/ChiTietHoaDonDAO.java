package shopquanao.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import shopquanao.model.ChiTietHoaDon;
import shopquanao.util.DBConnect;

/**
 * DAO (Data Access Object): nơi DUY NHẤT chứa câu SQL của màn hình ChiTietHoaDon.
 * Không gọi DAO của thành viên khác — các câu SELECT lấy HoaDon / SanPham để đổ
 * ComboBox được viết trực tiếp tại đây.
 *
 * Mọi thao tác Thêm / Sửa / Xóa đều chạy trong TRANSACTION dùng chung 1 Connection:
 *   (1) Bảng ChiTietHoaDon
 *   (2) Tồn kho SanPham.SoLuongTon
 *   (3) Tổng tiền HoaDon.TongTien (dùng COALESCE để tránh NULL khi xóa dòng cuối)
 */
public class ChiTietHoaDonDAO {

    /** Dữ liệu 1 dòng chi tiết hiển thị trên bảng (đã JOIN SanPham). */
    public static class ChiTietRow {
        public final int maCT;
        public final int maHD;
        public final int maSP;
        public final String tenSP;
        public final String size;
        public final String mauSac;
        public final int soLuong;
        public final long donGia;

        public ChiTietRow(int maCT, int maHD, int maSP, String tenSP,
                          String size, String mauSac, int soLuong, long donGia) {
            this.maCT = maCT;
            this.maHD = maHD;
            this.maSP = maSP;
            this.tenSP = tenSP;
            this.size = size;
            this.mauSac = mauSac;
            this.soLuong = soLuong;
            this.donGia = donGia;
        }

        public long getThanhTien() {
            return donGia * soLuong;
        }

        public ChiTietHoaDon toModel() {
            return new ChiTietHoaDon(maCT, maHD, maSP, soLuong, donGia);
        }
    }

    /** Mục chọn hóa đơn cho ComboBox (JOIN KhachHang để hiện tên khách). */
    public static class HoaDonItem {
        public final int maHD;
        public final String hoTen;
        public final String ngayLap;
        public final String trangThai;
        public final long tongTien;

        public HoaDonItem(int maHD, String hoTen, String ngayLap, String trangThai, long tongTien) {
            this.maHD = maHD;
            this.hoTen = hoTen;
            this.ngayLap = ngayLap;
            this.trangThai = trangThai;
            this.tongTien = tongTien;
        }

        @Override
        public String toString() {
            return "HD" + maHD + " — " + hoTen + " (" + trangThai + ")";
        }
    }

    /** Mục chọn sản phẩm cho ComboBox. */
    public static class SanPhamItem {
        public final int maSP;
        public final String tenSP;
        public final String size;
        public final String mauSac;
        public final long giaBan;
        public final int soLuongTon;

        public SanPhamItem(int maSP, String tenSP, String size, String mauSac, long giaBan, int soLuongTon) {
            this.maSP = maSP;
            this.tenSP = tenSP;
            this.size = size;
            this.mauSac = mauSac;
            this.giaBan = giaBan;
            this.soLuongTon = soLuongTon;
        }

        @Override
        public String toString() {
            return tenSP + " • " + size + " • " + mauSac + " (tồn: " + soLuongTon + ")";
        }
    }

    // Đổi 1 dòng ResultSet thành 1 object Model ChiTietHoaDon
    private ChiTietHoaDon mapRow(ResultSet rs) throws SQLException {
        return new ChiTietHoaDon(
                rs.getInt("MaCT"),
                rs.getInt("MaHD"),
                rs.getInt("MaSP"),
                rs.getInt("SoLuong"),
                rs.getLong("DonGia"));
    }

    // ===================== 5 HÀM CHUẨN THEO QUY ƯỚC NHÓM =====================

    /** Lấy toàn bộ các dòng chi tiết hóa đơn. */
    public List<ChiTietHoaDon> getAll() throws SQLException {
        String sql = "SELECT MaCT, MaHD, MaSP, SoLuong, DonGia FROM ChiTietHoaDon ORDER BY MaCT";
        List<ChiTietHoaDon> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Tìm dòng chi tiết theo tên sản phẩm, size hoặc màu sắc. */
    public List<ChiTietHoaDon> search(String keyword) throws SQLException {
        String kw = keyword == null ? "" : keyword.trim();
        String like = "%" + kw + "%";
        String sql = "SELECT ct.MaCT, ct.MaHD, ct.MaSP, ct.SoLuong, ct.DonGia "
                + "FROM ChiTietHoaDon ct "
                + "JOIN SanPham sp ON ct.MaSP = sp.MaSP "
                + "WHERE sp.TenSP LIKE ? OR sp.Size LIKE ? OR sp.MauSac LIKE ? "
                + "ORDER BY ct.MaCT";
        List<ChiTietHoaDon> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Thêm dòng chi tiết — Transaction:
     * kiểm tra "Chờ xử lý" -> kiểm tra trùng SP -> trừ tồn kho -> INSERT -> cập nhật TongTien.
     */
    public boolean insert(ChiTietHoaDon x) throws SQLException {
        if (x == null || x.getSoLuong() <= 0) {
            throw new SQLException("Số lượng phải lớn hơn 0.");
        }

        String sqlCheckDup = "SELECT 1 FROM ChiTietHoaDon WHERE MaHD = ? AND MaSP = ? LIMIT 1";
        String sqlTruKho   = "UPDATE SanPham SET SoLuongTon = SoLuongTon - ? WHERE MaSP = ? AND SoLuongTon >= ?";
        String sqlInsert   = "INSERT INTO ChiTietHoaDon (MaHD, MaSP, SoLuong, DonGia) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnect.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String trangThai = getTrangThaiHoaDon(conn, x.getMaHD());
                if (!"Chờ xử lý".equals(trangThai)) {
                    throw new SQLException("Chỉ được thêm chi tiết khi hóa đơn đang \"Chờ xử lý\".");
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlCheckDup)) {
                    ps.setInt(1, x.getMaHD());
                    ps.setInt(2, x.getMaSP());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            throw new SQLException("Sản phẩm đã có trong hóa đơn, hãy dùng \"Cập nhật SL\".");
                        }
                    }
                }

                // 1. Trừ tồn kho có kiểm tra đủ hàng
                try (PreparedStatement ps = conn.prepareStatement(sqlTruKho)) {
                    ps.setInt(1, x.getSoLuong());
                    ps.setInt(2, x.getMaSP());
                    ps.setInt(3, x.getSoLuong());
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Tồn kho không đủ để thêm số lượng này.");
                    }
                }

                // 2. Thêm dòng chi tiết
                int affected;
                try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                    ps.setInt(1, x.getMaHD());
                    ps.setInt(2, x.getMaSP());
                    ps.setInt(3, x.getSoLuong());
                    ps.setLong(4, x.getDonGia());
                    affected = ps.executeUpdate();
                }

                // 3. Cập nhật TongTien cho HoaDon
                capNhatTongTien(conn, x.getMaHD());

                conn.commit();
                return affected > 0;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Sửa SỐ LƯỢNG dòng chi tiết (không đổi sản phẩm, giữ nguyên DonGia) — Transaction:
     * đọc dòng cũ (FOR UPDATE) -> kiểm tra "Chờ xử lý" -> bù/trừ tồn kho -> UPDATE -> cập nhật TongTien.
     */
    public boolean update(ChiTietHoaDon x) throws SQLException {
        if (x == null || x.getSoLuong() <= 0) {
            throw new SQLException("Số lượng mới phải lớn hơn 0.");
        }

        String sqlSelectOld = "SELECT MaHD, MaSP, SoLuong FROM ChiTietHoaDon WHERE MaCT = ? FOR UPDATE";
        String sqlTruKho    = "UPDATE SanPham SET SoLuongTon = SoLuongTon - ? WHERE MaSP = ? AND SoLuongTon >= ?";
        String sqlCongKho   = "UPDATE SanPham SET SoLuongTon = SoLuongTon + ? WHERE MaSP = ?";
        String sqlUpdateCT  = "UPDATE ChiTietHoaDon SET SoLuong = ? WHERE MaCT = ? AND MaHD = ?";

        try (Connection conn = DBConnect.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int maHD;
                int maSP;
                int soLuongCu;
                try (PreparedStatement ps = conn.prepareStatement(sqlSelectOld)) {
                    ps.setInt(1, x.getMaCT());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        maHD = rs.getInt("MaHD");
                        maSP = rs.getInt("MaSP");
                        soLuongCu = rs.getInt("SoLuong");
                    }
                }

                String trangThai = getTrangThaiHoaDon(conn, maHD);
                if (!"Chờ xử lý".equals(trangThai)) {
                    throw new SQLException("Chỉ được sửa chi tiết khi hóa đơn đang \"Chờ xử lý\".");
                }

                int chenh = x.getSoLuong() - soLuongCu;
                if (chenh == 0) {
                    conn.commit();
                    return false;
                }

                // 1. Bù/trừ tồn kho theo chênh lệch
                if (chenh > 0) {
                    try (PreparedStatement ps = conn.prepareStatement(sqlTruKho)) {
                        ps.setInt(1, chenh);
                        ps.setInt(2, maSP);
                        ps.setInt(3, chenh);
                        if (ps.executeUpdate() == 0) {
                            throw new SQLException("Tồn kho hiện tại không đủ để tăng thêm " + chenh + " sản phẩm.");
                        }
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(sqlCongKho)) {
                        ps.setInt(1, -chenh);
                        ps.setInt(2, maSP);
                        ps.executeUpdate();
                    }
                }

                // 2. Cập nhật số lượng dòng chi tiết (giữ nguyên DonGia gốc)
                int affected;
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdateCT)) {
                    ps.setInt(1, x.getSoLuong());
                    ps.setInt(2, x.getMaCT());
                    ps.setInt(3, maHD);
                    affected = ps.executeUpdate();
                }

                // 3. Cập nhật TongTien cho HoaDon
                capNhatTongTien(conn, maHD);

                conn.commit();
                return affected > 0;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Xóa dòng chi tiết theo MaCT — Transaction:
     * đọc dòng cũ (FOR UPDATE) -> kiểm tra "Chờ xử lý" -> DELETE -> cộng lại tồn kho -> cập nhật TongTien.
     */
    public boolean delete(int maCT) throws SQLException {
        String sqlSelectOld = "SELECT MaHD, MaSP, SoLuong FROM ChiTietHoaDon WHERE MaCT = ? FOR UPDATE";
        String sqlDelete    = "DELETE FROM ChiTietHoaDon WHERE MaCT = ? AND MaHD = ?";
        String sqlCongKho   = "UPDATE SanPham SET SoLuongTon = SoLuongTon + ? WHERE MaSP = ?";

        try (Connection conn = DBConnect.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int maHD;
                int maSP;
                int soLuong;
                try (PreparedStatement ps = conn.prepareStatement(sqlSelectOld)) {
                    ps.setInt(1, maCT);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        maHD = rs.getInt("MaHD");
                        maSP = rs.getInt("MaSP");
                        soLuong = rs.getInt("SoLuong");
                    }
                }

                String trangThai = getTrangThaiHoaDon(conn, maHD);
                if (!"Chờ xử lý".equals(trangThai)) {
                    throw new SQLException("Chỉ được xóa chi tiết khi hóa đơn đang \"Chờ xử lý\".");
                }

                // 1. Xóa dòng chi tiết
                int affected;
                try (PreparedStatement ps = conn.prepareStatement(sqlDelete)) {
                    ps.setInt(1, maCT);
                    ps.setInt(2, maHD);
                    affected = ps.executeUpdate();
                }

                if (affected == 0) {
                    conn.rollback();
                    return false;
                }

                // 2. Hoàn lại số lượng vào kho
                try (PreparedStatement ps = conn.prepareStatement(sqlCongKho)) {
                    ps.setInt(1, soLuong);
                    ps.setInt(2, maSP);
                    ps.executeUpdate();
                }

                // 3. Cập nhật TongTien cho HoaDon
                capNhatTongTien(conn, maHD);

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // ===================== HÀM PHỤC VỤ COMBOBOX & BẢNG =====================

    /** Lấy danh sách hóa đơn (JOIN KhachHang) để đổ vào cboHoaDon. */
    public List<HoaDonItem> getDanhSachHoaDon() throws SQLException {
        List<HoaDonItem> list = new ArrayList<>();
        String sql = "SELECT h.MaHD, k.HoTen, h.NgayLap, h.TrangThai, h.TongTien "
                + "FROM HoaDon h "
                + "JOIN KhachHang k ON h.MaKH = k.MaKH "
                + "ORDER BY h.MaHD DESC";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new HoaDonItem(
                        rs.getInt("MaHD"),
                        rs.getString("HoTen"),
                        rs.getString("NgayLap"),
                        rs.getString("TrangThai"),
                        rs.getLong("TongTien")));
            }
        }
        return list;
    }

    /** Lấy danh sách sản phẩm để đổ vào cboSanPham. */
    public List<SanPhamItem> getDanhSachSanPham() throws SQLException {
        List<SanPhamItem> list = new ArrayList<>();
        String sql = "SELECT MaSP, TenSP, Size, MauSac, GiaBan, SoLuongTon "
                + "FROM SanPham "
                + "ORDER BY TenSP ASC";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new SanPhamItem(
                        rs.getInt("MaSP"),
                        rs.getString("TenSP"),
                        rs.getString("Size"),
                        rs.getString("MauSac"),
                        rs.getLong("GiaBan"),
                        rs.getInt("SoLuongTon")));
            }
        }
        return list;
    }

    /** Lấy danh sách dòng chi tiết theo hóa đơn, có hỗ trợ lọc từ khóa theo tên/size/màu. */
    public List<ChiTietRow> getByHoaDon(int maHD, String keyword) throws SQLException {
        List<ChiTietRow> list = new ArrayList<>();
        String kw = keyword == null ? "" : keyword.trim();

        String sql = "SELECT ct.MaCT, ct.MaHD, ct.MaSP, sp.TenSP, sp.Size, sp.MauSac, ct.SoLuong, ct.DonGia "
                + "FROM ChiTietHoaDon ct "
                + "JOIN SanPham sp ON ct.MaSP = sp.MaSP "
                + "WHERE ct.MaHD = ? "
                + "  AND (? = '' OR sp.TenSP LIKE ? OR sp.Size LIKE ? OR sp.MauSac LIKE ?) "
                + "ORDER BY ct.MaCT ASC";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String like = "%" + kw + "%";
            ps.setInt(1, maHD);
            ps.setString(2, kw);
            ps.setString(3, like);
            ps.setString(4, like);
            ps.setString(5, like);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ChiTietRow(
                            rs.getInt("MaCT"),
                            rs.getInt("MaHD"),
                            rs.getInt("MaSP"),
                            rs.getString("TenSP"),
                            rs.getString("Size"),
                            rs.getString("MauSac"),
                            rs.getInt("SoLuong"),
                            rs.getLong("DonGia")));
                }
            }
        }
        return list;
    }

    /** Kiểm tra sản phẩm đã có trong hóa đơn hay chưa. */
    public boolean daTonTaiTrongHoaDon(int maHD, int maSP) throws SQLException {
        String sql = "SELECT 1 FROM ChiTietHoaDon WHERE MaHD = ? AND MaSP = ? LIMIT 1";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHD);
            ps.setInt(2, maSP);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Kiểm tra trạng thái hiện tại của hóa đơn trên Connection hiện hành. */
    public String getTrangThaiHoaDon(Connection conn, int maHD) throws SQLException {
        String sql = "SELECT TrangThai FROM HoaDon WHERE MaHD = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("TrangThai") : null;
            }
        }
    }

    /** Tính lại và lưu TongTien vào bảng HoaDon (dùng chung trong cả 3 transaction). */
    private void capNhatTongTien(Connection conn, int maHD) throws SQLException {
        String sql = "UPDATE HoaDon "
                + "SET TongTien = ("
                + "    SELECT COALESCE(SUM(SoLuong * DonGia), 0) "
                + "    FROM ChiTietHoaDon "
                + "    WHERE MaHD = ?"
                + ") "
                + "WHERE MaHD = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHD);
            ps.setInt(2, maHD);
            ps.executeUpdate();
        }
    }

    /** Chạy riêng file này (Shift+F6) để kiểm tra nhanh DAO trên console. */
    public static void main(String[] args) {
        ChiTietHoaDonDAO dao = new ChiTietHoaDonDAO();
        try {
            List<ChiTietHoaDon> ds = dao.getAll();
            System.out.println("Tổng số dòng chi tiết: " + ds.size());
            for (ChiTietHoaDon ct : ds) {
                System.out.println(" - " + ct);
            }
        } catch (SQLException e) {
            System.out.println("Lỗi kiểm tra ChiTietHoaDonDAO: " + e.getMessage());
        }
    }
}