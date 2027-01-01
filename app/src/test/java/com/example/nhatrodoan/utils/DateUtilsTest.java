package com.example.nhatrodoan.utils;

import static org.junit.Assert.assertEquals;

import org.junit.After;
import org.junit.Test;

import java.util.TimeZone;

public class DateUtilsTest {

    private final TimeZone muiGioCu = TimeZone.getDefault();

    @After
    public void tearDown() {
        TimeZone.setDefault(muiGioCu);
    }

    @Test
    public void countDays_0_30_31_vaNgayDaQua() {
        assertEquals(0, DateUtils.countDays("2027-01-01", "2027-01-01"));
        assertEquals(1, DateUtils.countDays("2026-12-31", "2027-01-01"));
        assertEquals(30, DateUtils.countDays("2027-01-01", "2027-01-31"));
        assertEquals(31, DateUtils.countDays("2027-01-01", "2027-02-01"));
        assertEquals(-1, DateUtils.countDays("2027-01-01", "2026-12-31"));
    }

    @Test
    public void countDays_quaThangHaiNamNhuan() {
        assertEquals(1, DateUtils.countDays("2027-02-28", "2027-03-01"));
        assertEquals(2, DateUtils.countDays("2028-02-28", "2028-03-01"));
        assertEquals(366, DateUtils.countDays("2028-01-01", "2029-01-01"));
    }

    /** Ở Berlin đêm 28/03/2027 chỉ có 23 tiếng. Tính theo giờ máy thì hụt mất một ngày. */
    @Test
    public void countDays_mayODatNuocDoiGio_vanDung() {
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Berlin"));
        assertEquals(1, DateUtils.countDays("2027-03-28", "2027-03-29"));
        assertEquals(30, DateUtils.countDays("2027-03-15", "2027-04-14"));
    }

    @Test
    public void getMonth_getNextMonth() {
        assertEquals("2027-01", DateUtils.getMonth("2027-01-15"));
        assertEquals("2027-02", DateUtils.getNextMonth("2027-01"));
        assertEquals("2027-10", DateUtils.getNextMonth("2027-09"));
        assertEquals("2027-01", DateUtils.getNextMonth("2026-12"));
    }

    @Test
    public void getPreviousMonth_quaDauNam() {
        assertEquals("2026-12", DateUtils.getPreviousMonth("2027-01"));
        assertEquals("2027-01", DateUtils.getPreviousMonth("2027-02"));
        assertEquals("2027-09", DateUtils.getPreviousMonth("2027-10"));
    }

    @Test
    public void today_dungDangLuuTrongCsdl() {
        assertEquals("yyyy-MM-dd", 10, DateUtils.today().length());
        assertEquals(0, DateUtils.countDays(DateUtils.today(), NgayMau.cachHomNay(0)));
    }
}
