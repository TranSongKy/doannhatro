package com.example.nhatrodoan.utils;

import static com.example.nhatrodoan.models.TaiKhoan.VAI_TRO_ADMIN;
import static com.example.nhatrodoan.models.TaiKhoan.VAI_TRO_CHU_TRO;
import static com.example.nhatrodoan.models.TaiKhoan.VAI_TRO_NGUOI_THUE;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.database.FakeDatabaseHelper;
import com.example.nhatrodoan.database.FakeNguoiThueDao;
import com.example.nhatrodoan.database.FakeNhatKyHoatDongDao;
import com.example.nhatrodoan.database.FakeTaiKhoanDao;
import com.example.nhatrodoan.models.NhatKyHoatDong;
import com.example.nhatrodoan.models.TaiKhoan;

import org.junit.Before;
import org.junit.Test;
import org.junit.function.ThrowingRunnable;

/** Mọi tên và mật khẩu dưới đây là DỮ LIỆU MẪU, chỉ dùng trong test. */
public class TaiKhoanManagerTest {

    private static final String MAT_KHAU = "mau-123456";
    private static final String MAT_KHAU_MOI = "mau-654321";

    private FakeTaiKhoanDao dao;
    private FakeNguoiThueDao nguoiThueDao;
    private FakeNhatKyHoatDongDao nhatKyDao;
    private SessionManager session;
    private TaiKhoanManager manager;

    @Before
    public void setUp() {
        dao = new FakeTaiKhoanDao();
        nguoiThueDao = new FakeNguoiThueDao(5L, 6L);
        nhatKyDao = new FakeNhatKyHoatDongDao();
        session = new SessionManager();
        manager = new TaiKhoanManager(new FakeDatabaseHelper(dao, nhatKyDao), dao,
                nguoiThueDao, new NhatKyLogger(nhatKyDao, session), session);
    }

    // ----- S6: tạo Admin lần đầu -----

    @Test
    public void s6_lanDauTaoAdmin_lanSauKhongTaoDuocNua() {
        assertTrue(manager.isFirstRun());
        manager.createFirstAdmin(" admin1 ", MAT_KHAU);

        assertFalse(manager.isFirstRun());
        assertFalse("Tạo xong vẫn phải đăng nhập", session.isLoggedIn());
        TaiKhoan admin = dao.getByTenDangNhap("admin1");
        assertEquals(VAI_TRO_ADMIN, admin.getVaiTro());
        assertLastLog("admin1", VAI_TRO_ADMIN, "Tạo tài khoản", "admin1");

        assertState(R.string.loi_da_co_tai_khoan, () -> manager.createFirstAdmin("admin2", MAT_KHAU));
        assertEquals(1, dao.getAll().size());
    }

    @Test
    public void s6_thieuTenHoacMatKhauNgan_khongTao() {
        assertInput(R.string.loi_thieu_ten_dang_nhap, () -> manager.createFirstAdmin(" ", MAT_KHAU));
        assertInput(R.string.loi_mat_khau_ngan, () -> manager.createFirstAdmin("admin1", "12345"));
        assertTrue(manager.isFirstRun());
    }

    @Test
    public void s6_ghiNhatKyLoi_huyLuonTaiKhoan() {
        nhatKyDao.biLoi = true;
        assertThrows(IllegalStateException.class, () -> manager.createFirstAdmin("admin1", MAT_KHAU));
        assertTrue(manager.isFirstRun());
    }

    // ----- Đăng nhập -----

    @Test
    public void login_dung_moPhienVaGhiNhatKy() {
        addAccount("chutro1", VAI_TRO_CHU_TRO, null);
        TaiKhoan tk = manager.login("chutro1", MAT_KHAU);
        assertEquals(VAI_TRO_CHU_TRO, tk.getVaiTro());
        assertTrue(session.isLoggedIn());
        assertLastLog("chutro1", VAI_TRO_CHU_TRO, "Đăng nhập", "chutro1");
    }

