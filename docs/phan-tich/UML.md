# UML và thiết kế CSDL: ứng dụng quản lý nhà trọ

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

**Ảnh:** `uml/UC-tong-quat.png`. Cả ba actor đều dùng UC01. Đăng xuất (FR02.4) nằm trong UC01, không tách riêng.

<!-- UC-tong-quat -->
```plantuml
@startuml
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
<style>
document {
  Margin 40
}
</style>
title Ranh giới hệ thống: Ứng dụng quản lý nhà trọ
actor "Admin" as AD
actor "Chủ trọ" as CT
actor "Người thuê" as NT
rectangle " " {
  usecase "UC03 Tạo Admin lần đầu" as UC03
  usecase "Quản lý tài khoản" as G1
  usecase "Cấu hình, sao lưu,\nxem nhật ký" as G2
  usecase "UC02 Đổi mật khẩu" as UC02
  usecase "Quản lý phòng\nvà người thuê" as G3
  usecase "Quản lý hợp đồng,\ntrả phòng" as G4
  usecase "Chốt điện nước,\nlập hóa đơn" as G5
  usecase "Thu tiền, theo dõi nợ,\nbáo cáo" as G6
  usecase "Quản lý sự cố" as G7
  usecase "Xem phòng, hợp đồng,\nhóa đơn, nợ của mình" as G8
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
@enduml
```

| Nhóm ở sơ đồ tổng quát | Use case chi tiết |
|---|---|
| Quản lý tài khoản | UC04, UC05, UC06 |
| Cấu hình, sao lưu, xem nhật ký | UC07, UC08, UC09, UC10 |
| Quản lý phòng và người thuê | UC11, UC12 |
| Quản lý hợp đồng, trả phòng | UC14, UC15, UC16, UC17, UC18, UC19 |
| Chốt điện nước, lập hóa đơn | UC20, UC21, UC22, UC23, UC24, UC25 |
| Thu tiền, theo dõi nợ, báo cáo | UC26, UC27, UC28, UC29, UC30, UC31 |
| Quản lý sự cố | UC13 |
| Xem phòng, hợp đồng, hóa đơn, nợ của mình | UC32, UC33, UC34 |
| Báo hỏng | UC35 |

### 1.3 Admin

**Ảnh:** `uml/UC-admin.png`. UC08 vừa là việc Admin tự làm, vừa là phần tùy chọn khi khôi phục, vì ứng dụng nhắc sao lưu bản hiện tại trước khi thay dữ liệu (FR107.1).

<!-- UC-admin -->
```plantuml
@startuml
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
<style>
document {
  Margin 40
}
</style>
actor "Admin" as AD
rectangle "Ứng dụng quản lý nhà trọ" {
  usecase "UC03 Tạo Admin lần đầu" as UC03
  usecase "UC02 Đổi mật khẩu" as UC02
  usecase "UC04 Tạo tài khoản, gán vai trò" as UC04
  usecase "UC05 Khóa, mở khóa tài khoản" as UC05
  usecase "UC06 Đặt lại mật khẩu" as UC06
  usecase "UC08 Sao lưu dữ liệu" as UC08
  usecase "UC09 Khôi phục dữ liệu" as UC09
  usecase "UC07 Sửa cấu hình chung" as UC07
  usecase "UC10 Xem nhật ký hoạt động" as UC10
}
AD -- UC03
AD -- UC02
AD -- UC04
AD -- UC05
AD -- UC06
AD -- UC08
AD -- UC09
AD -- UC07
AD -- UC10
UC09 <.. UC08 : <<extend>>\n[Admin chọn sao lưu\nbản hiện tại trước]
note "Mọi use case trong sơ đồ\ninclude UC01 Đăng nhập,\ntrừ UC03" as N
@enduml
```

### 1.4 Chủ trọ

Chia 4 sơ đồ theo nhóm việc.

**Ảnh:** `uml/UC-chu-tro-1.png`. Phòng, người thuê, sự cố.

<!-- UC-chu-tro-1 -->
```plantuml
@startuml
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
actor "Chủ trọ" as CT
rectangle "Ứng dụng quản lý nhà trọ" {
  usecase "UC02 Đổi mật khẩu" as UC02
  usecase "UC11 Quản lý dãy và phòng" as UC11
  usecase "UC12 Quản lý người thuê" as UC12
  usecase "UC13 Quản lý sự cố" as UC13
}
CT -- UC02
CT -- UC11
CT -- UC12
CT -- UC13
note "Mọi use case trong sơ đồ\ninclude UC01 Đăng nhập" as N
@enduml
```

**Ảnh:** `uml/UC-chu-tro-2.png`. Hợp đồng và trả phòng. UC18 phải làm trước UC19, nhưng đó là điều kiện trước (FR27.1), không phải include: chủ trọ lập hóa đơn cuối, thu tiền xong mới kết thúc hợp đồng.

<!-- UC-chu-tro-2 -->
```plantuml
@startuml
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
actor "Chủ trọ" as CT
rectangle "Ứng dụng quản lý nhà trọ" {
  usecase "UC14 Lập hợp đồng" as UC14
  usecase "UC15 Cập nhật hợp đồng" as UC15
  usecase "UC16 Theo dõi hợp đồng sắp hết hạn" as UC16
  usecase "UC17 Xóa hợp đồng nhập sai" as UC17
  usecase "UC18 Lập hóa đơn cuối" as UC18
  usecase "UC19 Kết thúc hợp đồng" as UC19
}
CT -- UC14
CT -- UC15
CT -- UC16
CT -- UC17
CT -- UC18
CT -- UC19
note "Mọi use case trong sơ đồ\ninclude UC01 Đăng nhập" as N
@enduml
```

**Ảnh:** `uml/UC-chu-tro-3.png`. Điện nước và hóa đơn. Việc tính lại hóa đơn khi sửa chỉ số (FR38.3) là bước bên trong UC22.

<!-- UC-chu-tro-3 -->
```plantuml
@startuml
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
actor "Chủ trọ" as CT
rectangle "Ứng dụng quản lý nhà trọ" {
  usecase "UC20 Cập nhật bảng giá dịch vụ" as UC20
  usecase "UC21 Chốt chỉ số điện nước" as UC21
  usecase "UC22 Sửa chỉ số đã chốt" as UC22
  usecase "UC23 Lập hóa đơn theo kỳ" as UC23
  usecase "UC24 Chia sẻ hóa đơn" as UC24
  usecase "UC25 Xóa hóa đơn lập sai" as UC25
}
CT -- UC20
CT -- UC21
CT -- UC22
CT -- UC23
CT -- UC24
CT -- UC25
note "Mọi use case trong sơ đồ\ninclude UC01 Đăng nhập" as N
@enduml
```

**Ảnh:** `uml/UC-chu-tro-4.png`. Thu tiền và báo cáo. UC27 và UC28 là hai cách ghi thanh toán đặc biệt, chỉ có khi đúng điều kiện nên dùng extend.

<!-- UC-chu-tro-4 -->
```plantuml
@startuml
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
actor "Chủ trọ" as CT
rectangle "Ứng dụng quản lý nhà trọ" {
  usecase "UC30 Theo dõi nợ" as UC30
  usecase "UC26 Ghi nhận thanh toán" as UC26
  usecase "UC29 Xóa thanh toán nhập sai" as UC29
  usecase "UC31 Xem báo cáo" as UC31
  usecase "UC27 Trừ nợ vào tiền cọc" as UC27
  usecase "UC28 Cấn trừ tiền cần hoàn" as UC28
}
CT -- UC30
CT -- UC26
CT -- UC29
CT -- UC31
UC26 <.. UC27 : <<extend>>\n[đã có hóa đơn cuối\nvà còn tiền cọc]
UC26 <.. UC28 : <<extend>>\n[hợp đồng còn\nsố cần hoàn]
note "Mọi use case trong sơ đồ\ninclude UC01 Đăng nhập" as N
@enduml
```

### 1.5 Người thuê

**Ảnh:** `uml/UC-nguoi-thue.png`. UC32 đến UC35 chỉ trả dữ liệu của người đang đăng nhập. Người ở ghép dùng được UC32 (phần phòng) và UC35, không dùng được UC33, UC34.

<!-- UC-nguoi-thue -->
```plantuml
@startuml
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
actor "Người thuê" as NT
rectangle "Ứng dụng quản lý nhà trọ" {
  usecase "UC02 Đổi mật khẩu" as UC02
  usecase "UC32 Xem phòng và hợp đồng của mình" as UC32
  usecase "UC33 Xem hóa đơn của mình" as UC33
  usecase "UC34 Xem thanh toán và nợ của mình" as UC34
  usecase "UC35 Báo hỏng và theo dõi xử lý" as UC35
}
NT -- UC02
NT -- UC32
NT -- UC33
NT -- UC34
NT -- UC35
note "Mọi use case trong sơ đồ\ninclude UC01 Đăng nhập" as N
@enduml
```

### 1.6 Bảng đối chiếu FR và use case

| FR | Use case | Actor | Màn hình |
|---|---|---|---|
| FR01 | UC03 | Admin | MH01 |
| FR02 | UC01 | Cả ba | MH01 |
| FR100 | UC02, UC04 đến UC35 | Cả ba | MH02 đến MH16 |
| FR101 | UC02 | Cả ba | Hộp thoại ở MH01, MH02, MH13, MH14 |
| FR04 | UC11 | Chủ trọ | MH03 |
| FR05 | UC11 | Chủ trọ | MH04 |
| FR08 | UC11 | Chủ trọ | MH03, MH04 |
| FR09 | UC11 | Chủ trọ | MH03, MH04 |
| FR11 | UC12 | Chủ trọ | MH06 |
| FR13 | UC12 | Chủ trọ | MH05 |
| FR16 | UC14 | Chủ trọ | MH08 |
| FR19 | UC16 | Chủ trọ | MH02, MH07 |
| FR21 | UC15 | Chủ trọ | MH08 |
| FR22 | UC15 | Chủ trọ | MH08 |
| FR27 | UC19 | Chủ trọ | MH08 |
| FR30 | UC17 | Chủ trọ | MH08 |
| FR32 | UC20 | Chủ trọ | MH02 (hộp thoại) |
| FR35 | UC21 | Chủ trọ | MH09 |
| FR38 | UC22 | Chủ trọ | MH09 |
| FR40 | UC23 | Chủ trọ | MH10, MH11 |
| FR45 | UC14, UC18, UC23 | Chủ trọ | MH11 |
| FR47 | UC14, UC18, UC23 | Chủ trọ | MH11 |
| FR49 | UC14 | Chủ trọ | MH08 |
| FR50 | UC18 | Chủ trọ | MH08, MH11 |
| FR51 | UC18 | Chủ trọ | MH08, MH11 |
| FR57 | UC24 | Chủ trọ | MH11 |
| FR94 | UC25 | Chủ trọ | MH11 |
| FR58 | UC26 | Chủ trọ | MH11 |
| FR63 | UC30 | Chủ trọ | MH10 |
| FR64 | UC27 | Chủ trọ | MH11 |
| FR65 | UC28 | Chủ trọ | MH11 |
| FR66 | UC29 | Chủ trọ | MH11 |
| FR67 | UC31 | Chủ trọ | MH02 |
| FR68 | UC31 | Chủ trọ | MH02 |
| FR70 | UC13 | Chủ trọ | MH12 |
| FR71 | UC13 | Chủ trọ | MH12 |
| FR73 | UC02 đến UC04, UC06, UC07, UC11 đến UC15, UC18, UC20 đến UC23, UC26 đến UC28, UC35 | Cả ba | Mọi màn có nhập liệu |
| FR102 | UC04 | Admin | MH15 |
| FR103 | UC05 | Admin | MH15 |
| FR104 | UC06 | Admin | MH15 |
| FR105 | UC07 | Admin | MH16 |
| FR106 | UC08 | Admin | MH16 |
| FR107 | UC09 | Admin | MH16 |
| FR108 | UC01 đến UC10, UC14, UC15, UC17 đến UC20, UC22, UC23, UC25 đến UC29 | Cả ba | MH14 (xem); ghi ở mọi màn liên quan |
| FR109 | UC32 | Người thuê | MH08, MH13 |
| FR110 | UC33 | Người thuê | MH10, MH11 |
| FR111 | UC34 | Người thuê | MH11, MH13 |
| FR112 | UC35 | Người thuê | MH12 |

