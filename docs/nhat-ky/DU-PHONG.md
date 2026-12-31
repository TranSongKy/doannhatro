# DỰ PHÒNG LÀM SAI YÊU CẦU
Kỳ làm trước khi học 2 môn, mới chỉ có đề cương và rubric. Mọi sản phẩm là NHÁP cho tới khi thầy xác nhận.

## Luật cho mọi agent
1. Chỗ nào dựa vào phỏng đoán yêu cầu của thầy thì thêm một dòng vào bảng dưới, không viết như chắc chắn.
2. Mỗi yêu cầu, use case, bảng CSDL, màn hình phải truy vết được bằng mã (FR, NFR, C, S) để khi đổi thì biết sửa ở đâu.
3. Nội dung tách khỏi khuôn: viết theo từng mục nhỏ, để có mẫu của thầy thì xếp lại, không viết lại.
4. Đơn giá, số ngày, hạn, cách tính là giá trị cấu hình, không viết cứng rải rác trong code.
5. Không xóa bản cũ: bản bị thay ghi "ĐÃ HỦY" hoặc giữ trong lịch sử git.
6. Khi có yêu cầu mới: ghi DECISIONS.md, liệt kê chỗ bị ảnh hưởng, sửa theo thứ tự SRS → UML/ERD → code → test → báo cáo, rồi review lại đúng phần đó.
7. Việc dễ phải làm lại (trình bày báo cáo, slide, UML quá chi tiết) làm sau; việc ít đổi (10 chức năng lõi, quy tắc tính tiền, luyện Java/SQLite) làm trước.

## Điều đang phỏng đoán
| Mã | Đang giả định | Hỏi ai | Nếu sai thì sửa gì |
|---|---|---|---|
| P1 | Case giả định được chấp nhận | Thầy Thận, buổi đầu | Hồ sơ case, Chương 1; đổi số liệu case, phần lớn SRS giữ |
| P2 | Dữ liệu thứ cấp thay được khảo sát tại một cơ sở | Thầy Thận | Chương 1, cột Nguồn của SRS; phỏng vấn thêm 1–2 chủ trọ |
| P3 | Một sản phẩm dùng cho cả 2 môn | Cả hai thầy | Tách phần trình bày từng môn |
| P4 | Dàn ý báo cáo mặc định | Mẫu của thầy | Xếp lại mục, giữ nội dung |
| P5 | SQLiteOpenHelper, XML, không thư viện ngoài | Thầy Vĩnh | Tầng database |
| P6 | File Gradle .kts và activity-ktx không bị tính là Kotlin | Thầy Vĩnh | Đổi sang Groovy, bỏ -ktx (rẻ khi project còn trống) |
| P7 | Quy tắc tính tiền C-1a…C-13 đúng thực tế | Chủ trọ thật | Quy tắc trong SRS, hàm tính tiền, JUnit |
| P8 | Ký hiệu UML theo chuẩn chung | Thầy Thận | Vẽ lại sơ đồ |
| P9 | AI được dùng ở mức hiện tại cho cả 2 môn | Cả hai thầy | Cách làm và phần khai báo trong báo cáo |
| P10 | Thầy Thận chấp nhận SRS dạng bảng, câu theo mẫu EARS | Thầy Thận | Xếp lại theo mẫu của thầy, giữ mã |
| P11 | Ba cải tiến CT1–CT3 không bị coi là ngoài đề tài | Cả hai thầy | Bỏ FR của CT, phần lõi không đổi |
| P12 | Phiên bản Android tối thiểu do nhóm chọn được chấp nhận | Thầy Vĩnh; kiểm máy demo | Đổi minSdk, rà lại API |
| P13 | Công tơ không bị thay hoặc quay về 0 (giới hạn của app) | Chủ trọ thật | Thêm thao tác thay công tơ |
