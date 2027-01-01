---
name: Dãy phòng
description: Hệ thống giao diện của app Quản lý nhà trọ, hướng C do Kỳ chọn ngày 01/01/2027
colors:
  primary: "#2B6638"
  on-primary: "#FFFFFF"
  primary-container: "#D5E8C8"
  on-primary-container: "#12371C"
  tertiary-container: "#FFE9BD"
  error: "#A3211A"
  surface: "#F4F7EF"
  on-surface: "#1B2419"
  on-surface-variant: "#4C5948"
  outline: "#72806C"
  card: "#FFFFFF"
typography:
  headline-medium: {fontFamily: Be Vietnam Pro, fontSize: 28sp, fontWeight: 700, lineHeight: 38sp}
  headline-small: {fontFamily: Be Vietnam Pro, fontSize: 24sp, fontWeight: 700, lineHeight: 34sp}
  title-large: {fontFamily: Be Vietnam Pro, fontSize: 20sp, fontWeight: 700, lineHeight: 28sp}
  title-medium: {fontFamily: Be Vietnam Pro, fontSize: 18sp, fontWeight: 600, lineHeight: 26sp}
  body-large: {fontFamily: Be Vietnam Pro, fontSize: 16sp, fontWeight: 400, lineHeight: 24sp}
  body-medium: {fontFamily: Be Vietnam Pro, fontSize: 14sp, fontWeight: 400, lineHeight: 20sp}
rounded: {sm: 12dp, label: 14dp, input: 16dp, card: 20dp, hero: 24dp, dialog: 28dp, full: 50%}
spacing: {xs: 4dp, sm: 8dp, md: 12dp, lg: 16dp, xl: 24dp, xxl: 32dp}
---

# Giao diện app Quản lý nhà trọ

Mọi màn hình theo file này. Màn lệch là lỗi Major khi review. Giá trị thật nằm trong `app/src/main/res/values/`; đổi ở đó thì sửa lại file này.

## 1. Ý chính

App trông như chính dãy trọ: mái ngói, tường vàng nhạt, mỗi phòng một cánh cửa. Nhìn cửa là biết phòng ra sao:

| Cửa | Nghĩa | Hình |
|---|---|---|
| Đóng, đèn sáng | Đang thuê | `hinh_cua_dang_thue` |
| Mở, màu xanh dương | Trống | `hinh_cua_trong` |
| Dán băng chéo | Bảo trì | `hinh_cua_bao_tri` |

Người dùng chính là chủ trọ 52 tuổi, xem nhanh ngoài hành lang: chữ to, ít thứ trên một màn, số tiền đọc được ngay. Mái, tường và cửa chỉ có ở màn đăng nhập, trang chính chủ trọ, thẻ phòng, thẻ hóa đơn và màn trống. Form và danh sách khác để trơn.

## 2. Màu

Layout gọi vai trò (`?attr/colorPrimary`), không gọi mã màu. Bản tối ở `values-night/colors.xml`, tự đổi theo máy.

| Vai trò | Sáng | Tối | Dùng cho |
|---|---|---|---|
| colorPrimary | #2B6638 | #9CD4A2 | Nút chính, ô đang chọn, viền ô đang gõ |
| colorPrimaryContainer | #D5E8C8 | #22502D | Nút phụ |
| colorTertiaryContainer | #FFE9BD | #5A3E08 | Nhắc việc, lưu ý |
| colorError | #A3211A | #FFB4AB | Lỗi, nút xóa, tiền quá hạn |
| colorSurface | #F4F7EF | #11160F | Nền trang |
| `@color/the_nen` | #FFFFFF | #1D231A | Nền thẻ, hộp thoại, ô tìm |
| colorOnSurface | #1B2419 | #E1E6DB | Chữ chính |
| colorOnSurfaceVariant | #4C5948 | #C3CCBA | Chữ phụ, chữ gợi ý |
| colorOutline | #72806C | #8D9786 | Viền ô nhập |

### Trạng thái

Luôn đủ ba thứ: hình, chữ, màu. Người mù màu vẫn phân biệt được.

