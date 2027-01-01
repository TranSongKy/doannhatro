# Hồ sơ case và mô tả bài toán

> **BẢN ĐỒNG BỘ 01/01/2027, CHỜ KỲ XEM LẠI.** Dựa trên bản Bước 1 Kỳ đã duyệt, đổi 3 việc theo quyết định sau đó của Kỳ: giá điện, 3 actor theo phương án A, và dùng dữ liệu thứ cấp thay cho khảo sát. Ngoài ra sửa 5 chỗ ở mục 5 và 6 cho khớp SRS: tự đổi mật khẩu, hạn đóng, khoản giảm và sửa sai, cấn trừ, mục tiêu 1. Khi có chỗ chi tiết khác nhau thì theo SRS.md.

## 1. Giới thiệu cơ sở

> **Lưu ý:** "Nhà trọ Minh Khang" là **cơ sở giả định** do nhóm xây dựng để làm bối cảnh cho đồ án. Tên cơ sở, chủ trọ và các số liệu dưới đây không phải của cơ sở có thật. Nhóm đã đối chiếu quy mô, giá phòng và đơn giá điện nước của cơ sở giả định với dữ liệu thứ cấp có trích dẫn nguồn (SOURCES.md). Nhóm không tự khảo sát; các số liệu chưa có nguồn công bố được giữ là giả định.

Nhà trọ Minh Khang là cơ sở cho thuê phòng quy mô hộ gia đình tại phường Phú Lợi, TP. Hồ Chí Minh (trước đây thuộc TP. Thủ Dầu Một, tỉnh Bình Dương), gần Trường Đại học Thủ Dầu Một. Người thuê chủ yếu là sinh viên và người đi làm. Ông Nguyễn Minh Khang, 52 tuổi, vừa là chủ vừa trực tiếp quản lý, không thuê nhân viên. Ông dùng điện thoại Android, quen Zalo và biết Excel cơ bản.

**Phòng: 2 dãy, 20 phòng**

| Phòng | Số phòng | Giá/tháng |
|---|---|---|
| A01–A05 | 5 | 1.800.000đ |
| A06–A10 | 5 | 2.000.000đ |
| B01–B06 | 6 | 2.200.000đ |
| B07–B10 | 4 | 2.500.000đ |

Hiện có 18 phòng đang thuê với 40 người, 1 phòng trống (A05), 1 phòng bảo trì (A08). Tiền phòng thu mỗi tháng là 38.400.000đ, chưa gồm điện nước và dịch vụ.

**Đơn giá dịch vụ**

| Dịch vụ | Đơn giá | Tính theo |
|---|---|---|
| Điện | 2.091đ | kWh |
| Nước | 15.000đ | m³ |
| Internet | 50.000đ | phòng/tháng |
| Rác | 30.000đ | phòng/tháng |
| Gửi xe | 50.000đ | xe/tháng |

> Đơn giá điện mặc định 2.091đ/kWh do nhóm tính từ giá điện sinh hoạt bậc 1 (1.901đ/kWh theo Quyết định 2892/QĐ-BCT) cộng thuế GTGT 10%, làm tròn xuống. Pháp luật không quy định giá tối đa theo kWh cho người thuê trọ, mà yêu cầu tổng tiền điện chủ trọ thu không vượt hóa đơn của điện lực (khoản 5 Điều 12 Thông tư 60/2025/TT-BCT). Trong hồ sơ giả định, chủ trọ đã kê khai đủ 40 người thuê, được tính 10 định mức, và hóa đơn điện lực kỳ 12/2026 tính thuế 10%. Chủ trọ phải chỉnh lại đơn giá khi giá điện hoặc thuế thay đổi.

