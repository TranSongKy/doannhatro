# PROGRESS
Cập nhật: 01/01/2027. Điều phối: Orchestrator.

## Đang ở đâu
Giai đoạn 0: Bước 1 XONG (review 3 lần, Kỳ duyệt 01/01/2027). Repo đã khởi tạo, tài liệu Bước 1 đang vào develop. Đang làm: Bước 2 (Google Form), review lần 1 PASS_WITH_FIXES (0 Blocker, 5 Major, 7 Minor), vòng sửa 1/3 đã xong, review lần 2 PASS_WITH_FIXES (1 Major, 2 Minor), vòng sửa 2/3 xong, review lần 3 PASS, KỲ ĐÃ DUYỆT. Đang: Git Manager nối NhaTroDoAn với GitHub rồi commit Bước 2; Prompt Engineer soạn prompt Bước 3 (SRS). CẬP NHẬT 01/01/2027: Bước 2 cũ (Google Form) ĐÃ HỦY, Bước 2 mới = nghiên cứu dữ liệu thứ cấp, RESEARCHER xong (SOURCES.md, 38 nguồn), review lần 1 PASS_WITH_FIXES (1 Major, 6 Minor), đã sửa vòng 1/3, review lần 2 PASS, đã tự duyệt. Đã chọn 3 cải tiến CT1–CT3 từ đối thủ (SOURCES.md mục 7). SRS lần 1 đã đăng (83 FR, 12 NFR, 16 Q), review lần 1 PASS_WITH_FIXES (5 Major, 9 Minor), lần 3 PASS, đã tự duyệt, bản sạch ở SRS.md. ANALYST đang gộp BaoCao_CNPM_Chuong1-2_nhap.docx, Git Manager commit Bước 2, 3. NhaTroDoAn đã nối GitHub, khung project ở feature/khung-project-ky, chưa build. Chờ Kỳ: "ok" cho build thử, và chọn đổi .kts sang Groovy + bỏ activity-ktx (khuyên đổi).

| # | Việc | Agent | Trạng thái |
|---|---|---|---|
| GĐ0-1 | Hồ sơ case + mô tả bài toán bằng lời | Analyst & Docs | XONG |
| GĐ0-2 | Google Form 12–15 câu + caption | Analyst & Docs | Đang làm |
| GĐ0-3 | SRS rút gọn + bảng truy vết | Analyst & Docs | Chưa làm |
| GĐ0-W | Gộp .docx Chương 1–2 nháp CNPM | Analyst & Docs | Chờ Kỳ duyệt cả 3 bước |
| GĐ1 (4–6) | UML, mockup, luyện giữa kỳ App | | Chưa làm, từ 26/1/2027 |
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
- Nhánh: `main` (chỉ có LICENSE), `develop` (.gitignore, README, docs/), `feature/phan-tich-ky` (Bước 1 đã merge; Bước 2 nguồn thứ cấp và Bước 3 SRS chưa merge)
- Nhánh hiện tại: `feature/phan-tich-ky`
- `feature/khung-project-ky`: khung project Android Studio, chưa merge
- Laptop: NhaTroDoAn đã nối GitHub, đang ở nhánh `feature/khung-project-ky`; bản sao lưu là NhaTroDoAn-backup
- PR đang mở: PR #2 (`develop` → `main`), để mở tới khi xong GĐ0 rồi hỏi Kỳ merge và gắn tag v0.1-phan-tich. Đã merge: PR #1 (Bước 1 GĐ0) vào `develop`
- Tag gần nhất: chưa có
