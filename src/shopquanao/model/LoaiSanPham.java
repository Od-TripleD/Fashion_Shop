package shopquanao.model;

/**
 * MODEL: 1 đối tượng = 1 dòng của bảng LoaiSanPham.
 * Tên field trùng tên cột SQL (MaLoai -> maLoai, TenLoai -> tenLoai...).
 * Model chỉ chứa dữ liệu, KHÔNG chứa code SQL hay code giao diện.
 */
public class LoaiSanPham {
    private int maLoai;
    private String tenLoai;
    private String moTa;

    public LoaiSanPham() {
    }

    public LoaiSanPham(int maLoai, String tenLoai, String moTa) {
        this.maLoai = maLoai;
        this.tenLoai = tenLoai;
        this.moTa = moTa;
    }

    public int getMaLoai() { return maLoai; }
    public void setMaLoai(int maLoai) { this.maLoai = maLoai; }

    public String getTenLoai() { return tenLoai; }
    public void setTenLoai(String tenLoai) { this.tenLoai = tenLoai; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    // Để JComboBox hiển thị tên loại (dùng khi TV khác cần đổ combobox)
    @Override
    public String toString() {
        return tenLoai;
    }
}