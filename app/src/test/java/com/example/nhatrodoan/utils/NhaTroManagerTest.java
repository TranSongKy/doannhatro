package com.example.nhatrodoan.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.database.FakeDayTroDao;
import com.example.nhatrodoan.database.FakeNguoiThueDao;
import com.example.nhatrodoan.database.FakeNhaTroDb;
import com.example.nhatrodoan.database.FakePhongDao;
import com.example.nhatrodoan.models.DayTro;
import com.example.nhatrodoan.models.Phong;
import com.example.nhatrodoan.models.TaiKhoan;

import org.junit.Before;
import org.junit.Test;
import org.junit.function.ThrowingRunnable;

import java.util.Arrays;
import java.util.List;

/** Dữ liệu dưới đây là DỮ LIỆU MẪU, chỉ dùng trong test. */
public class NhaTroManagerTest {

    private FakeDayTroDao dayTroDao;
    private FakePhongDao phongDao;
    private SessionManager session;
    private NhaTroManager manager;

    @Before
    public void setUp() {
        FakeNhaTroDb db = new FakeNhaTroDb();
        dayTroDao = new FakeDayTroDao(db);
        phongDao = new FakePhongDao(db, dayTroDao);
        session = new SessionManager();
        manager = new NhaTroManager(db, dayTroDao, phongDao,
                new FakeNguoiThueDao(db, phongDao), session);
        loginAs(TaiKhoan.VAI_TRO_CHU_TRO);
    }

    // ----- Quyền -----

    @Test
    public void chuaDangNhap_hoacKhongPhaiChuTro_hamNaoCungTuChoi() {
        long idDay = addDay("Dãy A");
        long idPhong = addPhong(idDay, "A01");

        session.clear();
        assertMoiHamBiTuChoi(idDay, idPhong);
        loginAs(TaiKhoan.VAI_TRO_ADMIN);
        assertMoiHamBiTuChoi(idDay, idPhong);
        loginAs(TaiKhoan.VAI_TRO_NGUOI_THUE);
        assertMoiHamBiTuChoi(idDay, idPhong);

        assertEquals("Dữ liệu còn nguyên", 1, dayTroDao.getAll().size());
        assertFalse(phongDao.getById(idPhong).isBaoTri());
    }

    private void assertMoiHamBiTuChoi(long idDay, long idPhong) {
        List<ThrowingRunnable> cacHam = Arrays.asList(
                () -> manager.getAllDayTro(),
                () -> manager.searchDayTro("", null),
                () -> manager.saveDayTro(day(0, "Dãy B")),
                () -> manager.deleteDayTro(idDay),
                () -> manager.searchPhong("", null),
                () -> manager.getPhong(idPhong),
                () -> manager.savePhong(phong(0, idDay, "A02", 1_800_000)),
                () -> manager.deletePhong(idPhong),
                () -> manager.updateBaoTri(idPhong, true));
        for (ThrowingRunnable ham : cacHam) {
            assertThrows(SecurityException.class, ham);
        }
    }

    // ----- Dãy -----

    @Test
    public void saveDayTro_catKhoangTrang_thieuHoacTrungThiBaoLoi() {
        long id = addDay("  Dãy A ");
        assertEquals("Dãy A", dayTroDao.getAll().get(0).getTenDay());

        assertInput(NhaTroManager.TRUONG_TEN_DAY, R.string.loi_thieu_ten_day,
                () -> manager.saveDayTro(day(0, "  ")));
        assertInput(NhaTroManager.TRUONG_TEN_DAY, R.string.loi_trung_ten_day,
                () -> manager.saveDayTro(day(0, " dãy a ")));

        manager.saveDayTro(day(id, "Dãy A"));
        manager.saveDayTro(day(id, "Dãy Hoa Mai"));
        assertEquals("Dãy Hoa Mai", dayTroDao.getAll().get(0).getTenDay());

        long idB = addDay("Dãy B");
        assertInput(NhaTroManager.TRUONG_TEN_DAY, R.string.loi_trung_ten_day,
                () -> manager.saveDayTro(day(idB, "Dãy Hoa Mai")));
        assertState(R.string.loi_khong_tim_thay_day, () -> manager.saveDayTro(day(99, "Dãy C")));
    }

    @Test
    public void deleteDayTro_conPhongThiTuChoi_hetPhongThiXoa() {
        long idDay = addDay("Dãy A");
        long idPhong = addPhong(idDay, "A01");
        assertState(R.string.loi_xoa_day_con_phong, () -> manager.deleteDayTro(idDay));

        manager.deletePhong(idPhong);
        manager.deleteDayTro(idDay);
        assertTrue(dayTroDao.getAll().isEmpty());
    }

    // ----- Phòng -----

