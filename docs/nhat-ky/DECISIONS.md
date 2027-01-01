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
- 01/01/2027: Kỳ mở phạm vi thành 3 actor: Admin, Chủ trọ, Người thuê (tin "CẬP NHẬT PHẠM VI: THÊM 2 ACTOR"). ĐANG CHỜ Kỳ chọn phương án A (offline, phân quyền trên một máy) hay B (đồng bộ Firebase). Chưa chọn thì không sửa SRS, schema, code. Việc này KHÔNG tự quyết thay Kỳ.
## Kỳ quyết định 01/01/2027 01:43 (đè lên mọi dòng cũ trái với phần này)
1. Phương án A: offline, 3 vai trò Admin, Chủ trọ, Người thuê trên cùng một app và một CSDL SQLite. Firebase ghi vào hướng phát triển. Lý do khi vấn đáp: đúng kiến thức SQLite, giải thích được hết, ít rủi ro trễ hạn, không lo đồng bộ sai làm lệch tiền.
2. Khóa phạm vi: MVP tối đa 15–16 màn hình, khoảng 40–50 FR. CT1–CT3 và nhóm LS chuyển sang "làm thêm nếu còn thời gian", chỉ làm khi Kỳ duyệt từng cái. Phải gửi Kỳ danh sách cắt/gộp TRƯỚC khi sửa SRS.
3. HỦY quyền tự quyết: mọi PASS cuối của một bước và mọi chức năng mới phải hỏi Kỳ. Các mục [TỰ QUYẾT] ở trên giờ là đề xuất, chờ Kỳ duyệt.
4. Không dùng giá điện 2.400đ. Dùng mức trần theo quy định hiện hành, xác minh văn bản gốc, có nguồn, để là giá trị cấu hình.
5. Đổi Gradle sang Groovy (build.gradle) ngay khi chưa có code.
6. Cho build thử trên laptop, trong C:\Users\ASUS\AndroidStudioProjects\NhaTroDoAn (Kỳ tự liên kết thư mục).
7. Xong thì đồng bộ DECISIONS.md, SRS (actor), PROGRESS.md cho khớp.
## Kỳ quyết định 01/01/2027 01:46
- DUYỆT HẾT danh sách cắt/gộp SRS: 47 FR (34 lõi, 13 cho phân quyền, Admin, Người thuê), 16 màn hình, và 5 đề xuất: sửa sai bằng xóa rồi lập lại; không nhận tiền trả dư, bỏ cấn trừ khỏi MVP; người đứng tên thấy hợp đồng, hóa đơn, nợ, người ở ghép chỉ thấy phòng và sự cố mình gửi; bỏ cấu hình "đơn vị tiền", ngày chốt chỉ để nhắc; danh sách 47 FR và quy tắc kỹ thuật nhỏ.
- TỰ DUYỆT CÓ GIỚI HẠN tới khi Kỳ quay lại (thay quyền tự quyết cũ đã hủy). ĐƯỢC tự duyệt: (1) cắt/gộp SRS đúng khung 15–16 màn hình, 40–50 FR, không thêm FR mới, CT1–CT3 và LS ở "làm thêm", rồi sửa SRS, đồng bộ DECISIONS, PROGRESS, actor theo phương án A; (2) xác minh trần giá điện từ văn bản gốc, dùng làm giá trị mặc định kèm nguồn; (3) đổi Gradle sang Groovy; (4) PASS review từng bước khi 0 Blocker và 0 Major; (5) commit, push lên develop/feature.
- VẪN CHỜ KỲ: thêm chức năng mới; mọi lựa chọn có 2 phương án ảnh hưởng điểm; đổi schema ngoài phạm vi A; merge main, force-push, xóa file/nhánh; tạo .docx/slide bản nộp; gửi gì cho thầy hoặc nhóm; build trên laptop (Kỳ tự thêm thư mục khi dậy).
- 01/01/2027 [TỰ DUYỆT theo quyền 01:46]: đổi Gradle sang Groovy, thay activity-ktx bằng activity, commit 31f9e71 trên feature/khung-project-ky. Build thật trên cloud THÀNH CÔNG (debug, release, 1/1 JUnit mẫu). Chưa mở app trên máy hay emulator, chưa build trên laptop.
- 01/01/2027 [TỰ DUYỆT theo quyền 01:46]: giá điện mặc định 2.091đ/kWh, gồm VAT 10% (bậc 1 là 1.901đ theo Quyết định 2892, làm tròn xuống), cấu hình được. Luật không có mức trần theo kWh, chỉ chặn tổng tiền theo hóa đơn điện lực. Phương án khác: 2.000đ, 2.260đ. REVIEWER: PASS_WITH_FIXES, 0 Blocker, 0 Major, đủ để đưa vào SRS. Trước khi in: mở PDF gốc Quyết định 2892.
## Kỳ quyết định 01/01/2027 01:49
- Đưa lại vào MVP những mục vừa cắt: tính lại hóa đơn khi sửa chỉ số, cấn trừ tiền cần hoàn, bắt đổi mật khẩu sau khi Admin đặt lại. Giữ khung tối đa 50 FR, 16 màn hình. (Cách hiểu của Orchestrator, đã báo Kỳ: CHƯA gồm CT1–CT3 và nhóm LS.)
- Bản "portion": mỗi tuần chỉ trình bày một phần sản phẩm. Có một bản project tách riêng, chuyển dần từng module từ bản hoàn chỉnh sang theo giới hạn kiểm tra của tuần. Chưa có thông tin giới hạn từng tuần.

