package com.example.nhatrodoan.utils;

import static com.example.nhatrodoan.utils.NgayMau.cachHomNay;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.database.FakeDayTroDao;
import com.example.nhatrodoan.database.FakeHoaDonDao;
import com.example.nhatrodoan.database.FakeHopDongDao;
import com.example.nhatrodoan.database.FakeNguoiThueDao;
import com.example.nhatrodoan.database.FakeNhaTroDb;
import com.example.nhatrodoan.database.FakeNhatKyHoatDongDao;
import com.example.nhatrodoan.database.FakePhongDao;
import com.example.nhatrodoan.database.FakeThanhToanDao;
import com.example.nhatrodoan.models.ChiTietHoaDon;
import com.example.nhatrodoan.models.DayTro;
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

/**
 * Ghi thu, xóa lần thu, tính nợ quá hạn (MD08). Mã T, M, S là các ca ở mục 9 của SRS.
 * Tên, giá, ngày là DỮ LIỆU MẪU.
 */
public class ThuTienManagerTest {

    /** Tổng hóa đơn của ca T1. */
    private static final long TONG_T1 = 2_692_372;

    private FakeNhaTroDb db;
    private FakePhongDao phongDao;
    private FakeHopDongDao hopDongDao;
    private FakeHoaDonDao hoaDonDao;
    private FakeNhatKyHoatDongDao nhatKyDao;
    private SessionManager session;
    private NhaTroManager nhaTroManager;
    private ThuTienManager manager;
    /** Hợp đồng trả sau của phòng B01, bắt đầu 01/12/2025. */
    private long idB01;

    @Before
    public void setUp() {
        db = new FakeNhaTroDb();
        FakeDayTroDao dayTroDao = new FakeDayTroDao(db);
        phongDao = new FakePhongDao(db, dayTroDao);
        FakeNguoiThueDao nguoiThueDao = new FakeNguoiThueDao(db, phongDao);
        hopDongDao = new FakeHopDongDao(db, phongDao, nguoiThueDao);
        hoaDonDao = new FakeHoaDonDao(db);
        nhatKyDao = new FakeNhatKyHoatDongDao();
        session = new SessionManager();
        nhaTroManager = new NhaTroManager(db, dayTroDao, phongDao, nguoiThueDao, session);
        manager = new ThuTienManager(db, new FakeThanhToanDao(db, hoaDonDao), hoaDonDao, hopDongDao,
                new NhatKyLogger(nhatKyDao, session), session);
        loginAs(TaiKhoan.VAI_TRO_CHU_TRO);
        DayTro d = new DayTro();
        d.setTenDay("Dãy B");
        nhaTroManager.saveDayTro(d);
        idB01 = addHopDong(addPhong("B01"), "2025-12-01");
    }

    // ----- Quyền -----

    @Test
    public void khongPhaiChuTro_hamNaoCungTuChoi() {
        long id = addHoaDon(idB01, "2026-03", TONG_T1);
        thu(id, 1_000_000);
        long idLanThu = manager.getThanhToan(id).get(0).getId();
        int soNhatKy = nhatKyDao.getAll().size();
        ThrowingRunnable[] cacHam = {
                () -> manager.getThanhToan(id),
                () -> manager.insert(create(id, 1)),
                () -> manager.delete(idLanThu),
                () -> manager.getHoaDonConNo()};
        for (String vaiTro : new String[]{null, TaiKhoan.VAI_TRO_ADMIN, TaiKhoan.VAI_TRO_NGUOI_THUE}) {
            session.clear();
            if (vaiTro != null) {
                loginAs(vaiTro);
            }
            for (ThrowingRunnable ham : cacHam) {
                assertThrows(SecurityException.class, ham);
            }
        }
        assertEquals("Không ghi, không xóa gì", 1_000_000, hoaDonDao.getRow(id).getDaThu());
        assertEquals(soNhatKy, nhatKyDao.getAll().size());
    }

    // ----- Ghi thu (FR58) -----

