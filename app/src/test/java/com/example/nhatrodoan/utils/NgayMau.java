package com.example.nhatrodoan.utils;

import java.util.Calendar;

/** Ngày dùng trong unit test, luôn tính từ hôm nay nên chạy lại vào ngày nào cũng đúng. */
final class NgayMau {

    private NgayMau() {
    }

    /** 0 là hôm nay, 1 là ngày mai, -1 là hôm qua. */
    static String cachHomNay(int soNgay) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, soNgay);
        return FormatUtils.toNgay(c);
    }
}
