# SRS RÚT GỌN – Ứng dụng Android quản lý nhà trọ

> Giai đoạn 0, Bước 3. **Bản lần 4, sửa vòng 1, ngày 01/01/2027**, viết lại theo quyết định của Kỳ: phương án A, 3 vai trò, 48 FR, 16 màn hình. Bổ sung ngày lập hóa đơn cùng ngày (mục 17). **Trạng thái:** coordinator tự duyệt 01/01/2027 theo ủy quyền, chờ Kỳ xem lại.
> Đây là bản hiện hành duy nhất. Bản trước khi cắt gộp: SRS-v3-truoc-cat-gop.md.
> Mọi nội dung là NHÁP cho tới khi thầy xác nhận, xem DU-PHONG.md.

**Mục lục** (chỉ mở mục cần dùng: tìm dòng `## <tên mục>`, đọc tới `## ` kế tiếp)

- 1. Mở đầu
- 2. Ma trận phân quyền
- 3. Yêu cầu chức năng (MVP, 48 FR)
- 4. Yêu cầu phi chức năng
- 5. Ràng buộc và mở rộng
- 6. Bảng truy vết
- 7. Yêu cầu có thể đổi
- 8. Quy tắc nghiệp vụ
- 9. Ca kiểm tra
- 10. Danh sách màn hình
- 11. Module trình diễn
- 12. Thông tin CSDL cần có (gợi ý cho ERD, chưa phải thiết kế)
- 13. Giới hạn đã biết
- 14. Làm thêm nếu còn thời gian
- 15. Câu thay cho hồ sơ case Bước 1 (áp dụng khi làm tiếp file Word)
- 16. Mã bản lần 3 đi đâu
- 17. Lịch sử

## 1. Mở đầu

- **Phạm vi:** ứng dụng Android quản lý nhà trọ, chạy offline trên một máy, miễn phí. Bản bắt buộc (MVP) gồm 10 chức năng lõi, phân quyền, phần Admin và phần Người thuê.
- **Làm thêm nếu còn thời gian:** mục 14. Mỗi mục chỉ làm khi Kỳ duyệt riêng.
- **Mã:** FR là yêu cầu chức năng, NFR là phi chức năng, RB là ràng buộc, KT là điều kiện nhập liệu, QT là quy ước tính, Q là quy tắc nghiệp vụ. Mã đã cấp không dùng lại, nên số không liền nhau. FR gộp giữ mã của FR chính.
- **Tiêu chí chấp nhận:** đánh số theo FR, ví dụ FR40.2. Chữ "cũ FR42" chỉ mã ở bản lần 3. Tiêu chí là một phần bắt buộc của FR, thiếu một tiêu chí là FR chưa đạt.
- **Nguồn:** "Case" là hồ sơ case giả định Bước 1 (mục, KK, C). "TC [Sxx]" là nguồn thứ cấp, "ĐT [Sxx]" là đối thủ, cả hai theo SOURCES.md. "Kỳ" là yêu cầu trực tiếp của Kỳ ngày 01/01/2027. Nhóm không tự khảo sát.
- **Giả định (DU-PHONG.md):** mọi quy tắc tiền theo P7.
- **Ưu tiên:** Cao = thiếu thì không đi hết vòng phòng, hợp đồng, chốt số, hóa đơn, thu tiền, hoặc sai tiền, mất dữ liệu, lộ dữ liệu. TB = làm sau được trong MVP.
- **Kiểm chứng (KC):** T = test, D = chạy thử cho xem, I = xem trực tiếp. Mã sau dấu hai chấm là ca ở mục 9.
- **Nhóm:** module trình diễn của FR và các module phải có trước, xem mục 11. Chỉ ghi phụ thuộc, chưa xếp tuần.

### Actor

| Actor | Mô tả | Mục tiêu | Tần suất (giả định) |
|---|---|---|---|
| Admin | Người cài và trông coi ứng dụng. Không thu tiền, không lập hóa đơn | Cấp và khóa tài khoản, giữ dữ liệu, xem ai đã làm gì | Lúc cài đặt, khi có người vào hoặc rời, lúc sao lưu |
| Chủ trọ | Người quản lý nhà trọ, ông Khang trong case | Làm 10 chức năng lõi | Hằng ngày, dồn vào ngày 1 đến 5 |
| Người thuê | Người đang ở hoặc từng ở, có tài khoản | Xem phòng, hợp đồng, hóa đơn, nợ của mình; báo hỏng | Vài lần mỗi tháng |

"Khách" là người thuê. **Người đại diện** là người thuê đang đứng tên hợp đồng. **Người ở ghép** là người ở cùng phòng mà không đứng tên. Một người có thể giữ cả tài khoản Admin và tài khoản Chủ trọ.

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

## 2. Ma trận phân quyền

| Chức năng | Admin | Chủ trọ | Người thuê |
|---|---|---|---|
| CN1 Đăng nhập, đổi mật khẩu của mình | Toàn quyền | Toàn quyền | Toàn quyền |
| CN2 Dãy và phòng | Không | Toàn quyền | Chỉ xem phòng mình đang ở |
| CN3 Người thuê | Chỉ xem họ tên và phòng, để gắn tài khoản | Toàn quyền | Chỉ xem họ tên, ngày vào của mình |
| CN4 Hợp đồng | Không | Toàn quyền | Chỉ xem, nếu là người đại diện |
| CN5 Bảng giá dịch vụ | Không | Toàn quyền | Không (thấy đơn giá trên hóa đơn của mình) |
| CN6 Chỉ số điện nước | Không | Toàn quyền | Chỉ xem trên hóa đơn, nếu là người đại diện |
| CN7 Hóa đơn | Không | Toàn quyền | Chỉ xem, nếu là người đại diện |
| CN8 Thanh toán, nợ | Không | Toàn quyền | Chỉ xem, nếu là người đại diện |
| CN9 Báo cáo | Không | Toàn quyền | Không |
| CN10 Sự cố | Không | Toàn quyền | Gửi mới khi đang ở; chỉ xem sự cố mình gửi |
| Tài khoản: tạo, gán vai trò, gắn người thuê, khóa, đặt lại mật khẩu | Toàn quyền | Không | Không |
| Cấu hình chung | Toàn quyền | Chỉ xem | Không |
| Sao lưu, khôi phục | Toàn quyền | Không | Không |
| Nhật ký hoạt động | Chỉ xem, không vai trò nào sửa hoặc xóa được | Không | Không |

Các mục "làm thêm" (mục 14) khi được duyệt đều thuộc quyền Chủ trọ. Riêng hóa đơn tự giải thích thì người đại diện xem được trên hóa đơn của mình.

## 3. Yêu cầu chức năng (MVP, 48 FR)

### CN1. Đăng nhập và phân quyền

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC | Nhóm |
|---|---|---|---|---|---|
| FR01 | Khi được mở mà chưa có tài khoản nào, hệ thống phải hiện màn hình tạo tài khoản Admin đầu tiên. | Cao | Case: mục 5; Kỳ | T: S6 | MD01 |
| FR02 | Khi người dùng đăng nhập đúng tên và mật khẩu của tài khoản đang hoạt động, hệ thống phải mở trang chính của vai trò đó. | Cao | Case: mục 5; Kỳ | T: P1, P6, P14 | MD01 |
| FR100 | Nếu người dùng yêu cầu thao tác hoặc dữ liệu ngoài quyền ở mục 2, thì hệ thống phải từ chối và không trả dữ liệu. | Cao | Kỳ | T: P2, P3, P4, P6, P7 | MD01 |
| FR101 | Khi người dùng đổi mật khẩu của mình, hệ thống phải thay mật khẩu nếu mật khẩu hiện tại nhập đúng. | TB | Kỳ | T: P9 | MD01 |

Tiêu chí chấp nhận:
- FR01.1 Màn hình có lời báo: Admin quên mật khẩu thì không lấy lại được. (cũ FR86)
- FR01.2 Đã có ít nhất một tài khoản thì màn hình này không hiện lại.
- FR02.1 Chưa đăng nhập thì chỉ thấy màn hình đăng nhập.
- FR02.2 Sai tên hoặc mật khẩu thì bị từ chối kèm thông báo lỗi. (cũ FR03)
- FR02.3 Tài khoản bị khóa thì bị từ chối kể cả khi mật khẩu đúng, thông báo nêu tài khoản đang bị khóa.
- FR02.4 Đăng xuất thì về màn hình đăng nhập. Bấm nút quay lại không mở lại được màn hình của phiên trước.
- FR02.5 Ứng dụng bị đóng hẳn hoặc máy khởi động lại thì phiên kết thúc, mở lại phải đăng nhập.
- FR02.6 Tên đăng nhập phân biệt chữ hoa và chữ thường: "Chutro1" khác "chutro1".
- FR100.1 Quyền được kiểm trước khi đọc hoặc ghi dữ liệu, không chỉ ẩn nút. Gọi thẳng hàm xử lý với mã của người khác vẫn bị từ chối.
- FR100.2 Dữ liệu của Người thuê luôn lọc theo người thuê gắn với phiên đăng nhập, không theo mã do màn hình gửi lên.
- FR101.1 Sau khi Admin đặt lại mật khẩu, lần đăng nhập kế tiếp bắt buộc đổi mật khẩu. Chưa đổi xong thì không mở được chức năng nào khác.
- FR101.2 Mật khẩu mới phải khác mật khẩu hiện tại, trùng thì bị từ chối kèm thông báo lỗi.

### CN2. Dãy và phòng

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC | Nhóm |
|---|---|---|---|---|---|
| FR04 | Khi chủ trọ thêm, sửa hoặc xóa dãy, hệ thống phải cập nhật danh sách dãy. | Cao | Case: mục 1, 5 | T: S5 | MD02; cần MD01 |
| FR05 | Khi chủ trọ thêm, sửa hoặc xóa phòng, hệ thống phải cập nhật mã phòng, dãy và giá niêm yết. | Cao | Case: mục 5, C-5 | T: S5 | MD02; cần MD01 |
| FR08 | Khi chủ trọ tìm kiếm, hệ thống phải liệt kê dãy và phòng khớp với tên dãy, mã phòng hoặc trạng thái đã nhập. | TB | Case: mục 5, KK5 | T: S8 | MD02; cần MD01 |
| FR09 | Hệ thống phải tự đặt trạng thái phòng là "đang thuê" khi có hợp đồng còn hiệu lực, là "trống" khi không có hợp đồng còn hiệu lực và không bảo trì. | Cao | Case: C-8; ĐT [S34] | T: T5, S4 | MD02; cần MD01 |

Tiêu chí chấp nhận:
- FR04.1 Chỉ xóa được dãy không còn phòng. (cũ FR06, Q-10)
- FR05.1 Chỉ xóa được phòng chưa từng có hợp đồng, sự cố và người thuê. (cũ FR07, Q-10)
- FR08.1 Mở một phòng thì thấy mọi hợp đồng của phòng, kể cả hợp đồng đã kết thúc. (cũ FR31)
- FR09.1 Chỉ bật hoặc tắt được "bảo trì" ở phòng không có hợp đồng còn hiệu lực. (cũ FR10)

### CN3. Người thuê

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC | Nhóm |
|---|---|---|---|---|---|
| FR11 | Khi chủ trọ thêm, sửa hoặc xóa người thuê, hệ thống phải cập nhật họ tên, số điện thoại, số giấy tờ tùy thân, phòng ở, ngày vào và ngày rời. | Cao | Case: mục 5, KK5, C-13 | T: S3 | MD03; cần MD02 |
| FR13 | Khi chủ trọ tìm kiếm, hệ thống phải liệt kê người thuê khớp với tên, số điện thoại hoặc phòng đã nhập. | TB | Case: KK5 | T: S9 | MD03; cần MD02 |

