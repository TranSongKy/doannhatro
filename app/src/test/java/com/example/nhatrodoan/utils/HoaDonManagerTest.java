package com.example.nhatrodoan.utils;

import static com.example.nhatrodoan.utils.NgayMau.thang;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.database.FakeCauHinhDao;
import com.example.nhatrodoan.database.FakeChiSoDienNuocDao;
import com.example.nhatrodoan.database.FakeDayTroDao;
import com.example.nhatrodoan.database.FakeDichVuDao;
import com.example.nhatrodoan.database.FakeHoaDonDao;
import com.example.nhatrodoan.database.FakeHopDongDao;
import com.example.nhatrodoan.database.FakeNguoiThueDao;
import com.example.nhatrodoan.database.FakeNhaTroDb;
import com.example.nhatrodoan.database.FakeNhatKyHoatDongDao;
import com.example.nhatrodoan.database.FakePhongDao;
import com.example.nhatrodoan.database.FakeThanhToanDao;
import com.example.nhatrodoan.models.CauHinh;
import com.example.nhatrodoan.models.ChiSoDienNuoc;
import com.example.nhatrodoan.models.ChiTietHoaDon;
import com.example.nhatrodoan.models.DayTro;
import com.example.nhatrodoan.models.DichVu;
import com.example.nhatrodoan.models.HoaDon;
import com.example.nhatrodoan.models.HopDong;
import com.example.nhatrodoan.models.NguoiThue;
import com.example.nhatrodoan.models.NhatKyHoatDong;
import com.example.nhatrodoan.models.Phong;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.models.ThanhToan;

import org.junit.Before;
import org.junit.Test;
import org.junit.function.ThrowingRunnable;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * Lập, xem, xóa hóa đơn và sửa chỉ số đã lên hóa đơn (MD07). Tên, giá, chỉ số là DỮ LIỆU MẪU.
 * Tháng tính theo tháng này nên chạy vào ngày nào cũng đúng; phép tính theo ngày cố định ở HoaDonCalculatorTest.
 */
public class HoaDonManagerTest {

    /** Hóa đơn của ca T1: 2.200.000 + 192.372 + 120.000 + 50.000 + 30.000 + 100.000. */
    private static final long TONG_T1 = 2_692_372;

    private FakeNhaTroDb db;
    private FakePhongDao phongDao;
    private FakeHopDongDao hopDongDao;
    private FakeHoaDonDao hoaDonDao;
    private FakeCauHinhDao cauHinhDao;
    private FakeNhatKyHoatDongDao nhatKyDao;
    private SessionManager session;
    private NhaTroManager nhaTroManager;
    private HopDongManager hopDongManager;
    private ThuTienManager thuTienManager;
    private HoaDonManager manager;
    /** Hợp đồng phòng B01, trả sau, từ ngày 1 của 3 tháng trước, giá 2.200.000đ, 2 xe, số đầu 1250 và 310. */
    private long idB01;

    @Before
    public void setUp() {
        db = new FakeNhaTroDb();
        FakeDayTroDao dayTroDao = new FakeDayTroDao(db);
        phongDao = new FakePhongDao(db, dayTroDao);
        FakeNguoiThueDao nguoiThueDao = new FakeNguoiThueDao(db, phongDao);
        hopDongDao = new FakeHopDongDao(db, phongDao, nguoiThueDao);
        hoaDonDao = new FakeHoaDonDao(db);
        cauHinhDao = new FakeCauHinhDao();
        nhatKyDao = new FakeNhatKyHoatDongDao();
        session = new SessionManager();
        NhatKyLogger nhatKy = new NhatKyLogger(nhatKyDao, session);
        nhaTroManager = new NhaTroManager(db, dayTroDao, phongDao, nguoiThueDao, session);
        hopDongManager = new HopDongManager(
                db, hopDongDao, phongDao, nguoiThueDao, hoaDonDao, nhatKy, session);
        manager = new HoaDonManager(db, new FakeDichVuDao(db), hopDongDao, new FakeChiSoDienNuocDao(db),
                cauHinhDao, hoaDonDao, nhatKy, session);
        thuTienManager = new ThuTienManager(
                db, new FakeThanhToanDao(db, hoaDonDao), hoaDonDao, hopDongDao, nhatKy, session);
        loginAs(TaiKhoan.VAI_TRO_CHU_TRO);
        DayTro d = new DayTro();
        d.setTenDay("Dãy B");
        nhaTroManager.saveDayTro(d);
        idB01 = addHopDong("B01", thang(-3) + "-01", h -> { });
        saveBangGia(2091L, 15_000L);
    }

