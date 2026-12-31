# SRS RÚT GỌN – Ứng dụng Android quản lý nhà trọ

> Giai đoạn 0, Bước 3. **Bản lần 3, ngày 01/01/2027**, đã sửa theo review lần 1 và lần 2 (S3-01 đến S3-15), chờ REVIEWER chấm.
> Đây là bản thống nhất duy nhất, thay mọi tin SRS đã đăng trong thread. Bản làm việc, chưa phải bản nộp.
> Mọi nội dung là NHÁP cho tới khi thầy xác nhận, xem DU-PHONG.md.

## 1. Mở đầu

- **Phạm vi:** ứng dụng Android quản lý nhà trọ, chạy offline, miễn phí. Gồm 10 chức năng lõi (CN1–CN10) cùng 3 cải tiến (CT1–CT3) và nhóm "Làm sau" (LS) làm khi phần lõi đã chạy ổn.
- **Actor duy nhất:** Chủ trọ. "Khách" là người thuê, không dùng ứng dụng.
- **Mã:** FR là yêu cầu chức năng, NFR là phi chức năng, RB là ràng buộc, KT là điều kiện nhập liệu, QT là quy ước tính. Mã đã cấp không dùng lại. Yêu cầu thêm sau lấy số tiếp theo, nên số trong một nhóm có thể không liền nhau.
- **[Q-xx]:** quy tắc nghiệp vụ mới, đã chốt tạm, xem mục 8.
- **Nguồn:** "Case" là hồ sơ case giả định Bước 1 (mục, KK, C). "TC [Sxx]" là nguồn thứ cấp, "ĐT [Sxx]" là đối thủ, cả hai theo SOURCES.md. Nhóm không tự khảo sát.
- **Giả định (DU-PHONG.md):** mọi FR có nguồn C-xx hoặc có nhãn [Q-xx] liên quan đến tiền đều theo P7. Mọi FR của CT1–CT3 theo P11.
- **Ưu tiên:** Cao = thiếu thì không đi hết vòng phòng, hợp đồng, chốt số, hóa đơn, thu tiền, hoặc sai tiền, mất dữ liệu. TB = thuộc chức năng lõi nhưng làm sau được. Thấp = chỉ tiện hơn. CT = cải tiến, làm sau khi CN1–CN10 chạy ổn. LS = làm sau cùng, thiếu thì đã có cách làm tay.
- **Kiểm chứng (KC):** T = test, D = chạy thử cho xem, I = xem trực tiếp, A = tính toán. Mã sau dấu hai chấm là ca dùng làm đáp án, xem mục 9.

### Quy ước tính

| Mã | Quy ước |
|---|---|
| QT1 | Một kỳ là một tháng. Kỳ đầu là tháng có ngày bắt đầu hợp đồng, kỳ cuối là tháng có ngày trả phòng. |
| QT2 | Ngày trả phòng là ngày hợp đồng kết thúc thật, kể cả khi chỉ đổi cách thu. |
| QT3 | Tiền phòng theo ngày = giá thuê của tháng × số ngày ÷ số ngày thực tế của tháng, làm tròn đến nghìn gần nhất, từ 500đ thì lên. |
| QT4 | Số ngày ở tính cả ngày vào và ngày trả phòng. Số ngày còn lại tính từ ngày liền sau ngày trả phòng đến hết tháng. |
| QT5 | Khoản giảm = số nhỏ hơn giữa tiền phòng những ngày còn lại và phần chưa trả của hóa đơn. |
| QT6 | Số cần hoàn của hóa đơn = tiền phòng những ngày còn lại (nếu có) + đã thanh toán − tổng tiền, thấp nhất là 0đ. |
| QT7 | Số cần hoàn còn lại của hợp đồng = tổng số cần hoàn − các lần cấn trừ. |
| QT8 | Tiền cọc còn lại = tiền cọc của hợp đồng − các lần trừ vào cọc. |

## 2. Yêu cầu chức năng

### CN1. Đăng nhập

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC |
|---|---|---|---|---|
| FR01 | Khi được mở mà chưa có tài khoản nào, hệ thống phải hiện màn hình tạo tài khoản gồm tên đăng nhập và mật khẩu. [Q-11] | Cao | Case: mục 5 | T: S6 |
| FR86 | Trong khi hiện màn hình tạo tài khoản, hệ thống phải hiện lời báo rằng quên mật khẩu thì không lấy lại được. [Q-11] | TB | Case: mục 5 | I |
| FR02 | Trong khi đã có tài khoản mà chủ trọ chưa đăng nhập thành công, hệ thống phải chỉ hiện màn hình đăng nhập. | Cao | Case: mục 5 | T |
| FR03 | Nếu tên đăng nhập hoặc mật khẩu sai, thì hệ thống phải từ chối đăng nhập kèm thông báo lỗi. | Cao | Case: mục 5 | T |

### CN2. Dãy và phòng

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC |
|---|---|---|---|---|
| FR04 | Khi chủ trọ thêm hoặc sửa dãy, hệ thống phải lưu tên dãy. | Cao | Case: mục 1, 5 | T |
| FR05 | Khi chủ trọ thêm hoặc sửa phòng, hệ thống phải lưu mã phòng, dãy và giá niêm yết. | Cao | Case: mục 5, C-5 | T |
| FR06 | Hệ thống phải chỉ cho phép xóa dãy không còn phòng nào. [Q-10] | Cao | Case: mục 5 | T: S5 |
| FR07 | Hệ thống phải chỉ cho phép xóa phòng chưa từng có hợp đồng, chưa có sự cố và chưa có người thuê gắn với phòng. [Q-10] | Cao | Case: mục 5 | T: S5 |
| FR08 | Khi chủ trọ tìm kiếm, hệ thống phải liệt kê các dãy và phòng khớp với tên dãy, mã phòng hoặc trạng thái đã nhập. | TB | Case: mục 5, KK5 | T |
| FR09 | Hệ thống phải tự đặt trạng thái phòng là "đang thuê" khi có hợp đồng còn hiệu lực, là "trống" khi không có hợp đồng còn hiệu lực và không bảo trì. | Cao | Case: C-8; ĐT [S34] | T |
| FR10 | Hệ thống phải chỉ cho phép bật hoặc tắt trạng thái "bảo trì" ở phòng không có hợp đồng còn hiệu lực. | TB | Case: C-8 | T |

### CN3. Người thuê

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC |
|---|---|---|---|---|
| FR11 | Khi chủ trọ thêm hoặc sửa người thuê, hệ thống phải lưu họ tên, số điện thoại, số giấy tờ tùy thân, phòng ở và ngày vào. | Cao | Case: mục 5, KK5 | T |
| FR12 | Hệ thống phải chỉ cho phép xóa người thuê chưa từng đứng tên hợp đồng. [Q-10] | Cao | Case: mục 5 | T |
| FR13 | Khi chủ trọ tìm kiếm, hệ thống phải liệt kê người thuê khớp với tên, số điện thoại hoặc phòng đã nhập. | TB | Case: KK5 | T |
| FR14 | Hệ thống phải xếp người chưa có ngày rời vào nhóm "đang ở", người có ngày rời vào nhóm "đã rời". | TB | Case: C-13 | T |
| FR15 | Hệ thống phải chỉ cho phép ghi ngày rời riêng cho người không đứng tên hợp đồng còn hiệu lực. [Q-08] | TB | Case: C-13 | T: S3 |

