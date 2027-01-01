from data import *
O=[];w=O.append
INI='%%{init: {"elk": {"lineHops": false}, "layered": {"lineHops": false}}}%%\n'
def block(lang,code,img,cap):
    w(f'**Ảnh:** `uml/{img}.png`. {cap}\n\n<!-- {img} -->\n```{lang}\n{code.strip()}\n```\n')
def tbl(h,rows):
    w('| '+' | '.join(h)+' |\n|'+'---|'*len(h)+'\n'+'\n'.join('| '+' | '.join(r)+' |' for r in rows)+'\n')
HEAD="""@startuml
!pragma layout smetana
left to right direction
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 14
skinparam shadowing false
skinparam packageStyle rectangle
skinparam usecase {
  BackgroundColor #EAF3FB
  BorderColor #2F5D8A
}
skinparam noteBackgroundColor #FFF8DC
"""
LE="""<style>
document {
  Margin 40
}
</style>
"""
w("""# UML và thiết kế CSDL: ứng dụng quản lý nhà trọ

- Bản nháp 01/01/2027, dựa trên SRS lần 4 (48 FR, 16 màn hình, 13 bảng, 3 actor). Sửa SRS thì sửa file này theo.
- Phương án A: ứng dụng chạy offline trên một máy, ba vai trò dùng chung một CSDL SQLite, mỗi lúc một phiên đăng nhập.
- Ký hiệu UML theo chuẩn chung, đây là phỏng đoán P8 trong DU-PHONG.md. Thầy có quy ước riêng thì vẽ lại hình, nội dung giữ nguyên.
- Các mục "làm thêm" (SRS mục 14) không có trong sơ đồ nào.
- Khối code dán thẳng được vào công cụ vẽ: use case là PlantUML, các sơ đồ khác là Mermaid. Ảnh dựng sẵn nằm trong thư mục `uml/`.

## 1. Use case

### 1.1 Quy ước

- **include** (nét đứt, từ use case gốc tới phần bắt buộc): làm use case gốc thì luôn phải có phần kia.
- **extend** (nét đứt, từ phần tùy chọn tới use case gốc): chỉ xảy ra khi đúng điều kiện ghi trên mũi tên.
- Mọi use case đều include UC01 Đăng nhập, trừ chính UC01 và UC03 Tạo Admin lần đầu. Lúc chạy UC03 chưa có tài khoản nào để đăng nhập. Quan hệ này vẽ ở sơ đồ tổng quát, ở sơ đồ phân rã ghi bằng note.
- Việc kiểm quyền và ghi nhật ký là bước xử lý bên trong, không phải việc actor muốn làm, nên không vẽ thành use case.

### 1.2 Sơ đồ tổng quát

Sơ đồ này vẽ theo nhóm chức năng, chi tiết từng nhóm ở mục 1.3 đến 1.5.
""")
block('plantuml',HEAD+LE+"""title Ranh giới hệ thống: Ứng dụng quản lý nhà trọ
actor "Admin" as AD
actor "Chủ trọ" as CT
actor "Người thuê" as NT
rectangle " " {
  usecase "UC03 Tạo Admin lần đầu" as UC03
  usecase "Quản lý tài khoản" as G1
  usecase "Cấu hình, sao lưu,\\nxem nhật ký" as G2
  usecase "UC02 Đổi mật khẩu" as UC02
  usecase "Quản lý phòng\\nvà người thuê" as G3
  usecase "Quản lý hợp đồng,\\ntrả phòng" as G4
  usecase "Chốt điện nước,\\nlập hóa đơn" as G5
  usecase "Thu tiền, theo dõi nợ,\\nbáo cáo" as G6
  usecase "Quản lý sự cố" as G7
  usecase "Xem phòng, hợp đồng,\\nhóa đơn, nợ của mình" as G8
  usecase "Báo hỏng" as G9
  usecase "UC01 Đăng nhập" as UC01
}
AD -- UC03
AD -- G1
AD -- G2
AD -- UC02
CT -- UC02
CT -- G3
CT -- G4
CT -- G5
CT -- G6
CT -- G7
NT -- UC02
NT -- G8
NT -- G9
AD -- UC01
CT -- UC01
NT -- UC01
G1 ..> UC01 : <<include>>
G2 ..> UC01 : <<include>>
UC02 ..> UC01 : <<include>>
G3 ..> UC01 : <<include>>
G4 ..> UC01 : <<include>>
G5 ..> UC01 : <<include>>
G6 ..> UC01 : <<include>>
G7 ..> UC01 : <<include>>
G8 ..> UC01 : <<include>>
G9 ..> UC01 : <<include>>
@enduml""",'UC-tong-quat','Cả ba actor đều dùng UC01. Đăng xuất (FR02.4) nằm trong UC01, không tách riêng.')
tbl(['Nhóm ở sơ đồ tổng quát','Use case chi tiết'],[
['Quản lý tài khoản','UC04, UC05, UC06'],['Cấu hình, sao lưu, xem nhật ký','UC07, UC08, UC09, UC10'],['Quản lý phòng và người thuê','UC11, UC12'],['Quản lý hợp đồng, trả phòng','UC14, UC15, UC16, UC17, UC18, UC19'],
['Chốt điện nước, lập hóa đơn','UC20, UC21, UC22, UC23, UC24, UC25'],['Thu tiền, theo dõi nợ, báo cáo','UC26, UC27, UC28, UC29, UC30, UC31'],['Quản lý sự cố','UC13'],['Xem phòng, hợp đồng, hóa đơn, nợ của mình','UC32, UC33, UC34'],['Báo hỏng','UC35']])
def ucd(actor,al,ids,img,cap,ext='',nt='Mọi use case trong sơ đồ\\ninclude UC01 Đăng nhập'):
    s=HEAD+(LE if al=='AD' else '')+f'actor "{actor}" as {al}\nrectangle "Ứng dụng quản lý nhà trọ" {{\n'
    s+=''.join(f'  usecase "{u(i)} {UC[i]}" as {u(i)}\n' for i in ids)+'}\n'
    e=[y for y in ('UC27','UC28') if y in ext]
    s+=''.join(f'{al} -- {u(i)}\n' for i in ids if u(i) not in e)
    s+=ext.strip()+('\n' if ext else '')+f'note "{nt}" as N\n@enduml'
    block('plantuml',s,img,cap)
w('### 1.3 Admin\n')
ucd('Admin','AD',[3,2,4,5,6,8,9,7,10],'UC-admin','UC08 vừa là việc Admin tự làm, vừa là phần tùy chọn khi khôi phục, vì ứng dụng nhắc sao lưu bản hiện tại trước khi thay dữ liệu (FR107.1).',
 'UC09 <.. UC08 : <<extend>>\\n[Admin chọn sao lưu\\nbản hiện tại trước]','Mọi use case trong sơ đồ\\ninclude UC01 Đăng nhập,\\ntrừ UC03')
w('### 1.4 Chủ trọ\n\nChia 4 sơ đồ theo nhóm việc.\n')
ucd('Chủ trọ','CT',[2,11,12,13],'UC-chu-tro-1','Phòng, người thuê, sự cố.')
ucd('Chủ trọ','CT',rng(14,19),'UC-chu-tro-2','Hợp đồng và trả phòng. UC18 phải làm trước UC19, nhưng đó là điều kiện trước (FR27.1), không phải include: chủ trọ lập hóa đơn cuối, thu tiền xong mới kết thúc hợp đồng.')
ucd('Chủ trọ','CT',rng(20,25),'UC-chu-tro-3','Điện nước và hóa đơn. Việc tính lại hóa đơn khi sửa chỉ số (FR38.3) là bước bên trong UC22.')
ucd('Chủ trọ','CT',[30,26,29,31,27,28],'UC-chu-tro-4','Thu tiền và báo cáo. UC27 và UC28 là hai cách ghi thanh toán đặc biệt, chỉ có khi đúng điều kiện nên dùng extend.',
 'UC26 <.. UC27 : <<extend>>\\n[đã có hóa đơn cuối\\nvà còn tiền cọc]\nUC26 <.. UC28 : <<extend>>\\n[hợp đồng còn\\nsố cần hoàn]')
w('### 1.5 Người thuê\n')
ucd('Người thuê','NT',[2]+rng(32,35),'UC-nguoi-thue','UC32 đến UC35 chỉ trả dữ liệu của người đang đăng nhập. Người ở ghép dùng được UC32 (phần phòng) và UC35, không dùng được UC33, UC34.')
w('### 1.6 Bảng đối chiếu FR và use case\n')
order=[1,2,100,101,4,5,8,9,11,13,16,19,21,22,27,30,32,35,38,40,45,47,49,50,51,57,94,58,63,64,65,66,67,68,70,71,73]+rng(102,112)
def comp(l):
    l=sorted(l);o=[];i=0
    while i<len(l):
        j=i
        while j+1<len(l) and l[j+1]==l[j]+1:j+=1
        o+= [f'{u(l[i])} đến {u(l[j])}'] if j-i>=2 else [u(x) for x in l[i:j+1]]
        i=j+1
    return ', '.join(o)
tbl(['FR','Use case','Actor','Màn hình'],[[f'FR{f:02d}',comp(F[f][0]),F[f][1],F[f][2]] for f in order])
w('FR73, FR100 và FR108 là quy tắc dùng chung nên gắn với mọi use case có áp dụng. Cột Actor của FR108 ghi "Cả ba" vì đăng nhập và đổi mật khẩu của ai cũng được ghi lại. FR45, FR47 gắn cả UC14 vì hóa đơn nhận phòng cũng tính tiền phòng theo ngày.\n\nChiều ngược lại, use case nào cũng có FR riêng (không tính ba FR dùng chung):\n')
tbl(['Use case','Tên','FR riêng'],[[u(i),UC[i],', '.join(f'FR{f:02d}' for f in order if f not in(73,100,108) and i in F[f][0]) or 'FR108'] for i in UC])

