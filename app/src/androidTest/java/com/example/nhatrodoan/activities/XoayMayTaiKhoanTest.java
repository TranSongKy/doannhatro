package com.example.nhatrodoan.activities;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.example.nhatrodoan.activities.ManHinhHelper.closeAllScreens;
import static com.example.nhatrodoan.activities.ManHinhHelper.getResumed;
import static com.example.nhatrodoan.activities.ManHinhHelper.holdBackground;
import static com.example.nhatrodoan.activities.ManHinhHelper.inDialog;
import static com.example.nhatrodoan.activities.ManHinhHelper.resetRotation;
import static com.example.nhatrodoan.activities.ManHinhHelper.rotateBackToPortrait;
import static com.example.nhatrodoan.activities.ManHinhHelper.rotateToLandscape;
import static com.example.nhatrodoan.activities.ManHinhHelper.scrollClick;
import static com.example.nhatrodoan.activities.ManHinhHelper.type;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitActivity;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitInDialog;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitUntil;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitVisible;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.matcher.ViewMatchers.Visibility;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.nhatrodoan.DuLieuMau;
import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.SessionManager;
import com.example.nhatrodoan.utils.TaiKhoanManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.CountDownLatch;

/**
 * Xoay máy thật đúng lúc các form của MD01 đang ghi CSDL.
 * CẢNH BÁO: mỗi test xóa hết dữ liệu trong ứng dụng. Mọi tên, mật khẩu ở đây là DỮ LIỆU MẪU.
 */
@RunWith(AndroidJUnit4.class)
public class XoayMayTaiKhoanTest {

    private static final String MAT_KHAU = "mau-123456";
    private static final String MAT_KHAU_MOI = "mau-654321";

    private final Context context = ApplicationProvider.getApplicationContext();
    private final DuLieuMau mau = new DuLieuMau(context);
    private final TaiKhoanManager manager = new TaiKhoanManager(context);
    private ActivityScenario<? extends Activity> scenario;

    @Before
    public void setUp() {
        mau.clearAll();
        SessionManager.getInstance().clear();
    }

    @After
    public void tearDown() {
        closeAllScreens();
        if (scenario != null) {
            scenario.close();
        }
        resetRotation();
        mau.clearAll();
        SessionManager.getInstance().clear();
    }

    // ----- Form tài khoản -----

    @Test
    public void taoTaiKhoan_luuXongDongHopVaBao() {
        openFormTaoTaiKhoan("chutro1");
        saveDialogWhileRotating();
        waitVisible(R.string.tao_tai_khoan_xong);
        waitUntil(() -> onView(withId(R.id.rgVaiTro)).check(doesNotExist()));
        assertEquals(1, mau.count("TaiKhoan", "tenDangNhap = 'chutro1'"));
    }

    @Test
    public void taoTaiKhoan_loiThiGiuChuVaLoi() {
        openFormTaoTaiKhoan("admin1");
        saveDialogWhileRotating();
        waitInDialog(R.string.loi_trung_ten_dang_nhap);
        inDialog(R.id.edtTen).check(matches(withText("admin1")));
    }

    @Test
    public void taoTaiKhoan_loiRoiLuuLaiNgay_vanLuuDuoc() {
        openFormTaoTaiKhoan("admin1");
        inDialog(android.R.id.button1).perform(click());
        waitInDialog(R.string.loi_trung_ten_dang_nhap);
        inDialog(R.id.edtTen).perform(replaceText("chutro1"));
        Activity truoc = getResumed();
        CountDownLatch khoa = holdBackground();
        inDialog(android.R.id.button1).perform(click());
        rotateToLandscape();
        assertSame("Xoay máy không được dựng lại màn hình", truoc, getResumed());
        khoa.countDown();
        waitVisible(R.string.tao_tai_khoan_xong);
    }

    @Test
    public void suaVaiTroCuaMinh_luuXongVeDangNhap() {
        seedAdminDangNhap();
        TaiKhoan admin2 = new TaiKhoan();
        admin2.setTenDangNhap("admin2");
        admin2.setVaiTro(TaiKhoan.VAI_TRO_ADMIN);
        manager.insert(admin2, MAT_KHAU);
        open(TaiKhoanActivity.class);
        String moTa = context.getString(R.string.sua_vai_tro_cua, "admin1");
        waitUntil(() -> onView(withContentDescription(moTa)).perform(click()));
        inDialog(R.id.rbChuTro).perform(scrollTo(), click());
        saveDialogWhileRotating();
        waitActivity(LoginActivity.class);
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }

    // ----- Hộp đổi mật khẩu -----

    @Test
    public void doiMatKhau_luuXongDongHopVaBao() {
        seedAdminDangNhap();
        openHopDoiMatKhau(MAT_KHAU);
        saveDialogWhileRotating();
        waitVisible(R.string.doi_mat_khau_xong);
        waitUntil(() -> onView(withId(R.id.edtMatKhauCu)).check(doesNotExist()));
    }