| Nhãn | Nền / chữ sáng | Nền / chữ tối | Hình | Khi nào |
|---|---|---|---|---|
| Trống | #D8EAF7 / #1B5581 | #123F60 / #BFDFF7 | cửa | Không có hợp đồng còn hiệu lực, không bảo trì |
| Đang thuê | #D5E8C8 / #24572F | #22502D / #C4EBC5 | người | Có hợp đồng còn hiệu lực |
| Bảo trì | #E4E6E0 / #4A4F47 | #3B4038 / #D5D9D0 | cờ lê | Chủ trọ bật bảo trì |
| Nợ | #FFE9BD / #7A4A00 | #5A3E08 / #FFE3B0 | đồng hồ | Chưa đóng đủ, còn trong hạn |
| Quá hạn | #FBE0DD / #A3211A | #7D1F19 / #FFDAD6 | chấm than | Chưa đóng đủ, đã qua ngày hạn |
| Đã thu | #2B6638 / #FFFFFF | #9CD4A2 / #0C3818 | dấu tích | Còn lại 0đ |
| Sắp hết hạn | như Nợ | như Nợ | đồng hồ | Hợp đồng còn 0 đến 30 ngày |
| Hết hạn | như Quá hạn | như Quá hạn | lịch gạch chéo | Hợp đồng đã qua ngày kết thúc mà chưa kết thúc |

Hóa đơn thì nói "Quá hạn", hợp đồng thì nói "Hết hạn". Không dùng lẫn.

Hóa đơn "Nợ" hoặc "Quá hạn" đã đóng một phần thì ghi thêm dòng "Đã đóng 1.000.000đ, còn 1.692.372đ". Ở danh sách nợ quá hạn, số còn lại đã nằm bên phải bằng chữ đỏ nên chỉ ghi "Đã đóng 1.000.000đ". Tổng ở trang chính chỉ cộng hóa đơn Quá hạn nên ghi là **"Khách nợ quá hạn"**, không ghi "Khách còn nợ".

Tương phản đã tính: chữ trên nền thấp nhất 5,39 (sáng) và 7,02 (tối), mức cần là 4,5.

Không lấy màu theo hình nền máy (Dynamic Color): màu ở đây mang nghĩa trạng thái nên phải giống nhau trên mọi máy.

## 3. Chữ

Be Vietnam Pro, giấy phép OFL 1.1 (`assets/licenses/`), ba file tĩnh: thường, hơi đậm, đậm. Gọi bằng `?attr/textAppearance...`.

| Kiểu | Cỡ / cao dòng | Độ đậm | Dùng cho |
|---|---|---|---|
| HeadlineMedium | 28 / 38sp | đậm | Số tiền lớn nhất màn, tổng hóa đơn |
| HeadlineSmall | 24 / 34sp | đậm | Tiêu đề màn, mã phòng trên thẻ, tiêu đề hộp thoại |
| TitleLarge | 20 / 28sp | đậm | Tên dãy, tiêu đề khối |
| TitleMedium | 18 / 26sp | hơi đậm | Giá phòng, tên người |
| TitleSmall | 16 / 24sp | hơi đậm | Số tiền từng khoản |
| BodyLarge | 16 / 24sp | thường | Chữ chính, chữ trong ô |
| BodyMedium, BodySmall | 14 / 20sp | thường | Chú thích, câu lỗi |
| LabelLarge | 16 / 24sp | hơi đậm | Nút |
| LabelMedium, LabelSmall | 14 / 20sp | hơi đậm | Nhãn trạng thái, nút lọc |

- Không có chữ dưới 14sp. Không viết hoa cả câu.
- Mỗi màn chỉ một số dùng HeadlineMedium.
- Số tiền canh phải khi xếp thành cột. Font này các chữ số không rộng bằng nhau tuyệt đối.
- Không đặt `fontFamily` trong theme: nó đè lên kiểu chữ và làm mất chữ đậm.

## 4. Khoảng cách

Lưới 8dp, có nửa bước 4 và 12.

