-- Tạo database mới
CREATE DATABASE BanQuanAoTT;
GO
USE BanQuanAoTT;
GO
-- 1. Danh mục
CREATE TABLE DanhMuc (
                         IdDM INT IDENTITY(1,1) PRIMARY KEY,
                         TenDM NVARCHAR(100) UNIQUE NOT NULL,
                         MaDM VARCHAR(50) NOT NULL UNIQUE,
                         TrangThai BIT DEFAULT 1
);

-- 2. Thương hiệu
CREATE TABLE ThuongHieu (
                            IdThuongHieu INT IDENTITY(1,1) PRIMARY KEY,
                            MaThuongHieu VARCHAR(50) UNIQUE NOT NULL,
                            TenThuongHieu NVARCHAR(100) NOT NULL,
                            TrangThai BIT DEFAULT 1
);

-- 3. Chất liệu
CREATE TABLE ChatLieu (
                          IdChatLieu INT IDENTITY(1,1) PRIMARY KEY,
                          MaChatLieu VARCHAR(50) UNIQUE NOT NULL,
                          TenChatLieu NVARCHAR(100) NOT NULL,
                          TrangThai BIT DEFAULT 1
);

-- 4. Màu sắc
CREATE TABLE MauSac (
                        IdMauSac INT IDENTITY(1,1) PRIMARY KEY,
                        MaMauSac VARCHAR(50) UNIQUE NOT NULL,
                        TenMauSac NVARCHAR(100) NOT NULL,
                        TrangThai BIT DEFAULT 1
);

-- 5. Size
CREATE TABLE Size (
                      IdSize INT IDENTITY(1,1) PRIMARY KEY,
                      MaSize VARCHAR(50) UNIQUE NOT NULL,
                      TenSize NVARCHAR(50) NOT NULL,
                      TrangThai BIT DEFAULT 1
);

-- 6. Sản phẩm
CREATE TABLE SanPham (
                         IdSP INT IDENTITY(1,1) PRIMARY KEY,
                         MaSP VARCHAR(50) UNIQUE NOT NULL,
                         TenSP NVARCHAR(100) NOT NULL,
                         IdThuongHieu INT NOT NULL,
                         IdDM INT NOT NULL,
                         IdChatLieu INT NOT NULL,
                         NgayTao DATETIME DEFAULT GETDATE(),
                         MoTa NVARCHAR(MAX),
                         TrangThai BIT DEFAULT 1,
                         FOREIGN KEY (IdThuongHieu) REFERENCES ThuongHieu(IdThuongHieu),
                         FOREIGN KEY (IdChatLieu) REFERENCES ChatLieu(IdChatLieu),
                         FOREIGN KEY (IdDM) REFERENCES DanhMuc(IdDM)
);

-- 7. Chi tiết sản phẩm
CREATE TABLE SanPhamCT (
                           IdSPCT INT IDENTITY(1,1) PRIMARY KEY,
                           MaSPCT VARCHAR(50) NOT NULL,
                           IdSP INT NOT NULL,
                           IdSize INT NOT NULL,
                           IdMauSac INT NOT NULL,
                           SoLuong INT CHECK(SoLuong >= 0) NOT NULL,
                           Gia DECIMAL(18,2) CHECK(Gia >= 0) NOT NULL,
                           TrangThai BIT DEFAULT 1,
                           FOREIGN KEY (IdSP) REFERENCES SanPham(IdSP),
                           FOREIGN KEY (IdSize) REFERENCES Size(IdSize),
                           FOREIGN KEY (IdMauSac) REFERENCES MauSac(IdMauSac)
);

-- 8. Hình ảnh sản phẩm
CREATE TABLE Img (
                     IdImg INT IDENTITY(1,1) PRIMARY KEY,
                     IdSPCT INT NOT NULL,
                     link NVARCHAR(500) NOT NULL,
                     daiDien BIT DEFAULT 0, -- 1 = ảnh đại diện, 0 = ảnh phụ
                     FOREIGN KEY (IdSPCT) REFERENCES SanPhamCT(IdSPCT)
);

-- 9. Tài khoản
CREATE TABLE TaiKhoan (
                          IdTK INT IDENTITY(1,1) PRIMARY KEY,
                          TaiKhoan NVARCHAR(100) UNIQUE NOT NULL,
                          MatKhau NVARCHAR(100) NOT NULL,
                          ChucVu NVARCHAR(50) NOT NULL,
                          NgayTao DATETIME DEFAULT GETDATE(),
                          NgaySua DATETIME DEFAULT NULL,
                          TrangThai TINYINT DEFAULT 1
);