    @Test
    public void login_saiTenVaSaiMatKhau_baoCungMotCau() {
        addAccount("chutro1", VAI_TRO_CHU_TRO, null);
        assertInput(R.string.loi_sai_dang_nhap, () -> manager.login("chutro1", "sai-mat-khau"));
        assertInput(R.string.loi_sai_dang_nhap, () -> manager.login("khongco", MAT_KHAU));
        assertFalse(session.isLoggedIn());
        assertTrue(nhatKyDao.getAll().isEmpty());
    }

    /** Một phần P1. Khóa đặt thẳng trong DAO giả vì chức năng khóa có ở MD13. */
    @Test
    public void login_taiKhoanKhoa_chiBaoKhoaKhiDungMatKhau() {
        long id = addAccount("chutro1", VAI_TRO_CHU_TRO, null);
        dao.updateTrangThai(id, TaiKhoan.TRANG_THAI_KHOA);
        assertState(R.string.loi_tai_khoan_bi_khoa, () -> manager.login("chutro1", MAT_KHAU));
        assertInput(R.string.loi_sai_dang_nhap, () -> manager.login("chutro1", "sai-mat-khau"));
        assertFalse(session.isLoggedIn());

        dao.updateTrangThai(id, TaiKhoan.TRANG_THAI_HOAT_DONG);
        manager.login("chutro1", MAT_KHAU);
        assertTrue(session.isLoggedIn());
    }

    @Test
    public void login_ghiNhatKyLoi_khongMoPhien() {
        addAccount("chutro1", VAI_TRO_CHU_TRO, null);
        nhatKyDao.biLoi = true;
        assertThrows(IllegalStateException.class, () -> manager.login("chutro1", MAT_KHAU));
        assertFalse(session.isLoggedIn());
    }

    @Test
    public void logout_xoaPhien() {
        loginAsAdmin();
        manager.logout();
        assertNull(session.getCurrent());
    }

    // ----- P5: Admin cuối cùng -----

    @Test
    public void p5_adminCuoiCung_khongDoiDuocVaiTroMinh() {
        long id = loginAsAdmin();
        assertState(R.string.loi_admin_cuoi_cung, () -> manager.updateVaiTro(id, VAI_TRO_CHU_TRO, null));
        assertEquals(VAI_TRO_ADMIN, dao.getById(id).getVaiTro());
        assertTrue(session.isLoggedIn());
    }

    @Test
    public void p5_adminThuHaiDangKhoa_khongDuocTinh() {
        long id = loginAsAdmin();
        long id2 = addAccount("admin2", VAI_TRO_ADMIN, null);
        dao.updateTrangThai(id2, TaiKhoan.TRANG_THAI_KHOA);
        assertState(R.string.loi_admin_cuoi_cung, () -> manager.updateVaiTro(id, VAI_TRO_CHU_TRO, null));
    }

    @Test
    public void p5_conAdminKhac_doiDuocVaBiDangXuat() {
        long id = loginAsAdmin();
        addAccount("admin2", VAI_TRO_ADMIN, null);
        manager.updateVaiTro(id, VAI_TRO_CHU_TRO, null);
        assertEquals(VAI_TRO_CHU_TRO, dao.getById(id).getVaiTro());
        assertFalse(session.isLoggedIn());
        assertLastLog("admin1", VAI_TRO_ADMIN, "Đổi vai trò", "admin1");
    }

    @Test
    public void updateVaiTro_nguoiKhac_khongBiDangXuat() {
        loginAsAdmin();
        long id = addAccount("chutro1", VAI_TRO_CHU_TRO, null);
        manager.updateVaiTro(id, VAI_TRO_ADMIN, null);
        assertEquals(VAI_TRO_ADMIN, dao.getById(id).getVaiTro());
        assertTrue(session.isLoggedIn());
    }

    @Test
    public void updateVaiTro_ghiNhatKyLoi_giuVaiTroVaPhien() {
        long id = loginAsAdmin();
        addAccount("admin2", VAI_TRO_ADMIN, null);
        nhatKyDao.biLoi = true;
        assertThrows(IllegalStateException.class, () -> manager.updateVaiTro(id, VAI_TRO_CHU_TRO, null));
        assertEquals(VAI_TRO_ADMIN, dao.getById(id).getVaiTro());
        assertTrue(session.isLoggedIn());
    }

