# PROGRESS
Cập nhật: 01/01/2027. Điều phối: Orchestrator.

## Đang ở đâu
**Hiện tại (01/01/2027 15:20):** Giai đoạn 2, làm phần nền. GĐ0 xong (SRS 48 FR, SOURCES, CASE), SRS và UML khớp code tới MD04 ở 95b69c4.
- MD01 đăng nhập, MD02 dãy và phòng, MD03 người thuê: PASS review (df8e5ea).
- Giao diện hướng C: đã làm lại mọi màn có sẵn, sửa vòng 1 xong (cc04f0e), REVIEWER: PASS.
- MD04 hợp đồng: PASS review (4a406ec, feature/hop-dong-ky, 103 unit test, 88 test máy ảo).
- Đang làm: BUILDER code MD05 bảng giá và MD06 chốt điện nước (feature/dien-nuoc-ky).
- Kế tiếp: MD07 hóa đơn (kèm M4-04, M4-07).
- TEST RUNNER chờ Kỳ liên kết thư mục NhaTroDoAn; test chạy trên máy ảo cloud. File .docx tạm dừng.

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
- `develop` (01/01/2027): tài liệu, khung project, MD01 đến MD07, giao diện mới. Build debug và 186 unit test qua trên cloud sau khi gộp; chưa chạy lại test máy ảo trên bản gộp.
- `main`: như `develop` nhưng mới tới MD06, chưa có MD07; merge tiếp phải hỏi Kỳ
- Đã gộp, còn giữ nhánh: `feature/phan-tich-ky`, `khung-project-ky`, `dang-nhap-phan-quyen-ky`, `day-phong-ky`, `nguoi-thue-ky`, `giao-dien-ky`, `hop-dong-ky`, `dien-nuoc-ky`, `hoa-don-ky`
- Nhánh chưa gộp: không có
- Laptop: NhaTroDoAn còn ở nhánh `feature/khung-project-ky`, cần fetch rồi chuyển sang `develop`; bản sao lưu là NhaTroDoAn-backup
- PR đang mở: không. Đã merge: PR #1 (Bước 1 GĐ0 vào `develop`), PR #2 (`develop` vào `main`)
- Tag gần nhất: chưa có