Tiêu chí chấp nhận:
- FR11.1 Chỉ xóa được người chưa từng đứng tên hợp đồng, chưa có tài khoản và chưa gửi sự cố. (cũ FR12, Q-10)
- FR11.2 Chỉ ghi được ngày rời riêng hoặc chuyển sang phòng khác cho người không đứng tên hợp đồng còn hiệu lực. Người đang đứng tên thì phải đổi người đại diện trước (FR21), vì người đại diện phải đang ở phòng của hợp đồng (KT7). (cũ FR15, Q-08)
- FR13.1 Người chưa có ngày rời nằm ở nhóm "đang ở", người có ngày rời nằm ở nhóm "đã rời". (cũ FR14)

### CN4. Hợp đồng

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC | Nhóm |
|---|---|---|---|---|---|
| FR16 | Khi chủ trọ lập hợp đồng cho phòng "trống", hệ thống phải lưu phòng, người đại diện, ngày bắt đầu, ngày kết thúc, giá thuê, cách thu (trả trước/trả sau), tiền cọc, số xe và chỉ số điện nước ban đầu. | Cao | Case: mục 5, C-4; TC [S24] | T: S4 | MD04; cần MD02, MD03 |
| FR19 | Hệ thống phải cảnh báo hợp đồng còn hiệu lực có ngày kết thúc cách ngày hiện tại từ 0 đến 30 ngày là "sắp hết hạn". | TB | Case: KK3; ĐT [S34] | T: T5 | MD04; cần MD02, MD03 |
| FR21 | Khi chủ trọ gia hạn, đổi số xe hoặc đổi người đại diện, hệ thống phải cập nhật trên chính hợp đồng đang có. | TB | Case: C-6, mục 1 quy định 3; ĐT [S34] | T: S3, P4 | MD04; cần MD02, MD03 |
| FR22 | Khi chủ trọ đổi giá thuê, hệ thống phải lưu giá mới kèm tháng bắt đầu áp dụng. | Cao | Case: C-12 | T: T14 | MD04; cần MD02, MD03 |
| FR27 | Khi chủ trọ kết thúc hợp đồng đã có hóa đơn cuối, hệ thống phải lưu lý do "khách trả phòng" hoặc "đổi cách thu" và chấm dứt hiệu lực hợp đồng. | Cao | Case: C-9, C-13 | T: T3, T11, S4 | MD09; cần MD07, MD08 |
| FR30 | Khi chủ trọ xóa hợp đồng nhập sai, hệ thống phải xóa hợp đồng kèm hóa đơn nhận phòng của nó. | TB | Case: mục 5, C-1a | T: M6 | MD04; cần MD02, MD03 |

Tiêu chí chấp nhận:
- FR16.1 Phòng không ở trạng thái "trống" thì bị từ chối. (cũ FR17)
- FR16.2 Giá thuê được điền sẵn bằng giá niêm yết, sửa được. (cũ FR18)
- FR19.1 Đã qua ngày kết thúc mà chủ trọ chưa kết thúc thì hợp đồng vẫn hiệu lực, mang nhãn "hết hạn", vẫn lập được hóa đơn. (cũ FR20)
- FR19.2 Hợp đồng còn hiệu lực, còn hơn 30 ngày mang nhãn "còn hạn". Hợp đồng đã kết thúc mang nhãn "đã kết thúc" và không được cảnh báo.
- FR21.1 Số xe mới chỉ áp dụng cho hóa đơn lập sau đó. (cũ FR24, Q-07)
- FR21.2 Người đại diện mới phải là người đang ở phòng đó. (cũ FR25, Q-08)
- FR21.3 Không sửa được cách thu của hợp đồng đã lưu. (cũ FR26)
- FR21.4 Chỉ sửa được hợp đồng còn hiệu lực. Hợp đồng đã kết thúc thì không gia hạn, không đổi số xe, người đại diện hay giá thuê.
- FR21.5 Ngày kết thúc mới chỉ cần sau ngày bắt đầu (KT4), nên sửa được cả ngày lỡ nhập quá xa.
- FR22.1 Bị từ chối nếu tháng áp dụng đã có hóa đơn tiền phòng, hoặc còn một lần đổi giá chưa dùng trên hóa đơn nào. Lần đổi giá chưa dùng vẫn sửa được: chưa tới tháng áp dụng thì sửa được cả số tiền và tháng, đã tới tháng áp dụng thì chỉ sửa được số tiền, chưa đổi tiếp sang tháng khác. Ngoại lệ: giá mới đã lưu bằng giá trước thì vẫn dời được sang tháng khác, vì không làm đổi tiền phòng của tháng nào. Nhờ vậy, chọn nhầm tháng thì sửa giá mới về bằng giá trước, rồi đổi lại đúng giá và đúng tháng. (cũ FR23)
- FR22.2 Tháng áp dụng không trước tháng bắt đầu hợp đồng và không quá 12 tháng sau tháng hiện tại. Hợp đồng chưa bắt đầu thì 12 tháng tính từ tháng bắt đầu.
- FR27.1 Chưa có hóa đơn cuối hoặc chưa chọn lý do thì bị từ chối.
- FR27.2 Lý do "khách trả phòng": mọi người đang ở phòng có ngày vào trước ngày trả phòng được ghi ngày rời bằng ngày trả phòng. Lý do "đổi cách thu": không ai bị ghi ngày rời. (cũ FR28)
- FR30.1 Bị từ chối nếu hợp đồng đã có thanh toán, hóa đơn theo kỳ hoặc hóa đơn cuối. (Q-09; phần xóa kèm hóa đơn nhận phòng: cũ FR93)

### CN5. Bảng giá dịch vụ

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC | Nhóm |
|---|---|---|---|---|---|
| FR32 | Khi chủ trọ sửa bảng giá, hệ thống phải lưu đơn giá điện, nước, internet, rác và gửi xe. | Cao | Case: mục 1, 5; TC [S28][S49]; ĐT [S44] | T: S7 | MD05; cần MD01 |

Tiêu chí chấp nhận:
- FR32.1 Đơn giá trên hóa đơn đã lưu không đổi khi bảng giá đổi. (cũ FR33)
- FR32.2 Khi chưa từng lưu bảng giá, ô đơn giá điện được điền sẵn 2.091đ/kWh (đã gồm VAT), chủ trọ sửa được.

> "Đơn giá điện mặc định 2.091đ/kWh do nhóm tính từ giá điện sinh hoạt bậc 1 (1.901đ/kWh theo Quyết định 2892/QĐ-BCT) cộng thuế GTGT 10%, làm tròn xuống. Pháp luật không quy định giá tối đa theo kWh cho người thuê trọ, mà yêu cầu tổng tiền điện chủ trọ thu không vượt hóa đơn của điện lực (khoản 5 Điều 12 Thông tư 60/2025/TT-BCT). Trong hồ sơ giả định, chủ trọ đã kê khai đủ 40 người thuê, được tính 10 định mức, và hóa đơn điện lực kỳ 12/2026 tính thuế 10%. Chủ trọ phải chỉnh lại đơn giá khi giá điện hoặc thuế thay đổi."

### CN6. Chốt điện nước

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC | Nhóm |
|---|---|---|---|---|---|
| FR35 | Khi chủ trọ chốt chỉ số cho một kỳ, hệ thống phải lưu chỉ số điện và nước mới theo hợp đồng và kỳ. | Cao | Case: mục 5, C-4, KK1, KK4; ĐT [S34] | T: T2 | MD06; cần MD04 |
| FR38 | Khi chủ trọ sửa chỉ số mới chưa được hóa đơn khác dùng làm chỉ số cũ, hệ thống phải lưu chỉ số đã sửa. | Cao | Case: KK1, C-4 | T: S2, M1, M5 | MD06; cần MD04 |

Tiêu chí chấp nhận:
- FR35.1 Chọn một kỳ thì thấy các phòng có hợp đồng trong kỳ đó mà chưa chốt. (cũ FR34)
- FR35.2 Chỉ số cũ tự lấy từ chỉ số ban đầu ở kỳ đầu, từ kỳ liền trước của cùng hợp đồng ở các kỳ sau. (cũ FR36)
- FR35.3 Việc lưu, kể cả khi sửa, làm chỉ số mới nhỏ hơn chỉ số cũ ở bất kỳ kỳ nào thì bị từ chối, thông báo nêu chỉ số cũ. Giả định công tơ không bị thay hoặc quay về 0 (P13). (cũ FR37)
- FR38.1 Chỉ số mới đã được hóa đơn khác dùng làm chỉ số cũ thì bị từ chối. (Q-01)
- FR38.2 Chỉ số ban đầu chỉ sửa được khi hợp đồng có tối đa một hóa đơn có tiền điện nước. (cũ FR92, Q-01)
- FR38.3 Chỉ số đã có trên hóa đơn thì hóa đơn đó được tính lại theo đơn giá đã lưu, giữ nguyên các lần thanh toán và ngày lập. Phần khách trả dư thành số cần hoàn (QT6). (cũ FR55, Q-01)

### CN7. Hóa đơn

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC | Nhóm |
|---|---|---|---|---|---|
| FR40 | Khi chủ trọ lập hóa đơn theo kỳ, hệ thống phải tạo hóa đơn gồm các dòng tiền phòng, điện, nước, internet, rác, gửi xe, có tổng bằng tổng các dòng. | Cao | Case: mục 5, KK1, KK4 | T: T1, T5, T12, M4 | MD07; cần MD04, MD05, MD06 |
| FR45 | Hệ thống phải lấy tiền phòng của tháng thuộc kỳ nếu trả sau, của tháng kế tiếp nếu trả trước. | Cao | Case: mục 1 quy định 2, mục 5, C-5, C-12 | T: T4, T7, T14 | MD07; cần MD04, MD05, MD06 |
| FR47 | Khi khách vào giữa tháng, hoặc khách trả sau trả phòng giữa tháng, hệ thống phải tính tiền phòng tháng đó theo số ngày ở (QT3, QT4). | Cao | Case: C-2a, C-2b; ĐT [S34][S44] | T: T2, T3, T9, T12 | MD07; cần MD04, MD05, MD06 |
| FR49 | Khi hợp đồng trả trước được lưu, hệ thống phải lập một hóa đơn nhận phòng chỉ gồm tiền phòng của tháng có ngày bắt đầu. | Cao | Case: C-1a | T: T7, T11, S4 | MD07; cần MD04 |
| FR50 | Khi chủ trọ nhập ngày trả phòng và chỉ số cuối, hệ thống phải lập hóa đơn cuối cho kỳ có ngày trả phòng, gồm điện, nước, internet, rác, gửi xe, và có tiền phòng nếu hợp đồng trả sau. | Cao | Case: mục 5, C-9 | T: T3, T8, T9 | MD09; cần MD07, MD08 |
| FR51 | Khi hóa đơn cuối của hợp đồng trả trước được lập với ngày trả phòng trước ngày cuối tháng, hệ thống phải tính tiền phòng những ngày còn lại (QT3, QT4) và trừ vào phần chưa trả của hóa đơn chứa tiền phòng tháng đó. | Cao | Case: C-1b | T: T8, T10, T13, T15 | MD09; cần MD07, MD08 |
| FR57 | Khi chủ trọ chia sẻ hóa đơn, hệ thống phải gửi hóa đơn dạng văn bản hoặc ảnh, theo lựa chọn của chủ trọ, sang ứng dụng nhận như Zalo. | TB | Case: mục 3.2, 5 | D | MD07; cần MD04, MD05, MD06 |
| FR94 | Khi chủ trọ xóa hóa đơn theo kỳ hoặc hóa đơn cuối, hệ thống phải xóa nếu đó là hóa đơn mới nhất của hợp đồng chưa kết thúc và chưa có thanh toán, chưa có khoản giảm. | Cao | Case: KK1 | T: M3, M10 | MD07; cần MD04, MD05, MD06 |

