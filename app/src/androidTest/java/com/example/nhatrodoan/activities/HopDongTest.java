package com.example.nhatrodoan.activities;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBackUnconditionally;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.pressBack;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.swipeUp;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isCompletelyDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.example.nhatrodoan.DuLieuMau.cachHomNay;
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
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.AutoCompleteTextView;

import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.ViewInteraction;
import androidx.test.espresso.matcher.ViewMatchers.Visibility;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.nhatrodoan.DuLieuMau;
import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.HopDong;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.DateUtils;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.HopDongManager;
import com.example.nhatrodoan.utils.SessionManager;

import org.hamcrest.Matcher;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Bấm thử MH07, MH08, phần hợp đồng của MH04 và trang chính trên máy ảo.
 * CẢNH BÁO: mỗi test xóa hết dữ liệu trong ứng dụng. Mọi tên, số tiền ở đây là DỮ LIỆU MẪU.
 */
@RunWith(AndroidJUnit4.class)
public class HopDongTest {

    private final Context context = ApplicationProvider.getApplicationContext();
    private final DuLieuMau mau = new DuLieuMau(context);
    private ActivityScenario<? extends Activity> scenario;
    private long idDay;
    private long idB01;
    private long idB02;

    @Before
    public void setUp() {
        mau.clearAll();
        mau.loginAs(TaiKhoan.VAI_TRO_CHU_TRO);
        idDay = mau.insertDay("Dãy B");
        idB01 = mau.insertPhong(idDay, "B01", 2_200_000);
        idB02 = mau.insertPhong(idDay, "B02", 2_500_000);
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

    // ----- Lập hợp đồng (FR16) -----

    @Test
    public void s4_tuTrangChinh_lapHopDong_loiNamDungO_phongThanhDangThue() {
        mau.insertNguoiThue(idB01, "Mẫu An", "1", null);
        mau.insertNguoiThue(idB01, "Mẫu Bình", "2", null);
        open(new Intent(context, ChuTroMainActivity.class));
        waitText(context.getString(R.string.con_phong_trong, 2));
        scrollClick(R.id.btnHopDong);
        waitActivity(HopDongListActivity.class);
        waitVisible(R.string.chua_co_hop_dong);
        onView(withId(R.id.btnThem)).perform(click());
        waitActivity(HopDongDetailActivity.class);

        saveAndWaitError(R.string.loi_hop_dong_thieu_phong);
        choosePhong("B01, Dãy B");
        // FR16.2: giá điền sẵn bằng giá niêm yết.
        waitUntil(() -> onView(withId(R.id.edtGiaThue)).check(matches(withText("2200000"))));
        saveAndWaitError(R.string.loi_thieu_nguoi_dai_dien);
        chooseItem(onView(withId(R.id.actNguoiDaiDien)), "Mẫu Bình");
        saveAndWaitError(R.string.loi_thieu_ngay_bat_dau);
        chooseDate(R.id.edtNgayBatDau, 2026, 12, 5);
        saveAndWaitError(R.string.loi_thieu_ngay_ket_thuc);
        chooseDate(R.id.edtNgayKetThuc, 2026, 12, 5);
        saveAndWaitError(R.string.loi_ngay_ket_thuc);
        chooseDate(R.id.edtNgayKetThuc, 2099, 12, 5);
        type(R.id.edtGiaThue, "");
        saveAndWaitError(R.string.loi_gia_thue);
        type(R.id.edtGiaThue, "100000001");
        saveAndWaitError(R.string.loi_gia_thue_qua_lon);
        type(R.id.edtGiaThue, "2100000");
        onView(withText("2.100.000đ")).check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
        saveAndWaitError(R.string.loi_thieu_cach_thu);
        chooseItem(onView(withId(R.id.actCachThu)), context.getString(R.string.tra_truoc));
        // Vào ở 27 trên 31 ngày, khách trả trước: app lập luôn hóa đơn nhận phòng, tiền phòng sửa được (FR47.1).
        waitText(context.getString(R.string.tien_phong_goi_y, 27, 31, "1.829.000đ"));
        type(R.id.edtTienPhongDau, "100000001");
        type(R.id.edtTienCoc, "0");
        saveAndWaitError(R.string.loi_so_xe);
        type(R.id.edtSoXe, "1");
        saveAndWaitError(R.string.loi_chi_so_dien);
        type(R.id.edtChiSoDien, "1250");
        saveAndWaitError(R.string.loi_chi_so_nuoc);
        type(R.id.edtChiSoNuoc, "310");
        saveAndWaitError(R.string.loi_tien_phong_qua_lon);
        assertEquals("Chưa đủ thì chưa lưu gì", 0, mau.count("HopDong", null) + mau.count("HoaDon", null));
        type(R.id.edtTienPhongDau, "1800000");
        scrollClick(R.id.btnLuu);

        waitActivity(HopDongListActivity.class);
        waitDong("B01, Mẫu Bình");
        waitText("Từ 05/12/2026 đến 05/12/2099");
        waitText(context.getString(R.string.nhom_con_han, 1));
        assertEquals(1, mau.count("HopDong", "giaMoi = 2100000 AND cachThu = 'TRA_TRUOC' AND tienCoc = 0 "
                + "AND soXe = 1 AND chiSoDienBanDau = 1250 AND chiSoNuocBanDau = 310 "
                + "AND ngayBatDau = '2026-12-05' AND ngayKetThuc = '2099-12-05' AND lyDoKetThuc IS NULL "
                + "AND giaTruoc IS NULL AND idPhong = ?", String.valueOf(idB01)));
        assertEquals(1, mau.count("HoaDon", "loaiHoaDon = 'NHAN_PHONG' AND ky IS NULL AND giaThueDaDung = 2100000"));
        assertEquals("Chỉ có tiền phòng", 1, mau.count("ChiTietHoaDon", null));
        assertEquals(1, mau.count("ChiTietHoaDon", "loaiKhoan = 'TIEN_PHONG' AND thanhTien = 1800000"));
        pressBackUnconditionally();
        waitActivity(ChuTroMainActivity.class);
        waitText(context.getString(R.string.con_phong_trong, 1));
        waitText(context.getString(R.string.dem_phong_dang_thue, 1));
    }

    @Test
    public void form_doiPhong_layLaiGiaVaNguoi_phongKhongCoNguoiThiNoiRo() {
        mau.insertNguoiThue(idB01, "Mẫu An", "1", null);
        mau.insertPhong(idDay, "B03", 1_800_000);
        mau.insertHopDong(idB02, "2099-12-31", null);
        openForm();
        choosePhong("B01, Dãy B");
        // Phòng chỉ có một người thì chọn sẵn người đó.
        waitUntil(() -> onView(withId(R.id.actNguoiDaiDien)).check(matches(withText("Mẫu An"))));
        type(R.id.edtGiaThue, "1");
        choosePhong("B03, Dãy B");
        waitVisible(R.string.phong_chua_co_nguoi);
        onView(withId(R.id.actNguoiDaiDien)).check(matches(withText("")));
        onView(withId(R.id.edtGiaThue)).check(matches(withText("1800000")));
        saveAndWaitError(R.string.loi_thieu_nguoi_dai_dien);
        // FR16.1: phòng đang thuê không có trong danh sách, chỉ còn B01 và B03.
        onView(withId(R.id.actPhong)).check((v, loi) -> assertEquals(2,
                ((AutoCompleteTextView) v).getAdapter().getCount()));
    }

    @Test
    public void hetPhongTrong_baoRoVaKhoaNutLuu() {
        mau.insertHopDong(idB01, "2099-12-31", null);
        mau.insertHopDong(idB02, "2099-12-31", null);
        openForm();
        waitVisible(R.string.khong_con_phong_trong);
        checkDisabled(onView(withId(R.id.btnLuu)));
    }

    // ----- Cảnh báo hết hạn (FR19, FR68.3) -----

    @Test
    public void t5_chiaNhomVaNhan_trangChinhDemDungSoSapHetHan() {
        mau.insertHopDong(idB01, cachHomNay(0), null);
        mau.insertHopDong(idB02, cachHomNay(30), null);
        mau.insertHopDong(mau.insertPhong(idDay, "B03", 1), cachHomNay(31), null);
        mau.insertHopDong(mau.insertPhong(idDay, "B04", 1), cachHomNay(-3), null);
        mau.insertHopDong(mau.insertPhong(idDay, "B05", 1), cachHomNay(5), HopDong.LY_DO_KHACH_TRA_PHONG);

        open(new Intent(context, ChuTroMainActivity.class));
        waitText(context.getString(R.string.nhac_sap_het_han, 2));
        onView(withId(R.id.theNhacHopDong)).perform(scrollTo(), click());
        waitActivity(HopDongListActivity.class);
        waitText(context.getString(R.string.nhom_het_han, 1));
        checkDong("B04, Người mẫu", context.getString(R.string.hop_dong_het_han),
                context.getString(R.string.qua_ngay, 3));
        checkDong("B01, Người mẫu", context.getString(R.string.hop_dong_sap_het_han),
                context.getString(R.string.het_han_hom_nay));
        checkDong("B02, Người mẫu", context.getString(R.string.hop_dong_sap_het_han),
                context.getString(R.string.con_ngay, 30));
        // Nhóm đã kết thúc nằm dưới màn hình, RecyclerView chưa tạo dòng đó nên phải vuốt lên trước.
        onView(withId(R.id.rvHopDong)).perform(swipeUp());
        openDong("B05, Người mẫu");
        checkAn(R.id.khoiViec, R.id.btnDoiGia, R.id.btnDoiNguoi, R.id.btnDoiSoXe);
        waitText(context.getString(R.string.ket_thuc_khach_tra_phong, FormatUtils.formatDate(cachHomNay(5))));
    }

    @Test
    public void khongCoHopDongSapHet_trangChinhKhongHienTheNhac() throws InterruptedException {
        mau.insertHopDong(idB01, cachHomNay(31), null);
        open(new Intent(context, ChuTroMainActivity.class));
        waitText(context.getString(R.string.dem_phong_dang_thue, 1));
        // Việc nền xếp hàng: việc xếp sau mà xong thì việc đọc hợp đồng cũng đã xong và đã vẽ.
        CountDownLatch xong = new CountDownLatch(1);
        BackgroundTask.run(getResumed(), () -> { }, xong::countDown, e -> { });
        assertTrue(xong.await(20, TimeUnit.SECONDS));
        checkAn(R.id.theNhacHopDong);
    }

    // ----- Sửa trên chính hợp đồng (FR21, FR22) -----

    @Test
    public void s3p4_giaHan_doiSoXe_trenChinhHopDong() {
        long id = mau.insertHopDong(idB01, cachHomNay(10), null);
        openChiTiet(id);
        waitText(context.getString(R.string.con_ngay, 10));
        scrollClick(R.id.btnGiaHan);
        chooseDateInDialog(2019, 12, 31);
        luuHop();
        waitInDialog(R.string.loi_ngay_ket_thuc);
        chooseDateInDialog(2098, 6, 30);
        luuHop();
        waitText(context.getString(R.string.da_doi_ngay_ket_thuc, "30/06/2098"));
        waitText("Từ 01/01/2020 đến 30/06/2098");
        checkAn(R.id.khoiNhan);

        scrollClick(R.id.btnDoiSoXe);
        inDialog(R.id.edtSoXe).perform(replaceText(""));
        luuHop();
        waitInDialog(R.string.loi_so_xe);
        inDialog(R.id.edtSoXe).perform(replaceText("3"));
        luuHop();
        waitUntil(() -> onView(withId(R.id.tvSoXe)).check(matches(withText("3 xe"))));
        assertEquals("Vẫn một hợp đồng", 1, mau.count("HopDong", null));
        assertEquals(1, mau.count("HopDong", "id = ? AND ngayKetThuc = '2098-06-30' AND soXe = 3",
                String.valueOf(id)));
        assertEquals(2, mau.count("NhatKyHoatDong", "hanhDong = 'Sửa hợp đồng'"));
    }

    @Test
    public void t14_doiGiaTuThangSau_thangNayGiuGiaCu_suaLaiLanChuaDung() {
        long id = mau.insertHopDong(idB01, "2099-12-31", null);
        String thangSau = DateUtils.getNextMonth(DateUtils.getMonth(DateUtils.today()));
        String haiThangSau = DateUtils.getNextMonth(thangSau);
        openChiTiet(id);
        waitUntil(() -> onView(withId(R.id.tvGiaThue)).check(matches(withText("1.700.000đ"))));
        checkAn(R.id.tvDoiGia);

        scrollClick(R.id.btnDoiGia);
        inDialog(R.id.actThangApDung).check(matches(withText(tenThang(thangSau))));
        inDialog(R.id.edtGiaThue).perform(replaceText("200000000"));
        luuHop();
        waitInDialog(R.string.loi_gia_thue_qua_lon);
        inDialog(R.id.edtGiaThue).perform(replaceText("1900000"));
        luuHop();
        waitDoiGia(thangSau, "1.900.000đ");
        onView(withId(R.id.tvGiaThue)).check(matches(withText("1.700.000đ")));

        scrollClick(R.id.btnDoiGia);
        waitInDialogText(context.getString(R.string.gia_cac_thang_truoc, "1.700.000đ"));
        inDialog(R.id.edtGiaThue).perform(replaceText("2000000"), closeSoftKeyboard());
        chooseItem(inDialog(R.id.actThangApDung), tenThang(haiThangSau));
        luuHop();
        waitDoiGia(haiThangSau, "2.000.000đ");
        assertEquals(1, mau.count("HopDong", "giaTruoc = 1700000 AND giaMoi = 2000000 AND thangApDung = ?",
                haiThangSau));
    }

    // ----- Xóa (FR30) và lịch sử ở màn phòng (FR08.1) -----

    /** FR22.1, M4-01: giá đang áp dụng thì không dời sang tháng khác, chỉ sửa được số tiền. */
    @Test
    public void doiGiaLanHai_giaDangApDung_baoLyDo_giaThangNayKhongTut() {
        long id = mau.insertHopDong(idB01, "2099-12-31", null);
        String thangNay = DateUtils.getMonth(DateUtils.today());
        new HopDongManager(context).updateGiaThue(id, 2_000_000, thangNay);
        openChiTiet(id);
        scrollClick(R.id.btnDoiGia);
        inDialog(R.id.edtGiaThue).perform(replaceText("2200000"), closeSoftKeyboard());
        chooseItem(inDialog(R.id.actThangApDung), tenThang(DateUtils.getNextMonth(thangNay)));
        luuHop();
        String lyDo = context.getString(R.string.loi_gia_chua_len_hoa_don,
                FormatUtils.formatMonth(thangNay), "1.700.000đ");
        waitInDialogText(lyDo);
        onView(withText(lyDo)).inRoot(isDialog())
                .perform(scrollTo()).check(matches(isCompletelyDisplayed()));
        assertEquals(1, mau.count("HopDong", "giaTruoc = 1700000 AND giaMoi = 2000000 AND thangApDung = ?",
                thangNay));

        chooseItem(inDialog(R.id.actThangApDung), tenThang(thangNay));
        inDialog(R.id.edtGiaThue).perform(scrollTo(), replaceText("2050000"), closeSoftKeyboard());
        luuHop();
        waitUntil(() -> onView(withId(R.id.tvGiaThue)).check(matches(withText("2.050.000đ"))));
    }

    @Test
    public void m6_tuManPhong_xemLichSu_xoaHopDongNhapSai_phongVeTrong() {
        mau.insertHopDong(idB01, "2025-12-31", HopDong.LY_DO_KHACH_TRA_PHONG);
        long daiDien = mau.insertNguoiThue(idB01, "Mẫu Mới", "9", null);
        mau.insertHopDong(idB01, daiDien, "2099-12-31", null);
        open(PhongDetailActivity.newIntentXem(context, idB01));
        waitUntil(() -> onView(withId(R.id.rvHopDong)).check(matches(allOf(
                hasDescendant(withText("Mẫu Mới")), hasDescendant(withText("Người mẫu")),
                hasDescendant(withText("Trả phòng ngày 31/12/2025"))))));
        checkAn(R.id.btnBaoTri, R.id.tvChuaCoHopDong);
        type(R.id.edtMaPhong, "B01X");

        openDong("Mẫu Mới");
        scrollClick(R.id.btnXoa);
        inDialog(android.R.id.button2).perform(click());
        assertEquals("Bấm Hủy thì chưa xóa", 2, mau.count("HopDong", null));
        scrollClick(R.id.btnXoa);
        inDialog(android.R.id.button1).perform(click());
        waitActivity(PhongDetailActivity.class);
        waitUntil(() -> onView(dong("Mẫu Mới")).check(doesNotExist()));
        waitUntil(() -> onView(withId(R.id.btnBaoTri))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE))));
        onView(withId(R.id.edtMaPhong)).check(matches(withText("B01X")));
        assertEquals(1, mau.count("HopDong", null));
        assertEquals(1, mau.count("NhatKyHoatDong", "hanhDong = 'Xóa hợp đồng' AND doiTuong = 'Phòng B01'"));
    }

    /** Danh sách nằm trong ScrollView: phải cao đủ cho mọi dòng, không được cắt mất dòng nào. */
    @Test
    public void manPhong_nhieuHopDong_hienDuMoiDong() {
        for (int nam = 2021; nam <= 2025; nam++) {
            mau.insertHopDong(idB01, nam + "-12-31", HopDong.LY_DO_KHACH_TRA_PHONG);
        }
        mau.insertHopDong(idB01, "2099-12-31", null);
        open(PhongDetailActivity.newIntentXem(context, idB01));
        waitUntil(() -> onView(withId(R.id.rvHopDong)).check((v, loi) -> {
            RecyclerView rv = (RecyclerView) v;
            assertEquals(6, rv.getChildCount());
            View cuoi = rv.getChildAt(5);
            assertTrue("Dòng cuối tới " + cuoi.getBottom() + " mà danh sách chỉ cao " + rv.getHeight(),
                    cuoi.getBottom() <= rv.getHeight());
        }));
    }

    @Test
    public void manPhong_chuaCoHopDong_noiRo() {
        open(PhongDetailActivity.newIntentXem(context, idB01));
        waitVisible(R.string.phong_chua_co_hop_dong);
    }

    // ----- Dựng lại màn hình, xoay máy khi đang ghi -----

    @Test
    public void dungLaiManHinh_formGiuMoiO() {
        mau.insertNguoiThue(idB01, "Mẫu An", "1", null);
        mau.insertNguoiThue(idB01, "Mẫu Bình", "2", null);
        openFormDaDien("Mẫu Bình");
        recreateScreen();
        waitUntil(() -> onView(withId(R.id.actNguoiDaiDien)).check(matches(withText("Mẫu Bình"))));
        onView(withId(R.id.actPhong)).check(matches(withText("B01, Dãy B")));
        onView(withId(R.id.edtGiaThue)).check(matches(withText("2100000")));
        onView(withId(R.id.edtNgayKetThuc)).check(matches(withText("05/12/2099")));
        scrollClick(R.id.btnLuu);
        waitActivity(HopDongListActivity.class);
        waitDong("B01, Mẫu Bình");
    }

    @Test
    public void dungLaiManHinh_hopDoiGiaVanMo_giuSoVaThang() {
        openChiTiet(mau.insertHopDong(idB01, "2099-12-31", null));
        String thangNay = DateUtils.getMonth(DateUtils.today());
        scrollClick(R.id.btnDoiGia);
        inDialog(R.id.edtGiaThue).perform(replaceText("1950000"), closeSoftKeyboard());
        chooseItem(inDialog(R.id.actThangApDung), tenThang(thangNay));
        recreateScreen();
        waitUntil(() -> inDialog(R.id.edtGiaThue).check(matches(withText("1950000"))));
        inDialog(R.id.actThangApDung).check(matches(withText(tenThang(thangNay))));
        luuHop();
        waitUntil(() -> onView(withId(R.id.tvGiaThue)).check(matches(withText("1.950.000đ"))));
        onView(withId(R.id.tvDoiGia)).check(matches(withText(context.getString(R.string.gia_truoc_thang,
                FormatUtils.formatMonth(thangNay), "1.700.000đ"))));
    }

    @Test
    public void xoayKhiDangLap_khoaNut_chiGhiMotLan() {
        mau.insertNguoiThue(idB01, "Mẫu An", "1", null);
        openFormDaDien("Mẫu An");
        Activity truoc = getResumed();
        CountDownLatch khoa = holdBackground();
        scrollClick(R.id.btnLuu);
        checkDisabled(onView(withId(R.id.btnLuu)));
        onView(isRoot()).perform(pressBack());
        rotateToLandscape();
        assertSame("Xoay máy không được dựng lại màn hình", truoc, getResumed());
        khoa.countDown();
        waitActivity(HopDongListActivity.class);
        waitUntil(() -> assertEquals(1, mau.count("HopDong", null)));
        assertEquals(1, mau.count("NhatKyHoatDong", null));
    }

    @Test
    public void xoayKhiDangLap_loiThiGiuChuVaLoi() {
        mau.insertNguoiThue(idB01, "Mẫu An", "1", null);
        openFormDaDien("Mẫu An");
        CountDownLatch khoa = holdBackground();
        scrollClick(R.id.btnLuu);
        // Trong lúc chờ ghi, phòng bị chuyển sang bảo trì: FR16.1 phải kiểm lại ngay lúc ghi.
        mau.batBaoTri(idB01);
        rotateToLandscape();
        khoa.countDown();
        waitVisible(R.string.loi_phong_khong_trong);
        rotateBackToPortrait();
        waitVisible(R.string.loi_phong_khong_trong);
        onView(withId(R.id.edtTienCoc)).check(matches(withText("2100000")));
        onView(withId(R.id.actNguoiDaiDien)).check(matches(withText("Mẫu An")));
        assertEquals(0, mau.count("HopDong", null));
    }

    @Test
    public void xoayKhiDangGiaHan_lichVanMo_luuXongDongHopVaBao() {
        openChiTiet(mau.insertHopDong(idB01, cachHomNay(10), null));
        scrollClick(R.id.btnGiaHan);
        inDialog(R.id.edtNgayKetThuc).perform(scrollTo(), click());
        moveCalendar(2098, 6, 30);
        rotateToLandscape();
        waitUntil(() -> inDialog(android.R.id.button1).perform(click()));
        waitUntil(() -> inDialog(R.id.edtNgayKetThuc).check(matches(withText("30/06/2098"))));

        CountDownLatch khoa = holdBackground();
        luuHop();
        checkDisabled(inDialog(android.R.id.button1), inDialog(android.R.id.button2));
        rotateBackToPortrait();
        khoa.countDown();
        waitText(context.getString(R.string.da_doi_ngay_ket_thuc, "30/06/2098"));
        waitUntil(() -> onView(withId(android.R.id.button1)).check(doesNotExist()));
        assertEquals(1, mau.count("HopDong", "ngayKetThuc = '2098-06-30'"));
    }

    @Test
    public void xoayKhiDangXoa_xoaXongDongManHinh() {
        mau.insertHopDong(idB01, "2099-12-31", null);
        open(new Intent(context, HopDongListActivity.class));
        openDong("B01, Người mẫu");
        scrollClick(R.id.btnXoa);
        CountDownLatch khoa = holdBackground();
        inDialog(android.R.id.button1).perform(click());
        rotateToLandscape();
        khoa.countDown();
        waitActivity(HopDongListActivity.class);
        assertEquals(0, mau.count("HopDong", null));
    }

    // ----- Phân quyền -----

    @Test
    public void khongPhaiChuTro_khongMoDuocHaiManHinh() {
        long id = mau.insertHopDong(idB01, "2099-12-31", null);
        mau.loginAs(TaiKhoan.VAI_TRO_ADMIN);
        open(new Intent(context, HopDongListActivity.class));
        waitActivity(LoginActivity.class);
        closeAllScreens();
        mau.loginAs(TaiKhoan.VAI_TRO_NGUOI_THUE);
        open(HopDongDetailActivity.newIntentXem(context, id));
        waitActivity(LoginActivity.class);
    }

    // ----- Hàm phụ -----

    private void open(Intent intent) {
        scenario = ActivityScenario.launch(intent);
    }

    private void openForm() {
        open(new Intent(context, HopDongListActivity.class));
        onView(withId(R.id.btnThem)).perform(click());
        waitActivity(HopDongDetailActivity.class);
    }

    /** Form đã điền đủ và đúng cho phòng B01. */
    private void openFormDaDien(String nguoiDaiDien) {
        openForm();
        choosePhong("B01, Dãy B");
        waitUntil(() -> onView(withId(R.id.actNguoiDaiDien)).check((v, loi) -> assertEquals(
                mau.count("NguoiThue", null), ((AutoCompleteTextView) v).getAdapter().getCount())));
        chooseItem(onView(withId(R.id.actNguoiDaiDien)), nguoiDaiDien);
        chooseDate(R.id.edtNgayBatDau, 2026, 12, 5);
        chooseDate(R.id.edtNgayKetThuc, 2099, 12, 5);
        type(R.id.edtGiaThue, "2100000");
        chooseItem(onView(withId(R.id.actCachThu)), context.getString(R.string.tra_sau));
        type(R.id.edtTienCoc, "2100000");
        type(R.id.edtSoXe, "0");
        type(R.id.edtChiSoDien, "0");
        type(R.id.edtChiSoNuoc, "0");
    }

    private void openChiTiet(long id) {
        open(HopDongDetailActivity.newIntentXem(context, id));
        waitUntil(() -> onView(withId(R.id.khoiChiTiet))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE))));
    }

    /** Danh sách phòng trống nạp xong thì nút Lưu mới sáng. */
    private static void choosePhong(String chu) {
        waitUntil(() -> onView(withId(R.id.btnLuu)).check(matches(isEnabled())));
        chooseItem(onView(withId(R.id.actPhong)), chu);
        onView(withId(R.id.actPhong)).check(matches(withText(chu)));
    }

    private static void chooseDateInDialog(int nam, int thang, int ngay) {
        inDialog(R.id.edtNgayKetThuc).perform(scrollTo(), click());
        moveCalendar(nam, thang, ngay);
        inDialog(android.R.id.button1).perform(click());
    }

    private static void waitInDialogText(String chu) {
        waitUntil(() -> onView(withText(chu)).inRoot(isDialog())
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE))));
    }

    private static void luuHop() {
        waitUntil(() -> inDialog(android.R.id.button1).check(matches(isEnabled())).perform(click()));
    }

    private String tenThang(String thang) {
        return context.getString(R.string.thang, FormatUtils.formatMonth(thang));
    }

    private void waitDoiGia(String thang, String gia) {
        String cau = context.getString(R.string.gia_tu_thang, FormatUtils.formatMonth(thang), gia);
        waitUntil(() -> onView(withId(R.id.tvDoiGia)).check(matches(withText(cau))));
    }

    /** Câu lỗi phải nhìn thấy trọn ngay trên màn hình, không phải tự cuộn đi tìm. */
    private static void saveAndWaitError(int idLoi) {
        scrollClick(R.id.btnLuu);
        waitUntil(() -> onView(withText(idLoi)).check(matches(isCompletelyDisplayed())));
    }

    /** Tên ở dòng danh sách. */
    private static Matcher<View> dong(String ten) {
        return allOf(withId(R.id.tvTen), withText(ten));
    }

    private static void waitDong(String ten) {
        waitUntil(() -> onView(dong(ten)).perform(scrollInList()));
    }

    private static void openDong(String ten) {
        waitUntil(() -> onView(dong(ten)).perform(scrollInList(), click()));
        waitActivity(HopDongDetailActivity.class);
        waitUntil(() -> onView(withId(R.id.khoiChiTiet))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE))));
    }

    /** Nhãn và câu nói số ngày phải nằm đúng trong thẻ của hợp đồng đó. */
    private static void checkDong(String ten, String nhan, String cau) {
        waitDong(ten);
        ViewInteraction the = onView(allOf(withId(R.id.dongHopDong), hasDescendant(withText(ten))));
        the.check(matches(allOf(hasDescendant(withText(nhan)), hasDescendant(withText(cau)))));
    }

    private static void checkAn(int... cacId) {
        for (int id : cacId) {
            onView(withId(id)).check(matches(withEffectiveVisibility(Visibility.GONE)));
        }
    }
}