## 01/01/2027 01:58, coordinator tự duyệt SRS lần 4 (quyền Kỳ cấp lúc 01:46, Kỳ xem lại được)
- Reviewer: 0 Blocker, 0 Major, 1 Minor (S4-11, đã sửa và Reviewer PASS). 48 FR, 16 màn hình, 13 bảng, 3 vai trò.
- UML vẽ trước theo 13 bảng. Đổi giá thuê từ lần hai: tạm giữ quy tắc chặn FR94.3, Kỳ chọn sau.
- Bước 2 (SOURCES.md): Reviewer kiểm lại, 0 Blocker, 0 Major, Minor N2-15 đã sửa. Tự duyệt theo ủy quyền, Kỳ xem lại được.

## 01/01/2027 02:12, Kỳ duyệt: TIẾT KIỆM TOKEN, áp dụng cho mọi agent
1. Skill caveman (sẽ được cài): CHỈ cho tin nội bộ giữa các agent. KHÔNG dùng cho SRS/UML/báo cáo/slide, code và giải thích code, câu vấn đáp, mọi tin gửi Kỳ. Code vẫn đưa trọn file.
2. Reviewer chỉ đọc phần vừa sửa + bảng lỗi lần trước. Review toàn bộ chỉ khi chốt mốc.
3. Mọi agent đọc SRS.md, SOURCES.md theo mục (có mục lục đầu file), không đọc trọn.
4. UI Designer gộp vào Android Builder. Researcher nghỉ sau GĐ0, chỉ gọi khi cần nguồn mới. Viva Coach CHỈ chạy khi Kỳ gọi (Kỳ chốt lại lúc 02:14).
5. PROGRESS.md chỉ ghi trạng thái hiện tại, lịch sử để ở git. SRS giữ 40–50 FR (đang 48).

## 01/01/2027 02:16, Kỳ duyệt: EFFORT
- Mặc định mọi thread: Opus 5.6 MEDIUM (Kỳ đã đổi trong cài đặt project, áp dụng cả thread cũ). Reviewer, Git Manager, Test Runner, Prompt Engineer, Analyst/Docs, Researcher giữ Medium.
- HIGH chỉ cho thread viết code trực tiếp: Android Builder (gồm UI/layout XML), backend/CSDL (DatabaseHelper, DAO, logic tính tiền), sửa lỗi code. Đặt khi mở thread; không đặt được thì báo Kỳ một dòng.
- Viva Coach KHÔNG tự chạy, kể cả cuối mốc; chỉ khi Kỳ gọi.