FR73, FR100 và FR108 là quy tắc dùng chung nên gắn với mọi use case có áp dụng. Cột Actor của FR108 ghi "Cả ba" vì đăng nhập và đổi mật khẩu của ai cũng được ghi lại. FR45, FR47 gắn cả UC14 vì hóa đơn nhận phòng cũng tính tiền phòng theo ngày.

Chiều ngược lại, use case nào cũng có FR riêng (không tính ba FR dùng chung):

| Use case | Tên | FR riêng |
|---|---|---|
| UC01 | Đăng nhập | FR02 |
| UC02 | Đổi mật khẩu | FR101 |
| UC03 | Tạo Admin lần đầu | FR01 |
| UC04 | Tạo tài khoản, gán vai trò | FR102 |
| UC05 | Khóa, mở khóa tài khoản | FR103 |
| UC06 | Đặt lại mật khẩu | FR104 |
| UC07 | Sửa cấu hình chung | FR105 |
| UC08 | Sao lưu dữ liệu | FR106 |
| UC09 | Khôi phục dữ liệu | FR107 |
| UC10 | Xem nhật ký hoạt động | FR108 |
| UC11 | Quản lý dãy và phòng | FR04, FR05, FR08, FR09 |
| UC12 | Quản lý người thuê | FR11, FR13 |
| UC13 | Quản lý sự cố | FR70, FR71 |
| UC14 | Lập hợp đồng | FR16, FR45, FR47, FR49 |
| UC15 | Cập nhật hợp đồng | FR21, FR22 |
| UC16 | Theo dõi hợp đồng sắp hết hạn | FR19 |
| UC17 | Xóa hợp đồng nhập sai | FR30 |
| UC18 | Lập hóa đơn cuối | FR45, FR47, FR50, FR51 |
| UC19 | Kết thúc hợp đồng | FR27 |
| UC20 | Cập nhật bảng giá dịch vụ | FR32 |
| UC21 | Chốt chỉ số điện nước | FR35 |
| UC22 | Sửa chỉ số đã chốt | FR38 |
| UC23 | Lập hóa đơn theo kỳ | FR40, FR45, FR47 |
| UC24 | Chia sẻ hóa đơn | FR57 |
| UC25 | Xóa hóa đơn lập sai | FR94 |
| UC26 | Ghi nhận thanh toán | FR58 |
| UC27 | Trừ nợ vào tiền cọc | FR64 |
| UC28 | Cấn trừ tiền cần hoàn | FR65 |
| UC29 | Xóa thanh toán nhập sai | FR66 |
| UC30 | Theo dõi nợ | FR63 |
| UC31 | Xem báo cáo | FR67, FR68 |
| UC32 | Xem phòng và hợp đồng của mình | FR109 |
| UC33 | Xem hóa đơn của mình | FR110 |
| UC34 | Xem thanh toán và nợ của mình | FR111 |
| UC35 | Báo hỏng và theo dõi xử lý | FR112 |

## 2. Sequence

Quy ước chung cho ba sơ đồ:

- Luồng gọi luôn là Activity, rồi lớp xử lý trong `utils`, rồi DAO. Activity không gọi thẳng DAO.
- Mọi DAO lấy kết nối từ `DatabaseHelper`. Bước này giống nhau nên không vẽ.
- Lớp xử lý từ chối bằng cách ném ngoại lệ có sẵn của Java: `SecurityException` khi sai quyền, `IllegalArgumentException` khi dữ liệu không hợp lệ, `IllegalStateException` khi trạng thái hiện tại không cho làm. Activity bắt ngoại lệ rồi hiện câu báo, hàm hiện là `showError()`, `showMessage()` hoặc `closeWithMessage()` tùy màn hình.
- `NhatKyLogger.log()` tự lấy tên và vai trò từ `SessionManager`, rồi ghi qua `NhatKyHoatDongDao`. Lúc chưa có phiên thì dùng `logAs()`, truyền thẳng tên và vai trò.
- Mọi lời gọi từ Activity hoặc hộp thoại tới Manager chạy ở luồng nền qua `BackgroundTask`, kết quả trả về luồng giao diện. Bước này lặp lại ở mọi màn hình nên không vẽ.

### 2.1 SQ1. Đăng nhập và điều hướng theo vai trò

**Ảnh:** `uml/SQ1.png`. FR02, FR100, FR101.1, FR108. Ca P1, P6, P9, P14.

<!-- SQ1 -->
```mermaid
sequenceDiagram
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
  end
```

1. Ứng dụng tìm tài khoản theo tên rồi băm mật khẩu vừa nhập với salt đã lưu và so hai chuỗi băm. Mật khẩu thật không được lưu ở đâu cả.
2. Sai tên và sai mật khẩu báo cùng một câu, để người lạ không dò được tên nào có thật. Trạng thái khóa chỉ báo khi mật khẩu đúng (FR02.3).
3. Khi mật khẩu là mật khẩu tạm, `SessionManager.requireRole()` từ chối mọi chức năng khác cho tới khi đổi xong. Bỏ ngang hộp đổi mật khẩu thì LoginActivity gọi `TaiKhoanManager.logout()` (FR101.1). Nhập sai mật khẩu tạm, hoặc mật khẩu mới trùng mật khẩu cũ (FR101.2), thì báo lỗi và ở lại hộp này.
4. Phiên chỉ nằm trong bộ nhớ, không ghi ra tệp. Đóng hẳn ứng dụng là mất phiên, mở lại phải đăng nhập (FR02.5).
5. Nhật ký được ghi trước, phiên mở hoặc cập nhật sau. Ghi nhật ký lỗi thì coi như chưa đăng nhập. Khi đổi mật khẩu, việc ghi mật khẩu và nhật ký nằm trong một transaction, xong mới cập nhật phiên.

### 2.2 SQ2. Người thuê xem hóa đơn

**Ảnh:** `uml/SQ2.png`. FR100.1, FR100.2, FR110. Ca P2, P3, P4.

<!-- SQ2 -->
```mermaid
sequenceDiagram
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
  end
```

1. Mã người thuê lấy từ phiên đăng nhập, màn hình không gửi mã này lên. Sửa màn hình hay gọi thẳng hàm cũng không đổi được người đang xem (FR100.2).
2. Màn hình chỉ gửi mã hóa đơn. Điều kiện "hợp đồng của hóa đơn này do người đang đăng nhập đứng tên" nằm ngay trong câu truy vấn, nên hóa đơn của phòng khác không bao giờ được đọc ra rồi mới giấu đi.
3. Quyền xem đi theo người đại diện hiện tại. Đổi người đại diện từ X sang Y thì Y thấy cả hóa đơn cũ, X không còn thấy (ca P4).
4. Người ở ghép bị từ chối ở cả hai bước: danh sách và chi tiết.

### 2.3 SQ3. Admin khóa tài khoản

**Ảnh:** `uml/SQ3.png`. FR103, FR108. Ca P1, P5.

<!-- SQ3 -->
```mermaid
sequenceDiagram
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
  end
```

1. Quyền Admin được kiểm ở lớp xử lý trước khi đọc dữ liệu, không dựa vào việc giấu nút trên màn hình.
2. Phải còn ít nhất một Admin hoạt động, vì nếu khóa hết thì không ai mở khóa lại được (FR103.1).
3. Nhật ký được ghi trước khi xóa phiên, vì `log()` cần biết ai đang thao tác.
4. Khóa chỉ đổi trạng thái, không xóa tài khoản. Mở khóa thì dữ liệu còn nguyên. Mở khóa dùng cùng hàm `updateTrangThai()` với "HOAT_DONG" và bỏ qua bước đếm Admin.
5. Ứng dụng mỗi lúc chỉ có một phiên, nên người bị khóa không thể đang dùng ở nơi khác.

### 2.4 SQ4. Chủ trọ mở trang chính

**Ảnh:** `uml/SQ4.png`. FR68, FR68.1, FR68.3, FR19, FR09.

<!-- SQ4 -->
```mermaid
sequenceDiagram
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
  end
```

1. Đọc ở `onStart()` chứ không ở `onCreate()`, để sửa phòng hay hợp đồng xong quay lại thì số liệu luôn mới.
2. Từ khóa rỗng và trạng thái null nghĩa là lấy mọi dãy, mọi phòng. Trang chính dùng lại hàm của MH03, không cần hàm đọc riêng.
3. Ba số phòng đếm ngay trên danh sách vừa đọc, nên luôn khớp với số cửa trên hình.
4. Sai vai trò thì bị từ chối và báo lỗi như SQ3, không vẽ lại. Biểu đồ (FR68.4) thêm ở MD10.
5. Hai lần đọc là hai việc riêng ở luồng nền, việc nào xong thì hiện phần đó. Lời nhắc chốt điện nước (FR105.1) là lần đọc thứ ba, cùng cách làm: `HoaDonManager.getNhacChot()` rồi `showNhacChot()`, không vẽ lại. Khách nợ quá hạn (FR68.2) là lần đọc thứ tư: `ThuTienManager.getHoaDonConNo()` rồi `showNo()`. Không có hợp đồng nào sắp hết hạn thì ẩn thẻ nhắc (FR68.3).

## 3. Class diagram

### 3.1 CD1. Các lớp model (package `models`)

Tên lớp, tên thuộc tính trùng tên bảng, tên cột ở mục 4. Kiểu viết hoa (`Long`, `Integer`) là thuộc tính được để trống. Getter và setter không ghi.

Dấu `/` đứng trước tên là thuộc tính tính ra lúc đọc, không phải cột nên không có trong ERD và từ điển dữ liệu: `Phong.tenDay` lấy từ dãy của phòng, `Phong.trangThai` tính từ hợp đồng còn hiệu lực và cờ bảo trì (FR09), `DayTro.dsPhong` là các phòng của dãy để hiện ở MH03, `NguoiThue.maPhong` lấy từ phòng đang ở để hiện và tìm ở MH05. `NguoiThue.isDaRoi()` trả về true khi đã có ngày rời (FR13.1). `HopDong.maPhong` và `HopDong.tenNguoiDaiDien` do HopDongDao đọc kèm từ bảng Phong và NguoiThue, `HopDong.soNgayConLai` do HopDongManager tính từ hôm nay tới ngày kết thúc. `HopDong.getTrangThai()` dựa vào số ngày đó và `SO_NGAY_CANH_BAO` để ra một trong bốn nhãn: còn hạn, sắp hết hạn, hết hạn, đã kết thúc (FR19). `ChiSoDienNuoc` có sáu thuộc tính do HoaDonManager ghép lúc đọc: hai chỉ số cũ (FR35.2), `kyDau`, `kyConThieu` là tháng phải chốt trước, `maPhong` và `tenNguoiDaiDien`. `ChiSoDienNuoc.isDaChot()` trả về true khi kỳ đó đã có dòng trong CSDL. Lớp `NhacChot` cũng nằm trong package này nhưng chỉ chở dữ liệu lời nhắc, không ứng với bảng nào, nên vẽ ở CD2c. `HoaDon` có bốn thuộc tính không phải cột: `daThu` là tổng các lần thanh toán do HoaDonDao cộng lúc đọc, `hopDong` do HoaDonManager gắn vào để có mã phòng, người đại diện và tính hạn đóng, `canLamTruoc` và `kyCanLamTruoc` cho biết phòng chưa lập hóa đơn còn phải làm việc gì, ở tháng nào. `HoaDon.isDaLap()` phân biệt hóa đơn đã lưu với bản xem trước, `getChiTiet()` lấy một dòng theo loại khoản.

