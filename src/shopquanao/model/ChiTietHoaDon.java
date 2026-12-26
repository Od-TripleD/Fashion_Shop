package shopquanao.model;

/**
 * MODEL: 1 đối tượng = 1 dòng của bảng ChiTietHoaDon.
 * Tên field camelCase trùng tên cột SQL (MaCT -> maCT, MaHD -> maHD...).
 * Model chỉ chứa dữ liệu, KHÔNG chứa code SQL hay code giao diện.
 */
public class ChiTietHoaDon {

    private int maCT;
    private int maHD;
    private int maSP;
    private int soLuong;
    private long donGia; // cột DECIMAL dùng long

    public ChiTietHoaDon() {
    }

    public ChiTietHoaDon(int maCT, int maHD, int maSP, int soLuong, long donGia) {
        this.maCT = maCT;
        this.maHD = maHD;
        this.maSP = maSP;
        this.soLuong = soLuong;
        this.donGia = donGia;
    }

    public ChiTietHoaDon(int maHD, int maSP, int soLuong, long donGia) {
        this(0, maHD, maSP, soLuong, donGia);
    }

    public int getMaCT() {
        return maCT;
    }

    public void setMaCT(int maCT) {
        this.maCT = maCT;
    }

    public int getMaHD() {
        return maHD;
    }

    public void setMaHD(int maHD) {
        this.maHD = maHD;
    }

    public int getMaSP() {
        return maSP;
    }

    public void setMaSP(int maSP) {
        this.maSP = maSP;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public long getDonGia() {
        return donGia;
    }

    public void setDonGia(long donGia) {
        this.donGia = donGia;
    }

    /** Thành tiền của dòng chi tiết = Số lượng * Đơn giá. */
    public long getThanhTien() {
        return donGia * soLuong;
    }

    @Override
    public String toString() {
        return "CT#" + maCT + " [HD=" + maHD + ", SP=" + maSP
                + ", SL=" + soLuong + ", DonGia=" + donGia + "]";
    }
}