    /** FR58.1 đến FR58.3: trả làm ba lần, lần cuối vừa đủ. */
    @Test
    public void thuMotPhan_roiThuDu_soConLaiGiamDan() {
        long id = addHoaDon(idB01, "2026-03", TONG_T1);
        assertEquals(TONG_T1, conLai(id));
        thu(id, 1_000_000);
        assertEquals(1_692_372, conLai(id));
        thu(id, 1_692_371);
        assertEquals("Còn 1đ vẫn là chưa đủ", 1, conLai(id));
        assertEquals(HoaDon.TRANG_THAI_QUA_HAN, trangThai(id, "2026-04-06"));
        thu(id, 1);
        assertEquals(0, conLai(id));
        assertEquals(HoaDon.TRANG_THAI_DA_THU, trangThai(id, "2026-04-06"));
        assertEquals(3, manager.getThanhToan(id).size());
    }

    /** Q-03: không có tiền thừa, dù chỉ thừa 1đ. */
    @Test
    public void thuQuaSoConLai_tuChoi_noiRoConBaoNhieu() {
        long id = addHoaDon(idB01, "2026-03", TONG_T1);
        thu(id, 1_000_000);
        InputException e = assertLoi(ThuTienManager.TRUONG_SO_TIEN, R.string.loi_thu_qua_con_lai,
                create(id, 1_692_373));
        assertArrayEquals(new Object[]{"1.692.372đ"}, e.getThamSo());
        // Gõ quá nhiều chữ số thì parseMoney trả về Long.MAX_VALUE.
        assertLoi(ThuTienManager.TRUONG_SO_TIEN, R.string.loi_thu_qua_con_lai, create(id, Long.MAX_VALUE));
        assertEquals(1_692_372, conLai(id));
        thu(id, 1_692_372);
        assertTuChoi(R.string.loi_hoa_don_da_du, () -> thu(id, 1));
        assertEquals(2, manager.getThanhToan(id).size());
    }

    /** KT1, KT4, KT5. */
    @Test
    public void nhapThieu_hoacSai_baoDungO_khongGhi() {
        long id = addHoaDon(idB01, "2026-03", TONG_T1);
        assertLoi(ThuTienManager.TRUONG_SO_TIEN, R.string.loi_so_tien_thu, create(id, 0));
        assertLoi(ThuTienManager.TRUONG_SO_TIEN, R.string.loi_so_tien_thu, create(id, -1));
        assertLoi(ThuTienManager.TRUONG_NGAY_TRA, R.string.loi_thieu_ngay_tra, create(id, 1, null));
        assertLoi(ThuTienManager.TRUONG_NGAY_TRA, R.string.loi_ngay_tra_tuong_lai,
                create(id, 1, cachHomNay(1)));
        // Trừ cọc, cấn trừ có điều kiện riêng (MD09), không đi cửa này.
        for (String hinhThuc : new String[]{null, "", "TRU_COC", "CAN_TRU"}) {
            ThanhToan tt = create(id, 1);
            tt.setHinhThuc(hinhThuc);
            assertLoi(ThuTienManager.TRUONG_HINH_THUC, R.string.loi_hinh_thuc, tt);
        }
        assertTuChoi(R.string.loi_khong_tim_thay_hoa_don, () -> thu(999, 1));
        assertEquals(TONG_T1, conLai(id));
        assertTrue(nhatKyDao.getAll().isEmpty());
    }

    @Test
    public void ghiThu_luuDuCot_ghiBuNgayCu_nhatKyKhongCoSoTien() {
        long id = addHoaDon(idB01, "2026-03", TONG_T1);
        ThanhToan homNay = create(id, 300_000);
        homNay.setHinhThuc(ThanhToan.HINH_THUC_CHUYEN_KHOAN);
        manager.insert(homNay);
        manager.insert(create(id, 200_000, cachHomNay(-10)));
        List<ThanhToan> ds = manager.getThanhToan(id);
        assertEquals("Mới đứng trước", 300_000, ds.get(0).getSoTien());
        assertEquals(DateUtils.today(), ds.get(0).getNgayTra());
        assertEquals(ThanhToan.HINH_THUC_CHUYEN_KHOAN, ds.get(0).getHinhThuc());
        assertEquals(cachHomNay(-10), ds.get(1).getNgayTra());
        assertEquals(ThanhToan.HINH_THUC_TIEN_MAT, ds.get(1).getHinhThuc());
        assertNhatKyCuoi("Ghi thanh toán", "Phòng B01, tháng 03/2026");
    }

