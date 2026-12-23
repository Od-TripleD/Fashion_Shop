
package shopquanao.model;
import java.sql.Timestamp; // yyyy-MM-dd  xử lý ngày giờ


public class HoaDon {
    private int maHD;
    private int maKH;
    private String tenKH; // Có thể JOIN được vào bảng KhachHang
    private Timestamp ngayLap;
    private String trangThai;
    private long tongTien;
    private String ghiChu;
    
    public HoaDon(){}
    
    public HoaDon(int maHD, int maKH, String tenKH, Timestamp ngayLap, String trangThai, long tongTien, String ghiChu){
        this.maHD = maHD;
        this.maKH = maKH;
        this.tenKH = tenKH;
        this.ngayLap = ngayLap;
        this.trangThai = trangThai;
        this.tongTien = tongTien;
        this.ghiChu = ghiChu;
     }
    // set, get: lấy hoặc có thể thay đổi giá trị của các thuộc tính 
    
    public int getmaHD(){
        return maHD;
    }
    
    public void setmaHD(int maHD){
        this.maHD = maHD;
    }
    
    
    public int getmaKH(){
        return maKH;
    }
    
    public void setmaKH(int maKH){
        this.maKH = maKH;
    }
    
    
    public String gettenKH(){
        return tenKH;
    }   
    
    public void settenKH(String tenKH){
        this.tenKH = tenKH;
    }
    
    
    public Timestamp getngayLap(){
        return ngayLap;
    }
    
    public void setngayLap(Timestamp ngayLap){
        this.ngayLap = ngayLap;
    }
    
    
    public String gettrangThai(){
        return trangThai;
    }
    
    public void settrangThai(String trangThai){
        this.trangThai = trangThai;
    }
    
    
    public long gettongTien(){
        return tongTien;
    }
    
    public void settongTien(long tongTien){
        this.tongTien = tongTien;
    }
    
    public String getghiChu(){
        return ghiChu;
    }
    
    public void setghiChu(String ghiChu){
        this.ghiChu = ghiChu;
    }
}
