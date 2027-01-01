package com.example.nhatrodoan.utils;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Đổi qua lại giữa số tiền và chữ trên màn hình (NFR08). */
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
        String so = chu == null ? "" : chu.trim();
        if (!so.matches("[0-9]+")) {
            return 0;
        }
        return so.length() > SO_CHU_SO_TOI_DA ? Long.MAX_VALUE : Long.parseLong(so);
    }
}