    /** FR58.2, ca T13a: khoản giảm khi trả phòng cũng làm giảm số được thu. */
    @Test
    public void T13a_coKhoanGiam_chiThuDuocPhanConLai() {
        long id = addHoaDon(idB01, "2026-03", 2_058_640);
        hoaDonDao.getRow(id).setKhoanGiam(929_000);
        assertEquals(1_129_640, conLai(id));
        assertLoi(ThuTienManager.TRUONG_SO_TIEN, R.string.loi_thu_qua_con_lai, create(id, 1_129_641));
        thu(id, 1_129_640);
        assertEquals(0, conLai(id));
    }

    /** Ca S2: hóa đơn đã trả đủ rồi sửa chỉ số làm tổng giảm. Phần dư là số cần hoàn, không thu thêm được. */
    @Test
    public void S2_daTraDu_tongGiam_canHoanPhanDu() {
        long id = addHoaDon(idB01, "2026-03", 2_880_562);
        thu(id, 2_880_562);
        hoaDonDao.getRow(id).getDsChiTiet().get(0).setThanhTien(TONG_T1);
        HoaDon hd = hoaDonDao.getById(id);
        assertEquals(0, HoaDonCalculator.calcConLai(hd));
        assertEquals(188_190, HoaDonCalculator.calcCanHoan(hd));
        assertTuChoi(R.string.loi_hoa_don_da_du, () -> thu(id, 1));
        // Xóa lần thu rồi ghi lại đúng số mới thì hết phần dư.
        manager.delete(manager.getThanhToan(id).get(0).getId());
        thu(id, TONG_T1);
        assertEquals(0, HoaDonCalculator.calcCanHoan(hoaDonDao.getById(id)));
    }

    // ----- Xóa lần thu (FR66) -----

    /** Số của ca M2: còn 201.820đ, khách trả 100.000đ mà gõ 200.000đ. */
    @Test
    public void M2_xoaLanGhiNham_ghiLai_soConLaiDung() {
        long id = addHoaDon(idB01, "2026-03", 201_820);
        thu(id, 200_000);
        assertEquals(1_820, conLai(id));
        long idNham = manager.getThanhToan(id).get(0).getId();
        manager.delete(idNham);
        assertNhatKyCuoi("Xóa thanh toán", "Phòng B01, tháng 03/2026");
        assertEquals(201_820, conLai(id));
        thu(id, 100_000);
        assertEquals(101_820, conLai(id));
        assertTuChoi(R.string.loi_khong_tim_thay_lan_thu, () -> manager.delete(idNham));
        assertEquals(101_820, conLai(id));
    }

    @Test
    public void xoaMotLan_cacLanKhacConNguyen_hoaDonNoLai() {
        long id = addHoaDon(idB01, "2026-03", 500_000);
        thu(id, 200_000);
        thu(id, 300_000);
        assertEquals(HoaDon.TRANG_THAI_DA_THU, trangThai(id, "2026-04-06"));
        assertTrue(conNo("2026-04-06").isEmpty());
        manager.delete(manager.getThanhToan(id).get(0).getId());
        assertEquals(300_000, conLai(id));
        assertEquals(200_000, manager.getThanhToan(id).get(0).getSoTien());
        assertEquals("Xóa xong thì nợ hiện lại", 1, conNo("2026-04-06").size());
    }

    /** FR66.1, ca M2: số cần hoàn lúc trả phòng đã tính theo lần thu này. */
    @Test
    public void M2_hoaDonDaGhiTienPhongNgayConLai_khongXoaDuocLanThu() {
        long id = addHoaDon(idB01, "2026-03", 500_000);
        thu(id, 500_000);
        hoaDonDao.getRow(id).setTienPhongNgayConLai(0L);
        assertTuChoi(R.string.loi_xoa_lan_thu_da_tra_phong,
                () -> manager.delete(manager.getThanhToan(id).get(0).getId()));
        assertEquals(0, conLai(id));
    }