    // ----- Quyền -----

    @Test
    public void khongPhaiChuTro_hamNaoCungTuChoi() {
        chot(idB01, -3, 1342, 318);
        long id = lap(idB01, -3);
        int soNhatKy = nhatKyDao.getAll().size();
        session.clear();
        assertMoiHamBiTuChoi(id);
        loginAs(TaiKhoan.VAI_TRO_ADMIN);
        assertMoiHamBiTuChoi(id);
        loginAs(TaiKhoan.VAI_TRO_NGUOI_THUE);
        assertMoiHamBiTuChoi(id);
        assertEquals(1, hoaDonDao.getAll().size());
        assertEquals(soNhatKy, nhatKyDao.getAll().size());
    }

    private void assertMoiHamBiTuChoi(long id) {
        ThrowingRunnable[] cacHam = {
                () -> manager.getCacKyHoaDon(),
                () -> manager.getKyHoaDonMacDinh(),
                () -> manager.getAll(),
                () -> manager.getHoaDonTheoKy(thang(-3)),
                () -> manager.getById(id),
                () -> manager.getTenNhaTro(),
                () -> manager.previewTheoKy(idB01, thang(-2)),
                () -> manager.insertTheoKy(idB01, thang(-2), null),
                () -> manager.delete(id)};
        for (ThrowingRunnable ham : cacHam) {
            assertThrows(SecurityException.class, ham);
        }
    }

    // ----- Lập hóa đơn theo kỳ (FR40) -----

    /** Ca T1. */
    @Test
    public void T1_lap_luuDu6Khoan_ngayLapHomNay_coNhatKy() {
        chot(idB01, -3, 1342, 318);
        HoaDon xemTruoc = manager.previewTheoKy(idB01, thang(-3));
        assertEquals(TONG_T1, HoaDonCalculator.calcTongTien(xemTruoc));
        assertFalse(xemTruoc.isDaLap());
        assertTrue("Xem trước thì chưa lưu (FR40.7)", hoaDonDao.getAll().isEmpty());

        HoaDon hd = manager.getById(lap(idB01, -3));
        assertEquals(TONG_T1, HoaDonCalculator.calcTongTien(hd));
        assertEquals(6, hd.getDsChiTiet().size());
        assertEquals(HoaDon.LOAI_THEO_KY, hd.getLoaiHoaDon());
        assertEquals(thang(-3), hd.getKy());
        assertEquals(DateUtils.today(), hd.getNgayLap());
        assertEquals(Long.valueOf(2_200_000), hd.getGiaThueDaDung());
        assertEquals("B01", hd.getHopDong().getMaPhong());
        assertNhatKyCuoi("Lập hóa đơn", "Phòng B01, tháng " + ten(-3));
    }

    /** FR40.2: mỗi kỳ một hóa đơn, phải lập lần lượt. */
    @Test
    public void lap_phaiLanLuot_moiKyMotLan() {
        chot(idB01, -3, 1342, 318);
        chot(idB01, -2, 1400, 325);
        assertTuChoi(R.string.loi_hoa_don_ky_truoc, () -> lap(idB01, -2), ten(-3));
        lap(idB01, -3);
        assertTuChoi(R.string.loi_hoa_don_da_lap, () -> lap(idB01, -3), ten(-3));
        HoaDon hd = manager.getById(lap(idB01, -2));
        ChiTietHoaDon dien = hd.getChiTiet(ChiTietHoaDon.LOAI_DIEN);
        assertEquals("Số cũ là số mới của kỳ trước", Integer.valueOf(1342), dien.getChiSoCu());
        assertEquals(58 * 2091, dien.getThanhTien());
        assertEquals(2, hoaDonDao.getAll().size());
    }

    /** FR40.3, ca M4: tháng chưa hết thì chưa lập được, tháng vừa hết thì được. */
    @Test
    public void lap_thangChuaHet_tuChoi() {
        long id = addHopDong("B02", thang(-1) + "-01", h -> { });
        chot(id, -1, 1300, 315);
        chot(id, 0, 1350, 320);
        lap(id, -1);
        assertTuChoi(R.string.loi_hoa_don_chua_het_thang, () -> lap(id, 0),
                ten(0), FormatUtils.formatDate(thang(1) + "-01"));
        assertTuChoi(R.string.loi_hoa_don_chua_het_thang, () -> manager.previewTheoKy(id, thang(1)),
                ten(1), FormatUtils.formatDate(thang(2) + "-01"));
    }

