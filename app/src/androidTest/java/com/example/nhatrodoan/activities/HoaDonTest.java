package com.example.nhatrodoan.activities;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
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
import static com.example.nhatrodoan.activities.ManHinhHelper.type;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitActivity;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitInDialog;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitText;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitUntil;
import static com.example.nhatrodoan.activities.ManHinhHelper.waitVisible;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.view.View;
import android.widget.AutoCompleteTextView;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.Espresso;
import androidx.test.espresso.matcher.ViewMatchers.Visibility;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.nhatrodoan.DuLieuMau;
import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.HopDong;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.DateUtils;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.HoaDonImage;
import com.example.nhatrodoan.utils.HoaDonManager;
import com.example.nhatrodoan.utils.HoaDonText;
import com.example.nhatrodoan.utils.SessionManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.CountDownLatch;

/**
 * Bấm thử MH10, MH11 (FR40, FR47, FR57, FR94).
 * CẢNH BÁO: mỗi test xóa hết dữ liệu trong ứng dụng. Mọi tên, số tiền ở đây là DỮ LIỆU MẪU.
 */
@RunWith(AndroidJUnit4.class)
public class HoaDonTest {

    private final Context context = ApplicationProvider.getApplicationContext();
    private final DuLieuMau mau = new DuLieuMau(context);
    private final HoaDonManager manager = new HoaDonManager(context);
    private ActivityScenario<? extends Activity> scenario;
    private long idDay;
    /** Phòng B01 của case: trả sau, giá 2.200.000đ, 2 xe, vào ở từ 2 tháng trước với số 1250 và 310. */
    private long idB01;