    @Test
    public void doiMatKhau_loiThiHienLoi() {
        seedAdminDangNhap();
        openHopDoiMatKhau("sai-mat-khau");
        saveDialogWhileRotating();
        waitInDialog(R.string.loi_sai_mat_khau_hien_tai);
    }

    @Test
    public void batBuocDoiMatKhau_luuXongVaoTrangChinh() {
        seedAdminDangNhap();
        mau.batDoiMatKhau();
        open(LoginActivity.class);
        login(MAT_KHAU);
        waitInDialog(R.string.doi_mat_khau_bat_buoc);
        typeMatKhau(MAT_KHAU);
        saveDialogWhileRotating();
        waitActivity(AdminMainActivity.class);
    }

    // ----- Trang đăng nhập -----

    @Test
    public void taoAdminDauTien_xongVeDangNhapVaBao() {
        openFormTaoAdmin(MAT_KHAU);
        submitWhileRotating();
        waitVisible(R.string.tao_admin_xong);
        onView(withId(R.id.tvTieuDe)).check(matches(withText(R.string.dang_nhap)));
        assertEquals(1, mau.count("TaiKhoan", "tenDangNhap = 'admin1'"));
    }

    @Test
    public void taoAdminDauTien_loiThiHienLoi() {
        openFormTaoAdmin("12345");
        submitWhileRotating();
        waitVisible(R.string.loi_mat_khau_ngan);
        onView(withId(R.id.edtTen)).check(matches(withText("admin1")));
    }

    /** Từng bị lỗi: câu báo hiện rồi tự mất sau vài giây, vì màn hình bị dựng lại muộn. */
    @Test
    public void dangNhapSai_hienLoi_khongTuMat() {
        seedAdminDangNhap();
        open(LoginActivity.class);
        waitUntil(() -> onView(withId(R.id.tvTieuDe)).check(matches(withText(R.string.dang_nhap))));
        type(R.id.edtTen, "admin1");
        type(R.id.edtMatKhau, "sai-mat-khau");
        submitWhileRotating();
        waitVisible(R.string.loi_sai_dang_nhap);
        SystemClock.sleep(8_000);
        checkLoiSaiDangNhap();
        rotateBackToPortrait();
        checkLoiSaiDangNhap();
    }

    // ----- Hàm phụ -----

    /** Kiểm ngay, không chờ: câu báo phải đang còn trên màn hình. */
    private static void checkLoiSaiDangNhap() {
        onView(withText(R.string.loi_sai_dang_nhap))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
    }

    private void seedAdminDangNhap() {
        manager.createFirstAdmin("admin1", MAT_KHAU);
        manager.login("admin1", MAT_KHAU);
    }

    private void open(Class<? extends Activity> lop) {
        scenario = ActivityScenario.launch(new Intent(context, lop));
    }

    private void login(String matKhau) {
        waitUntil(() -> onView(withId(R.id.tvTieuDe)).check(matches(withText(R.string.dang_nhap))));
        type(R.id.edtTen, "admin1");
        type(R.id.edtMatKhau, matKhau);
        scrollClick(R.id.btnDangNhap);
    }

    private void openFormTaoTaiKhoan(String ten) {
        seedAdminDangNhap();
        open(TaiKhoanActivity.class);
        waitVisible(R.string.sua_vai_tro);
        onView(withId(R.id.btnTao)).perform(click());
        typeInDialog(R.id.edtTen, ten);
        typeInDialog(R.id.edtMatKhau, MAT_KHAU);
    }

    private void openHopDoiMatKhau(String matKhauCu) {
        open(AdminMainActivity.class);
        scrollClick(R.id.btnDoiMatKhau);
        typeMatKhau(matKhauCu);
    }

    private static void typeMatKhau(String matKhauCu) {
        typeInDialog(R.id.edtMatKhauCu, matKhauCu);
        typeInDialog(R.id.edtMatKhauMoi, MAT_KHAU_MOI);
        typeInDialog(R.id.edtNhapLai, MAT_KHAU_MOI);
    }

    private void openFormTaoAdmin(String matKhau) {
        open(LoginActivity.class);
        waitVisible(R.string.tao_admin_tieu_de);
        type(R.id.edtTen, "admin1");
        type(R.id.edtMatKhau, matKhau);
        type(R.id.edtNhapLai, matKhau);
    }

    private static void typeInDialog(int id, String chu) {
        waitUntil(() -> inDialog(id).perform(scrollTo(), replaceText(chu), closeSoftKeyboard()));
    }

    /** Bấm Lưu trong hộp thoại, xoay máy khi việc ghi còn đang chờ, rồi mới cho ghi. */
    private static void saveDialogWhileRotating() {
        CountDownLatch khoa = holdBackground();
        inDialog(android.R.id.button1).perform(click());
        rotateToLandscape();
        khoa.countDown();
    }

    private static void submitWhileRotating() {
        CountDownLatch khoa = holdBackground();
        scrollClick(R.id.btnDangNhap);
        rotateToLandscape();
        khoa.countDown();
    }
}