**Ảnh:** `uml/CD1.png`. DichVu, NhatKyHoatDong và CauHinh đứng riêng, lý do ở mục 4.2.

<!-- CD1 -->
```mermaid
classDiagram
  direction LR
  class TaiKhoan {
    -long id
    -String tenDangNhap
    -String matKhauBam
    -String salt
    -boolean phaiDoiMatKhau
    -String vaiTro
    -String trangThai
    -Long idNguoiThue
  }
  class DayTro {
    -long id
    -String tenDay
    -List~Phong~ /dsPhong
  }
  class Phong {
    -long id
    -long idDayTro
    -String maPhong
    -long giaNiemYet
    -boolean baoTri
    -String /tenDay
    -String /trangThai
  }
  class NguoiThue {
    -long id
    -long idPhong
    -String hoTen
    -String soDienThoai
    -String soGiayTo
    -String ngayVao
    -String ngayRoi
    -String /maPhong
    +isDaRoi() boolean
  }
  class HopDong {
    -long id
    -long idPhong
    -long idNguoiDaiDien
    -String ngayBatDau
    -String ngayKetThuc
    -String cachThu
    -long tienCoc
    -int soXe
    -int chiSoDienBanDau
    -int chiSoNuocBanDau
    -Long giaTruoc
    -long giaMoi
    -String thangApDung
    -String ngayTraPhong
    -String lyDoKetThuc
    -String /maPhong
    -String /tenNguoiDaiDien
    -int /soNgayConLai
    +int SO_NGAY_CANH_BAO = 30$
    +isDaKetThuc() boolean
    +getTrangThai() String
  }
  class DichVu {
    -long id
    -String loaiDichVu
    -Long donGia
  }
  class ChiSoDienNuoc {
    -long id
    -long idHopDong
    -String ky
    -int chiSoDienMoi
    -int chiSoNuocMoi
    -int /chiSoDienCu
    -int /chiSoNuocCu
    -boolean /kyDau
    -String /kyConThieu
    -String /maPhong
    -String /tenNguoiDaiDien
    +isDaChot() boolean
  }
  class HoaDon {
    -long id
    -long idHopDong
    -String loaiHoaDon
    -String ky
    -String ngayLap
    -Long giaThueDaDung
    -Long tienPhongNgayConLai
    -long khoanGiam
    -long /daThu
    -HopDong /hopDong
    -String /canLamTruoc
    -String /kyCanLamTruoc
    +isDaLap() boolean
    +getChiTiet(String loaiKhoan) ChiTietHoaDon
  }
  class ChiTietHoaDon {
    -long id
    -long idHoaDon
    -String loaiKhoan
    -Integer chiSoCu
    -Integer chiSoMoi
    -Integer soLuong
    -Long donGia
    -long thanhTien
  }
  class ThanhToan {
    -long id
    -long idHoaDon
    -long soTien
    -String ngayTra
    -String hinhThuc
  }
  class SuCo {
    -long id
    -long idPhong
    -long idTaiKhoanGui
    -String moTa
    -String ngayBao
    -String duongDanAnh
    -String trangThai
  }
  class NhatKyHoatDong {
    -long id
    -String tenDangNhap
    -String vaiTro
    -String hanhDong
    -String doiTuong
    -String thoiDiem
  }
  class CauHinh {
    -long id
    -String tenNhaTro
    -String diaChi
    -String soDienThoai
    -int ngayChotMacDinh
  }
  DayTro "1" -- "0..*" Phong : gồm
  Phong "1" -- "0..*" NguoiThue : nơi ở
  Phong "1" -- "0..*" HopDong : được thuê qua
  NguoiThue "1" -- "0..*" HopDong : đại diện
  NguoiThue "0..1" -- "0..1" TaiKhoan : đăng nhập bằng
  HopDong "1" -- "0..*" ChiSoDienNuoc : chốt theo kỳ
  HopDong "1" -- "0..*" HoaDon : phát sinh
  HoaDon "1" *-- "1..6" ChiTietHoaDon : gồm dòng
  HoaDon "1" -- "0..*" ThanhToan : được trả bằng
  Phong "1" -- "0..*" SuCo : xảy ra ở
  TaiKhoan "1" -- "0..*" SuCo : gửi
```

- **Hình thoi đặc** giữa HoaDon và ChiTietHoaDon là quan hệ hợp thành: xóa hóa đơn thì các dòng mất theo, dòng không tồn tại riêng được. Các quan hệ khác là liên kết thường.
- Hóa đơn nhận phòng chỉ có 1 dòng tiền phòng, hóa đơn theo kỳ có 6 dòng, hóa đơn cuối có 5 hoặc 6 dòng.
- Khi đọc một hóa đơn, `HoaDonDao` nạp kèm danh sách dòng vào đối tượng HoaDon. Danh sách này thể hiện quan hệ hợp thành trên hình, không phải cột trong bảng. Các lần thanh toán thì mới cộng thành `daThu`, danh sách từng lần đọc riêng bằng `ThuTienManager.getThanhToan()`.

### 3.2 CD2a. Màn hình của chủ trọ và lớp xử lý

Mũi tên nét đứt là "dùng". Hàm của các lớp Manager ghi ở CD2c.

**Ảnh:** `uml/CD2a.png`. DayTroAdapter tạo PhongAdapter để hiện các phòng trong từng dãy. MH08, MH10, MH11, MH12 còn dùng CongNguoiThueManager khi người đăng nhập là người thuê, vẽ ở CD2b. ChuTroMainActivity lấy lời nhắc ngày chốt từ HoaDonManager, vì phải đếm phòng chưa chốt. ConfirmDeleteDialog chỉ hỏi lại, việc xóa do Activity truyền vào nên hộp này không gọi Manager nào. DayPhongView (package `utils`) kế thừa LinearLayout, đọc DayTro và Phong ở CD1 để vẽ mỗi phòng một hình cửa (FR68.1), PhongAdapter dùng lại hàm chọn hình cửa của lớp này. HopDongForm là phần nhập khi lập hợp đồng, HopDongDialog là hộp gia hạn, đổi giá, đổi người đại diện, đổi số xe, tách ra để HopDongDetailActivity không quá dài. HopDongDialog dùng lại các hàm tĩnh của HopDongForm, HopDongAdapter dùng lại hàm hiện nhãn màu của PhongAdapter. ChiSoDienNuocActivity, ChiSoDienNuocDialog, ThuTienDialog và DichVuDialog cũng gọi vài hàm tĩnh của HopDongForm, HoaDonAdapter, CongNoAdapter, ChiTietHoaDonAdapter và HopDongForm lấy chữ từ HoaDonText, không vẽ dây để hình đỡ rối. TheHoaDon đổ dữ liệu vào thẻ hóa đơn, dùng cho cả thẻ trên màn hình lẫn thẻ vẽ thành ảnh, và dùng lại hàm hiện nhãn màu của HoaDonAdapter. ThuTienDialog là hộp ghi một lần thu (FR58). HoaDonListActivity có hai cách xem: theo tháng dùng HoaDonAdapter, nợ quá hạn dùng CongNoAdapter (FR63), và mở DichVuDialog khi phòng chưa lập được hóa đơn vì thiếu đơn giá.

<!-- CD2a -->
```mermaid
%%{init: {"elk": {"lineHops": false}, "layered": {"lineHops": false}}}%%
classDiagram
  direction LR
  class ChuTroMainActivity {
    #onStart() void
    -showDayPhong(List~DayTro~ ds) void
    -countPhong(List~DayTro~ ds, String trangThai) int$
    -openDanhSachPhong() void
    -showNhacHopDong(int soHopDong) void
    -openDanhSachHopDong() void
    -showNhacChot(NhacChot nhac) void
    -openChotDienNuoc(String ky) void
    -showNo(List~HoaDon~ ds) void
  }
  class PhongListActivity {
    +onConfigurationChanged(Configuration cauHinh) void
  }
  class PhongDetailActivity
  class NguoiThueListActivity
  class NguoiThueDetailActivity
  class HopDongListActivity
  class HopDongDetailActivity
  class ChiSoDienNuocActivity
  class HoaDonListActivity
  class HoaDonDetailActivity
  class SuCoActivity
  class DayTroAdapter
  <<adapter>> DayTroAdapter
  DayTroAdapter : ~getSoCot(int rongDp, float coChu) int$
  class PhongAdapter
  <<adapter>> PhongAdapter
  class HopDongAdapter
  <<adapter>> HopDongAdapter
  class NguoiThueAdapter
  <<adapter>> NguoiThueAdapter
  class ChiSoDienNuocAdapter
  <<adapter>> ChiSoDienNuocAdapter
  class HoaDonAdapter
  <<adapter>> HoaDonAdapter
  HoaDonAdapter : +showTrangThai(TextView nhan, HoaDon hd) void$
  class CongNoAdapter
  <<adapter>> CongNoAdapter
  class ChiTietHoaDonAdapter
  <<adapter>> ChiTietHoaDonAdapter
  class ThanhToanAdapter
  <<adapter>> ThanhToanAdapter
  class SuCoAdapter
  <<adapter>> SuCoAdapter
  ChuTroMainActivity ..> NhaTroManager
  ChuTroMainActivity ..> ThuTienManager
  ChuTroMainActivity ..> HopDongManager
  ChuTroMainActivity ..> HoaDonManager
  DayTroAdapter <.. PhongListActivity
  PhongAdapter <.. DayTroAdapter
  PhongListActivity ..> NhaTroManager
  HopDongAdapter <.. PhongDetailActivity
  PhongDetailActivity ..> NhaTroManager
  PhongDetailActivity ..> HopDongManager
  NguoiThueAdapter <.. NguoiThueListActivity
  NguoiThueListActivity ..> NhaTroManager
  NguoiThueDetailActivity ..> NhaTroManager
  HopDongAdapter <.. HopDongListActivity
  HopDongListActivity ..> HopDongManager
  HopDongDetailActivity ..> HopDongManager
  HopDongDetailActivity ..> NhaTroManager
  HopDongDetailActivity ..> HoaDonManager
  ChiSoDienNuocAdapter <.. ChiSoDienNuocActivity
  ChiSoDienNuocActivity ..> HoaDonManager
  HoaDonAdapter <.. HoaDonListActivity
  CongNoAdapter <.. HoaDonListActivity
  HoaDonListActivity ..> HoaDonManager
  HoaDonListActivity ..> ThuTienManager
  ChiTietHoaDonAdapter <.. TheHoaDon
  ThanhToanAdapter <.. HoaDonDetailActivity
  HoaDonDetailActivity ..> HoaDonManager
  HoaDonDetailActivity ..> ThuTienManager
  SuCoAdapter <.. SuCoActivity
  SuCoActivity ..> NhaTroManager
  class DichVuDialog
  class DayTroDialog
  class ConfirmDeleteDialog
  PhongListActivity ..> DayTroDialog
  PhongListActivity ..> ConfirmDeleteDialog
  PhongDetailActivity ..> ConfirmDeleteDialog
  NguoiThueDetailActivity ..> ConfirmDeleteDialog
  DayTroDialog ..> NhaTroManager
  ChuTroMainActivity ..> DichVuDialog
  class DayPhongView {
    +setData(List~DayTro~ dsDay) void
    +getHinhCua(String trangThai) int$
  }
  ChuTroMainActivity ..> DayPhongView
  PhongAdapter ..> DayPhongView
  DichVuDialog ..> HoaDonManager
  class HopDongForm
  class HopDongDialog
  HopDongDetailActivity ..> HopDongForm
  HopDongDetailActivity ..> HopDongDialog
  HopDongDetailActivity ..> ConfirmDeleteDialog
  HopDongForm ..> HopDongManager
  HopDongDialog ..> HopDongManager
  HopDongDialog ..> HopDongForm
  HopDongAdapter ..> PhongAdapter
  class ChiSoDienNuocDialog
  ChiSoDienNuocActivity ..> ChiSoDienNuocDialog
  ChiSoDienNuocDialog ..> HoaDonManager
  class HoaDonText
  class HoaDonImage
  HoaDonListActivity ..> HoaDonDetailActivity
  HoaDonDetailActivity ..> HoaDonText
  HoaDonDetailActivity ..> HoaDonImage
  HoaDonDetailActivity ..> ConfirmDeleteDialog
  HoaDonListActivity ..> DichVuDialog
  class TheHoaDon
  HoaDonDetailActivity ..> TheHoaDon
  TheHoaDon ..> HoaDonAdapter
  TheHoaDon ..> HoaDonText
  class ThuTienDialog
  HoaDonDetailActivity ..> ThuTienDialog
  ThuTienDialog ..> ThuTienManager
```