# ---------- lop
U={}
U['SessionManager']=['getInstance() SessionManager$','setCurrent(TaiKhoan tk) void','isLoggedIn() boolean','getCurrent() TaiKhoan','getIdNguoiThue() long','requireRole(String... vaiTro) void','clear() void']
U['TaiKhoanManager']=['isFirstRun() boolean','createFirstAdmin(String ten, String matKhau) void','login(String ten, String matKhau) TaiKhoan','logout() void','changePassword(String matKhauCu, String matKhauMoi) void','getAll() List~TaiKhoan~','getNguoiThueChuaCoTaiKhoan() List~NguoiThue~','insert(TaiKhoan tk, String matKhau) void','updateVaiTro(long id, String vaiTro, Long idNguoiThue) void','updateTrangThai(long id, String trangThai) void','resetPassword(long id, String matKhauTam) void']
U['HeThongManager']=['getCauHinh() CauHinh','saveCauHinh(CauHinh ch) void','backup(Uri tepDich) void','restore(Uri tepNguon) void','getNhatKy() List~NhatKyHoatDong~']
U['NhaTroManager']=['getAllDayTro() List~DayTro~','searchDayTro(String tuKhoa, String trangThai) List~DayTro~','saveDayTro(DayTro d) void','deleteDayTro(long id) void','searchPhong(String tuKhoa, String trangThai) List~Phong~','getPhong(long id) Phong','savePhong(Phong p) void','deletePhong(long id) void','updateBaoTri(long idPhong, boolean baoTri) void','searchNguoiThue(String tuKhoa) List~NguoiThue~','getNguoiThue(long id) NguoiThue','saveNguoiThue(NguoiThue n) void','deleteNguoiThue(long id) void','searchSuCo(Long idPhong, String trangThai) List~SuCo~','insertSuCo(SuCo s) void','updateTrangThaiSuCo(long id, String trangThai) void']
U['HopDongManager']=['getAll() List~HopDong~','getByPhong(long idPhong) List~HopDong~','getNguoiDangO(long idPhong) List~NguoiThue~','getById(long id) HopDong','getSapHetHan() List~HopDong~','getThangCoTheDoiGia(long idHopDong) List~String~','insert(HopDong h, Long tienPhongDaSua) void','updateNgayKetThuc(long id, String ngay) void','updateSoXe(long id, int soXe) void','updateNguoiDaiDien(long id, long idNguoiThue) void','updateGiaThue(long id, long giaMoi, String thang) void','finish(long id, String lyDo) void','delete(long id) void','-requireDoiThangDuoc(HopDong h, String thangMoi) void$']
U['HoaDonManager']=['getBangGia() List~DichVu~','saveBangGia(List~DichVu~ ds) void','getCacKy() List~String~','getKyMacDinh() String','getChiSoTheoKy(String ky) List~ChiSoDienNuoc~','getNhacChot() NhacChot','insertChiSo(ChiSoDienNuoc c) void','updateChiSo(ChiSoDienNuoc c) boolean','updateChiSoBanDau(long idHopDong, int dien, int nuoc) boolean','getCacKyHoaDon() List~String~','getKyHoaDonMacDinh() String','getHoaDonTheoKy(String ky) List~HoaDon~','getTenNhaTro() String','previewTheoKy(long idHopDong, String ky) HoaDon','previewCuoi(long idHopDong, String ngayTra, int dien, int nuoc) HoaDon','insertTheoKy(long idHopDong, String ky, Long tienPhongDaSua) long','calcTienPhongNgayConLai(long idHopDong, String ngayTra) Long','insertCuoi(HoaDon banXemTruoc, String ngayTra, Long tienPhongNgayConLai) void','getAll() List~HoaDon~','getById(long id) HoaDon','delete(long id) void','~setTienPhongDaSua(HoaDon hd, Long tienPhong) void$','~getTenHoaDon(HoaDon hd) String$','~setHopDong(List~HoaDon~ ds, List~HopDong~ dsHopDong) void$']
U['ThuTienManager']=['insert(ThanhToan t) void','delete(long id) void','getThanhToan(long idHoaDon) List~ThanhToan~','getHoaDonConNo() List~HoaDon~','getDoanhThuNam(int nam) long[]']
U['CongNguoiThueManager']=['getNguoiThue() NguoiThue','getPhong() Phong','getHopDong() List~HopDong~','getHoaDon() List~HoaDon~','getChiTietHoaDon(long idHoaDon) HoaDon','getTongNo() long','getSuCo() List~SuCo~','insertSuCo(String moTa, String duongDanAnh) void']
H={}
H['HoaDonCalculator']=['long GIA_DIEN_GOI_Y = 2091$','calcTienPhongTheoNgay(long giaThue, int soNgay, int soNgayTrongThang) long$','calcTienTheoChiSo(int cu, int moi, long donGia) long$','getGiaThue(HopDong h, String thang) long$','getSoNgayO(HopDong h, String thang) int$','isTinhTheoNgay(HopDong h, String thang) boolean$','calcTienPhong(HopDong h, String thang) long$','getThangTienPhong(HopDong h, HoaDon hd) String$','createNhanPhong(HopDong h, String ngayLap) HoaDon$','createTheoKy(HopDong h, ChiSoDienNuoc chiSo, List~DichVu~ bangGia, String ngayLap) HoaDon$','updateTheoChiSo(HoaDon hd, ChiSoDienNuoc chiSo) void$','getNgayLapSomNhat(String ky) String$','getTieuThu(int chiSoCu, int chiSoMoi) int$','getKyToiNgayChot(int ngayChot, String homNay) String$','calcTongTien(HoaDon hd) long$','calcKhoanGiam(long tienPhongNgayConLai, long conLai) long$','calcConLai(HoaDon hd) long$','calcCanHoan(HoaDon hd) long$','calcTongNo(List~HoaDon~ ds) long$','countPhong(List~HoaDon~ ds) int$','calcCanHoanConLai(List~HoaDon~ ds) long$','calcCocConLai(HopDong h, List~HoaDon~ ds) long$','getTrangThaiThu(HopDong h, HoaDon hd, String homNay) String$','getHanDong(HopDong h, HoaDon hd) String$']
H['HoaDonText']=['getTieuDe(Context context, HoaDon hd) String$','getCau(Context context, int idCau, HoaDon hd) String$','getTenKhoan(String loaiKhoan) int$','getCachTinh(Context context, HoaDon hd, ChiTietHoaDon ct) String$','getGoiYTienPhong(Context context, HopDong h, String thang, long daGo) String$','getDaDongMotPhan(Context context, HoaDon hd) String$','buildShareText(Context context, HoaDon hd, String tenNhaTro) String$']
H['HoaDonImage']=['draw(View khoi, int mauNen) Bitmap$','save(Context context, Bitmap anh) Uri$']
H['PasswordHasher']=['createSalt() String$','hash(String matKhau, String salt) String$','verify(String matKhau, TaiKhoan tk) boolean$']
H['NhatKyLogger']=['log(String hanhDong, String doiTuong) void','logAs(String ten, String vaiTro, String hanhDong, String doiTuong) void']
H['InputValidator']=['requireText(String giaTri, String truong, int idThongBao) String','requirePassword(String matKhau, String truong) void','requirePositive(long so, String truong, int idThongBao) void','requireDateOrder(String ngayTruoc, String ngaySau, boolean choPhepTrung, String truong, int idThongBao) void']
H['DateUtils']=['today() String','countDays(String tu, String den) int','getMonth(String ngay) String','getNextMonth(String thang) String','getPreviousMonth(String thang) String','getSoNgayTrongThang(String thang) int']
H['FormatUtils']=['formatMoney(long soTien) String','parseMoney(String chu) long','formatDate(String ngay) String','toNgay(int nam, int thang, int ngay) String','toNgay(Calendar c) String','parseNumber(String chu) long','formatMonth(String thang) String']
H['Constants']=None
D={
'TaiKhoanDao':['getAll() List~TaiKhoan~','getByTenDangNhap(String ten) TaiKhoan','getById(long id) TaiKhoan','countAdminHoatDong() int','insert(TaiKhoan tk) long','updateMatKhau(long id, String bam, String salt, boolean phaiDoi) void','updateVaiTro(long id, String vaiTro, Long idNguoiThue) void','updateTrangThai(long id, String trangThai) void'],
'HopDongDao':['getAll() List~HopDong~','getByPhong(long idPhong) List~HopDong~','getById(long id) HopDong','getConHieuLuc(long idPhong) HopDong','getByNguoiDaiDien(long idNguoiThue) List~HopDong~','insert(HopDong h) long','update(HopDong h) void','updateChiSoBanDau(long id, int chiSoDien, int chiSoNuoc) void','delete(long id) void'],
'HoaDonDao':['getAll() List~HoaDon~','getById(long id) HoaDon','getByHopDong(long idHopDong) List~HoaDon~','getByIdAndNguoiDaiDien(long id, long idNguoiThue) HoaDon','insert(HoaDon hd) long','update(HoaDon hd) void','delete(long id) void'],
'ChiTietHoaDonDao':['getAll() List~ChiTietHoaDon~','getByHoaDon(long idHoaDon) List~ChiTietHoaDon~','insert(ChiTietHoaDon ct) long','update(ChiTietHoaDon ct) void'],
'ThanhToanDao':['getByHoaDon(long idHoaDon) List~ThanhToan~','getById(long id) ThanhToan','sumByNgayTra(String tu, String den) long','insert(ThanhToan t) void','delete(long id) void'],
'ChiSoDienNuocDao':['getAll() List~ChiSoDienNuoc~','getByHopDong(long idHopDong) List~ChiSoDienNuoc~','insert(ChiSoDienNuoc c) long','update(ChiSoDienNuoc c) void','delete(long id) void'],
'DichVuDao':['getAll() List~DichVu~','update(DichVu d) void'],
'DayTroDao':['getAll() List~DayTro~','insert(DayTro d) long','update(DayTro d) void','delete(long id) void'],
'PhongDao':['getAll() List~Phong~','getById(long id) Phong','insert(Phong p) long','update(Phong p) void','updateBaoTri(long id, boolean baoTri) void','delete(long id) void','hasPhongInDay(long idDayTro) boolean','hasHopDong(long idPhong) boolean','hasNguoiThue(long idPhong) boolean','hasSuCo(long idPhong) boolean'],
'NguoiThueDao':['getAll() List~NguoiThue~','getById(long id) NguoiThue','getDangOByPhong(long idPhong) List~NguoiThue~','getDangOChuaCoTaiKhoan() List~NguoiThue~','insert(NguoiThue n) long','update(NguoiThue n) void','delete(long id) void','hasHopDong(long idNguoiThue) boolean','hasHopDongConHieuLuc(long idNguoiThue) boolean','hasTaiKhoan(long idNguoiThue) boolean','hasSuCo(long idNguoiThue) boolean'],
'SuCoDao':['getByTaiKhoan(long idTaiKhoan) List~SuCo~','search(Long idPhong, String trangThai) List~SuCo~','insert(SuCo s) long','updateTrangThai(long id, String trangThai) void'],
'NhatKyHoatDongDao':['getAll() List~NhatKyHoatDong~','insert(NhatKyHoatDong nk) long'],
'CauHinhDao':['get() CauHinh','save(CauHinh ch) void']}
MD={ # manager -> dao
'TaiKhoanManager':['TaiKhoanDao','NguoiThueDao'],'HeThongManager':['CauHinhDao','NhatKyHoatDongDao'],
'NhaTroManager':['DayTroDao','PhongDao','NguoiThueDao','SuCoDao'],
'HopDongManager':['HopDongDao','HoaDonDao','NguoiThueDao','PhongDao'],
'HoaDonManager':['HoaDonDao','ChiSoDienNuocDao','DichVuDao','HopDongDao','CauHinhDao'],
'ThuTienManager':['ThanhToanDao','HoaDonDao','HopDongDao'],
'CongNguoiThueManager':['NguoiThueDao','PhongDao','HopDongDao','HoaDonDao','SuCoDao'],'NhatKyLogger':['NhatKyHoatDongDao'],'HoaDonDao':['ChiTietHoaDonDao']}
MH=[(1,'LoginActivity',[],['TaiKhoanManager'],'Đăng nhập, tạo Admin lần đầu'),
(2,'ChuTroMainActivity',[],['NhaTroManager','ThuTienManager','HopDongManager','HoaDonManager'],'Trang chính chủ trọ, báo cáo'),
(3,'PhongListActivity',['DayTroAdapter','PhongAdapter'],['NhaTroManager'],'Dãy và phòng'),
(4,'PhongDetailActivity',['HopDongAdapter'],['NhaTroManager','HopDongManager'],'Chi tiết phòng'),
(5,'NguoiThueListActivity',['NguoiThueAdapter'],['NhaTroManager'],'Danh sách người thuê'),
(6,'NguoiThueDetailActivity',[],['NhaTroManager'],'Hồ sơ người thuê'),
(7,'HopDongListActivity',['HopDongAdapter'],['HopDongManager'],'Danh sách hợp đồng'),
(8,'HopDongDetailActivity',[],['HopDongManager','NhaTroManager','HoaDonManager','CongNguoiThueManager'],'Chi tiết hợp đồng'),
(9,'ChiSoDienNuocActivity',['ChiSoDienNuocAdapter'],['HoaDonManager'],'Chốt điện nước'),
(10,'HoaDonListActivity',['HoaDonAdapter','CongNoAdapter'],['HoaDonManager','ThuTienManager','CongNguoiThueManager'],'Danh sách hóa đơn'),
(11,'HoaDonDetailActivity',['ChiTietHoaDonAdapter','ThanhToanAdapter'],['HoaDonManager','ThuTienManager','CongNguoiThueManager'],'Chi tiết hóa đơn, thu tiền'),
(12,'SuCoActivity',['SuCoAdapter'],['NhaTroManager','CongNguoiThueManager'],'Sự cố'),
(13,'NguoiThueMainActivity',[],['CongNguoiThueManager'],'Trang chính người thuê'),
(14,'AdminMainActivity',['NhatKyHoatDongAdapter'],['HeThongManager'],'Trang chính Admin, nhật ký'),
(15,'TaiKhoanActivity',['TaiKhoanAdapter'],['TaiKhoanManager'],'Tài khoản'),
(16,'CauHinhActivity',[],['HeThongManager'],'Cấu hình và sao lưu')]
vis=lambda x: x if x[0] in '~-#' else '+'+x  # khong ghi dau thi la public
DA={'HoaDonAdapter':['showTrangThai(TextView nhan, HoaDon hd) void$'],'DayTroAdapter':['~getSoCot(int rongDp, float coChu) int$']}
AF={'ChuTroMainActivity':['#onStart() void','-showDayPhong(List~DayTro~ ds) void','-countPhong(List~DayTro~ ds, String trangThai) int$','-openDanhSachPhong() void','-showNhacHopDong(int soHopDong) void','-openDanhSachHopDong() void','-showNhacChot(NhacChot nhac) void','-openChotDienNuoc(String ky) void','-showNo(List~HoaDon~ ds) void'],
'PhongListActivity':['onConfigurationChanged(Configuration cauHinh) void'],
'LoginActivity':['onLoginClick() void','showChangePassword() void','openMain(String vaiTro) void','showError(String thongBao) void'],
'ChangePasswordDialog':['show() void','onConfirmClick() void','showError(String thongBao) void'],
'HoaDonListActivity':['~newIntentXemNo(Context context) Intent$','-loadHoaDon() void','-loadNo() void','-showNo(List~HoaDon~ ds) void','-onHoaDonClick(HoaDon hd) void','-showMessage(String cauBao) void'],
'HoaDonDetailActivity':['~newIntentLap(Context context, long idHopDong, String ky) Intent$','~newIntentXem(Context context, long idHoaDon) Intent$','-loadHoaDon(Consumer~HoaDon~ khiXong) void','-onSaveClick() void','-showHopThuTien(Bundle state) void','-confirmXoaLanThu(ThanhToan tt) void','-onThuTienChanged(String viecVuaLam) void','-shareChu() void','-shareAnh() void','-confirmDelete() void','-closeWithMessage(String thongBao) void'],
'TaiKhoanActivity':['loadData() void','onToggleClick(TaiKhoan tk) void','showError(String thongBao) void']}

