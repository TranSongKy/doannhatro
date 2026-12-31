# Ứng dụng Android quản lý nhà trọ

Ứng dụng giúp chủ trọ quản lý phòng, người thuê, hợp đồng, điện nước, hóa đơn và công nợ trên điện thoại, thay cho sổ tay và Excel. Ứng dụng chạy offline, dành cho một người dùng là chủ trọ.

> "Nhà trọ Minh Khang" dùng trong tài liệu là **cơ sở giả định** do nhóm xây dựng, không phải cơ sở có thật.

Đồ án dùng chung cho hai môn tại Trường Đại học Thủ Dầu Một, học kỳ 2 năm học 2026–2027:

- Công nghệ phần mềm (LING031, thực hành LING267)
- Phát triển ứng dụng di động (LING189, thực hành LING301)

**Trạng thái:** đang phân tích yêu cầu, chưa có mã nguồn ứng dụng.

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

Sẽ bổ sung khi tạo project Android Studio.

## Cấu trúc thư mục

Phần `app/` là cấu trúc dự kiến, sẽ có khi bắt đầu cài đặt.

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
| Thành viên 2 | Giao diện, module phòng, người thuê, hợp đồng; khảo sát Google Form |
| Thành viên 3 | UML, báo cáo, slide, kiểm thử dùng thử; module báo hỏng hoặc thống kê |

Bảng đóng góp cuối kỳ được lập theo phần việc thực tế của từng người.

## Quy ước Git

- Nhánh: `main` (luôn chạy được) ← `develop` ← `feature/<module>-<người>`.
- Commit theo Conventional Commits: `feat:`, `fix:`, `docs:`, `refactor:`, `test:`, `chore:`. Mỗi commit một thay đổi có nghĩa.
- Chỉ merge vào `main` những gì đã được review và chạy được.
- Không commit keystore, mật khẩu, `local.properties` hoặc file CSDL có dữ liệu thật.

## Giấy phép

MIT, xem [LICENSE](LICENSE).