    @Test
    public void savePhong_saiOnao_baoDungODo() {
        long idDay = addDay("Dãy A");
        assertInput(NhaTroManager.TRUONG_DAY, R.string.loi_thieu_day,
                () -> manager.savePhong(phong(0, 0, "A01", 1_800_000)));
        assertInput(NhaTroManager.TRUONG_MA_PHONG, R.string.loi_thieu_ma_phong,
                () -> manager.savePhong(phong(0, idDay, " ", 1_800_000)));
        assertInput(NhaTroManager.TRUONG_GIA, R.string.loi_gia_phong,
                () -> manager.savePhong(phong(0, idDay, "A01", 0)));
        assertInput(NhaTroManager.TRUONG_GIA, R.string.loi_gia_phong,
                () -> manager.savePhong(phong(0, idDay, "A01", -1)));
        assertInput(NhaTroManager.TRUONG_GIA, R.string.loi_gia_phong_qua_lon,
                () -> manager.savePhong(phong(0, idDay, "A01", NhaTroManager.GIA_TOI_DA + 1)));
        assertState(R.string.loi_khong_tim_thay_day,
                () -> manager.savePhong(phong(0, 99, "A01", 1_800_000)));
        assertTrue(phongDao.getAll().isEmpty());

        manager.savePhong(phong(0, idDay, "A01", NhaTroManager.GIA_TOI_DA));
        assertEquals(1, phongDao.getAll().size());
    }

    @Test
    public void savePhong_trungMa_keCaKhacDay_suaThiKhongTuTrungVoiMinh() {
        long idA = addDay("Dãy A");
        long idB = addDay("Dãy B");
        long idPhong = addPhong(idA, " A01 ");
        assertEquals("A01", phongDao.getById(idPhong).getMaPhong());

        assertInput(NhaTroManager.TRUONG_MA_PHONG, R.string.loi_trung_ma_phong,
                () -> manager.savePhong(phong(0, idB, "a01", 1_800_000)));

        manager.savePhong(phong(idPhong, idB, "A01", 2_000_000));
        Phong daSua = phongDao.getById(idPhong);
        assertEquals(idB, daSua.getIdDayTro());
        assertEquals(2_000_000, daSua.getGiaNiemYet());
        assertState(R.string.loi_khong_tim_thay_phong,
                () -> manager.savePhong(phong(99, idA, "A09", 1_800_000)));
    }

    @Test
    public void savePhong_khongLachDuocBaoTri() {
        long idDay = addDay("Dãy A");
        long idPhong = addPhong(idDay, "A01");
        manager.updateBaoTri(idPhong, true);
        // Đối tượng gửi lên ghi baoTri = false, nhưng savePhong không đụng cột này.
        manager.savePhong(phong(idPhong, idDay, "A01", 1_900_000));
        assertTrue(phongDao.getById(idPhong).isBaoTri());
    }

    @Test
    public void s5_deletePhong_tungCoHopDongNguoiThueSuCo_baoDungLyDo() {
        long idDay = addDay("Dãy A");
        long dangThue = addPhong(idDay, "A01");
        long tungThue = addPhong(idDay, "A02");
        long coNguoi = addPhong(idDay, "A03");
        long coSuCo = addPhong(idDay, "A04");
        long sach = addPhong(idDay, "A05");
        phongDao.coHopDongConHieuLuc.add(dangThue);
        phongDao.coHopDongDaKetThuc.add(tungThue);
        phongDao.coNguoiThue.add(coNguoi);
        phongDao.coSuCo.add(coSuCo);

        assertState(R.string.loi_xoa_phong_co_hop_dong, () -> manager.deletePhong(dangThue));
        assertState(R.string.loi_xoa_phong_co_hop_dong, () -> manager.deletePhong(tungThue));
        assertState(R.string.loi_xoa_phong_co_nguoi_thue, () -> manager.deletePhong(coNguoi));
        assertState(R.string.loi_xoa_phong_co_su_co, () -> manager.deletePhong(coSuCo));
        manager.deletePhong(sach);
        assertEquals(4, phongDao.getAll().size());
    }

    @Test
    public void updateBaoTri_dangThueThiTuChoiCaBatVaTat() {
        long idPhong = addPhong(addDay("Dãy A"), "A01");
        manager.updateBaoTri(idPhong, true);
        assertEquals(Phong.TRANG_THAI_BAO_TRI, manager.getPhong(idPhong).getTrangThai());
        manager.updateBaoTri(idPhong, false);
        assertEquals(Phong.TRANG_THAI_TRONG, manager.getPhong(idPhong).getTrangThai());

        phongDao.coHopDongDaKetThuc.add(idPhong);
        manager.updateBaoTri(idPhong, true);

        phongDao.coHopDongConHieuLuc.add(idPhong);
        assertState(R.string.loi_bao_tri_dang_thue, () -> manager.updateBaoTri(idPhong, false));
        assertState(R.string.loi_bao_tri_dang_thue, () -> manager.updateBaoTri(idPhong, true));
        assertState(R.string.loi_khong_tim_thay_phong, () -> manager.updateBaoTri(99, true));
    }

