package com.example.nhatrodoan.utils;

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
import com.example.nhatrodoan.database.FakeHoaDonDao;
import com.example.nhatrodoan.database.FakeHopDongDao;
import com.example.nhatrodoan.database.FakeNguoiThueDao;
import com.example.nhatrodoan.database.FakeNhaTroDb;
import com.example.nhatrodoan.database.FakeNhatKyHoatDongDao;
import com.example.nhatrodoan.database.FakePhongDao;
import com.example.nhatrodoan.models.CauHinh;
import com.example.nhatrodoan.models.ChiSoDienNuoc;
import com.example.nhatrodoan.models.DayTro;
import com.example.nhatrodoan.models.HopDong;
import com.example.nhatrodoan.models.NguoiThue;
import com.example.nhatrodoan.models.NhacChot;
import com.example.nhatrodoan.models.Phong;
import com.example.nhatrodoan.models.TaiKhoan;

import org.junit.Before;
import org.junit.Test;
import org.junit.function.ThrowingRunnable;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Chốt điện nước (FR35, FR38) khi chưa có hóa đơn nào. Phần có hóa đơn ở HoaDonManagerTest. Tên, chỉ số là DỮ LIỆU MẪU.
 * Tháng tính lùi từ tháng này nên chạy vào ngày nào cũng đúng.
 */
public class ChiSoDienNuocTest {

    private static final int DIEN_BAN_DAU = 1250;
    private static final int NUOC_BAN_DAU = 310;

    private FakePhongDao phongDao;
    private FakeHopDongDao hopDongDao;
    private FakeChiSoDienNuocDao chiSoDao;
    private FakeCauHinhDao cauHinhDao;
    private FakeNhatKyHoatDongDao nhatKyDao;
    private SessionManager session;
    private NhaTroManager nhaTroManager;
    private HoaDonManager manager;
    /** Hợp đồng phòng B01, bắt đầu từ 3 tháng trước, chưa chốt kỳ nào. */
    private long idB01;

    @Before
    public void setUp() {
        FakeNhaTroDb db = new FakeNhaTroDb();
        FakeDayTroDao dayTroDao = new FakeDayTroDao(db);
        phongDao = new FakePhongDao(db, dayTroDao);
        FakeNguoiThueDao nguoiThueDao = new FakeNguoiThueDao(db, phongDao);
        hopDongDao = new FakeHopDongDao(db, phongDao, nguoiThueDao);
        chiSoDao = new FakeChiSoDienNuocDao(db);
        cauHinhDao = new FakeCauHinhDao();
        nhatKyDao = new FakeNhatKyHoatDongDao();
        session = new SessionManager();
        nhaTroManager = new NhaTroManager(db, dayTroDao, phongDao, nguoiThueDao, session);
        manager = new HoaDonManager(db, null, hopDongDao, chiSoDao, cauHinhDao, new FakeHoaDonDao(db),
                new NhatKyLogger(nhatKyDao, session), session);
        loginAs(TaiKhoan.VAI_TRO_CHU_TRO);
        DayTro d = new DayTro();
        d.setTenDay("Dãy B");
        nhaTroManager.saveDayTro(d);
        idB01 = addHopDong("B01", thang(3), null);
    }

    // ----- Quyền -----

    @Test
    public void khongPhaiChuTro_hamNaoCungTuChoi() {
        session.clear();
        assertMoiHamBiTuChoi();
        loginAs(TaiKhoan.VAI_TRO_ADMIN);
        assertMoiHamBiTuChoi();
        loginAs(TaiKhoan.VAI_TRO_NGUOI_THUE);
        assertMoiHamBiTuChoi();
        assertTrue(chiSoDao.getAll().isEmpty());
        assertTrue(nhatKyDao.getAll().isEmpty());
    }

    private void assertMoiHamBiTuChoi() {
        ThrowingRunnable[] cacHam = {
                () -> manager.getCacKy(),
                () -> manager.getKyMacDinh(),
                () -> manager.getChiSoTheoKy(thang(3)),
                () -> manager.getNhacChot(),
                () -> manager.insertChiSo(create(idB01, 3, 1300, 320)),
                () -> manager.updateChiSo(create(idB01, 3, 1300, 320)),
                () -> manager.updateChiSoBanDau(idB01, 1, 1)};
        for (ThrowingRunnable ham : cacHam) {
            assertThrows(SecurityException.class, ham);
        }
    }

    // ----- Chỉ số cũ (FR35.2) -----

