package com.example.nhatrodoan.activities;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.example.nhatrodoan.DuLieuMau.cachHomNay;
import static com.example.nhatrodoan.DuLieuMau.thangTruoc;
import static com.example.nhatrodoan.activities.ManHinhHelper.checkDisabled;
import static com.example.nhatrodoan.activities.ManHinhHelper.chooseDate;
import static com.example.nhatrodoan.activities.ManHinhHelper.chooseItem;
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
import static org.hamcrest.Matchers.allOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.matcher.ViewMatchers.Visibility;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.nhatrodoan.DuLieuMau;
import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.ChiSoDienNuoc;
import com.example.nhatrodoan.models.HopDong;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.DateUtils;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.HoaDonManager;
import com.example.nhatrodoan.utils.SessionManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.CountDownLatch;

/**
 * Bấm thử ghi thu, xóa lần thu, xem nợ quá hạn ở MH02, MH10, MH11 (FR58, FR63, FR66, FR68.2).
 * CẢNH BÁO: mỗi test xóa hết dữ liệu trong ứng dụng. Mọi tên, số tiền ở đây là DỮ LIỆU MẪU.
 */
@RunWith(AndroidJUnit4.class)
public class ThuTienTest {

    private final Context context = ApplicationProvider.getApplicationContext();
    private final DuLieuMau mau = new DuLieuMau(context);
    private final HoaDonManager hoaDonManager = new HoaDonManager(context);
    private ActivityScenario<? extends Activity> scenario;
    private long idDay;
    /** Phòng B01 của case: trả sau, 2.200.000đ, 2 xe, vào ở từ 2 tháng trước. */
    private long idB01;
    /** Hóa đơn 2.692.372đ của 2 tháng trước, hạn là ngày 5 tháng trước nên hôm nay chắc chắn đã quá hạn. */
    private long idHoaDon;

