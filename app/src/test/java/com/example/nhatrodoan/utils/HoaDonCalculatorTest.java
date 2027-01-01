package com.example.nhatrodoan.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.example.nhatrodoan.models.ChiSoDienNuoc;
import com.example.nhatrodoan.models.ChiTietHoaDon;
import com.example.nhatrodoan.models.DichVu;
import com.example.nhatrodoan.models.HoaDon;
import com.example.nhatrodoan.models.HopDong;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

/**
 * Mọi phép tính tiền (QT3 đến QT6, FR22, FR35, FR40 đến FR49). Ngày trong test là ngày cố định, không theo hôm nay.
 * Mã T1, T2, S2... là ca kiểm thử ở mục 9 của SRS. Giá, chỉ số là DỮ LIỆU MẪU của case giả định.
 */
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

    // ----- Tiền phòng theo ngày (QT3, QT4, FR47) -----

    @Test
    public void tienPhongTheoNgay_lamTronNghin_tu500DongThiLen() {
        assertEquals("1.277.419 xuống", 1_277_000, HoaDonCalculator.calcTienPhongTheoNgay(1_800_000, 22, 31));
        assertEquals("870.968 lên", 871_000, HoaDonCalculator.calcTienPhongTheoNgay(1_800_000, 15, 31));
        // 45.000 × 1 ÷ 30 = 1.500 và 44.970 × 1 ÷ 30 = 1.499.
        assertEquals("Đúng 500đ thì lên", 2_000, HoaDonCalculator.calcTienPhongTheoNgay(45_000, 1, 30));
        assertEquals("499đ thì xuống", 1_000, HoaDonCalculator.calcTienPhongTheoNgay(44_970, 1, 30));
        // 45.000 × 1 ÷ 31 = 1.451,6 và 46.500 × 1 ÷ 31 = 1.500.
        assertEquals(1_000, HoaDonCalculator.calcTienPhongTheoNgay(45_000, 1, 31));
        assertEquals(2_000, HoaDonCalculator.calcTienPhongTheoNgay(46_500, 1, 31));
    }

    @Test
    public void tienPhongDuThang_dungGiaThue_khongLamTron() {
        assertEquals(1_812_345, HoaDonCalculator.calcTienPhongTheoNgay(1_812_345, 31, 31));
        assertEquals(1_812_345, HoaDonCalculator.calcTienPhongTheoNgay(1_812_345, 28, 28));
        assertEquals("Giá lớn nhất app cho nhập", 96_774_000,
                HoaDonCalculator.calcTienPhongTheoNgay(NhaTroManager.GIA_TOI_DA, 30, 31));
    }

    @Test
    public void soNgayO_tinhCaNgayVaoVaNgayTraPhong() {
        HopDong h = create(HopDong.CACH_THU_TRA_SAU, "2027-03-10");
        assertEquals(22, HoaDonCalculator.getSoNgayO(h, "2027-03"));
        assertTrue(HoaDonCalculator.isTinhTheoNgay(h, "2027-03"));
        assertEquals(30, HoaDonCalculator.getSoNgayO(h, "2027-04"));
        assertFalse(HoaDonCalculator.isTinhTheoNgay(h, "2027-04"));
        h.setNgayTraPhong("2027-03-25");
        assertEquals(16, HoaDonCalculator.getSoNgayO(h, "2027-03"));

        h.setNgayBatDau("2027-02-28");
        assertEquals("Vào ngày cuối tháng 2 là 1 ngày", 1, HoaDonCalculator.getSoNgayO(h, "2027-02"));
        h.setNgayBatDau("2027-02-01");
        assertEquals(28, HoaDonCalculator.getSoNgayO(h, "2027-02"));
        assertFalse("Vào ngày 1 là đủ tháng", HoaDonCalculator.isTinhTheoNgay(h, "2027-02"));
        h.setNgayBatDau("2028-02-01");
        h.setNgayTraPhong(null);
        assertEquals("Năm nhuận", 29, HoaDonCalculator.getSoNgayO(h, "2028-02"));
    }

    /** Ca T3, T9, T12: khách trả sau trả phòng giữa tháng. Hóa đơn cuối là MD09, phép tính đã có ở đây. */
    @Test
    public void T3_T9_T12_traSau_traPhongGiuaThang() {
        HopDong khachCu = create(HopDong.CACH_THU_TRA_SAU, "2026-05-01");
        khachCu.setNgayTraPhong("2027-03-15");
        assertEquals("T3, 15 ngày", 871_000, HoaDonCalculator.calcTienPhong(khachCu, "2027-03"));
        HopDong khachMoi = create(HopDong.CACH_THU_TRA_SAU, "2027-03-20");
        assertEquals("T3, 12 ngày", 697_000, HoaDonCalculator.calcTienPhong(khachMoi, "2027-03"));

        HopDong vaoRaCungThang = create(HopDong.CACH_THU_TRA_SAU, "2027-03-10");
        vaoRaCungThang.setNgayTraPhong("2027-03-25");
        assertEquals("T9, 16 ngày", 929_000, HoaDonCalculator.calcTienPhong(vaoRaCungThang, "2027-03"));

        HopDong traNgay1 = create(HopDong.CACH_THU_TRA_SAU, "2026-05-01");
        traNgay1.setNgayTraPhong("2027-04-01");
        assertEquals("T12, kỳ 3 đủ tháng", 1_800_000, HoaDonCalculator.calcTienPhong(traNgay1, "2027-03"));
        assertEquals("T12, 1 ngày", 60_000, HoaDonCalculator.calcTienPhong(traNgay1, "2027-04"));
    }

    // ----- Hóa đơn theo kỳ (FR40, FR45) -----

    @Test
    public void T1_du6Khoan_tongBangTongCacDong() {
        HoaDon hd = createT1();
        assertEquals(HoaDon.LOAI_THEO_KY, hd.getLoaiHoaDon());
        assertEquals("2026-12", hd.getKy());
        assertEquals("2027-01-01", hd.getNgayLap());
        assertEquals(Long.valueOf(2_200_000), hd.getGiaThueDaDung());
        assertFalse(hd.isDaLap());
        String[] thuTu = {ChiTietHoaDon.LOAI_TIEN_PHONG, ChiTietHoaDon.LOAI_DIEN, ChiTietHoaDon.LOAI_NUOC,
                ChiTietHoaDon.LOAI_INTERNET, ChiTietHoaDon.LOAI_RAC, ChiTietHoaDon.LOAI_GUI_XE};
        long[] soTien = {2_200_000, 192_372, 120_000, 50_000, 30_000, 100_000};
        assertEquals(6, hd.getDsChiTiet().size());
        for (int i = 0; i < thuTu.length; i++) {
            assertEquals(thuTu[i], hd.getDsChiTiet().get(i).getLoaiKhoan());
            assertEquals(thuTu[i], soTien[i], hd.getDsChiTiet().get(i).getThanhTien());
        }
        assertEquals(2_692_372, HoaDonCalculator.calcTongTien(hd));
    }

    /** FR40.5: dòng điện, nước ghi đủ số cũ, số mới, đơn giá. Cột không thuộc loại khoản thì trống như CSDL đòi. */
    @Test
    public void T1_moiDongGhiDuCachTinh() {
        HoaDon hd = createT1();
        assertNull(hd.getChiTiet(ChiTietHoaDon.LOAI_TIEN_PHONG).getDonGia());
        ChiTietHoaDon dien = hd.getChiTiet(ChiTietHoaDon.LOAI_DIEN);
        assertEquals(Integer.valueOf(1250), dien.getChiSoCu());
        assertEquals(Integer.valueOf(1342), dien.getChiSoMoi());
        assertEquals(Long.valueOf(2091), dien.getDonGia());
        assertNull(dien.getSoLuong());
        ChiTietHoaDon xe = hd.getChiTiet(ChiTietHoaDon.LOAI_GUI_XE);
        assertEquals(Integer.valueOf(2), xe.getSoLuong());
        assertEquals(Long.valueOf(50_000), xe.getDonGia());
        assertNull(xe.getChiSoCu());
    }

    @Test
    public void khongDungDienNuoc_khongCoXe_vanCoDong0Dong() {
        HopDong h = create(HopDong.CACH_THU_TRA_SAU, "2026-05-01");
        h.setSoXe(0);
        HoaDon hd = HoaDonCalculator.createTheoKy(
                h, chiSo("2026-12", 1250, 1250, 310, 310), bangGia(), "2027-01-01");
        assertEquals(6, hd.getDsChiTiet().size());
        assertEquals(0, hd.getChiTiet(ChiTietHoaDon.LOAI_DIEN).getThanhTien());
        assertEquals(0, hd.getChiTiet(ChiTietHoaDon.LOAI_GUI_XE).getThanhTien());
        assertEquals(1_880_000, HoaDonCalculator.calcTongTien(hd));
    }

    /** Chỉ số gõ nhầm rất lớn không được làm số tiền tràn kiểu int. */
    @Test
    public void tienTheoChiSo_soRatLon_khongTranSo() {
        assertEquals(99_999_999L * 100_000_000,
                HoaDonCalculator.calcTienTheoChiSo(0, 99_999_999, NhaTroManager.GIA_TOI_DA));
    }

    @Test
    public void bangGiaThieu_dungNgay_khongTinhThanh0Dong() {
        List<DichVu> thieuNuoc = bangGia();
        thieuNuoc.get(1).setDonGia(null);
        assertThrows(IllegalArgumentException.class, () -> HoaDonCalculator.createTheoKy(
                create(HopDong.CACH_THU_TRA_SAU, "2026-05-01"),
                chiSo("2026-12", 1250, 1342, 310, 318), thieuNuoc, "2027-01-01"));
    }

    /** Ca T2: vào 10/3, tiền phòng theo ngày, dịch vụ vẫn thu trọn tháng (FR40.6). */
    @Test
    public void T2_traSau_vaoGiuaThang() {
        HopDong h = create(HopDong.CACH_THU_TRA_SAU, "2027-03-10");
        h.setSoXe(1);
        HoaDon hd = HoaDonCalculator.createTheoKy(
                h, chiSo("2027-03", 1250, 1290, 310, 313), bangGia(), "2027-04-01");
        assertEquals(1_277_000, tienPhong(hd));
        assertEquals("Giá đã dùng là giá cả tháng", Long.valueOf(1_800_000), hd.getGiaThueDaDung());
        assertEquals(1_277_000 + 83_640 + 45_000 + 130_000, HoaDonCalculator.calcTongTien(hd));
    }

    /** Ca T7: trả trước, vào 10/3. */
    @Test
    public void T7_traTruoc_nhanPhongRoiKy3LayTienPhongThang4() {
        HopDong h = create(HopDong.CACH_THU_TRA_TRUOC, "2027-03-10");
        h.setSoXe(1);
        HoaDon nhanPhong = HoaDonCalculator.createNhanPhong(h, "2027-03-10");
        assertEquals(HoaDon.LOAI_NHAN_PHONG, nhanPhong.getLoaiHoaDon());
        assertNull(nhanPhong.getKy());
        assertEquals("Chỉ có tiền phòng", 1, nhanPhong.getDsChiTiet().size());
        assertEquals(1_277_000, HoaDonCalculator.calcTongTien(nhanPhong));
        assertEquals("2027-03", HoaDonCalculator.getThangTienPhong(h, nhanPhong));

        HoaDon ky3 = HoaDonCalculator.createTheoKy(
                h, chiSo("2027-03", 1250, 1290, 310, 313), bangGia(), "2027-04-01");
        assertEquals("Tiền phòng đủ tháng 4", 1_800_000, tienPhong(ky3));
        assertEquals("2027-04", HoaDonCalculator.getThangTienPhong(h, ky3));
        assertEquals(2_058_640, HoaDonCalculator.calcTongTien(ky3));
    }

    /** Trả trước mà trả phòng giữa tháng thì tiền phòng tháng đó vẫn tính đủ, phần dư hoàn ở FR51. */
    @Test
    public void traTruoc_traPhongGiuaThang_tienPhongKhongTinhTheoNgayTra() {
        HopDong h = create(HopDong.CACH_THU_TRA_TRUOC, "2027-03-10");
        h.setNgayTraPhong("2027-05-15");
        assertEquals(1_800_000, HoaDonCalculator.calcTienPhong(h, "2027-05"));
    }

    /** Ca T14: đổi 1.800.000đ thành 2.000.000đ từ tháng 4, hóa đơn lập 1/4 (kỳ 3) và 1/5 (kỳ 4). */
    @Test
    public void T14_doiGiaGiuaChung_traSauVaTraTruoc() {
        HopDong traSau = createDaDoiGia(HopDong.CACH_THU_TRA_SAU, "2026-05-01");
        assertEquals(1_800_000, tienPhong(createKy(traSau, "2027-03")));
        assertEquals(Long.valueOf(1_800_000), createKy(traSau, "2027-03").getGiaThueDaDung());
        assertEquals(2_000_000, tienPhong(createKy(traSau, "2027-04")));

        HopDong traTruoc = createDaDoiGia(HopDong.CACH_THU_TRA_TRUOC, "2026-05-01");
        assertEquals(1_800_000, tienPhong(createKy(traTruoc, "2027-02")));
        assertEquals(2_000_000, tienPhong(createKy(traTruoc, "2027-03")));
        assertEquals(2_000_000, tienPhong(createKy(traTruoc, "2027-04")));
    }

    /** Vào giữa đúng tháng bắt đầu tính giá mới: theo ngày, trên giá mới. */
    @Test
    public void doiGiaTuThangVaoO_tinhTheoNgayTrenGiaMoi() {
        HopDong h = createDaDoiGia(HopDong.CACH_THU_TRA_SAU, "2027-04-16");
        assertEquals(1_000_000, tienPhong(createKy(h, "2027-04")));
    }

    // ----- Sửa chỉ số đã lên hóa đơn (FR38.3), còn lại, cần hoàn -----

    /** Ca S2: gõ 1.432 thay vì 1.342. */
    @Test
    public void S2_tinhLai_conLaiVaCanHoanTheoSoDaTra() {
        HopDong h = createB01();
        HoaDon hd = HoaDonCalculator.createTheoKy(
                h, chiSo("2026-12", 1250, 1432, 310, 318), bangGia(), "2027-01-01");
        assertEquals(2_880_562, HoaDonCalculator.calcTongTien(hd));
        HoaDonCalculator.updateTheoChiSo(hd, chiSo("2026-12", 1250, 1342, 310, 318));
        assertEquals(2_692_372, HoaDonCalculator.calcTongTien(hd));
        assertEquals("2027-01-01", hd.getNgayLap());

        assertConLai(hd, 0, 2_692_372, 0);
        assertConLai(hd, 2_000_000, 692_372, 0);
        assertConLai(hd, 2_692_372, 0, 0);
        assertConLai(hd, 2_880_562, 0, 188_190);
    }

    /** Ca T8, T13: số tiền khi đã có khoản giảm. MD09 ghi hai cột này, phép tính đã có ở đây. */
    @Test
    public void T8_T13_khoanGiamVaTienPhongNgayConLai() {
        HopDong h = create(HopDong.CACH_THU_TRA_TRUOC, "2027-03-10");
        h.setSoXe(1);
        HoaDon hd = HoaDonCalculator.createTheoKy(
                h, chiSo("2027-04", 1290, 1330, 313, 316), bangGia(), "2027-05-01");
        assertEquals(2_058_640, HoaDonCalculator.calcTongTien(hd));
        hd.setTienPhongNgayConLai(929_000L);
        assertConLai(hd, 2_058_640, 0, 929_000);
        hd.setKhoanGiam(929_000);
        assertConLai(hd, 0, 1_129_640, 0);
        hd.setKhoanGiam(558_640);
        assertConLai(hd, 1_500_000, 0, 370_360);
    }

    private static void assertConLai(HoaDon hd, long daThu, long conLai, long canHoan) {
        hd.setDaThu(daThu);
        assertEquals(conLai, HoaDonCalculator.calcConLai(hd));
        assertEquals(canHoan, HoaDonCalculator.calcCanHoan(hd));
    }

    /** Lưới an toàn: 200 cách ghép chỉ số, tổng luôn bằng tổng dòng và tính lại thì y như lập mới. */
    @Test
    public void tinhLai_luonBangLapMoiVoiChiSoDung() {
        HopDong h = createB01();
        for (int i = 0; i < 200; i++) {
            ChiSoDienNuoc dung = chiSo("2026-12", 1000 + i, 1000 + 3 * i, 300, 300 + i);
            HoaDon lapMoi = HoaDonCalculator.createTheoKy(h, dung, bangGia(), "2027-01-01");
            HoaDon tinhLai = createT1();
            HoaDonCalculator.updateTheoChiSo(tinhLai, dung);
            long mongDoi = 2_200_000 + 2L * i * 2091 + i * 15_000L + 180_000;
            assertEquals(mongDoi, HoaDonCalculator.calcTongTien(lapMoi));
            assertEquals(mongDoi, HoaDonCalculator.calcTongTien(tinhLai));
        }
    }

    // ----- Hạn đóng, trạng thái (FR63.1), ngày lập sớm nhất (FR40.3) -----

    @Test
    public void hanDong_theoLoaiHoaDon() {
        HopDong h = create(HopDong.CACH_THU_TRA_TRUOC, "2027-03-10");
        h.setNgayTraPhong("2027-05-15");
        assertEquals("2027-03-10",
                HoaDonCalculator.getHanDong(h, HoaDonCalculator.createNhanPhong(h, "2027-03-01")));
        assertEquals("Qua năm mới", "2027-01-05", HoaDonCalculator.getHanDong(h, createKy(h, "2026-12")));
        HoaDon cuoi = createKy(h, "2027-05");
        cuoi.setLoaiHoaDon(HoaDon.LOAI_CUOI);
        assertEquals("2027-05-15", HoaDonCalculator.getHanDong(h, cuoi));
    }

    /** Ca T6: trả một phần, 3/4 và 5/4 chưa quá hạn, 6/4 thì quá hạn. */
    @Test
    public void T6_trangThaiThu() {
        HopDong h = createB01();
        HoaDon hd = createKy(h, "2027-03");
        hd.setDaThu(1_000_000);
        assertEquals(HoaDon.TRANG_THAI_NO, HoaDonCalculator.getTrangThaiThu(h, hd, "2027-04-03"));
        assertEquals("Đúng ngày hạn", HoaDon.TRANG_THAI_NO,
                HoaDonCalculator.getTrangThaiThu(h, hd, "2027-04-05"));
        assertEquals(HoaDon.TRANG_THAI_QUA_HAN, HoaDonCalculator.getTrangThaiThu(h, hd, "2027-04-06"));
        hd.setDaThu(HoaDonCalculator.calcTongTien(hd));
        assertEquals(HoaDon.TRANG_THAI_DA_THU, HoaDonCalculator.getTrangThaiThu(h, hd, "2027-04-06"));
    }

    /** Ca M4. */
    @Test
    public void M4_ngayLapSomNhat() {
        assertEquals("2027-01-01", HoaDonCalculator.getNgayLapSomNhat("2026-12"));
        assertEquals("2027-03-01", HoaDonCalculator.getNgayLapSomNhat("2027-02"));
    }

    // ----- Hàm phụ -----

    private static HopDong create(String cachThu, String ngayBatDau) {
        HopDong h = new HopDong();
        h.setNgayBatDau(ngayBatDau);
        h.setCachThu(cachThu);
        h.setGiaMoi(1_800_000);
        h.setSoXe(2);
        return h;
    }

    private static HopDong createDaDoiGia(String cachThu, String ngayBatDau) {
        HopDong h = create(cachThu, ngayBatDau);
        h.setGiaTruoc(1_800_000L);
        h.setGiaMoi(2_000_000);
        h.setThangApDung("2027-04");
        return h;
    }

    private static HopDong createB01() {
        HopDong h = create(HopDong.CACH_THU_TRA_SAU, "2026-05-01");
        h.setGiaMoi(2_200_000);
        return h;
    }

    private static HoaDon createT1() {
        return HoaDonCalculator.createTheoKy(
                createB01(), chiSo("2026-12", 1250, 1342, 310, 318), bangGia(), "2027-01-01");
    }

    private static HoaDon createKy(HopDong h, String ky) {
        return HoaDonCalculator.createTheoKy(
                h, chiSo(ky, 1250, 1342, 310, 318), bangGia(), HoaDonCalculator.getNgayLapSomNhat(ky));
    }

    private static ChiSoDienNuoc chiSo(String ky, int dienCu, int dienMoi, int nuocCu, int nuocMoi) {
        ChiSoDienNuoc c = new ChiSoDienNuoc();
        c.setKy(ky);
        c.setChiSoDienCu(dienCu);
        c.setChiSoDienMoi(dienMoi);
        c.setChiSoNuocCu(nuocCu);
        c.setChiSoNuocMoi(nuocMoi);
        return c;
    }

    private static List<DichVu> bangGia() {
        return Arrays.asList(
                new DichVu(DichVu.LOAI_DIEN, 2091L), new DichVu(DichVu.LOAI_NUOC, 15_000L),
                new DichVu(DichVu.LOAI_INTERNET, 50_000L), new DichVu(DichVu.LOAI_RAC, 30_000L),
                new DichVu(DichVu.LOAI_GUI_XE, 50_000L));
    }

    private static long tienPhong(HoaDon hd) {
        return hd.getChiTiet(ChiTietHoaDon.LOAI_TIEN_PHONG).getThanhTien();
    }
}