# ---------- sequence
w("""## 2. Sequence

Quy ước chung cho ba sơ đồ:

- Luồng gọi luôn là Activity, rồi lớp xử lý trong `utils`, rồi DAO. Activity không gọi thẳng DAO.
- Mọi DAO lấy kết nối từ `DatabaseHelper`. Bước này giống nhau nên không vẽ.
- Lớp xử lý từ chối bằng cách ném ngoại lệ có sẵn của Java: `SecurityException` khi sai quyền, `IllegalArgumentException` khi dữ liệu không hợp lệ, `IllegalStateException` khi trạng thái hiện tại không cho làm. Activity bắt ngoại lệ rồi hiện câu báo, hàm hiện là `showError()`, `showMessage()` hoặc `closeWithMessage()` tùy màn hình.
- `NhatKyLogger.log()` tự lấy tên và vai trò từ `SessionManager`, rồi ghi qua `NhatKyHoatDongDao`. Lúc chưa có phiên thì dùng `logAs()`, truyền thẳng tên và vai trò.
- Mọi lời gọi từ Activity hoặc hộp thoại tới Manager chạy ở luồng nền qua `BackgroundTask`, kết quả trả về luồng giao diện. Bước này lặp lại ở mọi màn hình nên không vẽ.

### 2.1 SQ1. Đăng nhập và điều hướng theo vai trò
""")
block('mermaid',"""sequenceDiagram
  actor ND as Người dùng
  participant UI as LoginActivity
  participant DL as ChangePasswordDialog
  participant TM as TaiKhoanManager
  participant DAO as TaiKhoanDao
  participant PH as PasswordHasher
  participant SM as SessionManager
  participant NK as NhatKyLogger
  ND->>UI: onLoginClick()
  UI->>TM: login(ten, matKhau)
  TM->>DAO: getByTenDangNhap(ten)
  DAO-->>TM: tài khoản hoặc null
  opt có tài khoản
    TM->>PH: verify(matKhau, tk)
    PH-->>TM: đúng hoặc sai
  end
  alt không có tài khoản hoặc sai mật khẩu
    TM-->>UI: IllegalArgumentException
    UI->>UI: showError("Sai tên đăng nhập hoặc mật khẩu")
  else đúng mật khẩu nhưng trangThai = KHOA
    TM-->>UI: IllegalStateException
    UI->>UI: showError("Tài khoản đang bị khóa")
  else hợp lệ
    TM->>NK: logAs(ten, vaiTro, "Đăng nhập", ten)
    TM->>SM: setCurrent(tk)
    TM-->>UI: tài khoản
    opt phaiDoiMatKhau = 1
      UI->>UI: showChangePassword()
      UI->>DL: show()
      ND->>DL: onConfirmClick()
      DL->>TM: changePassword(matKhauCu, matKhauMoi)
      TM->>PH: verify(matKhauCu, tk)
      PH-->>TM: đúng
      TM->>DAO: updateMatKhau(id, bam, salt, false)
      TM->>NK: log("Đổi mật khẩu", ten)
      TM->>SM: setCurrent(tk đã cập nhật)
      TM-->>DL: xong
      DL-->>UI: đã đổi mật khẩu
    end
    UI->>UI: openMain(vaiTro)
    Note over UI: CHU_TRO vào MH02<br/>NGUOI_THUE vào MH13<br/>ADMIN vào MH14
  end""",'SQ1','FR02, FR100, FR101.1, FR108. Ca P1, P6, P9, P14.')
