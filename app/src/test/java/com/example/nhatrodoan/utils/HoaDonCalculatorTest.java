package com.example.nhatrodoan.utils;

import static org.junit.Assert.assertEquals;

import com.example.nhatrodoan.models.HopDong;

import org.junit.Test;

/** Giá thuê theo tháng (FR22). Số tiền là DỮ LIỆU MẪU. */
public class HoaDonCalculatorTest {

    @Test
    public void chuaDoiGia_thangNaoCungLaGiaLucLap() {
        HopDong h = new HopDong();
        h.setGiaMoi(1_800_000);
        assertEquals(1_800_000, HoaDonCalculator.getGiaThue(h, "2026-01"));
        assertEquals(1_800_000, HoaDonCalculator.getGiaThue(h, "2030-12"));
    }

    @Test
    public void doiGiaTuThang3_thang2GiaCu_tuThang3GiaMoi() {
        HopDong h = new HopDong();
        h.setGiaTruoc(1_800_000L);
        h.setGiaMoi(2_000_000);
        h.setThangApDung("2027-03");
        assertEquals(1_800_000, HoaDonCalculator.getGiaThue(h, "2026-12"));
        assertEquals(1_800_000, HoaDonCalculator.getGiaThue(h, "2027-02"));
        assertEquals(2_000_000, HoaDonCalculator.getGiaThue(h, "2027-03"));
        assertEquals(2_000_000, HoaDonCalculator.getGiaThue(h, "2027-10"));
        assertEquals(2_000_000, HoaDonCalculator.getGiaThue(h, "2028-01"));
    }
}