### 3.3 CD2b. Màn hình đăng nhập, Admin và người thuê

**Ảnh:** `uml/CD2b.png`. Mọi Activity đều kế thừa BaseActivity, hình chỉ vẽ các lớp đăng nhập, tài khoản và trang chính để đỡ rối. ChuTroMainActivity (CD2a) cũng kế thừa BaseMainActivity. Các hộp thoại nằm trong package activities.

<!-- CD2b -->
```mermaid
%%{init: {"elk": {"lineHops": false}, "layered": {"lineHops": false}}}%%
classDiagram
  direction LR
  class LoginActivity {
    +onLoginClick() void
    +showChangePassword() void
    +openMain(String vaiTro) void
    +showError(String thongBao) void
  }
  class HopDongDetailActivity
  class HoaDonListActivity {
    ~newIntentXemNo(Context context) Intent$
    -loadHoaDon() void
    -loadNo() void
    -showNo(List~HoaDon~ ds) void
    -onHoaDonClick(HoaDon hd) void
    -showMessage(String cauBao) void
  }
  class HoaDonDetailActivity {
    ~newIntentLap(Context context, long idHopDong, String ky) Intent$
    ~newIntentXem(Context context, long idHoaDon) Intent$
    -loadHoaDon(Consumer~HoaDon~ khiXong) void
    -onSaveClick() void
    -showHopThuTien(Bundle state) void
    -confirmXoaLanThu(ThanhToan tt) void
    -onThuTienChanged(String viecVuaLam) void
    -shareChu() void
    -shareAnh() void
    -confirmDelete() void
    -closeWithMessage(String thongBao) void
  }
  class SuCoActivity
  class NguoiThueMainActivity
  class AdminMainActivity
  class TaiKhoanActivity {
    +loadData() void
    +onToggleClick(TaiKhoan tk) void
    +showError(String thongBao) void
  }
  class CauHinhActivity
  class HoaDonAdapter
  <<adapter>> HoaDonAdapter
  HoaDonAdapter : +showTrangThai(TextView nhan, HoaDon hd) void$
  class ChiTietHoaDonAdapter
  <<adapter>> ChiTietHoaDonAdapter
  class ThanhToanAdapter
  <<adapter>> ThanhToanAdapter
  class SuCoAdapter
  <<adapter>> SuCoAdapter
  class NhatKyHoatDongAdapter
  <<adapter>> NhatKyHoatDongAdapter
  class TaiKhoanAdapter
  <<adapter>> TaiKhoanAdapter
  LoginActivity ..> TaiKhoanManager
  HopDongDetailActivity ..> CongNguoiThueManager
  HoaDonAdapter <.. HoaDonListActivity
  HoaDonListActivity ..> CongNguoiThueManager
  ChiTietHoaDonAdapter <.. TheHoaDon
  class TheHoaDon
  HoaDonDetailActivity ..> TheHoaDon
  TheHoaDon ..> HoaDonAdapter
  ThanhToanAdapter <.. HoaDonDetailActivity
  HoaDonDetailActivity ..> CongNguoiThueManager
  SuCoAdapter <.. SuCoActivity
  SuCoActivity ..> CongNguoiThueManager
  NguoiThueMainActivity ..> CongNguoiThueManager
  NhatKyHoatDongAdapter <.. AdminMainActivity
  AdminMainActivity ..> HeThongManager
  TaiKhoanAdapter <.. TaiKhoanActivity
  TaiKhoanActivity ..> TaiKhoanManager
  CauHinhActivity ..> HeThongManager
  class ChangePasswordDialog {
    +show() void
    +onConfirmClick() void
    +showError(String thongBao) void
  }
  class BaseActivity {
    <<abstract>>
    #checkSession(String... vaiTro) boolean
    +openLogin() void
    #showSnackbar(View neo, String cauBao) void$
  }
  class BaseMainActivity {
    <<abstract>>
    #openMainScreen(int idLayout, String vaiTro, Bundle luu) boolean
  }
  BaseActivity <|-- LoginActivity
  BaseActivity <|-- TaiKhoanActivity
  BaseActivity <|-- BaseMainActivity
  BaseMainActivity <|-- AdminMainActivity
  BaseMainActivity <|-- NguoiThueMainActivity
  LoginActivity ..> ChangePasswordDialog
  BaseMainActivity ..> ChangePasswordDialog
  class TaiKhoanDialog
  TaiKhoanActivity ..> TaiKhoanDialog
  TaiKhoanDialog ..> TaiKhoanManager
  ChangePasswordDialog ..> TaiKhoanManager
  TaiKhoanActivity ..> SessionManager
```

### 3.4 CD2c. Lớp xử lý trong package `utils`

Bảy lớp Manager, mỗi lớp gom một nhóm việc. Hàm nào của Manager cũng bắt đầu bằng kiểm quyền (NFR14), trừ `isFirstRun()`, `createFirstAdmin()`, `login()`, `logout()` vì chưa có hoặc không cần vai trò, và `changePassword()` chỉ cần đang đăng nhập, để người có mật khẩu tạm vẫn đổi được.

**Ảnh:** `uml/CD2c.png`. Các Manager có ghi dữ liệu đều gọi NhatKyLogger theo danh sách ở FR108.1, không vẽ dây để hình đỡ rối.

<!-- CD2c -->
```mermaid
%%{init: {"elk": {"lineHops": false}, "layered": {"lineHops": false}}}%%
classDiagram
  direction LR
  class SessionManager {
    +getInstance() SessionManager$
    +setCurrent(TaiKhoan tk) void
    +isLoggedIn() boolean
    +getCurrent() TaiKhoan
    +getIdNguoiThue() long
    +requireRole(String... vaiTro) void
    +clear() void
  }
  class TaiKhoanManager {
    +isFirstRun() boolean
    +createFirstAdmin(String ten, String matKhau) void
    +login(String ten, String matKhau) TaiKhoan
    +logout() void
    +changePassword(String matKhauCu, String matKhauMoi) void
    +getAll() List~TaiKhoan~
    +getNguoiThueChuaCoTaiKhoan() List~NguoiThue~
    +insert(TaiKhoan tk, String matKhau) void
    +updateVaiTro(long id, String vaiTro, Long idNguoiThue) void
    +updateTrangThai(long id, String trangThai) void
    +resetPassword(long id, String matKhauTam) void
  }
  class HeThongManager {
    +getCauHinh() CauHinh
    +saveCauHinh(CauHinh ch) void
    +backup(Uri tepDich) void
    +restore(Uri tepNguon) void
    +getNhatKy() List~NhatKyHoatDong~
  }
  class NhaTroManager {
    +getAllDayTro() List~DayTro~
    +searchDayTro(String tuKhoa, String trangThai) List~DayTro~
    +saveDayTro(DayTro d) void
    +deleteDayTro(long id) void
    +searchPhong(String tuKhoa, String trangThai) List~Phong~
    +getPhong(long id) Phong
    +savePhong(Phong p) void
    +deletePhong(long id) void
    +updateBaoTri(long idPhong, boolean baoTri) void
    +searchNguoiThue(String tuKhoa) List~NguoiThue~
    +getNguoiThue(long id) NguoiThue
    +saveNguoiThue(NguoiThue n) void
    +deleteNguoiThue(long id) void
    +searchSuCo(Long idPhong, String trangThai) List~SuCo~
    +insertSuCo(SuCo s) void
    +updateTrangThaiSuCo(long id, String trangThai) void
  }
  class HopDongManager {
    +getAll() List~HopDong~
    +getByPhong(long idPhong) List~HopDong~
    +getNguoiDangO(long idPhong) List~NguoiThue~
    +getById(long id) HopDong
    +getSapHetHan() List~HopDong~
    +getThangCoTheDoiGia(long idHopDong) List~String~
    +insert(HopDong h, Long tienPhongDaSua) void
    +updateNgayKetThuc(long id, String ngay) void
    +updateSoXe(long id, int soXe) void
    +updateNguoiDaiDien(long id, long idNguoiThue) void
    +updateGiaThue(long id, long giaMoi, String thang) void
    +finish(long id, String lyDo) void
    +delete(long id) void
    -requireDoiThangDuoc(HopDong h, String thangMoi) void$
  }
  class HoaDonManager {
    +getBangGia() List~DichVu~
    +saveBangGia(List~DichVu~ ds) void
    +getCacKy() List~String~
    +getKyMacDinh() String
    +getChiSoTheoKy(String ky) List~ChiSoDienNuoc~
    +getNhacChot() NhacChot
    +insertChiSo(ChiSoDienNuoc c) void
    +updateChiSo(ChiSoDienNuoc c) boolean
    +updateChiSoBanDau(long idHopDong, int dien, int nuoc) boolean
    +getCacKyHoaDon() List~String~
    +getKyHoaDonMacDinh() String
    +getHoaDonTheoKy(String ky) List~HoaDon~
    +getTenNhaTro() String
    +previewTheoKy(long idHopDong, String ky) HoaDon
    +previewCuoi(long idHopDong, String ngayTra, int dien, int nuoc) HoaDon
    +insertTheoKy(long idHopDong, String ky, Long tienPhongDaSua) long
    +calcTienPhongNgayConLai(long idHopDong, String ngayTra) Long
    +insertCuoi(HoaDon banXemTruoc, String ngayTra, Long tienPhongNgayConLai) void
    +getAll() List~HoaDon~
    +getById(long id) HoaDon
    +delete(long id) void
    ~setTienPhongDaSua(HoaDon hd, Long tienPhong) void$
    ~getTenHoaDon(HoaDon hd) String$
    ~setHopDong(List~HoaDon~ ds, List~HopDong~ dsHopDong) void$
  }
  class ThuTienManager {
    +insert(ThanhToan t) void
    +delete(long id) void
    +getThanhToan(long idHoaDon) List~ThanhToan~
    +getHoaDonConNo() List~HoaDon~
    +getDoanhThuNam(int nam) long[]
  }
  class CongNguoiThueManager {
    +getNguoiThue() NguoiThue
    +getPhong() Phong
    +getHopDong() List~HopDong~
    +getHoaDon() List~HoaDon~
    +getChiTietHoaDon(long idHoaDon) HoaDon
    +getTongNo() long
    +getSuCo() List~SuCo~
    +insertSuCo(String moTa, String duongDanAnh) void
  }
  class HoaDonCalculator {
    +long GIA_DIEN_GOI_Y = 2091$
    +calcTienPhongTheoNgay(long giaThue, int soNgay, int soNgayTrongThang) long$
    +calcTienTheoChiSo(int cu, int moi, long donGia) long$
    +getGiaThue(HopDong h, String thang) long$
    +getSoNgayO(HopDong h, String thang) int$
    +isTinhTheoNgay(HopDong h, String thang) boolean$
    +calcTienPhong(HopDong h, String thang) long$
    +getThangTienPhong(HopDong h, HoaDon hd) String$
    +createNhanPhong(HopDong h, String ngayLap) HoaDon$
    +createTheoKy(HopDong h, ChiSoDienNuoc chiSo, List~DichVu~ bangGia, String ngayLap) HoaDon$
    +updateTheoChiSo(HoaDon hd, ChiSoDienNuoc chiSo) void$
    +getNgayLapSomNhat(String ky) String$
    +getTieuThu(int chiSoCu, int chiSoMoi) int$
    +getKyToiNgayChot(int ngayChot, String homNay) String$
    +calcTongTien(HoaDon hd) long$
    +calcKhoanGiam(long tienPhongNgayConLai, long conLai) long$
    +calcConLai(HoaDon hd) long$
    +calcCanHoan(HoaDon hd) long$
    +calcTongNo(List~HoaDon~ ds) long$
    +countPhong(List~HoaDon~ ds) int$
    +calcCanHoanConLai(List~HoaDon~ ds) long$
    +calcCocConLai(HopDong h, List~HoaDon~ ds) long$
    +getTrangThaiThu(HopDong h, HoaDon hd, String homNay) String$
    +getHanDong(HopDong h, HoaDon hd) String$
  }
  class HoaDonText {
    +getTieuDe(Context context, HoaDon hd) String$
    +getCau(Context context, int idCau, HoaDon hd) String$
    +getTenKhoan(String loaiKhoan) int$
    +getCachTinh(Context context, HoaDon hd, ChiTietHoaDon ct) String$
    +getGoiYTienPhong(Context context, HopDong h, String thang, long daGo) String$
    +getDaDongMotPhan(Context context, HoaDon hd) String$
    +buildShareText(Context context, HoaDon hd, String tenNhaTro) String$
  }
  class HoaDonImage {
    +draw(View khoi, int mauNen) Bitmap$
    +save(Context context, Bitmap anh) Uri$
  }
  class PasswordHasher {
    +createSalt() String$
    +hash(String matKhau, String salt) String$
    +verify(String matKhau, TaiKhoan tk) boolean$
  }
  class NhatKyLogger {
    +log(String hanhDong, String doiTuong) void
    +logAs(String ten, String vaiTro, String hanhDong, String doiTuong) void
  }
  class Constants {
    +int NGAY_HAN_DONG = 5$
  }
  TaiKhoanManager ..> SessionManager
  HeThongManager ..> SessionManager
  NhaTroManager ..> SessionManager
  HopDongManager ..> SessionManager
  HoaDonManager ..> SessionManager
  ThuTienManager ..> SessionManager
  CongNguoiThueManager ..> SessionManager
  TaiKhoanManager ..> PasswordHasher
  NhatKyLogger ..> SessionManager
  HopDongManager ..> HoaDonCalculator
  HoaDonManager ..> HoaDonCalculator
  ThuTienManager ..> HoaDonCalculator
  CongNguoiThueManager ..> HoaDonCalculator
  HoaDonCalculator ..> Constants
  class NhacChot {
    -String ky
    -int ngayChot
    -int soPhongChuaChot
  }
  HoaDonManager ..> NhacChot
  HopDongManager ..> HoaDonManager
  ThuTienManager ..> HoaDonManager
  HoaDonText ..> HoaDonCalculator
```