w("""1. Ứng dụng tìm tài khoản theo tên rồi băm mật khẩu vừa nhập với salt đã lưu và so hai chuỗi băm. Mật khẩu thật không được lưu ở đâu cả.
2. Sai tên và sai mật khẩu báo cùng một câu, để người lạ không dò được tên nào có thật. Trạng thái khóa chỉ báo khi mật khẩu đúng (FR02.3).
3. Khi mật khẩu là mật khẩu tạm, `SessionManager.requireRole()` từ chối mọi chức năng khác cho tới khi đổi xong. Bỏ ngang hộp đổi mật khẩu thì LoginActivity gọi `TaiKhoanManager.logout()` (FR101.1). Nhập sai mật khẩu tạm, hoặc mật khẩu mới trùng mật khẩu cũ (FR101.2), thì báo lỗi và ở lại hộp này.
4. Phiên chỉ nằm trong bộ nhớ, không ghi ra tệp. Đóng hẳn ứng dụng là mất phiên, mở lại phải đăng nhập (FR02.5).
5. Nhật ký được ghi trước, phiên mở hoặc cập nhật sau. Ghi nhật ký lỗi thì coi như chưa đăng nhập. Khi đổi mật khẩu, việc ghi mật khẩu và nhật ký nằm trong một transaction, xong mới cập nhật phiên.

### 2.2 SQ2. Người thuê xem hóa đơn
""")
block('mermaid',"""sequenceDiagram
  actor NT as Người thuê
  participant L as HoaDonListActivity
  participant D as HoaDonDetailActivity
  participant CM as CongNguoiThueManager
  participant SM as SessionManager
  participant HDD as HopDongDao
  participant HD as HoaDonDao
  NT->>L: mở danh sách hóa đơn
  L->>L: loadHoaDon()
  L->>CM: getHoaDon()
  CM->>SM: requireRole("NGUOI_THUE")
  CM->>SM: getIdNguoiThue()
  SM-->>CM: idNguoiThue của phiên
  CM->>HDD: getByNguoiDaiDien(idNguoiThue)
  HDD-->>CM: các hợp đồng đứng tên
  alt không đứng tên hợp đồng nào (người ở ghép)
    CM-->>L: SecurityException, 0 bản ghi
    L->>L: showMessage("Bạn không có quyền xem")
  else là người đại diện
    loop mỗi hợp đồng
      CM->>HD: getByHopDong(idHopDong)
      HD-->>CM: các hóa đơn
    end
    CM-->>L: danh sách hóa đơn
  end
  NT->>L: onHoaDonClick(hd)
  L->>D: newIntentXem(context, idHoaDon)
  D->>D: loadHoaDon(khiXong)
  D->>CM: getChiTietHoaDon(idHoaDon)
  CM->>SM: requireRole("NGUOI_THUE")
  CM->>SM: getIdNguoiThue()
  SM-->>CM: idNguoiThue của phiên
  CM->>HD: getByIdAndNguoiDaiDien(idHoaDon, idNguoiThue)
  alt hóa đơn của phòng khác, hoặc người ở ghép gọi thẳng
    HD-->>CM: null
    CM-->>D: SecurityException, 0 bản ghi
    D->>D: closeWithMessage("Bạn không có quyền xem")
  else đúng hợp đồng mình đứng tên
    HD-->>CM: hóa đơn kèm các dòng và thanh toán
    CM-->>D: hóa đơn
    D-->>NT: đủ các dòng, chỉ số điện nước cũ và mới
  end""",'SQ2','FR100.1, FR100.2, FR110. Ca P2, P3, P4.')
w("""1. Mã người thuê lấy từ phiên đăng nhập, màn hình không gửi mã này lên. Sửa màn hình hay gọi thẳng hàm cũng không đổi được người đang xem (FR100.2).
2. Màn hình chỉ gửi mã hóa đơn. Điều kiện "hợp đồng của hóa đơn này do người đang đăng nhập đứng tên" nằm ngay trong câu truy vấn, nên hóa đơn của phòng khác không bao giờ được đọc ra rồi mới giấu đi.
3. Quyền xem đi theo người đại diện hiện tại. Đổi người đại diện từ X sang Y thì Y thấy cả hóa đơn cũ, X không còn thấy (ca P4).
4. Người ở ghép bị từ chối ở cả hai bước: danh sách và chi tiết.

### 2.3 SQ3. Admin khóa tài khoản
""")
block('mermaid',"""sequenceDiagram
  actor AD as Admin
  participant UI as TaiKhoanActivity
  participant TM as TaiKhoanManager
  participant SM as SessionManager
  participant DAO as TaiKhoanDao
  participant NK as NhatKyLogger
  AD->>UI: onToggleClick(tk)
  UI->>TM: updateTrangThai(id, "KHOA")
  TM->>SM: requireRole("ADMIN")
  alt không phải Admin
    SM-->>TM: SecurityException
    TM-->>UI: SecurityException
    UI->>UI: showError("Bạn không có quyền")
  else là Admin
    TM->>DAO: getById(id)
    DAO-->>TM: tài khoản cần khóa
    opt tài khoản cần khóa là Admin
      TM->>DAO: countAdminHoatDong()
      DAO-->>TM: số Admin đang hoạt động
    end
    alt là Admin cuối cùng đang hoạt động
      TM-->>UI: IllegalStateException
      UI->>UI: showError("Đây là Admin cuối cùng")
    else được khóa
      TM->>DAO: updateTrangThai(id, "KHOA")
      TM->>NK: log("Khóa tài khoản", tenDangNhap)
      opt khóa chính mình
        TM->>SM: clear()
      end
      TM-->>UI: xong
      UI->>SM: isLoggedIn()
      SM-->>UI: còn phiên hoặc không
      alt còn phiên
        UI->>UI: loadData()
      else đã khóa chính mình
        UI->>UI: openLogin()
      end
    end
  end""",'SQ3','FR103, FR108. Ca P1, P5.')
w("""1. Quyền Admin được kiểm ở lớp xử lý trước khi đọc dữ liệu, không dựa vào việc giấu nút trên màn hình.
2. Phải còn ít nhất một Admin hoạt động, vì nếu khóa hết thì không ai mở khóa lại được (FR103.1).
3. Nhật ký được ghi trước khi xóa phiên, vì `log()` cần biết ai đang thao tác.
4. Khóa chỉ đổi trạng thái, không xóa tài khoản. Mở khóa thì dữ liệu còn nguyên. Mở khóa dùng cùng hàm `updateTrangThai()` với "HOAT_DONG" và bỏ qua bước đếm Admin.
5. Ứng dụng mỗi lúc chỉ có một phiên, nên người bị khóa không thể đang dùng ở nơi khác.

### 2.4 SQ4. Chủ trọ mở trang chính
""")
block('mermaid',"""sequenceDiagram
  actor CT as Chủ trọ
  participant UI as ChuTroMainActivity
  participant NM as NhaTroManager
  participant SM as SessionManager
  participant PD as PhongDao
  participant DD as DayTroDao
  participant V as DayPhongView
  participant HM as HopDongManager
  participant HD as HopDongDao
  CT->>UI: vào trang chính, hoặc quay lại từ màn hình khác
  UI->>UI: onStart()
  UI->>NM: searchDayTro("", null)
  NM->>SM: requireRole("CHU_TRO")
  NM->>PD: getAll()
  PD-->>NM: mọi phòng kèm trạng thái
  NM->>DD: getAll()
  DD-->>NM: mọi dãy
  NM-->>UI: các dãy kèm phòng của từng dãy
  UI->>UI: showDayPhong(ds)
  loop trống, đang thuê, bảo trì
    UI->>UI: countPhong(ds, trangThai)
  end
  UI->>V: setData(ds)
  V-->>CT: mỗi phòng một hình cửa, xếp theo dãy
  UI->>HM: getSapHetHan()
  HM->>SM: requireRole("CHU_TRO")
  HM->>HD: getAll()
  HD-->>HM: mọi hợp đồng
  HM-->>UI: hợp đồng còn từ 0 đến 30 ngày
  UI->>UI: showNhacHopDong(soHopDong)
  opt chạm vào thẻ dãy phòng
    CT->>UI: chạm
    UI->>UI: openDanhSachPhong()
  end
  opt chạm vào thẻ nhắc hợp đồng
    CT->>UI: chạm
    UI->>UI: openDanhSachHopDong()
  end""",'SQ4','FR68, FR68.1, FR68.3, FR19, FR09.')