### CN4. Hợp đồng

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC |
|---|---|---|---|---|
| FR16 | Khi chủ trọ lập hợp đồng, hệ thống phải lưu phòng, người đại diện, ngày bắt đầu, ngày kết thúc, giá thuê, cách thu (trả trước/trả sau), tiền cọc, số xe và chỉ số điện nước ban đầu. | Cao | Case: mục 5, C-4; TC [S24] | T |
| FR17 | Nếu phòng được chọn không ở trạng thái "trống", thì hệ thống phải từ chối lập hợp đồng. | Cao | Case: C-8 | T |
| FR18 | Khi chủ trọ chọn phòng để lập hợp đồng, hệ thống phải điền sẵn giá thuê bằng giá niêm yết. | Thấp | Case: C-5 | T |
| FR19 | Hệ thống phải liệt kê hợp đồng còn hiệu lực có ngày kết thúc cách ngày hiện tại từ 0 đến 30 ngày là "sắp hết hạn". | TB | Case: KK3; ĐT [S34] | T |
| FR20 | Trong khi hợp đồng đã qua ngày kết thúc mà chủ trọ chưa kết thúc, hệ thống phải giữ hợp đồng còn hiệu lực với nhãn "quá hạn". | Cao | Case: C-7 | T: T5 |
| FR21 | Khi chủ trọ gia hạn, hệ thống phải cập nhật ngày kết thúc trên chính hợp đồng đang có. | TB | Case: C-6; ĐT [S34] | T |
| FR22 | Khi chủ trọ đổi giá thuê, hệ thống phải lưu giá mới kèm tháng bắt đầu áp dụng. | Cao | Case: C-12 | T: T14 |
| FR23 | Nếu tháng áp dụng đã có hóa đơn tiền phòng, hoặc còn một lần đổi giá chưa dùng trên hóa đơn nào, thì hệ thống phải từ chối ghi thêm lần đổi giá. Lần đổi giá chưa dùng vẫn sửa được. | Cao | Case: C-12 | T |
| FR24 | Khi chủ trọ sửa số xe của hợp đồng, hệ thống phải áp dụng số xe mới cho các hóa đơn lập sau đó. [Q-07] | TB | Case: mục 5 | T |
| FR25 | Khi chủ trọ đổi người đại diện, hệ thống phải thay người đại diện trên hợp đồng đang có bằng một người đang ở phòng đó. [Q-08] | TB | Case: mục 1, quy định 3 | T: S3 |
| FR26 | Nếu chủ trọ sửa cách thu của hợp đồng đã lưu, thì hệ thống phải từ chối. | Cao | Case: C-1c | T |
| FR27 | Hệ thống phải chỉ cho phép kết thúc hợp đồng đã có hóa đơn cuối và đã chọn lý do "khách trả phòng" hoặc "đổi cách thu". | Cao | Case: C-9, C-13 | T |
| FR28 | Khi và chỉ khi hợp đồng kết thúc với lý do "khách trả phòng", hệ thống phải ghi ngày rời bằng ngày trả phòng cho mọi người đang ở phòng đó có ngày vào trước ngày trả phòng. | Cao | Case: C-13 | T: T3, T11 |
| FR30 | Hệ thống phải chỉ cho phép xóa hợp đồng chưa có thanh toán, chưa có hóa đơn theo kỳ và chưa có hóa đơn cuối. [Q-09] | TB | Case: mục 5 | T |
| FR93 | Khi một hợp đồng bị xóa, hệ thống phải xóa kèm hóa đơn nhận phòng của hợp đồng đó. [Q-09] | TB | Case: C-1a | T |
| FR31 | Khi chủ trọ tra cứu một phòng, hệ thống phải liệt kê mọi hợp đồng của phòng đó, kể cả hợp đồng đã kết thúc. | TB | Case: mục 5 | T |

### CN5. Bảng giá dịch vụ

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC |
|---|---|---|---|---|
| FR32 | Khi chủ trọ sửa bảng giá, hệ thống phải lưu đơn giá điện, nước, internet, rác và gửi xe. | Cao | Case: mục 1, 5; TC [S28] | T |
| FR33 | Khi đơn giá thay đổi, hệ thống phải giữ nguyên đơn giá trên các hóa đơn đã lưu. | Cao | Case: mục 5; ĐT [S44] | T |

> "Đơn giá điện 2.400đ/kWh là số giả định để minh họa cách tính, không phải mức giá được phép thu. Mức này có thể cao hơn giá bình quân trên hóa đơn điện lực nếu chủ trọ đã kê khai đủ người thuê. Khi dùng thật, chủ trọ phải cấu hình đơn giá sao cho tổng tiền điện thu không vượt hóa đơn của điện lực."

### CN6. Chốt điện nước

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC |
|---|---|---|---|---|
| FR34 | Khi chủ trọ chọn một kỳ, hệ thống phải liệt kê các phòng có hợp đồng trong kỳ đó mà chưa chốt chỉ số. | TB | Case: KK4; ĐT [S34] | T |
| FR35 | Khi chủ trọ chốt chỉ số, hệ thống phải lưu chỉ số điện và nước mới theo hợp đồng và kỳ. | Cao | Case: mục 5, C-4 | T |
| FR36 | Hệ thống phải tự lấy chỉ số cũ từ chỉ số ban đầu ở kỳ đầu, từ kỳ liền trước của cùng hợp đồng ở các kỳ sau. | Cao | Case: C-4, KK1 | T: T2 |
| FR37 | Nếu việc lưu làm chỉ số mới nhỏ hơn chỉ số cũ ở bất kỳ kỳ nào của hợp đồng, thì hệ thống phải từ chối lưu kèm thông báo nêu chỉ số cũ. Giả định công tơ không bị thay hoặc quay về 0 (P13). | Cao | Case: mục 5, KK1 | T |
| FR38 | Hệ thống phải chỉ cho phép sửa chỉ số mới của một kỳ khi chỉ số đó chưa được hóa đơn khác dùng làm chỉ số cũ. [Q-01] | Cao | Case: KK1 | T: S2 |
| FR92 | Hệ thống phải chỉ cho phép sửa chỉ số ban đầu khi hợp đồng có tối đa một hóa đơn có tiền điện nước. [Q-01] | Cao | Case: KK1, C-4 | T: M1, M5 |