    // ----- Tìm kiếm -----

    @Test
    public void searchPhong_khopTenDayHoacMaPhong_khongPhanBietHoaThuong() {
        addPhong(addDay("Dãy A"), "A01");
        addPhong(addDay("Dãy B"), "B01");

        assertMa(manager.searchPhong("DÃY A", null), "A01");
        assertMa(manager.searchPhong(" b01 ", null), "B01");
        assertMa(manager.searchPhong("01", null), "A01", "B01");
        assertMa(manager.searchPhong("", null), "A01", "B01");
        // Chữ "ã" gõ dạng hai ký tự: a + dấu ngã rời.
        assertMa(manager.searchPhong("da\u0303y a", null), "A01");
    }

    @Test
    public void searchPhong_phanTramVaGachDuoi_laChuThuong() {
        long idDay = addDay("Dãy A");
        addPhong(idDay, "A01");
        addPhong(idDay, "A_2");
        assertMa(manager.searchPhong("%", null));
        assertMa(manager.searchPhong("_", null), "A_2");
    }

    @Test
    public void s8_timTheoMa_vaLocTrangThai() {
        long idDay = addDay("Dãy A");
        long a01 = addPhong(idDay, "A01");
        addPhong(idDay, "A05");
        long a08 = addPhong(idDay, "A08");
        phongDao.coHopDongConHieuLuc.add(a01);
        manager.updateBaoTri(a08, true);

        assertMa(manager.searchPhong("A05", null), "A05");
        assertMa(manager.searchPhong("", Phong.TRANG_THAI_TRONG), "A05");
        assertMa(manager.searchPhong("", Phong.TRANG_THAI_BAO_TRI), "A08");
        assertMa(manager.searchPhong("", Phong.TRANG_THAI_DANG_THUE), "A01");
        assertMa(manager.searchPhong("A05", Phong.TRANG_THAI_BAO_TRI));
    }

    @Test
    public void searchDayTro_dayChuaCoPhong_chiHienKhiKhongLocTrangThai() {
        addPhong(addDay("Dãy A"), "A01");
        addDay("Dãy C");

        assertTenDay(manager.searchDayTro("", null), "Dãy A", "Dãy C");
        assertTenDay(manager.searchDayTro("dãy c", null), "Dãy C");
        assertTenDay(manager.searchDayTro("A01", null), "Dãy A");
        assertTenDay(manager.searchDayTro("", Phong.TRANG_THAI_TRONG), "Dãy A");
        assertMa(manager.searchDayTro("", null).get(0).getDsPhong(), "A01");
    }

    // ----- Hàm phụ -----

    private void loginAs(String vaiTro) {
        TaiKhoan tk = new TaiKhoan();
        tk.setVaiTro(vaiTro);
        session.setCurrent(tk);
    }

    private long addDay(String ten) {
        manager.saveDayTro(day(0, ten));
        List<DayTro> ds = dayTroDao.getAll();
        return ds.get(ds.size() - 1).getId();
    }

    private long addPhong(long idDay, String ma) {
        manager.savePhong(phong(0, idDay, ma, 1_800_000));
        List<Phong> ds = phongDao.getAll();
        return ds.get(ds.size() - 1).getId();
    }

    private static DayTro day(long id, String ten) {
        DayTro d = new DayTro();
        d.setId(id);
        d.setTenDay(ten);
        return d;
    }

    private static Phong phong(long id, long idDay, String ma, long gia) {
        Phong p = new Phong();
        p.setId(id);
        p.setIdDayTro(idDay);
        p.setMaPhong(ma);
        p.setGiaNiemYet(gia);
        return p;
    }

    private static void assertMa(List<Phong> ds, String... maMongDoi) {
        String[] ma = new String[ds.size()];
        for (int i = 0; i < ma.length; i++) {
            ma[i] = ds.get(i).getMaPhong();
        }
        assertEquals(Arrays.asList(maMongDoi), Arrays.asList(ma));
    }

    private static void assertTenDay(List<DayTro> ds, String... tenMongDoi) {
        assertEquals(Arrays.asList(tenMongDoi).toString(),
                ds.toString());
    }

    private static void assertInput(String truong, int idThongBao, ThrowingRunnable viec) {
        InputException e = assertThrows(InputException.class, viec);
        assertEquals(truong, e.getTruong());
        assertEquals(idThongBao, e.getIdThongBao());
    }

    private static void assertState(int idThongBao, ThrowingRunnable viec) {
        StateException e = assertThrows(StateException.class, viec);
        assertEquals(idThongBao, e.getIdThongBao());
    }
}