    @Before
    public void setUp() {
        mau.clearAll();
        mau.loginAs(TaiKhoan.VAI_TRO_CHU_TRO);
        mau.insertBangGiaCase();
        idDay = mau.insertDay("Dãy B");
        idB01 = mau.insertHopDongTuThang(mau.insertPhong(idDay, "B01", 2_200_000), thangTruoc(2));
        mau.updateHopDong(idB01, 2_200_000, 2, HopDong.CACH_THU_TRA_SAU, thangTruoc(2) + "-01");
        mau.insertChiSo(idB01, thangTruoc(2), 1342, 318);
        idHoaDon = hoaDonManager.insertTheoKy(idB01, thangTruoc(2), null);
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

    /** FR58, FR63, FR68.2: từ trang chính vào xem nợ, thu một phần, rồi thu đủ. Ba màn luôn cùng một con số. */
    @Test
    public void tuTrangChinh_thuMotPhan_roiThuDu() {
        open(new Intent(context, ChuTroMainActivity.class));
        waitChu(R.id.tvTongNo, "2.692.372đ");
        checkChu(R.id.tvSoPhongNo, text(R.string.so_phong_no, 1));
        scrollClick(R.id.btnXemNo);
        waitActivity(HoaDonListActivity.class);
        waitText(text(R.string.tong_no_qua_han, 1, "2.692.372đ"));
        checkChu(R.id.tvNhom, "B01, Người mẫu");
        checkChu(R.id.tvHanDong, text(R.string.han_dong_ngay, "05/" + ten(1)));
        // Nợ đúng một hóa đơn nên không có dòng tổng của hợp đồng.
        checkAn(R.id.tilKy, R.id.tvTongNhom, R.id.tvDaKetThuc, R.id.tvDaDong);
        onView(withId(R.id.dongNo)).perform(click());

        waitActivity(HoaDonDetailActivity.class);
        waitChu(R.id.tvDaDong, text(R.string.chua_dong));
        checkAn(R.id.khoiLanThu, R.id.tvCanHoan);
        scrollClick(R.id.btnGhiThu);
        waitInDialog(R.string.ghi_thu_tien);
        inDialog(R.id.tvConPhaiDong).check(matches(withText(text(R.string.con_phai_dong, "2.692.372đ"))));
        inDialog(R.id.edtSoTien).check(matches(withText("2692372")));
        inDialog(R.id.edtNgayTra).check(matches(withText(FormatUtils.formatDate(DateUtils.today()))));
        typeSoTien("1000000");
        chooseItem(inDialog(R.id.actHinhThuc), text(R.string.chuyen_khoan));
        save();
        waitText(text(R.string.cau_bao_con, text(R.string.da_ghi_thu, "1.000.000đ"), "1.692.372đ"));
        waitChu(R.id.tvDaDong, text(R.string.da_dong_con, "1.000.000đ", "1.692.372đ"));
        checkChu(R.id.tvTrangThai, text(R.string.hoa_don_qua_han));
        checkChu(R.id.tvNgayVaHinhThuc, text(R.string.ngay_va_hinh_thuc,
                FormatUtils.formatDate(DateUtils.today()), text(R.string.chuyen_khoan)));
        assertEquals(1, mau.count("ThanhToan", "soTien = 1000000 AND hinhThuc = 'CHUYEN_KHOAN' AND ngayTra = ?",
                DateUtils.today()));
        assertEquals(1, mau.count("NhatKyHoatDong", "hanhDong = 'Ghi thanh toán'"));
        Espresso.pressBack();
        waitText(text(R.string.tong_no_qua_han, 1, "1.692.372đ"));
        checkChu(R.id.tvDaDong, text(R.string.da_dong, "1.000.000đ"));
        onView(withId(R.id.dongNo)).perform(click());

        // Điền sẵn phần còn lại, hôm nay, tiền mặt: chỉ cần bấm Lưu.
        scrollClick(R.id.btnGhiThu);
        save();
        waitText(text(R.string.cau_bao_du, text(R.string.da_ghi_thu, "1.692.372đ")));
        waitChu(R.id.tvDaDong, text(R.string.da_dong_du));
        checkChu(R.id.tvTrangThai, text(R.string.hoa_don_da_thu));
        checkAn(R.id.btnGhiThu, R.id.tvCanHoan);
        assertEquals(1, mau.count("ThanhToan", "soTien = 1692372 AND hinhThuc = 'TIEN_MAT'"));
        Espresso.pressBack();
        waitVisible(R.string.khong_co_no);
        checkAn(R.id.tvTongNo);
        Espresso.pressBack();
        waitChu(R.id.tvTongNo, "0đ");
        checkChu(R.id.tvSoPhongNo, text(R.string.khong_phong_nao_no));
        checkAn(R.id.btnXemNo);
    }

    /** FR58.1, KT4, KT5: sai thì báo ngay dưới ô, hộp không đóng, không ghi gì. Ghi bù ngày cũ thì được. */
    @Test
    public void nhapSai_baoDungO_ghiBuNgayCu() {
        open(HoaDonDetailActivity.newIntentXem(context, idHoaDon));
        scrollClick(R.id.btnGhiThu);
        waitInDialog(R.string.ghi_thu_tien);
        typeSoTien("2692373");
        save();
        waitHop(text(R.string.loi_thu_qua_con_lai, "2.692.372đ"));
        typeSoTien("");
        save();
        waitHop(text(R.string.loi_so_tien_thu));
        typeSoTien("500000");
        chooseNgay(cachHomNay(1));
        save();
        waitHop(text(R.string.loi_ngay_tra_tuong_lai));
        assertEquals(0, mau.count("ThanhToan", null));
        chooseNgay(cachHomNay(-20));
        save();
        waitChu(R.id.tvDaDong, text(R.string.da_dong_con, "500.000đ", "2.192.372đ"));
        assertEquals(1, mau.count("ThanhToan", "ngayTra = ?", cachHomNay(-20)));
    }

    /** FR66, như ca M2: gõ nhầm 200.000đ thay vì 100.000đ. Xóa đúng lần đó, lần kia còn nguyên. */
    @Test
    public void xoaLanGhiNham_soConLaiTangLai() {
        mau.insertThanhToan(idHoaDon, 1_000_000);
        mau.insertThanhToan(idHoaDon, 200_000);
        open(HoaDonDetailActivity.newIntentXem(context, idHoaDon));
        waitChu(R.id.tvDaDong, text(R.string.da_dong_con, "1.200.000đ", "1.492.372đ"));
        String homNay = FormatUtils.formatDate(DateUtils.today());
        onView(withContentDescription(text(R.string.xoa_lan_thu, "200.000đ", homNay)))
                .perform(scrollTo(), click());
        waitHop(text(R.string.xoa_lan_thu_hoi, "200.000đ"));
        inDialog(android.R.id.button2).perform(click());
        assertEquals("Bấm Hủy thì không xóa", 2, mau.count("ThanhToan", null));
        onView(withContentDescription(text(R.string.xoa_lan_thu, "200.000đ", homNay)))
                .perform(scrollTo(), click());
        waitHop(text(R.string.xoa_lan_thu_giai_thich, homNay));
        inDialog(android.R.id.button1).perform(click());
        waitText(text(R.string.cau_bao_con, text(R.string.da_xoa_lan_thu, "200.000đ"), "1.692.372đ"));
        waitChu(R.id.tvDaDong, text(R.string.da_dong_con, "1.000.000đ", "1.692.372đ"));
        assertEquals(1, mau.count("ThanhToan", null));
        assertEquals(1, mau.count("ThanhToan", "soTien = 1000000"));
        assertEquals(1, mau.count("NhatKyHoatDong", "hanhDong = 'Xóa thanh toán'"));
    }

    /** FR38.3, ca S2: đã đóng đủ rồi sửa chỉ số làm tổng giảm, phần đóng dư hiện thành số cần hoàn. */
    @Test
    public void suaChiSoSauKhiThuDu_hienSoCanHoan() {
        ChiSoDienNuoc c = new ChiSoDienNuoc();
        c.setIdHopDong(idB01);
        c.setKy(thangTruoc(2));
        c.setChiSoDienMoi(1432);
        c.setChiSoNuocMoi(318);
        assertTrue(hoaDonManager.updateChiSo(c));
        mau.insertThanhToan(idHoaDon, 2_880_562);
        c.setChiSoDienMoi(1342);
        assertTrue(hoaDonManager.updateChiSo(c));
        open(HoaDonDetailActivity.newIntentXem(context, idHoaDon));
        waitChu(R.id.tvTongTien, "2.692.372đ");
        waitChu(R.id.tvCanHoan, text(R.string.can_hoan, "188.190đ"));
        checkChu(R.id.tvDaDong, text(R.string.da_dong_du));
        checkChu(R.id.tvTrangThai, text(R.string.hoa_don_da_thu));
        checkAn(R.id.btnGhiThu);
    }

    /** FR63, ca T3: hợp đồng đã kết thúc vẫn nằm trong danh sách nợ. Đổi qua lại hai cách xem không lẫn số. */
    @Test
    public void xemNo_gomTheoHopDong_kemHopDongDaKetThuc() {
        mau.insertChiSo(idB01, thangTruoc(1), 1400, 325);
        long idB02 = mau.insertHopDongTuThang(mau.insertPhong(idDay, "B02", 2_200_000), thangTruoc(3));
        mau.insertChiSo(idB02, thangTruoc(3), 1250, 310);
        mau.insertChiSo(idB02, thangTruoc(2), 1250, 310);
        // Giá mẫu 1.700.000đ, không dùng điện nước, không xe: mỗi tháng 1.780.000đ.
        hoaDonManager.insertTheoKy(idB02, thangTruoc(3), null);
        hoaDonManager.insertTheoKy(idB02, thangTruoc(2), null);
        mau.ketThucHopDong(idB02, thangTruoc(1) + "-10");

        open(HoaDonListActivity.newIntentXemNo(context));
        waitText(text(R.string.tong_no_qua_han, 2, "6.252.372đ"));
        waitText("B02, Người mẫu");
        // Dòng này có sẵn trong mọi nhóm và chỉ hiện ở hợp đồng đã kết thúc, nên phải tìm đúng dòng đang hiện.
        waitUntil(() -> onView(allOf(withId(R.id.tvDaKetThuc), isDisplayed())).check(matches(isDisplayed())));
        waitText(text(R.string.tong_no_hop_dong, 2, "3.560.000đ"));
        recreateScreen();
        waitText(text(R.string.tong_no_qua_han, 2, "6.252.372đ"));

        onView(withId(R.id.chipTheoThang)).perform(click());
        waitChu(R.id.actKy, text(R.string.thang, ten(1)));
        waitText(text(R.string.nhom_chua_lap, 1));
        checkAn(R.id.tvTongNo);
        onView(withId(R.id.chipNoQuaHan)).perform(click());
        waitText(text(R.string.tong_no_qua_han, 2, "6.252.372đ"));
        checkAn(R.id.tilKy);
    }

    /** FR58.4: danh sách theo tháng cũng ghi số đã đóng và số còn lại của hóa đơn thu một phần. */
    @Test
    public void danhSachTheoThang_hienDaDongMotPhan() {
        long idB02 = mau.insertHopDongTuThang(mau.insertPhong(idDay, "B02", 1), thangTruoc(1));
        mau.insertHoaDonNhanPhong(idB02, 1_000_000);
        mau.insertThanhToan(mau.getIdHoaDonNhanPhong(idB02), 400_000);
        open(new Intent(context, HoaDonListActivity.class));
        waitText(text(R.string.da_dong_con, "400.000đ", "600.000đ"));
        waitText(text(R.string.nhan_phong_thang, ten(1)));
    }

    @Test
    public void xoayVaDungLaiLucDangGhi_giuChu_ghiMotLan() {
        open(HoaDonDetailActivity.newIntentXem(context, idHoaDon));
        scrollClick(R.id.btnGhiThu);
        waitInDialog(R.string.ghi_thu_tien);
        typeSoTien("700000");
        chooseNgay(cachHomNay(-3));
        chooseItem(inDialog(R.id.actHinhThuc), text(R.string.chuyen_khoan));
        recreateScreen();
        waitInDialog(R.string.ghi_thu_tien);
        inDialog(R.id.edtSoTien).check(matches(withText("700000")));
        inDialog(R.id.edtNgayTra).check(matches(withText(FormatUtils.formatDate(cachHomNay(-3)))));
        inDialog(R.id.actHinhThuc).check(matches(withText(text(R.string.chuyen_khoan))));

        Activity truoc = getResumed();
        CountDownLatch khoa = holdBackground();
        save();
        checkDisabled(inDialog(android.R.id.button1), inDialog(android.R.id.button2));
        Espresso.pressBack();
        rotateToLandscape();
        khoa.countDown();
        waitChu(R.id.tvDaDong, text(R.string.da_dong_con, "700.000đ", "1.992.372đ"));
        assertSame("Xoay máy không dựng lại màn hình", truoc, getResumed());
        assertEquals(1, mau.count("ThanhToan", "hinhThuc = 'CHUYEN_KHOAN' AND ngayTra = ?", cachHomNay(-3)));
        assertEquals(1, mau.count("ThanhToan", null));
    }

    // ----- Hàm phụ -----

    private void open(Intent intent) {
        scenario = ActivityScenario.launch(intent);
    }

    private static void typeSoTien(String so) {
        inDialog(R.id.edtSoTien).perform(scrollTo(), replaceText(so), closeSoftKeyboard());
    }

    /** @param ngay dạng yyyy-MM-dd */
    private static void chooseNgay(String ngay) {
        chooseDate(R.id.edtNgayTra, Integer.parseInt(ngay.substring(0, 4)),
                Integer.parseInt(ngay.substring(5, 7)), Integer.parseInt(ngay.substring(8)));
    }

    private static void save() {
        waitUntil(() -> inDialog(android.R.id.button1).perform(click()));
    }

    private static void waitChu(int id, String chu) {
        waitUntil(() -> checkChu(id, chu));
    }

    private static void checkChu(int id, String chu) {
        onView(withId(id)).check(matches(withText(chu)));
    }

    private static void checkAn(int... cacId) {
        for (int id : cacId) {
            onView(withId(id)).check(matches(withEffectiveVisibility(Visibility.GONE)));
        }
    }

    private static void waitHop(String chu) {
        waitUntil(() -> onView(withText(chu)).inRoot(isDialog())
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE))));
    }

    private String text(int id, Object... thamSo) {
        return context.getString(id, thamSo);
    }

    private static String ten(int soThangTruoc) {
        return FormatUtils.formatMonth(thangTruoc(soThangTruoc));
    }
}
