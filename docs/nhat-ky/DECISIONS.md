# DECISIONS
## Đã chốt (theo instruction của project)
| Quyết định | Lý do |
|---|---|
| 100% Java, Android Studio | Thầy Vĩnh không chấm ngôn ngữ/IDE khác |
| XML + Activity/Fragment | Ràng buộc của project; không dùng Compose |
| SQLite qua SQLiteOpenHelper | Đúng kiến thức thi giữa kỳ, dễ giải thích |
| Offline, một người dùng (chủ trọ) | Giữ phạm vi lõi gọn |
| Không DI, không Clean Architecture nhiều tầng | Khó bảo vệ khi vấn đáp |
| Case giả định "Nhà trọ Minh Khang" | Không dùng tên cơ sở thật; bù bằng khảo sát và dùng thử |

## Bước 1 GĐ0: Kỳ đã duyệt 01/01/2027
Nguyên văn: bản sạch 3 tin trong thread "Hoàn thành phân tích Giai đoạn 0" (bảng C ở tin 3/3). Tóm tắt:
- Người thuê chọn trả tiền phòng trước hoặc sau khi ký; chủ trọ ghi vào hợp đồng. Điện nước, dịch vụ luôn tính cho tháng vừa qua.
- Tháng vào/trả giữa chừng: app tự tính theo số ngày thực tế, tính cả ngày vào và ngày trả, làm tròn nghìn; chủ trọ sửa được.
- C-1a: trả trước thì tháng đầu thu bằng hóa đơn nhận phòng riêng.
- C-1b: trả trước rời giữa tháng: tiền các ngày còn lại trừ vào phần chưa trả, phần trả dư hoàn ngoài app. Lý do: không có hóa đơn âm.
- C-1c: không đổi cách thu giữa hợp đồng, muốn đổi thì lập hợp đồng mới. Lý do: tránh thu trùng/sót.
- C-3: tháng lẻ vẫn thu trọn internet, rác, gửi xe.
- C-4: chỉ số ban đầu thuộc về hợp đồng.
- C-5: phòng giữ giá niêm yết, hợp đồng giữ giá thuê. Lý do: đổi giá phòng không làm sai tiền khách đang ở.
- C-6: gia hạn là sửa ngày kết thúc trên hợp đồng cũ.
- C-7: quá hạn thì hợp đồng vẫn hiệu lực tới khi chủ trọ kết thúc.
- C-8: trạng thái trống/đang thuê đổi tự động, chỉ bảo trì chỉnh tay.
- C-9: trừ nợ vào cọc ghi như một lần thanh toán; bồi thường, hoàn cọc ngoài app.
- C-10: nợ tính từ ngày sau hạn đóng.
- C-11: doanh thu tính theo tiền đã thu, không gồm cọc.
- C-12: giá thuê mới ghi kèm tháng bắt đầu áp dụng.
- C-13: người có ngày rời là đã rời, chưa có là đang ở.
- Giá điện 2.400đ/kWh. Đơn giá lưu lại trên hóa đơn để đổi giá không làm sai hóa đơn cũ.

## Quy trình
- Viva Coach chỉ chạy khi Kỳ gọi (Kỳ chốt 01/01/2027), không tự chạy sau mỗi mốc.
- Thêm agent 8 GIT & GITHUB MANAGER (Kỳ, 01/01/2027): verdict PASS thì soạn nhánh/commit/PR trước khi chuyển việc kế tiếp.
- Nhánh: main ← develop ← feature/<module>-<người>. Commit theo Conventional Commits. Repo private.
- Mọi thao tác ghi lên GitHub chỉ làm khi Kỳ đồng ý đúng thao tác đó. Chỉ merge vào main những gì đã PASS review và Kỳ đã chạy được.
- Tag: v0.1-phan-tich, v0.2-uml, v0.5-module-phong, v1.0-nop-do-an.
- Review checklist thêm mục H (Git).
- Commit mang tên tài khoản TranSongKy, không thêm dòng Co-Authored-By hay ghi tên Claude (Kỳ, 01/01/2027). Claude commit và push thẳng lên develop/feature; merge main, tag, xóa nhánh vẫn phải hỏi Kỳ. Hai thành viên kia không commit.