    @Test
    public void lap_chuaChot_hoacNgoaiHopDong_tuChoi() {
        assertTuChoi(R.string.loi_hoa_don_chua_chot, () -> lap(idB01, -3), ten(-3));
        assertTuChoi(R.string.loi_ky_ngoai_hop_dong, () -> lap(idB01, -4), ten(-4));
        assertTuChoi(R.string.loi_khong_tim_thay_hop_dong, () -> lap(999, -3));
        assertTrue(hoaDonDao.getAll().isEmpty());
    }

    /** KT6: thiếu một đơn giá cũng không lập, không âm thầm tính thành 0đ. */
    @Test
    public void lap_thieuDonGia_tuChoi() {
        FakeDichVuDao chuaCoGia = new FakeDichVuDao(db);
        FakeChiSoDienNuocDao chiSoDao = new FakeChiSoDienNuocDao(db);
        manager = new HoaDonManager(db, chuaCoGia, hopDongDao, chiSoDao, cauHinhDao, hoaDonDao,
                new NhatKyLogger(nhatKyDao, session), session);
        chot(idB01, -3, 1342, 318);
        assertTuChoi(R.string.loi_hoa_don_thieu_gia, () -> lap(idB01, -3));
        db.runInTransaction(() -> {
            for (String loai : new String[]{DichVu.LOAI_DIEN, DichVu.LOAI_NUOC, DichVu.LOAI_INTERNET,
                    DichVu.LOAI_RAC}) {
                chuaCoGia.update(new DichVu(loai, 0L));
            }
        });
        assertTuChoi(R.string.loi_hoa_don_thieu_gia, () -> lap(idB01, -3));
        db.runInTransaction(() -> chuaCoGia.update(new DichVu(DichVu.LOAI_GUI_XE, 0L)));
        assertEquals("Giá 0đ là có giá", 2_200_000, HoaDonCalculator.calcTongTien(manager.getById(lap(idB01, -3))));
    }

    /** Ca T5: quá ngày kết thúc mà chưa gia hạn thì hợp đồng vẫn hiệu lực, vẫn lập hóa đơn. */
    @Test
    public void T5_hopDongHetHan_vanLapDuoc() {
        long id = addHopDong("B02", thang(-3) + "-01", h -> h.setNgayKetThuc(thang(-2) + "-15"));
        chot(id, -3, 1300, 315);
        chot(id, -2, 1350, 320);
        chot(id, -1, 1400, 325);
        lap(id, -3);
        lap(id, -2);
        lap(id, -1);
        assertEquals(3, hoaDonDao.getByHopDong(id).size());
    }

    /** Hợp đồng có ngày trả phòng thì kỳ cuối là hóa đơn cuối, MD09 lập. */
    @Test
    public void hopDongDaTraPhong_khongLapTheoKy() {
        long id = addHopDong("B02", thang(-3) + "-01", h -> {
            h.setNgayTraPhong(thang(-2) + "-15");
            h.setLyDoKetThuc(HopDong.LY_DO_KHACH_TRA_PHONG);
        });
        chot(id, -3, 1300, 315);
        assertTuChoi(R.string.loi_ky_ngoai_hop_dong, () -> lap(id, -3), ten(-3));
        assertEquals("Chỉ còn phòng B01", 1, manager.getHoaDonTheoKy(thang(-3)).size());
    }

    /** FR21.1, FR45.1: đổi số xe, đổi giá niêm yết (ca T4) không đụng hóa đơn đã lập, giá lấy theo hợp đồng. */
    @Test
    public void T4_doiSoXe_doiGiaNiemYet_hoaDonCuGiuNguyen() {
        chot(idB01, -3, 1342, 318);
        long kyDau = lap(idB01, -3);
        hopDongManager.updateSoXe(idB01, 0);
        Phong p = findPhong("B01");
        p.setGiaNiemYet(9_000_000);
        nhaTroManager.savePhong(p);
        assertEquals(TONG_T1, HoaDonCalculator.calcTongTien(manager.getById(kyDau)));
        chot(idB01, -2, 1342, 318);
        HoaDon kyHai = manager.getById(lap(idB01, -2));
        assertEquals(2_200_000 + 80_000, HoaDonCalculator.calcTongTien(kyHai));
    }