## 01/01/2027 02:18, tự duyệt UML.md và CASE.md (0 lỗi sau vòng sửa 1, Kỳ xem lại được)
- 35 use case, 3 sequence, class diagram, ERD 13 bảng. Tên tiếng Việt không dấu, cột ngày lập hóa đơn, lịch sử giá thuê: chờ Kỳ chọn trước khi code.

## 01/01/2027 02:20, Kỳ trả lời 5 câu
1. Tên bảng, class model: tiếng Việt không dấu.
2. THÊM cột ngày lập hóa đơn vào HoaDon.
3. Đổi giá thuê lần hai: giữ quy tắc chặn FR94.3, không thêm bảng (13 bảng).
4. Tự khóa app: chưa cần.
5. "Mấy cái vừa cắt" = 3 mục đã đưa lại. Cải tiến CT/LS làm sau nếu có thời gian; giờ làm phần nền trước.

## 01/01/2027 06:50, tự duyệt MD01 (0 Blocker, 0 Major, 5 Minor, Kỳ xem lại được)
- Bằng chứng: JUnit 43/43, máy ảo Android 7 đạt 12/12, Reviewer chạy lại khớp. Đang sửa Minor. Chưa chạy trên laptop và Android 15 trở lên.
- Mật khẩu mới phải khác mật khẩu cũ: giữ, thành tiêu chí của FR101.

## 01/01/2027 07:47, tự duyệt MD02 (0 Blocker, 0 Major, 4 Minor, Kỳ xem lại được)
- Bằng chứng: JUnit 58/58, lint 0 lỗi, máy ảo Android 7 đạt 24/24 khi Reviewer chạy lại một lượt. Đang sửa Minor. Chưa chạy trên laptop, điện thoại thật và Android 15 trở lên.
- Mã phòng không phân biệt hoa thường (A01 và a01 là trùng): giữ, ghi vào KT2.
- Tìm kiếm không dấu ("day a" không ra "Dãy A"): để vậy, muốn có thì làm sau.
- CHỜ KỲ XEM LẠI: giá phòng tối đa 100 triệu một tháng, là quy tắc ngoài SRS để chặn gõ thừa số 0. Code đang dùng, SRS chưa ghi.

## 01/01/2027 09:10, tự quyết: xử lý xoay máy bằng configChanges (Kỳ xem lại được)
- Bỏ lớp ScreenRotation (khóa xoay 3,5 giây), khai báo configChanges cho 7 Activity trong Manifest. Lý do: ít code hơn, hết 3 lỗi Minor M2-05, M2-06, M2-07, app không có layout riêng cho màn hình ngang. Mọi form sau theo mẫu này.

## 01/01/2027 10:30, Kỳ yêu cầu: dùng GRAPHIFY (bản đầy đủ ở tin cmsg_017rKhN89cxprW1ZeWDVwzWuTjM2os6EsocWBziBhWixxs)
1. Chỉ cài package `graphifyy`. Lần dựng đầu: ước lượng trước, CHỜ KỲ đồng ý mới chạy.
2. Sau mỗi commit PASS review: `graphify --update`, không dựng lại từ đầu. Đồ thị cũ hơn commit mới nhất thì update trước khi dùng để review.
3. Tra bằng `graphify query ... --budget 2000`, `path`, `explain` thay vì mở cả file. Kết luận quan trọng phải mở file gốc xác nhận, ghi kèm source_location.
4. Reviewer thêm mục J (Truy vết): node mồ côi là lỗi Major. FR của module chưa tới lượt thì tính là "chưa làm tới" (cách hiểu của coordinator).
5. graphify-out/ vào .gitignore, chỉ commit GRAPH_REPORT.md vào docs/ ở mỗi mốc lớn. Quá 500 file thì dừng hỏi Kỳ.
6. Đồ thị dựng xong lúc 10:41 từ commit 3bcecb6. Cách tra và cập nhật: graphify/README.md. KHÔNG chạy thẳng `graphify --update` (graphify không đọc XML, lệnh đó làm mất phần nối truy vết), dùng graph.py prepare rồi finish. Cập nhật lại SRS hoặc UML tốn khoảng 130.000 token mỗi lần, nên gom nhiều lần sửa.