-- 10. Khách hàng
CREATE TABLE KhachHang (
                           IdKH INT IDENTITY(1,1) PRIMARY KEY,
                           MaKH VARCHAR(50) UNIQUE NOT NULL,
                           TenKH NVARCHAR(100) NOT NULL,
                           GioiTinh NVARCHAR(10) ,
                           NgaySinh DATE ,
                           Email NVARCHAR(100) NOT NULL,
                           SDT VARCHAR(20) UNIQUE NOT NULL,
                           IdTK INT ,
                           TrangThai BIT DEFAULT 1,
                           FOREIGN KEY (IdTK) REFERENCES TaiKhoan(IdTK)
);

-- 11. Địa chỉ khách hàng
CREATE TABLE DiaChiKhachHang (
                                 IdDiaChi INT IDENTITY(1,1) PRIMARY KEY,
                                 IdKH INT NOT NULL,
                                 DiaChiCuThe NVARCHAR(255) NOT NULL,
                                 TinhThanh NVARCHAR(100) NOT NULL,
                                 PhuongXa NVARCHAR(100) NOT NULL,
                                 SoDienThoai VARCHAR(20),
                                 GhiChu NVARCHAR(255),
                                 macDinh BIT DEFAULT 0,
                                 TrangThai BIT DEFAULT 1,
                                 FOREIGN KEY (IdKH) REFERENCES KhachHang(IdKH)
);

-- 12. Nhân viên
CREATE TABLE NhanVien (
                          IdNV INT IDENTITY(1,1) PRIMARY KEY,
                          MaNV VARCHAR(50) UNIQUE NOT NULL,
                          TenNV NVARCHAR(100) NOT NULL,
                          GioiTinh NVARCHAR(10),
                          NgaySinh DATE,
                          SDT VARCHAR(20) UNIQUE NOT NULL,
                          Email NVARCHAR(100),
                          DiaChi NVARCHAR(255),
                          IdTK INT,
                          TrangThai BIT DEFAULT 1,
                          FOREIGN KEY (IdTK) REFERENCES TaiKhoan(IdTK)
);

-- 13. Phương thức thanh toán
CREATE TABLE PhuongThucThanhToan (
                                     IdPT INT IDENTITY(1,1) PRIMARY KEY,
                                     Ten NVARCHAR(50) NOT NULL
);

-- 18. Hóa đơn
CREATE TABLE HoaDon (
                        IdHD INT IDENTITY(1,1) PRIMARY KEY,
                        MaHD VARCHAR(50) UNIQUE NOT NULL,
                        IdKH INT NULL,
                        IdNV INT NULL,
                        IdPT INT NULL,
                        NgayTao DATETIME DEFAULT GETDATE(),
                        NgaySua DATETIME NULL,
                        TongTien DECIMAL(18,2) CHECK(TongTien >= 0) NOT NULL,
                        LoaiHoaDon NVARCHAR(50) NOT NULL,
                        TrangThai NVARCHAR(50) NOT NULL,
                        FOREIGN KEY (IdKH) REFERENCES KhachHang(IdKH),
                        FOREIGN KEY (IdNV) REFERENCES NhanVien(IdNV),
                        FOREIGN KEY (IdPT) REFERENCES PhuongThucThanhToan(IdPT)
);


-- 19. Chi tiết hóa đơn
CREATE TABLE HoaDonCT (
                          IdHDCT INT IDENTITY(1,1) PRIMARY KEY,
                          IdSPCT INT NOT NULL,
                          IdHD INT NOT NULL,
                          SoLuong INT NOT NULL,
                          DonGia DECIMAL(18,2) NOT NULL,
                          ThanhTien DECIMAL(18,2) NOT NULL,
                          NgayTao DATETIME DEFAULT GETDATE(),
                          NgaySua DATETIME NULL,
                          FOREIGN KEY (IdHD) REFERENCES HoaDon(IdHD),
                          FOREIGN KEY (IdSPCT) REFERENCES SanPhamCT(IdSPCT),
);