| Token | Cỡ | Dùng cho |
|---|---|---|
| cach_nho | 4dp | Hình và chữ trong nhãn |
| cach_vua | 8dp | Các dòng cùng nhóm, giữa hai thẻ trong một danh sách |
| cach_giua | 12dp | Lề trong thẻ phòng, thẻ dòng |
| cach_thuong | 16dp | Lề màn, lề trong thẻ, giữa hai ô nhập, giữa hai khối ở trang chính |
| cach_lon | 24dp | Giữa hai khối |
| cach_rat_lon | 32dp | Lề màn trống |

- Vùng chạm từ 48dp (`vung_cham`); nút chính và nút phụ cao 56dp (`cao_nut_chinh`).
- Nội dung rộng tối đa 560dp (`be_rong_toi_da`).
- Danh sách có nút nổi chừa dưới 96dp (`cho_nut_noi`).

## 5. Bo góc và bóng đổ

- Nút, nút nổi, nút lọc, ô tìm: tròn hai đầu. Ô nhập 16dp. Thẻ 20dp. Khối trời xanh 24dp. Hộp thoại 28dp. Nhãn 14dp.
- Thẻ nổi 2dp, nút nổi 6dp. Khối trời xanh và thẻ nhắc không có bóng. Không thẻ trong thẻ, không bóng màu, không vệt sáng.

## 6. Component

| Component | Style | Cách dùng |
|---|---|---|
| Nút chính | `Widget.NhaTro.Button` | Mỗi màn một nút |
| Nút phụ | `Widget.NhaTro.Button.Phu` | Cạnh hoặc dưới nút chính |
| Nút xem nợ | `.Button.Phu.QuaHan` | Nền và chữ màu Quá hạn. Chỉ dùng ở thẻ "Khách nợ quá hạn" |
| Nút viền, nút chữ | `.Button.Outlined`, `.Button.Text` | Việc ít làm |
| Nút xóa | `.Button.Text.Xoa` | Chữ đỏ, cuối màn, luôn hỏi lại |
| Nút chỉ có hình | `.Button.Hinh` | Màu xanh chính. Bắt buộc có `contentDescription`. Ở tên dãy: thêm phòng, sửa, xóa, theo đúng thứ tự này |
| Dòng dẫn sang màn khác | `Widget.NhaTro.MucMenu` | Hình, tên mục, mũi tên. Xếp trong một thẻ thường |
| Nút nổi | `Widget.NhaTro.NutNoi` | Thêm mới, có cả hình và chữ, mỗi màn một nút |
| Ô nhập | `Widget.NhaTro.TextInputLayout` | Nhãn trên viền, câu lỗi dưới ô |
| Mật khẩu, ngày, danh sách chọn | `.MatKhau`, `.Ngay`, `.Chon` | |
| Ô tìm | `.TextInputLayout.Tim` | Nền trắng, có nút xóa từ khóa |
| Nút lọc | `Widget.NhaTro.Chip.Loc` | Ô đang chọn nền xanh đậm |
| Nhãn trạng thái | `Widget.NhaTro.TrangThai.*` | Phòng: gọi `PhongAdapter.showTrangThai()`. Hóa đơn: gọi `HoaDonAdapter.showTrangThai()`, ba kiểu `.No .QuaHan .DaThu`. Hợp đồng: gọi `HopDongAdapter.showTrangThai()` với khối `view_nhan_hop_dong` (nhãn và câu "Còn 12 ngày"); còn hạn thì không có nhãn |
| Cặp tên và giá trị | `Widget.NhaTro.ThongTin.Nhan`, `Widget.NhaTro.ThongTin` | Màn chỉ xem: tên 14sp màu phụ ở trên, giá trị 16sp ở dưới, cùng một thẻ. Mục sửa được có nút bút chì bên phải |
| Thẻ thường | `Widget.NhaTro.Card` | Danh sách người, tài khoản: mỗi người một thẻ, tên ở dòng đầu |
| Thẻ thống kê | `.Card.ThongKe` | Nhãn 14sp, số 28sp, một câu giải thích. Không xếp 3 thẻ giống nhau một hàng |
| Khối dãy phòng | `.Card.DayPhong` và `DayPhongView` | Chỉ ở trang chính chủ trọ. Mái dốc 16dp (`hinh_mai_doc`) chìa ra hai bên tường 8dp. Màn đăng nhập dùng nền này với `hinh_day_tro` |
| Thẻ nhắc | `.Card.Nhac` | Việc sắp tới hạn, chạm cả thẻ để xem. Số đếm nằm ngay trong câu, không có việc thì ẩn |
| Thẻ phòng | `.Card.Phong` | Hai cột; về một cột khi bề ngang màn (dp) chia cỡ chữ dưới 300 (`DayTroAdapter.getSoCot`), để giá không xuống dòng. Mái phẳng 8dp, tường có mã phòng và cửa, dưới là giá và nhãn. Chạm cả thẻ. Dãy không bọc thêm thẻ bên ngoài |
| Thẻ hóa đơn | `.Card.HoaDon` và `Widget.NhaTro.HoaDon.*` | Mái và tường như thẻ phòng; mỗi khoản một dòng, cách tính ở dưới; tổng lớn nhất. Dùng layout `view_the_hoa_don` và lớp `TheHoaDon`. Ảnh gửi người thuê luôn theo bản sáng. Máy hẹp phóng to chữ thì "Tổng cộng" nằm trên số tiền |
| Thẻ thu tiền | `.Card`, dòng `item_thanh_toan` | Ở màn hóa đơn, ngay dưới thẻ hóa đơn: đã đóng và còn lại, nút "Ghi thu tiền" là nút chính của màn, rồi các lần thu. Mỗi lần thu ghi số tiền ở trên, ngày và hình thức ở dưới, nút xóa bên phải. Khách đóng dư thì có khối nhắc "Cần hoàn lại người thuê" |
| Nợ quá hạn | `item_cong_no` | Mỗi hợp đồng một nhóm: phòng và người đại diện, tổng nợ khi có từ hai hóa đơn, rồi mỗi hóa đơn một thẻ. Hợp đồng đã kết thúc thì ghi rõ |
| Màn trống | `Widget.NhaTro.Trong` | Hình 160 × 112dp và một câu nói rõ làm gì tiếp |
| Hộp thoại xóa | `ThemeOverlay.NhaTro.HopThoai.Xoa` | Tiêu đề hỏi đúng tên thứ bị xóa, câu dưới nói hậu quả, nút "Hủy" và "Xóa" |

