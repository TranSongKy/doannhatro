package com.example.nhatrodoan.utils;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Calendar;
import java.util.Locale;

/** Đổi qua lại giữa số tiền, ngày và chữ trên màn hình (NFR08). */
public final class FormatUtils {

    /** Nhiều chữ số hơn mức này thì kiểu long không chứa nổi. */
    private static final int SO_CHU_SO_TOI_DA = 18;

    private FormatUtils() {
    }

    /**
     * 1800000 thành 1.800.000đ. Đặt thẳng dấu chấm, vì nếu theo ngôn ngữ của máy
     * thì máy để tiếng Anh sẽ hiện 1,800,000.
     */
    public static String formatMoney(long soTien) {
        DecimalFormatSymbols kyHieu = new DecimalFormatSymbols(Locale.ROOT);
        kyHieu.setGroupingSeparator('.');
        return new DecimalFormat("#,##0", kyHieu).format(soTien) + "đ";
    }

    /**
     * Đọc số tiền từ ô nhập. Để trống hoặc không phải số nguyên thì trả về 0, số quá dài thì trả về
     * Long.MAX_VALUE. Cả hai đều bị Manager từ chối, nên không cần ném lỗi ở đây.
     */
    public static long parseMoney(String chu) {
        return Math.max(0, parseNumber(chu));
    }

    /**
     * Giống parseMoney nhưng để trống thì trả về -1. Dùng cho ô được nhập số 0 (tiền cọc, số xe,
     * chỉ số), để phân biệt "nhập 0" với "quên nhập".
     */
    public static long parseNumber(String chu) {
        String so = chu == null ? "" : chu.trim();
        if (!so.matches("[0-9]+")) {
            return -1;
        }
        return so.length() > SO_CHU_SO_TOI_DA ? Long.MAX_VALUE : Long.parseLong(so);
    }

    /** 2026-12-31 thành 31/12/2026. null thành chuỗi rỗng. */
    public static String formatDate(String ngay) {
        if (ngay == null) {
            return "";
        }
        return ngay.substring(8) + "/" + ngay.substring(5, 7) + "/" + ngay.substring(0, 4);
    }

    /** 2027-01 thành 01/2027. */
    public static String formatMonth(String thang) {
        return thang.substring(5) + "/" + thang.substring(0, 4);
    }

    /**
     * Ghép thành dạng lưu trong CSDL, ví dụ 2026-01-05. Phải có số 0 ở đầu thì so hai ngày
     * theo bảng chữ cái mới đúng là so theo thời gian. Tháng ở đây đếm từ 1.
     */
    public static String toNgay(int nam, int thang, int ngay) {
        // Locale.US để luôn ra chữ số 0-9, dù máy đang đặt ngôn ngữ nào.
        return String.format(Locale.US, "%04d-%02d-%02d", nam, thang, ngay);
    }

    /** Ngày của c, theo múi giờ của máy. Calendar đếm tháng từ 0 nên phải cộng 1. */
    public static String toNgay(Calendar c) {
        return toNgay(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }
}
