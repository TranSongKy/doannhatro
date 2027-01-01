package com.example.nhatrodoan.activities;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isCompletelyDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.example.nhatrodoan.DuLieuMau.thangTruoc;
import static com.example.nhatrodoan.activities.ManHinhHelper.checkDisabled;
import static com.example.nhatrodoan.activities.ManHinhHelper.chooseVisibleItem;
import static com.example.nhatrodoan.activities.ManHinhHelper.closeAllScreens;
import static com.example.nhatrodoan.activities.ManHinhHelper.getResumed;
import static com.example.nhatrodoan.activities.ManHinhHelper.holdBackground;
import static com.example.nhatrodoan.activities.ManHinhHelper.inDialog;
import static com.example.nhatrodoan.activities.ManHinhHelper.recreateScreen;
import static com.example.nhatrodoan.activities.ManHinhHelper.resetRotation;
import static com.example.nhatrodoan.activities.ManHinhHelper.rotateToLandscape;
import static com.example.nhatrodoan.activities.ManHinhHelper.scrollClick;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitActivity;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitInDialog;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitText;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitUntil;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitVisible;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.widget.AutoCompleteTextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.matcher.ViewMatchers.Visibility;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.nhatrodoan.DuLieuMau;
import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.HoaDonManager;
import com.example.nhatrodoan.utils.SessionManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.CountDownLatch;

/**
 * Bấm thử MH09 Chốt điện nước và phần nhắc ở trang chính (FR35, FR38, FR105.1).
 * CẢNH BÁO: mỗi test xóa hết dữ liệu trong ứng dụng. Mọi tên, chỉ số ở đây là DỮ LIỆU MẪU.
 */
@RunWith(AndroidJUnit4.class)
public class ChotDienNuocTest {

    private final Context context = ApplicationProvider.getApplicationContext();
    private final DuLieuMau mau = new DuLieuMau(context);
    private ActivityScenario<? extends Activity> scenario;
    private long idDay;
    /** Phòng B01, hợp đồng từ 2 tháng trước, số lúc nhận phòng 1250 và 310. */
    private long idB01;