| Lớp phụ trợ | Hàm chính | Dùng để |
|---|---|---|
| InputValidator | `requireText()`, `requirePassword()`, `requirePositive()`, `requireNotNegative()`, `requireDateOrder()` | Kiểm nhập liệu KT1 đến KT5 (FR73). KT6 kiểm trong HoaDonManager, KT7 trong HopDongManager vì phải đọc CSDL |
| DateUtils | `today()`, `countDays()`, `getMonth()`, `getNextMonth()`, `getPreviousMonth()`, `getSoNgayTrongThang()` | Cả app lấy ngày hôm nay ở đúng hàm `today()`. Tính số ngày giữa hai ngày, tháng của một ngày, tháng kế tiếp, tháng liền trước, số ngày của một tháng. Không dùng class Android |
| FormatUtils | `formatMoney()`, `parseMoney()`, `parseNumber()`, `formatDate()`, `formatMonth()`, `toNgay()` | Hiện 2.692.372đ và 31/12/2026 (NFR08), đổi chữ đã gõ thành số tiền, ghép năm, tháng, ngày chọn trong lịch thành 2026-12-31 để lưu. `toNgay(Calendar)` cho ngày hôm nay, `DateUtils.today()` gọi hàm này. `parseNumber()` trả về -1 khi ô để trống, để phân biệt với số 0 |
| DateField | `getNgay()`, `setNgay()`, `setOnChange()`, `reopenCalendar()`, `closeCalendar()` | Ô ngày trên form: chạm vào thì mở lịch, không gõ tay. `setOnChange()` để tính lại tiền phòng tháng đầu khi đổi ngày. Dùng ở MH06, MH08, MH11 |
| BackgroundTask | `load()`, `run()` | Chạy việc đọc, ghi CSDL ở luồng nền rồi trả kết quả về luồng giao diện, để màn hình không đơ |
| InputException, StateException | `getIdThongBao()`, `getThamSo()`, `getTruong()` (chỉ InputException) | Kế thừa IllegalArgumentException và IllegalStateException, mang theo câu thông báo và các giá trị điền vào câu, ví dụ chỉ số cũ (FR35.3). InputException còn cho biết ô nào sai |
| FormErrors | `addField()`, `show()`, `clear()` | Đặt câu lỗi ngay dưới ô bị sai |
| UiText | `getVaiTro()`, `getTrangThai()`, `getCachThu()`, `getHinhThuc()`, `getLoi()`, `getCauLoi()` | Đổi mã trong CSDL và ngoại lệ thành câu tiếng Việt trong `strings.xml` |
| TextChangeWatcher | `afterTextChanged()` | Chạy một việc mỗi khi chữ trong ô đổi: tìm khi đang gõ, hiện lại số tiền dưới ô giá |

Các lớp trong bảng này không vẽ trên CD2c vì nhỏ và dùng ở nhiều nơi. `updateTrangThai()`, `resetPassword()` và `TaiKhoanActivity.onToggleClick()` viết ở MD13. Các hàm sự cố của NhaTroManager viết ở MD11. Mức giá tối đa ở KT5 là hằng số `GIA_TOI_DA` của NhaTroManager, HopDongManager dùng cùng mức này cho giá thuê, HoaDonManager dùng cho đơn giá dịch vụ.

Với HopDongManager, `insert()` lưu hợp đồng trả trước kèm luôn hóa đơn nhận phòng trong một transaction (FR49), nên dùng lại `setTienPhongDaSua()` và `getTenHoaDon()` của HoaDonManager. Tham số tiền phòng là số chủ trọ đã sửa, null thì lấy số app tính (FR47.1). `finish()` viết ở MD09. `getThangCoTheDoiGia()` đọc hóa đơn rồi trả về các tháng chọn được khi đổi giá (FR22.2). `requireDoiThangDuoc()` chặn dời tháng khi giá đang áp dụng chưa lên hóa đơn, trừ khi giá mới bằng giá trước (FR22.1).

Với HoaDonManager, code đã có phần bảng giá, chỉ số và hóa đơn theo kỳ. `previewCuoi()`, `calcTienPhongNgayConLai()` và `insertCuoi()` viết ở MD09. `updateChiSo()` và `updateChiSoBanDau()` trả về true khi có hóa đơn vừa được tính lại (FR38.3). `getHoaDonTheoKy()` trả về cả phòng chưa lập lẫn đã lập hóa đơn. `insertTheoKy()` không nhận bản xem trước mà tính lại từ CSDL, chỉ lấy tiền phòng đã sửa từ màn hình, rồi trả về mã hóa đơn. `getChiSoTheoKy()` trả về cả phòng chưa chốt lẫn đã chốt, kèm số cũ. HoaDonCalculator là lớp chỉ có hàm tĩnh, `calcKhoanGiam()`, `calcCanHoanConLai()` và `calcCocConLai()` viết ở MD09. `getTrangThaiThu()` nhận ngày hôm nay từ ngoài truyền vào để JUnit thử được nhiều ngày.

Với ThuTienManager, `insert()` đọc lại số còn lại ngay trong transaction nên không thu quá được, kể cả khi bấm hai lần (FR58). `getHoaDonConNo()` trả về hóa đơn đã qua hạn mà chưa thu đủ (FR63). Tổng nợ và số phòng nợ tính từ chính danh sách đó bằng `calcTongNo()` và `countPhong()` của HoaDonCalculator, nên chỉ đọc CSDL một lần. `setHopDong()` của HoaDonManager gắn hợp đồng vào từng hóa đơn, hai Manager dùng chung. `getDoanhThuNam()` viết ở MD10.

Hai lớp phục vụ chia sẻ hóa đơn (FR57). `HoaDonText` soạn chữ, thẻ trên màn hình và bản chia sẻ dạng chữ cùng lấy ở đây nên luôn khớp nhau. `HoaDonImage` vẽ khối hóa đơn thành ảnh ở luồng giao diện, lưu thành tệp PNG ở luồng nền, rồi trả về địa chỉ qua FileProvider của AndroidX (khai trong AndroidManifest) để ứng dụng khác được phép đọc đúng ảnh đó.

- **HoaDonCalculator** chứa toàn bộ QT3 đến QT8, số còn lại, trạng thái thu và hạn đóng. Lớp này chỉ nhận đối tượng và trả số, không dùng class Android và không đọc CSDL, nên chạy được bằng JUnit trên máy tính.
- **Lập hóa đơn cuối** gồm hai bước. `previewCuoi()` và `calcTienPhongNgayConLai()` cho chủ trọ xem và sửa số. `insertCuoi()` nhận bản đã sửa, ngày trả phòng và tiền phòng những ngày còn lại (NULL với hợp đồng trả sau hoặc khi trả phòng đúng ngày cuối tháng), rồi ghi tất cả trong một transaction: hóa đơn cuối và các dòng, chỉ số cuối, ngày trả phòng trên HopDong, tienPhongNgayConLai và khoanGiam trên hóa đơn chứa tiền phòng tháng đó.
- **SessionManager** giữ tài khoản đang đăng nhập và kiểm vai trò. Đặt chung vì muốn kiểm quyền thì phải biết ai đang đăng nhập. Lấy qua `getInstance()` để cả ứng dụng dùng đúng một phiên.
- **CongNguoiThueManager** là lối vào duy nhất cho dữ liệu của người thuê. Hàm nào cũng lọc theo phiên, nên khi vấn đáp chỉ cần mở một lớp để chỉ ra chỗ chặn quyền.

### 3.5 CD2d. Package `database`