    // ----- Nợ quá hạn (FR63) -----

    /** Ca T6: kỳ 3 trả một phần. Ngày 3/4 chưa nợ, đúng hạn 5/4 chưa nợ, 6/4 mới nợ. Chỉ tính phần còn lại. */
    @Test
    public void T6_traMotPhan_quaHanMoiTinhNo() {
        long id = addHoaDon(idB01, "2026-03", TONG_T1);
        thu(id, 1_000_000);
        assertTrue(conNo("2026-04-03").isEmpty());
        assertTrue(conNo("2026-04-05").isEmpty());
        List<HoaDon> ds = conNo("2026-04-06");
        assertEquals(1, ds.size());
        assertEquals("B01", ds.get(0).getHopDong().getMaPhong());
        assertEquals("Mẫu B01", ds.get(0).getHopDong().getTenNguoiDaiDien());
        assertEquals(1_692_372, HoaDonCalculator.calcTongNo(ds));
        thu(id, 1_692_372);
        assertTrue(conNo("2026-04-06").isEmpty());
    }

    /** Ca M4: hóa đơn kỳ 12 hạn 5/1 năm sau. */
    @Test
    public void M4_hanQuaNamMoi() {
        addHoaDon(idB01, "2026-12", TONG_T1);
        assertTrue(conNo("2027-01-05").isEmpty());
        assertEquals(1, conNo("2027-01-06").size());
    }

    /** FR63.1: nhận phòng hạn là ngày bắt đầu hợp đồng, hóa đơn cuối hạn là ngày trả phòng. */
    @Test
    public void hanCuaHoaDonNhanPhong_vaHoaDonCuoi() {
        addHoaDon(idB01, null, 2_200_000);
        assertTrue(conNo("2025-12-01").isEmpty());
        assertEquals(1, conNo("2025-12-02").size());

        long idCu = addHopDong(addPhong("B02"), "2026-01-01");
        long cuoi = addHoaDon(idCu, "2026-03", 871_000);
        hoaDonDao.getRow(cuoi).setLoaiHoaDon(HoaDon.LOAI_CUOI);
        hopDongDao.setDaKetThuc(idCu, "2026-03-15");
        assertEquals(1, conNo("2026-03-15").size());
        assertEquals(2, conNo("2026-03-16").size());
    }

    /** Ca T3: khách cũ đi còn nợ, khách mới vào cùng phòng. Nợ ai người đó chịu, phòng chỉ đếm một lần. */
    @Test
    public void T3_hopDongDaKetThuc_vanConNo_xepRiengTungHopDong() {
        long idPhong = addPhong("A01");
        long idCu = addHopDong(idPhong, "2026-01-01");
        addHoaDon(idCu, "2026-02", 871_000);
        addHoaDon(idCu, "2026-01", 500_000);
        hopDongDao.setDaKetThuc(idCu, "2026-03-15");
        long idMoi = addHopDong(idPhong, "2026-03-20");
        addHoaDon(idMoi, "2026-03", 697_000);
        addHoaDon(idB01, "2026-03", TONG_T1);

        List<HoaDon> ds = conNo("2026-04-06");
        assertEquals(Arrays.asList(idCu, idCu, idMoi, idB01), Arrays.asList(ds.get(0).getIdHopDong(),
                ds.get(1).getIdHopDong(), ds.get(2).getIdHopDong(), ds.get(3).getIdHopDong()));
        assertEquals("Cùng hợp đồng thì cũ đứng trước", "2026-01", ds.get(0).getKy());
        assertTrue(ds.get(0).getHopDong().isDaKetThuc());
        assertEquals(500_000 + 871_000 + 697_000 + TONG_T1, HoaDonCalculator.calcTongNo(ds));
        assertEquals(2, HoaDonCalculator.countPhong(ds));
    }