### CN7. Hóa đơn

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC |
|---|---|---|---|---|
| FR40 | Khi chủ trọ lập hóa đơn theo kỳ, hệ thống phải tạo hóa đơn gồm các dòng tiền phòng, điện, nước, internet, rác, gửi xe, có tổng bằng tổng các dòng. | Cao | Case: mục 5, KK1, KK4 | T: T1 |
| FR84 | Hệ thống phải ghi mỗi dòng hóa đơn thuộc đúng một loại khoản: tiền phòng, điện, nước, internet, rác hoặc gửi xe. | Cao | Case: mục 5, KK1 | T |
| FR41 | Hệ thống phải ghi mỗi hóa đơn thuộc đúng một loại: nhận phòng, theo kỳ hoặc cuối. | Cao | Case: C-1a, C-10 | T |
| FR42 | Hệ thống phải chỉ cho phép lập hóa đơn theo kỳ hoặc hóa đơn cuối cho kỳ chưa có hóa đơn của hợp đồng, sau khi mọi kỳ trước đã có hóa đơn. [Q-05] | Cao | Case: mục 5, C-4 | T: T12, T15 |
| FR99 | Nếu ngày hiện tại còn trước ngày 1 của tháng liền sau kỳ, thì hệ thống phải từ chối lập hóa đơn theo kỳ của kỳ đó. [Q-05] | Cao | Case: mục 1 quy định 2, mục 5 | T: M4 |
| FR43 | Hệ thống phải tính tiền điện và tiền nước, mỗi khoản bằng (chỉ số mới − chỉ số cũ) × đơn giá. | Cao | Case: mục 5, KK1 | T: T1, T7 |
| FR44 | Hệ thống phải tính trọn tháng tiền internet, rác theo phòng và tiền gửi xe theo số xe, kể cả tháng khách ở không trọn. | Cao | Case: C-3 | T: T8, T12 |
| FR45 | Hệ thống phải lấy tiền phòng của tháng thuộc kỳ nếu trả sau, của tháng kế tiếp nếu trả trước; riêng hóa đơn cuối của hợp đồng trả trước không có tiền phòng. | Cao | Case: mục 1 quy định 2, mục 5 | T: T7, T10, T15 |
| FR46 | Khi tính tiền phòng của một tháng, hệ thống phải dùng giá thuê có hiệu lực ở tháng đó theo hợp đồng. | Cao | Case: C-5, C-12 | T: T4, T14 |
| FR47 | Khi khách vào giữa tháng, hoặc khách trả sau trả phòng giữa tháng, hệ thống phải tính tiền phòng tháng đó theo số ngày ở (QT3, QT4). | Cao | Case: C-2a, C-2b; ĐT [S34][S44] | T: T2, T3, T9, T12 |
| FR48 | Trong khi hóa đơn có tiền phòng tính theo ngày chưa được lưu, hệ thống phải cho phép chủ trọ sửa số tiền phòng đó. | TB | Case: mục 1 quy định 4 | T |
| FR49 | Khi hợp đồng trả trước được lưu, hệ thống phải lập một hóa đơn nhận phòng chỉ gồm tiền phòng của tháng có ngày bắt đầu. | Cao | Case: C-1a | T: T7, T11 |
| FR50 | Khi chủ trọ nhập ngày trả phòng và chỉ số cuối, hệ thống phải lập hóa đơn cuối cho kỳ có ngày trả phòng, gồm điện, nước, internet, rác, gửi xe, và có tiền phòng nếu hợp đồng trả sau. | Cao | Case: mục 5, C-9 | T: T3, T8, T9 |
| FR51 | Khi hóa đơn cuối của hợp đồng trả trước được lập với ngày trả phòng trước ngày cuối tháng, hệ thống phải tính tiền phòng những ngày còn lại (QT3, QT4). | Cao | Case: C-1b | T: T8, T10, T15 |
| FR52 | Hệ thống phải chỉ cho phép sửa tiền phòng những ngày còn lại trong khoảng từ 0đ đến tiền phòng đã ghi trên hóa đơn chứa tháng đó. | TB | Case: C-1b | T |
| FR53 | Khi hóa đơn cuối được lưu, hệ thống phải ghi khoản giảm (QT5) vào hóa đơn chứa tiền phòng của tháng trả phòng. | Cao | Case: C-1b | T: T10, T13 |
| FR54 | Hệ thống phải hiện số cần hoàn (QT6) tách riêng với khoản giảm. | Cao | Case: C-1b | T: T8, T13b |
| FR55 | Khi chỉ số đã có trên hóa đơn được sửa, hệ thống phải tính lại hóa đơn đó theo đơn giá đã lưu, giữ nguyên các lần thanh toán. [Q-01] | Cao | Case: KK1 | T: S2, M1 |
| FR94 | Hệ thống phải chỉ cho phép xóa hóa đơn theo kỳ hoặc hóa đơn cuối mới nhất của hợp đồng chưa kết thúc, khi hóa đơn đó chưa có thanh toán và khoản giảm. [Q-17] | Cao | Case: KK1 | T: M3 |
| FR95 | Khi hóa đơn cuối bị xóa, hệ thống phải gỡ ngày trả phòng, chỉ số cuối và tiền phòng những ngày còn lại mà hóa đơn đó đã tạo, kèm khoản giảm tương ứng. [Q-17] | Cao | Case: C-1b, KK1 | T: M3 |
| FR56 | Khi chủ trọ lập hóa đơn, hệ thống phải hiện bản xem trước đủ các dòng trước khi lưu. | TB | Case: mục 5 | D |
| FR57 | Khi chủ trọ chia sẻ hóa đơn, hệ thống phải gửi hóa đơn dạng văn bản hoặc ảnh, theo lựa chọn của chủ trọ, sang ứng dụng nhận như Zalo. | TB | Case: mục 3.2, 5 | D |

### CN8. Thu tiền

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC |
|---|---|---|---|---|
| FR58 | Khi chủ trọ ghi nhận thanh toán, hệ thống phải lưu thêm một lần thanh toán gồm số tiền, ngày trả và hình thức trả cho hóa đơn. | Cao | Case: mục 5 | T: T6 |
| FR59 | Nếu số tiền thanh toán lớn hơn số còn lại của hóa đơn, thì hệ thống phải từ chối lưu. [Q-03] | Cao | Case: mục 5 | T |
| FR60 | Hệ thống phải tính số còn lại của hóa đơn bằng tổng tiền − khoản giảm − các lần thanh toán, thấp nhất là 0đ. | Cao | Case: mục 5, C-1b | T: T13 |
| FR61 | Hệ thống phải xếp hóa đơn là "đã thu đủ" khi còn lại 0đ, "thu một phần" khi còn lại và đã có thanh toán, "chưa thu" ở trường hợp khác. | Cao | Case: mục 5 | T |
| FR62 | Hệ thống phải đặt hạn đóng là ngày 5 của tháng liền sau kỳ với hóa đơn theo kỳ, ngày bắt đầu hợp đồng với hóa đơn nhận phòng, ngày trả phòng với hóa đơn cuối. | Cao | Case: C-10 | T: T6, M4 |
| FR63 | Hệ thống phải liệt kê theo từng hợp đồng, kể cả hợp đồng đã kết thúc, phòng, người đại diện và số còn lại của các hóa đơn đã qua hạn đóng. | Cao | Case: KK2, C-10; TC [S21][S22] | T: T3, T6 |
| FR64 | Trong khi hợp đồng đã có hóa đơn cuối, hệ thống phải cho phép ghi thanh toán bằng hình thức "trừ vào tiền cọc", tối đa bằng tiền cọc còn lại (QT8). | Cao | Case: C-9 | T |
| FR65 | Trong khi hợp đồng còn số cần hoàn, hệ thống phải cho phép ghi thanh toán bằng hình thức "cấn trừ tiền cần hoàn", tối đa bằng số cần hoàn còn lại (QT7). [Q-02] | Cao | Case: C-1b | T: S1 |
| FR66 | Hệ thống phải cho phép xóa một lần thanh toán ở mọi hình thức, trừ thanh toán của hóa đơn đã ghi tiền phòng những ngày còn lại. [Q-04] | Cao | Case: KK2 | T: M2 |
| FR97 | Nếu việc sửa chỉ số, xóa thanh toán hoặc xóa hóa đơn làm số cần hoàn còn lại (QT7) nhỏ hơn 0đ, thì hệ thống phải từ chối. [Q-04] | Cao | Case: C-1b, KK2 | T |

