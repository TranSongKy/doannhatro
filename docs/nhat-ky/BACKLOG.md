# BACKLOG
## Cần xác minh
- Hỏi thầy Thận buổi đầu: case giả định có được chấp nhận không (đề cương ghi khảo sát "tại một công ty tự chọn", project "triển khai hoàn toàn trong thực tiễn").
- Đối chiếu giá điện 2.400đ/kWh với Thông tư 60/2025/TT-BCT bản gốc trước khi in.
- Phỏng vấn thêm 1–2 chủ trọ thật (giấu tên).
- Đo lại con số 3–4 giờ tính tiền cuối tháng (hiện là giả định).

- Tìm Google Maps và group phòng trọ xem có cơ sở thật nào trùng tên Minh Khang không (Kỳ).

## Lỗi Minor
Từ review Bước 1 lần 1 (chi tiết trong thread Reviewer):
- B1-10: thiếu thao tác quản lý dãy (thêm, sửa, xóa, tìm).
- B1-11: chưa nói tài khoản gồm gì, tài khoản đầu tiên từ đâu có.
- B1-12: lệch 20 phòng/18 phòng đang thuê; "cuối tháng"/"ngày 1".
- B1-13: mục tiêu 3, 4 chưa có cách đo.
- B1-14: chưa liệt kê trạng thái sự cố.
- B1-15: thiếu dạng chia sẻ hóa đơn (văn bản/ảnh).
- B1-16: chụp giấy tờ, nhắn nhắc nợ chưa ghi là làm ngoài app.
- B1-17: văn nói; chưa đánh số 10 chức năng.
Từ review Bước 1 lần 2:
- B1-22: đổi cách thu: chưa nói cọc cũ và chỉ số ngày 1 xử lý sao.
- B1-23: mục 1, quy định 2 thiếu hóa đơn nhận phòng và hai hạn đóng riêng.
- B1-24: mục 3.1 bước 2 thiếu việc người thuê chọn cách trả tiền phòng.
Từ review Bước 1 lần 3:
- B1-25: ghi rõ khoản giảm trên hóa đơn chỉ là phần trừ được, số cần hoàn ghi riêng.
- B1-26: người đại diện dọn đi mà người ở ghép ở lại: chưa có quy tắc.
- B1-27: đổi cách thu thì phòng tạm "trống" dù khách vẫn ở; sửa chung với B1-22.

## Mang sang Bước 2, 3
- Khảo sát: chủ trọ thật có thu trọn internet, rác, xe khi khách chỉ ở vài ngày không.
- SRS: hóa đơn đã lưu mà phát hiện nhập sai chỉ số thì làm gì.
- SRS/CSDL: HoaDon phân biệt hóa đơn nhận phòng, theo kỳ, cuối.
- JUnit: lấy bộ T1–T15 làm dữ liệu, đáp án theo đúng công thức làm tròn (có thể lệch 1.000đ).
- SRS: khách trả trước rời đi, cấn trừ hóa đơn cuối với số cần hoàn thế nào để app không báo nợ.

## Unresolved (quá 3 vòng sửa)
Chưa có.

## Cho báo cáo
- Phiếu đánh giá project trong đề cương chấm cả "báo cáo tiến trình thực hiện" và "bài học rút ra"; dàn ý mặc định chưa có 2 mục này.
- Phiếu có phần các thành viên tự đánh giá nhau (họp, đúng hạn, đóng góp): nhóm nên ghi biên bản họp.

## Mở rộng (chỉ khi MVP xong)
Notification nhắc lịch; sao lưu/khôi phục; xuất PDF; đồng bộ Firebase.
- [Trước khi code] Project NhaTroDoAn dùng file Gradle .kts (cú pháp Kotlin), code app vẫn là Java. Chưa rõ thầy Vĩnh có tính là "dùng Kotlin" không: Kỳ chọn đổi sang Groovy khi project còn trống, hoặc hỏi thầy.
- [Trước khi chạy TEST RUNNER] repo_check 01/01/2027: NhaTroDoAn chưa phải git repo, chưa nối GitHub; có gradlew.bat; .gitignore mặc định thiếu *.apk, *.jks, *.keystore. Phải nối repo và có commit đầu tiên chứa khung project thì mới tạo được worktree NhaTroDoAn-test.
