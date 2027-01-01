package com.example.nhatrodoan.activities;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBackUnconditionally;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.pressBack;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isCompletelyDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.example.nhatrodoan.activities.ManHinhHelper.checkDisabled;
import static com.example.nhatrodoan.activities.ManHinhHelper.chooseDate;
import static com.example.nhatrodoan.activities.ManHinhHelper.chooseItem;
import static com.example.nhatrodoan.activities.ManHinhHelper.closeAllScreens;
import static com.example.nhatrodoan.activities.ManHinhHelper.getResumed;
import static com.example.nhatrodoan.activities.ManHinhHelper.holdBackground;
import static com.example.nhatrodoan.activities.ManHinhHelper.inDialog;
import static com.example.nhatrodoan.activities.ManHinhHelper.moveCalendar;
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
import androidx.test.platform.app.InstrumentationRegistry;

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
 * Bấm thử MH05, MH06 trên máy ảo.
 * CẢNH BÁO: mỗi test xóa hết dữ liệu trong ứng dụng. Mọi tên, số điện thoại ở đây là DỮ LIỆU MẪU.
 */
@RunWith(AndroidJUnit4.class)
public class NguoiThueTest {

    private final Context context = ApplicationProvider.getApplicationContext();
    private final DuLieuMau mau = new DuLieuMau(context);
    private ActivityScenario<? extends Activity> scenario;
    private long idB01;