### CN9. Báo cáo

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC |
|---|---|---|---|---|
| FR67 | Hệ thống phải tính doanh thu tháng bằng tổng các lần thanh toán có ngày trả trong tháng, gồm khoản trừ vào tiền cọc, không gồm tiền cọc nhận khi ký và khoản cấn trừ. [Q-02] | Cao | Case: C-11, KK6 | T: T6, S1 |
| FR68 | Khi chủ trọ mở báo cáo, hệ thống phải hiện số phòng trống và tổng nợ, là tổng số còn lại của mọi hóa đơn đã qua hạn đóng, tại thời điểm xem. | TB | Case: mục 5, KK6, C-10 | T |
| FR69 | Khi chủ trọ chọn một năm, hệ thống phải hiện biểu đồ doanh thu 12 tháng của năm đó. | Thấp | Case: KK6 | D |

### CN10. Sự cố

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC |
|---|---|---|---|---|
| FR70 | Khi chủ trọ ghi nhận sự cố, hệ thống phải lưu phòng, mô tả, ngày báo và ảnh nếu có. | TB | Case: mục 5, KK7; ĐT [S34] | T |
| FR71 | Hệ thống phải cho phép chủ trọ đặt trạng thái sự cố là "mới ghi nhận", "đang xử lý" hoặc "đã xử lý". [Q-12] | TB | Case: mục 5, KK7 | T |
| FR72 | Khi chủ trọ chọn phòng hoặc trạng thái, hệ thống phải liệt kê các sự cố khớp, kể cả sự cố đã xử lý. | TB | Case: KK7 | T |

### Dùng chung: kiểm tra nhập liệu (CN1–CN8, CN10, CT1)

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC |
|---|---|---|---|---|
| FR73 | Nếu dữ liệu nhập vi phạm một dòng trong bảng KT, thì hệ thống phải từ chối lưu kèm thông báo nêu trường bị sai. [Q-13] | Cao | Case: KK1 | T: mỗi KT một test |

| Mã | Điều kiện hợp lệ |
|---|---|
| KT1 | Mọi trường nêu trong FR01, FR04, FR05, FR11, FR16, FR35, FR50, FR58, FR70, FR74 phải có giá trị, trừ ảnh sự cố |
| KT2 | Tên dãy và mã phòng không trùng |
| KT3 | Mật khẩu có ít nhất 6 ký tự |
| KT4 | Ngày kết thúc sau ngày bắt đầu; ngày trả phòng không trước ngày bắt đầu; ngày rời không trước ngày vào; ngày trả phòng và ngày trả tiền không sau ngày hiện tại |
| KT5 | Giá phòng, giá thuê, số tiền thanh toán lớn hơn 0; tiền cọc, đơn giá, số xe, chỉ số từ 0 trở lên |
| KT6 | Đủ 5 đơn giá dịch vụ trước khi lập hóa đơn theo kỳ hoặc hóa đơn cuối |
| KT7 | Người đại diện là người đang ở phòng của hợp đồng |
| KT8 | Tổng tiền và tổng kWh trên hóa đơn điện lực lớn hơn 0 |

## 3. Phần làm sau khi CN1–CN10 chạy ổn

Ba nhóm CT1–CT3 là cải tiến học từ đối thủ. Nhóm LS là các tiện ích hiếm dùng, hoãn để phần lõi vừa sức.

### CT1. Kiểm tra tiền điện thu so với hóa đơn điện lực

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC |
|---|---|---|---|---|
| FR74 | Khi chủ trọ nhập hóa đơn điện lực của một kỳ, hệ thống phải lưu tổng tiền và tổng kWh trên hóa đơn đó, mỗi kỳ một bản ghi. | CT | ĐT [S42]; TC [S28] | T |
| FR75 | Khi kỳ đã có hóa đơn điện lực, hệ thống phải hiện "vượt" hoặc "không vượt" kèm chênh lệch = tổng dòng tiền điện trên các hóa đơn đã lập của kỳ, không xét đã trả hay chưa, − tiền hóa đơn điện lực. [Q-16] | CT | ĐT [S42][S46]; TC [S04][S28] | T: E1, E2 |
| FR76 | Khi kỳ đã có hóa đơn điện lực, hệ thống phải hiện đơn giá gợi ý = tiền hóa đơn ÷ kWh trên hóa đơn, làm tròn xuống đồng, kèm chữ "tham khảo cho kỳ sau, kỳ sau vẫn phải kiểm lại". [Q-16] | CT | ĐT [S44][S46] | T: E1, E2 |
| FR77 | Nếu kỳ còn hợp đồng chưa có hóa đơn, thì hệ thống phải hiện "chưa đủ dữ liệu" thay cho kết quả ở FR75 và FR85. | CT | Nhóm đề xuất, cải tiến từ ĐT [S42] | T |
| FR85 | Khi kỳ đã có hóa đơn điện lực, hệ thống phải hiện phần chênh = kWh trên hóa đơn − tổng kWh các phòng, với nhãn "điện dùng chung, chủ trọ dùng hoặc hao hụt" khi từ 0 trở lên, nhãn "lệch ngày chốt hoặc sai số liệu" khi âm. [Q-16] | CT | ĐT [S46] | T: E2 |

Giới hạn: ứng dụng chỉ hiện số, không khẳng định phần kWh chênh được phép thu của người thuê, vì nguồn S28 không nói về điện dùng chung (chưa xác minh). Ứng dụng không tự sửa hóa đơn đã lưu.

### CT2. Hóa đơn tự giải thích

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC |
|---|---|---|---|---|
| FR78 | Khi hiện hoặc chia sẻ hóa đơn, hệ thống phải ghi mức tăng giảm của từng khoản so với hóa đơn kỳ liền trước của cùng hợp đồng. | CT | Nhóm đề xuất, cải tiến từ ĐT [S34][S44]; Case: KK1; TC [S16] | T: E3 |
| FR79 | Nếu đơn giá của một khoản khác kỳ liền trước, thì hệ thống phải ghi cả đơn giá cũ và đơn giá mới. | CT | Nhóm đề xuất, cải tiến từ ĐT [S44] | T |
| FR80 | Nếu tiền phòng tính theo ngày ở, thì hệ thống phải ghi số ngày ở cạnh khoản tiền phòng. | CT | Nhóm đề xuất, cải tiến từ ĐT [S34][S44] | T |
| FR81 | Nếu hợp đồng chưa có hóa đơn kỳ liền trước, thì hệ thống phải bỏ phần so sánh. | CT | Nhóm đề xuất, cải tiến từ ĐT [S44] | T |

### CT3. Việc cần làm

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC |
|---|---|---|---|---|
| FR82 | Khi mở màn tổng quan, hệ thống phải hiện số lượng của 5 loại việc: phòng chưa chốt số, phòng chưa lập hóa đơn, phòng còn nợ, hợp đồng sắp hoặc đã quá hạn, sự cố chưa xử lý xong. | CT | ĐT [S41][S43]; Case: KK2, KK3, KK7 | T |
| FR83 | Khi chủ trọ chọn một loại việc, hệ thống phải mở danh sách tương ứng. | CT | ĐT [S43] | D |

### LS. Làm sau