Mỗi bảng một DAO. Hình ghi các hàm chính.

`PhongDao` không có hàm tìm theo chữ: `getAll()` đọc hết phòng rồi NhaTroManager lọc, vì `LIKE` của SQLite không đổi được chữ hoa có dấu. Bốn hàm `has...()` để kiểm điều kiện trước khi xóa dãy, xóa phòng (FR04.1, FR05.1).

`NguoiThueDao` cũng vậy: `getAll()` rồi lọc trong NhaTroManager. Các hàm `has...()` kiểm điều kiện xóa, ghi ngày rời và chuyển phòng (FR11.1, FR11.2), nên NhaTroManager không cần TaiKhoanDao. `getDangOChuaCoTaiKhoan()` chỉ đọc mã, họ tên và phòng, vì Admin không được xem số điện thoại và số giấy tờ. `getDangOByPhong()` để chọn người đại diện (KT7). `getConHieuLuc()` và `getByNguoiDaiDien()` của HopDongDao viết khi MD09 hoặc MD12 cần.

`ChiSoDienNuocDao` đọc cả chuỗi tháng để HoaDonManager ghép chỉ số cũ, `delete()` viết khi module sau cần. `HopDongDao.updateChiSoBanDau()` tách riêng để sửa hợp đồng bình thường không đụng tới hai chỉ số ban đầu. `HoaDonDao` tự gọi `ChiTietHoaDonDao` để đọc và ghi các dòng, nên Manager chỉ làm việc với HoaDonDao. `getByIdAndNguoiDaiDien()` viết ở MD12, `ThanhToanDao.sumByNgayTra()` viết ở MD10. `CauHinhDao` mới có `get()`, mới đọc tên nhà trọ và ngày chốt, phần còn lại viết ở MD13.

**Ảnh:** `uml/CD2d.png`. DatabaseHelper kế thừa SQLiteOpenHelper có sẵn của Android.

<!-- CD2d -->
```mermaid
classDiagram
  direction LR
  class TaiKhoanDao {
    +getAll() List~TaiKhoan~
    +getByTenDangNhap(String ten) TaiKhoan
    +getById(long id) TaiKhoan
    +countAdminHoatDong() int
    +insert(TaiKhoan tk) long
    +updateMatKhau(long id, String bam, String salt, boolean phaiDoi) void
    +updateVaiTro(long id, String vaiTro, Long idNguoiThue) void
    +updateTrangThai(long id, String trangThai) void
  }
  class HopDongDao {
    +getAll() List~HopDong~
    +getByPhong(long idPhong) List~HopDong~
    +getById(long id) HopDong
    +getConHieuLuc(long idPhong) HopDong
    +getByNguoiDaiDien(long idNguoiThue) List~HopDong~
    +insert(HopDong h) long
    +update(HopDong h) void
    +updateChiSoBanDau(long id, int chiSoDien, int chiSoNuoc) void
    +delete(long id) void
  }
  class HoaDonDao {
    +getAll() List~HoaDon~
    +getById(long id) HoaDon
    +getByHopDong(long idHopDong) List~HoaDon~
    +getByIdAndNguoiDaiDien(long id, long idNguoiThue) HoaDon
    +insert(HoaDon hd) long
    +update(HoaDon hd) void
    +delete(long id) void
  }
  class ChiTietHoaDonDao {
    +getAll() List~ChiTietHoaDon~
    +getByHoaDon(long idHoaDon) List~ChiTietHoaDon~
    +insert(ChiTietHoaDon ct) long
    +update(ChiTietHoaDon ct) void
  }
  class ThanhToanDao {
    +getByHoaDon(long idHoaDon) List~ThanhToan~
    +getById(long id) ThanhToan
    +sumByNgayTra(String tu, String den) long
    +insert(ThanhToan t) void
    +delete(long id) void
  }
  class ChiSoDienNuocDao {
    +getAll() List~ChiSoDienNuoc~
    +getByHopDong(long idHopDong) List~ChiSoDienNuoc~
    +insert(ChiSoDienNuoc c) long
    +update(ChiSoDienNuoc c) void
    +delete(long id) void
  }
  class DichVuDao {
    +getAll() List~DichVu~
    +update(DichVu d) void
  }
  class DayTroDao {
    +getAll() List~DayTro~
    +insert(DayTro d) long
    +update(DayTro d) void
    +delete(long id) void
  }
  class PhongDao {
    +getAll() List~Phong~
    +getById(long id) Phong
    +insert(Phong p) long
    +update(Phong p) void
    +updateBaoTri(long id, boolean baoTri) void
    +delete(long id) void
    +hasPhongInDay(long idDayTro) boolean
    +hasHopDong(long idPhong) boolean
    +hasNguoiThue(long idPhong) boolean
    +hasSuCo(long idPhong) boolean
  }
  class NguoiThueDao {
    +getAll() List~NguoiThue~
    +getById(long id) NguoiThue
    +getDangOByPhong(long idPhong) List~NguoiThue~
    +getDangOChuaCoTaiKhoan() List~NguoiThue~
    +insert(NguoiThue n) long
    +update(NguoiThue n) void
    +delete(long id) void
    +hasHopDong(long idNguoiThue) boolean
    +hasHopDongConHieuLuc(long idNguoiThue) boolean
    +hasTaiKhoan(long idNguoiThue) boolean
    +hasSuCo(long idNguoiThue) boolean
  }
  class SuCoDao {
    +getByTaiKhoan(long idTaiKhoan) List~SuCo~
    +search(Long idPhong, String trangThai) List~SuCo~
    +insert(SuCo s) long
    +updateTrangThai(long id, String trangThai) void
  }
  class NhatKyHoatDongDao {
    +getAll() List~NhatKyHoatDong~
    +insert(NhatKyHoatDong nk) long
  }
  class CauHinhDao {
    +get() CauHinh
    +save(CauHinh ch) void
  }
  class DatabaseHelper {
    +getInstance(Context c) DatabaseHelper$
    +onConfigure(SQLiteDatabase db) void
    +onCreate(SQLiteDatabase db) void
    +onUpgrade(SQLiteDatabase db, int cu, int moi) void
    +runInTransaction(Runnable viec) void
  }
  class SQLiteOpenHelper
  SQLiteOpenHelper <|-- DatabaseHelper
  TaiKhoanDao ..> DatabaseHelper
  HopDongDao ..> DatabaseHelper
  HoaDonDao ..> DatabaseHelper
  ChiTietHoaDonDao ..> DatabaseHelper
  ThanhToanDao ..> DatabaseHelper
  ChiSoDienNuocDao ..> DatabaseHelper
  DichVuDao ..> DatabaseHelper
  DayTroDao ..> DatabaseHelper
  PhongDao ..> DatabaseHelper
  NguoiThueDao ..> DatabaseHelper
  SuCoDao ..> DatabaseHelper
  NhatKyHoatDongDao ..> DatabaseHelper
  CauHinhDao ..> DatabaseHelper
```

| Lớp gọi | DAO được dùng |
|---|---|
| TaiKhoanManager | TaiKhoanDao, NguoiThueDao |
| HeThongManager | CauHinhDao, NhatKyHoatDongDao |
| NhaTroManager | DayTroDao, PhongDao, NguoiThueDao, SuCoDao |
| HopDongManager | HopDongDao, HoaDonDao, NguoiThueDao, PhongDao |
| HoaDonManager | HoaDonDao, ChiSoDienNuocDao, DichVuDao, HopDongDao, CauHinhDao |
| ThuTienManager | ThanhToanDao, HoaDonDao, HopDongDao |
| CongNguoiThueManager | NguoiThueDao, PhongDao, HopDongDao, HoaDonDao, SuCoDao |
| NhatKyLogger | NhatKyHoatDongDao |
| HoaDonDao | ChiTietHoaDonDao |

- Manager gọi thẳng `DatabaseHelper` ở hai chỗ: `runInTransaction()` khi một thao tác ghi nhiều bảng (ví dụ lập hóa đơn ghi HoaDon, ChiTietHoaDon và nhật ký, lỗi giữa chừng thì hủy hết), và khi sao lưu, khôi phục cả tệp CSDL.
- **Xóa hợp đồng nhập sai (FR30)** trong một transaction: `HopDongManager.delete()` kiểm điều kiện FR30.1, xóa hóa đơn nhận phòng qua `HoaDonDao` (các dòng mất theo), rồi xóa hợp đồng; các dòng ChiSoDienNuoc của hợp đồng tự mất theo khóa ngoại. HoaDon và ThanhToan không đặt xóa theo, nên hợp đồng còn hóa đơn hoặc hóa đơn còn thanh toán thì CSDL tự chặn, kể cả khi code quên kiểm.
- `onConfigure()` bật kiểm tra khóa ngoại, vì SQLite mặc định tắt.

### 3.6 Bảng màn hình và lớp

| Màn hình | Activity | Adapter | Lớp xử lý |
|---|---|---|---|
| MH01 Đăng nhập, tạo Admin lần đầu | LoginActivity | Không | TaiKhoanManager |
| MH02 Trang chính chủ trọ, báo cáo | ChuTroMainActivity | Không | NhaTroManager, ThuTienManager, HopDongManager, HoaDonManager |
| MH03 Dãy và phòng | PhongListActivity | DayTroAdapter, PhongAdapter | NhaTroManager |
| MH04 Chi tiết phòng | PhongDetailActivity | HopDongAdapter | NhaTroManager, HopDongManager |
| MH05 Danh sách người thuê | NguoiThueListActivity | NguoiThueAdapter | NhaTroManager |
| MH06 Hồ sơ người thuê | NguoiThueDetailActivity | Không | NhaTroManager |
| MH07 Danh sách hợp đồng | HopDongListActivity | HopDongAdapter | HopDongManager |
| MH08 Chi tiết hợp đồng | HopDongDetailActivity | Không | HopDongManager, NhaTroManager, HoaDonManager, CongNguoiThueManager |
| MH09 Chốt điện nước | ChiSoDienNuocActivity | ChiSoDienNuocAdapter | HoaDonManager |
| MH10 Danh sách hóa đơn | HoaDonListActivity | HoaDonAdapter, CongNoAdapter | HoaDonManager, ThuTienManager, CongNguoiThueManager |
| MH11 Chi tiết hóa đơn, thu tiền | HoaDonDetailActivity | ChiTietHoaDonAdapter, ThanhToanAdapter | HoaDonManager, ThuTienManager, CongNguoiThueManager |
| MH12 Sự cố | SuCoActivity | SuCoAdapter | NhaTroManager, CongNguoiThueManager |
| MH13 Trang chính người thuê | NguoiThueMainActivity | Không | CongNguoiThueManager |
| MH14 Trang chính Admin, nhật ký | AdminMainActivity | NhatKyHoatDongAdapter | HeThongManager |
| MH15 Tài khoản | TaiKhoanActivity | TaiKhoanAdapter | TaiKhoanManager |
| MH16 Cấu hình và sao lưu | CauHinhActivity | Không | HeThongManager |

Hộp thoại không tính là màn hình: `ChangePasswordDialog` (đổi mật khẩu, dùng ở MH01, MH02, MH13, MH14), `TaiKhoanDialog` (tạo tài khoản, sửa vai trò, MH15), `DayTroDialog` (thêm, sửa dãy, MH03), `ConfirmDeleteDialog` (hỏi lại trước khi xóa, MH03, MH04, MH06, MH08, MH11), `HopDongDialog` (gia hạn, đổi giá, đổi người đại diện, đổi số xe, MH08), `ChiSoDienNuocDialog` (chốt và sửa chỉ số, MH09) `ThuTienDialog` (ghi một lần thu, MH11) và `DichVuDialog` (bảng giá, MH02, MH10). Các hộp thoại nhỏ khác như nhập ngày trả phòng dựng ngay trong Activity.

