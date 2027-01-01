package com.example.nhatrodoan.activities;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.pressBack;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isChecked;
import static androidx.test.espresso.matcher.ViewMatchers.isCompletelyDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.os.SystemClock;
import android.view.View;

import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.ViewInteraction;
import androidx.test.espresso.matcher.ViewMatchers.Visibility;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.database.DatabaseHelper;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.SessionManager;
import com.example.nhatrodoan.utils.TaiKhoanManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Bấm thử các màn hình của MD01 trên máy ảo hoặc máy thật.
 * CẢNH BÁO: mỗi test xóa hết tài khoản trong ứng dụng. Mọi tên, mật khẩu ở đây là DỮ LIỆU MẪU.
 */
@RunWith(AndroidJUnit4.class)
public class DangNhapPhanQuyenTest {

    private static final long CHO_TOI_DA_MS = 20_000;
    private static final String MAT_KHAU = "mau-123456";
    private static final String MAT_KHAU_MOI = "mau-654321";

    private final Context context = ApplicationProvider.getApplicationContext();
    private ActivityScenario<LoginActivity> scenario;

    @Before
    public void setUp() {
        SessionManager.getInstance().clear();
        SQLiteDatabase db = getDb();
        db.delete("TaiKhoan", null, null);
        db.delete("NhatKyHoatDong", null, null);
    }

    @After
    public void tearDown() {
        if (scenario != null) {
            scenario.close();
        }
    }

    @Test
    public void s6_taoAdminLanDau_moLaiThiChiConDangNhap() {
        openApp();
        waitText(R.id.tvTieuDe, R.string.tao_admin_tieu_de);
        onView(withId(R.id.tvLuuY)).check(matches(isDisplayed()));

        submit();
        waitDisplayed(R.string.loi_thieu_ten_dang_nhap);
        type(R.id.edtTen, "admin1");
        type(R.id.edtMatKhau, "12345");
        type(R.id.edtNhapLai, "12345");
        submit();
        waitDisplayed(R.string.loi_mat_khau_ngan);
        type(R.id.edtMatKhau, MAT_KHAU);
        submit();
        waitDisplayed(R.string.loi_nhap_lai_khong_khop);
        type(R.id.edtNhapLai, MAT_KHAU);
        submit();
        waitText(R.id.tvTieuDe, R.string.dang_nhap);
        onView(withId(R.id.tilNhapLai)).check(matches(withEffectiveVisibility(Visibility.GONE)));
        assertFalse(SessionManager.getInstance().isLoggedIn());

        scenario.close();
        openApp();
        waitText(R.id.tvTieuDe, R.string.dang_nhap);
    }

    @Test
    public void p6_adminTaoChuTro_moiVaiTroVaoDungTrang() {
        seedAdmin();
        openApp();
        login("admin1", "sai-mat-khau");
        waitDisplayed(R.string.loi_sai_dang_nhap);
        login("admin1", MAT_KHAU);
        waitActivity(AdminMainActivity.class);

        waitClick(R.id.btnTaiKhoan);
        waitDisplayed(R.string.sua_vai_tro);
        onView(withId(R.id.btnTao)).perform(click());
        typeInDialog(R.id.edtTen, "admin1");
        typeInDialog(R.id.edtMatKhau, MAT_KHAU);
        clickSave();
        waitDisplayed(R.string.loi_trung_ten_dang_nhap);

        inDialog(R.id.rbNguoiThue).perform(scrollTo(), click());
        waitDisplayed(R.string.loi_chua_co_nguoi_thue);
        inDialog(android.R.id.button1).check(matches(not(isEnabled())));

        inDialog(R.id.rbChuTro).perform(scrollTo(), click());
        typeInDialog(R.id.edtTen, "chutro1");
        clickSave();
        waitUntil(() -> onView(withText("chutro1")).check(matches(isDisplayed())));

        onView(withContentDescription(R.string.quay_lai)).perform(click());
        waitActivity(AdminMainActivity.class);
        waitClick(R.id.btnDangXuat);
        waitActivity(LoginActivity.class);
        waitText(R.id.tvTieuDe, R.string.dang_nhap);
        login("chutro1", MAT_KHAU);
        waitActivity(ChuTroMainActivity.class);
        onView(withId(R.id.btnTaiKhoan)).check(doesNotExist());
    }

    @Test
    public void p5_adminCuoiCungBiChan_conAdminKhacThiDoiVaDangXuat() {
        seedAdmin();
        openAccountScreen();
        clickEdit("admin1");
        inDialog(R.id.tvLuuY).check(matches(isDisplayed()));
        inDialog(android.R.id.button1).check(matches(not(isEnabled())));
        inDialog(R.id.rbChuTro).perform(scrollTo(), click());
        clickSave();
        waitDisplayed(R.string.loi_admin_cuoi_cung);
        inDialog(android.R.id.button2).perform(click());

        onView(withId(R.id.btnTao)).perform(click());
        typeInDialog(R.id.edtTen, "admin2");
        typeInDialog(R.id.edtMatKhau, MAT_KHAU);
        inDialog(R.id.rbAdmin).perform(scrollTo(), click());
        clickSave();
        waitUntil(() -> onView(withText("admin2")).check(matches(isDisplayed())));

        clickEdit("admin1");
        inDialog(R.id.rbChuTro).perform(scrollTo(), click());
        clickSave();
        waitActivity(LoginActivity.class);
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }

