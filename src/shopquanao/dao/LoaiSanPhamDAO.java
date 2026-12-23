package shopquanao.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import shopquanao.model.LoaiSanPham;
import shopquanao.util.DBConnect;

public class LoaiSanPhamDAO {

    // Đổi 1 dòng ResultSet thành 1 object
    private LoaiSanPham mapRow(ResultSet rs) throws SQLException {
        return new LoaiSanPham(
                rs.getInt("MaLoai"),
                rs.getString("TenLoai"),
                rs.getString("MoTa"));
    }

    public List<LoaiSanPham> getAll() throws SQLException {
        String sql = "SELECT MaLoai, TenLoai, MoTa FROM LoaiSanPham ORDER BY MaLoai";
        List<LoaiSanPham> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<LoaiSanPham> search(String keyword) throws SQLException {
        String sql = "SELECT MaLoai, TenLoai, MoTa FROM LoaiSanPham "
                + "WHERE TenLoai LIKE ? ORDER BY MaLoai";
        List<LoaiSanPham> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean insert(LoaiSanPham x) throws SQLException {
        String sql = "INSERT INTO LoaiSanPham (TenLoai, MoTa) VALUES (?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, x.getTenLoai());
            ps.setString(2, x.getMoTa());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(LoaiSanPham x) throws SQLException {
        String sql = "UPDATE LoaiSanPham SET TenLoai = ?, MoTa = ? WHERE MaLoai = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, x.getTenLoai());
            ps.setString(2, x.getMoTa());
            ps.setInt(3, x.getMaLoai());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int maLoai) throws SQLException {
        String sql = "DELETE FROM LoaiSanPham WHERE MaLoai = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maLoai);
            return ps.executeUpdate() > 0;
        }
    }

    // Test tạm, chạy xong thì xóa
    public static void main(String[] args) throws SQLException {
        for (LoaiSanPham x : new LoaiSanPhamDAO().getAll()) {
            System.out.println(x.getMaLoai() + " - " + x.getTenLoai());
        }
    }
}