    /** Ca S7, FR32.1: đổi giá nước 15.000đ thành 16.000đ sau khi lập, hóa đơn cũ giữ 120.000đ. */
    @Test
    public void S7_doiBangGia_hoaDonDaLapGiuGiaCu() {
        chot(idB01, -3, 1342, 318);
        long id = lap(idB01, -3);
        saveBangGia(3_000L, 16_000L);
        HoaDon hd = manager.getById(id);
        assertEquals(120_000, hd.getChiTiet(ChiTietHoaDon.LOAI_NUOC).getThanhTien());
        assertEquals(Long.valueOf(15_000), hd.getChiTiet(ChiTietHoaDon.LOAI_NUOC).getDonGia());
        assertEquals(TONG_T1, HoaDonCalculator.calcTongTien(hd));
        chot(idB01, -2, 1342, 319);
        assertEquals("Hóa đơn lập sau dùng giá mới", 16_000,
                manager.getById(lap(idB01, -2)).getChiTiet(ChiTietHoaDon.LOAI_NUOC).getThanhTien());
    }

    /** Ca T7, T14: trả trước, mỗi hóa đơn thu điện nước kỳ này và tiền phòng tháng sau, theo giá của tháng sau. */
    @Test
    public void T7_T14_traTruoc_doiGiaGiuaChung() {
        long id = lapTraTruoc("B02", thang(-3) + "-01");
        assertEquals("Hóa đơn nhận phòng", 1, hoaDonDao.getByHopDong(id).size());
        hopDongManager.updateGiaThue(id, 2_400_000, thang(-1));
        chot(id, -3, 1300, 315);
        chot(id, -2, 1350, 320);
        chot(id, -1, 1400, 325);
        assertEquals(2_200_000, tienPhong(lap(id, -3)));
        assertEquals(2_400_000, tienPhong(lap(id, -2)));
        assertEquals(2_400_000, tienPhong(lap(id, -1)));
    }

    // ----- Sửa tiền phòng trước khi lưu (FR47.1) -----

    @Test
    public void suaTienPhong_chiKhiTinhTheoNgay() {
        long id = addHopDong("B02", thang(-2) + "-10", h -> { });
        chot(id, -2, 1250, 310);
        chot(id, -1, 1250, 310);
        assertLoiTienPhong(R.string.loi_tien_phong, () -> manager.insertTheoKy(id, thang(-2), -1L));
        assertLoiTienPhong(R.string.loi_tien_phong_qua_lon,
                () -> manager.insertTheoKy(id, thang(-2), NhaTroManager.GIA_TOI_DA + 1));
        HoaDon kyDau = manager.getById(manager.insertTheoKy(id, thang(-2), 1_500_000L));
        assertEquals(1_500_000 + 180_000, HoaDonCalculator.calcTongTien(kyDau));
        assertEquals("Vẫn nhớ giá cả tháng", Long.valueOf(2_200_000), kyDau.getGiaThueDaDung());
        assertTuChoi(R.string.loi_tien_phong_du_thang, () -> manager.insertTheoKy(id, thang(-1), 1_500_000L));
        assertEquals(1, hoaDonDao.getByHopDong(id).size());
    }

    private static void assertLoiTienPhong(int idThongBao, ThrowingRunnable viec) {
        InputException e = assertThrows(InputException.class, viec);
        assertEquals(HoaDonManager.TRUONG_TIEN_PHONG, e.getTruong());
        assertEquals(idThongBao, e.getIdThongBao());
    }

    // ----- Sửa chỉ số đã lên hóa đơn (FR38.1, FR38.2, FR38.3) -----

    /** Ca S2: gõ 1.432 thay vì 1.342, sửa vào ngày hôm sau. */
    @Test
    public void S2_suaChiSo_hoaDonTinhLai_giuNgayLapVaTienDaThu() {
        chot(idB01, -3, 1432, 318);
        long id = lap(idB01, -3);
        assertEquals(2_880_562, HoaDonCalculator.calcTongTien(manager.getById(id)));
        hoaDonDao.getRow(id).setNgayLap("2020-01-01");
        thu(id, 2_880_562);
        saveBangGia(9_999L, 99_999L);

        assertTrue("Phải báo là hóa đơn đã tính lại", manager.updateChiSo(createChiSo(idB01, -3, 1342, 318)));
        HoaDon hd = manager.getById(id);
        assertEquals("Theo đơn giá đã lưu, không theo bảng giá mới", TONG_T1, HoaDonCalculator.calcTongTien(hd));
        assertEquals("2020-01-01", hd.getNgayLap());
        assertEquals(2_880_562, hd.getDaThu());
        assertEquals(0, HoaDonCalculator.calcConLai(hd));
        assertEquals(188_190, HoaDonCalculator.calcCanHoan(hd));
        assertEquals(6, hd.getDsChiTiet().size());
    }

