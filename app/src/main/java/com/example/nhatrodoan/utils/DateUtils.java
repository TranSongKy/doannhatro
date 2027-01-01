package com.example.nhatrodoan.utils;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

/**
 * Các phép tính ngày của cả app. Ngày là chữ dạng yyyy-MM-dd, tháng là yyyy-MM, giống trong CSDL.
 * Không dùng java.time vì gói đó chỉ có từ Android 8, app chạy từ Android 7.
 */
public final class DateUtils {

    private static final long MILI_GIAY_MOT_NGAY = 24L * 60 * 60 * 1000;

    private DateUtils() {
    }

    /** Hôm nay theo múi giờ của máy. Cả app lấy ngày hiện tại ở đúng hàm này. */
    public static String today() {
        return FormatUtils.toNgay(Calendar.getInstance());
    }

    /** Số ngày từ tuNgay tới denNgay: cùng ngày là 0, denNgay đã qua thì ra số âm. */
    public static int countDays(String tuNgay, String denNgay) {
        return (int) ((toMillis(denNgay) - toMillis(tuNgay)) / MILI_GIAY_MOT_NGAY);
    }

    /** 2027-01-15 thành 2027-01. */
    public static String getMonth(String ngay) {
        return ngay.substring(0, 7);
    }

    /** Tháng 2/2027 có 28 ngày, tháng 2/2028 có 29 ngày. */
    public static int getSoNgayTrongThang(String thang) {
        return countDays(thang + "-01", getNextMonth(thang) + "-01");
    }

    /** 2026-12 thành 2027-01. */
    public static String getNextMonth(String thang) {
        int nam = Integer.parseInt(thang.substring(0, 4));
        int so = Integer.parseInt(thang.substring(5));
        return so == 12
                ? getMonth(FormatUtils.toNgay(nam + 1, 1, 1))
                : getMonth(FormatUtils.toNgay(nam, so + 1, 1));
    }

    /** 2027-01 thành 2026-12. */
    public static String getPreviousMonth(String thang) {
        int nam = Integer.parseInt(thang.substring(0, 4));
        int so = Integer.parseInt(thang.substring(5));
        return so == 1
                ? getMonth(FormatUtils.toNgay(nam - 1, 12, 1))
                : getMonth(FormatUtils.toNgay(nam, so - 1, 1));
    }

    /** Tính theo giờ UTC vì UTC không đổi giờ mùa hè, ngày nào cũng đủ 24 tiếng nên chia hết. */
    private static long toMillis(String ngay) {
        Calendar c = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        c.clear();
        // Calendar đếm tháng từ 0: tháng 1 là số 0.
        c.set(Integer.parseInt(ngay.substring(0, 4)),
                Integer.parseInt(ngay.substring(5, 7)) - 1,
                Integer.parseInt(ngay.substring(8)));
        return c.getTimeInMillis();
    }
}
