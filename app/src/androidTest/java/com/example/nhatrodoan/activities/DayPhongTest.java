package com.example.nhatrodoan.activities;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBackUnconditionally;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.pressBack;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isChecked;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.example.nhatrodoan.activities.ManHinhHelper.checkDisabled;
import static com.example.nhatrodoan.activities.ManHinhHelper.chooseItem;
import static com.example.nhatrodoan.activities.ManHinhHelper.closeAllScreens;
import static com.example.nhatrodoan.activities.ManHinhHelper.getResumed;
import static com.example.nhatrodoan.activities.ManHinhHelper.holdBackground;
import static com.example.nhatrodoan.activities.ManHinhHelper.inDialog;
import static com.example.nhatrodoan.activities.ManHinhHelper.recreateScreen;
import static com.example.nhatrodoan.activities.ManHinhHelper.resetRotation;
import static com.example.nhatrodoan.activities.ManHinhHelper.rotateBackToPortrait;
import static com.example.nhatrodoan.activities.ManHinhHelper.rotateToLandscape;
import static com.example.nhatrodoan.activities.ManHinhHelper.scrollClick;
import static com.example.nhatrodoan.activities.ManHinhHelper.scrollInList;
import static com.example.nhatrodoan.activities.ManHinhHelper.type;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitActivity;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitInDialog;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitText;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitUntil;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitVisible;
import static org.hamcrest.Matchers.allOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.View;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.matcher.ViewMatchers.Visibility;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.nhatrodoan.DuLieuMau;
import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.SessionManager;

import org.hamcrest.Matcher;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.CountDownLatch;

/**
 * Bấm thử MH03, MH04 trên máy ảo.
 * CẢNH BÁO: mỗi test xóa hết dữ liệu trong ứng dụng. Mọi dữ liệu ở đây là DỮ LIỆU MẪU.
 */
@RunWith(AndroidJUnit4.class)
public class DayPhongTest {

    private final Context context = ApplicationProvider.getApplicationContext();
    private final DuLieuMau mau = new DuLieuMau(context);
    private ActivityScenario<? extends Activity> scenario;

