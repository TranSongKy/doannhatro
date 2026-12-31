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
- Bước 2: lỗi Minor của Google Form sửa luôn, không gom vào BACKLOG, vì form phát đi rồi thì sửa sẽ hỏng số liệu.
- Thay thẻ BUILD & TEST RUNNER (Kỳ, 01/01/2027; bản đầy đủ: tin nhắn "CẬP NHẬT HỆ THỐNG AGENT" trong chat dự án). Trước đó chưa có thẻ nào như vậy nên đây là thẻ đầu tiên.
- Vòng lặp, bước code: không nhờ Kỳ chạy trong Android Studio nữa; giao BUILD & TEST RUNNER chạy trên laptop của Kỳ, Reviewer review dựa trên BÁO CÁO CHẠY THỬ. Kỳ chỉ chạy thử lần cuối trước khi nộp. Lý do: Kỳ không phải tự chạy từng module, mà bằng chứng vẫn là output thật.
- Runner chỉ chạy trong bản test riêng (git worktree NhaTroDoAn-test), không sửa project gốc, không chạy trên điện thoại thật, không commit/push.
- Chưa chạy test thật cho tới khi Kỳ trả lời "ok".
- 01/01/2027: Kỳ duyệt hết Bước 2 GĐ0 (Google Form, bản "BẢN CUỐI (sửa lần 2)"): 29 câu, mỗi người trả lời 15 câu; mục tiêu từ 30 phản hồi, ít nhất 5 chủ trọ. Không sửa câu hỏi sau khi đã phát form.
- 01/01/2027: Kỳ đồng ý nối NhaTroDoAn trên laptop với repo GitHub: sao lưu, nối, commit và push khung project lên feature/khung-project-ky.
- 01/01/2027: BỎ khảo sát Google Form (Kỳ quyết định), thay cho quyết định duyệt Bước 2 cùng ngày. Thay bằng dữ liệu thứ cấp từ nguồn uy tín có trích dẫn. Lý do: tiết kiệm thời gian, và dữ liệu thứ cấp có nguồn rõ ràng vẫn đáp ứng yêu cầu "khảo sát và phát biểu bài toán" của đề cương. Áp dụng cho mọi agent, đè lên chữ "Google Form" còn trong instruction:
  - GĐ0 Bước 2 = "Nghiên cứu dữ liệu thứ cấp": bảng nguồn, bảng so sánh app đối thủ, đoạn "Khảo sát thực trạng" 400–600 chữ có trích dẫn và danh mục tài liệu. Câu hỏi không có nguồn thì ghi "chưa có nguồn đáng tin".
  - Bộ câu hỏi Google Form: HỦY, không đưa vào báo cáo.
  - SRS, cột Nguồn: case giả định / nguồn thứ cấp [mã nguồn] / đối thủ.
  - Báo cáo CNPM Chương 1: "khảo sát thực trạng từ dữ liệu thứ cấp và phân tích đối thủ"; ghi rõ nhóm không tự khảo sát.
  - GĐ3: giữ usability test 5–10 người. done_criteria (4) = "có dữ liệu thứ cấp kèm nguồn trích dẫn + kết quả usability test".
  - LUẬT CỨNG: không bao giờ tạo câu trả lời khảo sát, số liệu hay người tham gia giả rồi trình bày như thật. Dữ liệu mẫu để test, demo phải ghi rõ là dữ liệu mẫu.
