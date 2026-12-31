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
- [Trước khi chạy TEST RUNNER] Đã nối repo và push khung project lên feature/khung-project-ky (01/01/2027). Còn lại: chờ Kỳ "ok" để kiểm tra môi trường và tạo worktree NhaTroDoAn-test.
- [Git] docs/phan-tich/khao-sat-google-form.md trên feature/phan-tich-ky đã hủy: gỡ hoặc ghi "ĐÃ HỦY" ở lần commit sau.
- [Bước 3] Mục "Mang sang" và các nhãn "chờ số liệu", "CÓ THỂ ĐỔI" theo mã câu Google Form: thay bằng nguồn thứ cấp hoặc giữ là giả định của case.
- [Rủi ro] Chưa chắc thầy Thận chấp nhận dữ liệu thứ cấp thay khảo sát tại một cơ sở: hỏi chung với câu hỏi về case giả định.
- [Đã xong 01/01/2027] Đánh dấu hủy khao-sat-google-form.md trong repo (commit 5b33902).
- [Lúc gộp Word] ho-so-case-va-mo-ta-bai-toan.md dòng 5: câu "Nhóm sẽ đối chiếu và điều chỉnh theo kết quả khảo sát chủ trọ và sinh viên ở trọ" không còn đúng; ANALYST viết câu thay thế nói về dữ liệu thứ cấp.
- [Chờ Kỳ] README: phân công ai phụ trách phần dữ liệu thứ cấp.
- [Khi Kỳ chọn A/B] 10 điểm bất hợp lý và cách xử lý: tin 2/2 "THÊM ADMIN VÀ NGƯỜI THUÊ" (cmsg_017rKhN89cxprW1ZeWDVwzWu7h12PwUn6krivVNqVZwfHc) trong thread ANALYST. Đáng chú ý: bỏ cấu hình "đơn vị tiền"; ngày chốt chỉ là ngày nhắc; quan hệ TaiKhoan–NguoiThue là 0..1–0..1; thêm bảng CauHinh.
- [Khi vẽ use case] Hỏi thầy Thận: Đăng nhập là include hay điều kiện trước.
- [Khi build lần đầu trên laptop] git pull trong NhaTroDoAn trước; kiểm JDK 25 mà project yêu cầu so với D:\Android\jbr. (Build trên cloud đã qua.)
- [Portion] Khi bắt đầu code: tạo project riêng cho bản trình bày hằng tuần (đề xuất: thư mục NhaTroDoAn-portion, nhánh portion trong cùng repo), chuyển từng module sang khi module đó PASS. Builder phải viết module ít phụ thuộc nhau, thứ tự theo cột "Nhóm trình diễn" của SRS. Lịch sử commit giữ ngày thật. Chờ Kỳ đưa giới hạn từng tuần.
- [Trước khi in báo cáo] Mở PDF gốc Quyết định 2892/QĐ-BCT; xem một hóa đơn điện thật kỳ 12/2026 để chắc VAT.
- [Chờ Kỳ, đưa vào bản tóm tắt] Đổi giá thuê từ lần thứ hai trên cùng hợp đồng: (1) giữ quy tắc chặn xóa hóa đơn cũ FR94.3, không thêm bảng (đang áp dụng, khuyên chọn); (2) thêm bảng lịch sử giá thuê, thành 14 bảng.
- [Chờ Kỳ, đưa vào bản tóm tắt] Tự khóa màn hình sau vài phút không dùng: chức năng mới, chưa làm.
- [Chờ Kỳ, đưa vào bản tóm tắt] CASE.md: bản đồng bộ hồ sơ case (3 actor, 2.091đ, dữ liệu thứ cấp). Còn 3 câu lệch nhỏ với SRS, câu thay ở SRS mục 15. Chưa review, chưa commit; gộp với UML khi giao REVIEWER.
- [Chờ Kỳ, đưa vào bản tóm tắt] Tên bảng/class model: tiếng Việt không dấu (đang dùng, khớp hướng dẫn project) hay tiếng Anh. Chốt trước khi code.
- [Chờ Kỳ, đưa vào bản tóm tắt] Thêm cột ngày lập hóa đơn vào HoaDon? Analyst khuyên thêm. Chưa thêm.
- [UML còn thiếu, làm ở GĐ1] Đặc tả use case, activity/flowchart, sequence lập hóa đơn và trả phòng.