    /** Ca T2: kỳ đầu lấy chỉ số lúc nhận phòng, các kỳ sau lấy số mới của kỳ liền trước. */
    @Test
    public void chiSoCu_kyDauLayTuHopDong_kySauLayTuKyTruoc() {
        ChiSoDienNuoc kyDau = find(idB01, 3);
        assertTrue(kyDau.isKyDau());
        assertFalse(kyDau.isDaChot());
        assertEquals("B01", kyDau.getMaPhong());
        assertCu(DIEN_BAN_DAU, NUOC_BAN_DAU, kyDau);

        chot(3, 1342, 318);
        assertCu(DIEN_BAN_DAU, NUOC_BAN_DAU, find(idB01, 3));
        ChiSoDienNuoc kyHai = find(idB01, 2);
        assertFalse(kyHai.isKyDau());
        assertCu(1342, 318, kyHai);

        chot(2, 1400, 318);
        assertCu(1342, 318, find(idB01, 2));
        assertCu(1400, 318, find(idB01, 1));
    }

    // ----- Chốt (FR35) -----

    @Test
    public void chot_luuDungHopDongVaKy_khongGhiNhatKy() {
        chot(3, 1342, 318);
        ChiSoDienNuoc c = chiSoDao.getAll().get(0);
        assertEquals(idB01, c.getIdHopDong());
        assertEquals(thang(3), c.getKy());
        assertEquals(1342, c.getChiSoDienMoi());
        assertEquals(318, c.getChiSoNuocMoi());
        assertTrue("FR108.1 chỉ ghi khi sửa chỉ số", nhatKyDao.getAll().isEmpty());
    }

    /** Cả tháng không dùng thì số mới bằng số cũ, vẫn chốt được. Số 8 chữ số là mức ô nhập cho gõ. */
    @Test
    public void chot_bangSoCu_vaSoRatLon_deuDuoc() {
        chot(3, DIEN_BAN_DAU, NUOC_BAN_DAU);
        chot(2, 99_999_999, Integer.MAX_VALUE);
        ChiSoDienNuoc c = find(idB01, 2);
        assertEquals(99_999_999, c.getChiSoDienMoi());
        assertEquals(Integer.MAX_VALUE, c.getChiSoNuocMoi());
    }

    @Test
    public void chot_nhoHonSoCu_hoacDeTrong_baoDungO_neuSoCu() {
        assertLoi(HoaDonManager.TRUONG_CHI_SO_DIEN, R.string.loi_chi_so_nho_hon,
                () -> chot(3, DIEN_BAN_DAU - 1, 318), DIEN_BAN_DAU);
        assertLoi(HoaDonManager.TRUONG_CHI_SO_NUOC, R.string.loi_chi_so_nho_hon,
                () -> chot(3, 1342, NUOC_BAN_DAU - 1), NUOC_BAN_DAU);
        assertLoi(HoaDonManager.TRUONG_CHI_SO_DIEN, R.string.loi_chi_so_dien, () -> chot(3, -1, 318));
        assertLoi(HoaDonManager.TRUONG_CHI_SO_NUOC, R.string.loi_chi_so_nuoc, () -> chot(3, 1342, -1));
        assertTrue(chiSoDao.getAll().isEmpty());
    }

    @Test
    public void chot_boSotThangTruoc_biTuChoi_noiRoThangNao() {
        assertEquals(thang(3), find(idB01, 1).getKyConThieu());
        StateException e = assertThrows(StateException.class, () -> chot(1, 1342, 318));
        assertEquals(R.string.loi_chua_chot_ky_truoc, e.getIdThongBao());
        assertArrayEquals(new Object[]{FormatUtils.formatMonth(thang(3))}, e.getThamSo());

        chot(3, 1300, 315);
        assertEquals(thang(2), find(idB01, 1).getKyConThieu());
        assertNull(find(idB01, 2).getKyConThieu());
    }

    @Test
    public void chot_haiLanMotKy_hoacKyNgoaiHopDong_biTuChoi() {
        chot(3, 1342, 318);
        assertLoiTrangThai(R.string.loi_ky_da_chot, () -> chot(3, 1400, 320));
        assertLoiTrangThai(R.string.loi_ky_ngoai_hop_dong, () -> chot(4, 1400, 320));
        assertLoiTrangThai(R.string.loi_ky_ngoai_hop_dong, () -> chot(-1, 1400, 320));
        assertLoiTrangThai(R.string.loi_khong_tim_thay_hop_dong,
                () -> manager.insertChiSo(create(999, 3, 1400, 320)));
        assertEquals(1, chiSoDao.getAll().size());
        assertEquals(1342, chiSoDao.getAll().get(0).getChiSoDienMoi());
    }

