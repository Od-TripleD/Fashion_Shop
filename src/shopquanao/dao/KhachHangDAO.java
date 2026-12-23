package shopquanao.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import shopquanao.model.KhachHang;
import shopquanao.util.DBConnect;

/** DAO: nơi chứa toàn bộ câu SQL của bảng KhachHang. */
public class KhachHangDAO {

    private static final String SELECT =
            "SELECT MaKH, HoTen, GioiTinh, SDT, Email, DiaChi FROM KhachHang ";

    private KhachHang mapRow(ResultSet rs) throws SQLException {
        return new KhachHang(rs.getInt("MaKH"), rs.getString("HoTen"), rs.getString("GioiTinh"),
                rs.getString("SDT"), rs.getString("Email"), rs.getString("DiaChi"));
    }

    public List<KhachHang> getAll() throws SQLException {
        List<KhachHang> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT + "ORDER BY MaKH");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Tìm theo họ tên HOẶC số điện thoại. */
    public List<KhachHang> search(String keyword) throws SQLException {
        String sql = SELECT + "WHERE HoTen LIKE ? OR SDT LIKE ? ORDER BY MaKH";
        List<KhachHang> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /** MaKH tự tăng nên không đưa vào INSERT. */
    public boolean insert(KhachHang x) throws SQLException {
        String sql = "INSERT INTO KhachHang (HoTen, GioiTinh, SDT, Email, DiaChi) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ganThamSo(ps, x);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(KhachHang x) throws SQLException {
        String sql = "UPDATE KhachHang SET HoTen = ?, GioiTinh = ?, SDT = ?, Email = ?, DiaChi = ? WHERE MaKH = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ganThamSo(ps, x);
            ps.setInt(6, x.getMaKH());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int maKH) throws SQLException {
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM KhachHang WHERE MaKH = ?")) {
            ps.setInt(1, maKH);
            return ps.executeUpdate() > 0;
        }
    }

    // 5 tham số đầu giống nhau ở INSERT và UPDATE
    private void ganThamSo(PreparedStatement ps, KhachHang x) throws SQLException {
        ps.setString(1, x.getHoTen());
        ps.setString(2, x.getGioiTinh());
        ps.setString(3, x.getSdt());
        ps.setString(4, x.getEmail());
        ps.setString(5, x.getDiaChi());
    }

    /** Chạy riêng (Shift+F6) để test DAO trước khi làm Form. */
    public static void main(String[] args) throws SQLException {
        for (KhachHang x : new KhachHangDAO().getAll()) {
            System.out.println(x.getMaKH() + " | " + x);
        }
    }
}