    // ----- P6: phân quyền -----

    @Test
    public void p6_baVaiTroDangNhapDungVaiTroMinh() {
        addAccount("admin1", VAI_TRO_ADMIN, null);
        addAccount("chutro1", VAI_TRO_CHU_TRO, null);
        addAccount("thue1", VAI_TRO_NGUOI_THUE, 1L);
        assertEquals(VAI_TRO_ADMIN, manager.login("admin1", MAT_KHAU).getVaiTro());
        assertEquals(VAI_TRO_CHU_TRO, manager.login("chutro1", MAT_KHAU).getVaiTro());
        assertEquals(VAI_TRO_NGUOI_THUE, manager.login("thue1", MAT_KHAU).getVaiTro());
    }

    @Test
    public void p6_khongPhaiAdmin_goiThangHamTaiKhoanBiTuChoi() {
        long idAdmin = addAccount("admin1", VAI_TRO_ADMIN, null);
        addAccount("chutro1", VAI_TRO_CHU_TRO, null);
        addAccount("thue1", VAI_TRO_NGUOI_THUE, 1L);

        assertAccountFunctionsDenied(idAdmin);
        for (String ten : new String[]{"chutro1", "thue1"}) {
            manager.login(ten, MAT_KHAU);
            assertAccountFunctionsDenied(idAdmin);
        }
        assertEquals(3, dao.getAll().size());
        assertEquals(VAI_TRO_ADMIN, dao.getById(idAdmin).getVaiTro());
    }

    // ----- P9: đổi mật khẩu, mật khẩu tạm -----

    @Test
    public void p9_matKhauTam_chiMoDuocDoiMatKhau() {
        long id = loginAsAdmin();
        TaiKhoan luu = dao.getById(id);
        dao.updateMatKhau(id, luu.getMatKhauBam(), luu.getSalt(), true);

        assertTrue(manager.login("admin1", MAT_KHAU).isPhaiDoiMatKhau());
        assertThrows(SecurityException.class, manager::getAll);
        assertInput(R.string.loi_mat_khau_moi_trung_cu, () -> manager.changePassword(MAT_KHAU, MAT_KHAU));

        manager.changePassword(MAT_KHAU, MAT_KHAU_MOI);
        assertEquals(1, manager.getAll().size());
        assertFalse(dao.getById(id).isPhaiDoiMatKhau());
    }

    @Test
    public void p9_doiXong_matKhauCuKhongVaoDuoc() {
        loginAsAdmin();
        manager.changePassword(MAT_KHAU, MAT_KHAU_MOI);
        assertLastLog("admin1", VAI_TRO_ADMIN, "Đổi mật khẩu", "admin1");
        manager.logout();
        assertInput(R.string.loi_sai_dang_nhap, () -> manager.login("admin1", MAT_KHAU));
        manager.login("admin1", MAT_KHAU_MOI);
        assertTrue(session.isLoggedIn());
    }

    @Test
    public void p9_saiMatKhauHienTai_khongDoi() {
        long id = loginAsAdmin();
        String bamCu = dao.getById(id).getMatKhauBam();
        assertInput(R.string.loi_sai_mat_khau_hien_tai,
                () -> manager.changePassword("sai-mat-khau", MAT_KHAU_MOI));
        assertInput(R.string.loi_mat_khau_ngan, () -> manager.changePassword(MAT_KHAU, "12345"));
        assertEquals(bamCu, dao.getById(id).getMatKhauBam());
    }

    @Test
    public void changePassword_chuaDangNhap_tuChoi() {
        assertThrows(SecurityException.class, () -> manager.changePassword(MAT_KHAU, MAT_KHAU_MOI));
    }

    @Test
    public void changePassword_ghiNhatKyLoi_csdlVaPhienGiuNguyen() {
        long id = loginAsAdmin();
        String bamCu = dao.getById(id).getMatKhauBam();
        nhatKyDao.biLoi = true;
        assertThrows(IllegalStateException.class, () -> manager.changePassword(MAT_KHAU, MAT_KHAU_MOI));
        assertEquals(bamCu, dao.getById(id).getMatKhauBam());
        assertEquals(bamCu, session.getCurrent().getMatKhauBam());
    }

