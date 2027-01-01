# PROGRESS
Cập nhật: 01/01/2027. Điều phối: Orchestrator.

## Đang ở đâu
**Hiện tại (01/01/2027 07:12):** Giai đoạn 0. Bước 1 Kỳ đã duyệt; Bước 2 (SOURCES.md) và Bước 3 (SRS.md, 48 FR) tự duyệt theo ủy quyền, Kỳ xem lại được. UML.md và CASE.md PASS review, tự duyệt theo ủy quyền. Kỳ đã trả lời 5 câu (DECISIONS 02:20). Đã thêm cột ngày lập hóa đơn. MD01 (đăng nhập, phân quyền) đã PASS, sửa xong lỗi nhỏ (c3fcc2e). BUILDER đang code MD02 dãy và phòng (feature/day-phong-ky). TEST RUNNER chờ Kỳ liên kết thư mục NhaTroDoAn. File .docx tạm dừng.

| # | Việc | Agent | Trạng thái |
|---|---|---|---|
| GĐ0-1 | Hồ sơ case + mô tả bài toán bằng lời | Analyst & Docs | XONG |
| GĐ0-2 | Nghiên cứu dữ liệu thứ cấp (thay Google Form) | Researcher | Tự duyệt theo ủy quyền, Kỳ xem lại được |
| GĐ0-3 | SRS + bảng truy vết, 3 vai trò | Analyst & Docs | Lần 4: 0 Blocker, 0 Major; tự duyệt, Kỳ xem lại được |
| GĐ0-W | Gộp .docx Chương 1–2 nháp CNPM | Analyst & Docs | Chờ Kỳ duyệt cả 3 bước |
| GĐ1 (4–6) | UML, mockup, luyện giữa kỳ App | Analyst & Docs | Nháp UML làm sớm theo yêu cầu 3 actor; mockup, luyện giữa kỳ từ 26/1/2027 |
| GĐ2 (7–14) | Cài đặt các module | | Chưa làm |
| GĐ3 (15–17) | Usability test, báo cáo, vấn đáp | | Chưa làm |

## Mốc
- 25/1/2027: Kỳ thi BIP, trước đó chỉ làm GĐ0.
- Trước tuần 7: đủ UML + module Phòng chạy được.
- Nộp thầy Thận: xong trước hạn ít nhất 2 ngày.

## Bị chặn / chờ Kỳ
- Mẫu mục lục báo cáo của thầy (chưa có).

## Điểm yếu vấn đáp
Chưa có dữ liệu.

## Git
- Repo: https://github.com/TranSongKy/doannhatro (private)
- Nhánh: `main` (chỉ có LICENSE), `develop` (.gitignore, README, docs/), `feature/phan-tich-ky` (đã push, chưa merge: hồ sơ case đồng bộ, SOURCES, SRS lần 4, UML và ERD)
- Nhánh hiện tại: tài liệu `feature/phan-tich-ky`, code `feature/dang-nhap-phan-quyen-ky`
- `feature/khung-project-ky`: khung project Android Studio, Gradle Groovy (31f9e71), chưa merge
- `feature/dang-nhap-phan-quyen-ky`: MD01 (c3fcc2e), PASS review, chưa merge, tách từ khung project; module sau tách từ đây
- Laptop: NhaTroDoAn đã nối GitHub, đang ở nhánh `feature/khung-project-ky`; bản sao lưu là NhaTroDoAn-backup
- PR đang mở: PR #2 (`develop` → `main`), để mở tới khi xong GĐ0 rồi hỏi Kỳ merge và gắn tag v0.1-phan-tich. Đã merge: PR #1 (Bước 1 GĐ0) vào `develop`
- Tag gần nhất: chưa có