Hợp đồng nối tiếp là hợp đồng mới được lưu cùng lúc với việc kết thúc hợp đồng cũ vì đổi cách thu. Khi làm nhóm này phải thiết kế thêm cách sửa hợp đồng nối tiếp nhập sai (S3-15), nới FR17, chặn FR30 và FR92 với hợp đồng nối tiếp, trừ tiền cọc đã chuyển ở QT8 và số đã hoàn ở QT7.

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC |
|---|---|---|---|---|
| FR29 | Khi hợp đồng kết thúc với lý do "đổi cách thu", hệ thống phải kết thúc hợp đồng cũ và lưu hợp đồng nối tiếp trong cùng một lần lưu. [Q-06] | LS | Case: C-1c, C-13 | T |
| FR87 | Nếu lý do là "đổi cách thu" mà ngày trả phòng không phải ngày cuối tháng, thì hệ thống phải từ chối kết thúc hợp đồng. [Q-06] | LS | Case: C-1c | T |
| FR88 | Khi lưu hợp đồng nối tiếp, hệ thống phải đặt ngày bắt đầu là ngày 1 của tháng liền sau, giữ nguyên phòng và người đại diện. [Q-06] | LS | Case: C-1c | T |
| FR89 | Khi lưu hợp đồng nối tiếp, hệ thống phải chuyển toàn bộ tiền cọc còn lại (QT8) của hợp đồng cũ thành tiền cọc của hợp đồng nối tiếp. [Q-06] | LS | Case: C-1c, C-9 | T |
| FR90 | Khi lưu hợp đồng nối tiếp, hệ thống phải đặt chỉ số ban đầu bằng chỉ số cuối của hợp đồng cũ. [Q-06] | LS | Case: C-1c, C-4 | T |
| FR91 | Khi chỉ số cuối của hợp đồng cũ được sửa, hệ thống phải cập nhật chỉ số ban đầu của hợp đồng nối tiếp theo chỉ số đó. [Q-01] | LS | Case: KK1, C-4 | T |
| FR98 | Khi chủ trọ mở màn hình lập hợp đồng nối tiếp, hệ thống phải điền sẵn giá thuê đang áp dụng và số xe của hợp đồng cũ. [Q-06] | LS | Case: C-1c | T |
| FR96 | Khi chủ trọ đánh dấu "đã hoàn ngoài ứng dụng", hệ thống phải lưu số tiền, tối đa bằng số cần hoàn còn lại (QT7), và ngày hoàn. [Q-02] | LS | Case: C-1b | T |
| FR39 | Nếu hợp đồng đã có ít nhất một kỳ trước và lượng dùng từ gấp đôi mức bình quân các kỳ trước, thì hệ thống phải hỏi xác nhận trước khi lưu. [Q-15] | LS | ĐT [S40]; Case: KK1 | T |

| Nhóm | Trong lúc chưa có |
|---|---|
| FR29, 87–91, 98: đổi cách thu tự động | Kết thúc hợp đồng vào ngày cuối tháng với lý do "đổi cách thu" (FR27, FR28), rồi lập hợp đồng mới bằng tay từ ngày 1 tháng sau (FR16) |
| FR96: đánh dấu đã hoàn | Chủ trọ tự nhớ khoản đã hoàn, ứng dụng vẫn hiện số cần hoàn |
| FR39: hỏi lại khi lượng dùng gấp đôi | FR37 vẫn chặn số nhỏ hơn số cũ, FR56 cho xem trước hóa đơn |

## 4. Yêu cầu phi chức năng

Các con số tự chọn ở NFR04, 05, 09, 10 theo [Q-14].

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC |
|---|---|---|---|---|
| NFR01 | Trong khi thiết bị ở chế độ máy bay, hệ thống phải lưu và đọc được dữ liệu ở cả 10 chức năng lõi. | Cao | Case: mục tiêu 4; ĐT [S36] | D |
| NFR02 | Hệ thống phải cho kết quả tính tiền lệch 0đ so với đáp án ở 100% các ca tính tiền ở mục 9. | Cao | Case: mục tiêu 2 | T |
| NFR03 | Hệ thống phải giúp người dùng thử chốt số và lập hóa đơn cho 18 phòng trong thời gian không quá 50% so với làm tay, đo trên cùng người và cùng bộ số liệu mẫu. | TB | Case: mục tiêu 1, KK4 | T |
| NFR04 | Khi chủ trọ mở một danh sách, hệ thống phải hiện xong trong tối đa 2 giây, với dữ liệu mẫu 20 phòng và 24 kỳ hóa đơn mỗi phòng, đo trên máy dùng để demo và ghi tên máy vào báo cáo. | TB | Case: KK5 | T |
| NFR05 | Khi ứng dụng bị buộc dừng hoặc máy khởi động lại, hệ thống phải giữ nguyên 100% bản ghi đã báo lưu thành công, thử 10 lần. | Cao | Case: mục tiêu 4 | T |
| NFR06 | Hệ thống phải không lưu mật khẩu ở dạng đọc được. | Cao | Case: mục 5 | I |
| NFR07 | Hệ thống phải hiện 100% nhãn và thông báo của ứng dụng bằng tiếng Việt có dấu. | TB | Case: mục 1 | I |
| NFR08 | Hệ thống phải hiện số tiền theo dạng 2.720.800đ và ngày theo dạng 31/12/2026 trên mọi màn hình. | Thấp | Case: mục 3.2 | I |
| NFR09 | Hệ thống phải có vùng chạm của mọi nút tối thiểu 48 × 48 dp. | TB | Case: mục 1 (chủ trọ 52 tuổi) | I |
| NFR10 | Trong khi cỡ chữ hệ thống đặt ở mức 1,3 lần, hệ thống phải hiện đủ chữ của mọi số tiền và nút, không bị cắt. | TB | Case: mục 1 (chủ trọ 52 tuổi) | I |
| NFR11 | Hệ thống phải chạy hết bộ test case hộp đen với 0 lần tự thoát. | Cao | Case: mục tiêu 2 | T |
| NFR12 | Khi chủ trọ yêu cầu xóa dữ liệu, hệ thống phải hỏi xác nhận trước khi xóa, ở 100% thao tác xóa. | TB | Case: mục 5 | T |

## 5. Ràng buộc và mở rộng

| Mã | Ràng buộc | Ghi chú |
|---|---|---|
| RB01 | Ngôn ngữ Java, IDE Android Studio | Yêu cầu của thầy Vĩnh. Tệp Gradle .kts: P6 |
| RB02 | Giao diện XML, chỉ dùng thư viện AndroidX và Material | P5 |
| RB03 | CSDL SQLite qua SQLiteOpenHelper | P5 |
| RB04 | Chạy offline, một người dùng, dữ liệu trên máy | Phạm vi đã chốt |
| RB05 | Mật khẩu băm SHA-256 kèm salt | Đi với NFR06 |
| RB06 | Miễn phí, không giới hạn tính năng | Kỳ quyết định |
| RB07 | Đơn giá dịch vụ nằm trong CSDL, do chủ trọ sửa (FR32). Hạn đóng ngày 5 và mốc cảnh báo 30 ngày là hằng số đặt ở một chỗ trong code | DU-PHONG, luật 4 |
| RB08 | Phiên bản Android tối thiểu lấy theo khung project và máy demo, chưa chốt số | P12 |

| Mở rộng (không có mã FR) | Ghi chú |
|---|---|
| Sao lưu, khôi phục ra file | Nên xếp đầu, vì mất máy là mất dữ liệu; Chốt Trọ đã có [S36] |
| Thông báo nhắc chốt số, hạn đóng | |
| Xuất báo cáo PDF | |
| Đồng bộ Firebase | |