    // ----- P10 và tạo tài khoản -----

    @Test
    public void p10_motNguoiThueChiCoMotTaiKhoan() {
        loginAsAdmin();
        manager.insert(create("thue1", VAI_TRO_NGUOI_THUE, 5L), MAT_KHAU);
        assertState(R.string.loi_nguoi_thue_da_co_tai_khoan,
                () -> manager.insert(create("thue2", VAI_TRO_NGUOI_THUE, 5L), MAT_KHAU));
        assertNull(dao.getByTenDangNhap("thue2"));
    }

    @Test
    public void p10_taiKhoanDaGanNguoiThue_khongDoiDuocVaiTro() {
        loginAsAdmin();
        long id = addAccount("thue1", VAI_TRO_NGUOI_THUE, 5L);
        assertState(R.string.loi_da_gan_nguoi_thue, () -> manager.updateVaiTro(id, VAI_TRO_CHU_TRO, null));
        assertEquals(VAI_TRO_NGUOI_THUE, dao.getById(id).getVaiTro());
    }

    /** FR102.1 ở cả hai đường: tạo mới và đổi vai trò. */
    @Test
    public void fr102_1_ganDungMotNguoiThue_phaiCoThat() {
        loginAsAdmin();
        manager.insert(create("thue1", VAI_TRO_NGUOI_THUE, 5L), MAT_KHAU);
        assertEquals(Long.valueOf(5), dao.getByTenDangNhap("thue1").getIdNguoiThue());
        assertLastLog("admin1", VAI_TRO_ADMIN, "Tạo tài khoản", "thue1");

        long id = addAccount("chutro1", VAI_TRO_CHU_TRO, null);
        assertState(R.string.loi_nguoi_thue_da_co_tai_khoan,
                () -> manager.updateVaiTro(id, VAI_TRO_NGUOI_THUE, 5L));
        assertState(R.string.loi_khong_tim_thay_nguoi_thue,
                () -> manager.updateVaiTro(id, VAI_TRO_NGUOI_THUE, 99L));
        assertState(R.string.loi_khong_tim_thay_nguoi_thue,
                () -> manager.insert(create("thue2", VAI_TRO_NGUOI_THUE, 99L), MAT_KHAU));
        assertEquals(VAI_TRO_CHU_TRO, dao.getById(id).getVaiTro());

        manager.updateVaiTro(id, VAI_TRO_NGUOI_THUE, 6L);
        assertEquals(Long.valueOf(6), dao.getById(id).getIdNguoiThue());
        assertEquals(VAI_TRO_NGUOI_THUE, dao.getById(id).getVaiTro());
    }

    @Test
    public void getNguoiThueChuaCoTaiKhoan_chiAdmin() {
        assertThrows(SecurityException.class, manager::getNguoiThueChuaCoTaiKhoan);
        loginAsAdmin();
        nguoiThueDao.coTaiKhoan.add(5L);
        assertEquals(1, manager.getNguoiThueChuaCoTaiKhoan().size());
        assertEquals(6L, manager.getNguoiThueChuaCoTaiKhoan().get(0).getId());
        for (String vaiTro : new String[]{VAI_TRO_CHU_TRO, VAI_TRO_NGUOI_THUE}) {
            TaiKhoan tk = create("mau1", vaiTro, null);
            session.setCurrent(tk);
            assertThrows(SecurityException.class, manager::getNguoiThueChuaCoTaiKhoan);
        }
    }

    @Test
    public void vaiTroNguoiThue_batBuocGanNguoiThue_vaiTroKhacThiKhong() {
        loginAsAdmin();
        long id = addAccount("chutro1", VAI_TRO_CHU_TRO, null);
        assertInput(R.string.loi_thieu_nguoi_thue,
                () -> manager.insert(create("thue1", VAI_TRO_NGUOI_THUE, null), MAT_KHAU));
        assertInput(R.string.loi_thieu_nguoi_thue,
                () -> manager.updateVaiTro(id, VAI_TRO_NGUOI_THUE, null));
        assertInput(R.string.loi_vai_tro_khong_gan_nguoi_thue,
                () -> manager.insert(create("chutro2", VAI_TRO_CHU_TRO, 5L), MAT_KHAU));
        assertInput(R.string.loi_thieu_vai_tro,
                () -> manager.insert(create("la1", null, null), MAT_KHAU));
    }