-- 20. Giỏ hàng
CREATE TABLE GioHang (
                         IdGH INT IDENTITY(1,1) PRIMARY KEY,
                         MaGH VARCHAR(50) UNIQUE NOT NULL,
                         IdKH INT NOT NULL,
                         TrangThai BIT DEFAULT 1,
                         NgayTao DATETIME DEFAULT GETDATE(),
                         NgaySua DATETIME NULL,
                         FOREIGN KEY (IdKH) REFERENCES KhachHang(IdKH)
);

-- 21. Chi tiết giỏ hàng
CREATE TABLE GioHangCT (
                           IdGHCT INT IDENTITY(1,1) PRIMARY KEY,
                           IdGH INT NOT NULL,
                           IdSPCT INT NOT NULL,
                           SoLuong INT NOT NULL,
                           DonGia DECIMAL(18,2) NOT NULL,
                           FOREIGN KEY (IdGH) REFERENCES GioHang(IdGH),
                           FOREIGN KEY (IdSPCT) REFERENCES SanPhamCT(IdSPCT)
);

-- 22. Giao dịch VNPAY
CREATE TABLE VnPayTransaction (
                                  IdVnPay INT IDENTITY(1,1) PRIMARY KEY,
                                  IdHD INT NULL,                          -- Khóa ngoại liên kết với hóa đơn
                                  Amount DECIMAL(18,2) NOT NULL,          -- Số tiền thanh toán
                                  OrderInfo NVARCHAR(255) NOT NULL,       -- Thông tin đơn hàng
                                  TxnRef NVARCHAR(100) NOT NULL UNIQUE,   -- Mã giao dịch tham chiếu của Merchant (thường là mã hóa đơn)
                                  TransactionNo NVARCHAR(100),            -- Mã giao dịch của VNPAY
                                  BankCode NVARCHAR(50),                  -- Mã ngân hàng (VNBANK, NCB, VISA...)
                                  BankTranNo NVARCHAR(100),               -- Mã giao dịch tại ngân hàng
                                  CardType NVARCHAR(50),                  -- Loại thẻ (ATM, QRCODE, CREDIT...)
                                  PayDate DATETIME,                       -- Thời gian thanh toán thành công
                                  ResponseCode NVARCHAR(10),              -- Mã phản hồi từ VNPAY ('00' là thành công)
                                  TransactionStatus NVARCHAR(50) NOT NULL DEFAULT 'PENDING', -- Trạng thái giao dịch (PENDING, SUCCESS, FAILED)
                                  IpAddress VARCHAR(50),                  -- Địa chỉ IP của khách hàng
                                  NgayTao DATETIME NOT NULL DEFAULT GETDATE(), -- Ngày tạo giao dịch trên hệ thống của bạn
                                  FOREIGN KEY (IdHD) REFERENCES HoaDon(IdHD)
);

INSERT INTO DanhMuc (TenDM, MaDM, TrangThai)
VALUES
(N'Áo thun', 'DM001', 1),
(N'Áo sơ mi', 'DM002', 1),
(N'Quần jean', 'DM003', 1),
(N'Quần short', 'DM004', 1),
(N'Giày sneaker', 'DM005', 1),
(N'Giày da', 'DM006', 1),
(N'Áo khoác', 'DM007', 1),
(N'Váy', 'DM008', 1),
(N'Túi xách', 'DM009', 1),
(N'Phụ kiện', 'DM010', 1);

INSERT INTO ThuongHieu (MaThuongHieu, TenThuongHieu, TrangThai)
VALUES
('TH001',N'Nike',1),
('TH002',N'Adidas',1),
('TH003',N'Puma',1),
('TH004',N'Levi''s',1),
('TH005',N'Zara',1),
('TH006',N'H&M',1),
('TH007',N'Gucci',1),
('TH008',N'Louis Vuitton',1),
('TH009',N'Uniqlo',1),
('TH010',N'Converse',1);


INSERT INTO ChatLieu (MaChatLieu, TenChatLieu, TrangThai)
VALUES
('CL001',N'Cotton',1),
('CL002',N'Polyester',1),
('CL003',N'Da thật',1),
('CL004',N'Jean',1),
('CL005',N'Nỉ',1),
('CL006',N'Lụa',1),
('CL007',N'Vải dù',1),
('CL008',N'Len',1),
('CL009',N'Vải kaki',1),
('CL010',N'Canvas',1);