    // ----- Sửa (FR38) -----

    /** Ca S2: gõ 1432 thay vì 1342. */
    @Test
    public void sua_kyGiua_kySauDoiSoCu_coNhatKy() {
        chot(3, 1300, 315);
        chot(2, 1432, 320);
        chot(1, 1500, 330);
        manager.updateChiSo(create(idB01, 2, 1342, 318));

        ChiSoDienNuoc kyGiua = find(idB01, 2);
        assertCu(1300, 315, kyGiua);
        assertEquals(1342, kyGiua.getChiSoDienMoi());
        assertEquals(318, kyGiua.getChiSoNuocMoi());
        ChiSoDienNuoc kySau = find(idB01, 1);
        assertCu(1342, 318, kySau);
        assertEquals("Số mới của kỳ sau giữ nguyên", 1500, kySau.getChiSoDienMoi());

        assertEquals(1, nhatKyDao.getAll().size());
        assertEquals("Sửa chỉ số", nhatKyDao.getAll().get(0).getHanhDong());
        assertEquals("Phòng B01, tháng " + FormatUtils.formatMonth(thang(2)),
                nhatKyDao.getAll().get(0).getDoiTuong());
    }

    /** FR35.3: sai ở bất kỳ kỳ nào cũng chặn, gồm cả kỳ liền sau. Bằng đúng hai đầu thì vẫn được. */
    @Test
    public void sua_lamAmKyNayHoacKySau_biTuChoi() {
        chot(3, 1300, 315);
        chot(2, 1342, 318);
        chot(1, 1500, 330);
        String kySau = FormatUtils.formatMonth(thang(1));
        assertLoi(HoaDonManager.TRUONG_CHI_SO_DIEN, R.string.loi_chi_so_nho_hon,
                () -> manager.updateChiSo(create(idB01, 2, 1299, 318)), 1300);
        assertLoi(HoaDonManager.TRUONG_CHI_SO_DIEN, R.string.loi_chi_so_vuot_ky_sau,
                () -> manager.updateChiSo(create(idB01, 2, 1501, 318)), 1500, kySau);
        assertLoi(HoaDonManager.TRUONG_CHI_SO_NUOC, R.string.loi_chi_so_vuot_ky_sau,
                () -> manager.updateChiSo(create(idB01, 2, 1342, 331)), 330, kySau);
        assertEquals(1342, find(idB01, 2).getChiSoDienMoi());
        assertTrue(nhatKyDao.getAll().isEmpty());

        manager.updateChiSo(create(idB01, 2, 1300, 330));
        assertEquals(1300, find(idB01, 2).getChiSoDienMoi());
        manager.updateChiSo(create(idB01, 1, 9999, 999));
        assertEquals("Kỳ mới nhất không có kỳ sau để chặn", 9999, find(idB01, 1).getChiSoDienMoi());
    }

    @Test
    public void sua_kyChuaChot_biTuChoi() {
        assertLoiTrangThai(R.string.loi_ky_chua_chot,
                () -> manager.updateChiSo(create(idB01, 3, 1300, 320)));
    }

    /** Ca M1: chỉ số lúc nhận phòng gõ thiếu 100. Sửa xong thì số cũ của kỳ đầu đổi theo (FR38.2). */
    @Test
    public void suaLucNhanPhong_kyDauDoiSoCu_khongVuotKyDau() {
        chot(3, 1400, 318);
        manager.updateChiSoBanDau(idB01, 1350, 311);
        assertCu(1350, 311, find(idB01, 3));
        assertEquals("Phòng B01, lúc nhận phòng", nhatKyDao.getAll().get(0).getDoiTuong());

        String kyDau = FormatUtils.formatMonth(thang(3));
        assertLoi(HoaDonManager.TRUONG_CHI_SO_DIEN, R.string.loi_chi_so_vuot_ky_sau,
                () -> manager.updateChiSoBanDau(idB01, 1401, 311), 1400, kyDau);
        assertLoi(HoaDonManager.TRUONG_CHI_SO_NUOC, R.string.loi_chi_so_vuot_ky_sau,
                () -> manager.updateChiSoBanDau(idB01, 1350, 319), 318, kyDau);
        assertLoi(HoaDonManager.TRUONG_CHI_SO_DIEN, R.string.loi_chi_so_dien,
                () -> manager.updateChiSoBanDau(idB01, -1, 311));
        assertCu(1350, 311, find(idB01, 3));
        assertEquals(1, nhatKyDao.getAll().size());
    }