    @Test
    public void suaChiSo_kyChuaCoHoaDon_khongBaoTinhLai() {
        chot(idB01, -3, 1342, 318);
        lap(idB01, -3);
        chot(idB01, -2, 1400, 325);
        assertFalse(manager.updateChiSo(createChiSo(idB01, -2, 1390, 324)));
        assertEquals(TONG_T1, HoaDonCalculator.calcTongTien(hoaDonDao.getAll().get(0)));
    }

    /** FR38.1, cuối ca S2: kỳ sau đã có hóa đơn thì từ chối, không số nào đổi. */
    @Test
    public void S2_kySauDaCoHoaDon_tuChoiSua() {
        chot(idB01, -3, 1432, 318);
        chot(idB01, -2, 1500, 330);
        lap(idB01, -3);
        lap(idB01, -2);
        assertTuChoi(R.string.loi_chi_so_da_thanh_so_cu,
                () -> manager.updateChiSo(createChiSo(idB01, -3, 1342, 318)), ten(-2));
        assertEquals(1432, findChiSo(idB01, -3).getChiSoDienMoi());
        assertEquals(2_880_562, HoaDonCalculator.calcTongTien(hoaDonDao.getAll().get(0)));
        assertTrue("Kỳ mới nhất vẫn sửa được", manager.updateChiSo(createChiSo(idB01, -2, 1490, 330)));
        assertEquals(58 * 2091, dien(hoaDonDao.getAll().get(1)).getThanhTien());
    }

    /** Ca M1, FR38.2: chỉ số lúc nhận phòng gõ thiếu 100 kWh. */
    @Test
    public void M1_suaSoLucNhanPhong_motHoaDonThiTinhLai_haiThiTuChoi() {
        chot(idB01, -3, 1442, 318);
        long id = lap(idB01, -3);
        long tongCu = HoaDonCalculator.calcTongTien(manager.getById(id));
        thu(id, tongCu);
        assertTrue(manager.updateChiSoBanDau(idB01, 1350, 310));
        HoaDon hd = manager.getById(id);
        assertEquals(Integer.valueOf(1350), dien(hd).getChiSoCu());
        assertEquals("Giảm 100 × 2.091đ", tongCu - 209_100, HoaDonCalculator.calcTongTien(hd));
        assertEquals("Đã trả đủ thì cần hoàn phần dư", 209_100, HoaDonCalculator.calcCanHoan(hd));

        chot(idB01, -2, 1500, 330);
        assertTrue("Chốt thêm kỳ mà chưa lập hóa đơn thì vẫn sửa được",
                manager.updateChiSoBanDau(idB01, 1351, 310));
        lap(idB01, -2);
        assertTuChoi(R.string.loi_so_nhan_phong_da_dung, () -> manager.updateChiSoBanDau(idB01, 1352, 310));
        assertEquals(1351, hopDongDao.getById(idB01).getChiSoDienBanDau());
    }

    /** Ca M5: hóa đơn nhận phòng không có điện nước nên không tính vào "tối đa một hóa đơn". */
    @Test
    public void M5_hopDongMoiTraTruoc_hoaDonNhanPhongKhongTinh() {
        long id = lapTraTruoc("B02", thang(-2) + "-01");
        assertFalse(manager.updateChiSoBanDau(id, 1260, 311));
        chot(id, -2, 1300, 320);
        lap(id, -2);
        assertEquals(2, hoaDonDao.getByHopDong(id).size());
        assertTrue(manager.updateChiSoBanDau(id, 1270, 312));
        List<HoaDon> ds = hoaDonDao.getByHopDong(id);
        assertEquals("Hóa đơn nhận phòng giữ nguyên", 1, ds.get(0).getDsChiTiet().size());
        assertEquals(30 * 2091, dien(ds.get(1)).getThanhTien());
    }

    /** Ca M5, nửa đầu: hợp đồng cũ đã kết thúc vẫn sửa được chỉ số cuối, hóa đơn cuối tính lại. */
    @Test
    public void M5_hopDongCuDaKetThuc_hoaDonCuoiTinhLai() {
        long id = addHopDong("B02", thang(-2) + "-01", h -> {
            h.setNgayTraPhong(thang(-2) + "-20");
            h.setLyDoKetThuc(HopDong.LY_DO_DOI_CACH_THU);
        });
        chot(id, -2, 1300, 320);
        HoaDon cuoi = HoaDonCalculator.createTheoKy(
                hopDongDao.getById(id), findChiSo(id, -2), manager.getBangGia(), DateUtils.today());
        cuoi.setLoaiHoaDon(HoaDon.LOAI_CUOI);
        db.runInTransaction(() -> hoaDonDao.insert(cuoi));
        assertTrue(manager.updateChiSo(createChiSo(id, -2, 1290, 320)));
        assertEquals(40 * 2091, dien(hoaDonDao.getByHopDong(id).get(0)).getThanhTien());
    }