Mỗi màn hình là một `Activity`, không dùng `Fragment`, để luồng chuyển trang dễ giải thích. Khi chia sẻ hóa đơn dạng ảnh, `HoaDonDetailActivity` lấy một thẻ dựng riêng từ `TheHoaDon.createKhoiAnh()`, luôn nền sáng và không có nhãn nợ, đưa cho `HoaDonImage` vẽ, dạng chữ lấy từ `HoaDonText.buildShareText()`.

## 4. ERD và từ điển dữ liệu

### 4.1 ERD

**Ảnh:** `uml/ERD.png`. PK là khóa chính, FK là khóa ngoại, UK là không trùng. Hai cột cùng ghi UK trong ChiSoDienNuoc, HoaDon, ChiTietHoaDon là không trùng theo cặp.

<!-- ERD -->
```mermaid
erDiagram
  DayTro ||--o{ Phong : "gồm"
  Phong ||--o{ NguoiThue : "nơi ở"
  Phong ||--o{ HopDong : "được thuê qua"
  NguoiThue ||--o{ HopDong : "đại diện"
  NguoiThue |o--o| TaiKhoan : "đăng nhập bằng"
  HopDong ||--o{ ChiSoDienNuoc : "chốt theo kỳ"
  HopDong ||--o{ HoaDon : "phát sinh"
  HoaDon ||--|{ ChiTietHoaDon : "gồm dòng"
  HoaDon ||--o{ ThanhToan : "được trả bằng"
  Phong ||--o{ SuCo : "xảy ra ở"
  TaiKhoan ||--o{ SuCo : "gửi"
  TaiKhoan {
    INTEGER id PK
    TEXT tenDangNhap UK
    TEXT matKhauBam
    TEXT salt
    INTEGER phaiDoiMatKhau
    TEXT vaiTro
    TEXT trangThai
    INTEGER idNguoiThue FK, UK
  }
  DayTro {
    INTEGER id PK
    TEXT tenDay UK
  }
  Phong {
    INTEGER id PK
    INTEGER idDayTro FK
    TEXT maPhong UK
    INTEGER giaNiemYet
    INTEGER baoTri
  }
  NguoiThue {
    INTEGER id PK
    INTEGER idPhong FK
    TEXT hoTen
    TEXT soDienThoai
    TEXT soGiayTo
    TEXT ngayVao
    TEXT ngayRoi
  }
  HopDong {
    INTEGER id PK
    INTEGER idPhong FK
    INTEGER idNguoiDaiDien FK
    TEXT ngayBatDau
    TEXT ngayKetThuc
    TEXT cachThu
    INTEGER tienCoc
    INTEGER soXe
    INTEGER chiSoDienBanDau
    INTEGER chiSoNuocBanDau
    INTEGER giaTruoc
    INTEGER giaMoi
    TEXT thangApDung
    TEXT ngayTraPhong
    TEXT lyDoKetThuc
  }
  DichVu {
    INTEGER id PK
    TEXT loaiDichVu UK
    INTEGER donGia
  }
  ChiSoDienNuoc {
    INTEGER id PK
    INTEGER idHopDong FK, UK
    TEXT ky UK
    INTEGER chiSoDienMoi
    INTEGER chiSoNuocMoi
  }
  HoaDon {
    INTEGER id PK
    INTEGER idHopDong FK, UK
    TEXT loaiHoaDon
    TEXT ky UK
    TEXT ngayLap
    INTEGER giaThueDaDung
    INTEGER tienPhongNgayConLai
    INTEGER khoanGiam
  }
  ChiTietHoaDon {
    INTEGER id PK
    INTEGER idHoaDon FK, UK
    TEXT loaiKhoan UK
    INTEGER chiSoCu
    INTEGER chiSoMoi
    INTEGER soLuong
    INTEGER donGia
    INTEGER thanhTien
  }
  ThanhToan {
    INTEGER id PK
    INTEGER idHoaDon FK
    INTEGER soTien
    TEXT ngayTra
    TEXT hinhThuc
  }
  SuCo {
    INTEGER id PK
    INTEGER idPhong FK
    INTEGER idTaiKhoanGui FK
    TEXT moTa
    TEXT ngayBao
    TEXT duongDanAnh
    TEXT trangThai
  }
  NhatKyHoatDong {
    INTEGER id PK
    TEXT tenDangNhap
    TEXT vaiTro
    TEXT hanhDong
    TEXT doiTuong
    TEXT thoiDiem
  }
  CauHinh {
    INTEGER id PK
    TEXT tenNhaTro
    TEXT diaChi
    TEXT soDienThoai
    INTEGER ngayChotMacDinh
  }
```

### 4.2 Lý do thiết kế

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

**TaiKhoan**: tài khoản đăng nhập

| Cột | Kiểu | Ràng buộc | FR dùng |
|---|---|---|---|
| id | INTEGER | PK, tự tăng | FR01, FR102 |
| tenDangNhap | TEXT | NOT NULL, UNIQUE (KT2) | FR02, FR102 |
| matKhauBam | TEXT | NOT NULL, chuỗi băm SHA-256 | FR02, FR101 |
| salt | TEXT | NOT NULL, ngẫu nhiên cho từng tài khoản | FR02, FR101 |
| phaiDoiMatKhau | INTEGER | NOT NULL, 0 hoặc 1, mặc định 0 | FR101, FR104 |
| vaiTro | TEXT | NOT NULL, ADMIN / CHU_TRO / NGUOI_THUE | FR02, FR100, FR102 |
| trangThai | TEXT | NOT NULL, HOAT_DONG / KHOA | FR02, FR103 |
| idNguoiThue | INTEGER | FK NguoiThue, UNIQUE, NULL được; có giá trị khi và chỉ khi vai trò là NGUOI_THUE | FR100, FR102 |

**DayTro**: dãy trọ

| Cột | Kiểu | Ràng buộc | FR dùng |
|---|---|---|---|
| id | INTEGER | PK, tự tăng | FR04 |
| tenDay | TEXT | NOT NULL, UNIQUE (KT2) | FR04, FR08 |

**Phong**: phòng

| Cột | Kiểu | Ràng buộc | FR dùng |
|---|---|---|---|
| id | INTEGER | PK, tự tăng | FR05 |
| idDayTro | INTEGER | FK DayTro, NOT NULL | FR04, FR05 |
| maPhong | TEXT | NOT NULL, UNIQUE (KT2) | FR05, FR08 |
| giaNiemYet | INTEGER | NOT NULL, lớn hơn 0, đồng | FR05, FR16 |
| baoTri | INTEGER | NOT NULL, 0 hoặc 1, mặc định 0; chỉ chủ trọ chỉnh | FR09 |

**NguoiThue**: người thuê, cả đang ở và đã rời

| Cột | Kiểu | Ràng buộc | FR dùng |
|---|---|---|---|
| id | INTEGER | PK, tự tăng | FR11 |
| idPhong | INTEGER | FK Phong, NOT NULL | FR11, FR109 |
| hoTen | TEXT | NOT NULL | FR11, FR13 |
| soDienThoai | TEXT | NOT NULL | FR11, FR13 |
| soGiayTo | TEXT | NOT NULL | FR11 |
| ngayVao | TEXT | NOT NULL, yyyy-MM-dd | FR11, FR109 |
| ngayRoi | TEXT | NULL là đang ở; không trước ngayVao | FR11, FR13, FR27 |

**HopDong**: hợp đồng thuê

| Cột | Kiểu | Ràng buộc | FR dùng |
|---|---|---|---|
| id | INTEGER | PK, tự tăng | FR16 |
| idPhong | INTEGER | FK Phong, NOT NULL; mỗi phòng tối đa một dòng có lyDoKetThuc NULL | FR09, FR16 |
| idNguoiDaiDien | INTEGER | FK NguoiThue, NOT NULL | FR16, FR21, FR109 |
| ngayBatDau | TEXT | NOT NULL, yyyy-MM-dd | FR16, FR49 |
| ngayKetThuc | TEXT | NOT NULL, sau ngayBatDau; ngày hết hạn ghi trên hợp đồng | FR19, FR21 |
| cachThu | TEXT | NOT NULL, TRA_TRUOC / TRA_SAU, không sửa sau khi lưu | FR16, FR45 |
| tienCoc | INTEGER | NOT NULL, từ 0, đồng | FR16, FR64 |
| soXe | INTEGER | NOT NULL, từ 0 | FR16, FR21, FR40 |
| chiSoDienBanDau | INTEGER | NOT NULL, từ 0, kWh | FR16, FR35, FR38 |
| chiSoNuocBanDau | INTEGER | NOT NULL, từ 0, m³ | FR16, FR35, FR38 |
| giaTruoc | INTEGER | NULL khi chưa đổi giá lần nào | FR22, FR45, FR94 |
| giaMoi | INTEGER | NOT NULL, lớn hơn 0; lúc ký là giá thuê ban đầu | FR16, FR22, FR45 |
| thangApDung | TEXT | yyyy-MM, tháng giaMoi bắt đầu áp dụng; NULL cùng lúc với giaTruoc | FR22, FR45 |
| ngayTraPhong | TEXT | NULL tới khi lập hóa đơn cuối; không trước ngayBatDau | FR50, FR51, FR94 |
| lyDoKetThuc | TEXT | KHACH_TRA_PHONG / DOI_CACH_THU; NULL là hợp đồng còn hiệu lực | FR09, FR27 |

**DichVu**: bảng giá 5 dịch vụ

| Cột | Kiểu | Ràng buộc | FR dùng |
|---|---|---|---|
| id | INTEGER | PK, tự tăng | FR32 |
| loaiDichVu | TEXT | NOT NULL, UNIQUE, DIEN / NUOC / INTERNET / RAC / GUI_XE | FR32, FR40 |
| donGia | INTEGER | NULL là chưa lưu lần nào; từ 0, đồng | FR32, FR40 |

**ChiSoDienNuoc**: chỉ số chốt theo hợp đồng và kỳ

| Cột | Kiểu | Ràng buộc | FR dùng |
|---|---|---|---|
| id | INTEGER | PK, tự tăng | FR35 |
| idHopDong | INTEGER | FK HopDong, NOT NULL, xóa theo hợp đồng (ON DELETE CASCADE); UNIQUE cùng với ky | FR30, FR35 |
| ky | TEXT | NOT NULL, yyyy-MM; UNIQUE cùng với idHopDong | FR35 |
| chiSoDienMoi | INTEGER | NOT NULL, từ 0, kWh | FR35, FR38, FR50 |
| chiSoNuocMoi | INTEGER | NOT NULL, từ 0, m³ | FR35, FR38, FR50 |

**HoaDon**: hóa đơn

| Cột | Kiểu | Ràng buộc | FR dùng |
|---|---|---|---|
| id | INTEGER | PK, tự tăng | FR40 |
| idHopDong | INTEGER | FK HopDong, NOT NULL, không xóa theo; hóa đơn nhận phòng do code xóa trước khi xóa hợp đồng (FR30); UNIQUE cùng với ky | FR30, FR40, FR49, FR50 |
| loaiHoaDon | TEXT | NOT NULL, NHAN_PHONG / THEO_KY / CUOI; mỗi hợp đồng tối đa một NHAN_PHONG | FR40, FR49, FR50 |
| ky | TEXT | yyyy-MM; NULL khi và chỉ khi loại là NHAN_PHONG | FR40, FR45 |
| ngayLap | TEXT | NOT NULL, yyyy-MM-dd; ứng dụng tự ghi ngày lưu, không đổi khi tính lại | FR38, FR40, FR57, FR110 |
| giaThueDaDung | INTEGER | Giá thuê tháng đã dùng để tính; NULL khi hóa đơn không có dòng tiền phòng | FR45, FR94 |
| tienPhongNgayConLai | INTEGER | NULL khi không phát sinh; từ 0 đến tiền phòng trên hóa đơn này | FR51, FR66 |
| khoanGiam | INTEGER | NOT NULL, từ 0, mặc định 0 | FR51, FR58, FR111 |