Tiêu chí chấp nhận:
- FR40.1 Mỗi hóa đơn thuộc đúng một loại: nhận phòng, theo kỳ, cuối. (cũ FR41)
- FR40.2 Mỗi kỳ của một hợp đồng có tối đa một hóa đơn theo kỳ hoặc hóa đơn cuối, chỉ lập được khi mọi kỳ trước đã có hóa đơn. (cũ FR42, Q-05)
- FR40.3 Chưa tới ngày 1 của tháng liền sau kỳ thì không lập được hóa đơn theo kỳ. (cũ FR99, Q-05)
- FR40.4 Mỗi dòng thuộc đúng một loại khoản: tiền phòng, điện, nước, internet, rác, gửi xe. (cũ FR84)
- FR40.5 Tiền điện, tiền nước = (chỉ số mới − chỉ số cũ) × đơn giá, dòng hóa đơn ghi đủ chỉ số cũ, mới và đơn giá. (cũ FR43)
- FR40.6 Internet, rác theo phòng và gửi xe theo số xe luôn thu trọn tháng. (cũ FR44)
- FR40.7 Có bản xem trước đủ các dòng trước khi lưu. (cũ FR56)
- FR40.8 Mọi loại hóa đơn có ngày lập là ngày hiện tại của máy lúc lưu, hệ thống tự ghi, không sửa được. Ngày lập hiện ở bản xem trước và chi tiết hóa đơn, không dùng để tính hạn đóng (FR63.1). Xóa rồi lập lại là hóa đơn mới, có ngày lập mới.
- FR45.1 Giá thuê dùng để tính là giá có hiệu lực ở tháng của khoản tiền phòng, theo hợp đồng, không theo giá niêm yết. (cũ FR46)
- FR45.2 Hóa đơn cuối của hợp đồng trả trước không có dòng tiền phòng.
- FR47.1 Tiền phòng tính theo ngày sửa được trước khi lưu hóa đơn. (cũ FR48)
- FR51.1 Tiền phòng những ngày còn lại sửa được, từ 0đ đến tiền phòng đã ghi trên hóa đơn chứa tháng đó. (cũ FR52)
- FR51.2 Khoản giảm (QT5) được ghi vào đúng hóa đơn đó, kể cả hóa đơn nhận phòng. (cũ FR53)
- FR51.3 Số cần hoàn (QT6) hiện tách riêng với khoản giảm. Việc hoàn làm ngoài ứng dụng. (cũ FR54)
- FR57.1 Hóa đơn chia sẻ có tên nhà trọ lấy từ cấu hình chung; chưa cấu hình thì bỏ dòng này.
- FR57.2 Hóa đơn chia sẻ có ngày lập.
- FR94.1 Xóa hóa đơn cuối thì gỡ luôn ngày trả phòng, chỉ số cuối, tiền phòng những ngày còn lại và khoản giảm mà nó đã tạo. (cũ FR95, Q-17)
- FR94.2 Hóa đơn nhận phòng không xóa riêng, chỉ bị xóa theo hợp đồng (FR30). (Q-17)
- FR94.3 Nếu giá thuê đã dùng trên hóa đơn khác giá mà hợp đồng hiện cho ra ở đúng tháng đó thì không xóa được, vì lập lại sẽ sai giá. Hóa đơn lưu giá thuê đã dùng.

### CN8. Thu tiền

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC | Nhóm |
|---|---|---|---|---|---|
| FR58 | Khi chủ trọ ghi nhận thanh toán, hệ thống phải lưu thêm một lần thanh toán gồm số tiền, ngày trả và hình thức trả cho hóa đơn. | Cao | Case: mục 5 | T: T6, T13 | MD08; cần MD07 |
| FR63 | Hệ thống phải liệt kê theo từng hợp đồng, kể cả hợp đồng đã kết thúc, phòng, người đại diện và số còn lại của các hóa đơn đã qua hạn đóng. | Cao | Case: KK2, C-10; TC [S21][S22] | T: T3, T6, M4 | MD08; cần MD07 |
| FR64 | Trong khi hợp đồng đã có hóa đơn cuối, hệ thống phải cho phép ghi thanh toán bằng hình thức "trừ vào tiền cọc", tối đa bằng tiền cọc còn lại (QT8). | Cao | Case: C-9 | T: M7 | MD09; cần MD07, MD08 |
| FR65 | Trong khi hợp đồng còn số cần hoàn, hệ thống phải cho phép ghi thanh toán bằng hình thức "cấn trừ tiền cần hoàn", tối đa bằng số cần hoàn còn lại (QT7). | Cao | Case: C-1b | T: S1, M9 | MD09; cần MD07, MD08 |
| FR66 | Khi chủ trọ xóa một lần thanh toán nhập sai, hệ thống phải xóa lần đó và tính lại số còn lại. | Cao | Case: KK2 | T: M2 | MD08; cần MD07 |

Tiêu chí chấp nhận:
- FR58.1 Số tiền lớn hơn số còn lại của hóa đơn thì bị từ chối. (cũ FR59, Q-03)
- FR58.2 Số còn lại = tổng tiền − khoản giảm − các lần thanh toán, thấp nhất là 0đ. (cũ FR60)
- FR58.3 Còn lại 0đ là "đã thu đủ"; còn lại và đã có thanh toán là "thu một phần"; trường hợp khác là "chưa thu". (cũ FR61)
- FR58.4 Nhãn của hóa đơn trên màn hình: "Đã thu" khi số còn lại là 0đ; "Quá hạn" khi số còn lại lớn hơn 0đ và ngày hiện tại sau hạn đóng (FR63.1); "Nợ" khi số còn lại lớn hơn 0đ và ngày hiện tại chưa qua hạn đóng. Hóa đơn "thu một phần" (FR58.3) hiện thêm số đã đóng và số còn lại.
- FR63.1 Hạn đóng là ngày 5 của tháng liền sau kỳ với hóa đơn theo kỳ, ngày bắt đầu hợp đồng với hóa đơn nhận phòng, ngày trả phòng với hóa đơn cuối. Nợ tính từ ngày liền sau hạn. (cũ FR62)
- FR65.1 Chỉ cấn trừ được giữa các hóa đơn của cùng một hợp đồng. (Q-02)
- FR65.2 Việc sửa chỉ số, xóa thanh toán hoặc xóa hóa đơn mà làm số cần hoàn còn lại nhỏ hơn 0đ thì bị từ chối. (cũ FR97, Q-04)
- FR66.1 Thanh toán của hóa đơn đã ghi tiền phòng những ngày còn lại thì không xóa được, phải xóa hóa đơn cuối trước. (Q-04)

### CN9. Báo cáo

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC | Nhóm |
|---|---|---|---|---|---|
| FR67 | Hệ thống phải tính doanh thu tháng bằng tổng các lần thanh toán có ngày trả trong tháng, gồm khoản trừ vào tiền cọc, không gồm tiền cọc nhận khi ký và khoản cấn trừ. | Cao | Case: C-11, KK6 | T: T6, S1, M7, M8 | MD10; cần MD02, MD08 |
| FR68 | Khi chủ trọ mở trang chính, hệ thống phải hiện số phòng trống và tổng nợ, là tổng số còn lại của mọi hóa đơn đã qua hạn đóng, tại thời điểm xem. | TB | Case: mục 5, KK6, C-10 | T: T6 | MD10; cần MD02, MD04, MD08 |

Tiêu chí chấp nhận:
- FR67.1 Chọn một năm thì thấy biểu đồ doanh thu 12 tháng của năm đó. (cũ FR69)
- FR68.1 Trang chính hiện thêm số phòng đang thuê, số phòng bảo trì, và mỗi phòng một hình cửa theo trạng thái trống, đang thuê hoặc bảo trì (FR09), xếp theo dãy.
- FR68.2 Cạnh tổng nợ hiện số phòng có hóa đơn đã qua hạn đóng và nút mở danh sách nợ (FR63). Nhãn của tổng này là "Khách nợ quá hạn". Phần này làm ở MD08, cùng danh sách nợ.
- FR68.3 Khi có ít nhất một hợp đồng sắp hết hạn theo FR19, trang chính hiện số hợp đồng đó. Không có thì không hiện.
- FR68.4 Trang chính hiện biểu đồ cột tiền thu 12 tháng, cùng cách tính với FR67.1.

### CN10. Sự cố

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC | Nhóm |
|---|---|---|---|---|---|
| FR70 | Khi chủ trọ ghi nhận sự cố, hệ thống phải lưu phòng, mô tả, ngày báo, ảnh nếu có và trạng thái "mới ghi nhận". | TB | Case: mục 5, KK7; ĐT [S34] | T: S10 | MD11; cần MD02 |
| FR71 | Khi chủ trọ đổi trạng thái sự cố, hệ thống phải lưu một trong ba trạng thái "mới ghi nhận", "đang xử lý", "đã xử lý". | TB | Case: mục 5, KK7 | T: P11 | MD11; cần MD02 |

Tiêu chí chấp nhận:
- FR71.1 Chọn phòng hoặc trạng thái thì thấy các sự cố khớp, kể cả sự cố đã xử lý và sự cố do người thuê gửi. (cũ FR72)

### Dùng chung. Kiểm tra nhập liệu

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC | Nhóm |
|---|---|---|---|---|---|
| FR73 | Nếu dữ liệu nhập vi phạm một dòng trong bảng KT, thì hệ thống phải từ chối lưu kèm thông báo nêu trường bị sai. | Cao | Case: KK1 | T: mỗi KT một test, S10 | MD01 |

| Mã | Điều kiện hợp lệ |
|---|---|
| KT1 | Mọi trường ở FR01, FR04, FR05, FR11, FR16, FR35, FR50, FR58, FR70, FR102, FR105, FR112 phải có giá trị, trừ ngày rời và ảnh sự cố |
| KT2 | Tên dãy, mã phòng, tên đăng nhập không trùng. Tên dãy và mã phòng không phân biệt chữ hoa và chữ thường: "A01" và "a01" là trùng, "Dãy A" và "dãy a" là trùng |
| KT3 | Mật khẩu của mọi tài khoản có ít nhất 6 ký tự |
| KT4 | Ngày kết thúc sau ngày bắt đầu; ngày trả phòng không trước ngày bắt đầu; ngày rời không trước ngày vào và không sau ngày hiện tại; ngày trả phòng và ngày trả tiền không sau ngày hiện tại |
| KT5 | Giá phòng, giá thuê lớn hơn 0 và không quá 100.000.000đ một tháng; số tiền thanh toán lớn hơn 0; tiền cọc, đơn giá, số xe, chỉ số từ 0 trở lên |
| KT6 | Đủ 5 đơn giá dịch vụ trước khi lập hóa đơn theo kỳ hoặc hóa đơn cuối |
| KT7 | Người đại diện là người đang ở phòng của hợp đồng |

### AD. Admin

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC | Nhóm |
|---|---|---|---|---|---|
| FR102 | Khi Admin tạo tài khoản, hệ thống phải lưu tên đăng nhập, mật khẩu và một vai trò: Admin, Chủ trọ hoặc Người thuê. | Cao | Kỳ | T: P6, P10 | MD01 |
| FR103 | Khi Admin khóa hoặc mở khóa một tài khoản, hệ thống phải đổi trạng thái tài khoản đó thành "khóa" hoặc "hoạt động". | Cao | Kỳ | T: P1, P5 | MD13; cần MD01 |
| FR104 | Khi Admin đặt lại mật khẩu của một tài khoản, hệ thống phải thay mật khẩu cũ bằng mật khẩu tạm Admin nhập và đánh dấu tài khoản phải đổi mật khẩu (FR101.1). | Cao | Kỳ | T: P9 | MD13; cần MD01 |
| FR105 | Khi Admin sửa cấu hình chung, hệ thống phải lưu tên nhà trọ, địa chỉ, số điện thoại và ngày chốt điện nước mặc định. | TB | Kỳ | T: P12 | MD13; cần MD01 |
| FR106 | Khi Admin sao lưu, hệ thống phải ghi toàn bộ CSDL ra một tệp tại nơi Admin chọn. | Cao | Kỳ; ĐT [S36] | T: P8 | MD13; cần MD01 |
| FR107 | Khi Admin khôi phục từ một tệp sao lưu hợp lệ, hệ thống phải thay toàn bộ dữ liệu hiện tại bằng dữ liệu trong tệp. | Cao | Kỳ | T: P8 | MD13; cần MD01 |
| FR108 | Khi một thao tác quan trọng thành công, hệ thống phải ghi nhật ký gồm tài khoản, hành động, đối tượng và thời điểm. | TB | Kỳ | T: P8, P13 | MD13; cần MD01 |

