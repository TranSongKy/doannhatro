# (bang) -> [(cot, kieuSQLite, kieuJava, rangbuoc, FR, khoaERD)]
I,T='INTEGER','TEXT'
B={}
B['TaiKhoan']=[('id',I,'long','PK, tự tăng','FR01, FR102','PK'),
('tenDangNhap',T,'String','NOT NULL, UNIQUE (KT2)','FR02, FR102','UK'),
('matKhauBam',T,'String','NOT NULL, chuỗi băm SHA-256','FR02, FR101',''),
('salt',T,'String','NOT NULL, ngẫu nhiên cho từng tài khoản','FR02, FR101',''),
('phaiDoiMatKhau',I,'boolean','NOT NULL, 0 hoặc 1, mặc định 0','FR101, FR104',''),
('vaiTro',T,'String','NOT NULL, ADMIN / CHU_TRO / NGUOI_THUE','FR02, FR100, FR102',''),
('trangThai',T,'String','NOT NULL, HOAT_DONG / KHOA','FR02, FR103',''),
('idNguoiThue',I,'Long','FK NguoiThue, UNIQUE, NULL được; có giá trị khi và chỉ khi vai trò là NGUOI_THUE','FR100, FR102','FK,UK')]
B['DayTro']=[('id',I,'long','PK, tự tăng','FR04','PK'),('tenDay',T,'String','NOT NULL, UNIQUE (KT2)','FR04, FR08','UK')]
B['Phong']=[('id',I,'long','PK, tự tăng','FR05','PK'),('idDayTro',I,'long','FK DayTro, NOT NULL','FR04, FR05','FK'),
('maPhong',T,'String','NOT NULL, UNIQUE (KT2)','FR05, FR08','UK'),('giaNiemYet',I,'long','NOT NULL, lớn hơn 0, đồng','FR05, FR16',''),
('baoTri',I,'boolean','NOT NULL, 0 hoặc 1, mặc định 0; chỉ chủ trọ chỉnh','FR09','')]
# Thuoc tinh tinh ra luc doc, chi co o lop model (CD1), khong phai cot
TINH={'DayTro':[('List~Phong~','dsPhong')],'Phong':[('String','tenDay'),('String','trangThai')],'NguoiThue':[('String','maPhong')],'HopDong':[('String','maPhong'),('String','tenNguoiDaiDien'),('int','soNgayConLai')],'ChiSoDienNuoc':[('int','chiSoDienCu'),('int','chiSoNuocCu'),('boolean','kyDau'),('String','kyConThieu'),('String','maPhong'),('String','tenNguoiDaiDien')],'HoaDon':[('long','daThu'),('HopDong','hopDong'),('String','canLamTruoc'),('String','kyCanLamTruoc')]}
# Hàm của model cần nói tới trên CD1, ngoài getter và setter
HAM={'NguoiThue':['isDaRoi() boolean'],'HopDong':['int SO_NGAY_CANH_BAO = 30$','isDaKetThuc() boolean','getTrangThai() String'],'ChiSoDienNuoc':['isDaChot() boolean'],'HoaDon':['isDaLap() boolean','getChiTiet(String loaiKhoan) ChiTietHoaDon']}
B['NguoiThue']=[('id',I,'long','PK, tự tăng','FR11','PK'),('idPhong',I,'long','FK Phong, NOT NULL','FR11, FR109','FK'),
('hoTen',T,'String','NOT NULL','FR11, FR13',''),('soDienThoai',T,'String','NOT NULL','FR11, FR13',''),('soGiayTo',T,'String','NOT NULL','FR11',''),
('ngayVao',T,'String','NOT NULL, yyyy-MM-dd','FR11, FR109',''),('ngayRoi',T,'String','NULL là đang ở; không trước ngayVao','FR11, FR13, FR27','')]
B['HopDong']=[('id',I,'long','PK, tự tăng','FR16','PK'),('idPhong',I,'long','FK Phong, NOT NULL; mỗi phòng tối đa một dòng có lyDoKetThuc NULL','FR09, FR16','FK'),
('idNguoiDaiDien',I,'long','FK NguoiThue, NOT NULL','FR16, FR21, FR109','FK'),
('ngayBatDau',T,'String','NOT NULL, yyyy-MM-dd','FR16, FR49',''),('ngayKetThuc',T,'String','NOT NULL, sau ngayBatDau; ngày hết hạn ghi trên hợp đồng','FR19, FR21',''),
('cachThu',T,'String','NOT NULL, TRA_TRUOC / TRA_SAU, không sửa sau khi lưu','FR16, FR45',''),
('tienCoc',I,'long','NOT NULL, từ 0, đồng','FR16, FR64',''),('soXe',I,'int','NOT NULL, từ 0','FR16, FR21, FR40',''),
('chiSoDienBanDau',I,'int','NOT NULL, từ 0, kWh','FR16, FR35, FR38',''),('chiSoNuocBanDau',I,'int','NOT NULL, từ 0, m³','FR16, FR35, FR38',''),
('giaTruoc',I,'Long','NULL khi chưa đổi giá lần nào','FR22, FR45, FR94',''),('giaMoi',I,'long','NOT NULL, lớn hơn 0; lúc ký là giá thuê ban đầu','FR16, FR22, FR45',''),
('thangApDung',T,'String','yyyy-MM, tháng giaMoi bắt đầu áp dụng; NULL cùng lúc với giaTruoc','FR22, FR45',''),
('ngayTraPhong',T,'String','NULL tới khi lập hóa đơn cuối; không trước ngayBatDau','FR50, FR51, FR94',''),
('lyDoKetThuc',T,'String','KHACH_TRA_PHONG / DOI_CACH_THU; NULL là hợp đồng còn hiệu lực','FR09, FR27','')]
B['DichVu']=[('id',I,'long','PK, tự tăng','FR32','PK'),('loaiDichVu',T,'String','NOT NULL, UNIQUE, DIEN / NUOC / INTERNET / RAC / GUI_XE','FR32, FR40','UK'),
('donGia',I,'Long','NULL là chưa lưu lần nào; từ 0, đồng','FR32, FR40','')]
B['ChiSoDienNuoc']=[('id',I,'long','PK, tự tăng','FR35','PK'),('idHopDong',I,'long','FK HopDong, NOT NULL, xóa theo hợp đồng (ON DELETE CASCADE); UNIQUE cùng với ky','FR30, FR35','FK,UK'),
('ky',T,'String','NOT NULL, yyyy-MM; UNIQUE cùng với idHopDong','FR35','UK'),('chiSoDienMoi',I,'int','NOT NULL, từ 0, kWh','FR35, FR38, FR50',''),
('chiSoNuocMoi',I,'int','NOT NULL, từ 0, m³','FR35, FR38, FR50','')]
B['HoaDon']=[('id',I,'long','PK, tự tăng','FR40','PK'),('idHopDong',I,'long','FK HopDong, NOT NULL, không xóa theo; hóa đơn nhận phòng do code xóa trước khi xóa hợp đồng (FR30); UNIQUE cùng với ky','FR30, FR40, FR49, FR50','FK,UK'),
('loaiHoaDon',T,'String','NOT NULL, NHAN_PHONG / THEO_KY / CUOI; mỗi hợp đồng tối đa một NHAN_PHONG','FR40, FR49, FR50',''),
('ky',T,'String','yyyy-MM; NULL khi và chỉ khi loại là NHAN_PHONG','FR40, FR45','UK'),
('ngayLap',T,'String','NOT NULL, yyyy-MM-dd; ứng dụng tự ghi ngày lưu, không đổi khi tính lại','FR38, FR40, FR57, FR110',''),
('giaThueDaDung',I,'Long','Giá thuê tháng đã dùng để tính; NULL khi hóa đơn không có dòng tiền phòng','FR45, FR94',''),
('tienPhongNgayConLai',I,'Long','NULL khi không phát sinh; từ 0 đến tiền phòng trên hóa đơn này','FR51, FR66',''),
('khoanGiam',I,'long','NOT NULL, từ 0, mặc định 0','FR51, FR58, FR111','')]
B['ChiTietHoaDon']=[('id',I,'long','PK, tự tăng','FR40','PK'),('idHoaDon',I,'long','FK HoaDon, NOT NULL, xóa theo hóa đơn (ON DELETE CASCADE); UNIQUE cùng với loaiKhoan','FR40, FR94','FK,UK'),
('loaiKhoan',T,'String','NOT NULL, TIEN_PHONG / DIEN / NUOC / INTERNET / RAC / GUI_XE','FR40','UK'),
('chiSoCu',I,'Integer','Chỉ có ở dòng DIEN, NUOC','FR40, FR110',''),('chiSoMoi',I,'Integer','Chỉ có ở dòng DIEN, NUOC; không nhỏ hơn chiSoCu','FR40, FR110',''),
('soLuong',I,'Integer','Số xe ở dòng GUI_XE, 1 ở dòng INTERNET, RAC; NULL ở dòng khác','FR40',''),
('donGia',I,'Long','Đơn giá lúc lập; NULL ở dòng TIEN_PHONG','FR32, FR40',''),('thanhTien',I,'long','NOT NULL, từ 0, đồng','FR40, FR47, FR58','')]
B['ThanhToan']=[('id',I,'long','PK, tự tăng','FR58','PK'),('idHoaDon',I,'long','FK HoaDon, NOT NULL, không xóa theo','FR58','FK'),('soTien',I,'long','NOT NULL, lớn hơn 0, đồng','FR58, FR67',''),
('ngayTra',T,'String','NOT NULL, yyyy-MM-dd','FR58, FR67',''),('hinhThuc',T,'String','NOT NULL, TIEN_MAT / CHUYEN_KHOAN / TRU_COC / CAN_TRU','FR58, FR64, FR65, FR67','')]
B['SuCo']=[('id',I,'long','PK, tự tăng','FR70','PK'),('idPhong',I,'long','FK Phong, NOT NULL','FR70, FR112','FK'),('idTaiKhoanGui',I,'long','FK TaiKhoan, NOT NULL','FR70, FR112','FK'),
('moTa',T,'String','NOT NULL','FR70, FR112',''),('ngayBao',T,'String','NOT NULL, yyyy-MM-dd','FR70, FR112',''),('duongDanAnh',T,'String','NULL được','FR70, FR112',''),
('trangThai',T,'String','NOT NULL, MOI_GHI_NHAN / DANG_XU_LY / DA_XU_LY','FR70, FR71, FR112','')]
B['NhatKyHoatDong']=[('id',I,'long','PK, tự tăng','FR108','PK'),('tenDangNhap',T,'String','NOT NULL, chép dạng chữ, không phải FK','FR108',''),('vaiTro',T,'String','NOT NULL, chép dạng chữ','FR108',''),
('hanhDong',T,'String','NOT NULL','FR108',''),('doiTuong',T,'String','NOT NULL, ví dụ "Hợp đồng B01", không ghi số tiền','FR108',''),('thoiDiem',T,'String','NOT NULL, yyyy-MM-dd HH:mm:ss','FR108','')]
B['CauHinh']=[('id',I,'long','PK, luôn bằng 1','FR105','PK'),('tenNhaTro',T,'String','NOT NULL','FR57, FR105',''),('diaChi',T,'String','NOT NULL','FR105',''),('soDienThoai',T,'String','NOT NULL','FR105',''),
('ngayChotMacDinh',I,'int','NOT NULL, từ 1 đến 28','FR105','')]