Hình màn trống: `hinh_chua_co_phong`, `hinh_khong_tim_thay`, `hinh_chua_co_nguoi`, `hinh_chua_co_hop_dong`. Icon là Material Icons kiểu Rounded (giấy phép Apache 2.0), một màu.

Biểu tượng app: mái ngói, tường và một cánh cửa sáng đèn trên nền trời (`ic_launcher_*`), có bản một màu cho Android 13 trở lên. Hình biểu tượng ghi thẳng mã màu để bản sáng và bản tối giống nhau.

Nhãn đổi theo dữ liệu thì Java phải đổi cùng lúc nền, màu chữ, hình và chữ.

## 7. Trang chính chủ trọ

Một ý: dãy trọ hôm nay ra sao. Từ trên xuống:

1. Khối trời xanh: "Còn 1 phòng trống", "18 phòng đang thuê, 1 phòng bảo trì", các dãy cửa. Chạm vào thì mở danh sách phòng.
2. "Khách nợ quá hạn": tổng tiền màu đỏ, số phòng, nút "Xem nợ". Không ai nợ thì vẫn hiện 0đ bằng màu chữ thường và không có nút. Máy hẹp phóng to chữ thì nút xuống dưới số tiền.
3. Nhắc việc, chỉ hiện khi có: hợp đồng sắp hết hạn, tới ngày chốt điện nước.
4. Hai nút lớn "Chốt điện nước" và "Hóa đơn".
5. Cột tiền thu 12 tháng.
6. Lối vào các mục còn lại.
7. Tài khoản: tên, vai trò, đổi mật khẩu, đăng xuất. Để cuối vì ít dùng.

Phần nào chưa có module thì chưa hiện. Không đặt số giả để lấp chỗ.

## 8. Chuyển động

