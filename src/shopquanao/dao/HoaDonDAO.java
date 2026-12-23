package shopquanao.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import shopquanao.model.HoaDon;
import shopquanao.util.DBConnect;

public class HoaDonDAO {

    // Class nhỏ dùng riêng để đổ ComboBox Khách hàng (hiện "Tên - SĐT" nhưng giữ được maKH)
    public static class KhachHangItem {
        private int maKH;
        private String hoTen;
        private String sdt;

        public KhachHangItem(int maKH, String hoTen, String sdt) {
            this.maKH = maKH;
            this.hoTen = hoTen;
            this.sdt = sdt;
        }

        public int getMaKH() {
            return maKH;
        }

        @Override
        public String toString() {
            return hoTen + " - " + sdt;
        }
    }

    // Đọc 1 dòng dữ liệu từ ResultSet chuyển thành đối tượng HoaDon
    private HoaDon mapRow(ResultSet rs) throws SQLException {
        return new HoaDon(
                rs.getInt("MaHD"),
                rs.getInt("MaKH"),
                rs.getString("HoTen"),
                rs.getTimestamp("NgayLap"),
                rs.getString("TrangThai"),
                rs.getLong("TongTien"),
                rs.getString("GhiChu")
        );
    }

    // 1. Lấy toàn bộ hóa đơn (JOIN KhachHang để lấy tên khách)
    public List<HoaDon> getAll() throws SQLException {
        String sql = "SELECT hd.MaHD, hd.MaKH, kh.HoTen, hd.NgayLap, hd.TrangThai, hd.TongTien, hd.GhiChu "
                   + "FROM HoaDon hd JOIN KhachHang kh ON hd.MaKH = kh.MaKH "
                   + "ORDER BY hd.MaHD";
        List<HoaDon> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    // 2. Tìm kiếm cơ bản theo mã hóa đơn hoặc tên khách
    public List<HoaDon> search(String keyword) throws SQLException {
        String sql = "SELECT hd.MaHD, hd.MaKH, kh.HoTen, hd.NgayLap, hd.TrangThai, hd.TongTien, hd.GhiChu "
                   + "FROM HoaDon hd JOIN KhachHang kh ON hd.MaKH = kh.MaKH "
                   + "WHERE CAST(hd.MaHD AS CHAR) LIKE ? OR kh.HoTen LIKE ? "
                   + "ORDER BY hd.MaHD";
        List<HoaDon> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String key = "%" + keyword + "%";
            ps.setString(1, key);
            ps.setString(2, key);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // Hàm lọc nâng cao cho Form: Từ khóa + Trạng thái + Khoảng ngày (yyyy-MM-dd)
    public List<HoaDon> filter(String keyword, String trangThai, String tuNgay, String denNgay) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT hd.MaHD, hd.MaKH, kh.HoTen, hd.NgayLap, hd.TrangThai, hd.TongTien, hd.GhiChu "
              + "FROM HoaDon hd JOIN KhachHang kh ON hd.MaKH = kh.MaKH WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isEmpty()) {
            sql.append("AND (CAST(hd.MaHD AS CHAR) LIKE ? OR kh.HoTen LIKE ?) ");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        if (trangThai != null && !trangThai.equals("Tất cả")) {
            sql.append("AND hd.TrangThai = ? ");
            params.add(trangThai);
        }
        if (tuNgay != null && !tuNgay.isEmpty()) {
            sql.append("AND DATE(hd.NgayLap) >= ? ");
            params.add(tuNgay);
        }
        if (denNgay != null && !denNgay.isEmpty()) {
            sql.append("AND DATE(hd.NgayLap) <= ? ");
            params.add(denNgay);
        }
        sql.append("ORDER BY hd.MaHD");

        List<HoaDon> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // Tính tổng doanh thu và số lượng hóa đơn "Đã thanh toán" theo bộ lọc hiện tại
    // Trả về mảng long[2]: [0] = tổng tiền, [1] = số hóa đơn
    public long[] getDoanhThu(String keyword, String tuNgay, String denNgay) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COALESCE(SUM(hd.TongTien), 0) AS DoanhThu, COUNT(*) AS SoHD "
              + "FROM HoaDon hd JOIN KhachHang kh ON hd.MaKH = kh.MaKH "
              + "WHERE hd.TrangThai = 'Đã thanh toán' ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isEmpty()) {
            sql.append("AND (CAST(hd.MaHD AS CHAR) LIKE ? OR kh.HoTen LIKE ?) ");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        if (tuNgay != null && !tuNgay.isEmpty()) {
            sql.append("AND DATE(hd.NgayLap) >= ? ");
            params.add(tuNgay);
        }
        if (denNgay != null && !denNgay.isEmpty()) {
            sql.append("AND DATE(hd.NgayLap) <= ? ");
            params.add(denNgay);
        }

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new long[]{rs.getLong("DoanhThu"), rs.getLong("SoHD")};
                }
            }
        }
        return new long[]{0, 0};
    }

    // 3. Thêm hóa đơn mới: mặc định TrangThai = "Chờ xử lý", TongTien = 0
    public boolean insert(HoaDon hd) throws SQLException {
        String sql = "INSERT INTO HoaDon (MaKH, NgayLap, TrangThai, TongTien, GhiChu) VALUES (?, ?, 'Chờ xử lý', 0, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hd.getmaKH());
            ps.setTimestamp(2, hd.getngayLap());
            ps.setString(3, hd.getghiChu());
            return ps.executeUpdate() > 0;
        }
    }

    // 4. Sửa hóa đơn: KHÔNG cập nhật TongTien
    public boolean update(HoaDon hd) throws SQLException {
        String sql = "UPDATE HoaDon SET MaKH = ?, NgayLap = ?, TrangThai = ?, GhiChu = ? WHERE MaHD = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hd.getmaKH());
            ps.setTimestamp(2, hd.getngayLap());
            ps.setString(3, hd.gettrangThai());
            ps.setString(4, hd.getghiChu());
            ps.setInt(5, hd.getmaHD());
            return ps.executeUpdate() > 0;
        }
    }

    // Kiểm tra hóa đơn đã có dòng chi tiết nào chưa
    public boolean coChiTiet(int maHD) throws SQLException {
        String sql = "SELECT COUNT(*) FROM ChiTietHoaDon WHERE MaHD = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    // 5. Xóa hóa đơn (chỉ xóa khi chưa có chi tiết)
    public boolean delete(int maHD) throws SQLException {
        if (coChiTiet(maHD)) {
            throw new SQLException("Hóa đơn đã có chi tiết, hãy đổi trạng thái sang Đã hủy");
        }
        String sql = "DELETE FROM HoaDon WHERE MaHD = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maHD);
            return ps.executeUpdate() > 0;
        }
    }

    // Lấy danh sách khách hàng để đổ vào ComboBox trên FormHoaDon
    public List<KhachHangItem> getAllKhachHang() throws SQLException {
        String sql = "SELECT MaKH, HoTen, SDT FROM KhachHang ORDER BY MaKH";
        List<KhachHangItem> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new KhachHangItem(
                        rs.getInt("MaKH"),
                        rs.getString("HoTen"),
                        rs.getString("SDT")
                ));
            }
        }
        return list;
    }

    // Hàm main test nhanh DAO theo đúng tiến độ Ngày 2-3 trong kế hoạch
    public static void main(String[] args) {
        try {
            HoaDonDAO dao = new HoaDonDAO();
            System.out.println("Tổng số hóa đơn: " + dao.getAll().size());
            long[] dt = dao.getDoanhThu("", "", "");
            System.out.println("Doanh thu đã thanh toán: " + dt[0] + " đ (" + dt[1] + " hóa đơn)");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}