# Ứng dụng Android quản lý nhà trọ

Ứng dụng giúp chủ trọ quản lý phòng, người thuê, hợp đồng, điện nước, hóa đơn và công nợ trên điện thoại, thay cho sổ tay và Excel. Ứng dụng chạy offline trên một máy, có 3 vai trò: Admin, Chủ trọ, Người thuê.

> "Nhà trọ Minh Khang" dùng trong tài liệu là **cơ sở giả định** do nhóm xây dựng, không phải cơ sở có thật.

Đồ án dùng chung cho hai môn tại Trường Đại học Thủ Dầu Một, học kỳ 2 năm học 2026–2027:

- Công nghệ phần mềm (LING031, thực hành LING267)
- Phát triển ứng dụng di động (LING189, thực hành LING301)

**Trạng thái:** đang cài đặt. Đã có đăng nhập và phân quyền, dãy và phòng, người thuê, hợp đồng, bảng giá dịch vụ, chốt điện nước. Chưa có hóa đơn, thu tiền, báo cáo, sự cố.

## Chức năng lõi

1. Đăng nhập chủ trọ
2. Quản lý dãy, phòng
3. Quản lý người thuê
4. Quản lý hợp đồng, cảnh báo sắp hết hạn
5. Bảng giá dịch vụ
6. Chốt chỉ số điện nước hằng tháng
7. Lập và chia sẻ hóa đơn
8. Thu tiền, theo dõi nợ
9. Báo cáo doanh thu, phòng trống, tổng nợ
10. Ghi nhận sự cố

## Công nghệ

| Thành phần | Lựa chọn |
|---|---|
| Ngôn ngữ | Java |
| IDE | Android Studio |
| Giao diện | XML layout, Activity/Fragment, Material Design |
| Cơ sở dữ liệu | SQLite qua `SQLiteOpenHelper` |

## Cách build

1. Clone repo, mở thư mục bằng Android Studio và chờ Gradle sync xong. Cần Android SDK 37; Gradle dùng JDK 25, tự tải nếu máy chưa có.
2. Chọn máy ảo hoặc điện thoại Android 7.0 trở lên rồi bấm Run.

Chạy bằng dòng lệnh trên Windows (máy khác thay `gradlew.bat` bằng `./gradlew`):

```
gradlew.bat assembleDebug
gradlew.bat testDebugUnitTest
```

## Cấu trúc thư mục

```
doannhatro/
├── docs/                  Tài liệu phân tích, thiết kế và nhật ký dự án
└── app/src/main/
    ├── java/<package>/
    │   ├── activities/    Màn hình
    │   ├── adapters/      Adapter cho RecyclerView
    │   ├── models/        Lớp dữ liệu
    │   ├── database/      DatabaseHelper và DAO của từng bảng
    │   └── utils/         Hàm dùng chung
    └── res/               Layout XML, màu, chuỗi, ảnh
```

## Phân công dự kiến

| Thành viên | Phần việc |
|---|---|
| Kỳ (trưởng nhóm) | CSDL SQLite, module hóa đơn và tính tiền, ghép code |
| Thành viên 2 | Giao diện, module phòng, người thuê, hợp đồng |
| Thành viên 3 | UML, báo cáo, slide, kiểm thử dùng thử; module báo hỏng hoặc thống kê |

Bảng đóng góp cuối kỳ được lập theo phần việc thực tế của từng người.

## Quy ước Git

- Nhánh: `main` (luôn chạy được) ← `develop` ← `feature/<module>-<người>`.
- Commit theo Conventional Commits: `feat:`, `fix:`, `docs:`, `refactor:`, `test:`, `chore:`. Mỗi commit một thay đổi có nghĩa.
- Chỉ merge vào `main` những gì đã được review và chạy được.
- Không commit keystore, mật khẩu, `local.properties` hoặc file CSDL có dữ liệu thật.

## Giấy phép

MIT, xem [LICENSE](LICENSE).
