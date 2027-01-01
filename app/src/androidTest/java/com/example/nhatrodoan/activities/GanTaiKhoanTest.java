package com.example.nhatrodoan.activities;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isCompletelyDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.example.nhatrodoan.activities.ManHinhHelper.checkDisabled;
import static com.example.nhatrodoan.activities.ManHinhHelper.chooseItem;
import static com.example.nhatrodoan.activities.ManHinhHelper.closeAllScreens;
import static com.example.nhatrodoan.activities.ManHinhHelper.holdBackground;
import static com.example.nhatrodoan.activities.ManHinhHelper.inDialog;
import static com.example.nhatrodoan.activities.ManHinhHelper.recreateScreen;
import static com.example.nhatrodoan.activities.ManHinhHelper.resetRotation;
import static com.example.nhatrodoan.activities.ManHinhHelper.rotateToLandscape;
import static com.example.nhatrodoan.activities.ManHinhHelper.scrollClick;
import static com.example.nhatrodoan.activities.ManHinhHelper.type;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitActivity;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitInDialog;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitUntil;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitVisible;
import static org.junit.Assert.assertEquals;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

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
 * FR102.1: Admin gắn tài khoản với người thuê, rồi người thuê đăng nhập.
 * CẢNH BÁO: mỗi test xóa hết dữ liệu trong ứng dụng. Mọi tên, mật khẩu ở đây là DỮ LIỆU MẪU.
 */
@RunWith(AndroidJUnit4.class)
public class GanTaiKhoanTest {

    private static final String MAT_KHAU = "mau-123456";

    private final Context context = ApplicationProvider.getApplicationContext();
    private final DuLieuMau mau = new DuLieuMau(context);
    private final TaiKhoanManager manager = new TaiKhoanManager(context);
    private ActivityScenario<? extends Activity> scenario;
    private long idAn;

