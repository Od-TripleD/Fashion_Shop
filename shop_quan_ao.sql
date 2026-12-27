-- =====================================================================
-- PROJECT: SHOP BAN QUAN AO (Java Swing + MySQL/XAMPP)
-- 6 bang: LoaiSanPham, SanPham, KhachHang, HoaDon, ChiTietHoaDon, TaiKhoan
-- Cach chay: phpMyAdmin -> tab SQL -> dan toan bo file -> Go
-- =====================================================================

-- Tao CSDL, dung utf8mb4 de luu tieng Viet co dau khong bi loi font
CREATE DATABASE IF NOT EXISTS shop_quan_ao
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE shop_quan_ao;

-- ---------------------------------------------------------------------
-- XOA BANG CU (theo thu tu NGUOC voi khoa ngoai: bang con xoa truoc)
-- Cho phep chay lai file nhieu lan de reset du lieu mau
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS ChiTietHoaDon;
DROP TABLE IF EXISTS HoaDon;
DROP TABLE IF EXISTS SanPham;
DROP TABLE IF EXISTS KhachHang;
DROP TABLE IF EXISTS LoaiSanPham;
DROP TABLE IF EXISTS TaiKhoan;

-- ---------------------------------------------------------------------
-- BANG 1: LoaiSanPham (danh muc) -- bang goc, khong phu thuoc bang nao
-- ---------------------------------------------------------------------
CREATE TABLE LoaiSanPham (
    MaLoai   INT AUTO_INCREMENT PRIMARY KEY,   -- khoa chinh, tu tang
    TenLoai  VARCHAR(100) NOT NULL UNIQUE,     -- ten loai, khong trung
    MoTa     VARCHAR(255)                      -- mo ta ngan (co the NULL)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- BANG 2: SanPham -- thuoc 1 loai (N-1 voi LoaiSanPham)
-- Moi dong = 1 bien the (cung ten nhung khac Size/Mau la 2 dong rieng)
-- -> giu thiet ke don gian, khong can bang Size/Mau rieng
-- ---------------------------------------------------------------------
CREATE TABLE SanPham (
    MaSP        INT AUTO_INCREMENT PRIMARY KEY,
    TenSP       VARCHAR(150) NOT NULL,
    MaLoai      INT NOT NULL,                  -- FK -> LoaiSanPham
    Size        VARCHAR(10)  NOT NULL,         -- S, M, L, XL, 29, 30... hoac Free
    MauSac      VARCHAR(50)  NOT NULL,
    GiaBan      DECIMAL(12,0) NOT NULL,        -- VND, khong co phan le
    SoLuongTon  INT NOT NULL DEFAULT 0,
    MoTa        VARCHAR(255),
    -- RESTRICT: khong cho xoa loai neu con san pham thuoc loai do
    CONSTRAINT fk_sp_loai FOREIGN KEY (MaLoai) REFERENCES LoaiSanPham(MaLoai)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- BANG 3: KhachHang -- bang goc, doc lap
-- ---------------------------------------------------------------------
CREATE TABLE KhachHang (
    MaKH     INT AUTO_INCREMENT PRIMARY KEY,
    HoTen    VARCHAR(100) NOT NULL,
    GioiTinh VARCHAR(10)  NOT NULL DEFAULT 'Nam',   -- Nam / Nu / Khac
    SDT      VARCHAR(15)  NOT NULL UNIQUE,          -- SDT khong trung
    Email    VARCHAR(100),
    DiaChi   VARCHAR(255)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- BANG 4: HoaDon (phan "dau" hoa don) -- thuoc 1 khach hang
-- TongTien la cot luu san (de hien thi nhanh); code Java phai cap nhat
-- lai moi khi them/sua/xoa chi tiet hoa don
-- ---------------------------------------------------------------------
CREATE TABLE HoaDon (
    MaHD       INT AUTO_INCREMENT PRIMARY KEY,
    MaKH       INT NOT NULL,                        -- FK -> KhachHang
    NgayLap    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    TrangThai  VARCHAR(20) NOT NULL DEFAULT 'Chờ xử lý',  -- Chờ xử lý / Đã thanh toán / Đã hủy
    GhiChu     VARCHAR(255),
    TongTien   DECIMAL(14,0) NOT NULL DEFAULT 0,
    CONSTRAINT fk_hd_kh FOREIGN KEY (MaKH) REFERENCES KhachHang(MaKH)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- BANG 5: ChiTietHoaDon (phan "dong hang" cua hoa don)
-- Quan he N-N giua HoaDon va SanPham duoc tach thanh bang trung gian nay
-- DonGia luu lai gia TAI THOI DIEM BAN (sau nay SanPham doi gia thi
-- hoa don cu van dung)
-- ---------------------------------------------------------------------
CREATE TABLE ChiTietHoaDon (
    MaCT      INT AUTO_INCREMENT PRIMARY KEY,
    MaHD      INT NOT NULL,                         -- FK -> HoaDon
    MaSP      INT NOT NULL,                         -- FK -> SanPham
    SoLuong   INT NOT NULL,
    DonGia    DECIMAL(12,0) NOT NULL,
    -- CASCADE: xoa hoa don thi xoa luon cac dong chi tiet cua no
    CONSTRAINT fk_ct_hd FOREIGN KEY (MaHD) REFERENCES HoaDon(MaHD)
        ON DELETE CASCADE ON UPDATE CASCADE,
    -- RESTRICT: khong cho xoa san pham da tung duoc ban
    CONSTRAINT fk_ct_sp FOREIGN KEY (MaSP) REFERENCES SanPham(MaSP)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- BANG 6: TaiKhoan (dang nhap he thong) -- bang doc lap
-- ---------------------------------------------------------------------
CREATE TABLE TaiKhoan (
    TenDangNhap VARCHAR(50)  PRIMARY KEY,           -- khoa chinh
    MatKhau     VARCHAR(64)  NOT NULL,              -- luu ma bam SHA-256
    HoTen       VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

-- =====================================================================
-- DU LIEU MAU (insert theo thu tu: bang goc truoc, bang con sau)
-- Co dinh ID de khoa ngoai o duoi chac chan khop
-- =====================================================================

-- ----- LoaiSanPham: 7 loai -----
INSERT INTO LoaiSanPham (MaLoai, TenLoai, MoTa) VALUES
(1, 'Áo thun',   'Áo thun nam nữ, cổ tròn, polo, oversize'),
(2, 'Áo sơ mi',  'Sơ mi công sở và dạo phố'),
(3, 'Áo khoác',  'Bomber, hoodie, khoác jean, khoác gió'),
(4, 'Quần jean', 'Quần jean các kiểu dáng'),
(5, 'Quần short','Short kaki, thể thao, jean'),
(6, 'Váy đầm',   'Váy, đầm, chân váy nữ'),
(7, 'Phụ kiện',  'Nón, thắt lưng, tất, khăn');

-- ----- SanPham: 24 san pham -----
INSERT INTO SanPham (MaSP, TenSP, MaLoai, Size, MauSac, GiaBan, SoLuongTon, MoTa) VALUES
(1,  'Áo thun basic cổ tròn',     1, 'M',    'Trắng',      120000, 50, 'Cotton 100%, form regular'),
(2,  'Áo thun basic cổ tròn',     1, 'L',    'Đen',        120000, 45, 'Cotton 100%, form regular'),
(3,  'Áo thun polo nam',          1, 'L',    'Xanh navy',  189000, 30, 'Vải cá sấu thoáng mát'),
(4,  'Áo thun oversize in hình',  1, 'XL',   'Đen',        159000, 40, 'Form rộng, in graphic'),
(5,  'Áo sơ mi trắng công sở',    2, 'M',    'Trắng',      250000, 25, 'Vải kate ít nhăn'),
(6,  'Áo sơ mi caro',             2, 'L',    'Đỏ đen',     229000, 20, 'Flannel dày vừa'),
(7,  'Áo sơ mi linen tay ngắn',   2, 'M',    'Be',         269000, 18, 'Linen mát, mặc mùa hè'),
(8,  'Áo khoác bomber',           3, 'L',    'Xanh rêu',   399000, 15, 'Lớp lót dù, 2 túi'),
(9,  'Áo hoodie nỉ',              3, 'XL',   'Xám',        349000, 22, 'Nỉ bông mềm, có mũ'),
(10, 'Áo khoác jean',             3, 'M',    'Xanh nhạt',  429000, 12, 'Jean wash nhẹ'),
(11, 'Áo khoác gió 2 lớp',        3, 'L',    'Đen',        319000, 28, 'Chống nước nhẹ'),
(12, 'Quần jean slimfit',         4, '30',   'Xanh đậm',   389000, 35, 'Co giãn nhẹ'),
(13, 'Quần jean ống rộng',        4, '29',   'Xanh nhạt',  419000, 24, 'Dáng suông, lưng cao'),
(14, 'Quần jean rách gối',        4, '32',   'Đen',        439000, 14, 'Phong cách streetwear'),
(15, 'Quần short kaki',           5, 'M',    'Be',         179000, 40, 'Kaki mềm'),
(16, 'Quần short thể thao',       5, 'L',    'Xám',        139000, 55, 'Vải thun lạnh, có túi khóa'),
(17, 'Quần short jean',           5, '30',   'Xanh nhạt',  199000, 26, 'Lai tua rua'),
(18, 'Váy hoa nhí dáng dài',      6, 'M',    'Hồng',       289000, 16, 'Voan lụa, có lót'),
(19, 'Đầm công sở chữ A',         6, 'S',    'Đen',        359000, 12, 'Kín đáo, lịch sự'),
(20, 'Chân váy xếp ly',           6, 'M',    'Kem',        219000, 20, 'Dài qua gối'),
(21, 'Nón lưỡi trai',             7, 'Free', 'Đen',         89000, 60, 'Khóa chỉnh size sau'),
(22, 'Thắt lưng da',              7, 'Free', 'Nâu',        169000, 33, 'Da bò, khóa kim loại'),
(23, 'Tất cổ cao (set 3 đôi)',    7, 'Free', 'Trắng',       59000, 80, 'Cotton co giãn'),
(24, 'Khăn choàng len',           7, 'Free', 'Xám',        129000, 19, 'Len mềm, giữ ấm');

-- ----- KhachHang: 10 khach -----
INSERT INTO KhachHang (MaKH, HoTen, GioiTinh, SDT, Email, DiaChi) VALUES
(1,  'Nguyễn Văn An',     'Nam', '0901000001', 'an.nguyen@gmail.com',   'Cầu Giấy, Hà Nội'),
(2,  'Trần Thị Bình',     'Nữ',  '0901000002', 'binh.tran@gmail.com',   'Đống Đa, Hà Nội'),
(3,  'Lê Minh Châu',      'Nam', '0901000003', 'chau.le@gmail.com',     'Thanh Xuân, Hà Nội'),
(4,  'Phạm Thu Dung',     'Nữ',  '0901000004', 'dung.pham@gmail.com',   'Hai Bà Trưng, Hà Nội'),
(5,  'Hoàng Đức Em',      'Nam', '0901000005', 'em.hoang@gmail.com',    'Hà Đông, Hà Nội'),
(6,  'Vũ Ngọc Giang',     'Nữ',  '0901000006', 'giang.vu@gmail.com',    'Long Biên, Hà Nội'),
(7,  'Đặng Quốc Hùng',    'Nam', '0901000007', 'hung.dang@gmail.com',   'Nam Từ Liêm, Hà Nội'),
(8,  'Bùi Thị Lan',       'Nữ',  '0901000008', 'lan.bui@gmail.com',     'Bắc Từ Liêm, Hà Nội'),
(9,  'Ngô Thanh Minh',    'Nam', '0901000009', 'minh.ngo@gmail.com',    'Hoàng Mai, Hà Nội'),
(10, 'Đỗ Khánh Ngọc',     'Nữ',  '0901000010', 'ngoc.do@gmail.com',     'Tây Hồ, Hà Nội');

-- ----- HoaDon: 12 hoa don (TongTien da tinh khop voi chi tiet ben duoi) -----
INSERT INTO HoaDon (MaHD, MaKH, NgayLap, TrangThai, GhiChu, TongTien) VALUES
(1,  1,  '2026-11-02 10:15:00', 'Đã thanh toán', NULL,                629000),
(2,  2,  '2026-11-03 14:30:00', 'Đã thanh toán', NULL,                429000),
(3,  3,  '2026-11-05 09:45:00', 'Đã thanh toán', 'Khách quen',        946000),
(4,  4,  '2026-11-07 16:20:00', 'Đã thanh toán', NULL,                378000),
(5,  5,  '2026-11-09 11:00:00', 'Đã thanh toán', NULL,                627000),
(6,  6,  '2026-11-12 19:10:00', 'Đã thanh toán', 'Giao tận nơi',      755000),
(7,  7,  '2026-11-15 13:25:00', 'Đã thanh toán', NULL,                578000),
(8,  8,  '2026-11-18 08:50:00', 'Chờ xử lý',     'Chờ khách chuyển khoản', 669000),
(9,  1,  '2026-11-21 15:40:00', 'Đã thanh toán', NULL,                647000),
(10, 9,  '2026-11-25 17:05:00', 'Đã hủy',        'Khách đổi ý',       439000),
(11, 10, '2026-12-01 10:30:00', 'Đã thanh toán', NULL,                727000),
(12, 2,  '2026-12-10 12:15:00', 'Chờ xử lý',     NULL,                538000);

-- ----- ChiTietHoaDon: moi hoa don 1-3 dong, DonGia = gia ban luc do -----
INSERT INTO ChiTietHoaDon (MaHD, MaSP, SoLuong, DonGia) VALUES
(1,  1,  2, 120000),   -- HD1: 240000 + 389000 = 629000
(1,  12, 1, 389000),
(2,  5,  1, 250000),   -- HD2: 250000 + 179000 = 429000
(2,  15, 1, 179000),
(3,  8,  1, 399000),   -- HD3: 399000 + 378000 + 169000 = 946000
(3,  3,  2, 189000),
(3,  22, 1, 169000),
(4,  18, 1, 289000),   -- HD4: 289000 + 89000 = 378000
(4,  21, 1,  89000),
(5,  9,  1, 349000),   -- HD5: 349000 + 278000 = 627000
(5,  16, 2, 139000),
(6,  13, 1, 419000),   -- HD6: 419000 + 159000 + 177000 = 755000
(6,  4,  1, 159000),
(6,  23, 3,  59000),
(7,  19, 1, 359000),   -- HD7: 359000 + 219000 = 578000
(7,  20, 1, 219000),
(8,  10, 1, 429000),   -- HD8: 429000 + 240000 = 669000
(8,  2,  2, 120000),
(9,  11, 1, 319000),   -- HD9: 319000 + 199000 + 129000 = 647000
(9,  17, 1, 199000),
(9,  24, 1, 129000),
(10, 14, 1, 439000),   -- HD10: 439000 (da huy)
(11, 6,  2, 229000),   -- HD11: 458000 + 269000 = 727000
(11, 7,  1, 269000),
(12, 1,  3, 120000),   -- HD12: 360000 + 178000 = 538000
(12, 21, 2,  89000);

-- ----- TaiKhoan: 1 tai khoan admin (mat khau: 123456) -----
INSERT INTO TaiKhoan (TenDangNhap, MatKhau, HoTen) VALUES
('admin', SHA2('123456', 256), 'Quản trị viên');

-- ----- Kiem tra nhanh sau khi chay: so dong moi bang -----
SELECT 'LoaiSanPham' AS Bang, COUNT(*) AS SoDong FROM LoaiSanPham
UNION ALL SELECT 'SanPham',       COUNT(*) FROM SanPham
UNION ALL SELECT 'KhachHang',     COUNT(*) FROM KhachHang
UNION ALL SELECT 'HoaDon',        COUNT(*) FROM HoaDon
UNION ALL SELECT 'ChiTietHoaDon', COUNT(*) FROM ChiTietHoaDon
UNION ALL SELECT 'TaiKhoan',      COUNT(*) FROM TaiKhoan;
-- Ket qua mong doi: 7 / 24 / 10 / 12 / 26 / 1