    @Before
    public void setUp() {
        mau.clearAll();
        mau.loginAs(TaiKhoan.VAI_TRO_CHU_TRO);
        mau.insertBangGiaCase();
        idDay = mau.insertDay("Dãy B");
        idB01 = mau.insertHopDongTuThang(mau.insertPhong(idDay, "B01", 2_200_000), thangTruoc(2));
        mau.updateHopDong(idB01, 2_200_000, 2, HopDong.CACH_THU_TRA_SAU, thangTruoc(2) + "-01");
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

    /** Ca T1, S2: từ trang chính, đi hết các việc phải làm trước rồi lập hóa đơn 2.692.372đ. */
    @Test
    public void tuTrangChinh_chotRoiLap_xemTruocKhopCase() {
        open(new Intent(context, ChuTroMainActivity.class));
        scrollClick(R.id.btnHoaDon);
        waitActivity(HoaDonListActivity.class);
        waitKy(1);
        clickDong(text(R.string.can_lap_ky_truoc, ten(2)));
        waitKy(2);
        clickDong(text(R.string.can_chot_chi_so));
        waitActivity(ChiSoDienNuocActivity.class);
        mau.insertChiSo(idB01, thangTruoc(2), 1342, 318);
        Espresso.pressBack();
        waitText(text(R.string.nhom_chua_lap, 1));
        clickDong(text(R.string.du_so_lieu));

        waitActivity(HoaDonDetailActivity.class);
        waitThe("2.692.372đ");
        waitText(text(R.string.cach_tinh_dien, 1250, 1342, 92, "2.091đ"));
        waitText(text(R.string.cach_tinh_nuoc, 310, 318, 8, "15.000đ"));
        waitText(text(R.string.cach_tinh_gui_xe, 2, "50.000đ"));
        checkChu(R.id.tvPhong, "Phòng B01");
        checkChu(R.id.tvKy, text(R.string.thang, ten(2)));
        checkChu(R.id.tvNgayLap, FormatUtils.formatDate(DateUtils.today()));
        checkChu(R.id.tvHanDong, "05/" + ten(1));
        // Trả sau, ở trọn tháng thì không sửa tiền phòng được. Chưa có cấu hình thì không có tên nhà trọ.
        checkAn(R.id.tilTienPhong, R.id.tvTrangThai, R.id.khoiDaLuu, R.id.tvTenNhaTro);
        assertEquals("Xem trước chưa lưu gì", 0, mau.count("HoaDon", null));

        scrollClick(R.id.btnLuu);
        waitText(text(R.string.da_luu_hoa_don, "B01", "tháng " + ten(2)));
        waitUntil(() -> checkHien(R.id.khoiDaLuu, R.id.tvTrangThai));
        checkAn(R.id.khoiXemTruoc);
        assertEquals(1, mau.count("HoaDon", "loaiHoaDon = 'THEO_KY' AND ky = ? AND ngayLap = ?",
                thangTruoc(2), DateUtils.today()));
        assertEquals(6, mau.count("ChiTietHoaDon", null));
        assertEquals(1, mau.count("NhatKyHoatDong", "hanhDong = 'Lập hóa đơn'"));
        Espresso.pressBack();
        waitText(text(R.string.nhom_da_lap, 1));
        waitText("2.692.372đ");
        chooseKy(1);
        waitText(text(R.string.can_chot_chi_so));
    }

    /** FR47.1: vào ở giữa tháng, sửa tiền phòng trước khi lưu. Số đang gõ còn nguyên khi dựng lại màn hình. */
    @Test
    public void thangKhongTron_suaTienPhong_theTinhLai_giuSoKhiDungLai() {
        String ngay10 = thangTruoc(2) + "-10";
        mau.updateHopDong(idB01, 2_200_000, 0, HopDong.CACH_THU_TRA_SAU, ngay10);
        mau.insertChiSo(idB01, thangTruoc(2), 1250, 310);
        String ky = thangTruoc(2);
        long appTinh = manager.previewTheoKy(idB01, ky).getDsChiTiet().get(0).getThanhTien();
        int soNgayThang = DateUtils.getSoNgayTrongThang(ky);
        openXemTruoc();
        // Không dùng điện nước, không gửi xe: chỉ thêm internet 50.000đ và rác 30.000đ.
        waitThe(FormatUtils.formatMoney(appTinh + 80_000));
        waitText(text(R.string.cach_tinh_theo_ngay, ten(2), "2.200.000đ", soNgayThang - 9, soNgayThang));

        type(R.id.edtTienPhong, "1500000");
        waitThe("1.580.000đ");
        waitText(text(R.string.cach_tinh_thoa_thuan, ten(2), soNgayThang - 9, soNgayThang));
        recreateScreen();
        waitThe("1.580.000đ");
        type(R.id.edtTienPhong, "");
        waitThe(FormatUtils.formatMoney(appTinh + 80_000));
        type(R.id.edtTienPhong, "100000001");
        scrollClick(R.id.btnLuu);
        waitVisible(R.string.loi_tien_phong_qua_lon);
        assertEquals(0, mau.count("HoaDon", null));
        type(R.id.edtTienPhong, "1500000");
        scrollClick(R.id.btnLuu);
        waitUntil(() -> checkHien(R.id.khoiDaLuu));
        assertEquals(1, mau.count("ChiTietHoaDon", "loaiKhoan = 'TIEN_PHONG' AND thanhTien = 1500000"));
        // Lưu rồi mà màn bị dựng lại thì phải mở hóa đơn đã lưu.
        recreateScreen();
        waitThe("1.580.000đ");
        checkAn(R.id.khoiXemTruoc);
    }

    /** FR94, FR94.2: chỉ xóa được hóa đơn mới nhất, chưa thu tiền. Hóa đơn nhận phòng không có nút xóa. */
    @Test
    public void xoa_chiHoaDonMoiNhatChuaThu() {
        mau.insertChiSo(idB01, thangTruoc(2), 1342, 318);
        mau.insertChiSo(idB01, thangTruoc(1), 1400, 325);
        long cu = manager.insertTheoKy(idB01, thangTruoc(2), null);
        long moi = manager.insertTheoKy(idB01, thangTruoc(1), null);
        open(HoaDonDetailActivity.newIntentXem(context, cu));
        scrollClick(R.id.btnXoa);
        waitHop(text(R.string.xoa_hoa_don_hoi, "B01", "tháng " + ten(2)));
        inDialog(android.R.id.button1).perform(click());
        waitHop(text(R.string.loi_xoa_hoa_don_cu, ten(1)));
        inDialog(android.R.id.button2).perform(click());
        assertEquals(2, mau.count("HoaDon", null));
        closeAllScreens();

        open(new Intent(context, HoaDonListActivity.class));
        waitKy(1);
        waitText(text(R.string.nhom_da_lap, 1));
        onView(withId(R.id.dongHoaDon)).perform(click());
        waitActivity(HoaDonDetailActivity.class);
        scrollClick(R.id.btnXoa);
        waitInDialog(R.string.xoa_hoa_don_giai_thich);
        inDialog(android.R.id.button1).perform(click());
        waitActivity(HoaDonListActivity.class);
        waitText(text(R.string.du_so_lieu));
        assertEquals(0, mau.count("HoaDon", "id = ?", String.valueOf(moi)));
        assertEquals("Chỉ số đã chốt vẫn còn", 2, mau.count("ChiSoDienNuoc", null));
        assertEquals(1, mau.count("NhatKyHoatDong", "hanhDong = 'Xóa hóa đơn'"));
    }

    /** FR57: bản chữ đủ các dòng, có tên nhà trọ khi đã cấu hình. Bấm nút thì Android mở bảng chọn app. */
    @Test
    public void chiaSe_chuVaAnh_moBangChonApp() {
        mau.insertCauHinh(1);
        mau.insertChiSo(idB01, thangTruoc(2), 1342, 318);
        long id = manager.insertTheoKy(idB01, thangTruoc(2), null);
        String chu = HoaDonText.buildShareText(context, manager.getById(id), manager.getTenNhaTro());
        assertEquals("Nhà trọ Minh Khang (mẫu)\n"
                + "Hóa đơn phòng B01, tháng " + ten(2) + "\n"
                + "Người đại diện: Người mẫu\n"
                + "Ngày lập: " + FormatUtils.formatDate(DateUtils.today()) + "\n"
                + "Hạn đóng: 05/" + ten(1) + "\n\n"
                + "Tiền phòng: 2.200.000đ\n"
                + "Điện (1250 → 1342, 92 kWh × 2.091đ): 192.372đ\n"
                + "Nước (310 → 318, 8 m³ × 15.000đ): 120.000đ\n"
                + "Internet: 50.000đ\n"
                + "Rác: 30.000đ\n"
                + "Gửi xe (2 xe × 50.000đ): 100.000đ\n\n"
                + "Tổng cộng: 2.692.372đ", chu.replace('\u00A0', ' '));

        open(HoaDonDetailActivity.newIntentXem(context, id));
        waitThe("2.692.372đ");
        checkChu(R.id.tvTenNhaTro, "Nhà trọ Minh Khang (mẫu)");
        checkMoBangChon(R.id.btnChiaSeChu);
        checkMoBangChon(R.id.btnChiaSeAnh);
        checkHien(R.id.tvTrangThai);
        File[] anh = new File(context.getCacheDir(), "hoa_don").listFiles();
        assertNotNull(anh);
        assertEquals("Chỉ giữ ảnh mới nhất", 1, anh.length);
        View khoi = getResumed().findViewById(R.id.noiDungHoaDon);
        Bitmap doc = BitmapFactory.decodeFile(anh[0].getPath());
        assertEquals(khoi.getWidth(), doc.getWidth());
        assertEquals(khoi.getHeight(), doc.getHeight());
    }

    /** M7-02: máy để giao diện tối thì ảnh gửi người thuê vẫn y như ảnh của máy để giao diện sáng. */
    @Test
    public void anhChiaSe_luonNenSang() {
        mau.insertChiSo(idB01, thangTruoc(2), 1342, 318);
        long id = manager.insertTheoKy(idB01, thangTruoc(2), null);
        Bitmap mayDeSang = shareAnh(id);
        setNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        try {
            Bitmap mayDeToi = shareAnh(id);
            assertEquals("Góc dưới bên trái là nền thẻ", Color.WHITE, mayDeToi.getPixel(1, mayDeToi.getHeight() - 2));
            assertTrue("Hai ảnh giống nhau từng điểm", mayDeSang.sameAs(mayDeToi));
        } finally {
            setNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
    }

    /** App khác chỉ đọc được ảnh qua địa chỉ content://. */
    @Test
    public void anhChiaSe_docDuocQuaFileProvider() throws IOException {
        Bitmap anh = Bitmap.createBitmap(3, 2, Bitmap.Config.ARGB_8888);
        anh.eraseColor(Color.RED);
        Uri uri = HoaDonImage.save(context, anh);
        assertEquals("content", uri.getScheme());
        assertEquals("image/png", context.getContentResolver().getType(uri));
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            Bitmap doc = BitmapFactory.decodeStream(in);
            assertEquals(3, doc.getWidth());
            assertEquals(Color.RED, doc.getPixel(0, 0));
        }
    }

    @Test
    public void xoayLucDangLuu_khoaNut_luuMotLan() {
        mau.insertChiSo(idB01, thangTruoc(2), 1342, 318);
        openXemTruoc();
        waitThe("2.692.372đ");
        Activity truoc = getResumed();
        CountDownLatch khoa = holdBackground();
        scrollClick(R.id.btnLuu);
        checkDisabled(onView(withId(R.id.btnLuu)));
        Espresso.pressBack();
        rotateToLandscape();
        khoa.countDown();
        waitUntil(() -> checkHien(R.id.khoiDaLuu));
        assertSame("Xoay máy không dựng lại màn hình", truoc, getResumed());
        assertEquals(1, mau.count("HoaDon", null));
    }

    /** FR40.3, KT6: tháng chưa hết thì chỉ nhắc ngày, thiếu bảng giá thì nói rõ. */
    @Test
    public void thangChuaHet_thieuBangGia_chuaCoHopDong_deuNoiRo() {
        mau.insertChiSo(idB01, thangTruoc(2), 1342, 318);
        open(new Intent(context, HoaDonListActivity.class));
        waitKy(1);
        chooseKy(0);
        waitText(text(R.string.lap_duoc_tu_ngay,
                "01/" + FormatUtils.formatMonth(DateUtils.getNextMonth(thangTruoc(0)))));
        waitVisible(R.string.thang_chua_co_hoa_don);
        closeAllScreens();

        mau.clearAll();
        open(new Intent(context, HoaDonListActivity.class));
        waitVisible(R.string.chua_co_hoa_don);
        checkAn(R.id.tilKy);
        closeAllScreens();

        long id = mau.insertHopDongTuThang(mau.insertPhong(mau.insertDay("Dãy C"), "C01", 1), thangTruoc(1));
        mau.insertChiSo(id, thangTruoc(1), 1300, 320);
        open(new Intent(context, HoaDonListActivity.class));
        clickDong(text(R.string.can_luu_bang_gia));
        waitInDialog(R.string.bang_gia);
        for (int o : new int[]{R.id.edtGiaNuoc, R.id.edtGiaInternet, R.id.edtGiaRac, R.id.edtGiaGuiXe}) {
            type(o, "15000");
        }
        recreateScreen();
        waitInDialog(R.string.bang_gia);
        inDialog(android.R.id.button1).perform(click());
        waitText(text(R.string.da_luu_bang_gia));
        waitText(text(R.string.du_so_lieu));
    }

    /** FR49, FR94.2: hóa đơn nhận phòng nằm ở tháng vào ở, không có nút xóa. Ba nhãn thu tiền hiện đúng. */
    @Test
    public void nhanPhong_vaNhanThuTien() {
        mau.updateHopDong(idB01, 2_200_000, 0, HopDong.CACH_THU_TRA_TRUOC, thangTruoc(2) + "-01");
        mau.insertHoaDonNhanPhong(idB01, 2_200_000);
        open(new Intent(context, HoaDonListActivity.class));
        waitKy(1);
        chooseKy(2);
        String nhanPhong = text(R.string.nhan_phong_thang, ten(2));
        waitText(nhanPhong);
        waitText(text(R.string.hoa_don_qua_han));
        onView(withText(nhanPhong)).perform(click());
        waitActivity(HoaDonDetailActivity.class);
        waitThe("2.200.000đ");
        waitText(text(R.string.cach_tinh_tra_truoc, ten(2)));
        checkAn(R.id.btnXoa);
        Espresso.pressBack();
        waitActivity(HoaDonListActivity.class);
        mau.insertThanhToan(mau.getIdHoaDonNhanPhong(idB01), 2_200_000);
        chooseKy(1);
        chooseKy(2);
        waitText(text(R.string.hoa_don_da_thu));
    }

    @Test
    public void khongPhaiChuTro_khongVaoDuoc() {
        for (Intent i : new Intent[]{new Intent(context, HoaDonListActivity.class),
                HoaDonDetailActivity.newIntentLap(context, idB01, thangTruoc(2))}) {
            for (String vaiTro : new String[]{TaiKhoan.VAI_TRO_NGUOI_THUE, TaiKhoan.VAI_TRO_ADMIN}) {
                mau.loginAs(vaiTro);
                context.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                waitActivity(LoginActivity.class);
                closeAllScreens();
            }
        }
    }

    // ----- Hàm phụ -----

    private void open(Intent intent) {
        scenario = ActivityScenario.launch(intent);
    }

    private void openXemTruoc() {
        open(HoaDonDetailActivity.newIntentLap(context, idB01, thangTruoc(2)));
    }

    /** Chặn không cho bảng chọn app mở ra thật, chỉ đếm xem app có gọi đúng một lần không. */
    private static void checkMoBangChon(int idNut) {
        Instrumentation may = InstrumentationRegistry.getInstrumentation();
        Instrumentation.ActivityMonitor theoDoi = may.addMonitor(
                new IntentFilter(Intent.ACTION_CHOOSER), new Instrumentation.ActivityResult(0, null), true);
        scrollClick(idNut);
        waitUntil(() -> assertEquals(1, theoDoi.getHits()));
        may.removeMonitor(theoDoi);
    }

    /** Mở hóa đơn, bấm chia sẻ ảnh rồi đọc lại file vừa tạo. */
    private Bitmap shareAnh(long id) {
        open(HoaDonDetailActivity.newIntentXem(context, id));
        waitThe("2.692.372đ");
        checkMoBangChon(R.id.btnChiaSeAnh);
        File[] anh = new File(context.getCacheDir(), "hoa_don").listFiles();
        closeAllScreens();
        return BitmapFactory.decodeFile(anh[0].getPath());
    }

    private static void setNightMode(int cheDo) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(
                () -> AppCompatDelegate.setDefaultNightMode(cheDo));
    }