Tiêu chí chấp nhận:
- FR102.1 Tài khoản Người thuê phải gắn với đúng một người thuê, mỗi người thuê có tối đa một tài khoản. Vai trò khác không gắn người thuê.
- FR102.2 Vai trò sửa được khi tài khoản chưa gắn người thuê. (Q-19)
- FR103.1 Không khóa và không đổi vai trò được Admin cuối cùng đang hoạt động. (Q-19)
- FR103.2 Admin tự khóa mình hoặc tự đổi vai trò của mình (khi còn Admin khác) thì bị đăng xuất ngay.
- FR105.1 Ngày chốt nhận giá trị từ 1 đến 28, chỉ hiện để nhắc ở trang chính của chủ trọ, không đổi cách tính kỳ và hạn đóng. Ngày chốt từ 1 đến 15 là để chốt tháng liền trước, từ 16 đến 28 là để chốt chính tháng đó. Trang chính nhắc tháng gần nhất đã tới ngày chốt mà còn phòng chưa chốt, kèm số phòng đó. Mọi phòng của tháng đó đã chốt, hoặc Admin chưa lưu cấu hình, thì không hiện lời nhắc. (Q-20)
- FR107.1 Trước khi thay dữ liệu, hệ thống hỏi xác nhận và nhắc sao lưu bản hiện tại.
- FR107.2 Tệp không phải bản sao lưu của ứng dụng thì bị từ chối, dữ liệu hiện tại giữ nguyên.
- FR107.3 Khôi phục xong thì phiên hiện tại bị đăng xuất.
- FR108.1 Thao tác quan trọng gồm: đăng nhập; tạo, khóa, mở khóa, đổi vai trò tài khoản; đổi và đặt lại mật khẩu; sửa cấu hình; sao lưu, khôi phục; lập, sửa, kết thúc, xóa hợp đồng; sửa bảng giá; sửa chỉ số; lập, xóa hóa đơn; ghi, xóa thanh toán.
- FR108.2 Admin xem được nhật ký, dòng mới nhất ở trên. Nhật ký không chứa mật khẩu và số tiền, không có thao tác sửa hoặc xóa.
- FR108.3 Mỗi dòng lưu tên đăng nhập và vai trò dạng chữ. Dòng "khôi phục" được ghi sau khi thay dữ liệu, nên vẫn còn trong dữ liệu vừa khôi phục.

### NT. Người thuê

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC | Nhóm |
|---|---|---|---|---|---|
| FR109 | Khi người thuê mở trang chính, hệ thống phải hiện phòng đang ở và hợp đồng do người đó đứng tên. | Cao | Kỳ | T: P3, P7 | MD12; cần MD01, MD03, MD04 |
| FR110 | Khi người thuê mở hóa đơn của hợp đồng mình đứng tên, hệ thống phải hiện đủ các dòng, gồm chỉ số điện nước cũ và mới. | Cao | Kỳ; TC [S16] | T: P2, P3, P4 | MD12; cần MD01, MD03, MD07 |
| FR111 | Khi người thuê mở phần thanh toán, hệ thống phải hiện các lần thanh toán, số còn lại của từng hóa đơn và tổng nợ thuộc hợp đồng mình đứng tên. | Cao | Kỳ; Case: KK2 | T: P2, P4, P7, P15 | MD12; cần MD01, MD03, MD08 |
| FR112 | Khi người thuê đang ở gửi báo hỏng, hệ thống phải lưu sự cố với phòng đang ở, mô tả, ảnh nếu có, ngày báo, người gửi và trạng thái "mới ghi nhận". | TB | Kỳ; Case: KK7 | T: P7, P11 | MD12; cần MD01, MD03, MD11 |

Tiêu chí chấp nhận:
- FR109.1 Trang chính hiện họ tên, ngày vào, mã phòng và tên dãy, không hiện giá niêm yết của phòng. Người ở ghép không thấy hợp đồng. (Q-18)
- FR109.2 Người đã rời vẫn thấy hợp đồng cũ mình đứng tên, cho tới khi Admin khóa tài khoản. (Q-18)
- FR110.1 Người thuê không sửa, xóa, chia sẻ hóa đơn từ ứng dụng.
- FR110.2 Người thuê thấy ngày lập của hóa đơn.
- FR111.1 Tổng nợ tính giống FR63 cho cùng hợp đồng.
- FR111.2 Hóa đơn có khoản giảm hoặc số cần hoàn thì hiện từng khoản riêng cạnh số còn lại, kèm tên "tiền phòng những ngày không ở" với khoản giảm.
- FR112.1 Người gửi xem được trạng thái của sự cố mình gửi, không đổi được trạng thái.
- FR112.2 Người đã rời không gửi được báo hỏng. (Q-18)

## 4. Yêu cầu phi chức năng

Các con số tự chọn ở NFR04, 05, 09, 10 theo Q-14.

| Mã | Yêu cầu | Ưu tiên | Nguồn | KC |
|---|---|---|---|---|
| NFR01 | Trong khi thiết bị ở chế độ máy bay, hệ thống phải lưu và đọc được dữ liệu ở cả 10 chức năng lõi, phần Admin và phần Người thuê. | Cao | Case: mục tiêu 4; ĐT [S36] | D |
| NFR02 | Hệ thống phải cho kết quả tính tiền lệch 0đ so với đáp án ở 100% các ca tính tiền ở mục 9. | Cao | Case: mục tiêu 2 | T |
| NFR03 | Hệ thống phải giúp người dùng thử chốt số và lập hóa đơn cho 18 phòng trong thời gian không quá 50% so với làm tay, đo trên cùng người và cùng bộ số liệu mẫu. | TB | Case: mục tiêu 1, KK4 | T |
| NFR04 | Khi người dùng mở một danh sách, hệ thống phải hiện xong trong tối đa 2 giây, với dữ liệu mẫu 20 phòng và 24 kỳ hóa đơn mỗi phòng, đo trên máy dùng để demo và ghi tên máy vào báo cáo. | TB | Case: KK5 | T |
| NFR05 | Khi ứng dụng bị buộc dừng hoặc máy khởi động lại, hệ thống phải giữ nguyên 100% bản ghi đã báo lưu thành công, thử 10 lần. | Cao | Case: mục tiêu 4 | T |
| NFR06 | Hệ thống phải không lưu mật khẩu ở dạng đọc được, kể cả trong nhật ký. | Cao | Case: mục 5 | I |
| NFR07 | Hệ thống phải hiện 100% nhãn và thông báo của ứng dụng bằng tiếng Việt có dấu. | TB | Case: mục 1 | I |
| NFR08 | Hệ thống phải hiện số tiền theo dạng 2.692.372đ và ngày theo dạng 31/12/2026 trên mọi màn hình. | Thấp | Case: mục 3.2 | I |
| NFR09 | Hệ thống phải có vùng chạm của mọi nút tối thiểu 48 × 48 dp. | TB | Case: mục 1 (chủ trọ 52 tuổi) | I |
| NFR10 | Trong khi cỡ chữ hệ thống đặt ở mức 1,3 lần, hệ thống phải hiện đủ chữ của mọi số tiền và nút, không bị cắt. | TB | Case: mục 1 (chủ trọ 52 tuổi) | I |
| NFR11 | Hệ thống phải chạy hết bộ test case hộp đen với 0 lần tự thoát. | Cao | Case: mục tiêu 2 | T |
| NFR12 | Khi người dùng yêu cầu xóa hoặc khôi phục dữ liệu, hệ thống phải hỏi xác nhận trước, ở 100% thao tác loại này. | TB | Case: mục 5; Kỳ | T |
| NFR13 | Hệ thống phải trả về 0 bản ghi của người khác ở 100% ca thử truy cập trái quyền bằng tài khoản Người thuê. | Cao | Kỳ | T: P2, P3, P4 |
| NFR14 | Hệ thống phải kiểm quyền ở tầng xử lý, trước lớp truy cập dữ liệu, ở 100% thao tác đọc và ghi có trong mục 2. | Cao | Kỳ | T: P2, P6 |

## 5. Ràng buộc và mở rộng

| Mã | Ràng buộc | Ghi chú |
|---|---|---|
| RB01 | Ngôn ngữ Java, IDE Android Studio, tệp Gradle viết bằng Groovy | Yêu cầu của thầy Vĩnh; Kỳ duyệt đổi sang Groovy |
| RB02 | Giao diện XML, chỉ dùng thư viện AndroidX và Material | P5 |
| RB03 | CSDL SQLite qua SQLiteOpenHelper | P5 |
| RB04 | Chạy offline trên một máy, ba vai trò dùng chung một CSDL, mỗi lúc một phiên đăng nhập | Phương án A |
| RB05 | Mật khẩu băm SHA-256 kèm salt | Đi với NFR06 |
| RB06 | Miễn phí, không giới hạn tính năng | Kỳ quyết định |
| RB07 | Đơn giá dịch vụ và cấu hình chung nằm trong CSDL (FR32, FR105). Hạn đóng ngày 5 và mốc cảnh báo 30 ngày là hằng số đặt ở một chỗ trong code | DU-PHONG, luật 4 |
| RB08 | Phiên bản Android tối thiểu lấy theo khung project và máy demo, chưa chốt số | P12 |
| RB09 | Tối đa 16 màn hình. Thêm một màn hình thì phải bỏ một màn hình khác | Kỳ quyết định |

**Hướng phát triển** (ngoài MVP, không có mã FR): đồng bộ Firebase để người thuê dùng máy riêng; thông báo nhắc chốt số và hạn đóng; xuất báo cáo PDF.

## 6. Bảng truy vết

| Chức năng | FR | NFR | KK |
|---|---|---|---|
| CN1 Đăng nhập, phân quyền | FR01, FR02, FR100, FR101 | 01, 06, 13, 14 | Bảo vệ dữ liệu, không gắn KK |
| CN2 Dãy, phòng | FR04, FR05, FR08, FR09 | 01, 04, 12 | KK5 |
| CN3 Người thuê | FR11, FR13 | 01, 04, 12 | KK5 |
| CN4 Hợp đồng | FR16, FR19, FR21, FR22, FR27, FR30 | 01, 04, 12 | KK3 |
| CN5 Bảng giá | FR32 | 01, 02 | KK1 |
| CN6 Chốt điện nước | FR35, FR38 | 01, 02, 03 | KK1, KK4 |
| CN7 Hóa đơn | FR40, FR45, FR47, FR49, FR50, FR51, FR57, FR94 | 01, 02, 03, 04, 12 | KK1, KK4 |
| CN8 Thu tiền | FR58, FR63, FR64, FR65, FR66 | 01, 02, 04, 12 | KK2 |
| CN9 Báo cáo | FR67, FR68 | 01, 02 | KK6 |
| CN10 Sự cố | FR70, FR71 | 01, 04 | KK7 |
| AD Admin | FR102, FR103, FR104, FR105, FR106, FR107, FR108 | 01, 04, 06, 12, 14 | Bảo vệ dữ liệu, không gắn KK |
| NT Người thuê | FR109, FR110, FR111, FR112 | 01, 04, 13, 14 | KK1, KK2, KK7 |

FR73 áp dụng cho mọi chức năng có nhập liệu. NFR05, 07, 08, 09, 10, 11 áp dụng cho mọi chức năng. Tổng: 48 FR (35 lõi, 13 cho phân quyền, Admin, Người thuê), 14 NFR.

## 7. Yêu cầu có thể đổi