    @Before
    public void setUp() {
        mau.clearAll();
        mau.loginAs(TaiKhoan.VAI_TRO_CHU_TRO);
        idDay = mau.insertDay("Dãy B");
        idB01 = mau.insertHopDongTuThang(mau.insertPhong(idDay, "B01", 2_200_000), thangTruoc(2));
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

    /** FR35, FR35.1, FR35.2, FR35.3: từ lúc vào màn tới lúc chốt xong hai tháng. */
    @Test
    public void chotHaiThangLienTiep_tuLaySoCu_chanSoNho() {
        openManChot(null);
        // Mở sẵn tháng trước, mà tháng trước nữa chưa chốt nên phải quay về chốt tháng đó.
        waitKy(1);
        clickDong(text(R.string.can_chot_ky_truoc, ten(2)));
        waitKy(2);
        clickDong(text(R.string.chi_so_cu, 1250, 310));
        waitDialog(text(R.string.chot_phong_thang, "B01", ten(2)));
        checkTrongHop(text(R.string.so_cu, 1250));
        type(R.id.edtChiSoDien, "1342");
        checkTrongHop(text(R.string.so_cu_da_dung_dien, 1250, 92));
        save();
        waitInDialog(R.string.loi_chi_so_nuoc);
        type(R.id.edtChiSoNuoc, "309");
        save();
        waitDialog(text(R.string.loi_chi_so_nho_hon, 310));
        assertEquals("Còn ô sai thì chưa lưu", 0, mau.count("ChiSoDienNuoc", null));
        type(R.id.edtChiSoNuoc, "318");
        save();
        waitText(text(R.string.da_chot, "B01", ten(2)));
        waitText(text(R.string.nhom_da_chot, 1));
        waitText(text(R.string.dien_da_dung, 1250, 1342, 92));
        waitText(text(R.string.nuoc_da_dung, 310, 318, 8));

        chooseKy(1);
        clickDong(text(R.string.chi_so_cu, 1342, 318));
        type(R.id.edtChiSoDien, "1342");
        type(R.id.edtChiSoNuoc, "99999999");
        save();
        waitText(text(R.string.dien_da_dung, 1342, 1342, 0));
        assertEquals(1, count(2, 1342, 318));
        assertEquals(1, count(1, 1342, 99999999));
        assertEquals("Chốt mới không ghi nhật ký", 0, mau.count("NhatKyHoatDong", null));
    }

    /** FR38, FR35.3: sửa kỳ trước không được vượt số của kỳ sau, sửa xong kỳ sau đổi số cũ. */
    @Test
    public void suaKyGiua_chanVuotKySau_kySauDoiSoCu() {
        mau.insertChiSo(idB01, thangTruoc(2), 1432, 318);
        mau.insertChiSo(idB01, thangTruoc(1), 1500, 330);
        openManChot(thangTruoc(2));
        clickDong(text(R.string.dien_da_dung, 1250, 1432, 182));
        inDialog(R.id.edtChiSoDien).check(matches(withText("1432")));
        type(R.id.edtChiSoDien, "1501");
        save();
        waitDialog(text(R.string.loi_chi_so_vuot_ky_sau, 1500, ten(1)));
        type(R.id.edtChiSoDien, "1342");
        save();
        waitText(text(R.string.da_sua_chi_so, "B01", ten(2)));
        assertEquals(1, count(2, 1342, 318));
        assertEquals(1, mau.count("NhatKyHoatDong", "hanhDong = 'Sửa chỉ số'"));
        chooseKy(1);
        waitText(text(R.string.dien_da_dung, 1342, 1500, 158));
    }

    /** FR38.3, FR32.1: sửa số của tháng đã lập hóa đơn thì hóa đơn tính lại, vẫn theo đơn giá lúc lập. */
    @Test
    public void suaKyDaLapHoaDon_tinhLaiTien_khongTheoGiaMoi() {
        mau.insertBangGiaCase();
        mau.insertChiSo(idB01, thangTruoc(2), 1342, 318);
        new HoaDonManager(context).insertTheoKy(idB01, thangTruoc(2), null);
        mau.updateGiaDien(5000);
        openManChot(thangTruoc(2));
        clickDong(text(R.string.dien_da_dung, 1250, 1342, 92));
        type(R.id.edtChiSoDien, "1350");
        save();
        waitText(text(R.string.kem_tinh_lai_hoa_don, text(R.string.da_sua_chi_so, "B01", ten(2))));
        assertEquals("100 kWh × 2.091đ", 1, mau.count("ChiTietHoaDon",
                "loaiKhoan = 'DIEN' AND chiSoCu = 1250 AND chiSoMoi = 1350 AND donGia = 2091 AND thanhTien = 209100"));
    }

    /** M7-01: sửa số lúc nhận phòng thì hộp của tháng mở lại ngay, nên câu báo phải nằm trong hộp đó. */
    @Test
    public void suaSoLucNhanPhong_baoTinhLaiHoaDonNgayTrongHop() {
        mau.insertBangGiaCase();
        mau.insertChiSo(idB01, thangTruoc(2), 1342, 318);
        new HoaDonManager(context).insertTheoKy(idB01, thangTruoc(2), null);
        openManChot(thangTruoc(2));
        clickDong(text(R.string.dien_da_dung, 1250, 1342, 92));
        clickSuaLucNhanPhong();
        type(R.id.edtChiSoDien, "1242");
        save();
        String cauBao = text(R.string.kem_tinh_lai_hoa_don, text(R.string.da_sua_so_luc_nhan_phong, "B01"));
        waitDialog(cauBao);
        inDialog(R.id.tvCauBao).check(matches(isCompletelyDisplayed()));
        recreateScreen();
        waitDialog(cauBao);
        assertEquals("100 kWh × 2.091đ", 1, mau.count("ChiTietHoaDon",
                "loaiKhoan = 'DIEN' AND chiSoCu = 1242 AND thanhTien = 209100"));
    }

    /** FR38.1, FR38.2: số đã nằm trong hóa đơn của tháng sau thì không sửa được nữa. */
    @Test
    public void soDaLenHaiHoaDon_khongSuaDuoc() {
        mau.insertBangGiaCase();
        mau.insertChiSo(idB01, thangTruoc(2), 1342, 318);
        mau.insertChiSo(idB01, thangTruoc(1), 1400, 325);
        HoaDonManager manager = new HoaDonManager(context);
        manager.insertTheoKy(idB01, thangTruoc(2), null);
        manager.insertTheoKy(idB01, thangTruoc(1), null);
        openManChot(thangTruoc(2));
        clickDong(text(R.string.dien_da_dung, 1250, 1342, 92));
        type(R.id.edtChiSoDien, "1350");
        save();
        waitDialog(text(R.string.loi_chi_so_da_thanh_so_cu, ten(1)));
        clickSuaLucNhanPhong();
        type(R.id.edtChiSoDien, "1200");
        save();
        waitInDialog(R.string.loi_so_nhan_phong_da_dung);
        assertEquals(1, count(2, 1342, 318));
        assertEquals(1, mau.count("HopDong", "chiSoDienBanDau = 1250"));
    }

    /** FR38.2: chỉ kỳ đầu mới có nút sửa số lúc nhận phòng. */
    @Test
    public void suaSoLucNhanPhong_kyDauDoiSoCu() {
        mau.insertChiSo(idB01, thangTruoc(2), 1400, 318);
        mau.insertChiSo(idB01, thangTruoc(1), 1500, 330);
        openManChot(thangTruoc(2));
        clickDong(text(R.string.dien_da_dung, 1250, 1400, 150));
        inDialog(R.id.btnSuaBanDau).perform(scrollTo(), click());
        waitDialog(text(R.string.sua_luc_nhan_phong, "B01"));
        inDialog(R.id.edtChiSoDien).check(matches(withText("1250")));
        type(R.id.edtChiSoDien, "1401");
        save();
        waitDialog(text(R.string.loi_chi_so_vuot_ky_sau, 1400, ten(2)));
        type(R.id.edtChiSoDien, "1350");
        save();
        // Lưu xong quay lại hộp của tháng đó, số cũ đã đổi theo.
        waitDialog(text(R.string.so_cu_da_dung_dien, 1350, 50));
        inDialog(R.id.edtChiSoDien).check(matches(withText("1400")));
        inDialog(android.R.id.button2).perform(click());
        waitText(text(R.string.dien_da_dung, 1350, 1400, 50));
        assertEquals(1, mau.count("HopDong", "chiSoDienBanDau = 1350 AND chiSoNuocBanDau = 310"));
        assertEquals(1, mau.count("NhatKyHoatDong", "doiTuong = 'Phòng B01, lúc nhận phòng'"));

        chooseKy(1);
        clickDong(text(R.string.dien_da_dung, 1400, 1500, 100));
        inDialog(R.id.btnSuaBanDau).check(matches(withEffectiveVisibility(Visibility.GONE)));
    }

    /** M6-04: đang gõ dở mà sang sửa số lúc nhận phòng thì quay lại số đang gõ vẫn còn. */
    @Test
    public void suaSoLucNhanPhong_khongMatSoDangGo() {
        openManChot(thangTruoc(2));
        clickDong(text(R.string.chi_so_cu, 1250, 310));
        type(R.id.edtChiSoDien, "1342");
        type(R.id.edtChiSoNuoc, "318");
        clickSuaLucNhanPhong();
        inDialog(android.R.id.button2).perform(click());
        checkDangGo("1342", "318");

        clickSuaLucNhanPhong();
        Espresso.pressBack();
        checkDangGo("1342", "318");

        clickSuaLucNhanPhong();
        type(R.id.edtChiSoDien, "1260");
        recreateScreen();
        waitDialog(text(R.string.sua_luc_nhan_phong, "B01"));
        save();
        checkDangGo("1342", "318");
        checkTrongHop(text(R.string.so_cu_da_dung_dien, 1260, 82));
        save();
        waitText(text(R.string.dien_da_dung, 1260, 1342, 82));
        assertEquals(1, count(2, 1342, 318));
    }

    private void clickSuaLucNhanPhong() {
        inDialog(R.id.btnSuaBanDau).perform(scrollTo(), click());
        waitDialog(text(R.string.sua_luc_nhan_phong, "B01"));
    }

    private void checkDangGo(String dien, String nuoc) {
        waitDialog(text(R.string.chot_phong_thang, "B01", ten(2)));
        inDialog(R.id.edtChiSoDien).check(matches(withText(dien)));
        inDialog(R.id.edtChiSoNuoc).check(matches(withText(nuoc)));
    }

    /** FR35.1: tháng nào hiện đúng phòng có hợp đồng trong tháng đó. Tháng chưa hết thì nhắc. */
    @Test
    public void doiThang_dungPhongCuaThangDo() {
        mau.insertHopDongTuThang(mau.insertPhong(idDay, "B02", 2_200_000), thangTruoc(0));
        openManChot(thangTruoc(1));
        waitText(text(R.string.nhom_chua_chot, 1));
        onView(withText(text(R.string.phong_va_ten, "B02", "Người mẫu"))).check(doesNotExist());
        chooseKy(0);
        waitText(text(R.string.nhom_chua_chot, 2));
        waitText(text(R.string.phong_va_ten, "B02", "Người mẫu"));
        waitVisible(R.string.thang_chua_het);
    }

    @Test
    public void chuaCoHopDong_hienCauHuongDan() {
        mau.clearAll();
        openManChot(null);
        waitVisible(R.string.chua_co_gi_de_chot);
        onView(withId(R.id.tilKy)).check(matches(withEffectiveVisibility(Visibility.GONE)));
    }

    @Test
    public void xoayLucDangLuu_khoaNut_luuMotLan_coBao() {
        openManChot(thangTruoc(2));
        clickDong(text(R.string.chi_so_cu, 1250, 310));
        type(R.id.edtChiSoDien, "1342");
        type(R.id.edtChiSoNuoc, "318");
        Activity truoc = getResumed();
        CountDownLatch khoa = holdBackground();
        save();
        checkDisabled(inDialog(android.R.id.button1), inDialog(android.R.id.button2),
                inDialog(R.id.btnSuaBanDau));
        rotateToLandscape();
        khoa.countDown();
        waitText(text(R.string.da_chot, "B01", ten(2)));
        waitUntil(() -> onView(withId(R.id.edtChiSoDien)).check(doesNotExist()));
        assertSame("Xoay máy không dựng lại màn hình", truoc, getResumed());
        assertEquals(1, count(2, 1342, 318));
    }

    /** Đổi sáng tối vẫn dựng lại màn hình: giữ tháng đang xem, hộp đang mở và số đang gõ. */
    @Test
    public void dungLaiManHinh_giuThangVaSoDangGo() {
        openManChot(null);
        waitKy(1);
        chooseKy(2);
        clickDong(text(R.string.chi_so_cu, 1250, 310));
        type(R.id.edtChiSoDien, "1342");
        recreateScreen();
        waitDialog(text(R.string.chot_phong_thang, "B01", ten(2)));
        inDialog(R.id.edtChiSoDien).check(matches(withText("1342")));

        inDialog(R.id.btnSuaBanDau).perform(scrollTo(), click());
        type(R.id.edtChiSoDien, "1260");
        recreateScreen();
        waitDialog(text(R.string.sua_luc_nhan_phong, "B01"));
        inDialog(R.id.edtChiSoDien).check(matches(withText("1260")));
        inDialog(android.R.id.button2).perform(click());
        checkDangGo("1342", "");
        inDialog(android.R.id.button2).perform(click());
        waitKy(2);
    }

    /** Người thuê, Admin hay chưa đăng nhập mà mở thẳng màn này thì về trang đăng nhập. */
    @Test
    public void khongPhaiChuTro_khongVaoDuoc() {
        for (String vaiTro : new String[]{TaiKhoan.VAI_TRO_NGUOI_THUE, TaiKhoan.VAI_TRO_ADMIN, null}) {
            if (vaiTro == null) {
                SessionManager.getInstance().clear();
            } else {
                mau.loginAs(vaiTro);
            }
            context.startActivity(ChiSoDienNuocActivity.newIntent(context, null)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            waitActivity(LoginActivity.class);
            closeAllScreens();
        }
    }

    /** FR105.1: chưa có cấu hình thì không nhắc, có rồi thì nhắc đúng ngày, chốt hết thì thôi. */
    @Test
    public void trangChinh_nhacTheoNgayChot_chotHetThiAn() {
        openTrangChinh();
        waitVisible(R.string.chot_dien_nuoc);
        // Khối dãy phòng hiện ra nghĩa là việc đọc xếp trước đã xong, chờ thêm một lượt đọc nữa rồi mới kiểm.
        waitUntil(() -> onView(withId(R.id.theDayPhong)).check(matches(isDisplayed())));
        Espresso.onIdle();
        checkNhac(Visibility.GONE);
        scrollClick(R.id.btnChotDienNuoc);
        waitActivity(ChiSoDienNuocActivity.class);
        waitKy(1);

        mau.insertCauHinh(1);
        Espresso.pressBack();
        waitUntil(() -> onView(withId(R.id.tvNhacChot)).check(matches(
                withText(text(R.string.nhac_chot, ten(1), 1, 1)))));
        checkNhac(Visibility.VISIBLE);
        scrollClick(R.id.theNhacChot);
        waitActivity(ChiSoDienNuocActivity.class);
        waitKy(1);

        mau.insertChiSo(idB01, thangTruoc(2), 1342, 318);
        mau.insertChiSo(idB01, thangTruoc(1), 1400, 320);
        Espresso.pressBack();
        waitUntil(() -> checkNhac(Visibility.GONE));
    }

    // ----- Hàm phụ -----

    private void openTrangChinh() {
        scenario = ActivityScenario.launch(new Intent(context, ChuTroMainActivity.class));
    }

    private void openManChot(String ky) {
        scenario = ActivityScenario.launch(ChiSoDienNuocActivity.newIntent(context, ky));
    }

    private static void checkNhac(Visibility hien) {
        onView(withId(R.id.theNhacChot)).check(matches(withEffectiveVisibility(hien)));
    }

    private String text(int id, Object... thamSo) {
        return context.getString(id, thamSo);
    }

    private static String ten(int soThangTruoc) {
        return FormatUtils.formatMonth(thangTruoc(soThangTruoc));
    }

    private void waitKy(int soThangTruoc) {
        waitUntil(() -> onView(withId(R.id.actKy)).check(matches(withText(text(R.string.thang, ten(soThangTruoc))))));
    }

    private void chooseKy(int soThangTruoc) {
        // Chờ danh sách tháng đọc xong rồi mới chạm.
        waitUntil(() -> onView(withId(R.id.actKy)).check((v, loi) -> assertNotNull(
                ((AutoCompleteTextView) v).getAdapter())));
        chooseVisibleItem(onView(withId(R.id.actKy)), text(R.string.thang, ten(soThangTruoc)));
        waitKy(soThangTruoc);
    }

    private static void clickDong(String chu) {
        waitText(chu);
        onView(withText(chu)).perform(click());
    }

    private static void waitDialog(String chu) {
        waitUntil(() -> onView(withText(chu)).inRoot(isDialog()).check(matches(isDisplayed())));
    }

    private static void checkTrongHop(String chu) {
        onView(withText(chu)).inRoot(isDialog()).check(matches(isDisplayed()));
    }

    private static void type(int id, String chu) {
        waitUntil(() -> inDialog(id).perform(scrollTo(), replaceText(chu), closeSoftKeyboard()));
    }

    private static void save() {
        inDialog(android.R.id.button1).perform(click());
    }

    private long count(int soThangTruoc, int dien, int nuoc) {
        return mau.count("ChiSoDienNuoc", "ky = ? AND chiSoDienMoi = ? AND chiSoNuocMoi = ?",
                thangTruoc(soThangTruoc), String.valueOf(dien), String.valueOf(nuoc));
    }
}
