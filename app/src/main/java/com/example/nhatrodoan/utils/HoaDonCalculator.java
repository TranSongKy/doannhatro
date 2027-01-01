package com.example.nhatrodoan.utils;

import com.example.nhatrodoan.models.HopDong;

/** Các phép tính tiền. Phần tính hóa đơn thuộc MD07. */
public final class HoaDonCalculator {

    /**
     * Giá điện gợi ý khi chủ trọ chưa lưu bảng giá lần nào (FR32.2), đồng mỗi kWh, đã gồm thuế.
     * Điện sinh hoạt bậc 1 là 1.901đ (Quyết định 2892/QĐ-BCT) cộng thuế GTGT 10%, làm tròn xuống.
     */
    public static final long GIA_DIEN_GOI_Y = 2091;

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
}