**Quy định của nhà trọ**
1. Hợp đồng 6 hoặc 12 tháng, đặt cọc 1 tháng tiền phòng. Giá thuê được ghi trong hợp đồng; hiện các phòng đang thuê đều có giá thuê bằng giá trong bảng trên.
2. Khi ký hợp đồng, người thuê được chọn trả tiền phòng trước hoặc trả sau; phòng B01 trong ví dụ ở mục 3.2 chọn trả sau. Ngày 1 hằng tháng, chủ trọ chốt điện nước và lập hóa đơn. Điện nước và dịch vụ tính cho tháng vừa qua. Tiền phòng tính cho tháng vừa qua nếu trả sau, cho tháng mới nếu trả trước. Hạn đóng tiền là ngày 5.
3. Mỗi phòng có một người đại diện đứng tên hợp đồng.
4. Tháng khách vào giữa chừng, tiền phòng tính theo số ngày ở, hoặc theo số tiền khác nếu hai bên có thỏa thuận. Tháng khách trả phòng giữa chừng cũng tính như vậy đối với hợp đồng trả sau. Với hợp đồng trả trước, tiền phòng của những ngày sau ngày trả phòng được trừ vào phần khách chưa trả, còn phần khách đã trả dư thì chủ trọ hoàn trực tiếp cho khách.

## 2. Các actor

| Đối tượng | Vai trò trong nghiệp vụ | Dùng phần mềm? |
|---|---|---|
| **Admin** | Cài và trông coi ứng dụng: quản lý tài khoản, cấu hình chung, sao lưu và khôi phục, xem nhật ký. Không thu tiền, không lập hóa đơn | **Có** |
| **Chủ trọ** | Quản lý phòng, hợp đồng, chốt số, thu tiền, xử lý sự cố | **Có, là actor chính** |
| **Người thuê** | Thuê phòng, nhận hóa đơn, trả tiền, báo hỏng | **Có, đăng nhập trên máy của nhà trọ**, chỉ thấy dữ liệu của mình; hằng ngày vẫn nhận hóa đơn qua Zalo |
| Thợ sửa chữa | Sửa sự cố khi chủ trọ gọi | Không |

Hệ thống có ba actor: **Admin**, **Chủ trọ** và **Người thuê**, dùng chung ứng dụng trên một máy. Với nhà trọ nhỏ, một người có thể giữ cả tài khoản Admin và tài khoản Chủ trọ. Thợ sửa chữa là tác nhân nghiệp vụ, không phải actor của hệ thống, vì không thao tác trên ứng dụng.

## 3. Quy trình nghiệp vụ hiện tại (sổ tay + Excel)

**3.1. Thuê phòng và trả phòng**
1. Khách gọi điện hoặc đến hỏi. Chủ trọ lật sổ xem phòng nào trống rồi dẫn đi xem.
2. Hai bên thống nhất giá, ngày vào, tiền cọc.
3. Chủ trọ chụp giấy tờ tùy thân, ký hợp đồng giấy, nhận cọc.
4. Chủ trọ ghi tên, số điện thoại, ngày vào, số xe và chỉ số điện nước ban đầu vào sổ.
5. Khi hết hạn, hai bên gia hạn hoặc trả phòng. Nếu trả phòng, chủ trọ chốt chỉ số cuối, trừ nợ và hư hỏng vào cọc rồi hoàn phần còn lại.

**3.2. Chốt điện nước và tính tiền (ngày 1)**
1. Chủ trọ đi từng phòng, đọc công tơ điện và đồng hồ nước, ghi vào sổ.
2. Tối về nhập Excel, dò lại chỉ số tháng trước để tính lượng tiêu thụ.
3. Cộng tiền phòng, điện, nước, internet, rác, gửi xe cho từng phòng.
4. Soạn tin nhắn riêng cho từng phòng rồi gửi qua Zalo.

*Ví dụ phòng B01, kỳ 12/2026, có 2 xe:*

| Khoản | Cách tính | Thành tiền |
|---|---|---|
| Tiền phòng | | 2.200.000đ |
| Điện | (1.342 − 1.250) × 2.091 | 192.372đ |
| Nước | (318 − 310) × 15.000 | 120.000đ |
| Internet, rác | 50.000 + 30.000 | 80.000đ |
| Gửi xe | 2 × 50.000 | 100.000đ |
| **Tổng** | | **2.692.372đ** |

**3.3. Thu tiền (ngày 1 đến ngày 5)**
1. Người thuê trả tiền mặt hoặc chuyển khoản, có thể trả một phần.
2. Chủ trọ đánh dấu vào sổ. Khoản chuyển khoản phải dò lại lịch sử ngân hàng.
3. Sau ngày 5, chủ trọ lật sổ tìm phòng chưa đóng đủ và nhắn nhắc.
4. Khoản còn thiếu được ghi chú bên lề sổ để thu sau.

