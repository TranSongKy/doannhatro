package com.example.nhatrodoan.activities;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static com.example.nhatrodoan.activities.ManHinhHelper.closeAllScreens;
import static com.example.nhatrodoan.activities.ManHinhHelper.getResumed;
import static com.example.nhatrodoan.activities.ManHinhHelper.inDialog;
import static com.example.nhatrodoan.activities.ManHinhHelper.scrollClick;
import static com.example.nhatrodoan.activities.ManHinhHelper.type;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitInDialog;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitUntil;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitVisible;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.nhatrodoan.DuLieuMau;
import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.SessionManager;
import com.example.nhatrodoan.utils.TaiKhoanManager;
import com.google.android.material.snackbar.Snackbar;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Câu báo không được che nút hay ô sắp dùng tới (M4-02): đo khung trên màn hình thật.
 * CẢNH BÁO: mỗi test xóa hết dữ liệu trong ứng dụng. Mọi tên, mật khẩu ở đây là DỮ LIỆU MẪU.
 */
@RunWith(AndroidJUnit4.class)
public class CauBaoTest {

    private static final String MAT_KHAU = "mau-123456";

    private final Context context = ApplicationProvider.getApplicationContext();
    private final DuLieuMau mau = new DuLieuMau(context);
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
        mau.clearAll();
        SessionManager.getInstance().clear();
    }

    @Test
    public void doiNgayKetThuc_khongCheNutCuoiManHopDong() {
        mau.loginAs(TaiKhoan.VAI_TRO_CHU_TRO);
        long idPhong = mau.insertPhong(mau.insertDay("Dãy B"), "B01", 2_200_000);
        long id = mau.insertHopDong(idPhong, DuLieuMau.cachHomNay(10), null);
        scenario = ActivityScenario.launch(HopDongDetailActivity.newIntentXem(context, id));
        waitUntil(() -> onView(withId(R.id.btnXoa)).perform(scrollTo()));
        onView(withId(R.id.btnGiaHan)).perform(click());
        inDialog(android.R.id.button1).perform(click());
        checkKhongChe(R.id.btnGiaHan, R.id.btnXoa);
    }

    @Test
    public void doiMatKhau_khongCheNutCuoiTrangChinh() {
        TaiKhoanManager manager = new TaiKhoanManager(context);
        manager.createFirstAdmin("admin1", MAT_KHAU);
        manager.login("admin1", MAT_KHAU);
        // Trang chính chủ trọ dài nhất trong ba trang, nút nằm sát đáy.
        SessionManager.getInstance().getCurrent().setVaiTro(TaiKhoan.VAI_TRO_CHU_TRO);
        scenario = ActivityScenario.launch(new Intent(context, ChuTroMainActivity.class));
        waitVisible(R.string.hop_dong);
        waitUntil(() -> onView(withId(R.id.btnDangXuat)).perform(scrollTo()));
        onView(withId(R.id.btnDoiMatKhau)).perform(click());
        for (int id : new int[]{R.id.edtMatKhauCu, R.id.edtMatKhauMoi, R.id.edtNhapLai}) {
            String chu = id == R.id.edtMatKhauCu ? MAT_KHAU : "mau-654321";
            inDialog(id).perform(scrollTo(), replaceText(chu), closeSoftKeyboard());
        }
        inDialog(android.R.id.button1).perform(click());
        checkKhongChe(R.id.btnDoiMatKhau, R.id.btnDangXuat);
    }

    @Test
    public void luuBangGia_khongCheDongBangGia() {
        mau.insertBangGiaCase();
        mau.loginAs(TaiKhoan.VAI_TRO_CHU_TRO);
        scenario = ActivityScenario.launch(new Intent(context, ChuTroMainActivity.class));
        scrollClick(R.id.btnBangGia);
        waitInDialog(R.string.bang_gia);
        inDialog(android.R.id.button1).perform(click());
        checkKhongChe(R.id.btnBangGia);
    }

    @Test
    public void luuHoaDon_khongCheNutChiaSe() {
        mau.insertBangGiaCase();
        mau.loginAs(TaiKhoan.VAI_TRO_CHU_TRO);
        String ky = DuLieuMau.thangTruoc(1);
        long id = mau.insertHopDongTuThang(mau.insertPhong(mau.insertDay("Dãy B"), "B01", 2_200_000), ky);
        mau.insertChiSo(id, ky, 1342, 318);
        scenario = ActivityScenario.launch(HoaDonDetailActivity.newIntentLap(context, id, ky));
        scrollClick(R.id.btnLuu);
        checkKhongChe(R.id.btnGhiThu, R.id.btnChiaSeAnh, R.id.btnChiaSeChu);
    }

    /** Ghi thu xong thấy nhầm thì phải xóa hoặc ghi thêm được ngay, kể cả lúc đã đóng đủ và nút ghi thu đã ẩn. */
    @Test
    public void ghiThu_khongCheNutGhiThuVaNutXoa() {
        mau.loginAs(TaiKhoan.VAI_TRO_CHU_TRO);
        long idHopDong = mau.insertHopDongTuThang(
                mau.insertPhong(mau.insertDay("Dãy B"), "B01", 2_200_000), DuLieuMau.thangTruoc(1));
        mau.insertHoaDonNhanPhong(idHopDong, 1_000_000);
        scenario = ActivityScenario.launch(
                HoaDonDetailActivity.newIntentXem(context, mau.getIdHoaDonNhanPhong(idHopDong)));
        scrollClick(R.id.btnGhiThu);
        inDialog(R.id.edtSoTien).perform(scrollTo(), replaceText("400000"), closeSoftKeyboard());
        inDialog(android.R.id.button1).perform(click());
        checkKhongChe(R.id.btnGhiThu, R.id.btnXoaLanThu);
        scrollClick(R.id.btnGhiThu);
        inDialog(android.R.id.button1).perform(click());
        waitVisible(R.string.da_dong_du);
        checkKhongChe(R.id.btnXoaLanThu);
    }

    @Test
    public void taoAdmin_khongCheOVaNutDangNhap() {
        scenario = ActivityScenario.launch(new Intent(context, LoginActivity.class));
        waitVisible(R.string.tao_admin_tieu_de);
        type(R.id.edtTen, "admin1");
        type(R.id.edtMatKhau, MAT_KHAU);
        type(R.id.edtNhapLai, MAT_KHAU);
        scrollClick(R.id.btnDangNhap);
        checkKhongChe(R.id.tilTen, R.id.tilMatKhau, R.id.btnDangNhap);
    }

    private static void checkKhongChe(int... cacId) {
        // getResumed() phải gọi ở luồng test, không gọi được trong runOnMainSync.
        Activity manHinh = getResumed();
        waitUntil(() -> {
            View cauBao = findCauBao(manHinh);
            assertTrue(cauBao != null && cauBao.isShown());
        });
        SystemClock.sleep(400);
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            View cauBao = findCauBao(manHinh);
            Rect khung = new Rect();
            assertTrue(cauBao.getGlobalVisibleRect(khung));
            assertEquals("Câu báo phải nằm trọn trên màn", cauBao.getHeight(), khung.height());
            for (int id : cacId) {
                Rect nut = new Rect();
                boolean thay = manHinh.findViewById(id).getGlobalVisibleRect(nut);
                Log.i("CauBaoTest", "cau bao " + khung + ", "
                        + manHinh.getResources().getResourceEntryName(id) + " " + nut + " thay=" + thay);
                assertTrue("Nút hoặc ô phải đang thấy trên màn", thay);
                assertFalse("Câu báo đang che nút hoặc ô", Rect.intersects(khung, nut));
            }
        });
    }

    private static View findCauBao(Activity manHinh) {
        View v = manHinh.findViewById(com.google.android.material.R.id.snackbar_text);
        while (v != null && !(v instanceof Snackbar.SnackbarLayout)) {
            v = (View) v.getParent();
        }
        return v;
    }
}
