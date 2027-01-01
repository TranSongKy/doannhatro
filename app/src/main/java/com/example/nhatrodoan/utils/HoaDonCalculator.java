package com.example.nhatrodoan.utils;

import com.example.nhatrodoan.models.HopDong;

/** Các phép tính tiền. MD04 mới cần giá thuê theo tháng, phần tính hóa đơn thuộc MD07. */
public final class HoaDonCalculator {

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