**3.4. Xử lý sự cố**
1. Người thuê gọi điện hoặc nhắn Zalo báo hỏng.
2. Chủ trọ đến xem, tự sửa hoặc gọi thợ.
3. Sửa xong báo lại miệng. Không có sổ theo dõi sự cố riêng.

## 4. Khó khăn

| Mã | Khó khăn | Hậu quả | Chức năng lõi giải quyết |
|---|---|---|---|
| KK1 | Chép tay chỉ số, tính trên Excel | Nhầm số, tính sai tiền, tranh cãi với người thuê | 5, 6, 7 |
| KK2 | Ghi nợ rải rác bên lề sổ | Quên ai còn nợ, nợ bao nhiêu | 8 |
| KK3 | Hợp đồng giấy, không ai nhắc | Quên hợp đồng sắp hết hạn, bị động khi khách trả phòng | 4 |
| KK4 | Làm từng phòng bằng tay | Cuối tháng mất khoảng 3–4 giờ (số giả định, sẽ đo lại khi dùng thử) | 6, 7 |
| KK5 | Thông tin nằm ở sổ, Excel, Zalo | Tra cứu phòng và người thuê chậm | 2, 3 |
| KK6 | Không tổng hợp số liệu | Không biết ngay doanh thu, tổng nợ, số phòng trống | 9 |
| KK7 | Báo hỏng qua lời nói, tin nhắn | Quên sửa, không có lịch sử sự cố | 10 |

## 5. Mô tả bài toán bằng lời

Nhà trọ Minh Khang (cơ sở giả định) có nhu cầu xây dựng một ứng dụng trên điện thoại Android giúp chủ trọ quản lý toàn bộ hoạt động cho thuê phòng, thay cho sổ tay và Excel.

Để bảo vệ dữ liệu, mọi người dùng phải đăng nhập bằng **tài khoản** trước khi sử dụng. Mỗi tài khoản có một vai trò là Admin, Chủ trọ hoặc Người thuê, và chỉ thấy, làm được những việc thuộc quyền của vai trò đó. Khi mở lần đầu, ứng dụng tạo tài khoản Admin. Admin tạo tài khoản cho chủ trọ và người thuê, khóa hoặc mở khóa tài khoản, đặt lại mật khẩu, cấu hình thông tin nhà trọ, sao lưu và khôi phục dữ liệu, xem **nhật ký hoạt động**. Người dùng ở cả ba vai trò tự đổi được mật khẩu của mình.

Nhà trọ gồm nhiều **dãy trọ**, mỗi dãy có nhiều **phòng**. Mỗi phòng có mã phòng, giá niêm yết và một trong ba trạng thái: trống, đang thuê hoặc bảo trì. Hợp đồng chỉ được lập cho phòng trống. Phòng tự chuyển sang đang thuê khi chủ trọ lập hợp đồng và tự trở về trống khi hợp đồng kết thúc. Trạng thái bảo trì do chủ trọ tự bật, tắt và chỉ áp dụng cho phòng không có hợp đồng còn hiệu lực. Chủ trọ có thể thêm, sửa, xóa và tìm kiếm phòng.

Khi có khách thuê, chủ trọ lưu thông tin **người thuê** gồm họ tên, số điện thoại, số giấy tờ tùy thân, phòng ở, ngày vào và ngày rời. Người chưa có ngày rời là người đang ở, người đã có ngày rời là người đã rời đi. Một phòng có thể có nhiều người ở, nhưng chỉ một người đại diện đứng tên **hợp đồng**. Hợp đồng ghi phòng thuê, ngày bắt đầu, ngày kết thúc, giá thuê đã thỏa thuận, cách thu tiền phòng (trả sau hoặc trả trước), tiền cọc, số xe gửi và chỉ số điện nước ban đầu. Cách thu tiền phòng do người thuê chọn khi ký hợp đồng và được chủ trọ ghi nhận vào ứng dụng. Giá niêm yết của phòng chỉ là giá gợi ý khi lập hợp đồng mới. Hóa đơn luôn tính theo giá thuê trong hợp đồng, nên việc đổi giá niêm yết không ảnh hưởng đến khách đang ở. Tại một thời điểm, mỗi phòng chỉ có tối đa một hợp đồng còn hiệu lực, còn các hợp đồng cũ được giữ lại để tra cứu.

