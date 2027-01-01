package com.example.nhatrodoan.utils;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;

public class FormatUtilsTest {

    @Test
    public void formatMoney_chamHangNghin() {
        assertEquals("0đ", FormatUtils.formatMoney(0));
        assertEquals("999đ", FormatUtils.formatMoney(999));
        assertEquals("1.800.000đ", FormatUtils.formatMoney(1_800_000));
        assertEquals("2.692.372đ", FormatUtils.formatMoney(2_692_372));
    }

    @Test
    public void formatMoney_khongTheoNgonNguMay() {
        Locale cu = Locale.getDefault();
        try {
            for (String ma : new String[]{"en-US", "vi-VN", "fr-FR", "ar-EG"}) {
                Locale.setDefault(Locale.forLanguageTag(ma));
                assertEquals(ma, "1.800.000đ", FormatUtils.formatMoney(1_800_000));
            }
        } finally {
            Locale.setDefault(cu);
        }
    }

    @Test
    public void parseMoney_docSoNguyen_chuSaiThanhKhong() {
        assertEquals(1_800_000, FormatUtils.parseMoney(" 1800000 "));
        assertEquals(0, FormatUtils.parseMoney(null));
        assertEquals(0, FormatUtils.parseMoney(""));
        assertEquals(0, FormatUtils.parseMoney("-5"));
        assertEquals(0, FormatUtils.parseMoney("1,5"));
        assertEquals(Long.MAX_VALUE, FormatUtils.parseMoney("99999999999999999999"));
    }

    /** Khác parseMoney ở chỗ để trống ra -1, để phân biệt với nhập số 0. */
    @Test
    public void parseNumber_phanBietDeTrongVaSo0() {
        assertEquals(0, FormatUtils.parseNumber("0"));
        assertEquals(1250, FormatUtils.parseNumber(" 1250 "));
        assertEquals(-1, FormatUtils.parseNumber(""));
        assertEquals(-1, FormatUtils.parseNumber(null));
        assertEquals(-1, FormatUtils.parseNumber("-5"));
        assertEquals(Long.MAX_VALUE, FormatUtils.parseNumber("99999999999999999999"));
    }

    @Test
    public void formatMonth_thangTruocNamSau() {
        assertEquals("01/2027", FormatUtils.formatMonth("2027-01"));
    }

    @Test
    public void ngay_doiQuaLaiGiuaCsdlVaManHinh() {
        assertEquals("31/12/2026", FormatUtils.formatDate("2026-12-31"));
        assertEquals("05/01/2026", FormatUtils.formatDate("2026-01-05"));
        assertEquals("", FormatUtils.formatDate(null));
        assertEquals("2026-01-05", FormatUtils.toNgay(2026, 1, 5));
        assertEquals("2026-12-31",
                FormatUtils.toNgay(new GregorianCalendar(2026, Calendar.DECEMBER, 31)));
    }
}