## 01/01/2027 10:55, Kỳ yêu cầu: THIẾT KẾ GIAO DIỆN trước khi code màn hình mới (bản đầy đủ ở tin cmsg_017rKhN89cxprW1ZeWDVwzWuTtRK8ekPUP7KmVHUSuDR4z)
1. Bước 1: 3 hướng phong cách, CHỜ KỲ chọn. Bước 2: DESIGN.md và themes, colors, dimens, styles, strings. Bước 3: làm lại các màn đã có, chỉ đổi phần hiển thị, không đổi logic hay CSDL. Bước 4: ảnh trước/sau, chạy lại toàn bộ test, Reviewer chấm mục K (Thẩm mỹ), tối đa 2 vòng sửa, gửi Kỳ bộ ảnh.
2. Màn hình mới nào cũng theo DESIGN.md. Lệch design system là lỗi Major. MD04 trở đi chờ xong Bước 2.
3. Thread thiết kế và áp dụng thiết kế chạy effort HIGH. Ưu tiên: luật project > android-design-guidelines > impeccable > taste.
4. Tiết kiệm: đã dùng 45% giới hạn tuần. Làm kỹ dashboard chủ trọ, danh sách phòng, thẻ hóa đơn; màn khác chỉ áp design system.

## 01/01/2027 11:12, tự duyệt MD03 (0 Blocker, 0 Major, 3 Minor, Kỳ xem lại được)
- Bằng chứng: JUnit 70/70, lint 0 lỗi, máy ảo Android 7 đạt 59/59, Reviewer chạy lại khớp. Chưa chạy trên laptop, điện thoại thật, Android 15 trở lên, TalkBack thật.
- Người đang đứng tên hợp đồng không chuyển phòng được, phải đổi người đại diện trước: giữ, sẽ ghi vào FR11.2.
- Tự quyết: chặn ngày rời ở tương lai (M3-01), sẽ ghi vào KT4. Lý do: nhận ngày tương lai thì app coi người đó đã rời ngay dù còn ở.
- Gom sửa SRS và UML (FR11.2, KT4, FR68, trần giá phòng, 8 mục lệch UML của MD03, MH06 dùng ConfirmDeleteDialog ở UML dòng 1237) vào MỘT lần sau khi Kỳ chọn hướng thiết kế, vì mỗi lần cập nhật đồ thị tốn khoảng 130.000 token mỗi file.

## 01/01/2027 11:13, Kỳ chọn hướng thiết kế C "Dãy phòng"
- Xanh lá, font Be Vietnam Pro, trang chính vẽ 2 dãy trọ với 20 cửa theo trạng thái thật. Trang chính hiện thêm so với FR68, sẽ bổ sung SRS theo DESIGN.md. Nhánh: feature/giao-dien-ky, tách từ feature/nguoi-thue-ky.