Hợp đồng còn từ 30 ngày trở xuống phải được cảnh báo để chủ trọ chủ động gia hạn hoặc tìm khách mới. Khi gia hạn, chủ trọ cập nhật ngày kết thúc mới trên chính hợp đồng đang có, không lập hợp đồng mới. Nếu hai bên thỏa thuận lại giá thuê, chủ trọ ghi giá mới kèm tháng bắt đầu áp dụng. Tiền phòng của các tháng trước tháng đó vẫn tính theo giá cũ, tiền phòng từ tháng đó trở đi tính theo giá mới, không phụ thuộc ngày lập hóa đơn. Tháng áp dụng phải là tháng mà tiền phòng chưa được lập hóa đơn. Khi giá mới chưa được dùng trên hóa đơn nào, chủ trọ có thể sửa lại giá đó nhưng chưa thể ghi thêm một lần đổi giá khác.

Cách thu tiền phòng không đổi trong suốt hợp đồng. Muốn đổi, chủ trọ kết thúc hợp đồng vào ngày cuối tháng và lập hợp đồng mới từ ngày 1 tháng sau. Hợp đồng chỉ hết hiệu lực khi chủ trọ kết thúc hợp đồng trên ứng dụng. Vì vậy, nếu đã qua ngày kết thúc mà khách vẫn ở và chưa gia hạn, hợp đồng vẫn còn hiệu lực và được cảnh báo là hết hạn, phòng vẫn ở trạng thái đang thuê, hóa đơn vẫn được lập hằng tháng theo giá thuê trong hợp đồng.

Chủ trọ tự cấu hình đơn giá các **dịch vụ** gồm điện, nước, internet, rác và gửi xe. Ngày 1 hằng tháng, chủ trọ ghi **chỉ số điện nước** mới của từng phòng đang thuê, mỗi lần ghi gắn với hợp đồng còn hiệu lực của phòng. Ở kỳ đầu tiên của hợp đồng, chỉ số cũ là chỉ số ban đầu do chủ trọ nhập khi lập hợp đồng. Từ kỳ thứ hai, chỉ số cũ được lấy tự động từ kỳ trước của cùng hợp đồng. Chỉ số mới không được nhỏ hơn chỉ số cũ.

Từ các chỉ số này, ứng dụng lập **hóa đơn** cho từng hợp đồng, mỗi hợp đồng một hóa đơn trong một kỳ, mỗi kỳ là một tháng. Hóa đơn của kỳ tháng này được lập vào ngày 1 tháng sau. Điện, nước và các dịch vụ khác luôn tính cho tháng của kỳ. Riêng tiền phòng phụ thuộc cách thu: hợp đồng trả sau thu tiền phòng của chính tháng đó, hợp đồng trả trước thu tiền phòng của tháng kế tiếp. Hóa đơn được lập cho các kỳ từ tháng có ngày bắt đầu hợp đồng đến tháng khách trả phòng. Nếu trong một kỳ có khách cũ trả phòng và khách mới vào, phòng đó có hai hóa đơn của kỳ, thuộc hai hợp đồng khác nhau.

Hóa đơn gồm nhiều dòng **chi tiết hóa đơn**, mỗi dòng ghi tên khoản thu, số lượng, đơn giá và thành tiền. Các khoản thu gồm tiền phòng và tiền các dịch vụ. Tiền phòng không phải là dịch vụ mà được lấy theo giá thuê trong hợp đồng. Tiền điện bằng chỉ số điện mới trừ chỉ số điện cũ, nhân với đơn giá điện. Tiền nước bằng chỉ số nước mới trừ chỉ số nước cũ, nhân với đơn giá nước. Tiền internet và tiền rác là mức cố định cho mỗi phòng trong một tháng. Tiền gửi xe bằng số xe ghi trong hợp đồng nhân với đơn giá gửi xe. Tổng tiền hóa đơn là tổng các khoản có trên hóa đơn đó. Đơn giá được lưu lại ngay trên hóa đơn, nên khi chủ trọ đổi giá dịch vụ, các hóa đơn cũ không bị thay đổi. Chủ trọ xem lại rồi chia sẻ hóa đơn cho người thuê qua Zalo.