    // ----- Xóa (FR94) -----

    @Test
    public void xoa_hoaDonMoiNhat_coNhatKy_lapLaiNgayMoi() {
        chot(idB01, -3, 1342, 318);
        chot(idB01, -2, 1400, 325);
        long kyDau = lap(idB01, -3);
        long kyHai = lap(idB01, -2);
        assertTuChoi(R.string.loi_xoa_hoa_don_cu, () -> manager.delete(kyDau), ten(-2));
        manager.delete(kyHai);
        assertNhatKyCuoi("Xóa hóa đơn", "Phòng B01, tháng " + ten(-2));
        assertTuChoi(R.string.loi_khong_tim_thay_hoa_don, () -> manager.delete(kyHai));
        assertEquals(DateUtils.today(), manager.getById(lap(idB01, -2)).getNgayLap());
    }

    @Test
    public void xoa_daThu_hoacCoKhoanGiam_hoacDaKetThuc_tuChoi() {
        chot(idB01, -3, 1342, 318);
        long id = lap(idB01, -3);
        thu(id, 1);
        assertTuChoi(R.string.loi_xoa_hoa_don_da_thu, () -> manager.delete(id));
        xoaMoiLanThu(id);
        hoaDonDao.getRow(id).setKhoanGiam(1);
        assertTuChoi(R.string.loi_xoa_hoa_don_co_khoan_giam, () -> manager.delete(id));
        hoaDonDao.getRow(id).setKhoanGiam(0);
        hoaDonDao.getRow(id).setTienPhongNgayConLai(929_000L);
        assertTuChoi(R.string.loi_xoa_hoa_don_co_khoan_giam, () -> manager.delete(id));
        hoaDonDao.getRow(id).setTienPhongNgayConLai(null);

        long idCu = addHopDong("B02", thang(-3) + "-01", h -> { });
        chot(idCu, -3, 1300, 315);
        long hoaDonCu = lap(idCu, -3);
        hopDongDao.setDaKetThuc(idCu, thang(-3) + "-28");
        assertTuChoi(R.string.loi_hop_dong_da_ket_thuc, () -> manager.delete(hoaDonCu));
        assertEquals(2, hoaDonDao.getAll().size());
    }

    /** FR94.2. */
    @Test
    public void xoa_hoaDonNhanPhong_tuChoi() {
        long id = lapTraTruoc("B02", thang(-1) + "-01");
        long nhanPhong = hoaDonDao.getByHopDong(id).get(0).getId();
        assertTuChoi(R.string.loi_xoa_hoa_don_nhan_phong, () -> manager.delete(nhanPhong));
    }

    /** Ca M10, FR94.3: 2.200.000đ, đổi 2.400.000đ từ tháng trước, lập rồi lại đổi từ tháng này. */
    @Test
    public void M10_xoaHoaDon_hopDongKhongConNhoGia() {
        assertM10(2_600_000);
    }

    /** Ca M10, nửa sau: lần đổi thứ hai quay về đúng giá đầu vẫn từ chối. */
    @Test
    public void M10_lanDoiThuHaiQuayVeGiaDau_vanTuChoi() {
        assertM10(2_200_000);
    }

    private void assertM10(long giaLanHai) {
        hopDongManager.updateGiaThue(idB01, 2_400_000, thang(-2));
        chot(idB01, -3, 1342, 318);
        chot(idB01, -2, 1400, 325);
        long kyDau = lap(idB01, -3);
        long kyHai = lap(idB01, -2);
        hopDongManager.updateGiaThue(idB01, giaLanHai, thang(-1));
        manager.delete(kyHai);
        long lapLai = lap(idB01, -2);
        assertEquals("Lập lại vẫn đúng giá cũ", 2_400_000, tienPhong(lapLai));
        manager.delete(lapLai);
        assertTuChoi(R.string.loi_xoa_hoa_don_khac_gia, () -> manager.delete(kyDau), "2.200.000đ", "2.400.000đ");
        assertEquals(1, hoaDonDao.getAll().size());
    }

    // ----- Danh sách theo tháng -----