## 6. Bảng truy vết

| Chức năng | FR | NFR | KK |
|---|---|---|---|
| CN1 Đăng nhập | FR01–03, FR73, FR86 | 01, 06 | Bảo vệ dữ liệu, không gắn KK |
| CN2 Dãy, phòng | FR04–10, FR73 | 01, 04, 12 | KK5 |
| CN3 Người thuê | FR11–15, FR73 | 01, 04, 12 | KK5 |
| CN4 Hợp đồng | FR16–28, FR30–31, FR73, FR93 | 01, 04, 12 | KK3 |
| CN5 Bảng giá | FR32–33, FR73 | 01, 02 | KK1 |
| CN6 Chốt điện nước | FR34–38, FR73, FR92 | 01, 02, 03 | KK1, KK4 |
| CN7 Hóa đơn | FR40–57, FR73, FR84, FR94–95, FR99 | 01, 02, 03, 04, 12 | KK1, KK4 |
| CN8 Thu tiền | FR58–66, FR73, FR97 | 01, 02, 04, 12 | KK2 |
| CN9 Báo cáo | FR67–69 | 01, 02 | KK6 |
| CN10 Sự cố | FR70–72, FR73 | 01, 04 | KK7 |
| CT1 | FR73, FR74–77, FR85 | 02 | KK1 |
| CT2 | FR78–81 | 02 | KK1 |
| CT3 | FR82–83 | 04 | KK2, KK3, KK7, một phần KK4 |
| LS Làm sau | FR29, FR39, FR87–91, FR96, FR98 | 01, 02 | KK1 |

NFR05, 07, 08, 09, 10, 11 áp dụng cho mọi chức năng. Tổng: 99 FR (79 lõi, 11 cải tiến, 9 làm sau), 12 NFR. Không có FR mồ côi, không có chức năng trống.

## 7. Yêu cầu có thể đổi

| Mã | Giả định | Khi nào đổi | Đổi thành gì |
|---|---|---|---|
| FR16, 26, 45, 49 | P7: người thuê chọn trả trước hoặc trả sau | Chủ trọ thật chỉ dùng một cách | Giữ một cách, bỏ hóa đơn nhận phòng nếu chỉ trả sau |
| FR40–42, 47, 99 | P7: kỳ theo tháng dương lịch | Chủ trọ thật tính tròn tháng từ ngày vào | Kỳ bắt đầu từ ngày vào của hợp đồng |
| FR44 | P7: thu trọn internet, rác, xe | Chủ trọ thật chia theo ngày | Dùng QT3 cho 3 khoản này |
| FR43 (nước) | P7: nước tính theo m³ | Chủ trọ thật tính theo đầu người | Số người đang ở × đơn giá |
| FR32 | P7: đúng 5 dịch vụ | Cần thêm khoản như quản lý, thang máy | Danh sách dịch vụ do chủ trọ thêm |
| FR38, 55, 92 | P7: sửa hóa đơn sai chỉ số | Chủ trọ thật bù vào tháng sau | Khóa hóa đơn, thêm dòng điều chỉnh kỳ sau |
| FR37 | P13: công tơ không bị thay | Có thay công tơ | Thêm thao tác thay công tơ |
| FR62 | P7: hạn ngày 5 | Hạn khác | Đổi hằng số (RB07) |
| FR74–83, FR85 | P11: cải tiến không ngoài đề tài | Thầy coi là ngoài đề tài | Bỏ các FR này, giữ FR84 |
| Cột Nguồn | P1, P2 | Thầy không nhận case giả định hoặc dữ liệu thứ cấp | Đổi cột Nguồn, câu yêu cầu giữ |
| Hình thức SRS | P10 | Thầy có mẫu SRS riêng | Xếp lại theo mẫu, giữ mã |

## 8. Quy tắc nghiệp vụ mới

**[TỰ QUYẾT 01/01/2027, Kỳ xem lại được]** cho mọi dòng.

| Q | Đã chốt | Phương án khác | Lý do |
|---|---|---|---|
| Q-01 | Sửa được chỉ số mới nếu chưa có hóa đơn sau dùng nó làm chỉ số cũ; sửa được chỉ số ban đầu khi hợp đồng có tối đa một hóa đơn điện nước. Khi chỉ số cuối của hợp đồng cũ sai mà đã lập hợp đồng mới thì sửa ở cả hai hợp đồng. Hóa đơn tính lại, thanh toán giữ nguyên, phần trả dư thành số cần hoàn. Chỉ số mới đã có hóa đơn sau dùng thì khóa, kỳ sau tự bù, **chỉ đúng khi đơn giá không đổi**; nếu đơn giá đổi, phần lệch hai bên tự thỏa thuận | Khóa mọi hóa đơn đã lưu, bù bằng một dòng điều chỉnh | Không cần loại dòng mới |
| Q-02 | Cấn trừ tiền cần hoàn trong cùng hợp đồng, không tính vào doanh thu. Đánh dấu "đã hoàn ngoài ứng dụng" (FR96) để làm sau | Thu và hoàn riêng, không ghi lại | Giống cách trừ cọc (C-9). Tiền đó đã vào doanh thu lúc khách trả lần đầu |
| Q-03 | Từ chối thanh toán lớn hơn số còn lại. Trả gộp nhiều hóa đơn thì ghi thành nhiều lần | Nhận rồi ghi tiền thừa cho kỳ sau | Không phải theo dõi số dư của khách |
| Q-04 | Xóa được mọi lần thanh toán, kể cả trừ cọc và cấn trừ, trừ 2 trường hợp: hóa đơn đã ghi tiền phòng những ngày còn lại; xóa xong thì số cần hoàn còn lại bị âm | Không cho xóa | Gõ nhầm mà không xóa được thì nợ sai mãi |
| Q-05 | Lập hóa đơn theo đúng thứ tự kỳ, chỉ từ ngày 1 của tháng liền sau. Ngày trả phòng không được nằm trong kỳ đã có hóa đơn | Lập tự do | Chỉ số cũ lấy từ kỳ trước; lập sớm làm sai hạn đóng |
| Q-06 | Phần lõi: đổi cách thu bằng tay. Kết thúc hợp đồng cũ vào ngày cuối tháng với lý do "đổi cách thu", lập ngay hợp đồng mới từ ngày 1 tháng sau. Tiền cọc nhập bằng cọc còn lại của hợp đồng cũ, không thu lại; chỉ số ban đầu nhập bằng chỉ số cuối. Muốn trừ nợ cũ vào cọc thì làm trước khi lập hợp đồng mới | Tự động trong một lần lưu (nhóm LS) | Hiếm gặp, tự động hóa khó giải thích và khó sửa khi nhập sai |
| Q-07 | Lấy số xe trên hợp đồng tại lúc lập hóa đơn | Lập hợp đồng mới khi đổi số xe | Một luật rõ ràng |
| Q-08 | Đổi người đại diện ngay trên hợp đồng. Phải thay người đại diện trước, rồi mới ghi ngày rời cho người cũ | Kết thúc và lập hợp đồng mới | Giữ liền cọc, chỉ số, nợ |
| Q-09 | Xóa được hợp đồng nhập sai khi chưa có thanh toán, hóa đơn theo kỳ, hóa đơn cuối. | Không cho xóa | Sửa được lỗi nhập mà không mất dữ liệu tiền |
| Q-10 | Chỉ xóa dãy không còn phòng; phòng chưa từng có hợp đồng, sự cố, người thuê; người chưa từng đứng tên hợp đồng | Ẩn thay vì xóa | Giữ lịch sử nợ và hợp đồng |
| Q-11 | Mở lần đầu thì tạo tài khoản, chỉ một tài khoản, báo trước là quên mật khẩu thì không lấy lại được | Cài sẵn admin/123456 | Không có mật khẩu mặc định ai cũng biết |
| Q-12 | 3 trạng thái: mới ghi nhận, đang xử lý, đã xử lý | 2 trạng thái: chưa xong, xong | Biết việc nào đã gọi thợ |
| Q-13 | Bảng KT1–KT8 | Chỉ kiểm tra ô trống | Chặn lỗi trước khi ra sai tiền |
| Q-14 | Danh sách tối đa 2 giây, dữ liệu 24 kỳ, đo trên máy demo, thử 10 lần, nút 48 dp, chữ 1,3 lần | Số khác | Đo được bằng máy sẵn có |
| Q-15 | Hỏi lại khi lượng dùng từ gấp đôi mức bình quân, không chặn. Bỏ qua khi chưa có kỳ trước. FR39 thuộc nhóm LS | Bỏ FR39 | Bắt lỗi gõ nhầm sớm |
| Q-16 | So tổng tiền điện đã lập với tiền hóa đơn điện lực. Đơn giá gợi ý chia cho kWh trên hóa đơn. Phần kWh chênh chỉ hiện số | Chia cho kWh các phòng | Chia cho kWh các phòng là dồn điện dùng chung vào giá của người thuê |
| Q-17 | Xóa được hóa đơn theo kỳ hoặc hóa đơn cuối mới nhất của hợp đồng chưa kết thúc, khi chưa có thanh toán và khoản giảm. Xóa hóa đơn cuối thì gỡ luôn những gì nó đã tạo. Hóa đơn nhận phòng sai thì xóa hợp đồng (Q-09) | Chỉ xem trước, không cho xóa | Sửa được sai số xe, tiền phòng thỏa thuận, ngày trả phòng |

