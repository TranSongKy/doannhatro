package com.example.nhatrodoan.utils;

import com.example.nhatrodoan.models.HopDong;

/** Các phép tính tiền. Phần tính hóa đơn thuộc MD07. */
public final class HoaDonCalculator {

    /**
     * Giá điện gợi ý khi chủ trọ chưa lưu bảng giá lần nào (FR32.2), đồng mỗi kWh, đã gồm thuế.
     * Điện sinh hoạt bậc 1 là 1.901đ (Quyết định 2892/QĐ-BCT) cộng thuế GTGT 10%, làm tròn xuống.
     */
    public static final long GIA_DIEN_GOI_Y = 2091;

    /** Ngày chốt tới hết ngày này là chốt cho tháng vừa qua, sau ngày này là chốt cho chính tháng đó. */
    private static final int NGAY_CHOT_CHO_THANG_TRUOC = 15;

    private HoaDonCalculator() {
    }

    /**
     * Giá thuê áp dụng cho một tháng (FR22). Tháng dạng yyyy-MM nên so theo bảng chữ cái
     * cũng là so theo thời gian.
     */
    public static long getGiaThue(HopDong h, String thang) {
        boolean chuaToiThangDoiGia = h.getThangApDung() != null
                && thang.compareTo(h.getThangApDung()) < 0;
        return chuaToiThangDoiGia ? h.getGiaTruoc() : h.getGiaMoi();
    }

    /**
     * Số kWh hoặc m³ đã dùng trong kỳ. HoaDonManager đã chặn chỉ số mới nhỏ hơn chỉ số cũ lúc lưu (FR35.3),
     * nên số âm ở đây là lỗi code và phải dừng ngay, không được ra hóa đơn âm tiền.
     */
    public static int getTieuThu(int chiSoCu, int chiSoMoi) {
        if (chiSoMoi < chiSoCu) {
            throw new IllegalArgumentException("Chỉ số mới nhỏ hơn chỉ số cũ");
        }
        return chiSoMoi - chiSoCu;
    }

    /**
     * Kỳ gần nhất đã tới ngày chốt, dùng để nhắc ở trang chính (FR105.1). Ví dụ ngày chốt là ngày 1
     * thì từ 01/01/2027 nhắc chốt tháng 12/2026; ngày chốt là ngày 28 thì từ 28/01/2027 nhắc chốt tháng 1.
     */
    public static String getKyToiNgayChot(int ngayChot, String homNay) {
        String ky = DateUtils.getMonth(homNay);
        if (ngayChot <= NGAY_CHOT_CHO_THANG_TRUOC) {
            ky = DateUtils.getPreviousMonth(ky);
        }
        boolean chuaToiNgayChot = Integer.parseInt(homNay.substring(8)) < ngayChot;
        return chuaToiNgayChot ? DateUtils.getPreviousMonth(ky) : ky;
    }
}