Ở tháng khách vào giữa chừng, và ở tháng khách trả phòng giữa chừng của hợp đồng trả sau, ứng dụng tự tính tiền phòng theo số ngày ở và điền sẵn vào hóa đơn. Số tiền này bằng giá thuê áp dụng cho tháng đó nhân với số ngày ở trong tháng, chia cho số ngày thực tế của tháng đó, rồi làm tròn đến nghìn đồng gần nhất. Số ngày ở tính từ ngày bắt đầu hợp đồng, hoặc từ ngày 1 nếu khách đã ở từ tháng trước, đến ngày trả phòng, hoặc đến ngày cuối tháng nếu khách còn ở, tính cả ngày đầu và ngày cuối. Chủ trọ có thể giữ nguyên số tiền điền sẵn hoặc sửa lại theo thỏa thuận trước khi lưu hóa đơn. Tiền internet, rác và gửi xe của các tháng này vẫn thu trọn tháng.

Với hợp đồng trả trước, tiền phòng tháng đầu được thu bằng một hóa đơn nhận phòng, lập một lần duy nhất khi lập hợp đồng. Hóa đơn này chỉ gồm tiền phòng của tháng có ngày bắt đầu hợp đồng, không có điện nước và dịch vụ, nên không tính vào kỳ nào. Khi khách trả phòng, hóa đơn cuối của hợp đồng trả trước không có dòng tiền phòng, vì tiền phòng của tháng đó đã nằm trên một hóa đơn lập trước. Đó là hóa đơn của kỳ liền trước, hoặc hóa đơn nhận phòng nếu khách vào và trả phòng trong cùng một tháng.

Nếu khách trả trước rời đi trước ngày cuối tháng, ứng dụng tính tiền phòng của những ngày còn lại, là các ngày từ ngày liền sau ngày trả phòng đến hết tháng. Số tiền này bằng giá thuê áp dụng cho tháng đó nhân với số ngày còn lại, chia cho số ngày thực tế của tháng, rồi làm tròn đến nghìn đồng gần nhất. Chủ trọ có thể sửa lại theo thỏa thuận, nhưng không vượt quá tiền phòng đã ghi trên hóa đơn chứa tiền phòng của tháng đó. Ứng dụng trừ số tiền này vào phần chưa trả của chính hóa đơn đó, dù là hóa đơn theo kỳ hay hóa đơn nhận phòng. Nếu số tiền này lớn hơn phần chưa trả, hóa đơn được coi là đã thu đủ, còn phần vượt quá được hiển thị là số cần hoàn cho khách và việc hoàn thực hiện ngoài ứng dụng. Khoản giảm được ghi riêng trên hóa đơn, không phải là thanh toán và không tính vào doanh thu. Khoản giảm chỉ là phần trừ được vào số chưa trả, số cần hoàn được ghi riêng. Ngoài việc tính lại do sửa chỉ số nhập sai, đây là trường hợp duy nhất được giảm tiền trên hóa đơn đã lưu. Nếu khách còn hóa đơn chưa trả, chủ trọ có thể cấn trừ bằng số cần hoàn của cùng hợp đồng. Khoản cấn trừ không tính vào doanh thu.

Khi phát hiện chỉ số nhập sai, chủ trọ sửa lại chỉ số nếu chưa có hóa đơn sau dùng chỉ số đó, và ứng dụng tính lại hóa đơn. Nếu sai khoản khác, chủ trọ xóa hóa đơn mới nhất chưa có thanh toán rồi lập lại. Lần thanh toán nhập sai có thể được xóa để ghi lại.

Khi người thuê trả tiền, chủ trọ ghi nhận **thanh toán** gồm số tiền, ngày trả và hình thức trả. Một hóa đơn có thể trả nhiều lần. Số tiền còn lại của hóa đơn bằng tổng tiền trừ khoản giảm khi trả phòng, nếu có, và trừ các lần thanh toán. Từ đó, ứng dụng xác định hóa đơn chưa thu, thu một phần hay đã thu đủ. Hạn đóng là ngày 5 của tháng liền sau kỳ. Riêng hóa đơn nhận phòng đến hạn vào ngày bắt đầu hợp đồng, hóa đơn cuối đến hạn ngay trong ngày trả phòng. Nợ là số tiền còn lại của hóa đơn đã qua hạn đóng, tính từ ngày liền sau hạn đóng. Danh sách phòng còn nợ được lập theo từng hợp đồng, ghi rõ phòng và người đại diện, kể cả hợp đồng đã kết thúc, nên nợ của khách cũ không bị tính sang khách mới.