    // ----- Danh sách theo kỳ (FR35.1) -----

    @Test
    public void danhSach_dungPhongCoHopDongTrongKy_chuaChotDungTruoc() {
        long idB02 = addHopDong("B02", thang(1), null);
        long idB03 = addHopDong("B03", thang(3), thang(2));
        long idA01 = addHopDong("A01", thang(3), null);
        assertHopDong(3, idA01, idB01, idB03);
        assertHopDong(2, idA01, idB01, idB03);
        assertHopDong(1, idA01, idB01, idB02);
        assertHopDong(4);

        manager.insertChiSo(create(idA01, 3, 1300, 315));
        assertHopDong(3, idB01, idB03, idA01);
    }

    /** Ca M5: hợp đồng đã kết thúc vẫn sửa được chỉ số cuối. */
    @Test
    public void hopDongDaKetThuc_vanSuaDuoc_khongChotQuaThangTraPhong() {
        long id = addHopDong("B04", thang(3), thang(2));
        manager.insertChiSo(create(id, 3, 1300, 315));
        manager.insertChiSo(create(id, 2, 1342, 318));
        manager.updateChiSo(create(id, 2, 1340, 318));
        assertEquals(1340, find(id, 2).getChiSoDienMoi());
        assertLoiTrangThai(R.string.loi_ky_ngoai_hop_dong,
                () -> manager.insertChiSo(create(id, 1, 1400, 320)));
    }

    @Test
    public void cacKy_tuThangNayLuiVeHopDongSomNhat() {
        assertEquals(Arrays.asList(thang(0), thang(1), thang(2), thang(3)), manager.getCacKy());
    }

    @Test
    public void chuaCoHopDongNaoDaBatDau_khongCoKyNao() {
        hopDongDao.clear();
        assertEquals(Collections.emptyList(), manager.getCacKy());
        addHopDong("B05", thang(-1), null);
        assertEquals(Collections.emptyList(), manager.getCacKy());
        assertEquals(thang(0), manager.getKyMacDinh());
    }

    /** M6-03: lập hợp đồng trước, khách chưa vào ở thì chưa có gì để chốt, kể cả khi cùng tháng này. */
    @Test
    public void hopDongChuaToiNgayBatDau_khongHien_khongChotDuoc() {
        hopDongDao.clear();
        long idMai = addHopDongTuNgay("B06", NgayMau.cachHomNay(1), null);
        assertEquals(Collections.emptyList(), manager.getCacKy());
        String kyDau = DateUtils.getMonth(NgayMau.cachHomNay(1));
        assertEquals(Collections.emptyList(), manager.getChiSoTheoKy(kyDau));
        ChiSoDienNuoc c = create(idMai, 0, 1300, 315);
        c.setKy(kyDau);
        assertLoiTrangThai(R.string.loi_ky_ngoai_hop_dong, () -> manager.insertChiSo(c));

        long idHomNay = addHopDongTuNgay("B07", NgayMau.cachHomNay(0), null);
        assertEquals(Collections.singletonList(thang(0)), manager.getCacKy());
        assertHopDong(0, idHomNay);
        manager.insertChiSo(create(idHomNay, 0, 1300, 315));
    }

    // ----- Ngày chốt (FR105.1) -----

    @Test
    public void kyMacDinh_chuaCoCauHinhLaThangTruoc_hopDongMoiThiThangNay() {
        assertEquals(thang(1), manager.getKyMacDinh());
        setNgayChot(1);
        assertEquals(thang(1), manager.getKyMacDinh());
        hopDongDao.clear();
        addHopDong("B05", thang(0), null);
        assertEquals(thang(0), manager.getKyMacDinh());
    }

    @Test
    public void nhacChot_chiKhiCoCauHinhVaConPhongChuaChot() {
        assertNull("Admin chưa đặt ngày chốt", manager.getNhacChot());
        setNgayChot(1);
        addHopDong("B02", thang(1), null);
        NhacChot nhac = manager.getNhacChot();
        assertEquals(thang(1), nhac.getKy());
        assertEquals(1, nhac.getNgayChot());
        assertEquals(2, nhac.getSoPhongChuaChot());

        chot(3, 1300, 315);
        chot(2, 1342, 318);
        chot(1, 1400, 320);
        assertEquals(1, manager.getNhacChot().getSoPhongChuaChot());
        manager.insertChiSo(create(findIdHopDong("B02"), 1, 1300, 315));
        assertNull("Đã chốt hết", manager.getNhacChot());
    }

