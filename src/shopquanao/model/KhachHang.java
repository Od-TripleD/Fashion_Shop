package shopquanao.model;

/** MODEL: 1 đối tượng = 1 dòng của bảng KhachHang. */
public class KhachHang {
    private int maKH;
    private String hoTen;
    private String gioiTinh;
    private String sdt;
    private String email;
    private String diaChi;

    public KhachHang() {
    }

    public KhachHang(int maKH, String hoTen, String gioiTinh, String sdt, String email, String diaChi) {
        this.maKH = maKH;
        this.hoTen = hoTen;
        this.gioiTinh = gioiTinh;
        this.sdt = sdt;
        this.email = email;
        this.diaChi = diaChi;
    }

    public int getMaKH() { return maKH; }
    public void setMaKH(int maKH) { this.maKH = maKH; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }
    public String getSdt() { return sdt; }
    public void setSdt(String sdt) { this.sdt = sdt; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

    @Override
    public String toString() {
        return hoTen + " - " + sdt;
    }
}