- 01/01/2027: Thêm agent 9 RESEARCHER (thẻ đầy đủ: tin "THÊM AGENT 9: RESEARCHER" trong chat dự án). Nguồn dùng chung ở SOURCES.md, mã S01, S02… REVIEWER kiểm ngẫu nhiên ít nhất 3 nguồn trước khi ANALYST dùng.
- 01/01/2027 01:01: Kỳ giao Orchestrator tự làm, tự quyết trong lúc Kỳ ngủ. Từ đây mỗi quyết định tự duyệt ghi nhãn [TỰ QUYẾT, Kỳ xem lại được]. Vẫn chờ Kỳ: merge main, tag, xóa nhánh, build/test trên laptop, gửi gì cho thầy hay nhóm.
- 01/01/2027: Coi mọi sản phẩm là nháp cho tới khi thầy xác nhận, vì Kỳ chưa học 2 môn. Luật và bảng giả định: DU-PHONG.md.
- 01/01/2027 [TỰ QUYẾT, Kỳ xem lại được]: giữ giá điện 2.400đ/kWh trong case, ghi rõ là số giả định để minh họa, có thể cao hơn mức được phép thu khi chủ trọ kê khai đủ người thuê (tính ra khoảng 2.053–2.260đ). Lý do: không phải tính lại toàn bộ ví dụ và T1–T15; app cho cấu hình đơn giá. Phương án khác: hạ xuống khoảng 2.000đ và tính lại.
- 01/01/2027: Kỳ cho mở phạm vi: học chức năng của đối thủ, cải tiến hoặc thêm vài chức năng mới. Chức năng đối thủ đã làm tới trần thì chỉ học, không làm thêm. Cải tiến được chọn phải vào SRS có mã FR và nguồn "đối thủ".
- 01/01/2027: App miễn phí hoàn toàn, không làm gói trả phí hay giới hạn tính năng theo gói (Kỳ).
- 01/01/2027 [TỰ QUYẾT, Kỳ xem lại được]: duyệt Bước 2 mới (SOURCES.md, 39 nguồn, review lần 2 PASS). Commit cùng phần phân tích cải tiến từ đối thủ.
- 01/01/2027 [TỰ QUYẾT, Kỳ xem lại được]: chọn 3 cải tiến, làm sau khi 10 chức năng lõi chạy ổn, theo thứ tự: CT1 kiểm tra tiền điện thu so với hóa đơn điện lực, hiện đơn giá gợi ý = tiền hóa đơn ÷ kWh trên hóa đơn (thêm 1 bảng); CT2 hóa đơn tự giải thích; CT3 "Việc cần làm" trên màn tổng quan. Thiếu thời gian thì bỏ CT3 trước, giữ CT2. Lý do: vừa sức, offline, không thư viện ngoài. Không làm: đọc số từ ảnh, QR tự gạch nợ, Zalo tự động, app người thuê.
- 01/01/2027 [TỰ QUYẾT, Kỳ xem lại được]: chốt Q-01…Q-17 của SRS theo ý kiến REVIEWER (report SRS lần 1). Đáng chú ý: Q-01 sửa được chỉ số nhập sai khi kỳ sau chưa dùng (C-1b thêm ngoại lệ này); Q-02 cấn trừ tiền cần hoàn, không cộng doanh thu lần hai; Q-04 xóa được thanh toán nhập sai; Q-17 xóa được hóa đơn mới nhất khi chưa có thanh toán.
- 01/01/2027 [TỰ QUYẾT, Kỳ xem lại được]: hoãn 9 FR hiếm gặp sang "Làm sau" (tự động đổi cách thu, đánh dấu đã hoàn ngoài app, hỏi lại khi điện tăng gấp đôi) để SRS vừa sức giải thích khi vấn đáp. Trong lúc chưa có: kết thúc hợp đồng rồi lập hợp đồng mới bằng tay. Giữ việc sửa tay tiền phòng tính theo ngày vì Kỳ đã duyệt.
- 01/01/2027: Mọi agent viết code (UI Designer, Builder frontend/backend, viết test) mặc định effort = high khi mở thread (Kỳ).
- 01/01/2027 [TỰ QUYẾT, Kỳ xem lại được]: duyệt Bước 3 (SRS.md, review lần 3 PASS): 79 FR lõi, 11 cải tiến, 9 làm sau, 12 NFR. Tiếp theo gộp .docx Chương 1–2 nháp.