w("""1. Đọc ở `onStart()` chứ không ở `onCreate()`, để sửa phòng hay hợp đồng xong quay lại thì số liệu luôn mới.
2. Từ khóa rỗng và trạng thái null nghĩa là lấy mọi dãy, mọi phòng. Trang chính dùng lại hàm của MH03, không cần hàm đọc riêng.
3. Ba số phòng đếm ngay trên danh sách vừa đọc, nên luôn khớp với số cửa trên hình.
4. Sai vai trò thì bị từ chối và báo lỗi như SQ3, không vẽ lại. Biểu đồ (FR68.4) thêm ở MD10.
5. Hai lần đọc là hai việc riêng ở luồng nền, việc nào xong thì hiện phần đó. Lời nhắc chốt điện nước (FR105.1) là lần đọc thứ ba, cùng cách làm: `HoaDonManager.getNhacChot()` rồi `showNhacChot()`, không vẽ lại. Khách nợ quá hạn (FR68.2) là lần đọc thứ tư: `ThuTienManager.getHoaDonConNo()` rồi `showNo()`. Không có hợp đồng nào sắp hết hạn thì ẩn thẻ nhắc (FR68.3).

## 3. Class diagram

### 3.1 CD1. Các lớp model (package `models`)

Tên lớp, tên thuộc tính trùng tên bảng, tên cột ở mục 4. Kiểu viết hoa (`Long`, `Integer`) là thuộc tính được để trống. Getter và setter không ghi.

Dấu `/` đứng trước tên là thuộc tính tính ra lúc đọc, không phải cột nên không có trong ERD và từ điển dữ liệu: `Phong.tenDay` lấy từ dãy của phòng, `Phong.trangThai` tính từ hợp đồng còn hiệu lực và cờ bảo trì (FR09), `DayTro.dsPhong` là các phòng của dãy để hiện ở MH03, `NguoiThue.maPhong` lấy từ phòng đang ở để hiện và tìm ở MH05. `NguoiThue.isDaRoi()` trả về true khi đã có ngày rời (FR13.1). `HopDong.maPhong` và `HopDong.tenNguoiDaiDien` do HopDongDao đọc kèm từ bảng Phong và NguoiThue, `HopDong.soNgayConLai` do HopDongManager tính từ hôm nay tới ngày kết thúc. `HopDong.getTrangThai()` dựa vào số ngày đó và `SO_NGAY_CANH_BAO` để ra một trong bốn nhãn: còn hạn, sắp hết hạn, hết hạn, đã kết thúc (FR19). `ChiSoDienNuoc` có sáu thuộc tính do HoaDonManager ghép lúc đọc: hai chỉ số cũ (FR35.2), `kyDau`, `kyConThieu` là tháng phải chốt trước, `maPhong` và `tenNguoiDaiDien`. `ChiSoDienNuoc.isDaChot()` trả về true khi kỳ đó đã có dòng trong CSDL. Lớp `NhacChot` cũng nằm trong package này nhưng chỉ chở dữ liệu lời nhắc, không ứng với bảng nào, nên vẽ ở CD2c. `HoaDon` có bốn thuộc tính không phải cột: `daThu` là tổng các lần thanh toán do HoaDonDao cộng lúc đọc, `hopDong` do HoaDonManager gắn vào để có mã phòng, người đại diện và tính hạn đóng, `canLamTruoc` và `kyCanLamTruoc` cho biết phòng chưa lập hóa đơn còn phải làm việc gì, ở tháng nào. `HoaDon.isDaLap()` phân biệt hóa đơn đã lưu với bản xem trước, `getChiTiet()` lấy một dòng theo loại khoản.
""")
s='classDiagram\n  direction LR\n'
for t,cols in B.items(): s+=f'  class {t} {{\n'+''.join(f'    -{c[2]} {c[0]}\n' for c in cols)+''.join(f'    -{k} /{n}\n' for k,n in TINH.get(t,[]))+''.join(f'    +{x}\n' for x in HAM.get(t,[]))+'  }\n'
for a,_,ua,b,_,ub,l,k in R: s+=f'  {a} "{ua}" {"*--" if k else "--"} "{ub}" {b} : {l}\n'
block('mermaid',s,'CD1','DichVu, NhatKyHoatDong và CauHinh đứng riêng, lý do ở mục 4.2.')
w("""- **Hình thoi đặc** giữa HoaDon và ChiTietHoaDon là quan hệ hợp thành: xóa hóa đơn thì các dòng mất theo, dòng không tồn tại riêng được. Các quan hệ khác là liên kết thường.
- Hóa đơn nhận phòng chỉ có 1 dòng tiền phòng, hóa đơn theo kỳ có 6 dòng, hóa đơn cuối có 5 hoặc 6 dòng.
- Khi đọc một hóa đơn, `HoaDonDao` nạp kèm danh sách dòng vào đối tượng HoaDon. Danh sách này thể hiện quan hệ hợp thành trên hình, không phải cột trong bảng. Các lần thanh toán thì mới cộng thành `daThu`, danh sách từng lần đọc riêng bằng `ThuTienManager.getThanhToan()`.

### 3.2 CD2a. Màn hình của chủ trọ và lớp xử lý

Mũi tên nét đứt là "dùng". Hàm của các lớp Manager ghi ở CD2c.
""")
def cdui(ids,extra=''):
    s=INI+'classDiagram\n  direction LR\n';ads=[];ms=[]
    for n,a,ad,m,_ in MH:
        if n in ids:
            if a in AF and n in(1,2,3,15): s+=f'  class {a} {{\n'+''.join(f'    {vis(x)}\n' for x in AF[a])+'  }\n'
            elif a in AF and 13 in ids: s+=f'  class {a} {{\n'+''.join(f'    {vis(x)}\n' for x in AF[a])+'  }\n'
            else: s+=f'  class {a}\n'
            for x in ad:
                if x not in ads: ads.append(x)
    for a in ads: s+=f'  class {a}\n    <<adapter>> {a}\n'.replace('    <<','  <<')+''.join(f'  {a} : {vis(x)}\n' for x in DA.get(a,[]))
    seen=set()
    for n,a,ad,m,_ in MH:
        if n in ids:
            for x in ad: s+=f'  {x} <.. {a}\n'
            for x in m:
                if (13 in ids)==(x in('CongNguoiThueManager','TaiKhoanManager','HeThongManager')): 
                    s+=f'  {a} ..> {x}\n'
    return s+extra
block('mermaid',cdui([2,3,4,5,6,7,8,9,10,11,12],'  class DichVuDialog\n  class DayTroDialog\n  class ConfirmDeleteDialog\n  PhongListActivity ..> DayTroDialog\n  PhongListActivity ..> ConfirmDeleteDialog\n  PhongDetailActivity ..> ConfirmDeleteDialog\n  NguoiThueDetailActivity ..> ConfirmDeleteDialog\n  DayTroDialog ..> NhaTroManager\n  ChuTroMainActivity ..> DichVuDialog\n  class DayPhongView {\n    +setData(List~DayTro~ dsDay) void\n    +getHinhCua(String trangThai) int$\n  }\n  ChuTroMainActivity ..> DayPhongView\n  PhongAdapter ..> DayPhongView\n  DichVuDialog ..> HoaDonManager\n  class HopDongForm\n  class HopDongDialog\n  HopDongDetailActivity ..> HopDongForm\n  HopDongDetailActivity ..> HopDongDialog\n  HopDongDetailActivity ..> ConfirmDeleteDialog\n  HopDongForm ..> HopDongManager\n  HopDongDialog ..> HopDongManager\n  HopDongDialog ..> HopDongForm\n  HopDongAdapter ..> PhongAdapter\n  class ChiSoDienNuocDialog\n  ChiSoDienNuocActivity ..> ChiSoDienNuocDialog\n  ChiSoDienNuocDialog ..> HoaDonManager\n  class HoaDonText\n  class HoaDonImage\n  HoaDonListActivity ..> HoaDonDetailActivity\n  HoaDonDetailActivity ..> HoaDonText\n  HoaDonDetailActivity ..> HoaDonImage\n  HoaDonDetailActivity ..> ConfirmDeleteDialog\n  HoaDonListActivity ..> DichVuDialog\n  class TheHoaDon\n  HoaDonDetailActivity ..> TheHoaDon\n  TheHoaDon ..> HoaDonAdapter\n  TheHoaDon ..> HoaDonText\n  class ThuTienDialog\n  HoaDonDetailActivity ..> ThuTienDialog\n  ThuTienDialog ..> ThuTienManager\n').replace('  ChiTietHoaDonAdapter <.. HoaDonDetailActivity\n','  ChiTietHoaDonAdapter <.. TheHoaDon\n').replace('  PhongAdapter <.. PhongListActivity\n','  PhongAdapter <.. DayTroAdapter\n'),'CD2a','DayTroAdapter tạo PhongAdapter để hiện các phòng trong từng dãy. MH08, MH10, MH11, MH12 còn dùng CongNguoiThueManager khi người đăng nhập là người thuê, vẽ ở CD2b. ChuTroMainActivity lấy lời nhắc ngày chốt từ HoaDonManager, vì phải đếm phòng chưa chốt. ConfirmDeleteDialog chỉ hỏi lại, việc xóa do Activity truyền vào nên hộp này không gọi Manager nào. DayPhongView (package `utils`) kế thừa LinearLayout, đọc DayTro và Phong ở CD1 để vẽ mỗi phòng một hình cửa (FR68.1), PhongAdapter dùng lại hàm chọn hình cửa của lớp này. HopDongForm là phần nhập khi lập hợp đồng, HopDongDialog là hộp gia hạn, đổi giá, đổi người đại diện, đổi số xe, tách ra để HopDongDetailActivity không quá dài. HopDongDialog dùng lại các hàm tĩnh của HopDongForm, HopDongAdapter dùng lại hàm hiện nhãn màu của PhongAdapter. ChiSoDienNuocActivity, ChiSoDienNuocDialog, ThuTienDialog và DichVuDialog cũng gọi vài hàm tĩnh của HopDongForm, HoaDonAdapter, CongNoAdapter, ChiTietHoaDonAdapter và HopDongForm lấy chữ từ HoaDonText, không vẽ dây để hình đỡ rối. TheHoaDon đổ dữ liệu vào thẻ hóa đơn, dùng cho cả thẻ trên màn hình lẫn thẻ vẽ thành ảnh, và dùng lại hàm hiện nhãn màu của HoaDonAdapter. ThuTienDialog là hộp ghi một lần thu (FR58). HoaDonListActivity có hai cách xem: theo tháng dùng HoaDonAdapter, nợ quá hạn dùng CongNoAdapter (FR63), và mở DichVuDialog khi phòng chưa lập được hóa đơn vì thiếu đơn giá.')
w('### 3.3 CD2b. Màn hình đăng nhập, Admin và người thuê\n')
block('mermaid',cdui([1,13,14,15,16,8,10,11,12],'  class ChangePasswordDialog {\n'+''.join(f'    +{x}\n' for x in AF['ChangePasswordDialog'])+'  }\n  class BaseActivity {\n    <<abstract>>\n    #checkSession(String... vaiTro) boolean\n    +openLogin() void\n    #showSnackbar(View neo, String cauBao) void$\n  }\n  class BaseMainActivity {\n    <<abstract>>\n    #openMainScreen(int idLayout, String vaiTro, Bundle luu) boolean\n  }\n  BaseActivity <|-- LoginActivity\n  BaseActivity <|-- TaiKhoanActivity\n  BaseActivity <|-- BaseMainActivity\n  BaseMainActivity <|-- AdminMainActivity\n  BaseMainActivity <|-- NguoiThueMainActivity\n  LoginActivity ..> ChangePasswordDialog\n  BaseMainActivity ..> ChangePasswordDialog\n  class TaiKhoanDialog\n  TaiKhoanActivity ..> TaiKhoanDialog\n  TaiKhoanDialog ..> TaiKhoanManager\n  ChangePasswordDialog ..> TaiKhoanManager\n  TaiKhoanActivity ..> SessionManager\n').replace('  ChiTietHoaDonAdapter <.. HoaDonDetailActivity\n','  ChiTietHoaDonAdapter <.. HoaDonDetailActivity\n'+'  class TheHoaDon\n  HoaDonDetailActivity ..> TheHoaDon\n  TheHoaDon ..> HoaDonAdapter\n').replace('  ChiTietHoaDonAdapter <.. HoaDonDetailActivity\n','  ChiTietHoaDonAdapter <.. TheHoaDon\n').replace('  CongNoAdapter <.. HoaDonListActivity\n','').replace('  class CongNoAdapter\n  <<adapter>> CongNoAdapter\n',''),'CD2b','Mọi Activity đều kế thừa BaseActivity, hình chỉ vẽ các lớp đăng nhập, tài khoản và trang chính để đỡ rối. ChuTroMainActivity (CD2a) cũng kế thừa BaseMainActivity. Các hộp thoại nằm trong package activities.')
w("""### 3.4 CD2c. Lớp xử lý trong package `utils`

Bảy lớp Manager, mỗi lớp gom một nhóm việc. Hàm nào của Manager cũng bắt đầu bằng kiểm quyền (NFR14), trừ `isFirstRun()`, `createFirstAdmin()`, `login()`, `logout()` vì chưa có hoặc không cần vai trò, và `changePassword()` chỉ cần đang đăng nhập, để người có mật khẩu tạm vẫn đổi được.
""")
s=INI+'classDiagram\n  direction LR\n'
for k,v in list(U.items())+list(H.items()):
    if k in('InputValidator','DateUtils','FormatUtils'):continue
    if v is None: s+=f'  class {k} {{\n    +int NGAY_HAN_DONG = 5$\n  }}\n'
    else: s+=f'  class {k} {{\n'+''.join(f'    {vis(x)}\n' for x in v)+'  }\n'