INSERT INTO MauSac (MaMauSac, TenMauSac, TrangThai)
VALUES
('MS001',N'Đỏ',1),
('MS002',N'Xanh',1),
('MS003',N'Vàng',1),
('MS004',N'Trắng',1),
('MS005',N'Đen',1),
('MS006',N'Hồng',1),
('MS007',N'Cam',1),
('MS008',N'Tím',1),
('MS009',N'Nâu',1),
('MS010',N'Xám',1);


INSERT INTO Size (MaSize, TenSize, TrangThai)
VALUES
('S001','S',1),
('S002','M',1),
('S003','L',1),
('S004','XL',1),
('S005','XXL',1);

INSERT INTO SanPham (MaSP, TenSP, IdThuongHieu, IdDM, IdChatLieu, NgayTao, MoTa, TrangThai)
VALUES
    ('SP001',N'Áo thun Nike',1,1,1,GETDATE(),N'Áo thun thể thao Nike',1),
    ('SP002',N'Áo sơ mi Zara',5,2,2,GETDATE(),N'Áo sơ mi công sở Zara',1),
    ('SP003',N'Quần jean Levi''s',4,3,4,GETDATE(),N'Quần jean xanh',1),
    ('SP004',N'Quần short H&M',6,4,1,GETDATE(),N'Quần short mùa hè',1),
    ('SP005',N'Giày sneaker Adidas',2,5,10,GETDATE(),N'Giày sneaker nam',1),
    ('SP006',N'Giày da Gucci',7,6,3,GETDATE(),N'Giày da cao cấp',1),
    ('SP007',N'Áo khoác Uniqlo',9,7,5,GETDATE(),N'Áo khoác giữ ấm',1),
    ('SP008',N'Váy lụa LV',8,8,6,GETDATE(),N'Váy lụa sang trọng',1),
    ('SP009',N'Túi xách LV',8,9,7,GETDATE(),N'Túi xách hàng hiệu',1),
    ('SP010',N'Phụ kiện Converse',10,10,9,GETDATE(),N'Phụ kiện thời trang',1);


INSERT INTO SanPhamCT (MaSPCT, IdSP, IdSize, IdMauSac, SoLuong, Gia, TrangThai)
VALUES
('SPCT001',1,1,1,50,250000,1),
('SPCT002',1,2,2,40,260000,1),
('SPCT003',2,2,4,30,350000,1),
('SPCT004',3,3,5,60,450000,1),
('SPCT005',4,2,3,25,200000,1),
('SPCT006',5,5,4,80,1200000,1),
('SPCT007',6,2,5,15,2500000,1),
('SPCT008',7,3,6,35,900000,1),
('SPCT009',8,2,7,10,3000000,1),
('SPCT010',9,4,8,20,5000000,1);


INSERT INTO Img (IdSPCT, link, daiDien)
VALUES
(1,'/img/sp1a.jpg',1),
(2,'/img/sp1b.jpg',0),
(3,'/img/sp2a.jpg',1),
(4,'/img/sp3a.jpg',1),
(5,'/img/sp4a.jpg',1),
(6,'/img/sp5a.jpg',1),
(7,'/img/sp6a.jpg',1),
(8,'/img/sp7a.jpg',1),
(9,'/img/sp8a.jpg',1),
(10,'/img/sp9a.jpg',1);


INSERT INTO TaiKhoan (TaiKhoan, MatKhau, ChucVu, NgayTao, TrangThai)
VALUES
(N'admin',N'123456','ADMIN',GETDATE(),1),
(N'user1',N'123456','USER',GETDATE(),1),
(N'user2',N'123456','USER',GETDATE(),1),
(N'user3',N'123456','USER',GETDATE(),1),
(N'user4',N'123456','USER',GETDATE(),1),
(N'staff1',N'123456','STAFF',GETDATE(),1),
(N'staff2',N'123456','STAFF',GETDATE(),1),
(N'staff3',N'123456','STAFF',GETDATE(),1),
(N'staff4',N'123456','STAFF',GETDATE(),1),
(N'staff5',N'123456','STAFF',GETDATE(),1);