    @Test
    public void danhSach_chuaLapDungTruoc_kemViecPhaiLam() {
        long idB02 = addHopDong("B02", thang(-2) + "-01", h -> { });
        long idA01 = addHopDong("A01", thang(-2) + "-01", h -> { });
        chot(idA01, -2, 1300, 315);
        chot(idB01, -3, 1342, 318);
        chot(idB01, -2, 1400, 325);
        List<HoaDon> ds = manager.getHoaDonTheoKy(thang(-2));
        assertDong(ds.get(0), idA01, null, -2);
        assertDong(ds.get(1), idB01, HoaDon.CAN_LAP_KY_TRUOC, -3);
        assertDong(ds.get(2), idB02, HoaDon.CAN_CHOT_CHI_SO, -2);
        assertEquals(3, ds.size());

        lap(idA01, -2);
        lap(idB01, -3);
        ds = manager.getHoaDonTheoKy(thang(-2));
        assertDong(ds.get(0), idB01, null, -2);
        assertEquals("Đã lập xuống cuối", idA01, ds.get(2).getIdHopDong());
        assertTrue(ds.get(2).isDaLap());
        assertEquals(1, manager.getHoaDonTheoKy(thang(-3)).size());
    }

    private static void assertDong(HoaDon hd, long idHopDong, String viec, int kyCuaViec) {
        assertEquals(idHopDong, hd.getIdHopDong());
        assertFalse(hd.isDaLap());
        assertEquals(viec, hd.getCanLamTruoc());
        assertEquals(thang(kyCuaViec), hd.getKyCanLamTruoc());
    }

    /** Tháng này chưa hết thì không có gì để lập, nhưng hóa đơn nhận phòng của tháng này vẫn hiện. */
    @Test
    public void danhSach_thangNay_chiCoHoaDonNhanPhong() {
        long id = lapTraTruoc("B02", thang(0) + "-01");
        List<HoaDon> ds = manager.getHoaDonTheoKy(thang(0));
        assertEquals(1, ds.size());
        assertEquals(id, ds.get(0).getIdHopDong());
        assertEquals(HoaDon.LOAI_NHAN_PHONG, ds.get(0).getLoaiHoaDon());
    }

    @Test
    public void cacKy_gomThangCuaHoaDonNhanPhongLapSom() {
        assertEquals(Arrays.asList(thang(0), thang(-1), thang(-2), thang(-3)), manager.getCacKyHoaDon());
        assertEquals(thang(-1), manager.getKyHoaDonMacDinh());
        lapTraTruoc("B02", thang(1) + "-01");
        assertEquals(thang(1), manager.getCacKyHoaDon().get(0));

        hopDongDao.clear();
        xoaHetHoaDon();
        assertEquals(Collections.emptyList(), manager.getCacKyHoaDon());
        assertEquals(thang(0), manager.getKyHoaDonMacDinh());
        lapTraTruoc("B03", thang(2) + "-01");
        assertEquals(Collections.singletonList(thang(2)), manager.getCacKyHoaDon());
        assertEquals(thang(2), manager.getKyHoaDonMacDinh());
    }

    /** FR57.1. */
    @Test
    public void tenNhaTro_chuaCoCauHinhThiNull() {
        assertNull(manager.getTenNhaTro());
        cauHinhDao.cauHinh = new CauHinh();
        cauHinhDao.cauHinh.setTenNhaTro("Nhà trọ mẫu");
        assertEquals("Nhà trọ mẫu", manager.getTenNhaTro());
    }

    // ----- Hàm phụ -----

    private static String ten(int cachThangNay) {
        return FormatUtils.formatMonth(thang(cachThangNay));
    }

    private long lap(long idHopDong, int cachThangNay) {
        return manager.insertTheoKy(idHopDong, thang(cachThangNay), null);
    }

    private void chot(long idHopDong, int cachThangNay, int dien, int nuoc) {
        manager.insertChiSo(createChiSo(idHopDong, cachThangNay, dien, nuoc));
    }

    private static ChiSoDienNuoc createChiSo(long idHopDong, int cachThangNay, int dien, int nuoc) {
        ChiSoDienNuoc c = new ChiSoDienNuoc();
        c.setIdHopDong(idHopDong);
        c.setKy(thang(cachThangNay));
        c.setChiSoDienMoi(dien);
        c.setChiSoNuocMoi(nuoc);
        return c;
    }

    private ChiSoDienNuoc findChiSo(long idHopDong, int cachThangNay) {
        for (ChiSoDienNuoc c : manager.getChiSoTheoKy(thang(cachThangNay))) {
            if (c.getIdHopDong() == idHopDong) {
                return c;
            }
        }
        throw new AssertionError("Không thấy chỉ số");
    }

    /** Ghi thu qua ThuTienManager như app thật, không sửa thẳng số đã thu. */
    private void thu(long idHoaDon, long soTien) {
        ThanhToan tt = new ThanhToan();
        tt.setIdHoaDon(idHoaDon);
        tt.setSoTien(soTien);
        tt.setNgayTra(DateUtils.today());
        tt.setHinhThuc(ThanhToan.HINH_THUC_TIEN_MAT);
        thuTienManager.insert(tt);
    }