- Chuyển màn: màn mới hiện dần và nhích lên 4%, 220ms; đóng thì ngược lại (`res/anim/man_*.xml`). Bấm nút có gợn sóng sẵn của Material.
- Không có hình tự chạy, không đếm số chạy, không lắc.
- Máy tắt hiệu ứng thì app cũng tắt theo.

## 9. Form

- Mới mở màn thì chưa ô nào sáng viền và bàn phím chưa bật. Hộp thoại chỉ có vài ô thì được chọn sẵn ô đầu.
- Giá tiền gõ số trơn, dưới ô hiện lại dạng 1.800.000đ.
- Danh sách đặt trong màn cuộn thì bọc `RecyclerView` bằng `RelativeLayout`, nếu không Android 7 chỉ hiện vài dòng đầu.
- Câu báo xong việc gọi `BaseActivity.showSnackbar(neo, cauBao)`: nó nằm ngay trên nút hoặc ô `neo`, không để che nút cuối trang. Câu báo có thể che dòng chữ ngay trên nút, nên phải nói luôn kết quả ("Đã ghi thu 200.000đ, còn 992.372đ."). Còn hộp thoại đang mở thì câu báo phải nằm trong hộp (`Widget.NhaTro.LoiNhac`), vì phần sau hộp bị mờ.
- Việc xóa nằm cuối màn, chữ đỏ, hỏi lại trước khi xóa.

## 10. Giọng văn

Viết như nói với chủ trọ: ngắn, từ quen, đúng sự thật.

| Chỗ | Cách viết | Ví dụ |
|---|---|---|
| Nút | 1 đến 4 từ, động từ trước | "Thêm phòng", "Chốt điện nước" |
| Câu lỗi | Bắt đầu bằng "Hãy" hoặc nói rõ vì sao không được | "Hãy nhập mã phòng." |
| Xong việc | "Đã" và việc vừa làm | "Đã thêm phòng A08." |
| Màn trống | Đang thiếu gì, bấm gì | "Nhà trọ chưa có dãy nào. Bấm "Thêm dãy" để bắt đầu." |
| Không tìm thấy | Cách thử lại | "Không có người thuê nào khớp. Thử gõ ngắn hơn." |
| Hỏi xóa | Gọi đúng tên | "Xóa phòng A08?" |
| Hóa đơn | Tên khoản, rồi cách tính | "Điện", "1250 → 1342, 92 kWh × 2.091đ" |

- Tiền "2.692.372đ", ngày "05/01/2027", kỳ "Tháng 12/2026".
- Gọi người ở trọ là "người thuê". Chỉ câu ở trang chính chủ trọ mới dùng "khách".
- Không "vui lòng", không "thành công", không dấu chấm than, không thuật ngữ kỹ thuật.
- Không hứa điều app không làm. Không biết nguyên nhân thì nói là chưa làm được.

## 11. Không làm

- Ghi cứng màu, cỡ chữ, khoảng cách hoặc chữ trong layout.
- Ba thẻ số giống hệt nhau, nhãn trang trí, số thứ tự 01/02, đường kẻ trang trí, tím và neon.
- Chỉ dùng màu để báo trạng thái.
- Dùng hình cửa làm nút trang trí ở màn không nói về phòng.

## 12. Vì sao chọn vậy (để trả lời vấn đáp)

- **Sao không dùng giao diện Material mặc định?** Vẫn là Material 3, chỉ đổi màu, chữ, bo góc qua theme. Giữ được hành vi chuẩn của nút, ô nhập, hộp thoại.
- **Sao để màu, cỡ chữ vào resource?** Đổi một chỗ là đổi cả app, và bản tối chỉ cần thêm `values-night`.
- **Sao đóng gói font?** App chạy offline, và dấu tiếng Việt hiện giống nhau trên mọi máy.
- **Sao mỗi độ đậm một file?** Máy thấp nhất là Android 7, chưa có `textFontWeight` (có từ Android 9).
- **Sao chữ dùng sp, khoảng cách dùng dp?** sp phóng theo cỡ chữ người dùng chọn trong máy, dp thì không.
- **Sao nhãn có cả hình và chữ?** Người mù màu không phân biệt được xanh với đỏ.
