package shopquanao.dao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import shopquanao.util.DBConnect;
import java.util.ArrayList;
import java.util.List;

public class ChiTietHoaDonDAO {
    
    // Object[] sp = dao.getThongTinSanPham(maSP);
    public Object[] getTTSP(int maSP) throws SQLException {
        String sql = "SELECT MaSP, TenSP, GiaBan, SoLuongTon FROM SanPham WHERE MaSP = ?";
        try(Connection conn = DBConnect.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maSP);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[] {
                        rs.getInt("MaSP"),//0
                        rs.getString("TenSP"),//1
                        rs.getLong("GiaBan"),//2
                        rs.getInt("SoLuongTon")//3
                    };
                }
            }
        }
        return null;
    }
    
    // 1. Lấy danh sách hóa đơn để đổ vào cboHoaDon
    public List<Object[]> getDanhSachHoaDon() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT h.MaHD, k.HoTen, h.TrangThai FROM HoaDon h JOIN KhachHang k ON h.MaKH = k.MaKH ORDER BY h.MaHD DESC";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[] {
                    rs.getInt("MaHD"),        // 0
                    rs.getString("HoTen"),    // 1
                    rs.getString("TrangThai") // 2
                });
            }
        }
        return list;
    }

    // 2. Lấy danh sách sản phẩm để đổ vào cboSanPham
    public List<Object[]> getDanhSachSanPham() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT MaSP, TenSP, Size, MauSac FROM SanPham ORDER BY MaSP ASC";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[] {
                    rs.getInt("MaSP"),       // 0
                    rs.getString("TenSP"),   // 1
                    rs.getString("Size"),    // 2
                    rs.getString("MauSac")   // 3
                });
            }
        }
        return list;
    }
    
    // Lấy các dòng chi tiết của 1 hóa đơn để đổ vào tblChiTiet
    public List<Object[]> getChiTietHoaDon(int maHD) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT ct.MaCT, sp.TenSP, sp.Size, sp.MauSac, ct.SoLuong, ct.DonGia "
                + "FROM ChiTietHoaDon ct "
                + "JOIN SanPham sp ON ct.MaSP = sp.MaSP "
                + "WHERE ct.MaHD = ? "
                + "ORDER BY ct.MaCT ASC";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[] {
                        rs.getInt("MaCT"),       // 0
                        rs.getString("TenSP"),   // 1
                        rs.getString("Size"),    // 2
                        rs.getString("MauSac"),  // 3
                        rs.getInt("SoLuong"),    // 4
                        rs.getLong("DonGia")     // 5
                    });
                }
            }
        }
        return list;
    }
    
    public Object[] getThongTinHoaDon(int maHD) throws SQLException {
        String sql = "SELECT k.HoTen, h.NgayLap, h.TrangThai "
                + "FROM HoaDon h "
                + "JOIN KhachHang k ON h.MaKH = k.MaKH "
                + "WHERE h.MaHD = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[] {
                        rs.getString("HoTen"),     // 0
                        rs.getString("NgayLap"),   // 1
                        rs.getString("TrangThai")  // 2
                    };
                }
            }
        }
        return null;
    }
    
    public Object[] getChiTietByMaCT(int maCT) throws SQLException {
        String sql = "SELECT ct.MaCT, ct.MaSP, ct.SoLuong, ct.DonGia, sp.SoLuongTon "
                + "FROM ChiTietHoaDon ct "
                + "JOIN SanPham sp ON ct.MaSP = sp.MaSP "
                + "WHERE ct.MaCT = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maCT);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[] {
                        rs.getInt("MaCT"),        // 0
                        rs.getInt("MaSP"),        // 1
                        rs.getInt("SoLuong"),     // 2
                        rs.getLong("DonGia"),     // 3 (giá gốc đã lưu trên hóa đơn)
                        rs.getInt("SoLuongTon")   // 4
                    };
                }
            }
        }
        return null;
    }
    
    // Hàm dùng chung để tính lại TongTien của hóa đơn (trên cùng 1 Connection)
    private void capNhatTongTien(Connection conn, int maHD) throws SQLException {
        String sql = "UPDATE HoaDon SET TongTien = ("
                + "    SELECT COALESCE(SUM(SoLuong * DonGia), 0) "
                + "    FROM ChiTietHoaDon WHERE MaHD = ?"
                + ") WHERE MaHD = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHD);
            ps.setInt(2, maHD);
            ps.executeUpdate();
        }
    }

    // 1. THÊM DÒNG (trừ tồn kho + cập nhật TongTien)
    public void themChiTiet(int maHD, int maSP, int soLuong) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            conn.setAutoCommit(false);

            // Kiểm tra trùng sản phẩm trong cùng hóa đơn
            String sqlCheckDup = "SELECT 1 FROM ChiTietHoaDon WHERE MaHD = ? AND MaSP = ? LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(sqlCheckDup)) {
                ps.setInt(1, maHD);
                ps.setInt(2, maSP);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        throw new SQLException("Sản phẩm này đã có trong hóa đơn! Hãy chọn dòng đó và bấm Cập nhật SL.");
                    }
                }
            }

            // Lấy giá bán và kiểm tra tồn kho
            long giaBan;
            int tonKho;
            String sqlSP = "SELECT GiaBan, SoLuongTon FROM SanPham WHERE MaSP = ? FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(sqlSP)) {
                ps.setInt(1, maSP);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Không tìm thấy sản phẩm!");
                    }
                    giaBan = rs.getLong("GiaBan");
                    tonKho = rs.getInt("SoLuongTon");
                }
            }
            if (tonKho < soLuong) {
                throw new SQLException("Tồn kho không đủ! Hiện chỉ còn " + tonKho + " sản phẩm.");
            }

            // Insert vào ChiTietHoaDon
            String sqlIns = "INSERT INTO ChiTietHoaDon (MaHD, MaSP, SoLuong, DonGia) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlIns)) {
                ps.setInt(1, maHD);
                ps.setInt(2, maSP);
                ps.setInt(3, soLuong);
                ps.setLong(4, giaBan);
                ps.executeUpdate();
            }

            // Trừ tồn kho
            String sqlTon = "UPDATE SanPham SET SoLuongTon = SoLuongTon - ? WHERE MaSP = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlTon)) {
                ps.setInt(1, soLuong);
                ps.setInt(2, maSP);
                ps.executeUpdate();
            }

            capNhatTongTien(conn, maHD);
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) {}
            }
            throw e;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) {}
            }
        }
    }

    // 2. SỬA SỐ LƯỢNG (giữ nguyên DonGia gốc, cộng/trừ phần chênh lệch tồn kho)
    public void suaChiTiet(int maCT, int slMoi) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            conn.setAutoCommit(false);

            int maHD, maSP, slCu;
            String sqlOld = "SELECT MaHD, MaSP, SoLuong FROM ChiTietHoaDon WHERE MaCT = ? FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(sqlOld)) {
                ps.setInt(1, maCT);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Không tìm thấy dòng chi tiết!");
                    }
                    maHD = rs.getInt("MaHD");
                    maSP = rs.getInt("MaSP");
                    slCu = rs.getInt("SoLuong");
                }
            }

            int chenh = slMoi - slCu;
            if (chenh > 0) {
                String sqlTonCheck = "SELECT SoLuongTon FROM SanPham WHERE MaSP = ? FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(sqlTonCheck)) {
                    ps.setInt(1, maSP);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            int tonKho = rs.getInt("SoLuongTon");
                            if (tonKho < chenh) {
                                throw new SQLException("Tồn kho không đủ để tăng thêm " + chenh + "! Hiện chỉ còn " + tonKho + ".");
                            }
                        }
                    }
                }
            }

            // Chỉ cập nhật SoLuong, giữ nguyên DonGia gốc
            String sqlUpd = "UPDATE ChiTietHoaDon SET SoLuong = ? WHERE MaCT = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlUpd)) {
                ps.setInt(1, slMoi);
                ps.setInt(2, maCT);
                ps.executeUpdate();
            }

            // Cập nhật tồn kho theo chênh lệch (chenh > 0 là trừ thêm, chenh < 0 là hoàn lại)
            String sqlTon = "UPDATE SanPham SET SoLuongTon = SoLuongTon - ? WHERE MaSP = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlTon)) {
                ps.setInt(1, chenh);
                ps.setInt(2, maSP);
                ps.executeUpdate();
            }

            capNhatTongTien(conn, maHD);
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) {}
            }
            throw e;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) {}
            }
        }
    }

    // 3. XÓA DÒNG (hoàn lại tồn kho + cập nhật TongTien về 0 nếu xóa dòng cuối)
    public void xoaChiTiet(int maCT) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            conn.setAutoCommit(false);

            int maHD, maSP, slCu;
            String sqlOld = "SELECT MaHD, MaSP, SoLuong FROM ChiTietHoaDon WHERE MaCT = ? FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(sqlOld)) {
                ps.setInt(1, maCT);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Không tìm thấy dòng chi tiết!");
                    }
                    maHD = rs.getInt("MaHD");
                    maSP = rs.getInt("MaSP");
                    slCu = rs.getInt("SoLuong");
                }
            }

            String sqlDel = "DELETE FROM ChiTietHoaDon WHERE MaCT = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlDel)) {
                ps.setInt(1, maCT);
                ps.executeUpdate();
            }

            // Hoàn lại tồn kho
            String sqlTon = "UPDATE SanPham SET SoLuongTon = SoLuongTon + ? WHERE MaSP = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlTon)) {
                ps.setInt(1, slCu);
                ps.setInt(2, maSP);
                ps.executeUpdate();
            }

            capNhatTongTien(conn, maHD);
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) {}
            }
            throw e;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) {}
            }
        }
    }
    
    public List<Object[]> timKiemChiTiet(int maHD, String keyword) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT ct.MaCT, sp.TenSP, sp.Size, sp.MauSac, ct.SoLuong, ct.DonGia "
                + "FROM ChiTietHoaDon ct "
                + "JOIN SanPham sp ON ct.MaSP = sp.MaSP "
                + "WHERE ct.MaHD = ? "
                + "  AND (sp.TenSP LIKE ? OR sp.Size LIKE ? OR sp.MauSac LIKE ?) "
                + "ORDER BY ct.MaCT ASC";
        String kw = "%" + keyword + "%";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHD);
            ps.setString(2, kw);
            ps.setString(3, kw);
            ps.setString(4, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[] {
                        rs.getInt("MaCT"),       // 0
                        rs.getString("TenSP"),   // 1
                        rs.getString("Size"),    // 2
                        rs.getString("MauSac"),  // 3
                        rs.getInt("SoLuong"),    // 4
                        rs.getLong("DonGia")     // 5
                    });
                }
            }
        }
        return list;
    }
}