INSERT INTO KhachHang (MaKH, TenKH, GioiTinh, NgaySinh, Email, SDT, IdTK, TrangThai)
VALUES
('KH001',N'Nguyễn Văn A',N'Nam','1990-05-10','a1@mail.com','0900000001',2,1),
('KH002',N'Trần Thị B',N'Nữ','1992-07-12','b2@mail.com','0900000002',3,1),
('KH003',N'Lê Văn C',N'Nam','1988-08-15','c3@mail.com','0900000003',4,1),
('KH004',N'Phạm Thị D',N'Nữ','1995-11-20','d4@mail.com','0900000004',5,1),
('KH005',N'Hoàng Văn E',N'Nam','1991-02-02','e5@mail.com','0900000005',6,1),
('KH006',N'Nguyễn Thị F',N'Nữ','1996-03-25','f6@mail.com','0900000006',7,1),
('KH007',N'Trần Văn G',N'Nam','1989-06-06','g7@mail.com','0900000007',8,1),
('KH008',N'Lê Thị H',N'Nữ','1994-09-09','h8@mail.com','0900000008',9,1),
('KH009',N'Phạm Văn I',N'Nam','1993-01-01','i9@mail.com','0900000009',10,1),
('KH010',N'Hoàng Thị J',N'Nữ','1997-12-12','j10@mail.com','0900000010',1,1);


INSERT INTO DiaChiKhachHang (IdKH, DiaChiCuThe, TinhThanh, PhuongXa, SoDienThoai, GhiChu, TrangThai)
VALUES
(1,N'123 Lê Lợi',N'Hà Nội',N'Hoàn Kiếm','0900000001',N'Giao giờ hành chính',1),
(2,N'456 Trần Hưng Đạo',N'HCM',N'Quận 1','0900000002',N'Chỉ giao buổi sáng',1),
(3,N'789 Nguyễn Trãi',N'Đà Nẵng',N'Hải Châu','0900000003',N'',1),
(4,N'12 Lý Thường Kiệt',N'Hà Nội',N'Ba Đình','0900000004',N'',1),
(5,N'34 Hai Bà Trưng',N'HCM',N'Quận 3','0900000005',N'Gần công ty',1),
(6,N'56 Nguyễn Văn Cừ',N'Hải Phòng',N'Lê Chân','0900000006',N'',1),
(7,N'78 Phan Chu Trinh',N'Hà Nội',N'Thanh Xuân','0900000007',N'',1),
(8,N'90 Điện Biên Phủ',N'HCM',N'Bình Thạnh','0900000008',N'',1),
(9,N'11 Pasteur',N'HCM',N'Quận 10','0900000009',N'Giao gấp',1),
(10,N'22 Cầu Giấy',N'Hà Nội',N'Cầu Giấy','0900000010',N'',1);


INSERT INTO NhanVien (MaNV, TenNV, GioiTinh, NgaySinh, SDT, Email, DiaChi, IdTK, TrangThai)
VALUES
('NV001',N'Nguyễn Văn Nhân',N'Nam','1990-05-01','0911000001','nv1@mail.com',N'Hà Nội',6,1),
('NV002',N'Trần Thị Nhân',N'Nữ','1992-06-02','0911000002','nv2@mail.com',N'HCM',7,1),
('NV003',N'Lê Văn Nhân',N'Nam','1993-07-03','0911000003','nv3@mail.com',N'Đà Nẵng',8,1),
('NV004',N'Phạm Thị Nhân',N'Nữ','1991-08-04','0911000004','nv4@mail.com',N'Hà Nội',9,1),
('NV005',N'Hoàng Văn Nhân',N'Nam','1989-09-05','0911000005','nv5@mail.com',N'HCM',10,1),
('NV006',N'Nguyễn Văn K',N'Nam','1994-01-06','0911000006','nv6@mail.com',N'Hà Nội',2,1),
('NV007',N'Trần Văn L',N'Nam','1995-02-07','0911000007','nv7@mail.com',N'HCM',3,1),
('NV008',N'Lê Thị M',N'Nữ','1996-03-08','0911000008','nv8@mail.com',N'Đà Nẵng',4,1),
('NV009',N'Phạm Văn N',N'Nam','1997-04-09','0911000009','nv9@mail.com',N'Hà Nội',5,1),
('NV010',N'Hoàng Thị O',N'Nữ','1998-05-10','0911000010','nv10@mail.com',N'HCM',1,1);


INSERT INTO PhuongThucThanhToan (Ten)
VALUES
(N'Tiền mặt'),
(N'Chuyển khoản');