| Mã | Giả định | Khi nào đổi | Đổi thành gì |
|---|---|---|---|
| FR16, 45, 49, 51 | P7: người thuê chọn trả trước hoặc trả sau | Chủ trọ thật chỉ dùng một cách | Giữ một cách; bỏ FR49, FR51 nếu chỉ trả sau |
| FR40, 47 | P7: kỳ theo tháng dương lịch | Chủ trọ thật tính tròn tháng từ ngày vào | Kỳ bắt đầu từ ngày vào của hợp đồng |
| FR40.6 | P7: thu trọn internet, rác, xe | Chủ trọ thật chia theo ngày | Dùng QT3 cho 3 khoản này |
| FR40.5 (nước) | P7: nước tính theo m³ | Chủ trọ thật tính theo đầu người | Số người đang ở × đơn giá |
| FR32 | P7: đúng 5 dịch vụ | Cần thêm khoản như quản lý, thang máy | Danh sách dịch vụ do chủ trọ thêm |
| FR35.3 | P13: công tơ không bị thay | Có thay công tơ | Thêm thao tác thay công tơ |
| FR63.1 | P7: hạn ngày 5 | Hạn khác | Đổi hằng số (RB07) |
| FR02, 100, FR102–FR112 | Ba vai trò trên một máy được thầy chấp nhận | Thầy yêu cầu người thuê dùng máy riêng | Đồng bộ Firebase, Kỳ phải duyệt vì đổi kiến trúc |
| Cột Nguồn | P1, P2 | Thầy không nhận case giả định hoặc dữ liệu thứ cấp | Đổi cột Nguồn, câu yêu cầu giữ |
| Hình thức SRS | P10 | Thầy có mẫu SRS riêng | Xếp lại theo mẫu, giữ mã |

## 8. Quy tắc nghiệp vụ

Kỳ đã duyệt danh sách cắt gộp ngày 01/01/2027, sau đó yêu cầu đưa lại ba phần: tính lại hóa đơn khi sửa chỉ số, cấn trừ tiền cần hoàn, bắt đổi mật khẩu tạm (Q-01, Q-02, FR101.1). Quy tắc C-1a đến C-13 nằm ở hồ sơ case, vẫn giữ nguyên.

| Q | Quy tắc | Lý do |
|---|---|---|
| Q-01 | Sửa được chỉ số mới khi chưa có hóa đơn sau dùng nó làm chỉ số cũ; sửa được chỉ số ban đầu khi hợp đồng có tối đa một hóa đơn điện nước. Hóa đơn được tính lại, thanh toán giữ nguyên. Đã có hóa đơn sau thì khóa, kỳ sau tự bù, chỉ đúng khi đơn giá không đổi. Chỉ số cuối sai mà đã lập hợp đồng mới do đổi cách thu thì sửa ở cả hai hợp đồng | Không phải xóa lần thu rồi ghi lại |
| Q-02 | Cấn trừ tiền cần hoàn trong cùng hợp đồng, không tính vào doanh thu. Phần còn lại hoàn bằng tiền mặt ngoài ứng dụng, không ghi lại | Tiền đó đã vào doanh thu lúc khách trả lần đầu |
| Q-03 | Không nhận thanh toán lớn hơn số còn lại. Trả gộp nhiều hóa đơn thì ghi thành nhiều lần | Không phải theo dõi số dư của khách |
| Q-04 | Xóa được lần thanh toán nhập sai, kể cả trừ cọc và cấn trừ, trừ 2 trường hợp ở FR66.1 và FR65.2 | Số cần hoàn đã tính theo lần thanh toán đó |
| Q-05 | Lập hóa đơn theo đúng thứ tự kỳ, từ ngày 1 của tháng liền sau. Ngày trả phòng không được nằm trong kỳ đã có hóa đơn | Chỉ số cũ lấy từ kỳ trước; lập sớm làm sai hạn đóng |
| Q-06 | Đổi cách thu bằng tay: kết thúc hợp đồng cũ vào ngày cuối tháng với lý do "đổi cách thu", lập ngay hợp đồng mới từ ngày 1 tháng sau. Nhập tiền cọc bằng cọc còn lại, không thu lại; chỉ số ban đầu bằng chỉ số cuối. Muốn trừ nợ cũ vào cọc thì làm trước | Hiếm gặp, tự động hóa khó giải thích |
| Q-07 | Tiền gửi xe lấy số xe trên hợp đồng tại lúc lập hóa đơn | Một luật rõ ràng |
| Q-08 | Đổi người đại diện ngay trên hợp đồng. Phải thay người đại diện trước, rồi mới ghi ngày rời cho người cũ | Giữ liền cọc, chỉ số, nợ |
| Q-09 | Xóa được hợp đồng nhập sai khi chưa có thanh toán, hóa đơn theo kỳ, hóa đơn cuối | Sửa lỗi nhập mà không mất dữ liệu tiền |
| Q-10 | Điều kiện xóa dãy, phòng, người thuê như FR04.1, FR05.1, FR11.1 | Giữ lịch sử nợ và hợp đồng |
| Q-11 | Mở lần đầu tạo tài khoản Admin. Không cài sẵn mật khẩu mặc định. Admin quên mật khẩu thì không lấy lại được | Không có mật khẩu ai cũng biết |
| Q-12 | Sự cố có 3 trạng thái: mới ghi nhận, đang xử lý, đã xử lý | Biết việc nào đã gọi thợ |
| Q-13 | Kiểm nhập liệu theo KT1–KT7 | Chặn lỗi trước khi ra sai tiền |
| Q-14 | Danh sách tối đa 2 giây, dữ liệu 24 kỳ, đo trên máy demo, thử 10 lần, nút 48 dp, chữ 1,3 lần | Đo được bằng máy sẵn có |
| Q-17 | Chỉ xóa hóa đơn mới nhất, theo điều kiện FR94. Hóa đơn nhận phòng sai thì xóa hợp đồng | Các kỳ sau dựa vào kỳ trước |
| Q-18 | Người đại diện hiện tại thấy hợp đồng, hóa đơn, thanh toán, nợ của hợp đồng đó. Người ở ghép chỉ thấy phòng và sự cố mình gửi. Đổi người đại diện thì quyền xem chuyển hết sang người mới. Người đã rời vẫn xem hợp đồng cũ mình đứng tên, không gửi được báo hỏng | Nợ và hóa đơn đi theo hợp đồng |
| Q-19 | Không khóa hoặc đổi vai trò Admin cuối cùng. Chỉ đổi vai trò khi tài khoản chưa gắn người thuê. Mọi tài khoản Chủ trọ thấy chung một nhà trọ | Không tự khóa mình ra ngoài |
| Q-20 | Không cấu hình đơn vị tiền. Ngày chốt mặc định chỉ để nhắc | Mọi quy tắc làm tròn theo đồng, kỳ theo tháng dương lịch |

Q-15 và Q-16 thuộc phần làm thêm, xem bản lần 3.

## 9. Ca kiểm tra

Mọi con số là dữ liệu mẫu, đơn giá điện 2.091đ/kWh. T2, T3, T7–T13 dùng giá thuê 1.800.000đ. Dịch vụ khác theo hồ sơ case.

### Tính tiền và nghiệp vụ

| Ca | Tình huống | Đáp án | FR |
|---|---|---|---|
| T1 | B01 kỳ 12/2026, trả sau, 92 kWh, 8 m³, 2 xe | 2.692.372đ (điện 192.372đ). Ngày lập là ngày lưu hóa đơn | 40 |
| T2 | Trả sau, vào 10/3 | Số cũ là chỉ số ban đầu. 22 ngày: 1.277.000đ | 35, 47 |
| T3 | Trả sau, khách cũ rời 15/3, khách mới vào 20/3 | 871.000đ và 697.000đ. Nợ cũ ở hợp đồng cũ. Khách cũ có ngày rời 15/3 | 27, 47, 50, 63 |
| T4 | Đổi giá niêm yết khi đang thuê | Tiền phòng theo giá thuê trong hợp đồng | 45 |
| T5 | Qua ngày kết thúc, chưa gia hạn | Vẫn hiệu lực, nhãn "hết hạn", vẫn lập hóa đơn | 09, 19, 40 |
| T6 | Hóa đơn kỳ 3, trả một phần ngày 4/4 | 3/4 chưa nợ, 6/4 nợ. Khoản trả 4/4 vào doanh thu tháng 4 | 58, 63, 67, 68 |
| T7 | Trả trước, vào 10/3; kỳ 3 dùng 40 kWh, 3 m³, 1 xe | Nhận phòng 1.277.000đ. Hóa đơn 1/4: 2.058.640đ | 45, 49 |
| T8 | Trả trước, đã trả đủ hóa đơn 1/5, trả phòng 15/5; tháng 5 dùng 20 kWh, 2 m³, 1 xe | Hóa đơn cuối 201.820đ. Cần hoàn 929.000đ | 50, 51 |
| T9 | Trả sau, vào 10/3, trả phòng 25/3 | Một hóa đơn lập 25/3: 929.000đ + điện nước, dịch vụ | 47, 50 |
| T10 | Trả trước, vào 10/3, trả phòng 25/3 | Còn 6 ngày: 348.000đ. Đã trả đủ: hoàn 348.000đ. Chưa trả: hóa đơn nhận phòng còn 929.000đ | 51 |
| T11 | Đổi trả sau sang trả trước cuối tháng 3 | Tháng 3 và tháng 4 mỗi tháng 1.800.000đ. Không ai bị ghi ngày rời | 27, 49 |
| T12 | Trả sau, trả phòng 1/4 | Kỳ 3 đủ tháng. Kỳ 4: 60.000đ + dịch vụ trọn tháng | 40, 47 |
| T13a | T8 nhưng hóa đơn 1/5 (như T7) chưa trả | Giảm 929.000đ, hóa đơn 1/5 còn 1.129.640đ, cần hoàn 0đ. Khách còn phải trả hai hóa đơn: 1.331.460đ | 51, 58 |
| T13b | T8 nhưng mới trả 1.500.000đ cho hóa đơn 1/5 | Hóa đơn 1/5 còn 0đ. Cần hoàn 370.360đ. Còn phải trả hóa đơn cuối 201.820đ | 51, 58 |
| T14 | Đổi giá 1.800.000đ thành 2.000.000đ từ tháng 4 | Hóa đơn 1/4 và 1/5. Trả sau: 1.800.000đ rồi 2.000.000đ. Trả trước: 2.000.000đ cả hai | 22, 45 |
| T15 | Trả trước, trả phòng 1/5 | 30 ngày còn lại: 1.742.000đ. Tiền phòng tháng 5 còn 58.000đ | 51 |
| S1 | T8, rồi cấn trừ hóa đơn cuối bằng tiền cần hoàn | Cấn trừ 201.820đ: hóa đơn cuối hết nợ, còn hoàn 727.180đ, doanh thu không tăng. Cấn trừ quá số cần hoàn: bị từ chối | 65, 67 |
| S2 | B01 gõ 1.432 thay vì 1.342, hóa đơn 2.880.562đ, sửa chỉ số vào ngày hôm sau | Hóa đơn thành 2.692.372đ, ngày lập giữ nguyên. Chưa trả: còn 2.692.372đ. Đã trả 2.000.000đ: còn 692.372đ. Đã trả đủ: còn 0đ, cần hoàn 188.190đ. Kỳ 1/2027 đã có hóa đơn: bị từ chối, kỳ 1 tính ít đi 188.190đ nên tổng hai kỳ đúng | 38 |
| S3 | Người đại diện dọn đi, 2 người ở lại | Đổi người đại diện, rồi ghi ngày rời cho người cũ. Hợp đồng, cọc, nợ giữ nguyên. Ghi ngày rời trước: bị từ chối | 11, 21 |
| S4 | Đổi trả sau sang trả trước bằng tay | Kết thúc 31/3 với lý do "đổi cách thu", phòng tạm "trống", người ở vẫn "đang ở". Lập hợp đồng mới từ 1/4: phòng "đang thuê", hóa đơn nhận phòng 1.800.000đ | 09, 16, 27, 49 |
| S5 | Xóa phòng đang thuê, phòng từng có hợp đồng, dãy còn phòng | Đều bị từ chối | 04, 05 |
| S6 | Mở ứng dụng lần đầu, rồi mở lại sau khi đã tạo | Lần đầu hiện màn hình tạo Admin. Lần sau hiện màn hình đăng nhập | 01 |
| S7 | Đổi đơn giá nước 15.000đ thành 16.000đ sau khi lập T1 | T1 giữ tiền nước 120.000đ | 32 |
| S8 | Case có A05 trống, A08 bảo trì, 18 phòng đang thuê. Tìm "A05", rồi lọc "trống", rồi lọc "bảo trì" | Lần lượt ra đúng A05, A05, A08 | 08 |
| S9 | Phòng B01 có 2 người, một người đã rời. Tìm "B01", rồi tìm theo số điện thoại của người đang ở | Tìm phòng ra cả 2 người, mỗi người ở đúng nhóm. Tìm số điện thoại ra đúng 1 người | 13 |
| S10 | Chủ trọ ghi sự cố "vòi nước rò" ở B02, một lần có ảnh, một lần không ảnh, một lần bỏ trống mô tả | Hai lần đầu lưu được với trạng thái "mới ghi nhận". Lần ba bị từ chối, báo trường mô tả | 70, 73 |
| M1 | Chỉ số điện ban đầu gõ thiếu 100 kWh, đã lập hóa đơn đầu | Sửa được, hóa đơn giảm 209.100đ. Khách đã trả đủ: cần hoàn 209.100đ. Đã có hóa đơn điện nước thứ hai: bị từ chối | 38 |
| M2 | T8, khách trả 100.000đ mà gõ 200.000đ vào hóa đơn cuối | Xóa lần đó, ghi lại 100.000đ: còn 101.820đ. Xóa thanh toán của hóa đơn 1/5: bị từ chối | 66 |
| M3 | T8, lập hóa đơn cuối xong, khách đổi ý | Xóa hóa đơn cuối, số cần hoàn 929.000đ về 0đ, hợp đồng tiếp tục | 94 |
| M4 | Lập hóa đơn kỳ 12 vào 31/12, rồi vào 1/1 | 31/12: bị từ chối. 1/1: được, hạn đóng 5/1 | 40, 63 |
| M5 | Đổi cách thu xong mới thấy sai chỉ số cuối | Sửa chỉ số cuối ở hợp đồng cũ, hóa đơn cuối tính lại. Sửa chỉ số ban đầu ở hợp đồng mới, được khi hợp đồng đó có tối đa một hóa đơn điện nước | 38 |
| M6 | Hợp đồng trả trước nhập sai phòng, đã có hóa đơn nhận phòng | Chưa thu tiền: xóa được, hóa đơn nhận phòng mất theo. Đã thu: bị từ chối | 30 |
| M7 | Cọc 1.800.000đ, hóa đơn cuối còn 500.000đ, trừ vào cọc | Hết nợ, cọc còn 1.300.000đ, doanh thu tháng tăng 500.000đ. Trừ quá số cọc còn lại: bị từ chối | 64, 67 |
| M8 | S1, rồi chủ trọ hoàn nốt 727.180đ tiền mặt | Doanh thu trên ứng dụng không giảm, cao hơn tiền thật giữ đúng 727.180đ (giới hạn 2) | 67 |
| M9 | S2 đã trả đủ 2.880.562đ, cần hoàn 188.190đ, đã cấn trừ hết sang hóa đơn kỳ 1/2027; rồi xóa lần thanh toán 2.880.562đ | Bị từ chối, vì số cần hoàn còn lại sẽ âm. Số liệu giữ nguyên | 65 |
| M10 | Giá 1.800.000đ, đổi 2.000.000đ từ tháng 4, đã lập hóa đơn tháng 4, rồi đổi 2.200.000đ từ tháng 5. Trả sau, chưa thu tiền. Xóa hóa đơn kỳ 4, rồi kỳ 3 | Kỳ 4: xóa được, lập lại vẫn 2.000.000đ. Kỳ 3 (giá 1.800.000đ): bị từ chối. Nếu lần đổi thứ hai quay về 1.800.000đ từ tháng 5: kỳ 3 vẫn bị từ chối, vì hợp đồng cho ra 2.000.000đ ở tháng 3 | 94 |