    @Before
    public void setUp() {
        mau.clearAll();
        mau.loginAs(TaiKhoan.VAI_TRO_CHU_TRO);
        long idDay = mau.insertDay("Dãy B");
        idB01 = mau.insertPhong(idDay, "B01", 2_200_000);
        mau.insertPhong(idDay, "B02", 2_200_000);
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
    public void tuTrangChinh_themNguoi_loiNamDungO() {
        scenario = ActivityScenario.launch(new Intent(context, ChuTroMainActivity.class));
        scrollClick(R.id.btnNguoiThue);
        waitActivity(NguoiThueListActivity.class);
        waitVisible(R.string.chua_co_nguoi_thue);
        onView(withId(R.id.btnThem)).perform(click());
        waitActivity(NguoiThueDetailActivity.class);
        onView(withId(R.id.btnXoa)).check(matches(withEffectiveVisibility(Visibility.GONE)));

        saveAndWaitError(R.string.loi_thieu_ho_ten);
        type(R.id.edtHoTen, " Mẫu An ");
        saveAndWaitError(R.string.loi_thieu_so_dien_thoai);
        // Ô này chỉ nhận chữ số và dấu +, khoảng trắng bị bỏ ngay khi gõ. Phải gõ thật vì replaceText không qua bộ lọc.
        onView(withId(R.id.edtSoDienThoai))
                .perform(scrollTo(), click(), typeText("0900 000 001"), closeSoftKeyboard());
        onView(withId(R.id.edtSoDienThoai)).check(matches(withText("0900000001")));
        saveAndWaitError(R.string.loi_thieu_so_giay_to);
        type(R.id.edtSoGiayTo, "MAU-1");
        saveAndWaitError(R.string.loi_thieu_phong);
        choosePhong("B01, Dãy B");
        saveAndWaitError(R.string.loi_thieu_ngay_vao);
        chooseDate(R.id.edtNgayVao, 2026, 10, 5);
        onView(withId(R.id.edtNgayVao)).check(matches(withText("05/10/2026")));
        chooseDate(R.id.edtNgayRoi, 2026, 10, 4);
        saveAndWaitError(R.string.loi_ngay_roi_truoc_ngay_vao);
        chooseDate(R.id.edtNgayRoi, 2099, 12, 31);
        saveAndWaitError(R.string.loi_ngay_roi_sau_hom_nay);

        onView(withId(R.id.edtNgayRoi)).perform(scrollTo(), click());
        inDialog(android.R.id.button3).perform(click());
        onView(withId(R.id.edtNgayRoi)).check(matches(withText("")));
        scrollClick(R.id.btnLuu);
        waitActivity(NguoiThueListActivity.class);
        waitNguoi("Mẫu An");
        waitText("Phòng B01, 0900000001");
        waitText("Ở từ 05/10/2026");
        waitText(context.getString(R.string.nhom_dang_o, 1));
        assertEquals(1, mau.count("NguoiThue", "hoTen = 'Mẫu An' AND soDienThoai = '0900000001' "
                + "AND soGiayTo = 'MAU-1' AND ngayVao = '2026-10-05' AND ngayRoi IS NULL AND idPhong = ?",
                String.valueOf(idB01)));
    }

    @Test
    public void chuaCoPhong_baoPhaiThemPhongTruoc() {
        mau.clearAll();
        openList();
        onView(withId(R.id.btnThem)).perform(click());
        waitActivity(NguoiThueDetailActivity.class);
        waitVisible(R.string.loi_chua_co_phong);
    }

    @Test
    public void s9_timTheoPhongVaSoDienThoai_dungNhom_quayLaiVanGiuTuKhoa() {
        mau.insertNguoiThue(idB01, "Mẫu Đang Ở", "0900000001", null);
        mau.insertNguoiThue(idB01, "Mẫu Đã Rời", "0900000002", "2020-06-30");
        mau.insertNguoiThue(mau.getIdPhong("B02"), "Mẫu Khác", "0900000003", null);
        openList();
        waitText(context.getString(R.string.nhom_dang_o, 2));

        search("B01");
        waitText(context.getString(R.string.nhom_dang_o, 1));
        waitText(context.getString(R.string.nhom_da_roi, 1));
        waitNguoi("Mẫu Đang Ở");
        waitNguoi("Mẫu Đã Rời");
        waitText("Ở từ 01/01/2020 đến 30/06/2020");
        onView(nguoi("Mẫu Khác")).check(doesNotExist());

        search("0900000001");
        waitUntil(() -> onView(nguoi("Mẫu Đã Rời")).check(doesNotExist()));
        waitNguoi("Mẫu Đang Ở");
        openNguoi("Mẫu Đang Ở");
        pressBackUnconditionally();
        waitActivity(NguoiThueListActivity.class);
        onView(withId(R.id.edtTuKhoa)).check(matches(withText("0900000001")));
        recreateScreen();
        waitNguoi("Mẫu Đang Ở");
        onView(nguoi("Mẫu Đã Rời")).check(doesNotExist());

        search("%");
        waitVisible(R.string.khong_tim_thay_nguoi_thue);
    }

    /** Trọn luồng S3 bằng thao tác trên màn hình: bị chặn, sang hợp đồng đổi người đại diện, quay lại ghi được. */
    @Test
    public void s3_dangDungTen_khongGhiNgayRoi_doiNguoiDaiDienXongThiDuoc() {
        long daiDien = mau.insertNguoiThue(idB01, "Mẫu Đại Diện", "0900000001", null);
        long oGhep = mau.insertNguoiThue(idB01, "Mẫu Ở Ghép", "0900000002", null);
        long idHopDong = mau.insertHopDong(idB01, daiDien, "2099-12-31", null);
        openList();
        openNguoi("Mẫu Đại Diện");
        chooseDate(R.id.edtNgayRoi, 2026, 12, 31);
        saveAndWaitError(R.string.loi_roi_khi_dang_dung_ten);

        onView(withId(R.id.edtNgayRoi)).perform(scrollTo(), click());
        inDialog(android.R.id.button3).perform(click());
        choosePhong("B02, Dãy B");
        saveAndWaitError(R.string.loi_chuyen_phong_khi_dang_dung_ten);
        assertEquals(2, mau.count("NguoiThue", "ngayRoi IS NULL AND idPhong = ?", String.valueOf(idB01)));


        Activity hoSo = getResumed();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(
                () -> hoSo.startActivity(HopDongDetailActivity.newIntentXem(hoSo, idHopDong)));
        waitActivity(HopDongDetailActivity.class);
        scrollClick(R.id.btnDoiNguoi);
        waitUntil(() -> inDialog(android.R.id.button1).check(matches(isEnabled())));
        chooseItem(inDialog(R.id.actNguoiDaiDien), "Mẫu Ở Ghép");
        inDialog(android.R.id.button1).perform(click());
        waitText(context.getString(R.string.da_doi_nguoi_dai_dien, "Mẫu Ở Ghép"));
        assertEquals(1, mau.count("HopDong", "idNguoiDaiDien = ?", String.valueOf(oGhep)));
        pressBackUnconditionally();
        waitActivity(NguoiThueDetailActivity.class);

        choosePhong("B01, Dãy B");
        chooseDate(R.id.edtNgayRoi, 2026, 12, 31);
        scrollClick(R.id.btnLuu);
        waitActivity(NguoiThueListActivity.class);
        waitText(context.getString(R.string.nhom_da_roi, 1));
        assertEquals(1, mau.count("NguoiThue", "ngayRoi = '2026-12-31'"));
        assertEquals("Hợp đồng giữ nguyên", 1, mau.count("HopDong", "lyDoKetThuc IS NULL"));
    }

    @Test
    public void fr11_1_xoa_coRangBuocThiTuChoiKemLyDo_sachThiXoaDuoc() {
        mau.insertHopDong(idB01, mau.insertNguoiThue(idB01, "Mẫu Hợp Đồng", "1", "2020-12-31"),
                "2020-12-31", "KHACH_TRA_PHONG");
        mau.insertTaiKhoan("thue1", TaiKhoan.VAI_TRO_NGUOI_THUE,
                mau.insertNguoiThue(idB01, "Mẫu Tài Khoản", "2", null));
        mau.insertSuCo(idB01, mau.insertTaiKhoan("thue2", TaiKhoan.VAI_TRO_NGUOI_THUE,
                mau.insertNguoiThue(idB01, "Mẫu Sự Cố", "3", null)));
        mau.insertNguoiThue(idB01, "Mẫu Sạch", "4", null);
        openList();
        openNguoi("Mẫu Hợp Đồng");
        checkXoaBiTuChoi(R.string.loi_xoa_nguoi_thue_co_hop_dong);
        openNguoi("Mẫu Tài Khoản");
        checkXoaBiTuChoi(R.string.loi_xoa_nguoi_thue_co_tai_khoan);
        openNguoi("Mẫu Sự Cố");
        checkXoaBiTuChoi(R.string.loi_xoa_nguoi_thue_co_su_co);
        assertEquals(4, mau.count("NguoiThue", null));

        openNguoi("Mẫu Sạch");
        scrollClick(R.id.btnXoa);
        inDialog(android.R.id.button2).perform(click());
        assertEquals("Bấm Hủy thì chưa xóa", 4, mau.count("NguoiThue", null));
        scrollClick(R.id.btnXoa);
        inDialog(android.R.id.button1).perform(click());
        waitActivity(NguoiThueListActivity.class);
        waitUntil(() -> onView(nguoi("Mẫu Sạch")).check(doesNotExist()));
        assertEquals(3, mau.count("NguoiThue", null));
    }

    @Test
    public void dungLaiManHinh_giuChu_phong_haiNgay() {
        mau.insertNguoiThue(idB01, "Mẫu An", "0900000001", null);
        openList();
        openNguoi("Mẫu An");
        type(R.id.edtHoTen, "Mẫu Bình");
        choosePhong("B02, Dãy B");
        chooseDate(R.id.edtNgayVao, 2026, 2, 3);
        chooseDate(R.id.edtNgayRoi, 2026, 3, 4);

        recreateScreen();
        waitUntil(() -> onView(withId(R.id.actPhong)).check(matches(withText("B02, Dãy B"))));
        onView(withId(R.id.edtHoTen)).check(matches(withText("Mẫu Bình")));
        onView(withId(R.id.edtNgayVao)).check(matches(withText("03/02/2026")));
        onView(withId(R.id.edtNgayRoi)).check(matches(withText("04/03/2026")));
        scrollClick(R.id.btnLuu);
        waitActivity(NguoiThueListActivity.class);
        assertEquals(1, mau.count("NguoiThue", "hoTen = 'Mẫu Bình' AND ngayVao = '2026-02-03' "
                + "AND ngayRoi = '2026-03-04' AND idPhong = ?", String.valueOf(mau.getIdPhong("B02"))));
    }

    // ----- Đang ghi, xoay máy -----

    @Test
    public void xoayKhiDangLuu_khoaNut_chiGhiMotLan_luuXongDongForm() {
        openFormDaDien("Mẫu An");
        Activity truoc = getResumed();
        CountDownLatch khoa = holdBackground();
        scrollClick(R.id.btnLuu);
        type(R.id.edtHoTen, "Mẫu Gõ Thêm");
        checkDisabled(onView(withId(R.id.btnLuu)));
        onView(isRoot()).perform(pressBack());
        rotateToLandscape();
        assertSame("Xoay máy không được dựng lại màn hình", truoc, getResumed());
        khoa.countDown();
        waitActivity(NguoiThueListActivity.class);
        waitUntil(() -> assertEquals(1, mau.count("NguoiThue", "hoTen = 'Mẫu An'")));
        assertEquals(1, mau.count("NguoiThue", null));
    }

    @Test
    public void xoayKhiDangLuu_loiThiGiuChuVaLoi() {
        openFormDaDien("Mẫu An");
        chooseDate(R.id.edtNgayRoi, 2026, 1, 1);
        CountDownLatch khoa = holdBackground();
        scrollClick(R.id.btnLuu);
        rotateToLandscape();
        khoa.countDown();
        waitVisible(R.string.loi_ngay_roi_truoc_ngay_vao);
        rotateBackToPortrait();
        waitVisible(R.string.loi_ngay_roi_truoc_ngay_vao);
        onView(withId(R.id.edtHoTen)).check(matches(withText("Mẫu An")));
        onView(withId(R.id.edtNgayRoi)).check(matches(withText("01/01/2026")));
        assertEquals(0, mau.count("NguoiThue", null));
    }

    @Test
    public void xoayKhiDangXoa_xoaXongVeDanhSach() {
        mau.insertNguoiThue(idB01, "Mẫu An", "0900000001", null);
        openList();
        openNguoi("Mẫu An");
        scrollClick(R.id.btnXoa);
        CountDownLatch khoa = holdBackground();
        inDialog(android.R.id.button1).perform(click());
        rotateToLandscape();
        khoa.countDown();
        waitActivity(NguoiThueListActivity.class);
        assertEquals(0, mau.count("NguoiThue", null));
    }

    @Test
    public void xoayKhiDangMoLich_giuNgayDangChonDo() {
        openFormDaDien("Mẫu An");
        onView(withId(R.id.edtNgayRoi)).perform(scrollTo(), click());
        moveCalendar(2026, 11, 20);
        rotateToLandscape();
        waitUntil(() -> inDialog(android.R.id.button1).perform(click()));
        waitUntil(() -> onView(withId(R.id.edtNgayRoi)).check(matches(withText("20/11/2026"))));
        onView(withId(R.id.edtHoTen)).check(matches(withText("Mẫu An")));
        onView(withId(R.id.edtNgayVao)).check(matches(withText("05/10/2026")));
    }

    // ----- Phân quyền -----

    @Test
    public void khongPhaiChuTro_khongMoDuocHaiManHinh() {
        mau.loginAs(TaiKhoan.VAI_TRO_ADMIN);
        openList();
        waitActivity(LoginActivity.class);
        closeAllScreens();
        mau.loginAs(TaiKhoan.VAI_TRO_NGUOI_THUE);
        scenario = ActivityScenario.launch(NguoiThueDetailActivity.newIntentXem(context, 1));
        waitActivity(LoginActivity.class);
    }

    // ----- Hàm phụ -----

    private void openList() {
        scenario = ActivityScenario.launch(new Intent(context, NguoiThueListActivity.class));
    }

    /** Form thêm người đã điền đủ và đúng, ngày vào 05/10/2026. */
    private void openFormDaDien(String ten) {
        openList();
        onView(withId(R.id.btnThem)).perform(click());
        waitActivity(NguoiThueDetailActivity.class);
        type(R.id.edtHoTen, ten);
        type(R.id.edtSoDienThoai, "0900000001");
        type(R.id.edtSoGiayTo, "MAU-1");
        choosePhong("B01, Dãy B");
        chooseDate(R.id.edtNgayVao, 2026, 10, 5);
    }

    private void openNguoi(String ten) {
        waitUntil(() -> onView(nguoi(ten)).perform(scrollInList(), click()));
        waitActivity(NguoiThueDetailActivity.class);
        waitUntil(() -> onView(withId(R.id.edtHoTen)).check(matches(withText(ten))));
        waitUntil(() -> onView(withId(R.id.btnXoa))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE))));
    }

    private static void search(String tuKhoa) {
        onView(withId(R.id.edtTuKhoa)).perform(replaceText(tuKhoa), closeSoftKeyboard());
    }

    /** Tên ở dòng danh sách. */
    private static Matcher<View> nguoi(String ten) {
        return allOf(withId(R.id.tvHoTen), withText(ten));
    }

    private static void waitNguoi(String ten) {
        waitUntil(() -> onView(nguoi(ten)).check(matches(isDisplayed())));
    }

    /** Ô chọn phòng nạp xong thì nút Lưu mới sáng. */
    private static void choosePhong(String chu) {
        waitUntil(() -> onView(withId(R.id.btnLuu)).check(matches(isEnabled())));
        chooseItem(onView(withId(R.id.actPhong)), chu);
        onView(withId(R.id.actPhong)).check(matches(withText(chu)));
    }

    /** Câu lỗi phải nhìn thấy trọn ngay trên màn hình, không phải tự cuộn đi tìm. */
    private static void saveAndWaitError(int idLoi) {
        scrollClick(R.id.btnLuu);
        waitUntil(() -> onView(withText(idLoi)).check(matches(isCompletelyDisplayed())));
    }

    private static void checkXoaBiTuChoi(int idLyDo) {
        scrollClick(R.id.btnXoa);
        inDialog(android.R.id.button1).perform(click());
        waitInDialog(idLyDo);
        inDialog(android.R.id.button1).check(matches(withEffectiveVisibility(Visibility.GONE)));
        inDialog(android.R.id.button2).perform(click());
        pressBackUnconditionally();
        waitActivity(NguoiThueListActivity.class);
    }
}