    @Before
    public void setUp() {
        mau.clearAll();
        mau.loginAs(TaiKhoan.VAI_TRO_CHU_TRO);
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
    public void tuTrangChinh_themDay_themPhong_loiNamDungO() {
        scenario = ActivityScenario.launch(new Intent(context, ChuTroMainActivity.class));
        waitVisible(R.string.chua_co_phong);
        scrollClick(R.id.btnDayPhong);
        waitActivity(PhongListActivity.class);
        waitVisible(R.string.chua_co_day);

        onView(withId(R.id.btnThemDay)).perform(click());
        inDialog(android.R.id.button1).perform(click());
        waitInDialog(R.string.loi_thieu_ten_day);
        saveDay("  Dãy A ");
        waitDay("Dãy A");
        waitVisible(R.string.day_chua_co_phong);

        onView(withId(R.id.btnThemDay)).perform(click());
        saveDay("dãy a");
        waitInDialog(R.string.loi_trung_ten_day);
        inDialog(android.R.id.button2).perform(click());

        clickDescription(R.string.them_phong_vao, "Dãy A");
        waitActivity(PhongDetailActivity.class);
        onView(withId(R.id.khoiPhongDaCo)).check(matches(withEffectiveVisibility(Visibility.GONE)));
        scrollClick(R.id.btnLuu);
        waitVisible(R.string.loi_thieu_ma_phong);
        type(R.id.edtMaPhong, " A01 ");
        scrollClick(R.id.btnLuu);
        waitVisible(R.string.loi_gia_phong);
        type(R.id.edtGia, "1800000000");
        scrollClick(R.id.btnLuu);
        waitVisible(R.string.loi_gia_phong_qua_lon);
        type(R.id.edtGia, "1800000");
        scrollClick(R.id.btnLuu);
        waitActivity(PhongListActivity.class);
        waitPhong("A01");
        waitUntil(() -> onView(allOf(withId(R.id.tvGia), withText("1.800.000đ"),
                withContentDescription("1.800.000đ/tháng"))).check(matches(isDisplayed())));
        assertEquals(1, mau.count("Phong", "maPhong = 'A01' AND giaNiemYet = 1800000 AND baoTri = 0"));

        clickDescription(R.string.them_phong_vao, "Dãy A");
        waitActivity(PhongDetailActivity.class);
        type(R.id.edtMaPhong, "a01");
        type(R.id.edtGia, "1800000");
        scrollClick(R.id.btnLuu);
        waitVisible(R.string.loi_trung_ma_phong);
    }

    @Test
    public void trangChinh_demPhongTheoTrangThai_quayLaiThiSoMoi() {
        mau.insertCase();
        scenario = ActivityScenario.launch(new Intent(context, ChuTroMainActivity.class));
        waitText(context.getString(R.string.con_phong_trong, 1));
        waitText(context.getString(R.string.dem_phong, 18, 1));

        // Kết thúc bảo trì A08 thì thành 2 phòng trống, không còn phòng bảo trì.
        onView(withId(R.id.theDayPhong)).perform(scrollTo(), click());
        waitActivity(PhongListActivity.class);
        openPhong("A08");
        scrollClick(R.id.btnBaoTri);
        waitVisible(R.string.bat_bao_tri);
        pressBackUnconditionally();
        waitActivity(PhongListActivity.class);
        pressBackUnconditionally();
        waitActivity(ChuTroMainActivity.class);
        waitText(context.getString(R.string.con_phong_trong, 2));
        waitText(context.getString(R.string.dem_phong_dang_thue, 18));
    }

    @Test
    public void s8_timVaLoc_quayLaiVaDungLaiVanGiuNguyen() {
        mau.insertCase();
        openList();
        waitPhong("A01");
        search("A05");
        waitOnly("A05", "A01");
        search("");
        onView(withId(R.id.chipTrong)).perform(click());
        waitOnly("A05", "A01");
        onView(withId(R.id.chipBaoTri)).perform(click());
        waitOnly("A08", "A05");

        // Phòng có hợp đồng quá ngày kết thúc vẫn là đang thuê.
        onView(withId(R.id.chipDangThue)).perform(click());
        search("A02");
        waitOnly("A02", "A01");

        onView(withId(R.id.chipTatCa)).perform(click());
        search("DÃY A");
        waitDay("Dãy A");
        waitUntil(() -> onView(allOf(withId(R.id.tvTenDay), withText("Dãy B"))).check(doesNotExist()));
        search("%");
        waitVisible(R.string.khong_tim_thay_phong);

        // Kết thúc bảo trì A08 rồi quay lại: bộ lọc giữ nguyên, danh sách đã mới.
        search("A0");
        onView(withId(R.id.chipBaoTri)).perform(click());
        waitOnly("A08", "A05");
        openPhong("A08");
        scrollClick(R.id.btnBaoTri);
        waitVisible(R.string.bat_bao_tri);
        pressBackUnconditionally();
        waitActivity(PhongListActivity.class);
        waitVisible(R.string.khong_tim_thay_phong);
        checkBoLoc("A0", R.id.chipBaoTri);

        recreateScreen();
        waitVisible(R.string.khong_tim_thay_phong);
        checkBoLoc("A0", R.id.chipBaoTri);
        onView(withId(R.id.chipTrong)).perform(click());
        waitPhong("A08");
        waitPhong("A05");
    }

    @Test
    public void s5_xoa_coRangBuocThiTuChoiKemLyDo_sachThiXoaDuoc() {
        long idDay = mau.insertDay("Dãy A");
        mau.insertDay("Dãy C");
        mau.insertHopDong(mau.insertPhong(idDay, "A01", 1_800_000), "2099-12-31", null);
        mau.insertHopDong(mau.insertPhong(idDay, "A02", 1_800_000), "2020-12-31", "KHACH_TRA_PHONG");
        mau.insertNguoiThue(mau.insertPhong(idDay, "A03", 1_800_000), "2020-06-30");
        mau.insertSuCo(mau.insertPhong(idDay, "A04", 1_800_000));
        mau.insertPhong(idDay, "A05", 1_800_000);
        openList();

        openPhong("A01");
        waitUntil(() -> onView(withId(R.id.tvKhongBaoTri)).perform(scrollTo())
                .check(matches(isDisplayed())));
        onView(withId(R.id.btnBaoTri)).check(matches(withEffectiveVisibility(Visibility.GONE)));
        checkXoaPhongBiTuChoi(R.string.loi_xoa_phong_co_hop_dong);
        openPhong("A02");
        checkXoaPhongBiTuChoi(R.string.loi_xoa_phong_co_hop_dong);
        openPhong("A03");
        checkXoaPhongBiTuChoi(R.string.loi_xoa_phong_co_nguoi_thue);
        openPhong("A04");
        checkXoaPhongBiTuChoi(R.string.loi_xoa_phong_co_su_co);

        clickDescription(R.string.xoa_day_ten, "Dãy A");
        inDialog(android.R.id.button1).perform(click());
        waitInDialog(R.string.loi_xoa_day_con_phong);
        inDialog(android.R.id.button2).perform(click());
        assertEquals(5, mau.count("Phong", null));
        assertEquals(2, mau.count("DayTro", null));

        openPhong("A05");
        scrollClick(R.id.btnXoa);
        inDialog(android.R.id.button2).perform(click());
        assertEquals("Bấm Hủy thì chưa xóa", 1, mau.count("Phong", "maPhong = 'A05'"));
        scrollClick(R.id.btnXoa);
        inDialog(android.R.id.button1).perform(click());
        waitActivity(PhongListActivity.class);
        waitUntil(() -> onView(maPhong("A05")).check(doesNotExist()));
        assertEquals(0, mau.count("Phong", "maPhong = 'A05'"));

        search("Dãy C");
        waitDay("Dãy C");
        clickDescription(R.string.xoa_day_ten, "Dãy C");
        inDialog(android.R.id.button1).perform(click());
        waitVisible(R.string.khong_tim_thay_phong);
        assertEquals(1, mau.count("DayTro", null));
    }

    @Test
    public void suaPhong_chuyenDay_dungLaiGiuChuDangSua() {
        long idA = mau.insertDay("Dãy A");
        long idB = mau.insertDay("Dãy B");
        mau.insertPhong(idA, "A01", 1_800_000);
        openList();
        openPhong("A01");
        waitUntil(() -> onView(withId(R.id.edtGia)).check(matches(withText("1800000"))));
        chooseDay("Dãy B");
        type(R.id.edtMaPhong, "B01");
        type(R.id.edtGia, "2200000");

        recreateScreen();
        waitUntil(() -> onView(withId(R.id.actDay)).check(matches(withText("Dãy B"))));
        onView(withId(R.id.edtMaPhong)).check(matches(withText("B01")));
        onView(withId(R.id.edtGia)).check(matches(withText("2200000")));
        waitText("2.200.000đ");
        // Dựng lại xong thì danh sách thả xuống vẫn phải đủ hai dãy.
        chooseDay("Dãy A");
        chooseDay("Dãy B");

        scrollClick(R.id.btnLuu);
        waitActivity(PhongListActivity.class);
        waitPhong("B01");
        assertEquals(1, mau.count("Phong", "maPhong = 'B01' AND giaNiemYet = 2200000 AND idDayTro = ?",
                String.valueOf(idB)));
    }

    @Test
    public void suaTenDay_dungLaiGiuChu_khongTuBaoTrung() {
        mau.insertDay("Dãy A");
        openList();
        clickDescription(R.string.sua_day_ten, "Dãy A");
        inDialog(R.id.edtTenDay).check(matches(withText("Dãy A")));
        inDialog(android.R.id.button1).perform(click());
        waitUntil(() -> onView(withId(R.id.edtTenDay)).check(doesNotExist()));

        clickDescription(R.string.sua_day_ten, "Dãy A");
        inDialog(R.id.edtTenDay).perform(replaceText("Dãy Hoa Mai"), closeSoftKeyboard());
        recreateScreen();
        waitUntil(() -> inDialog(R.id.edtTenDay).check(matches(withText("Dãy Hoa Mai"))));
        inDialog(android.R.id.button1).perform(click());
        waitDay("Dãy Hoa Mai");
        assertEquals(1, mau.count("DayTro", null));
    }

    @Test
    public void dangGhi_khoaMoiNut_chiGhiMotLan() {
        openList();
        waitVisible(R.string.chua_co_day);
        onView(withId(R.id.btnThemDay)).perform(click());
        inDialog(R.id.edtTenDay).perform(replaceText("Dãy A"), closeSoftKeyboard());
        CountDownLatch khoa = holdBackground();
        inDialog(android.R.id.button1).perform(click());
        inDialog(R.id.edtTenDay).perform(replaceText("Dãy khác"), closeSoftKeyboard());
        checkDialogBiKhoa();
        khoa.countDown();
        waitDay("Dãy A");
        assertEquals(1, mau.count("DayTro", null));

        clickDescription(R.string.them_phong_vao, "Dãy A");
        waitActivity(PhongDetailActivity.class);
        type(R.id.edtMaPhong, "A01");
        type(R.id.edtGia, "1800000");
        khoa = holdBackground();
        scrollClick(R.id.btnLuu);
        // Gõ tiếp trong lúc đang ghi không được làm nút sáng lại.
        type(R.id.edtGia, "1900000");
        checkDisabled(onView(withId(R.id.btnLuu)));
        onView(isRoot()).perform(pressBack());
        assertEquals(PhongDetailActivity.class, getResumed().getClass());
        khoa.countDown();
        waitActivity(PhongListActivity.class);
        assertEquals(1, mau.count("Phong", "giaNiemYet = 1800000"));
        assertEquals(1, mau.count("Phong", null));

        openPhong("A01");
        waitUntil(() -> onView(withId(R.id.btnBaoTri)).perform(scrollTo()).check(matches(isDisplayed())));
        khoa = holdBackground();
        scrollClick(R.id.btnBaoTri);
        checkDisabled(onView(withId(R.id.btnLuu)), onView(withId(R.id.btnBaoTri)),
                onView(withId(R.id.btnXoa)));
        khoa.countDown();
        waitVisible(R.string.tat_bao_tri);

        scrollClick(R.id.btnXoa);
        khoa = holdBackground();
        inDialog(android.R.id.button1).perform(click());
        checkDialogBiKhoa();
        khoa.countDown();
        waitActivity(PhongListActivity.class);
        waitUntil(() -> assertEquals(0, mau.count("Phong", null)));
    }

    // ----- Xoay máy đúng lúc đang ghi (M2-01) -----

    @Test
    public void xoayKhiDangThemPhong_luuXongVanDongForm() {
        mau.insertDay("Dãy A");
        openFormThemPhong("A01");
        CountDownLatch khoa = holdBackground();
        scrollClick(R.id.btnLuu);
        rotateToLandscape();
        khoa.countDown();
        waitActivity(PhongListActivity.class);
        assertEquals(1, mau.count("Phong", "maPhong = 'A01'"));
    }

    @Test
    public void xoayKhiDangThemPhong_loiThiGiuChuVaLoi() {
        mau.insertPhong(mau.insertDay("Dãy A"), "A01", 1_800_000);
        openFormThemPhong("a01");
        Activity truoc = getResumed();
        CountDownLatch khoa = holdBackground();
        scrollClick(R.id.btnLuu);
        rotateToLandscape();
        khoa.countDown();
        checkFormConChuVaLoi();
        rotateBackToPortrait();
        checkFormConChuVaLoi();
        assertSame("Xoay máy không được dựng lại màn hình", truoc, getResumed());
    }

    private static void checkFormConChuVaLoi() {
        waitVisible(R.string.loi_trung_ma_phong);
        onView(withId(R.id.edtMaPhong)).check(matches(withText("a01")));
        onView(withId(R.id.edtGia)).check(matches(withText("1800000")));
    }

    @Test
    public void xoayKhiDangThemDay_luuXongVanDongHop() {
        openList();
        waitVisible(R.string.chua_co_day);
        onView(withId(R.id.btnThemDay)).perform(click());
        inDialog(R.id.edtTenDay).perform(replaceText("Dãy A"), closeSoftKeyboard());
        CountDownLatch khoa = holdBackground();
        inDialog(android.R.id.button1).perform(click());
        rotateToLandscape();
        khoa.countDown();
        waitVisible(R.string.da_them_day);
        waitUntil(() -> assertEquals(1, mau.count("DayTro", null)));
        waitUntil(() -> onView(withId(R.id.edtTenDay)).check(doesNotExist()));
        waitUntil(() -> onView(allOf(withId(R.id.tvTenDay), withText("Dãy A")))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE))));
    }

    @Test
    public void xoayKhiDangXoaPhong_khongDungLaiManHinh() {
        mau.insertPhong(mau.insertDay("Dãy A"), "A01", 1_800_000);
        openList();
        openPhong("A01");
        scrollClick(R.id.btnXoa);
        Activity truoc = getResumed();
        CountDownLatch khoa = holdBackground();
        inDialog(android.R.id.button1).perform(click());
        rotateToLandscape();
        assertSame("Xoay máy không được dựng lại màn hình", truoc, getResumed());
        khoa.countDown();
        waitActivity(PhongListActivity.class);
        assertEquals(0, mau.count("Phong", null));
    }

    @Test
    public void khongPhaiChuTro_khongMoDuocManHinh() {
        mau.loginAs(TaiKhoan.VAI_TRO_ADMIN);
        scenario = ActivityScenario.launch(new Intent(context, PhongListActivity.class));
        waitActivity(LoginActivity.class);
    }

    // ----- Hàm phụ -----

    private void openList() {
        scenario = ActivityScenario.launch(new Intent(context, PhongListActivity.class));
    }

    /** Mở form thêm phòng ở dãy đầu tiên, điền sẵn mã và giá đúng. */
    private void openFormThemPhong(String ma) {
        openList();
        clickDescription(R.string.them_phong_vao, "Dãy A");
        waitActivity(PhongDetailActivity.class);
        type(R.id.edtMaPhong, ma);
        type(R.id.edtGia, "1800000");
    }

    private void openPhong(String ma) {
        waitUntil(() -> onView(maPhong(ma)).perform(scrollInList(), click()));
        waitActivity(PhongDetailActivity.class);
        waitText(context.getString(R.string.phong_ma, ma));
    }

    private static void search(String tuKhoa) {
        onView(withId(R.id.edtTuKhoa)).perform(replaceText(tuKhoa), closeSoftKeyboard());
    }

    /** Mã phòng ở dòng danh sách, không lẫn với chữ đang gõ trong ô tìm. */
    private static Matcher<View> maPhong(String ma) {
        return allOf(withId(R.id.tvMaPhong), withText(ma));
    }

    private static void waitPhong(String ma) {
        waitUntil(() -> onView(maPhong(ma)).check(matches(isDisplayed())));
    }

    private static void waitOnly(String maHien, String maAn) {
        waitUntil(() -> onView(maPhong(maAn)).check(doesNotExist()));
        waitPhong(maHien);
    }

    private static void waitDay(String ten) {
        waitUntil(() -> onView(allOf(withId(R.id.tvTenDay), withText(ten))).check(matches(isDisplayed())));
    }

    private void clickDescription(int idChuoi, String ten) {
        String moTa = context.getString(idChuoi, ten);
        waitUntil(() -> onView(withContentDescription(moTa)).perform(scrollInList(), click()));
    }

    private static void saveDay(String ten) {
        inDialog(R.id.edtTenDay).perform(replaceText(ten), closeSoftKeyboard());
        inDialog(android.R.id.button1).perform(click());
    }

    private static void chooseDay(String ten) {
        chooseItem(onView(withId(R.id.actDay)), ten);
        onView(withId(R.id.actDay)).check(matches(withText(ten)));
    }

    private static void checkBoLoc(String tuKhoa, int idChip) {
        onView(withId(R.id.edtTuKhoa)).check(matches(withText(tuKhoa)));
        onView(withId(idChip)).check(matches(isChecked()));
    }

    private static void checkXoaPhongBiTuChoi(int idLyDo) {
        scrollClick(R.id.btnXoa);
        inDialog(android.R.id.button1).perform(click());
        waitInDialog(idLyDo);
        inDialog(android.R.id.button1).check(matches(withEffectiveVisibility(Visibility.GONE)));
        inDialog(android.R.id.button2).perform(click());
        pressBackUnconditionally();
        waitActivity(PhongListActivity.class);
    }

    private static void checkDialogBiKhoa() {
        checkDisabled(inDialog(android.R.id.button1), inDialog(android.R.id.button2));
        onView(isRoot()).inRoot(isDialog()).perform(pressBack());
        inDialog(android.R.id.button1).check(matches(isDisplayed()));
    }
}
