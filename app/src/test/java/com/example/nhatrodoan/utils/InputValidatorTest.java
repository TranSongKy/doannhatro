package com.example.nhatrodoan.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.example.nhatrodoan.R;

import org.junit.Test;

public class InputValidatorTest {

    private static final int LOI = R.string.loi_thieu_ten_dang_nhap;

    @Test
    public void kt1_choTrong_biTuChoiVaNeuDungO() {
        for (String trong : new String[]{null, "", "   "}) {
            InputException e = assertThrows(InputException.class,
                    () -> InputValidator.requireText(trong, "ten", LOI));
            assertEquals("ten", e.getTruong());
            assertEquals(LOI, e.getIdThongBao());
        }
    }

    @Test
    public void kt1_coGiaTri_boKhoangTrangHaiDau() {
        assertEquals("chu tro", InputValidator.requireText("  chu tro ", "ten", LOI));
    }

    @Test
    public void kt3_matKhauDuoi6KyTu_biTuChoi() {
        InputException e = assertThrows(InputException.class,
                () -> InputValidator.requirePassword("12345", "matKhau"));
        assertEquals(R.string.loi_mat_khau_ngan, e.getIdThongBao());
        assertThrows(InputException.class, () -> InputValidator.requirePassword("", "matKhau"));
        assertThrows(InputException.class, () -> InputValidator.requirePassword(null, "matKhau"));
    }

    @Test
    public void kt3_matKhauDung6KyTu_duocNhan() {
        InputValidator.requirePassword("123456", "matKhau");
    }

    @Test
    public void kt4_thuTuNgay() {
        InputValidator.requireDateOrder("2026-12-31", "2027-01-01", false, "ngay", LOI);
        InputValidator.requireDateOrder("2027-01-01", "2027-01-01", true, "ngay", LOI);
        assertThrows(InputException.class, () -> InputValidator.requireDateOrder(
                "2027-01-01", "2027-01-01", false, "ngay", LOI));
        assertThrows(InputException.class, () -> InputValidator.requireDateOrder(
                "2027-01-01", "2026-12-31", true, "ngay", LOI));
    }

    @Test
    public void kt5_phaiLonHon0() {
        InputValidator.requirePositive(1, "gia", LOI);
        assertThrows(InputException.class, () -> InputValidator.requirePositive(0, "gia", LOI));
        assertThrows(InputException.class, () -> InputValidator.requirePositive(-1, "gia", LOI));
    }
}