    @Before
    public void setUp() {
        mau.clearAll();
        long idB01 = mau.insertPhong(mau.insertDay("Dãy B"), "B01", 2_200_000);
        idAn = mau.insertNguoiThue(idB01, "Mẫu An", "0900000001", null);
        mau.insertNguoiThue(idB01, "Mẫu Đã Rời", "0900000002", "2020-06-30");
        manager.createFirstAdmin("admin1", MAT_KHAU);
        manager.login("admin1", MAT_KHAU);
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

    @Test
    public void p6_p10_taoTaiKhoanNguoiThue_dangNhapVaoDungTrang() {
        openFormTao("thue1");
        inDialog(R.id.tilNguoiThue).check(matches(withEffectiveVisibility(Visibility.GONE)));
        chooseVaiTro(R.id.rbNguoiThue);
        save();
        waitLoiThieuNguoi();
        chooseNguoiThue();
        save();
        waitVisible(R.string.tao_tai_khoan_xong);
        assertEquals(1, mau.count("TaiKhoan", "tenDangNhap = 'thue1' AND vaiTro = 'NGUOI_THUE' "
                + "AND idNguoiThue = ?", String.valueOf(idAn)));

        // P10: người duy nhất đang ở đã có tài khoản, nên không còn ai để gắn.
        waitUntil(() -> onView(withId(R.id.rgVaiTro)).check(doesNotExist()));
        onView(withId(R.id.btnTao)).perform(click());
        chooseVaiTro(R.id.rbNguoiThue);
        waitInDialog(R.string.loi_chua_co_nguoi_thue);
        checkDisabled(inDialog(android.R.id.button1));
        inDialog(android.R.id.button2).perform(click());

        // P10: tài khoản đã gắn thì không đổi vai trò được.
        clickSua("thue1");
        chooseVaiTro(R.id.rbChuTro);
        save();
        waitInDialog(R.string.loi_da_gan_nguoi_thue);
        inDialog(android.R.id.button2).perform(click());

        // P6: đăng nhập bằng tài khoản vừa tạo.
        closeAllScreens();
        scenario = ActivityScenario.launch(new Intent(context, LoginActivity.class));
        waitUntil(() -> onView(withId(R.id.tvTieuDe)).check(matches(withText(R.string.dang_nhap))));
        type(R.id.edtTen, "thue1");
        type(R.id.edtMatKhau, MAT_KHAU);
        scrollClick(R.id.btnDangNhap);
        waitActivity(NguoiThueMainActivity.class);
        assertEquals(idAn, SessionManager.getInstance().getIdNguoiThue());
    }

    @Test
    public void suaVaiTroThanhNguoiThue_phaiChonNguoi() {
        TaiKhoan tk = new TaiKhoan();
        tk.setTenDangNhap("chutro1");
        tk.setVaiTro(TaiKhoan.VAI_TRO_CHU_TRO);
        manager.insert(tk, MAT_KHAU);
        scenario = ActivityScenario.launch(new Intent(context, TaiKhoanActivity.class));
        clickSua("chutro1");
        chooseVaiTro(R.id.rbNguoiThue);
        save();
        waitLoiThieuNguoi();
        chooseNguoiThue();
        save();
        waitVisible(R.string.sua_vai_tro_xong);
        assertEquals(1, mau.count("TaiKhoan", "tenDangNhap = 'chutro1' AND idNguoiThue = ?",
                String.valueOf(idAn)));
    }

    /** Đã chọn người rồi đổi ý sang vai trò khác: không được gắn nhầm. */
    @Test
    public void chonNguoiRoiDoiSangChuTro_khongGanAi() {
        openFormTao("chutro1");
        chooseVaiTro(R.id.rbNguoiThue);
        chooseNguoiThue();
        chooseVaiTro(R.id.rbChuTro);
        inDialog(R.id.tilNguoiThue).check(matches(withEffectiveVisibility(Visibility.GONE)));
        save();
        waitVisible(R.string.tao_tai_khoan_xong);
        assertEquals(1, mau.count("TaiKhoan", "tenDangNhap = 'chutro1' AND idNguoiThue IS NULL"));
    }

    @Test
    public void dungLaiManHinh_giuNguoiDangChon() {
        openFormTao("thue1");
        chooseVaiTro(R.id.rbNguoiThue);
        chooseNguoiThue();
        recreateScreen();
        waitUntil(() -> inDialog(R.id.actNguoiThue).check(matches(withText("B01, Mẫu An"))));
        inDialog(R.id.edtMatKhau).perform(scrollTo(), replaceText(MAT_KHAU), closeSoftKeyboard());
        save();
        waitVisible(R.string.tao_tai_khoan_xong);
        assertEquals(1, mau.count("TaiKhoan", "idNguoiThue = ?", String.valueOf(idAn)));
    }

    @Test
    public void xoayKhiDangLuu_dongHopVaBao() {
        openFormTao("thue1");
        chooseVaiTro(R.id.rbNguoiThue);
        chooseNguoiThue();
        CountDownLatch khoa = holdBackground();
        save();
        rotateToLandscape();
        khoa.countDown();
        waitVisible(R.string.tao_tai_khoan_xong);
        waitUntil(() -> onView(withId(R.id.rgVaiTro)).check(doesNotExist()));
        assertEquals(1, mau.count("TaiKhoan", "idNguoiThue = ?", String.valueOf(idAn)));
    }

    // ----- Hàm phụ -----

    private void openFormTao(String ten) {
        scenario = ActivityScenario.launch(new Intent(context, TaiKhoanActivity.class));
        waitVisible(R.string.sua_vai_tro);
        onView(withId(R.id.btnTao)).perform(click());
        inDialog(R.id.edtTen).perform(scrollTo(), replaceText(ten), closeSoftKeyboard());
        inDialog(R.id.edtMatKhau).perform(scrollTo(), replaceText(MAT_KHAU), closeSoftKeyboard());
    }

    private void clickSua(String ten) {
        String moTa = context.getString(R.string.sua_vai_tro_cua, ten);
        waitUntil(() -> onView(withContentDescription(moTa)).perform(click()));
    }

    private static void chooseVaiTro(int idNut) {
        inDialog(idNut).perform(scrollTo(), click());
    }

    private static void chooseNguoiThue() {
        // Đọc xong danh sách người thì ô này mới hiện.
        waitUntil(() -> inDialog(R.id.tilNguoiThue)
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE))));
        chooseItem(inDialog(R.id.actNguoiThue), "B01, Mẫu An");
        inDialog(R.id.actNguoiThue).check(matches(withText("B01, Mẫu An")));
    }

    /** Câu lỗi nằm cuối hộp thoại, phải tự cuộn tới cho thấy trọn. */
    private static void waitLoiThieuNguoi() {
        waitUntil(() -> onView(withText(R.string.loi_thieu_nguoi_thue)).inRoot(isDialog())
                .check(matches(isCompletelyDisplayed())));
    }

    private static void save() {
        inDialog(android.R.id.button1).perform(click());
    }
}