**ChiTietHoaDon**: các dòng của hóa đơn

| Cột | Kiểu | Ràng buộc | FR dùng |
|---|---|---|---|
| id | INTEGER | PK, tự tăng | FR40 |
| idHoaDon | INTEGER | FK HoaDon, NOT NULL, xóa theo hóa đơn (ON DELETE CASCADE); UNIQUE cùng với loaiKhoan | FR40, FR94 |
| loaiKhoan | TEXT | NOT NULL, TIEN_PHONG / DIEN / NUOC / INTERNET / RAC / GUI_XE | FR40 |
| chiSoCu | INTEGER | Chỉ có ở dòng DIEN, NUOC | FR40, FR110 |
| chiSoMoi | INTEGER | Chỉ có ở dòng DIEN, NUOC; không nhỏ hơn chiSoCu | FR40, FR110 |
| soLuong | INTEGER | Số xe ở dòng GUI_XE, 1 ở dòng INTERNET, RAC; NULL ở dòng khác | FR40 |
| donGia | INTEGER | Đơn giá lúc lập; NULL ở dòng TIEN_PHONG | FR32, FR40 |
| thanhTien | INTEGER | NOT NULL, từ 0, đồng | FR40, FR47, FR58 |

**ThanhToan**: từng lần thanh toán

| Cột | Kiểu | Ràng buộc | FR dùng |
|---|---|---|---|
| id | INTEGER | PK, tự tăng | FR58 |
| idHoaDon | INTEGER | FK HoaDon, NOT NULL, không xóa theo | FR58 |
| soTien | INTEGER | NOT NULL, lớn hơn 0, đồng | FR58, FR67 |
| ngayTra | TEXT | NOT NULL, yyyy-MM-dd | FR58, FR67 |
| hinhThuc | TEXT | NOT NULL, TIEN_MAT / CHUYEN_KHOAN / TRU_COC / CAN_TRU | FR58, FR64, FR65, FR67 |

**SuCo**: sự cố, báo hỏng

| Cột | Kiểu | Ràng buộc | FR dùng |
|---|---|---|---|
| id | INTEGER | PK, tự tăng | FR70 |
| idPhong | INTEGER | FK Phong, NOT NULL | FR70, FR112 |
| idTaiKhoanGui | INTEGER | FK TaiKhoan, NOT NULL | FR70, FR112 |
| moTa | TEXT | NOT NULL | FR70, FR112 |
| ngayBao | TEXT | NOT NULL, yyyy-MM-dd | FR70, FR112 |
| duongDanAnh | TEXT | NULL được | FR70, FR112 |
| trangThai | TEXT | NOT NULL, MOI_GHI_NHAN / DANG_XU_LY / DA_XU_LY | FR70, FR71, FR112 |

**NhatKyHoatDong**: nhật ký hoạt động

| Cột | Kiểu | Ràng buộc | FR dùng |
|---|---|---|---|
| id | INTEGER | PK, tự tăng | FR108 |
| tenDangNhap | TEXT | NOT NULL, chép dạng chữ, không phải FK | FR108 |
| vaiTro | TEXT | NOT NULL, chép dạng chữ | FR108 |
| hanhDong | TEXT | NOT NULL | FR108 |
| doiTuong | TEXT | NOT NULL, ví dụ "Hợp đồng B01", không ghi số tiền | FR108 |
| thoiDiem | TEXT | NOT NULL, yyyy-MM-dd HH:mm:ss | FR108 |

**CauHinh**: cấu hình chung

| Cột | Kiểu | Ràng buộc | FR dùng |
|---|---|---|---|
| id | INTEGER | PK, luôn bằng 1 | FR105 |
| tenNhaTro | TEXT | NOT NULL | FR57, FR105 |
| diaChi | TEXT | NOT NULL | FR105 |
| soDienThoai | TEXT | NOT NULL | FR105 |
| ngayChotMacDinh | INTEGER | NOT NULL, từ 1 đến 28 | FR105 |

## 5. Thứ tự module

Thứ tự code: phân quyền, các module chủ trọ, người thuê, rồi Admin. Chưa xếp theo tuần. Module nào cũng dùng thêm TaiKhoan và NhatKyHoatDong từ MD01 nên không ghi lại.

| Thứ tự và module | UC | Class chính | Bảng dùng | Cần có trước |
|---|---|---|---|---|
| 1. MD01 Đăng nhập, phân quyền | UC01, UC02, UC03, UC04 | BaseActivity, BaseMainActivity, LoginActivity, TaiKhoanActivity, TaiKhoanDialog, ChangePasswordDialog, TaiKhoanManager, SessionManager, PasswordHasher, NhatKyLogger | TaiKhoan, NhatKyHoatDong | Không |
| 2. MD02 Dãy, phòng | UC11 | PhongListActivity, PhongDetailActivity, DayTroDialog, ConfirmDeleteDialog, NhaTroManager | DayTro, Phong | MD01 |
| 3. MD03 Người thuê | UC12 | NguoiThueListActivity, NguoiThueDetailActivity, NhaTroManager | NguoiThue | MD02 |
| 4. MD04 Hợp đồng | UC14, UC15, UC16, UC17 | HopDongListActivity, HopDongDetailActivity, HopDongForm, HopDongDialog, HopDongManager | HopDong | MD02, MD03 |
| 5. MD05 Bảng giá | UC20 | DichVuDialog, HoaDonManager | DichVu | MD01 |
| 6. MD06 Chốt điện nước | UC21, UC22 | ChiSoDienNuocActivity, ChiSoDienNuocDialog, HoaDonManager, NhacChot | ChiSoDienNuoc | MD04 |
| 7. MD07 Hóa đơn | UC23, UC24, UC25 | HoaDonListActivity, HoaDonDetailActivity, TheHoaDon, HoaDonManager, HoaDonCalculator, HoaDonText, HoaDonImage | HoaDon, ChiTietHoaDon | MD04, MD05, MD06 |
| 8. MD08 Thu tiền | UC26, UC29, UC30 | HoaDonListActivity, HoaDonDetailActivity, ThuTienDialog, CongNoAdapter, ThuTienManager | ThanhToan | MD07 |
| 9. MD09 Trả phòng | UC18, UC19, UC27, UC28 | HopDongDetailActivity, HoaDonManager, HopDongManager, ThuTienManager | HopDong, HoaDon, ThanhToan, NguoiThue | MD07, MD08 |
| 10. MD10 Báo cáo | UC31 | ChuTroMainActivity, DayPhongView, NhaTroManager, ThuTienManager | ThanhToan, HoaDon, Phong | MD02, MD04, MD08 |
| 11. MD11 Sự cố | UC13 | SuCoActivity, NhaTroManager | SuCo | MD02 |
| 12. MD12 Người thuê sử dụng | UC32, UC33, UC34, UC35 | NguoiThueMainActivity, CongNguoiThueManager | NguoiThue, HopDong, HoaDon, ThanhToan, SuCo | MD01, MD03, MD04, MD07, MD08, MD11 |
| 13. MD13 Admin | UC05, UC06, UC07, UC08, UC09, UC10 | AdminMainActivity, TaiKhoanActivity, CauHinhActivity, TaiKhoanManager, HeThongManager | TaiKhoan, CauHinh, NhatKyHoatDong | MD01 |

Phần phải chờ module sau mới thử đủ:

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

## 6. Kết quả kiểm

Từng ảnh dựng từ đúng khối code trong file này trên máy cloud, đã mở ra xem: chữ đọc được, không bị cắt, không tràn khung.

| Sơ đồ | Render | Ảnh | Công cụ |
|---|---|---|---|
| UC-tong-quat | Render được | `uml/UC-tong-quat.png` | PlantUML 1.2025.4 |
| UC-admin | Render được | `uml/UC-admin.png` | PlantUML 1.2025.4 |
| UC-chu-tro-1 | Render được | `uml/UC-chu-tro-1.png` | PlantUML 1.2025.4 |
| UC-chu-tro-2 | Render được | `uml/UC-chu-tro-2.png` | PlantUML 1.2025.4 |
| UC-chu-tro-3 | Render được | `uml/UC-chu-tro-3.png` | PlantUML 1.2025.4 |
| UC-chu-tro-4 | Render được | `uml/UC-chu-tro-4.png` | PlantUML 1.2025.4 |
| UC-nguoi-thue | Render được | `uml/UC-nguoi-thue.png` | PlantUML 1.2025.4 |
| SQ1 | Render được | `uml/SQ1.png` | Mermaid 12.4.1 |
| SQ2 | Render được | `uml/SQ2.png` | Mermaid 12.4.1 |
| SQ3 | Render được | `uml/SQ3.png` | Mermaid 12.4.1 |
| SQ4 | Render được | `uml/SQ4.png` | Mermaid 12.4.1 |
| CD1 | Render được | `uml/CD1.png` | Mermaid 12.4.1 |
| CD2a | Render được | `uml/CD2a.png` | Mermaid 12.4.1 |
| CD2b | Render được | `uml/CD2b.png` | Mermaid 12.4.1 |
| CD2c | Render được | `uml/CD2c.png` | Mermaid 12.4.1 |
| CD2d | Render được | `uml/CD2d.png` | Mermaid 12.4.1 |
| ERD | Render được | `uml/ERD.png` | Mermaid 12.4.1 |

Kết quả script đối chiếu với SRS lần 4:

| Mục kiểm | Kết quả | Chi tiết |
|---|---|---|
| FR của SRS mục 3 có trong bảng đối chiếu | Đạt | 48/48, không FR lạ |
| Không có mã "làm thêm" của SRS mục 14 | Đạt | dò 20 mã, có 0 |
| UC trong bảng và trên sơ đồ khớp hai chiều | Đạt | 35 UC |
| Mỗi sơ đồ use case tối đa 12 use case | Đạt | nhiều nhất 12 |
| ERD đúng 13 bảng | Đạt | 13 |
| Cột ERD trùng thuộc tính CD1 | Đạt | 84 cột |
| Thuộc tính tính ra chỉ có ở CD1, không có trong ERD | Đạt | 17 thuộc tính |
| Từ điển dữ liệu trùng ERD | Đạt | 13 bảng |
| Mỗi khóa ngoại có một quan hệ trên ERD và CD1 | Đạt | 11 khóa ngoại, 11 và 11 quan hệ |
| Lớp và hàm trong SQ1 đến SQ4 có trong class diagram | Đạt | 59 lời gọi |
| Đủ 16 màn hình, Activity có trong CD2a hoặc CD2b | Đạt | 16/16 |
| Đủ 13 module, không module nào đứng trước module nó cần, khớp SRS mục 11 | Đạt | 13/13 |
| Mỗi UC thuộc đúng một module | Đạt | 35 UC |
| Lớp ở bảng module có trong class diagram | Đạt | 13 dòng |
| Mọi bảng Markdown tối đa 5 cột | Đạt | đạt ở mọi bảng |
| Code sơ đồ không có ký tự ẩn | Đạt | dò mọi khối |

## 7. Chỗ SRS chưa đủ và điều đang phỏng đoán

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