    // ----- Hàm phụ -----

    /** Tháng cách đây soThang tháng, 0 là tháng này, số âm là tháng sau. */
    private static String thang(int soThang) {
        String t = DateUtils.getMonth(DateUtils.today());
        for (int i = 0; i < soThang; i++) {
            t = DateUtils.getPreviousMonth(t);
        }
        return soThang < 0 ? DateUtils.getNextMonth(t) : t;
    }

    /** Bắt đầu từ ngày 1, để hợp đồng bắt đầu tháng này luôn đã tới ngày bắt đầu. */
    private long addHopDong(String maPhong, String thangBatDau, String thangTraPhong) {
        return addHopDongTuNgay(maPhong, thangBatDau + "-01", thangTraPhong);
    }

    private long addHopDongTuNgay(String maPhong, String ngayBatDau, String thangTraPhong) {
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
        h.setChiSoDienBanDau(DIEN_BAN_DAU);
        h.setChiSoNuocBanDau(NUOC_BAN_DAU);
        if (thangTraPhong != null) {
            h.setNgayTraPhong(thangTraPhong + "-20");
            h.setLyDoKetThuc(HopDong.LY_DO_KHACH_TRA_PHONG);
        }
        return hopDongDao.addRow(h);
    }

    private Phong findPhong(String maPhong) {
        for (Phong p : phongDao.getAll()) {
            if (p.getMaPhong().equals(maPhong)) {
                return p;
            }
        }
        throw new AssertionError("Không có phòng " + maPhong);
    }

    private long findIdHopDong(String maPhong) {
        return hopDongDao.getByPhong(findPhong(maPhong).getId()).get(0).getId();
    }

    private void setNgayChot(int ngay) {
        cauHinhDao.cauHinh = new CauHinh();
        cauHinhDao.cauHinh.setNgayChotMacDinh(ngay);
    }

    private static ChiSoDienNuoc create(long idHopDong, int soThangTruoc, int dien, int nuoc) {
        ChiSoDienNuoc c = new ChiSoDienNuoc();
        c.setIdHopDong(idHopDong);
        c.setKy(thang(soThangTruoc));
        c.setChiSoDienMoi(dien);
        c.setChiSoNuocMoi(nuoc);
        return c;
    }

    private void chot(int soThangTruoc, int dien, int nuoc) {
        manager.insertChiSo(create(idB01, soThangTruoc, dien, nuoc));
    }

    private ChiSoDienNuoc find(long idHopDong, int soThangTruoc) {
        for (ChiSoDienNuoc c : manager.getChiSoTheoKy(thang(soThangTruoc))) {
            if (c.getIdHopDong() == idHopDong) {
                return c;
            }
        }
        throw new AssertionError("Không thấy hợp đồng trong kỳ");
    }

    private void assertHopDong(int soThangTruoc, Long... cacId) {
        List<ChiSoDienNuoc> ds = manager.getChiSoTheoKy(thang(soThangTruoc));
        Long[] thucTe = new Long[ds.size()];
        for (int i = 0; i < thucTe.length; i++) {
            thucTe[i] = ds.get(i).getIdHopDong();
        }
        assertArrayEquals(cacId, thucTe);
    }

    private static void assertCu(int dien, int nuoc, ChiSoDienNuoc c) {
        assertEquals(dien, c.getChiSoDienCu());
        assertEquals(nuoc, c.getChiSoNuocCu());
    }

    private static void assertLoi(String truong, int idThongBao, ThrowingRunnable viec, Object... thamSo) {
        InputException e = assertThrows(InputException.class, viec);
        assertEquals(truong, e.getTruong());
        assertEquals(idThongBao, e.getIdThongBao());
        assertArrayEquals(thamSo, e.getThamSo());
    }

    private static void assertLoiTrangThai(int idThongBao, ThrowingRunnable viec) {
        assertEquals(idThongBao, assertThrows(StateException.class, viec).getIdThongBao());
    }

    private void loginAs(String vaiTro) {
        TaiKhoan tk = new TaiKhoan();
        tk.setTenDangNhap("mau1");
        tk.setVaiTro(vaiTro);
        session.setCurrent(tk);
    }
}
