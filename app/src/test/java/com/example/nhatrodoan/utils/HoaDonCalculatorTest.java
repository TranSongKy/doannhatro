package com.example.nhatrodoan.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.example.nhatrodoan.models.HopDong;

import org.junit.Test;

/** Giá thuê theo tháng (FR22), lượng tiêu thụ (FR35), kỳ tới ngày chốt (FR105.1). Số tiền là DỮ LIỆU MẪU. */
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

    @Test
    public void tieuThu_binhThuong_bangSoCu_soRatLon() {
        assertEquals(92, HoaDonCalculator.getTieuThu(1250, 1342));
        assertEquals(0, HoaDonCalculator.getTieuThu(1250, 1250));
        assertEquals(0, HoaDonCalculator.getTieuThu(0, 0));
        assertEquals(Integer.MAX_VALUE, HoaDonCalculator.getTieuThu(0, Integer.MAX_VALUE));
        assertEquals(1, HoaDonCalculator.getTieuThu(99_999_998, 99_999_999));
    }

    @Test
    public void tieuThu_soMoiNhoHon_nemLoiChuKhongRaSoAm() {
        assertThrows(IllegalArgumentException.class, () -> HoaDonCalculator.getTieuThu(1250, 1249));
    }

    /** Ngày chốt 1 đến 15 là chốt tháng vừa qua, 16 đến 28 là chốt chính tháng đó. */
    @Test
    public void kyToiNgayChot() {
        assertEquals("2026-12", HoaDonCalculator.getKyToiNgayChot(1, "2027-01-01"));
        assertEquals("2026-12", HoaDonCalculator.getKyToiNgayChot(1, "2027-01-31"));
        assertEquals("2026-11", HoaDonCalculator.getKyToiNgayChot(5, "2027-01-04"));
        assertEquals("2026-12", HoaDonCalculator.getKyToiNgayChot(5, "2027-01-05"));
        assertEquals("2026-12", HoaDonCalculator.getKyToiNgayChot(15, "2027-01-15"));
        assertEquals("2027-01", HoaDonCalculator.getKyToiNgayChot(16, "2027-01-16"));
        assertEquals("2026-12", HoaDonCalculator.getKyToiNgayChot(28, "2027-01-27"));
        assertEquals("2027-01", HoaDonCalculator.getKyToiNgayChot(28, "2027-01-28"));
    }
}