    @Test
    public void p9_matKhauTam_boNgangThiDangXuat_doiXongMoiVao() {
        seedAdmin();
        getDb().execSQL("UPDATE TaiKhoan SET phaiDoiMatKhau = 1");
        openApp();
        login("admin1", MAT_KHAU);
        waitUntil(() -> inDialog(R.id.tvBatBuoc).check(matches(isDisplayed())));
        inDialog(android.R.id.button2).perform(click());
        waitUntil(() -> assertFalse(SessionManager.getInstance().isLoggedIn()));

        login("admin1", MAT_KHAU);
        waitUntil(() -> inDialog(R.id.tvBatBuoc).check(matches(isDisplayed())));
        typeInDialog(R.id.edtMatKhauCu, "sai-mat-khau");
        typeInDialog(R.id.edtMatKhauMoi, MAT_KHAU_MOI);
        typeInDialog(R.id.edtNhapLai, MAT_KHAU_MOI);
        clickSave();
        waitDisplayed(R.string.loi_sai_mat_khau_hien_tai);
        typeInDialog(R.id.edtMatKhauCu, MAT_KHAU);
        clickSave();
        waitActivity(AdminMainActivity.class);
    }

    /** Từng bị lỗi: đang lưu mà đổi vai trò thì nút Lưu sáng lại, nút Hủy vẫn bấm được. */
    @Test
    public void dangLuuTaiKhoan_khoaLuuVaHuy_doiVaiTroKhongMoLai() {
        seedAdmin();
        openAccountScreen();
        onView(withId(R.id.btnTao)).perform(click());
        typeInDialog(R.id.edtTen, "chutro1");
        typeInDialog(R.id.edtMatKhau, MAT_KHAU);

        // Giữ luồng nền bận để việc lưu phải xếp hàng chờ.
        CountDownLatch khoa = new CountDownLatch(1);
        BackgroundTask.run(getResumed(), () -> await(khoa), () -> { }, e -> { });
        try {
            clickSave();
            inDialog(R.id.rbAdmin).perform(scrollTo(), click());
            inDialog(android.R.id.button1).check(matches(not(isEnabled())));
            inDialog(android.R.id.button2).check(matches(not(isEnabled())));
            onView(isRoot()).inRoot(isDialog()).perform(pressBack());
            inDialog(R.id.rgVaiTro).check(matches(isDisplayed()));
        } finally {
            khoa.countDown();
        }

        waitUntil(() -> onView(withText("chutro1")).check(matches(isDisplayed())));
        assertEquals(1, DatabaseUtils.queryNumEntries(getDb(), "TaiKhoan",
                "tenDangNhap = 'chutro1' AND vaiTro = ?", new String[]{TaiKhoan.VAI_TRO_CHU_TRO}));
    }

    /** Một phần P14: màn hình được dựng lại khi phiên đã mất. */
    @Test
    public void p14_matPhien_manHinhDungLaiVeDangNhap() {
        seedAdmin();
        openApp();
        login("admin1", MAT_KHAU);
        waitActivity(AdminMainActivity.class);
        SessionManager.getInstance().clear();
        recreateScreen();
        waitActivity(LoginActivity.class);
        waitText(R.id.tvTieuDe, R.string.dang_nhap);
    }

    /** Từng bị lỗi: bàn phím mở thì không cuộn xuống tới nút được. */
    @Test
    public void banPhimDangMo_vanCuonToiNut() {
        openApp();
        waitText(R.id.tvTieuDe, R.string.tao_admin_tieu_de);
        onView(withId(R.id.edtTen)).perform(click());
        waitUntil(() -> assertTrue(isKeyboardOpen()));
        waitUntil(() -> onView(withId(R.id.btnDangNhap)).perform(scrollTo())
                .check(matches(isCompletelyDisplayed())));
        assertTrue(isKeyboardOpen());
    }

    @Test
    public void dungLaiManHinh_giuTenVaVaiTro_khongGiuMatKhau() {
        seedAdmin();
        openApp();
        waitText(R.id.tvTieuDe, R.string.dang_nhap);
        type(R.id.edtTen, "dang-go-do");
        type(R.id.edtMatKhau, MAT_KHAU);
        scenario.recreate();
        waitText(R.id.tvTieuDe, R.string.dang_nhap);
        onView(withId(R.id.edtTen)).check(matches(withText("dang-go-do")));
        onView(withId(R.id.edtMatKhau)).check(matches(withText("")));

        login("admin1", MAT_KHAU);
        waitActivity(AdminMainActivity.class);
        waitClick(R.id.btnTaiKhoan);
        waitDisplayed(R.string.sua_vai_tro);
        onView(withId(R.id.btnTao)).perform(click());
        typeInDialog(R.id.edtTen, "moi1");
        typeInDialog(R.id.edtMatKhau, MAT_KHAU);
        inDialog(R.id.rbAdmin).perform(scrollTo(), click());
        recreateScreen();
        waitUntil(() -> inDialog(R.id.edtTen).check(matches(withText("moi1"))));
        inDialog(R.id.edtMatKhau).check(matches(withText("")));
        inDialog(R.id.rbAdmin).check(matches(isChecked()));
        inDialog(android.R.id.button1).check(matches(isEnabled()));
    }