for m in U:
    if m!='SessionManager': s+=f'  {m} ..> SessionManager\n'
s+='  TaiKhoanManager ..> PasswordHasher\n  NhatKyLogger ..> SessionManager\n'
for m in ['HopDongManager','HoaDonManager','ThuTienManager','CongNguoiThueManager']: s+=f'  {m} ..> HoaDonCalculator\n'
s+='  HoaDonCalculator ..> Constants\n  class NhacChot {\n    -String ky\n    -int ngayChot\n    -int soPhongChuaChot\n  }\n  HoaDonManager ..> NhacChot\n  HopDongManager ..> HoaDonManager\n  ThuTienManager ..> HoaDonManager\n  HoaDonText ..> HoaDonCalculator\n'
block('mermaid',s,'CD2c','Các Manager có ghi dữ liệu đều gọi NhatKyLogger theo danh sách ở FR108.1, không vẽ dây để hình đỡ rối.')
tbl(['Lớp phụ trợ','Hàm chính','Dùng để'],[
['InputValidator','`requireText()`, `requirePassword()`, `requirePositive()`, `requireNotNegative()`, `requireDateOrder()`','Kiểm nhập liệu KT1 đến KT5 (FR73). KT6 kiểm trong HoaDonManager, KT7 trong HopDongManager vì phải đọc CSDL'],
['DateUtils','`today()`, `countDays()`, `getMonth()`, `getNextMonth()`, `getPreviousMonth()`, `getSoNgayTrongThang()`','Cả app lấy ngày hôm nay ở đúng hàm `today()`. Tính số ngày giữa hai ngày, tháng của một ngày, tháng kế tiếp, tháng liền trước, số ngày của một tháng. Không dùng class Android'],
['FormatUtils','`formatMoney()`, `parseMoney()`, `parseNumber()`, `formatDate()`, `formatMonth()`, `toNgay()`','Hiện 2.692.372đ và 31/12/2026 (NFR08), đổi chữ đã gõ thành số tiền, ghép năm, tháng, ngày chọn trong lịch thành 2026-12-31 để lưu. `toNgay(Calendar)` cho ngày hôm nay, `DateUtils.today()` gọi hàm này. `parseNumber()` trả về -1 khi ô để trống, để phân biệt với số 0'],
['DateField','`getNgay()`, `setNgay()`, `setOnChange()`, `reopenCalendar()`, `closeCalendar()`','Ô ngày trên form: chạm vào thì mở lịch, không gõ tay. `setOnChange()` để tính lại tiền phòng tháng đầu khi đổi ngày. Dùng ở MH06, MH08, MH11'],
['BackgroundTask','`load()`, `run()`','Chạy việc đọc, ghi CSDL ở luồng nền rồi trả kết quả về luồng giao diện, để màn hình không đơ'],
['InputException, StateException','`getIdThongBao()`, `getThamSo()`, `getTruong()` (chỉ InputException)','Kế thừa IllegalArgumentException và IllegalStateException, mang theo câu thông báo và các giá trị điền vào câu, ví dụ chỉ số cũ (FR35.3). InputException còn cho biết ô nào sai'],
['FormErrors','`addField()`, `show()`, `clear()`','Đặt câu lỗi ngay dưới ô bị sai'],
['UiText','`getVaiTro()`, `getTrangThai()`, `getCachThu()`, `getHinhThuc()`, `getLoi()`, `getCauLoi()`','Đổi mã trong CSDL và ngoại lệ thành câu tiếng Việt trong `strings.xml`'],
['TextChangeWatcher','`afterTextChanged()`','Chạy một việc mỗi khi chữ trong ô đổi: tìm khi đang gõ, hiện lại số tiền dưới ô giá']])
w('Các lớp trong bảng này không vẽ trên CD2c vì nhỏ và dùng ở nhiều nơi. `updateTrangThai()`, `resetPassword()` và `TaiKhoanActivity.onToggleClick()` viết ở MD13. Các hàm sự cố của NhaTroManager viết ở MD11. Mức giá tối đa ở KT5 là hằng số `GIA_TOI_DA` của NhaTroManager, HopDongManager dùng cùng mức này cho giá thuê, HoaDonManager dùng cho đơn giá dịch vụ.\n\nVới HopDongManager, `insert()` lưu hợp đồng trả trước kèm luôn hóa đơn nhận phòng trong một transaction (FR49), nên dùng lại `setTienPhongDaSua()` và `getTenHoaDon()` của HoaDonManager. Tham số tiền phòng là số chủ trọ đã sửa, null thì lấy số app tính (FR47.1). `finish()` viết ở MD09. `getThangCoTheDoiGia()` đọc hóa đơn rồi trả về các tháng chọn được khi đổi giá (FR22.2). `requireDoiThangDuoc()` chặn dời tháng khi giá đang áp dụng chưa lên hóa đơn, trừ khi giá mới bằng giá trước (FR22.1).\n\nVới HoaDonManager, code đã có phần bảng giá, chỉ số và hóa đơn theo kỳ. `previewCuoi()`, `calcTienPhongNgayConLai()` và `insertCuoi()` viết ở MD09. `updateChiSo()` và `updateChiSoBanDau()` trả về true khi có hóa đơn vừa được tính lại (FR38.3). `getHoaDonTheoKy()` trả về cả phòng chưa lập lẫn đã lập hóa đơn. `insertTheoKy()` không nhận bản xem trước mà tính lại từ CSDL, chỉ lấy tiền phòng đã sửa từ màn hình, rồi trả về mã hóa đơn. `getChiSoTheoKy()` trả về cả phòng chưa chốt lẫn đã chốt, kèm số cũ. HoaDonCalculator là lớp chỉ có hàm tĩnh, `calcKhoanGiam()`, `calcCanHoanConLai()` và `calcCocConLai()` viết ở MD09. `getTrangThaiThu()` nhận ngày hôm nay từ ngoài truyền vào để JUnit thử được nhiều ngày.\n\nVới ThuTienManager, `insert()` đọc lại số còn lại ngay trong transaction nên không thu quá được, kể cả khi bấm hai lần (FR58). `getHoaDonConNo()` trả về hóa đơn đã qua hạn mà chưa thu đủ (FR63). Tổng nợ và số phòng nợ tính từ chính danh sách đó bằng `calcTongNo()` và `countPhong()` của HoaDonCalculator, nên chỉ đọc CSDL một lần. `setHopDong()` của HoaDonManager gắn hợp đồng vào từng hóa đơn, hai Manager dùng chung. `getDoanhThuNam()` viết ở MD10.\n\nHai lớp phục vụ chia sẻ hóa đơn (FR57). `HoaDonText` soạn chữ, thẻ trên màn hình và bản chia sẻ dạng chữ cùng lấy ở đây nên luôn khớp nhau. `HoaDonImage` vẽ khối hóa đơn thành ảnh ở luồng giao diện, lưu thành tệp PNG ở luồng nền, rồi trả về địa chỉ qua FileProvider của AndroidX (khai trong AndroidManifest) để ứng dụng khác được phép đọc đúng ảnh đó.\n')
w("""- **HoaDonCalculator** chứa toàn bộ QT3 đến QT8, số còn lại, trạng thái thu và hạn đóng. Lớp này chỉ nhận đối tượng và trả số, không dùng class Android và không đọc CSDL, nên chạy được bằng JUnit trên máy tính.
- **Lập hóa đơn cuối** gồm hai bước. `previewCuoi()` và `calcTienPhongNgayConLai()` cho chủ trọ xem và sửa số. `insertCuoi()` nhận bản đã sửa, ngày trả phòng và tiền phòng những ngày còn lại (NULL với hợp đồng trả sau hoặc khi trả phòng đúng ngày cuối tháng), rồi ghi tất cả trong một transaction: hóa đơn cuối và các dòng, chỉ số cuối, ngày trả phòng trên HopDong, tienPhongNgayConLai và khoanGiam trên hóa đơn chứa tiền phòng tháng đó.
- **SessionManager** giữ tài khoản đang đăng nhập và kiểm vai trò. Đặt chung vì muốn kiểm quyền thì phải biết ai đang đăng nhập. Lấy qua `getInstance()` để cả ứng dụng dùng đúng một phiên.
- **CongNguoiThueManager** là lối vào duy nhất cho dữ liệu của người thuê. Hàm nào cũng lọc theo phiên, nên khi vấn đáp chỉ cần mở một lớp để chỉ ra chỗ chặn quyền.

### 3.5 CD2d. Package `database`

Mỗi bảng một DAO. Hình ghi các hàm chính.
""")
w('`PhongDao` không có hàm tìm theo chữ: `getAll()` đọc hết phòng rồi NhaTroManager lọc, vì `LIKE` của SQLite không đổi được chữ hoa có dấu. Bốn hàm `has...()` để kiểm điều kiện trước khi xóa dãy, xóa phòng (FR04.1, FR05.1).\n\n`NguoiThueDao` cũng vậy: `getAll()` rồi lọc trong NhaTroManager. Các hàm `has...()` kiểm điều kiện xóa, ghi ngày rời và chuyển phòng (FR11.1, FR11.2), nên NhaTroManager không cần TaiKhoanDao. `getDangOChuaCoTaiKhoan()` chỉ đọc mã, họ tên và phòng, vì Admin không được xem số điện thoại và số giấy tờ. `getDangOByPhong()` để chọn người đại diện (KT7). `getConHieuLuc()` và `getByNguoiDaiDien()` của HopDongDao viết khi MD09 hoặc MD12 cần.\n\n`ChiSoDienNuocDao` đọc cả chuỗi tháng để HoaDonManager ghép chỉ số cũ, `delete()` viết khi module sau cần. `HopDongDao.updateChiSoBanDau()` tách riêng để sửa hợp đồng bình thường không đụng tới hai chỉ số ban đầu. `HoaDonDao` tự gọi `ChiTietHoaDonDao` để đọc và ghi các dòng, nên Manager chỉ làm việc với HoaDonDao. `getByIdAndNguoiDaiDien()` viết ở MD12, `ThanhToanDao.sumByNgayTra()` viết ở MD10. `CauHinhDao` mới có `get()`, mới đọc tên nhà trọ và ngày chốt, phần còn lại viết ở MD13.\n')
s='classDiagram\n  direction LR\n'
for k,v in D.items(): s+=f'  class {k} {{\n'+''.join(f'    +{x}\n' for x in v)+'  }\n'
s+="""  class DatabaseHelper {
    +getInstance(Context c) DatabaseHelper$
    +onConfigure(SQLiteDatabase db) void
    +onCreate(SQLiteDatabase db) void
    +onUpgrade(SQLiteDatabase db, int cu, int moi) void
    +runInTransaction(Runnable viec) void
  }
  class SQLiteOpenHelper
  SQLiteOpenHelper <|-- DatabaseHelper
"""
s+=''.join(f'  {k} ..> DatabaseHelper\n' for k in D)
block('mermaid',s,'CD2d','DatabaseHelper kế thừa SQLiteOpenHelper có sẵn của Android.')
tbl(['Lớp gọi','DAO được dùng'],[[k,', '.join(v)] for k,v in MD.items()])
w("""- Manager gọi thẳng `DatabaseHelper` ở hai chỗ: `runInTransaction()` khi một thao tác ghi nhiều bảng (ví dụ lập hóa đơn ghi HoaDon, ChiTietHoaDon và nhật ký, lỗi giữa chừng thì hủy hết), và khi sao lưu, khôi phục cả tệp CSDL.
- **Xóa hợp đồng nhập sai (FR30)** trong một transaction: `HopDongManager.delete()` kiểm điều kiện FR30.1, xóa hóa đơn nhận phòng qua `HoaDonDao` (các dòng mất theo), rồi xóa hợp đồng; các dòng ChiSoDienNuoc của hợp đồng tự mất theo khóa ngoại. HoaDon và ThanhToan không đặt xóa theo, nên hợp đồng còn hóa đơn hoặc hóa đơn còn thanh toán thì CSDL tự chặn, kể cả khi code quên kiểm.
- `onConfigure()` bật kiểm tra khóa ngoại, vì SQLite mặc định tắt.

### 3.6 Bảng màn hình và lớp
""")
tbl(['Màn hình','Activity','Adapter','Lớp xử lý'],[[f'MH{n:02d} {t}',a,', '.join(ad) or 'Không',', '.join(m)] for n,a,ad,m,t in MH])
w("""Hộp thoại không tính là màn hình: `ChangePasswordDialog` (đổi mật khẩu, dùng ở MH01, MH02, MH13, MH14), `TaiKhoanDialog` (tạo tài khoản, sửa vai trò, MH15), `DayTroDialog` (thêm, sửa dãy, MH03), `ConfirmDeleteDialog` (hỏi lại trước khi xóa, MH03, MH04, MH06, MH08, MH11), `HopDongDialog` (gia hạn, đổi giá, đổi người đại diện, đổi số xe, MH08), `ChiSoDienNuocDialog` (chốt và sửa chỉ số, MH09) `ThuTienDialog` (ghi một lần thu, MH11) và `DichVuDialog` (bảng giá, MH02, MH10). Các hộp thoại nhỏ khác như nhập ngày trả phòng dựng ngay trong Activity.

Mỗi màn hình là một `Activity`, không dùng `Fragment`, để luồng chuyển trang dễ giải thích. Khi chia sẻ hóa đơn dạng ảnh, `HoaDonDetailActivity` lấy một thẻ dựng riêng từ `TheHoaDon.createKhoiAnh()`, luôn nền sáng và không có nhãn nợ, đưa cho `HoaDonImage` vẽ, dạng chữ lấy từ `HoaDonText.buildShareText()`.

## 4. ERD và từ điển dữ liệu

### 4.1 ERD
""")
s='erDiagram\n'
for a,ea,_,b,eb,_,l,k in R: s+=f'  {a} {ea}--{eb} {b} : "{l}"\n'
for t,cols in B.items(): s+=f'  {t} {{\n'+''.join(f'    {c[1]} {c[0]}'+(f' {c[5].replace(",",", ")}' if c[5] else '')+'\n' for c in cols)+'  }\n'
block('mermaid',s,'ERD','PK là khóa chính, FK là khóa ngoại, UK là không trùng. Hai cột cùng ghi UK trong ChiSoDienNuoc, HoaDon, ChiTietHoaDon là không trùng theo cặp.')
w("""### 4.2 Lý do thiết kế

1. **TaiKhoan và NguoiThue là 0..1 và 0..1.** Admin, chủ trọ không phải người thuê, và không phải người thuê nào cũng cần tài khoản. Cột idNguoiThue để trống được và không trùng, nên mỗi người thuê có tối đa một tài khoản.
2. **Giá trị tính ra được thì không lưu.** Trạng thái "đang thuê", "trống", nhãn "hết hạn" của hợp đồng, nhãn "Quá hạn" của hóa đơn, tổng tiền, số còn lại, trạng thái thu, nợ, số cần hoàn, cọc còn lại đều tính từ dữ liệu gốc lúc xem, nên không bao giờ lệch với dữ liệu gốc. Phong chỉ lưu baoTri vì chỉ chủ trọ biết phòng đang sửa. Có ba ngoại lệ ở HoaDon và ChiTietHoaDon: giaThueDaDung và thanhTien là số chụp lại lúc lập, tienPhongNgayConLai và khoanGiam được chốt lúc lập hóa đơn cuối. Tính lại sau này sẽ ra số khác vì giá và số đã trả thay đổi.
3. **Ba loại hóa đơn trong một bảng.** Hóa đơn nhận phòng có ky = NULL. Cặp (idHopDong, ky) không trùng, nên một kỳ có tối đa một hóa đơn theo kỳ hoặc hóa đơn cuối. SQLite coi các giá trị NULL là khác nhau, nên cần thêm một ràng buộc không trùng riêng cho loại NHAN_PHONG. Việc lập đúng thứ tự kỳ và không lập sớm (FR40.2, FR40.3) kiểm trong HoaDonManager, vì phải so với dòng khác và ngày hiện tại.
4. **ChiSoDienNuoc gắn với HopDong, không gắn với Phong.** Một phòng đổi khách giữa tháng thì mỗi hợp đồng có chỉ số riêng, không trộn vào nhau. Chỉ số đầu là chiSoDienBanDau, chiSoNuocBanDau ở HopDong; các kỳ sau lấy chỉ số mới của kỳ trước, nên bảng này không lưu chỉ số cũ. ChiTietHoaDon chép lại chỉ số cũ, mới và đơn giá để hóa đơn đã lập không đổi khi bảng giá đổi.
5. **HopDong giữ một lần đổi giá gần nhất.** Tháng trước thangApDung dùng giaTruoc, từ thangApDung dùng giaMoi. Lúc ký, giaMoi là giá thuê ban đầu, hai cột kia để trống. Hạn chế: giá cũ hơn nữa không còn, nên FR94.3 chặn xóa hóa đơn lập theo giá đó. Hợp đồng còn hiệu lực khi lyDoKetThuc còn trống, không xét ngayTraPhong, vì ngày trả phòng được ghi lúc lập hóa đơn cuối, trước khi kết thúc hợp đồng.
6. **NhatKyHoatDong không có khóa ngoại.** Tên và vai trò chép dạng chữ để dòng nhật ký giữ đúng tình trạng lúc đó, kể cả khi tài khoản đổi vai trò hoặc CSDL được khôi phục từ bản khác. Bảng này không có cột tiền.
7. **Mật khẩu gồm ba cột.** matKhauBam là kết quả băm, salt là chuỗi ngẫu nhiên riêng từng tài khoản để hai người trùng mật khẩu vẫn ra hai chuỗi khác nhau, phaiDoiMatKhau đánh dấu mật khẩu tạm.
8. **SuCo ghi phòng và tài khoản gửi.** Gắn với tài khoản, không gắn với NguoiThue, vì chủ trọ cũng ghi sự cố. duongDanAnh chỉ lưu đường dẫn, ảnh nằm trong bộ nhớ riêng của ứng dụng để CSDL nhẹ.
9. **DichVu đúng 5 dòng, CauHinh nhiều nhất một dòng.** Năm dòng DichVu tạo sẵn khi tạo CSDL với donGia trống, để biết đơn giá nào chưa lưu (KT6) và lúc nào gợi ý 2.091đ (FR32.2). CauHinh có dòng id = 1 khi Admin lưu lần đầu. DichVu không nối với ChiTietHoaDon vì hóa đơn đã chép đơn giá.
10. **Tiền là số nguyên đồng, ngày là chữ dạng yyyy-MM-dd.** Số nguyên không bị sai số như số thực. SQLite không có kiểu ngày riêng; dạng yyyy-MM-dd và yyyy-MM xếp theo bảng chữ cái là đúng thứ tự thời gian, nên so sánh và sắp xếp được ngay trong câu truy vấn. Màn hình mới đổi sang 31/12/2026.

Các ràng buộc ở điểm 1, điểm 3 và quy tắc mỗi phòng tối đa một hợp đồng còn hiệu lực đã được thử trên SQLite bằng dữ liệu sai: cả 7 lần thêm sai đều bị từ chối. Đây là thử riêng ràng buộc, chưa phải thử ứng dụng.

### 4.3 Từ điển dữ liệu
""")
VN={'TaiKhoan':'tài khoản đăng nhập','DayTro':'dãy trọ','Phong':'phòng','NguoiThue':'người thuê, cả đang ở và đã rời','HopDong':'hợp đồng thuê','DichVu':'bảng giá 5 dịch vụ','ChiSoDienNuoc':'chỉ số chốt theo hợp đồng và kỳ','HoaDon':'hóa đơn','ChiTietHoaDon':'các dòng của hóa đơn','ThanhToan':'từng lần thanh toán','SuCo':'sự cố, báo hỏng','NhatKyHoatDong':'nhật ký hoạt động','CauHinh':'cấu hình chung'}
for t,cols in B.items():
    w(f'**{t}**: {VN[t]}\n');tbl(['Cột','Kiểu','Ràng buộc','FR dùng'],[[c[0],c[1],c[3],c[4]] for c in cols])