    private void xoaMoiLanThu(long idHoaDon) {
        for (ThanhToan tt : thuTienManager.getThanhToan(idHoaDon)) {
            thuTienManager.delete(tt.getId());
        }
    }

    private long tienPhong(long idHoaDon) {
        return manager.getById(idHoaDon).getChiTiet(ChiTietHoaDon.LOAI_TIEN_PHONG).getThanhTien();
    }

    private static ChiTietHoaDon dien(HoaDon hd) {
        return hd.getChiTiet(ChiTietHoaDon.LOAI_DIEN);
    }

    private void saveBangGia(long dien, long nuoc) {
        manager.saveBangGia(Arrays.asList(
                new DichVu(DichVu.LOAI_DIEN, dien), new DichVu(DichVu.LOAI_NUOC, nuoc),
                new DichVu(DichVu.LOAI_INTERNET, 50_000L), new DichVu(DichVu.LOAI_RAC, 30_000L),
                new DichVu(DichVu.LOAI_GUI_XE, 50_000L)));
    }

    private void xoaHetHoaDon() {
        db.runInTransaction(() -> {
            for (HoaDon hd : hoaDonDao.getAll()) {
                hoaDonDao.delete(hd.getId());
            }
        });
    }

    /** Đặt thẳng hợp đồng trả sau vào "CSDL". */
    private long addHopDong(String maPhong, String ngayBatDau, Consumer<HopDong> chinh) {
        HopDong h = createHopDong(maPhong, ngayBatDau);
        chinh.accept(h);
        return hopDongDao.addRow(h);
    }

    /** Lập qua HopDongManager để có luôn hóa đơn nhận phòng. */
    private long lapTraTruoc(String maPhong, String ngayBatDau) {
        HopDong h = createHopDong(maPhong, ngayBatDau);
        h.setCachThu(HopDong.CACH_THU_TRA_TRUOC);
        hopDongManager.insert(h, null);
        return hopDongDao.getByPhong(h.getIdPhong()).get(0).getId();
    }

    private HopDong createHopDong(String maPhong, String ngayBatDau) {
        Phong p = new Phong();
        p.setMaPhong(maPhong);
        p.setIdDayTro(1);
        p.setGiaNiemYet(1_800_000);
        nhaTroManager.savePhong(p);
        long idPhong = findPhong(maPhong).getId();
        NguoiThue n = new NguoiThue();
        n.setHoTen("Mẫu " + maPhong);
        n.setSoDienThoai("0900000000");
        n.setSoGiayTo("MAU");
        n.setIdPhong(idPhong);
        n.setNgayVao("2020-01-01");
        nhaTroManager.saveNguoiThue(n);
        HopDong h = new HopDong();
        h.setIdPhong(idPhong);
        h.setIdNguoiDaiDien(nhaTroManager.searchNguoiThue(n.getHoTen()).get(0).getId());
        h.setNgayBatDau(ngayBatDau);
        h.setNgayKetThuc("2099-12-31");
        h.setCachThu(HopDong.CACH_THU_TRA_SAU);
        h.setGiaMoi(2_200_000);
        h.setSoXe(2);
        h.setChiSoDienBanDau(1250);
        h.setChiSoNuocBanDau(310);
        return h;
    }

    private Phong findPhong(String maPhong) {
        for (Phong p : phongDao.getAll()) {
            if (p.getMaPhong().equals(maPhong)) {
                return p;
            }
        }
        throw new AssertionError("Không có phòng " + maPhong);
    }

    private static void assertTuChoi(int idThongBao, ThrowingRunnable viec, Object... thamSo) {
        StateException e = assertThrows(StateException.class, viec);
        assertEquals(idThongBao, e.getIdThongBao());
        assertArrayEquals(thamSo, e.getThamSo());
    }

    private void assertNhatKyCuoi(String hanhDong, String doiTuong) {
        List<NhatKyHoatDong> ds = nhatKyDao.getAll();
        NhatKyHoatDong nk = ds.get(ds.size() - 1);
        assertEquals(hanhDong, nk.getHanhDong());
        assertEquals(doiTuong, nk.getDoiTuong());
    }

    private void loginAs(String vaiTro) {
        TaiKhoan tk = new TaiKhoan();
        tk.setTenDangNhap("mau1");
        tk.setVaiTro(vaiTro);
        session.setCurrent(tk);
    }
}