**Câu thay cho C-1b ở hồ sơ case Bước 1, mục 5** (cách tính của C-1b không đổi): "Ngoài việc tính lại do sửa chỉ số nhập sai, đây là trường hợp duy nhất được giảm tiền trên hóa đơn đã lưu."

## 9. Ca kiểm tra

Mọi con số là dữ liệu mẫu. T1–T14 theo đề bài ở Bước 1, tin 3/3; T15 theo report lần 3 của Bước 1.

| Ca | Đáp án | FR |
|---|---|---|
| T1 | 2.720.800đ | 40, 43, 44 |
| T2 | 22 ngày: 1.277.000đ | 36, 47 |
| T3 | 871.000đ và 697.000đ, nợ cũ ở hợp đồng cũ | 28, 47, 50, 63 |
| T4 | Theo giá thuê trong hợp đồng | 46 |
| T5 | Vẫn hiệu lực, nhãn quá hạn, vẫn lập hóa đơn | 09, 20, 40 |
| T6 | 3/4 chưa nợ, 6/4 nợ. Khoản trả 4/4 vào doanh thu tháng 4 | 62, 63, 67 |
| T7 | 1.277.000đ, rồi 2.071.000đ | 45, 49 |
| T8 | Hóa đơn cuối 208.000đ, cần hoàn 929.000đ | 45, 51, 54 |
| T9 | 929.000đ + điện nước, dịch vụ | 47, 50 |
| T10 | Trả đủ: hoàn 348.000đ. Chưa trả: còn 929.000đ | 51, 53, 54 |
| T11 | Tháng 3 và tháng 4 mỗi tháng 1.800.000đ, người ở không có ngày rời | 27, 28, 49 |
| T12 | Kỳ 3 đủ tháng; kỳ 4: 60.000đ + dịch vụ trọn tháng | 42, 44, 47 |
| T13 | a: khách còn phải trả 1.350.000đ. b: cần hoàn 358.000đ, còn phải trả 208.000đ | 53, 54, 60 |
| T14 | Trả sau: 1.800.000đ rồi 2.000.000đ. Trả trước: 2.000.000đ cả hai | 22, 45, 46 |
| T15 | Tiền những ngày còn lại 1.742.000đ, tiền phòng tháng 5 còn 58.000đ | 42, 51, 53 |
| S1 | T8 rồi cấn trừ 208.000đ: hóa đơn cuối hết nợ, còn hoàn 721.000đ, doanh thu không tăng. | 65, 67 |
| S2 | B01 nhập 1.432 thay vì 1.342, hóa đơn 2.936.800đ, sửa lại thành 2.720.800đ. Chưa trả: còn 2.720.800đ. Đã trả 2.000.000đ: còn 720.800đ. Đã trả đủ: còn 0đ, cần hoàn 216.000đ. Kỳ 1/2027 đã có hóa đơn: khóa, kỳ 1 tính ít đi 216.000đ nên tổng hai kỳ đúng | 38, 54, 55, 60 |
| S3 | Đổi người đại diện sang 1 trong 2 người ở lại, rồi ghi ngày rời cho người cũ. Hợp đồng, cọc, nợ giữ nguyên | 15, 25 |
| S4 | Đổi trả sau sang trả trước: hóa đơn cuối và kết thúc 31/3 với lý do "đổi cách thu", phòng tạm "trống", người ở vẫn "đang ở". Lập hợp đồng mới từ 1/4, nhập cọc 1.800.000đ và chỉ số ban đầu bằng chỉ số cuối 31/3: phòng lại "đang thuê", hóa đơn nhận phòng tháng 4 là 1.800.000đ | 09, 16, 17, 27, 28, 49, 50 |
| S5 | Phòng đang thuê, phòng từng có hợp đồng, dãy còn phòng: đều bị từ chối xóa | 06, 07 |
| S6 | Hiện màn hình tạo tài khoản | 01 |
| M1 | Chỉ số ban đầu gõ thiếu 100 kWh, đã lập hóa đơn đầu: sửa được, hóa đơn giảm 240.000đ. Nếu khách đã trả đủ thì cần hoàn 240.000đ | 54, 55, 92 |
| M2 | T8, khách trả 100.000đ mà gõ 200.000đ vào hóa đơn cuối: xóa lần đó, ghi lại 100.000đ, còn 108.000đ | 60, 66 |
| M3 | Lập hóa đơn cuối xong, khách đổi ý: xóa hóa đơn cuối, số cần hoàn 929.000đ về 0đ, hợp đồng tiếp tục | 94, 95 |
| M4 | Tối 31/12 lập hóa đơn kỳ 12: bị từ chối. Lập ngày 1/1: hạn đóng 5/1 | 62, 99 |
| M5 | Đổi cách thu xong mới thấy sai chỉ số cuối: sửa chỉ số cuối ở hợp đồng cũ, hóa đơn cuối tính lại. Sửa chỉ số ban đầu ở hợp đồng mới, được khi hợp đồng đó có tối đa một hóa đơn điện nước | 38, 55, 92 |
| E1 | 18 phòng × 92 kWh = 1.656 kWh, thu 3.974.400đ. Hóa đơn 3.674.791đ, 1.656 kWh: vượt 299.609đ, gợi ý 2.219đ, chênh 0 kWh | 75, 76, 85 |
| E2 | Cùng số thu. Hóa đơn 3.976.389đ, 1.778 kWh: không vượt, thấp hơn 1.989đ, gợi ý 2.236đ, chênh 122 kWh | 75, 76, 85 |
| E3 | Điện 80 lên 92 kWh, giá 2.400đ: tăng 28.800đ | 78 |