## 01/01/2027 11:26, Bước 2 thiết kế xong: DESIGN.md (commit 6aef63b, nhánh feature/giao-dien-ky)
- File: DESIGN.md ở gốc repo, bản sao THIET-KE/DESIGN.md. Có bản tối. Log: THIET-KE/log/buoc-2.txt (build đạt, JUnit 70/70, lint 0 lỗi).
- Nhãn hóa đơn: "Nợ" = chưa đóng đủ, còn trong hạn; "Quá hạn" = chưa đóng đủ, đã qua hạn đóng (FR63.1); "Đã thu" = còn lại 0đ. CHỜ KỲ xem lại.
- Trang chính ghi "Khách nợ quá hạn" thay "Khách còn nợ" trong ảnh hướng C, vì FR68 chỉ cộng hóa đơn đã qua hạn. CHỜ KỲ xem lại.

## 01/01/2027 12:35, Bước 3 thiết kế xong: làm lại các màn đã có (commit e81f3f4, nhánh feature/giao-dien-ky)
- Bằng chứng: JUnit 71/71, lint 0 lỗi, máy ảo Android 7 đạt 60/60 trong một lượt. Ảnh và log ở THIET-KE/. Chưa chạy trên điện thoại thật và Android 15 trở lên. Chưa review.
- Tự chọn, Kỳ xem lại được: tài khoản (đổi mật khẩu, đăng xuất) nằm cuối trang chính thay vì hình tròn góc trên; thẻ phòng chỉ ghi số tiền, bỏ chữ "/tháng" cho vừa máy nhỏ; màn đăng nhập không tự bật bàn phím.
- Nhãn hợp đồng: "Sắp hết hạn", "Hết hạn". "Quá hạn" chỉ dùng cho hóa đơn.

## 01/01/2027 12:56, Kỳ trả lời 4 câu: đồng ý hết
1. Nhãn "Nợ" là chưa đóng đủ nhưng còn hạn, "Quá hạn" là đã trễ hạn đóng.
2. Trang chính ghi "Khách nợ quá hạn".
3. Giữ trần giá phòng 100 triệu một tháng, ghi vào SRS (KT5). MD04 dùng cùng mức cho giá thuê.
4. Class hỗ trợ dùng chung không gắn FR (BackgroundTask, FormErrors, FormatUtils, InputException, StateException, TextChangeWatcher, UiText, DateField) được miễn lỗi Major ở mục J.

## 01/01/2027 13:29, thiết kế: sửa xong review vòng 1 (commit cc04f0e, nhánh feature/giao-dien-ky)
- Sửa GD-01 đến GD-05, GD-07 đến GD-09; GD-06 chờ MD13. JUnit 74/74, lint 0 lỗi, máy ảo Android 7 60/60 trong một lượt. Chưa chấm lại.
- Thêm ngoài danh sách: nút hình ở tên dãy đổi sang màu xanh cho đúng ảnh hướng C. Các chỗ còn lệch ảnh ghi đủ ở THIET-KE/soi-man-hinh.md, Kỳ xem lại được.

## 01/01/2027 15:20, tự duyệt giao diện mới (cc04f0e) và MD04 (4a406ec), 0 Blocker, 0 Major, Kỳ xem lại được
- Giá thuê đang áp dụng mà chưa lên hóa đơn thì chỉ sửa được số tiền, chưa đổi tiếp sang tháng mới. M4-04 và M4-07 (dời tháng đổi giá khi chọn nhầm) làm cùng MD07.
- MD05 và MD06 code chung một thread, chấm chung một lần để tiết kiệm token.
- 01/01/2027 18:03: MD05, MD06 PASS ở 0e993c4 (0 Blocker, 0 Major, 7 Minor). Giữ mốc nhắc ngày chốt (1–15 nhắc tháng trước, 16–28 nhắc tháng đó) và luật chốt lần lượt từng tháng; ORCHESTRATOR tự quyết theo Reviewer, chờ báo Kỳ.
- 01/01/2027 20:15: MD07 (hóa đơn) PASS, 0 Blocker, 0 Major, 5 Minor. Lập hóa đơn từng phòng, giữ nguyên; lập hàng loạt hoặc nút "Lưu và sang phòng kế" là chức năng mới, chờ Kỳ quyết.
