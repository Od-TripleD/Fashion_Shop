/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package shopquanao.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import shopquanao.model.MucLoai;
import shopquanao.util.DBConnect;
import shopquanao.model.SanPham;

/**
 *
 * @author MSI
 */
public class SanPhamDAO {

    private static final String SELECT_CHUNG
            = "SELECT sp.MaSP, sp.TenSP, sp.MaLoai, l.TenLoai, sp.Size, sp.MauSac, "
            + "sp.GiaBan, sp.SoLuongTon, sp.MoTa "
            + "FROM SanPham sp JOIN LoaiSanPham l ON sp.MaLoai = l.MaLoai ";

    private SanPham docDong(ResultSet ketQua) throws SQLException {
        return new SanPham(
                ketQua.getInt("MaSP"),
                ketQua.getString("TenSP"),
                ketQua.getInt("MaLoai"),
                ketQua.getString("TenLoai"),
                ketQua.getString("Size"),
                ketQua.getString("MauSac"),
                ketQua.getLong("GiaBan"),
                ketQua.getInt("SoLuongTon"),
                ketQua.getString("MoTa"));
    }

    public List<SanPham> layTatCa() throws SQLException {
        return loc(null, 0, null, null);
    }

    public List<SanPham> timKiem(String tuKhoa) throws SQLException {
        return loc(tuKhoa, 0, null, null);
    }

    public List<SanPham> loc(String tuKhoa, int maLoai, Long giaTu, Long giaDen) throws SQLException {
        StringBuilder cauSQL = new StringBuilder(SELECT_CHUNG);

        cauSQL.append("Where 1=1 ");

        List<Object> thamSo = new ArrayList<>();

        if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
            cauSQL.append("AND sp.TenSP LIKE ? ");
            thamSo.add("%" + tuKhoa.trim() + "%");
        }

        if (maLoai > 0) {
            cauSQL.append("AND sp.MaLoai = ? ");
            thamSo.add(maLoai);
        }

        if (giaTu != null) {
            cauSQL.append("AND sp.GiaBan >= ? ");
            thamSo.add(giaTu);
        }

        if (giaDen != null) {
            cauSQL.append("AND sp.GiaBan <= ? ");
            thamSo.add(giaDen);
        }

        cauSQL.append(" ORDER BY sp.maSP");

        List<SanPham> danhSach = new ArrayList<>();

        try (Connection conn = DBConnect.getConnection(); 
             PreparedStatement pt = conn.prepareStatement(cauSQL.toString())) {

            for (int i = 0; i < thamSo.size(); i++) {
                pt.setObject(i + 1, thamSo.get(i));
            }

            try (ResultSet rs = pt.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(docDong(rs));
                }
            }
        }

        return danhSach;
    }

    public List<MucLoai> layDanhSachLoai() throws SQLException {
        String cauSQL = "SELECT MaLoai, TenLoai FROM LoaiSanPham ORDER BY MaLoai";

        List<MucLoai> danhSach = new ArrayList<>();

        try (Connection conn = DBConnect.getConnection(); 
             PreparedStatement pt = conn.prepareStatement(cauSQL); 
             ResultSet rs = pt.executeQuery()) {

            while (rs.next()) {
                danhSach.add(new MucLoai(
                        rs.getInt("MaLoai"),
                        rs.getString("TenLoai")));
            }
        }

        return danhSach;
    }

    public boolean them(SanPham sp) throws SQLException {
        String cauSQL = "INSERT INTO SanPham (TenSP, MaLoai, Size, MauSac, GiaBan, SoLuongTon, MoTa) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnect.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(cauSQL)) {

            ps.setString(1, sp.getTenSP());
            ps.setInt(2, sp.getMaLoai());
            ps.setString(3, sp.getKichCo());
            ps.setString(4, sp.getMauSac());
            ps.setLong(5, sp.getGiaBan());
            ps.setInt(6, sp.getSoLuongTon());
            ps.setString(7, sp.getMoTa());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(SanPham sp) throws SQLException {
        String cauSQL = "UPDATE SanPham SET TenSP = ?, MaLoai = ?, Size = ?, MauSac = ?, "
                + "GiaBan = ?, SoLuongTon = ?, MoTa = ? WHERE MaSP = ?";

        try (Connection conn = DBConnect.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(cauSQL)) {

            ps.setString(1, sp.getTenSP());
            ps.setInt(2, sp.getMaLoai());
            ps.setString(3, sp.getKichCo());
            ps.setString(4, sp.getMauSac());
            ps.setLong(5, sp.getGiaBan());
            ps.setInt(6, sp.getSoLuongTon());
            ps.setString(7, sp.getMoTa());
            ps.setInt(8, sp.getMaSP());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean xoa(int maSP) throws SQLException {
        String cauSQL = "DELETE FROM SanPham WHERE MaSP = ?";

        try (Connection conn = DBConnect.getConnection(); 
             PreparedStatement ps = conn.prepareStatement(cauSQL)) {

            ps.setInt(1, maSP);
            return ps.executeUpdate() > 0;
        }
    }

    public static void main(String[] args) throws SQLException {
        SanPhamDAO dao = new SanPhamDAO();
        System.out.println("layTatCa = " + dao.layTatCa().size());
        System.out.println("loai Ao khoac (3) = " + dao.loc(null, 3, null, null).size());
        System.out.println("gia 150k-300k = " + dao.loc(null, 0, 150000L, 300000L).size());
        System.out.println("khoac + 300k-400k = " + dao.loc(null, 3, 300000L, 400000L).size());
        System.out.println("tim 'ao thun' = " + dao.timKiem("áo thun").size());
        System.out.println("so loai combobox = " + dao.layDanhSachLoai().size());
    }
}