    @Test
    public void insert_tenTrung_tuChoi() {
        loginAsAdmin();
        manager.insert(create("chutro1", VAI_TRO_CHU_TRO, null), MAT_KHAU);
        assertInput(R.string.loi_trung_ten_dang_nhap,
                () -> manager.insert(create(" chutro1 ", VAI_TRO_ADMIN, null), MAT_KHAU));
        assertEquals(2, dao.getAll().size());
    }

    /** NFR06: mật khẩu không nằm ở dạng đọc được trong bảng tài khoản và nhật ký. */
    @Test
    public void nfr06_khongLuuMatKhauDocDuoc() {
        loginAsAdmin();
        manager.insert(create("chutro1", VAI_TRO_CHU_TRO, null), MAT_KHAU);
        manager.changePassword(MAT_KHAU, MAT_KHAU_MOI);
        for (TaiKhoan tk : dao.getAll()) {
            assertNoPassword(tk.getMatKhauBam() + tk.getSalt());
        }
        for (NhatKyHoatDong nk : nhatKyDao.getAll()) {
            assertNoPassword(nk.getHanhDong() + nk.getDoiTuong() + nk.getTenDangNhap());
            assertTrue(nk.getThoiDiem().matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
        }
    }

    // ----- Hàm phụ -----

    private long loginAsAdmin() {
        long id = addAccount("admin1", VAI_TRO_ADMIN, null);
        manager.login("admin1", MAT_KHAU);
        return id;
    }

    private long addAccount(String ten, String vaiTro, Long idNguoiThue) {
        TaiKhoan tk = create(ten, vaiTro, idNguoiThue);
        tk.setTrangThai(TaiKhoan.TRANG_THAI_HOAT_DONG);
        tk.setSalt(PasswordHasher.createSalt());
        tk.setMatKhauBam(PasswordHasher.hash(MAT_KHAU, tk.getSalt()));
        return dao.insert(tk);
    }

    private static TaiKhoan create(String ten, String vaiTro, Long idNguoiThue) {
        TaiKhoan tk = new TaiKhoan();
        tk.setTenDangNhap(ten);
        tk.setVaiTro(vaiTro);
        tk.setIdNguoiThue(idNguoiThue);
        return tk;
    }

    private void assertAccountFunctionsDenied(long id) {
        assertThrows(SecurityException.class, manager::getAll);
        assertThrows(SecurityException.class,
                () -> manager.insert(create("moi", VAI_TRO_ADMIN, null), MAT_KHAU));
        assertThrows(SecurityException.class, () -> manager.updateVaiTro(id, VAI_TRO_CHU_TRO, null));
    }

    private static void assertInput(int idThongBao, ThrowingRunnable viec) {
        assertEquals(idThongBao, assertThrows(InputException.class, viec).getIdThongBao());
    }

    private static void assertState(int idThongBao, ThrowingRunnable viec) {
        assertEquals(idThongBao, assertThrows(StateException.class, viec).getIdThongBao());
    }

    private void assertLastLog(String ten, String vaiTro, String hanhDong, String doiTuong) {
        NhatKyHoatDong nk = nhatKyDao.getAll().get(nhatKyDao.getAll().size() - 1);
        assertEquals(ten, nk.getTenDangNhap());
        assertEquals(vaiTro, nk.getVaiTro());
        assertEquals(hanhDong, nk.getHanhDong());
        assertEquals(doiTuong, nk.getDoiTuong());
    }

    private static void assertNoPassword(String noiDung) {
        assertFalse(noiDung.contains(MAT_KHAU));
        assertFalse(noiDung.contains(MAT_KHAU_MOI));
    }
}
