package shopquanao.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import shopquanao.util.DBConnect;

/**
 * DAO cho bảng ChiTietHoaDon.
 * Mọi thao tác Thêm / Sửa / Xóa đều dùng TRANSACTION để đồng bộ:
 *   (1) Bảng ChiTietHoaDon
 *   (2) Tồn kho SanPham.SoLuongTon
 *   (3) Tổng tiền HoaDon.TongTien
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
    }

    /** Lấy danh sách dòng chi tiết theo hóa đơn, có hỗ trợ lọc từ khóa theo tên/size/màu. */
    public List<ChiTietRow> getByHoaDon(int maHD, String keyword) throws SQLException {
        List<ChiTietRow> list = new ArrayList<>();
        String kw = keyword == null ? "" : keyword.trim();

        String sql = """
            SELECT ct.MaCT, ct.MaHD, ct.MaSP, sp.TenSP, sp.Size, sp.MauSac, ct.SoLuong, ct.DonGia
            FROM ChiTietHoaDon ct
            JOIN SanPham sp ON ct.MaSP = sp.MaSP
            WHERE ct.MaHD = ?
              AND (? = '' OR sp.TenSP LIKE ? OR sp.Size LIKE ? OR sp.MauSac LIKE ?)
            ORDER BY ct.MaCT ASC
            """;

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
                            rs.getLong("DonGia")
                    ));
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

    /** Kiểm tra trạng thái hiện tại của hóa đơn trực tiếp từ DB. */
    public String getTrangThaiHoaDon(Connection conn, int maHD) throws SQLException {
        String sql = "SELECT TrangThai FROM HoaDon WHERE MaHD = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("TrangThai") : null;
            }
        }
    }

    /**
     * (1) THÊM dòng chi tiết — Transaction:
     * INSERT ChiTietHoaDon -> trừ SoLuongTon -> cập nhật HoaDon.TongTien.
     */
    public void themChiTiet(int maHD, int maSP, int soLuong, long donGia) throws SQLException {
        if (soLuong <= 0) {
            throw new SQLException("Số lượng phải lớn hơn 0.");
        }

        String sqlInsert = "INSERT INTO ChiTietHoaDon (MaHD, MaSP, SoLuong, DonGia) VALUES (?, ?, ?, ?)";
        String sqlTruKho = "UPDATE SanPham SET SoLuongTon = SoLuongTon - ? WHERE MaSP = ? AND SoLuongTon >= ?";

        try (Connection conn = DBConnect.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String trangThai = getTrangThaiHoaDon(conn, maHD);
                if (!"Chờ xử lý".equals(trangThai)) {
                    throw new SQLException("Chỉ được sửa chi tiết khi hóa đơn đang \"Chờ xử lý\".");
                }

                // 1. Trừ tồn kho có kiểm tra điều kiện đủ hàng
                try (PreparedStatement ps = conn.prepareStatement(sqlTruKho)) {
                    ps.setInt(1, soLuong);
                    ps.setInt(2, maSP);
                    ps.setInt(3, soLuong);
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Tồn kho không đủ để thêm số lượng này.");
                    }
                }

                // 2. Thêm dòng chi tiết
                try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                    ps.setInt(1, maHD);
                    ps.setInt(2, maSP);
                    ps.setInt(3, soLuong);
                    ps.setLong(4, donGia);
                    ps.executeUpdate();
                }

                // 3. Cập nhật TongTien cho HoaDon
                capNhatTongTien(conn, maHD);

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * (2) SỬA số lượng dòng chi tiết (không đổi sản phẩm, giữ nguyên DonGia) — Transaction:
     * Bù/trừ kho theo chênh lệch -> UPDATE SoLuong -> cập nhật HoaDon.TongTien.
     */
    public void suaSoLuong(int maCT, int maHD, int maSP, int soLuongCu, int soLuongMoi) throws SQLException {
        if (soLuongMoi <= 0) {
            throw new SQLException("Số lượng mới phải lớn hơn 0.");
        }
        int chenh = soLuongMoi - soLuongCu;
        if (chenh == 0) {
            return;
        }

        String sqlUpdateCT = "UPDATE ChiTietHoaDon SET SoLuong = ? WHERE MaCT = ? AND MaHD = ?";
        String sqlTruKho   = "UPDATE SanPham SET SoLuongTon = SoLuongTon - ? WHERE MaSP = ? AND SoLuongTon >= ?";
        String sqlCongKho  = "UPDATE SanPham SET SoLuongTon = SoLuongTon + ? WHERE MaSP = ?";

        try (Connection conn = DBConnect.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String trangThai = getTrangThaiHoaDon(conn, maHD);
                if (!"Chờ xử lý".equals(trangThai)) {
                    throw new SQLException("Chỉ được sửa chi tiết khi hóa đơn đang \"Chờ xử lý\".");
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

                // 2. Cập nhật số lượng dòng chi tiết (giữ nguyên DonGia)
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdateCT)) {
                    ps.setInt(1, soLuongMoi);
                    ps.setInt(2, maCT);
                    ps.setInt(3, maHD);
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Không tìm thấy dòng chi tiết để cập nhật.");
                    }
                }

                // 3. Cập nhật TongTien cho HoaDon
                capNhatTongTien(conn, maHD);

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * (3) XÓA dòng chi tiết — Transaction:
     * DELETE ChiTietHoaDon -> cộng lại tồn kho -> cập nhật HoaDon.TongTien.
     */
    public void xoaChiTiet(int maCT, int maHD, int maSP, int soLuong) throws SQLException {
        String sqlDelete  = "DELETE FROM ChiTietHoaDon WHERE MaCT = ? AND MaHD = ?";
        String sqlCongKho = "UPDATE SanPham SET SoLuongTon = SoLuongTon + ? WHERE MaSP = ?";

        try (Connection conn = DBConnect.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String trangThai = getTrangThaiHoaDon(conn, maHD);
                if (!"Chờ xử lý".equals(trangThai)) {
                    throw new SQLException("Chỉ được xóa chi tiết khi hóa đơn đang \"Chờ xử lý\".");
                }

                // 1. Xóa dòng chi tiết
                try (PreparedStatement ps = conn.prepareStatement(sqlDelete)) {
                    ps.setInt(1, maCT);
                    ps.setInt(2, maHD);
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Không tìm thấy dòng chi tiết để xóa.");
                    }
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
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /** Tính lại và lưu TongTien vào bảng HoaDon (dùng chung trong cả 3 transaction). */
    private void capNhatTongTien(Connection conn, int maHD) throws SQLException {
        String sql = """
            UPDATE HoaDon
            SET TongTien = (
                SELECT COALESCE(SUM(SoLuong * DonGia), 0)
                FROM ChiTietHoaDon
                WHERE MaHD = ?
            )
            WHERE MaHD = ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHD);
            ps.setInt(2, maHD);
            ps.executeUpdate();
        }
    }
}