### Phân quyền, Admin, Người thuê

| Ca | Tình huống | Đáp án | FR |
|---|---|---|---|
| P1 | Admin khóa tài khoản chủ trọ, chủ trọ đăng nhập đúng mật khẩu; sau đó mở khóa | Bị từ chối, báo tài khoản bị khóa. Mở khóa xong đăng nhập được, dữ liệu còn nguyên | 02, 103 |
| P2 | Người đại diện B01 yêu cầu hóa đơn và thanh toán của B02, kể cả gọi thẳng hàm xử lý với mã hóa đơn B02 | Bị từ chối, 0 bản ghi trả về | 100, 110, 111 |
| P3 | Người ở ghép B01 mở ứng dụng | Thấy phòng B01 và sự cố mình gửi. Hợp đồng, hóa đơn, nợ: không thấy, gọi thẳng cũng bị từ chối | 100, 109, 110 |
| P4 | Đổi người đại diện B01 từ X sang Y | Y thấy hợp đồng và mọi hóa đơn của hợp đồng, kể cả hóa đơn cũ. X không còn thấy | 21, 100, 110, 111 |
| P5 | Chỉ còn một Admin đang hoạt động, Admin tự khóa mình hoặc đổi vai trò mình | Bị từ chối. Có Admin thứ hai đang hoạt động thì được, và bị đăng xuất ngay | 103 |
| P6 | Đăng nhập lần lượt 3 vai trò; Admin gọi lập hóa đơn; chủ trọ gọi tạo tài khoản | Mỗi vai trò vào đúng trang chính. Hai lệnh trái quyền bị từ chối | 02, 100, 102 |
| P7 | Người từng đứng tên hợp đồng đã rời, còn nợ, đăng nhập và gửi báo hỏng | Xem được hợp đồng cũ và nợ. Gửi báo hỏng bị từ chối | 100, 109, 111, 112 |
| P8 | Sao lưu, thêm 1 phòng, rồi khôi phục; sau đó thử khôi phục từ một tệp ảnh | Phòng vừa thêm mất, dữ liệu đúng như lúc sao lưu, phải đăng nhập lại, nhật ký có dòng "khôi phục" kèm tên Admin. Tệp ảnh bị từ chối, dữ liệu giữ nguyên | 106, 107, 108 |
| P9 | Admin đặt lại mật khẩu cho người thuê; người thuê đổi mật khẩu | Mật khẩu cũ không vào được. Mật khẩu tạm vào được nhưng chỉ mở phần đổi mật khẩu, đổi xong mới dùng tiếp. Nhập sai mật khẩu hiện tại, hoặc mật khẩu mới trùng mật khẩu hiện tại, thì không đổi được | 101, 104 |
| P10 | Tạo tài khoản thứ hai cho cùng người thuê; đổi vai trò tài khoản đã gắn người thuê | Đều bị từ chối | 102 |
| P11 | Người thuê B01 gửi báo hỏng, chủ trọ đổi thành "đang xử lý" | Người gửi thấy "đang xử lý", không tự đổi được. Người thuê khác không thấy sự cố này | 71, 112 |
| P12 | Admin đổi ngày chốt mặc định thành 28, còn phòng chưa chốt tháng được nhắc | Trang chính của chủ trọ nhắc ngày 28. Chốt hết các phòng của tháng đó thì lời nhắc ẩn. Kỳ và hạn đóng không đổi | 105 |
| P13 | Chủ trọ xóa một lần thanh toán, Admin mở nhật ký | Có dòng ghi tài khoản, hành động, đối tượng, thời điểm; không có số tiền | 108 |
| P14 | Chủ trọ đăng nhập, không đăng xuất, đóng hẳn ứng dụng rồi người khác mở lại | Hiện màn hình đăng nhập, không thấy dữ liệu nào | 02 |
| P15 | Ca T13a, người đại diện mở phần thanh toán | Hóa đơn 1/5: tổng 2.058.640đ, giảm 929.000đ, còn lại 1.129.640đ. Ca T8: hiện cần hoàn 929.000đ | 111 |

## 10. Danh sách màn hình

| # | Màn hình | Vai trò | FR |
|---|---|---|---|
| MH01 | Đăng nhập, kèm tạo Admin lần đầu | Cả ba | 01, 02 |
| MH02 | Trang chính chủ trọ kèm báo cáo | Chủ trọ | 19, 32, 67, 68 |
| MH03 | Dãy và phòng | Chủ trọ | 04, 08, 09 |
| MH04 | Chi tiết phòng | Chủ trọ | 05, 08, 09 |
| MH05 | Danh sách người thuê | Chủ trọ | 13 |
| MH06 | Hồ sơ người thuê | Chủ trọ | 11 |
| MH07 | Danh sách hợp đồng | Chủ trọ | 19 |
| MH08 | Chi tiết hợp đồng | Chủ trọ; Người thuê chỉ xem | 16, 21, 22, 27, 30, 49, 50, 51, 109 |
| MH09 | Chốt điện nước | Chủ trọ | 35, 38 |
| MH10 | Danh sách hóa đơn, lọc còn nợ | Chủ trọ; Người thuê chỉ xem | 40, 63, 110 |
| MH11 | Chi tiết hóa đơn, thu tiền | Chủ trọ; Người thuê chỉ xem | 40, 45, 47, 50, 51, 57, 58, 64, 65, 66, 94, 110, 111 |
| MH12 | Sự cố | Chủ trọ; Người thuê gửi và xem | 70, 71, 112 |
| MH13 | Trang chính người thuê | Người thuê | 109, 111 |
| MH14 | Trang chính Admin kèm nhật ký | Admin | 108 |
| MH15 | Tài khoản | Admin | 102, 103, 104 |
| MH16 | Cấu hình và sao lưu | Admin | 105, 106, 107 |

Hộp thoại, không tính là màn hình: đổi mật khẩu (FR101), bảng giá (FR32), thêm dãy, ghi thanh toán, ghi sự cố, nhập ngày trả phòng. FR73 và FR100 áp dụng cho mọi màn hình.

## 11. Module trình diễn

Mỗi lần trình bày chọn một hoặc vài module, với điều kiện các module ở cột "Cần có trước" đã xong. Chưa xếp theo tuần vì chưa có thông tin.

| Module | FR | Cần có trước | Trình bày được gì |
|---|---|---|---|
| MD01 Đăng nhập, phân quyền | FR01, 02, 73, 100, 101, 102 | Không | Tạo Admin, tạo tài khoản chủ trọ, Admin và Chủ trọ vào đúng trang chính. Vai trò Người thuê chỉ thử được sau MD03 |
| MD02 Dãy, phòng | FR04, 05, 08, 09 | MD01 | Thêm, sửa, xóa, tìm phòng |
| MD03 Người thuê | FR11, 13 | MD02 | Hồ sơ người thuê theo phòng |
| MD04 Hợp đồng | FR16, 19, 21, 22, 30 | MD02, MD03 | Lập hợp đồng, phòng tự đổi trạng thái, cảnh báo hết hạn |
| MD05 Bảng giá | FR32 | MD01 | Sửa 5 đơn giá |
| MD06 Chốt điện nước | FR35, 38 | MD04 | Tự lấy số cũ, chặn số sai |
| MD07 Hóa đơn | FR40, 45, 47, 49, 57, 94 | MD04, MD05, MD06 | Lập hóa đơn, xem trước, chia sẻ |
| MD08 Thu tiền | FR58, 63, 66 | MD07 | Thu một phần, danh sách nợ, thẻ khách nợ quá hạn ở trang chính |
| MD09 Trả phòng | FR27, 50, 51, 64, 65 | MD07, MD08 | Hóa đơn cuối, trừ cọc, cấn trừ, kết thúc hợp đồng |
| MD10 Báo cáo | FR67, 68 | MD02, MD04, MD08 | Doanh thu, biểu đồ thu, phòng trống. Tổng nợ (FR68.2) đã làm ở MD08 |
| MD11 Sự cố | FR70, 71 | MD02 | Ghi và theo dõi sự cố |
| MD12 Người thuê sử dụng | FR109, 110, 111, 112 | MD01, MD03, MD04, MD07, MD08, MD11 | Người thuê chỉ thấy dữ liệu của mình |
| MD13 Admin | FR103, 104, 105, 106, 107, 108 | MD01 | Khóa tài khoản, sao lưu, nhật ký |