INSERT INTO HoaDon (MaHD, IdKH, IdNV, IdPT, TongTien, LoaiHoaDon, TrangThai)
VALUES
('HD001',1,1,1,500000,N'Bán tại quầy',N'Hoàn thành'),
('HD002',2,2,2,700000,N'Online',N'Hoàn thành'),
('HD003',3,3,1,350000,N'Bán tại quầy',N'Đang xử lý'),
('HD004',4,4,2,2500000,N'Online',N'Hoàn thành'),
('HD005',5,5,1,1500000,N'Bán tại quầy',N'Hoàn thành'),
('HD006',6,6,2,800000,N'Online',N'Hủy'),
('HD007',7,7,1,950000,N'Bán tại quầy',N'Hoàn thành'),
('HD008',8,8,1,4500000,N'Online',N'Hoàn thành'),
('HD009',9,9,1,1200000,N'Bán tại quầy',N'Đang xử lý'),
('HD010',10,10,2,3000000,N'Online',N'Hoàn thành');


INSERT INTO HoaDonCT (IdSPCT, IdHD, SoLuong, DonGia, ThanhTien)
VALUES
(1,1,2,250000,500000),
(2,2,1,260000,260000),
(3,2,2,350000,700000),
(4,3,1,450000,450000),
(5,4,5,200000,1000000),
(6,5,1,1200000,1200000),
(7,6,1,2500000,2500000),
(8,7,2,900000,1800000),
(9,8,1,3000000,3000000),
(10,9,1,5000000,5000000);


INSERT INTO GioHang (MaGH, IdKH, TrangThai, NgayTao)
VALUES
('GH001',1,1,GETDATE()),
('GH002',2,1,GETDATE()),
('GH003',3,1,GETDATE()),
('GH004',4,1,GETDATE()),
('GH005',5,1,GETDATE()),
('GH006',6,1,GETDATE()),
('GH007',7,1,GETDATE()),
('GH008',8,1,GETDATE()),
('GH009',9,1,GETDATE()),
('GH010',10,1,GETDATE());


INSERT INTO GioHangCT (IdGH, IdSPCT, SoLuong, DonGia)
VALUES
(1,1,2,250000),
(2,2,1,260000),
(3,3,3,350000),
(4,4,2,450000),
(5,5,1,200000),
(6,6,1,1200000),
(7,7,1,2500000),
(8,8,2,900000),
(9,9,1,3000000),
(10,10,1,5000000);

-- Trigger cho sự kiện UPDATE trên bảng SanPhamCT
CREATE TRIGGER trg_update_sanpham_trangthai_after_update
    ON SanPhamCT
    AFTER UPDATE
              AS
BEGIN
    SET NOCOUNT ON;

    -- Tạo bảng tạm để lưu danh sách IdSP bị ảnh hưởng
    DECLARE @AffectedSanPham TABLE (IdSP INT);

    -- Lấy danh sách IdSP từ các bản ghi được cập nhật
INSERT INTO @AffectedSanPham (IdSP)
SELECT DISTINCT inserted.IdSP
FROM inserted;

-- Cập nhật TrangThai cho từng IdSP
UPDATE SanPham
SET SanPham.TrangThai = CASE
                    WHEN (
                             SELECT SUM(SanPhamCT.SoLuong)
                             FROM SanPhamCT
                             WHERE SanPhamCT.IdSP = SanPham.IdSP
                         ) = 0 THEN 0
                    ELSE 1
    END
    FROM SanPham
    INNER JOIN @AffectedSanPham asp ON SanPham.IdSP = asp.IdSP;
END;

-- Trigger này chạy SAU khi INSERT vào bảng Img
CREATE TRIGGER trg_updateDaiDienImg_AfterInsert
    ON Img -- thực hiện trên bảng img
    After INSERT -- thực hiện sau câu lệnh thêm mới
AS
BEGIN
	SET NOCOUNT ON; --không thông báo
	--kiểm tra xem có bản ghi(EXISTS) nào mới tạo(inserted) có daidien = 1 không
	IF EXISTS (SELECT 1 FROM inserted WHERE daiDien = 1 )

BEGIN -- nếu có
UPDATE I--bí danh cho img
SET I.daiDien = 0
    FROM Img I INNER JOIN inserted ins ON I.IdSPCT = ins.IdSPCT
WHERE ins.daiDien = 1 -- update khi bản ghi mới tạo có dd = 1
  AND I.daiDien = 1 -- và bản ghi cùng idspct cũ cũng có dd = 1
  AND ins.daiDien <> I.daiDien; -- và 2 bản ghi phải khác nhau
END
END;