Khi khách trả phòng, chủ trọ ghi chỉ số điện nước cuối và lập hóa đơn cuối ngay trong ngày trả phòng, không chờ đến ngày 1 tháng sau. Với hợp đồng trả trước, khoản giảm tiền phòng nói trên được trừ trước, sau đó mới xét đến tiền cọc. Nếu các hóa đơn còn tiền chưa trả, chủ trọ có thể ghi nhận thanh toán với hình thức trừ vào tiền cọc, phần vượt quá tiền cọc vẫn được theo dõi là nợ. Việc tính tiền bồi thường hư hỏng và hoàn trả phần cọc còn lại do hai bên thực hiện trực tiếp, ngoài ứng dụng. Sau đó, chủ trọ kết thúc hợp đồng, còn thông tin hợp đồng và người thuê được giữ lại để tra cứu.

Khi kết thúc hợp đồng, chủ trọ chọn lý do là khách trả phòng hoặc đổi cách thu tiền phòng. Nếu khách trả phòng, mọi người đang ở phòng đó được ghi nhận đã rời đi, với ngày rời là ngày trả phòng. Nếu chỉ đổi cách thu, chủ trọ vẫn chốt chỉ số và lập hóa đơn cuối như khi trả phòng, nhưng những người ở phòng đó không bị ghi ngày rời và vẫn là người đang ở.

Khi phòng có hư hỏng, chủ trọ ghi nhận **sự cố** gồm phòng, mô tả, ảnh nếu có, ngày báo và trạng thái xử lý. Cuối cùng, chủ trọ xem được báo cáo doanh thu theo tháng, số phòng trống và tổng nợ. Doanh thu của một tháng là tổng số tiền thanh toán hóa đơn có ngày trả trong tháng đó, kể cả khoản trừ vào tiền cọc, nhưng không gồm tiền cọc nhận khi ký hợp đồng. Tổng nợ là tổng các khoản nợ của tất cả hợp đồng.

Người thuê có tài khoản đăng nhập trên máy của nhà trọ để xem phòng đang ở, gửi báo hỏng và theo dõi trạng thái xử lý sự cố mình đã gửi. Người đại diện xem thêm được hợp đồng, hóa đơn, các lần thanh toán và số còn nợ của hợp đồng mình đứng tên. Người thuê không xem được dữ liệu của người khác và không sửa được dữ liệu thu tiền.

## 6. Mục tiêu

1. Giảm ít nhất 50% thời gian chốt điện nước và tính tiền cho 18 phòng đang thuê so với làm tay.
2. Hóa đơn tính đúng 100% trên bộ dữ liệu kiểm thử.
3. Liệt kê đủ các phòng còn nợ và các hợp đồng còn từ 30 ngày trở xuống.
4. Tập trung dữ liệu vào một nơi, dùng được khi không có mạng.

Mục tiêu 1 được đo bằng usability test ở Giai đoạn 3, mục tiêu 2 bằng JUnit.

## 7. Phạm vi

**Trong phạm vi:** 10 chức năng lõi: đăng nhập; dãy/phòng; người thuê; hợp đồng; bảng giá dịch vụ; chốt điện nước; hóa đơn; thu tiền; báo cáo; sự cố. Thêm phân quyền, phần Admin (tài khoản, cấu hình chung, sao lưu và khôi phục, nhật ký) và phần Người thuê (xem phòng, hợp đồng, hóa đơn, thanh toán, nợ của mình; báo hỏng). Ứng dụng Android viết bằng Java, dữ liệu lưu SQLite trên máy, ba vai trò dùng chung một máy.

**Ngoài phạm vi:** người thuê dùng ứng dụng trên máy riêng, thanh toán trực tuyến, ký hợp đồng điện tử, tính tiền bồi thường hư hỏng, hoàn trả tiền cọc và phần tiền phòng khách đã trả dư khi trả phòng, khai báo tạm trú, kê khai thuế, quản lý nhiều cơ sở, bản iOS và web.

**Mở rộng nếu còn thời gian:** thông báo nhắc lịch, xuất PDF. **Hướng phát triển:** đồng bộ Firebase để người thuê dùng máy riêng.