Ghi chú khi trình diễn từng phần:
1. Tạo tài khoản (FR102) nằm ở MD01, vì chưa có nó thì chủ trọ không đăng nhập được. Phần gắn tài khoản với người thuê (FR102.1) chỉ thử được sau MD03.
2. Phần phải chờ module sau mới thử đủ:
   - Sau MD04: FR05.1 (hợp đồng), FR08.1, FR09, FR11.1 (hợp đồng), FR11.2.
   - Sau MD07: FR22.1 (phần kiểm hóa đơn), FR22.2 (chọn tháng đã qua mà chưa lập hóa đơn), FR30.1, FR38.3.
   - Sau MD08: phần khách trả dư của FR38.3.
   - Sau MD09: FR47 (khách trả phòng giữa tháng), FR65.2, FR66.1, FR67 (trừ cọc, cấn trừ), FR94.1.
   - Sau MD11: FR05.1 (sự cố), FR11.1 (sự cố).
   - Sau MD13: FR02.3, FR101.1.
3. Bảng nhật ký và hàm ghi nhật ký (FR108) làm sẵn từ MD01, module nào cũng gọi hàm đó. MD13 chỉ thêm màn hình xem.
4. Mỗi lần thêm module thì nạp lại bộ dữ liệu mẫu, không dùng tiếp dữ liệu của lần trước. Ví dụ hợp đồng trả trước lưu khi chưa có MD07 sẽ thiếu hóa đơn nhận phòng, tức thiếu tiền phòng tháng đầu.
5. FR57.1 bỏ dòng tên nhà trọ khi cấu hình chung chưa có.
6. FR68 xếp vào MD10 nhưng làm dần theo dữ liệu đã có: thẻ "Khách nợ quá hạn" (FR68.2) làm ở MD08, biểu đồ tiền thu (FR68.4) và doanh thu (FR67) làm ở MD10.

## 12. Thông tin CSDL cần có (gợi ý cho ERD, chưa phải thiết kế)

13 bảng: 11 bảng cũ và 2 bảng mới của phương án A.

- **TaiKhoan:** thêm VaiTro (ADMIN, CHU_TRO, NGUOI_THUE), TrangThai (hoạt động, khóa), idNguoiThue (để trống được, không trùng), cờ phải đổi mật khẩu. Quan hệ với NguoiThue là 0..1 và 0..1, vì không phải ai cũng có tài khoản.
- **NhatKyHoatDong (mới):** tên đăng nhập và vai trò dạng chữ, hành động, đối tượng, thời điểm.
- **CauHinh (mới):** tên nhà trọ, địa chỉ, số điện thoại, ngày chốt mặc định.
- **SuCo:** trạng thái, tài khoản gửi.
- **HopDong:** người đại diện, cách thu, ngày trả phòng, lý do kết thúc, giá trước, giá mới, tháng áp dụng (chỉ giữ lần đổi giá gần nhất, xem FR94.3).
- **HoaDon:** loại hóa đơn, ngày lập, giá thuê đã dùng, tiền phòng những ngày còn lại, khoản giảm. **ChiTietHoaDon:** loại khoản, chỉ số cũ và mới, đơn giá.
- **ThanhToan:** hình thức trả, gồm cả "trừ vào tiền cọc" và "cấn trừ tiền cần hoàn".
- **NguoiThue:** phòng ở, ngày vào, ngày rời.
- Không đổi so với trước: DayTro, Phong, DichVu, ChiSoDienNuoc.
- Bảng HoaDonDienLuc không thuộc MVP.

## 13. Giới hạn đã biết

1. Admin quên mật khẩu thì không lấy lại được. Chủ trọ và người thuê quên thì nhờ Admin đặt lại.
2. Phần cấn trừ không làm lệch doanh thu. **Phần chủ trọ hoàn bằng tiền mặt thì có:** doanh thu trên ứng dụng cao hơn tiền thật giữ đúng bằng số tiền mặt đã hoàn, vì ứng dụng không ghi khoản hoàn đó.
3. Hoàn tiền mặt xong, ứng dụng vẫn hiện số cần hoàn và vẫn cho cấn trừ. Chủ trọ tự nhớ là đã hoàn.
4. Thanh toán sai ở hóa đơn đã ghi tiền phòng những ngày còn lại: phải xóa hóa đơn cuối trước. Hợp đồng đã kết thúc thì không xóa được hóa đơn cuối nữa, nên không sửa được.
5. Sai chỉ số ban đầu mà đã có từ hai hóa đơn điện nước: phải xóa lần lượt các hóa đơn mới nhất rồi lập lại, hoặc hai bên tự thỏa thuận.
6. Đổi người đại diện không lưu lại người đại diện cũ. Người mới thấy cả hóa đơn cũ của hợp đồng.
7. Không hỗ trợ thay công tơ (P13).
8. Đổi cách thu bằng tay thì phòng tạm hiện "trống" cho tới khi lập hợp đồng mới. Tiền cọc cũ vẫn hiện ở hợp đồng cũ, chủ trọ không được trừ thêm lần nữa, ứng dụng không chặn.
9. Người vào và rời đúng trong một ngày phải được ghi ngày rời bằng tay.
10. Người thuê chỉ dùng được trên máy cài ứng dụng của nhà trọ, chưa xem được trên máy riêng. Hằng ngày vẫn nhận hóa đơn qua Zalo.
11. **Admin là người được tin cậy.** Admin có thể vào dữ liệu của chủ trọ mà chủ trọ không biết, ví dụ tạo thêm một tài khoản Chủ trọ. Nhật ký không chống được Admin cố ý, vì khôi phục bản cũ làm mất các dòng ghi sau lúc sao lưu.
12. Tệp sao lưu không mã hóa và chứa dữ liệu của mọi người, Admin phải tự giữ kín. Ảnh sự cố không nằm trong tệp, nên khôi phục sang máy khác thì mất ảnh.
13. Khôi phục bản cũ thì tài khoản và nhật ký cũng quay về lúc sao lưu.
14. Ứng dụng còn mở mà quên đăng xuất thì người cầm máy vẫn xem được dữ liệu của phiên đó. Ứng dụng không chặn được, phải đăng xuất trước khi đưa máy cho người khác.
15. Hợp đồng chỉ lưu lần đổi giá gần nhất (giá trước, giá sau, tháng áp dụng). Từ lần đổi giá thứ hai, hóa đơn lập theo giá cũ hơn nữa không xóa để lập lại được (FR94.3). Hai bên tự thỏa thuận phần sai.

## 14. Làm thêm nếu còn thời gian

**Không thuộc MVP.** Chỉ làm khi Kỳ duyệt từng mục. Câu yêu cầu giữ nguyên từ bản lần 3. Ca kiểm tra E1–E3 và quy tắc Q-15, Q-16 nằm ở bản lần 3; số mới theo đơn giá 2.091đ ở mục 8.4 của SOURCES.md.

| Nhóm | Mã | Yêu cầu | Nguồn |
|---|---|---|---|
| Kiểm tra tiền điện thu so với hóa đơn điện lực (CT1) | FR74 | Khi chủ trọ nhập hóa đơn điện lực của một kỳ, hệ thống phải lưu tổng tiền và tổng kWh trên hóa đơn đó, mỗi kỳ một bản ghi. | ĐT [S42]; TC [S28] |
| Kiểm tra tiền điện thu so với hóa đơn điện lực (CT1) | FR75 | Khi kỳ đã có hóa đơn điện lực, hệ thống phải hiện "vượt" hoặc "không vượt" kèm chênh lệch = tổng dòng tiền điện trên các hóa đơn đã lập của kỳ, không xét đã trả hay chưa, − tiền hóa đơn điện lực. | ĐT [S42][S46]; TC [S04][S28] |
| Kiểm tra tiền điện thu so với hóa đơn điện lực (CT1) | FR76 | Khi kỳ đã có hóa đơn điện lực, hệ thống phải hiện đơn giá gợi ý = tiền hóa đơn ÷ kWh trên hóa đơn, làm tròn xuống đồng, kèm chữ "tham khảo cho kỳ sau, kỳ sau vẫn phải kiểm lại". | ĐT [S44][S46] |
| Kiểm tra tiền điện thu so với hóa đơn điện lực (CT1) | FR77 | Nếu kỳ còn hợp đồng chưa có hóa đơn, thì hệ thống phải hiện "chưa đủ dữ liệu" thay cho kết quả ở FR75 và FR85. | Nhóm đề xuất, cải tiến từ ĐT [S42] |
| Kiểm tra tiền điện thu so với hóa đơn điện lực (CT1) | FR85 | Khi kỳ đã có hóa đơn điện lực, hệ thống phải hiện phần chênh = kWh trên hóa đơn − tổng kWh các phòng, với nhãn "điện dùng chung, chủ trọ dùng hoặc hao hụt" khi từ 0 trở lên, nhãn "lệch ngày chốt hoặc sai số liệu" khi âm. | ĐT [S46] |
| Hóa đơn tự giải thích (CT2) | FR78 | Khi hiện hoặc chia sẻ hóa đơn, hệ thống phải ghi mức tăng giảm của từng khoản so với hóa đơn kỳ liền trước của cùng hợp đồng. | Nhóm đề xuất, cải tiến từ ĐT [S34][S44]; Case: KK1; TC [S16] |
| Hóa đơn tự giải thích (CT2) | FR79 | Nếu đơn giá của một khoản khác kỳ liền trước, thì hệ thống phải ghi cả đơn giá cũ và đơn giá mới. | Nhóm đề xuất, cải tiến từ ĐT [S44] |
| Hóa đơn tự giải thích (CT2) | FR80 | Nếu tiền phòng tính theo ngày ở, thì hệ thống phải ghi số ngày ở cạnh khoản tiền phòng. | Nhóm đề xuất, cải tiến từ ĐT [S34][S44] |
| Hóa đơn tự giải thích (CT2) | FR81 | Nếu hợp đồng chưa có hóa đơn kỳ liền trước, thì hệ thống phải bỏ phần so sánh. | Nhóm đề xuất, cải tiến từ ĐT [S44] |
| Việc cần làm (CT3) | FR82 | Khi mở màn tổng quan, hệ thống phải hiện số lượng của 5 loại việc: phòng chưa chốt số, phòng chưa lập hóa đơn, phòng còn nợ, hợp đồng sắp hoặc đã hết hạn, sự cố chưa xử lý xong. | ĐT [S41][S43]; Case: KK2, KK3, KK7 |
| Việc cần làm (CT3) | FR83 | Khi chủ trọ chọn một loại việc, hệ thống phải mở danh sách tương ứng. | ĐT [S43] |
| Đổi cách thu tự động (LS) | FR29 | Khi hợp đồng kết thúc với lý do "đổi cách thu", hệ thống phải kết thúc hợp đồng cũ và lưu hợp đồng nối tiếp trong cùng một lần lưu. | Case: C-1c, C-13 |
| Đổi cách thu tự động (LS) | FR87 | Nếu lý do là "đổi cách thu" mà ngày trả phòng không phải ngày cuối tháng, thì hệ thống phải từ chối kết thúc hợp đồng. | Case: C-1c |
| Đổi cách thu tự động (LS) | FR88 | Khi lưu hợp đồng nối tiếp, hệ thống phải đặt ngày bắt đầu là ngày 1 của tháng liền sau, giữ nguyên phòng và người đại diện. | Case: C-1c |
| Đổi cách thu tự động (LS) | FR89 | Khi lưu hợp đồng nối tiếp, hệ thống phải chuyển toàn bộ tiền cọc còn lại (QT8) của hợp đồng cũ thành tiền cọc của hợp đồng nối tiếp. | Case: C-1c, C-9 |
| Đổi cách thu tự động (LS) | FR90 | Khi lưu hợp đồng nối tiếp, hệ thống phải đặt chỉ số ban đầu bằng chỉ số cuối của hợp đồng cũ. | Case: C-1c, C-4 |
| Đổi cách thu tự động (LS) | FR91 | Khi chỉ số cuối của hợp đồng cũ được sửa, hệ thống phải cập nhật chỉ số ban đầu của hợp đồng nối tiếp theo chỉ số đó. | Case: KK1, C-4 |
| Đổi cách thu tự động (LS) | FR98 | Khi chủ trọ mở màn hình lập hợp đồng nối tiếp, hệ thống phải điền sẵn giá thuê đang áp dụng và số xe của hợp đồng cũ. | Case: C-1c |
| Đánh dấu đã hoàn (LS) | FR96 | Khi chủ trọ đánh dấu "đã hoàn ngoài ứng dụng", hệ thống phải lưu số tiền, tối đa bằng số cần hoàn còn lại (QT7), và ngày hoàn. | Case: C-1b |
| Hỏi lại khi lượng dùng gấp đôi (LS) | FR39 | Nếu hợp đồng đã có ít nhất một kỳ trước và lượng dùng từ gấp đôi mức bình quân các kỳ trước, thì hệ thống phải hỏi xác nhận trước khi lưu. | ĐT [S40]; Case: KK1 |