## 10. Xử lý BACKLOG và câu thay cho Bước 1 (áp dụng lúc gộp Word)

| Mục | Kết quả |
|---|---|
| B1-10 | FR04, 06, 08. Điều kiện xóa: FR06, 07, 12, 30 |
| B1-11 | FR01, FR86 |
| B1-12 | Thay ở mục tiêu 1: "Giảm ít nhất 50% thời gian chốt điện nước và tính tiền cho 18 phòng đang thuê so với làm tay." Thay ở KK4: "Mỗi kỳ chốt số vào ngày 1 mất khoảng 3–4 giờ (số giả định, sẽ đo lại khi dùng thử)". FR34 chỉ liệt kê phòng có hợp đồng |
| B1-13 | Thêm sau mục tiêu: "Mục tiêu 3 được đo bằng bộ dữ liệu mẫu biết trước đáp án, danh sách của ứng dụng phải khớp 100%. Mục tiêu 4 được đo bằng cách bật chế độ máy bay và chạy đủ 10 chức năng." |
| B1-14 | FR71 |
| B1-15 | FR57. Thay: "Chủ trọ xem lại rồi chia sẻ hóa đơn dạng văn bản hoặc ảnh cho người thuê qua Zalo." |
| B1-16 | Thêm vào "Ngoài phạm vi": "chụp và lưu ảnh giấy tờ tùy thân, nhắn tin nhắc nợ". Hai việc này chủ trọ vẫn làm ngoài ứng dụng |
| B1-17 | Thay mục 3.1 bước 1: "Khách liên hệ hỏi phòng. Chủ trọ tra sổ để biết phòng trống và cho khách xem phòng." Mục 3.2 bước 2: "Chủ trọ nhập số liệu vào Excel và tra chỉ số tháng trước để tính lượng tiêu thụ." Mục 7: "10 chức năng lõi: (1) đăng nhập; (2) dãy và phòng; (3) người thuê; (4) hợp đồng; (5) bảng giá dịch vụ; (6) chốt điện nước; (7) hóa đơn; (8) thu tiền; (9) báo cáo; (10) sự cố." |
| B1-22, B1-27 | Q-06. Thêm sau câu về đổi cách thu ở mục 5: "Hợp đồng mới được lập ngay sau khi kết thúc hợp đồng cũ; trong khoảng giữa, phòng tạm hiện là trống. Tiền cọc còn lại được tính là cọc của hợp đồng mới, không thu lại; chỉ số cuối là chỉ số ban đầu của hợp đồng mới." |
| B1-23 | Thay câu cuối quy định 2: "Hóa đơn theo kỳ có hạn đóng là ngày 5. Hợp đồng trả trước có thêm hóa đơn nhận phòng, đến hạn vào ngày bắt đầu hợp đồng. Hóa đơn cuối đến hạn trong ngày trả phòng." |
| B1-24 | Thay mục 3.1 bước 2: "Hai bên thống nhất giá, ngày vào, tiền cọc; người thuê chọn trả tiền phòng trước hoặc sau." |
| B1-25 | QT5, QT6, FR53, FR54. Thêm: "Khoản giảm chỉ là phần trừ được vào số chưa trả, số cần hoàn được ghi riêng." |
| B1-26 | FR15, FR25 |
| Mang sang 1–5 | (1) FR38, 55, 92; (2) FR41; (3) FR65, 67; (4) NFR02 và mục 9; (5) FR44, giữ C-3, chưa có nguồn nên là giả định P7 |
| Hạn đóng (S3-04) | Thay ở mục 5: "Hạn đóng là ngày 5 của tháng liền sau kỳ." |
| Câu về khảo sát | Thay câu "Nhóm sẽ đối chiếu và điều chỉnh theo kết quả khảo sát…": "Nhóm đã đối chiếu quy mô, giá phòng và đơn giá điện nước của cơ sở giả định với dữ liệu thứ cấp có trích dẫn nguồn. Nhóm không tự khảo sát; các số liệu chưa có nguồn công bố được giữ là giả định." |

## 11. Thông tin CSDL cần có (gợi ý cho ERD, chưa phải thiết kế)

- **Hợp đồng:** ngày trả phòng, lý do kết thúc, giá mới, tháng áp dụng.
- **Hóa đơn:** loại hóa đơn, tiền phòng những ngày còn lại, khoản giảm. **Chi tiết hóa đơn:** loại khoản, có ngay từ phần lõi.
- **Thanh toán:** hình thức trả, gồm cả "trừ vào tiền cọc" và "cấn trừ tiền cần hoàn".
- **Người thuê:** ngày rời. **Sự cố:** trạng thái.
- **CT1:** thêm 1 bảng HoaDonDienLuc (kỳ, tổng tiền, tổng kWh), từ 11 thành 12 bảng.
- **Nhóm LS, chỉ khi làm:** liên kết hợp đồng cũ và mới, tiền cọc đã chuyển, lần đã hoàn (số tiền, ngày).

## 12. Giới hạn đã biết

1. Quên mật khẩu thì không lấy lại được.
2. Doanh thu có thể cao hơn tiền thực giữ khi có hoàn tiền, đúng theo C-11.
3. Sai thanh toán ở hóa đơn đã ghi tiền phòng những ngày còn lại: phải xóa hóa đơn cuối trước rồi mới sửa. Hợp đồng đã kết thúc thì không sửa được nữa.
4. Sai chỉ số ban đầu mà đã có từ hai hóa đơn điện nước: phải xóa lần lượt các hóa đơn mới nhất rồi lập lại, hoặc hai bên tự thỏa thuận.
5. Đổi người đại diện không lưu lại người đại diện cũ.
6. Không hỗ trợ thay công tơ (P13).
7. Đổi cách thu bằng tay thì phòng tạm hiện "trống" giữa lúc kết thúc hợp đồng cũ và lúc lưu hợp đồng mới. Nên lập hợp đồng mới ngay.
8. Sau khi đổi cách thu, tiền cọc cũ vẫn hiện ở hợp đồng cũ. Chủ trọ không được trừ cọc đó thêm lần nữa, ứng dụng không chặn.
9. Hoàn tiền mặt xong, ứng dụng vẫn hiện số cần hoàn và vẫn cho cấn trừ. Chủ trọ tự nhớ là đã hoàn.
10. Người vào và rời đúng trong một ngày không được tự ghi ngày rời theo FR28, chủ trọ ghi tay theo FR15.

## 13. Lịch sử

| Bản | Thay đổi |
|---|---|
| Lần 1, 01/01/2027 | 85 FR (74 lõi, 11 cải tiến), 12 NFR, đăng trong thread |
| Lần 2, 01/01/2027 | Sửa S3-01 đến S3-14. Thêm FR86–FR99, KT8 nhập vào bảng chung, thêm QT8, QT9, Q-17. Không bỏ FR nào |
| Lần 3, 01/01/2027 | Sửa S3-15: chuyển 9 FR (29, 39, 87–91, 96, 98) sang nhóm LS. Bỏ QT9, sửa QT7, QT8, FR17, 28, 30, 37, 66, 67, 92, KT1, KT4, KT5, Q-01, 02, 06, 09, 15, ca T11, S1, S4, M5 |