w("""## 5. Thứ tự module

Thứ tự code: phân quyền, các module chủ trọ, người thuê, rồi Admin. Chưa xếp theo tuần. Module nào cũng dùng thêm TaiKhoan và NhatKyHoatDong từ MD01 nên không ghi lại.
""")
M=[('MD01 Đăng nhập, phân quyền','UC01, UC02, UC03, UC04','BaseActivity, BaseMainActivity, LoginActivity, TaiKhoanActivity, TaiKhoanDialog, ChangePasswordDialog, TaiKhoanManager, SessionManager, PasswordHasher, NhatKyLogger','TaiKhoan, NhatKyHoatDong','Không'),
('MD02 Dãy, phòng','UC11','PhongListActivity, PhongDetailActivity, DayTroDialog, ConfirmDeleteDialog, NhaTroManager','DayTro, Phong','MD01'),
('MD03 Người thuê','UC12','NguoiThueListActivity, NguoiThueDetailActivity, NhaTroManager','NguoiThue','MD02'),
('MD04 Hợp đồng','UC14, UC15, UC16, UC17','HopDongListActivity, HopDongDetailActivity, HopDongForm, HopDongDialog, HopDongManager','HopDong','MD02, MD03'),
('MD05 Bảng giá','UC20','DichVuDialog, HoaDonManager','DichVu','MD01'),
('MD06 Chốt điện nước','UC21, UC22','ChiSoDienNuocActivity, ChiSoDienNuocDialog, HoaDonManager, NhacChot','ChiSoDienNuoc','MD04'),
('MD07 Hóa đơn','UC23, UC24, UC25','HoaDonListActivity, HoaDonDetailActivity, TheHoaDon, HoaDonManager, HoaDonCalculator, HoaDonText, HoaDonImage','HoaDon, ChiTietHoaDon','MD04, MD05, MD06'),
('MD08 Thu tiền','UC26, UC29, UC30','HoaDonListActivity, HoaDonDetailActivity, ThuTienDialog, CongNoAdapter, ThuTienManager','ThanhToan','MD07'),
('MD09 Trả phòng','UC18, UC19, UC27, UC28','HopDongDetailActivity, HoaDonManager, HopDongManager, ThuTienManager','HopDong, HoaDon, ThanhToan, NguoiThue','MD07, MD08'),
('MD10 Báo cáo','UC31','ChuTroMainActivity, DayPhongView, NhaTroManager, ThuTienManager','ThanhToan, HoaDon, Phong','MD02, MD04, MD08'),
('MD11 Sự cố','UC13','SuCoActivity, NhaTroManager','SuCo','MD02'),
('MD12 Người thuê sử dụng','UC32, UC33, UC34, UC35','NguoiThueMainActivity, CongNguoiThueManager','NguoiThue, HopDong, HoaDon, ThanhToan, SuCo','MD01, MD03, MD04, MD07, MD08, MD11'),
('MD13 Admin','UC05, UC06, UC07, UC08, UC09, UC10','AdminMainActivity, TaiKhoanActivity, CauHinhActivity, TaiKhoanManager, HeThongManager','TaiKhoan, CauHinh, NhatKyHoatDong','MD01')]
tbl(['Thứ tự và module','UC','Class chính','Bảng dùng','Cần có trước'],[[f'{i}. {m[0]}']+list(m[1:]) for i,m in enumerate(M,1)])
w("""Phần phải chờ module sau mới thử đủ:

| Module | Phần chưa thử đủ | Chờ |
|---|---|---|
| MD01 | Gắn tài khoản với người thuê (FR102.1), vào trang người thuê | MD03, MD12 |
| MD01 | Tài khoản bị khóa (FR02.3), đổi mật khẩu tạm (FR101.1) | MD13 |
| MD02 | Trạng thái phòng (FR09), lịch sử hợp đồng (FR08.1), chặn xóa phòng có hợp đồng (FR05.1) | MD04 |
| MD03 | Chặn xóa người từng đứng tên hợp đồng (FR11.1), chặn ghi ngày rời và chuyển phòng khi đang đứng tên (FR11.2) | MD04 |
| MD02, MD03 | Chặn xóa phòng, người thuê đã có sự cố (FR05.1, FR11.1) | MD11 |
| MD04 | Hóa đơn nhận phòng (FR49), chặn đổi giá theo hóa đơn (FR22.1), chọn tháng đã qua (FR22.2), chặn xóa hợp đồng (FR30.1) | MD07 |
| MD06 | Tính lại hóa đơn (FR38.3); phần khách trả dư | MD07; MD08 |
| MD07 | Khách trả phòng giữa tháng (FR47), gỡ hóa đơn cuối (FR94.1) | MD09 |
| MD08 | Chặn xóa thanh toán (FR66.1, FR65.2) | MD09 |
| MD10 | Doanh thu có trừ cọc, không có cấn trừ (FR67) | MD09 |

Trang chính của ba vai trò (MH02, MH13, MH14) dựng khung trống ngay ở MD01 để có chỗ điều hướng tới, nội dung thêm dần ở MD10, MD12, MD13. Riêng hình dãy phòng và ba số phòng của MH02 (FR68.1) đã làm sớm cùng lúc thiết kế lại giao diện, thẻ nhắc hợp đồng sắp hết hạn (FR68.3) làm ở MD04, lời nhắc chốt điện nước (FR105.1) làm ở MD06, thẻ khách nợ quá hạn (FR68.2) làm ở MD08.
""")
import os
if os.path.exists('/tmp/u/kq.md'): w(open('/tmp/u/kq.md').read())
w('''## 7. Chỗ SRS chưa đủ và điều đang phỏng đoán

**SRS chưa nói, đã vẽ theo cách ghi dưới đây, không tự thêm bảng hay chức năng:**

1. **Người thuê quay lại hoặc chuyển phòng.** NguoiThue chỉ giữ một phòng, một ngày vào, một ngày rời. Đang vẽ theo cách: người đã rời quay lại thì thêm hồ sơ mới, nên số giấy tờ không đặt ràng buộc không trùng. Người chuyển phòng thì sửa idPhong, không còn dấu vết phòng cũ. Người đang đứng tên hợp đồng không chuyển được (FR11.2).
2. **Hình thức trả thường.** FR58 không liệt kê. Đang dùng tiền mặt và chuyển khoản theo hồ sơ case mục 3.
3. **Chỉ số điện nước là số nguyên.** SRS không nói có số lẻ hay không, mọi ca kiểm tra đều dùng số nguyên.
4. **Ngày chốt khi Admin chưa lưu cấu hình.** SRS đã ghi ở FR105.1: trang chính chủ trọ không hiện lời nhắc.

**Kỳ đã chốt 01/01/2027:**

5. Tên bảng, lớp model và cột là tiếng Việt không dấu, giống nhau giữa sơ đồ, CSDL, code và báo cáo.
6. HoaDon có cột `ngayLap` (FR40.8). `insertTheoKy()`, `insertCuoi()` và việc lập hóa đơn nhận phòng tự ghi ngày lưu. Tính lại do sửa chỉ số thì giữ nguyên `ngayLap` (FR38.3).
7. Giữ 13 bảng và quy tắc chặn FR94.3, không thêm bảng lịch sử giá thuê.

**Phỏng đoán:**

8. Ký hiệu UML theo chuẩn chung (P8), thư viện và SQLiteOpenHelper (P5), quy tắc tiền (P7), công tơ không bị thay (P13).
9. Phần MD01 đến MD08 và hình dãy phòng ở trang chính đã sửa theo code. Tên hàm của các module còn lại là thiết kế trước khi viết code, code đổi tên hàm nào thì sửa lại sơ đồ đó.

Chưa làm trong lần này: đặc tả use case, activity diagram, sequence cho các chức năng của chủ trọ như lập hóa đơn và trả phòng.
''')
open('/tmp/u/UML.part.md','w').write('\n'.join(O))
import json
json.dump({'U':U,'H':H,'D':D,'AF':AF},open('/tmp/u/cls.json','w'))
