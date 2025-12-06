CREATE DATABASE IF NOT EXISTS shoe_shop CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE shoe_shop;

-- Bảng Tài khoản
CREATE TABLE TaiKhoan (
    username VARCHAR(50) PRIMARY KEY,
    password VARCHAR(100) NOT NULL,
    vaiTro ENUM('admin', 'nhanvien') NOT NULL
);

-- Bảng Nhà cung cấp
CREATE TABLE NhaCungCap (
    maNCC VARCHAR(10) PRIMARY KEY,
    tenNCC VARCHAR(100),
    diaChi VARCHAR(200),
    sdt VARCHAR(15)
);

-- Bảng Sản phẩm
CREATE TABLE SanPham (
    maSP VARCHAR(10) PRIMARY KEY,
    tenSP VARCHAR(100) NOT NULL,
    loai VARCHAR(50),
    giaBan DOUBLE,
    soLuongTon INT DEFAULT 0,
    maNCC VARCHAR(10),
    FOREIGN KEY (maNCC) REFERENCES NhaCungCap(maNCC)
);

-- Bảng Khách hàng
CREATE TABLE KhachHang (
    maKH VARCHAR(10) PRIMARY KEY,
    tenKH VARCHAR(100),
    diaChi VARCHAR(200),
    sdt VARCHAR(15)
);

-- Bảng Đơn hàng
CREATE TABLE DonHang (
    maDH VARCHAR(10) PRIMARY KEY,
    ngayLap DATE,
    maKH VARCHAR(10),
    maNV VARCHAR(10),
    tongTien DOUBLE,
    trangThai VARCHAR(30),
    FOREIGN KEY (maKH) REFERENCES KhachHang(maKH)
);

-- Bảng Chi tiết đơn hàng
CREATE TABLE ChiTietDonHang (
    maDH VARCHAR(10),
    maSP VARCHAR(10),
    soLuong INT,
    donGia DOUBLE,
    thanhTien DOUBLE,
    PRIMARY KEY (maDH, maSP),
    FOREIGN KEY (maDH) REFERENCES DonHang(maDH),
    FOREIGN KEY (maSP) REFERENCES SanPham(maSP)
);

-- Dữ liệu mẫu
INSERT INTO TaiKhoan VALUES 
('admin', 'admin123', 'admin'),
('nv001', '123456', 'nhanvien');

INSERT INTO NhaCungCap VALUES 
('NCC001', 'Adidas Việt Nam', 'Quận 1, TP.HCM', '0901234567'),
('NCC002', 'Nike Official', 'Quận 7, TP.HCM', '0909876543');

INSERT INTO SanPham VALUES 
('SP001', 'Giày Adidas Ultraboost', 'Thể thao', 4500000, 50, 'NCC001'),
('SP002', 'Giày Nike Air Force 1', 'Thể thao', 3200000, 30, 'NCC002'),
('SP003', 'Dép Crocs Classic', 'Thường ngày', 850000, 100, 'NCC001');

INSERT INTO KhachHang VALUES 
('KH001', 'Nguyễn Văn A', 'Quận 3, TP.HCM', '0901112223'),
('KH002', 'Trần Thị B', 'Bình Thạnh, TP.HCM', '0903334444');