    // ----- Hàm phụ -----

    private static void await(CountDownLatch khoa) {
        try {
            khoa.await(CHO_TOI_DA_MS, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void seedAdmin() {
        new TaiKhoanManager(context).createFirstAdmin("admin1", MAT_KHAU);
    }

    private void openApp() {
        scenario = ActivityScenario.launch(new Intent(context, LoginActivity.class));
    }

    private void openAccountScreen() {
        openApp();
        login("admin1", MAT_KHAU);
        waitActivity(AdminMainActivity.class);
        waitClick(R.id.btnTaiKhoan);
        waitDisplayed(R.string.sua_vai_tro);
    }

    private void login(String ten, String matKhau) {
        waitUntil(() -> onView(withId(R.id.btnDangNhap)).check(matches(isEnabled())));
        waitText(R.id.tvTieuDe, R.string.dang_nhap);
        type(R.id.edtTen, ten);
        type(R.id.edtMatKhau, matKhau);
        submit();
    }

    private void submit() {
        // Bàn phím đang bật lên làm nội dung dịch chuyển, đóng nó trước rồi mới bấm.
        closeKeyboard();
        waitUntil(() -> onView(withId(R.id.btnDangNhap)).perform(scrollTo(), click()));
    }

    private static boolean isKeyboardOpen() {
        View root = getResumed().getWindow().getDecorView();
        return ViewCompat.getRootWindowInsets(root).isVisible(WindowInsetsCompat.Type.ime());
    }

    private static void closeKeyboard() {
        onView(isRoot()).perform(closeSoftKeyboard());
    }

    private void clickEdit(String ten) {
        String moTa = context.getString(R.string.sua_vai_tro_cua, ten);
        waitUntil(() -> onView(withContentDescription(moTa)).perform(click()));
        waitUntil(() -> inDialog(R.id.rgVaiTro).check(matches(isEnabled())));
    }

    private static void clickSave() {
        inDialog(android.R.id.button1).perform(click());
    }

    private static void type(int id, String chu) {
        onView(withId(id)).perform(scrollTo(), replaceText(chu), closeSoftKeyboard());
    }

    private static void typeInDialog(int id, String chu) {
        waitUntil(() -> inDialog(id).perform(scrollTo(), replaceText(chu), closeSoftKeyboard()));
    }

    private static ViewInteraction inDialog(int id) {
        return onView(withId(id)).inRoot(isDialog());
    }

    private static void waitClick(int id) {
        waitUntil(() -> onView(withId(id)).perform(scrollTo(), click()));
    }

    private static void waitText(int id, int idChuoi) {
        waitUntil(() -> onView(withId(id)).check(matches(withText(idChuoi))));
    }

    /** Lỗi có thể nằm khuất dưới bàn phím hoặc cần cuộn, nên chỉ cần nó đang được hiện. */
    private static void waitDisplayed(int idChuoi) {
        waitUntil(() -> onView(withText(idChuoi))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE))));
    }

    private static void waitActivity(Class<? extends Activity> lop) {
        waitUntil(() -> assertEquals(lop, getResumed().getClass()));
    }

    /** Dựng lại màn hình đang mở, giống lúc đổi sáng tối. */
    private static void recreateScreen() {
        Activity dangMo = getResumed();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(dangMo::recreate);
    }

    private static Activity getResumed() {
        Activity[] ketQua = new Activity[1];
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            for (Activity a : ActivityLifecycleMonitorRegistry.getInstance()
                    .getActivitiesInStage(Stage.RESUMED)) {
                ketQua[0] = a;
            }
        });
        if (ketQua[0] == null) {
            throw new AssertionError("Chưa có màn hình nào đang mở");
        }
        return ketQua[0];
    }

    /** CSDL chạy ở luồng nền nên phải thử lại tới khi thấy kết quả hoặc hết giờ. */
    private static void waitUntil(Runnable kiemTra) {
        long hetGio = SystemClock.uptimeMillis() + CHO_TOI_DA_MS;
        while (true) {
            try {
                kiemTra.run();
                return;
            } catch (RuntimeException | AssertionError e) {
                if (SystemClock.uptimeMillis() > hetGio) {
                    throw e;
                }
                SystemClock.sleep(100);
            }
        }
    }

    private SQLiteDatabase getDb() {
        return DatabaseHelper.getInstance(context).getWritableDatabase();
    }
}
