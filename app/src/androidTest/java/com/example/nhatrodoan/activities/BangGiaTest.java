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
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.example.nhatrodoan.activities.ManHinhHelper.checkDisabled;
import static com.example.nhatrodoan.activities.ManHinhHelper.closeAllScreens;
import static com.example.nhatrodoan.activities.ManHinhHelper.getResumed;
import static com.example.nhatrodoan.activities.ManHinhHelper.holdBackground;
import static com.example.nhatrodoan.activities.ManHinhHelper.inDialog;
import static com.example.nhatrodoan.activities.ManHinhHelper.recreateScreen;
import static com.example.nhatrodoan.activities.ManHinhHelper.resetRotation;
import static com.example.nhatrodoan.activities.ManHinhHelper.rotateToLandscape;
import static com.example.nhatrodoan.activities.ManHinhHelper.scrollClick;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitInDialog;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitUntil;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitVisible;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.nhatrodoan.DuLieuMau;
import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.SessionManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.CountDownLatch;

/**
 * Bấm thử hộp thoại bảng giá ở trang chính chủ trọ (FR32).
 * CẢNH BÁO: mỗi test xóa hết dữ liệu trong ứng dụng. Mọi đơn giá ở đây là DỮ LIỆU MẪU.
 */
@RunWith(AndroidJUnit4.class)
public class BangGiaTest {

    private final Context context = ApplicationProvider.getApplicationContext();
    private final DuLieuMau mau = new DuLieuMau(context);
    private ActivityScenario<? extends Activity> scenario;

    @Before
    public void setUp() {
        mau.clearAll();
        mau.loginAs(TaiKhoan.VAI_TRO_CHU_TRO);
        scenario = ActivityScenario.launch(new Intent(context, ChuTroMainActivity.class));
    }

    @After
    public void tearDown() {
        closeAllScreens();
        scenario.close();
        resetRotation();
        mau.clearAll();
        SessionManager.getInstance().clear();
    }

    /** FR32, FR32.2. */
    @Test
    public void chuaTungLuu_dienSan2091_thieuGiaBaoDungO_luuXongMoLaiConDu() {
        openBangGia();
        checkO(R.id.edtGiaDien, "2091");
        for (int id : new int[]{R.id.edtGiaNuoc, R.id.edtGiaInternet, R.id.edtGiaRac, R.id.edtGiaGuiXe}) {
            checkO(id, "");
        }
        onView(withText(context.getString(R.string.gia_dien_giai_thich, "2.091đ"))).inRoot(isDialog())
                .perform(scrollTo()).check(matches(isCompletelyDisplayed()));

        saveAndWaitError(R.string.loi_gia_nuoc);
        type(R.id.edtGiaNuoc, "15000");
        inDialog(R.id.edtGiaNuoc).check(matches(withText("15000")));
        saveAndWaitError(R.string.loi_gia_internet);
        type(R.id.edtGiaInternet, "50000");
        type(R.id.edtGiaRac, "30000");
        saveAndWaitError(R.string.loi_gia_gui_xe);
        type(R.id.edtGiaGuiXe, "0");
        type(R.id.edtGiaDien, "1000000000");
        saveAndWaitError(R.string.loi_don_gia_qua_lon);
        assertEquals("Còn ô sai thì chưa lưu giá nào", 0, mau.count("DichVu", "donGia IS NOT NULL"));
        type(R.id.edtGiaDien, "2200");
        save();
        waitVisible(R.string.da_luu_bang_gia);
        assertEquals(5, mau.count("DichVu", "(loaiDichVu = 'DIEN' AND donGia = 2200) "
                + "OR (loaiDichVu = 'NUOC' AND donGia = 15000) OR (loaiDichVu = 'INTERNET' AND donGia = 50000) "
                + "OR (loaiDichVu = 'RAC' AND donGia = 30000) OR (loaiDichVu = 'GUI_XE' AND donGia = 0)"));
        assertEquals(1, mau.count("NhatKyHoatDong", "hanhDong = 'Sửa bảng giá'"));

        openBangGia();
        checkO(R.id.edtGiaDien, "2200");
        checkO(R.id.edtGiaGuiXe, "0");
    }

    @Test
    public void xoayLucDangLuu_khoaNut_luuXongDongHopVaBao() {
        mau.insertBangGiaCase();
        openBangGia();
        type(R.id.edtGiaNuoc, "16000");
        Activity truoc = getResumed();
        CountDownLatch khoa = holdBackground();
        save();
        checkDisabled(inDialog(android.R.id.button1), inDialog(android.R.id.button2));
        rotateToLandscape();
        khoa.countDown();
        waitVisible(R.string.da_luu_bang_gia);
        waitUntil(() -> onView(withId(R.id.edtGiaNuoc)).check(doesNotExist()));
        assertSame("Xoay máy không dựng lại màn hình", truoc, getResumed());
        assertEquals(1, mau.count("DichVu", "loaiDichVu = 'NUOC' AND donGia = 16000"));
    }

    /** Đổi sáng tối vẫn dựng lại màn hình: hộp phải tự mở lại với số đang gõ dở, không lấy lại giá cũ. */
    @Test
    public void dungLaiManHinh_giuSoDangGo() {
        mau.insertBangGiaCase();
        openBangGia();
        type(R.id.edtGiaDien, "2345");
        recreateScreen();
        waitUntil(() -> checkO(R.id.edtGiaDien, "2345"));
        checkO(R.id.edtGiaRac, "30000");
    }

    private static void openBangGia() {
        scrollClick(R.id.btnBangGia);
        waitInDialog(R.string.bang_gia);
    }

    private static void type(int id, String chu) {
        inDialog(id).perform(scrollTo(), replaceText(chu), closeSoftKeyboard());
    }

    private static void checkO(int id, String chu) {
        inDialog(id).check(matches(withText(chu)));
    }

    private static void save() {
        inDialog(android.R.id.button1).perform(click());
    }

    private static void saveAndWaitError(int idChuoi) {
        save();
        waitInDialog(idChuoi);
    }
}