    @Test
    public void khongCoHoaDon_tongNo0() {
        List<HoaDon> ds = manager.getHoaDonConNo();
        assertEquals(Collections.emptyList(), ds);
        assertEquals(0, HoaDonCalculator.calcTongNo(ds));
        assertEquals(0, HoaDonCalculator.countPhong(ds));
    }

    // ----- Hàm phụ -----

    private List<HoaDon> conNo(String homNay) {
        return manager.getHoaDonConNo(homNay);
    }

    private long conLai(long idHoaDon) {
        return HoaDonCalculator.calcConLai(hoaDonDao.getById(idHoaDon));
    }

    private String trangThai(long idHoaDon, String homNay) {
        return HoaDonCalculator.getTrangThaiThu(
                hopDongDao.getById(idB01), hoaDonDao.getById(idHoaDon), homNay);
    }

    private void thu(long idHoaDon, long soTien) {
        manager.insert(create(idHoaDon, soTien));
    }

    private static ThanhToan create(long idHoaDon, long soTien) {
        return create(idHoaDon, soTien, DateUtils.today());
    }

    private static ThanhToan create(long idHoaDon, long soTien, String ngayTra) {
        ThanhToan tt = new ThanhToan();
        tt.setIdHoaDon(idHoaDon);
        tt.setSoTien(soTien);
        tt.setNgayTra(ngayTra);
        tt.setHinhThuc(ThanhToan.HINH_THUC_TIEN_MAT);
        return tt;
    }

    /** Hóa đơn chỉ có một khoản tiền phòng. @param ky null là hóa đơn nhận phòng */
    private long addHoaDon(long idHopDong, String ky, long tong) {
        HoaDon hd = new HoaDon();
        hd.setIdHopDong(idHopDong);
        hd.setLoaiHoaDon(ky == null ? HoaDon.LOAI_NHAN_PHONG : HoaDon.LOAI_THEO_KY);
        hd.setKy(ky);
        hd.setNgayLap("2026-04-01");
        hd.getDsChiTiet().add(new ChiTietHoaDon(ChiTietHoaDon.LOAI_TIEN_PHONG, tong));
        long[] id = new long[1];
        db.runInTransaction(() -> id[0] = hoaDonDao.insert(hd));
        return id[0];
    }

    private long addPhong(String maPhong) {
        Phong p = new Phong();
        p.setMaPhong(maPhong);
        p.setIdDayTro(1);
        p.setGiaNiemYet(1_800_000);
        nhaTroManager.savePhong(p);
        for (Phong daLuu : phongDao.getAll()) {
            if (daLuu.getMaPhong().equals(maPhong)) {
                addNguoiThue(daLuu);
                return daLuu.getId();
            }
        }
        throw new AssertionError("Không có phòng " + maPhong);
    }

    private void addNguoiThue(Phong p) {
        NguoiThue n = new NguoiThue();
        n.setHoTen("Mẫu " + p.getMaPhong());
        n.setSoDienThoai("0900000000");
        n.setSoGiayTo("MAU");
        n.setIdPhong(p.getId());
        n.setNgayVao("2020-01-01");
        nhaTroManager.saveNguoiThue(n);
    }

    private long addHopDong(long idPhong, String ngayBatDau) {
        HopDong h = new HopDong();
        h.setIdPhong(idPhong);
        h.setIdNguoiDaiDien(nhaTroManager.searchNguoiThue(
                "Mẫu " + phongDao.getById(idPhong).getMaPhong()).get(0).getId());
        h.setNgayBatDau(ngayBatDau);
        h.setNgayKetThuc("2099-12-31");
        h.setCachThu(HopDong.CACH_THU_TRA_SAU);
        h.setGiaMoi(2_200_000);
        return hopDongDao.addRow(h);
    }

    private InputException assertLoi(String truong, int idThongBao, ThanhToan tt) {
        InputException e = assertThrows(InputException.class, () -> manager.insert(tt));
        assertEquals(truong, e.getTruong());
        assertEquals(idThongBao, e.getIdThongBao());
        return e;
    }

    private static void assertTuChoi(int idThongBao, ThrowingRunnable viec) {
        assertEquals(idThongBao, assertThrows(StateException.class, viec).getIdThongBao());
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