# quan he: (cha, chaER, chaUML, con, conER, conUML, nhan, compo)
R=[('DayTro','||','1','Phong','o{','0..*','gồm',0),('Phong','||','1','NguoiThue','o{','0..*','nơi ở',0),('Phong','||','1','HopDong','o{','0..*','được thuê qua',0),
('NguoiThue','||','1','HopDong','o{','0..*','đại diện',0),('NguoiThue','|o','0..1','TaiKhoan','o|','0..1','đăng nhập bằng',0),
('HopDong','||','1','ChiSoDienNuoc','o{','0..*','chốt theo kỳ',0),('HopDong','||','1','HoaDon','o{','0..*','phát sinh',0),
('HoaDon','||','1','ChiTietHoaDon','|{','1..6','gồm dòng',1),('HoaDon','||','1','ThanhToan','o{','0..*','được trả bằng',0),
('Phong','||','1','SuCo','o{','0..*','xảy ra ở',0),('TaiKhoan','||','1','SuCo','o{','0..*','gửi',0)]

UC={1:'Đăng nhập',2:'Đổi mật khẩu',3:'Tạo Admin lần đầu',4:'Tạo tài khoản, gán vai trò',5:'Khóa, mở khóa tài khoản',6:'Đặt lại mật khẩu',7:'Sửa cấu hình chung',8:'Sao lưu dữ liệu',9:'Khôi phục dữ liệu',10:'Xem nhật ký hoạt động',
11:'Quản lý dãy và phòng',12:'Quản lý người thuê',13:'Quản lý sự cố',14:'Lập hợp đồng',15:'Cập nhật hợp đồng',16:'Theo dõi hợp đồng sắp hết hạn',17:'Xóa hợp đồng nhập sai',18:'Lập hóa đơn cuối',19:'Kết thúc hợp đồng',
20:'Cập nhật bảng giá dịch vụ',21:'Chốt chỉ số điện nước',22:'Sửa chỉ số đã chốt',23:'Lập hóa đơn theo kỳ',24:'Chia sẻ hóa đơn',25:'Xóa hóa đơn lập sai',26:'Ghi nhận thanh toán',27:'Trừ nợ vào tiền cọc',28:'Cấn trừ tiền cần hoàn',29:'Xóa thanh toán nhập sai',
30:'Theo dõi nợ',31:'Xem báo cáo',32:'Xem phòng và hợp đồng của mình',33:'Xem hóa đơn của mình',34:'Xem thanh toán và nợ của mình',35:'Báo hỏng và theo dõi xử lý'}
def u(i):return f'UC{i:02d}'
# FR -> (UCs, actor, MH)
A3='Cả ba'
def rng(a,b):return list(range(a,b+1))
F={1:([3],'Admin','MH01'),2:([1],A3,'MH01'),100:([2]+rng(4,35),A3,'MH02 đến MH16'),101:([2],A3,'Hộp thoại ở MH01, MH02, MH13, MH14'),
4:([11],'Chủ trọ','MH03'),5:([11],'Chủ trọ','MH04'),8:([11],'Chủ trọ','MH03, MH04'),9:([11],'Chủ trọ','MH03, MH04'),
11:([12],'Chủ trọ','MH06'),13:([12],'Chủ trọ','MH05'),
16:([14],'Chủ trọ','MH08'),19:([16],'Chủ trọ','MH02, MH07'),21:([15],'Chủ trọ','MH08'),22:([15],'Chủ trọ','MH08'),27:([19],'Chủ trọ','MH08'),30:([17],'Chủ trọ','MH08'),
32:([20],'Chủ trọ','MH02 (hộp thoại)'),35:([21],'Chủ trọ','MH09'),38:([22],'Chủ trọ','MH09'),
40:([23],'Chủ trọ','MH10, MH11'),45:([14,18,23],'Chủ trọ','MH11'),47:([14,18,23],'Chủ trọ','MH11'),49:([14],'Chủ trọ','MH08'),50:([18],'Chủ trọ','MH08, MH11'),51:([18],'Chủ trọ','MH08, MH11'),57:([24],'Chủ trọ','MH11'),94:([25],'Chủ trọ','MH11'),
58:([26],'Chủ trọ','MH11'),63:([30],'Chủ trọ','MH10'),64:([27],'Chủ trọ','MH11'),65:([28],'Chủ trọ','MH11'),66:([29],'Chủ trọ','MH11'),67:([31],'Chủ trọ','MH02'),68:([31],'Chủ trọ','MH02'),
70:([13],'Chủ trọ','MH12'),71:([13],'Chủ trọ','MH12'),73:([2,3,4,6,7,11,12,13,14,15,18,20,21,22,23,26,27,28,35],A3,'Mọi màn có nhập liệu'),
102:([4],'Admin','MH15'),103:([5],'Admin','MH15'),104:([6],'Admin','MH15'),105:([7],'Admin','MH16'),106:([8],'Admin','MH16'),107:([9],'Admin','MH16'),
108:(rng(1,10)+[14,15,17,18,19,20,22,23,25,26,27,28,29],A3,'MH14 (xem); ghi ở mọi màn liên quan'),
109:([32],'Người thuê','MH08, MH13'),110:([33],'Người thuê','MH10, MH11'),111:([34],'Người thuê','MH11, MH13'),112:([35],'Người thuê','MH12')}