    private static void waitThe(String tong) {
        waitUntil(() -> checkChu(R.id.tvTongTien, tong));
    }

    private static void checkChu(int id, String chu) {
        onView(withId(id)).check(matches(withText(chu)));
    }

    private static void checkAn(int... cacId) {
        for (int id : cacId) {
            onView(withId(id)).check(matches(withEffectiveVisibility(Visibility.GONE)));
        }
    }

    private static void checkHien(int... cacId) {
        for (int id : cacId) {
            onView(withId(id)).check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
        }
    }

    private static void waitHop(String chu) {
        waitUntil(() -> onView(withText(chu)).inRoot(isDialog())
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE))));
    }

    private static void clickDong(String chu) {
        waitText(chu);
        onView(withText(chu)).perform(click());
    }

    private String text(int id, Object... thamSo) {
        return context.getString(id, thamSo);
    }

    private static String ten(int soThangTruoc) {
        return FormatUtils.formatMonth(thangTruoc(soThangTruoc));
    }

    private void waitKy(int soThangTruoc) {
        waitUntil(() -> checkChu(R.id.actKy, text(R.string.thang, ten(soThangTruoc))));
    }

    private void chooseKy(int soThangTruoc) {
        // Chờ danh sách tháng đọc xong rồi mới chạm.
        waitUntil(() -> onView(withId(R.id.actKy)).check((v, loi) -> assertNotNull(
                ((AutoCompleteTextView) v).getAdapter())));
        chooseVisibleItem(onView(withId(R.id.actKy)), text(R.string.thang, ten(soThangTruoc)));
        waitKy(soThangTruoc);
    }
}