**Ý chưa làm, chưa có mã FR:** tự khóa màn hình sau vài phút không thao tác (Kỳ chốt 01/01/2027: chưa cần).

Định nghĩa chỉ dùng ở phần này: KT8 là tổng tiền và tổng kWh trên hóa đơn điện lực lớn hơn 0. Nhóm kiểm tra tiền điện cần thêm bảng HoaDonDienLuc. Nhóm đổi cách thu tự động cần thêm cách sửa hợp đồng nối tiếp nhập sai, nới FR16.1, chặn FR30 và FR38 với hợp đồng nối tiếp, trừ tiền cọc đã chuyển ở QT8 và số đã hoàn ở QT7.

## 15. Câu thay cho hồ sơ case Bước 1 (áp dụng khi làm tiếp file Word)

| Chỗ | Câu mới |
|---|---|
| Mục 1, câu về khảo sát | "Nhóm đã đối chiếu quy mô, giá phòng và đơn giá điện nước của cơ sở giả định với dữ liệu thứ cấp có trích dẫn nguồn. Nhóm không tự khảo sát; các số liệu chưa có nguồn công bố được giữ là giả định." |
| Mục 1, bảng đơn giá | Điện 2.091đ/kWh. Kèm nguyên văn câu ghi chú ở CN5, mục 3 |
| Mục 3.2, ví dụ B01 | Điện (1.342 − 1.250) × 2.091 = 192.372đ. Tổng B01 = 2.692.372đ |
| Mục 1, quy định 2, câu cuối | "Hóa đơn theo kỳ có hạn đóng là ngày 5. Hợp đồng trả trước có thêm hóa đơn nhận phòng, đến hạn vào ngày bắt đầu hợp đồng. Hóa đơn cuối đến hạn trong ngày trả phòng." |
| Mục 2 | "Hệ thống có ba actor: Admin, Chủ trọ và Người thuê. Thợ sửa chữa là tác nhân nghiệp vụ, không dùng ứng dụng." |
| Mục 3.1 bước 1 và 2 | "Khách liên hệ hỏi phòng. Chủ trọ tra sổ để biết phòng trống và cho khách xem phòng." "Hai bên thống nhất giá, ngày vào, tiền cọc; người thuê chọn trả tiền phòng trước hoặc sau." |
| Mục 3.2 bước 2 | "Chủ trọ nhập số liệu vào Excel và tra chỉ số tháng trước để tính lượng tiêu thụ." |
| KK4 | "Mỗi kỳ chốt số vào ngày 1 mất khoảng 3–4 giờ (số giả định, sẽ đo lại khi dùng thử)" |
| Mục 5, tài khoản | "Người dùng phải đăng nhập trước khi sử dụng. Khi mở lần đầu, ứng dụng tạo tài khoản Admin. Admin tạo tài khoản cho chủ trọ và người thuê, khóa hoặc mở khóa tài khoản, đặt lại mật khẩu, cấu hình thông tin nhà trọ, sao lưu và khôi phục dữ liệu, xem nhật ký hoạt động. Mỗi vai trò chỉ thấy và làm được những việc thuộc quyền của mình." |
| Mục 5, người thuê | "Người thuê có tài khoản đăng nhập trên máy của nhà trọ để xem phòng đang ở và gửi báo hỏng. Người đại diện xem thêm được hợp đồng, hóa đơn, các lần thanh toán và số còn nợ của hợp đồng mình đứng tên. Người thuê không xem được dữ liệu của người khác." |
| Mục 5, chia sẻ hóa đơn | "Chủ trọ xem lại rồi chia sẻ hóa đơn dạng văn bản hoặc ảnh cho người thuê qua Zalo." |
| Mục 5, hạn đóng | "Hạn đóng là ngày 5 của tháng liền sau kỳ." |
| Mục 5, khoản giảm | Thêm: "Khoản giảm chỉ là phần trừ được vào số chưa trả, số cần hoàn được ghi riêng." Và: "Ngoài việc tính lại do sửa chỉ số nhập sai, đây là trường hợp duy nhất được giảm tiền trên hóa đơn đã lưu." |
| Mục 5, sửa sai | "Khi phát hiện chỉ số nhập sai, chủ trọ sửa lại chỉ số nếu chưa có hóa đơn sau dùng chỉ số đó, và ứng dụng tính lại hóa đơn. Nếu sai khoản khác, chủ trọ xóa hóa đơn mới nhất chưa có thanh toán rồi lập lại. Lần thanh toán nhập sai có thể được xóa để ghi lại." |
| Mục 5, cấn trừ | "Nếu khách còn hóa đơn chưa trả, chủ trọ có thể cấn trừ bằng số cần hoàn của cùng hợp đồng. Khoản cấn trừ không tính vào doanh thu." |
| Mục 5, đổi cách thu | "Hợp đồng mới được lập ngay sau khi kết thúc hợp đồng cũ; trong khoảng giữa, phòng tạm hiện là trống. Tiền cọc còn lại được tính là cọc của hợp đồng mới, không thu lại; chỉ số cuối là chỉ số ban đầu của hợp đồng mới." |
| Mục 6, mục tiêu 1 | "Giảm ít nhất 50% thời gian chốt điện nước và tính tiền cho 18 phòng đang thuê so với làm tay." |
| Mục 6, sau mục tiêu | "Mục tiêu 3 được đo bằng bộ dữ liệu mẫu biết trước đáp án, danh sách của ứng dụng phải khớp 100%. Mục tiêu 4 được đo bằng cách bật chế độ máy bay và chạy đủ 10 chức năng." |
| Mục 7, trong phạm vi | 10 chức năng lõi, thêm phân quyền, phần Admin và phần Người thuê trên cùng một máy. Đổi "một người dùng" thành "ba vai trò" |
| Mục 7, ngoài phạm vi | Bỏ "tài khoản cho người thuê". Thêm "người thuê dùng trên máy riêng, chụp và lưu ảnh giấy tờ tùy thân, nhắn tin nhắc nợ" |
| Mục 7, mở rộng | Bỏ "sao lưu và khôi phục", vì đã vào MVP |

## 16. Mã bản lần 3 đi đâu

| Số phận | Mã |
|---|---|
| Giữ mã (35) | FR01, 02, 04, 05, 08, 09, 11, 13, 16, 19, 21, 22, 27, 30, 32, 35, 38, 40, 45, 47, 49, 50, 51, 57, 58, 63, 64, 65, 66, 67, 68, 70, 71, 73, 94 |
| Gộp thành tiêu chí (44) | FR03, 06, 07, 10, 12, 14, 15, 17, 18, 20, 23, 24, 25, 26, 28, 31, 33, 34, 36, 37, 41, 42, 43, 44, 46, 48, 52, 53, 54, 55, 56, 59, 60, 61, 62, 69, 72, 84, 86, 92, 93, 95, 97, 99. Tìm chữ "cũ FRxx" ở mục 3 |
| Làm thêm (20) | FR29, 39, 74–83, 85, 87–91, 96, 98 |
| Mới (13) | FR100–FR112 |

## 17. Lịch sử

| Bản | Thay đổi |
|---|---|
| Lần 1 đến 3, 01/01/2027 | Xem SRS-v3-truoc-cat-gop.md. Bản lần 3: 99 FR, 12 NFR, một actor |
| Lần 4, 01/01/2027 | Phương án A, 3 actor. 48 FR, 14 NFR, 16 màn hình. Thêm ma trận quyền, tiêu chí chấp nhận, module trình diễn, ca P1–P13, M6–M9, S7. Chuyển ca E1–E3 theo phần làm thêm. Đơn giá điện đổi sang 2.091đ, tính lại mọi ca có tiền điện |
| Lần 4, sửa vòng 1, 01/01/2027 | Sửa S4-01 đến S4-11. Thêm tiêu chí FR02.5, FR94.3, FR103.2, FR108.3, FR111.2, ca S8–S10, M10, P14, P15, giới hạn 14, 15. Không thêm FR, màn hình hay bảng |
| Lần 4, bổ sung ngày lập, 01/01/2027 | Kỳ chọn thêm ngày lập hóa đơn: thêm FR40.8, FR57.2, FR110.2, sửa FR38.3, ca T1, S2 và mục 12. Kỳ chốt giữ quy tắc FR94.3, 13 bảng. Không thêm FR, màn hình hay bảng |
| Lần 4, khớp code MD01, 01/01/2027 | Thêm FR02.6, FR101.2, sửa ca P9. Không thêm FR, màn hình hay bảng |
| Lần 4, khớp code MD02, 01/01/2027 | KT2 ghi rõ tên dãy và mã phòng không phân biệt chữ hoa và chữ thường. Không thêm FR, màn hình hay bảng |
| Lần 4, khớp code MD03 và thiết kế hướng C, 01/01/2027 | Thêm FR58.4, FR68.1 đến FR68.4. FR11.2 thêm luật chuyển phòng của người đứng tên hợp đồng. KT4 chặn ngày rời sau ngày hiện tại. MD10 cần thêm MD04. Chờ Kỳ xem lại: luật mới ở KT4. Nhãn của hợp đồng qua ngày kết thúc (FR19.1) đổi từ "quá hạn" thành "hết hạn", nghĩa giữ nguyên, để không lẫn với hóa đơn "Quá hạn". Không thêm FR, màn hình hay bảng |
| Lần 4, Kỳ chốt nhãn và trần giá, 01/01/2027 | Kỳ đồng ý nghĩa của nhãn "Nợ", "Quá hạn" (FR58.4), chữ "Khách nợ quá hạn" (FR68.2) và trần giá phòng. KT5 thêm mức tối đa 100.000.000đ một tháng cho giá phòng, giá thuê. Không thêm FR, màn hình hay bảng |
| Lần 4, khớp code MD04, 01/01/2027 | Thêm FR19.2, FR21.4, FR21.5, FR22.2. FR22.1 ghi rõ lần đổi giá chưa dùng sửa được những gì. Coordinator tự duyệt, Kỳ xem lại được. Không thêm FR, màn hình hay bảng |
| Lần 4, khớp code MD05 và MD06, 01/01/2027 | FR105.1 ghi rõ ngày chốt ứng với tháng nào và khi nào lời nhắc ẩn, sửa ca P12. Coordinator tự duyệt, Kỳ xem lại được. Không thêm FR, màn hình hay bảng |
| Lần 4, khớp code MD07, 01/01/2027 | FR22.1 thêm câu về dời tháng đổi giá khi giá mới bằng giá trước. Coordinator tự duyệt, Kỳ xem lại được. Không thêm FR, màn hình hay bảng |
| Lần 4, khớp code MD08, 01/01/2027 | Ghi rõ thẻ "Khách nợ quá hạn" (FR68.2) làm ở MD08, biểu đồ và doanh thu vẫn ở MD10. Coordinator tự duyệt, Kỳ xem lại được. Không thêm FR, màn hình hay bảng |
