package com.example.nhatrodoan.activities;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.adapters.DayTroAdapter;
import com.example.nhatrodoan.models.DayTro;
import com.example.nhatrodoan.models.HoaDon;
import com.example.nhatrodoan.models.NhacChot;
import com.example.nhatrodoan.models.Phong;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.DayPhongView;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.HoaDonCalculator;
import com.example.nhatrodoan.utils.HoaDonManager;
import com.example.nhatrodoan.utils.HopDongManager;
import com.example.nhatrodoan.utils.NhaTroManager;
import com.example.nhatrodoan.utils.ThuTienManager;
import com.example.nhatrodoan.utils.UiText;
import com.google.android.material.color.MaterialColors;

import java.util.List;

/**
 * MH02 Trang chính chủ trọ: các dãy phòng hôm nay ra sao, khách nợ quá hạn bao nhiêu, hợp đồng nào sắp hết hạn,
 * tháng nào còn phòng chưa chốt điện nước, bảng giá dịch vụ.
 * Biểu đồ thu thêm ở MD10.
 */
public class ChuTroMainActivity extends BaseMainActivity {

    private static final String KEY_BANG_GIA = "bangGia";

    private NhaTroManager manager;
    private HopDongManager hopDongManager;
    private HoaDonManager hoaDonManager;
    private ThuTienManager thuTienManager;
    private View theDayPhong;
    private TextView tvPhongTrong;
    private TextView tvDemPhong;
    private DayPhongView hinhDayPhong;
    private View imgChuaCoPhong;
    private View theNo;
    private LinearLayout khoiNo;
    private TextView tvTongNo;
    private TextView tvSoPhongNo;
    private View btnXemNo;
    private View theNhacHopDong;
    private TextView tvNhacHopDong;
    private View theNhacChot;
    private TextView tvNhacChot;
    private DichVuDialog hopBangGia;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!openMainScreen(R.layout.activity_chu_tro_main, TaiKhoan.VAI_TRO_CHU_TRO, savedInstanceState)) {
            return;
        }
        manager = new NhaTroManager(this);
        hopDongManager = new HopDongManager(this);
        hoaDonManager = new HoaDonManager(this);
        thuTienManager = new ThuTienManager(this);
        theDayPhong = findViewById(R.id.theDayPhong);
        tvPhongTrong = findViewById(R.id.tvPhongTrong);
        tvDemPhong = findViewById(R.id.tvDemPhong);
        hinhDayPhong = findViewById(R.id.hinhDayPhong);
        imgChuaCoPhong = findViewById(R.id.imgChuaCoPhong);
        theNo = findViewById(R.id.theNo);
        khoiNo = findViewById(R.id.khoiNo);
        tvTongNo = findViewById(R.id.tvTongNo);
        tvSoPhongNo = findViewById(R.id.tvSoPhongNo);
        btnXemNo = findViewById(R.id.btnXemNo);
        theNhacHopDong = findViewById(R.id.theNhacHopDong);
        tvNhacHopDong = findViewById(R.id.tvNhacHopDong);
        theNhacChot = findViewById(R.id.theNhacChot);
        tvNhacChot = findViewById(R.id.tvNhacChot);

        theDayPhong.setOnClickListener(v -> openDanhSachPhong());
        findViewById(R.id.btnDayPhong).setOnClickListener(v -> openDanhSachPhong());
        findViewById(R.id.btnNguoiThue).setOnClickListener(
                v -> startActivity(new Intent(this, NguoiThueListActivity.class)));
        setHuongKhoiNo(getResources().getConfiguration());
        btnXemNo.setOnClickListener(v -> startActivity(HoaDonListActivity.newIntentXemNo(this)));
        theNhacHopDong.setOnClickListener(v -> openDanhSachHopDong());
        findViewById(R.id.btnHopDong).setOnClickListener(v -> openDanhSachHopDong());

        findViewById(R.id.btnChotDienNuoc).setOnClickListener(v -> openChotDienNuoc(null));
        findViewById(R.id.btnHoaDon).setOnClickListener(
                v -> startActivity(new Intent(this, HoaDonListActivity.class)));

        hopBangGia = new DichVuDialog(this, hoaDonManager,
                () -> showSnackbar(findViewById(R.id.btnBangGia), getString(R.string.da_luu_bang_gia)),
                this::onLoadError);
        findViewById(R.id.btnBangGia).setOnClickListener(v -> hopBangGia.open(null));
        if (savedInstanceState != null && savedInstanceState.containsKey(KEY_BANG_GIA)) {
            hopBangGia.open(savedInstanceState.getBundle(KEY_BANG_GIA));
        }
    }

    /** Đọc ở onStart để thêm, sửa phòng hay hợp đồng xong quay lại thì số liệu luôn mới. */
    @Override
    protected void onStart() {
        super.onStart();
        if (!isFinishing()) {
            // Từ khóa rỗng, không lọc trạng thái: lấy mọi dãy kèm mọi phòng.
            BackgroundTask.load(this, () -> manager.searchDayTro("", null), this::showDayPhong, this::onLoadError);
            BackgroundTask.load(this, thuTienManager::getHoaDonConNo, this::showNo, this::onLoadError);
            BackgroundTask.load(this, () -> hopDongManager.getSapHetHan().size(),
                    this::showNhacHopDong, this::onLoadError);
            BackgroundTask.load(this, hoaDonManager::getNhacChot, this::showNhacChot, this::onLoadError);
        }
    }

    private void onLoadError(RuntimeException e) {
        showMessage(UiText.getCauLoi(this, e));
    }

    private void openDanhSachPhong() {
        startActivity(new Intent(this, PhongListActivity.class));
    }

    private void openDanhSachHopDong() {
        startActivity(new Intent(this, HopDongListActivity.class));
    }

    /** @param ky tháng cần mở, null thì màn kia tự chọn */
    private void openChotDienNuoc(@Nullable String ky) {
        startActivity(ChiSoDienNuocActivity.newIntent(this, ky));
    }

    /** nhac là null khi Admin chưa đặt ngày chốt, hoặc mọi phòng đã chốt (FR105.1). */
    private void showNhacChot(@Nullable NhacChot nhac) {
        theNhacChot.setVisibility(nhac == null ? View.GONE : View.VISIBLE);
        if (nhac != null) {
            tvNhacChot.setText(getString(R.string.nhac_chot, FormatUtils.formatMonth(nhac.getKy()),
                    nhac.getSoPhongChuaChot(), nhac.getNgayChot()));
            theNhacChot.setOnClickListener(v -> openChotDienNuoc(nhac.getKy()));
        }
    }

    /** FR68.2. Không ai nợ vẫn hiện 0đ để chủ trọ biết là đã thu đủ, chỉ bỏ màu đỏ và nút. */
    private void showNo(List<HoaDon> ds) {
        boolean coNo = !ds.isEmpty();
        tvTongNo.setText(FormatUtils.formatMoney(HoaDonCalculator.calcTongNo(ds)));
        tvTongNo.setTextColor(MaterialColors.getColor(tvTongNo, coNo
                ? androidx.appcompat.R.attr.colorError : com.google.android.material.R.attr.colorOnSurface));
        tvSoPhongNo.setText(coNo ? getString(R.string.so_phong_no, HoaDonCalculator.countPhong(ds))
                : getString(R.string.khong_phong_nao_no));
        btnXemNo.setVisibility(coNo ? View.VISIBLE : View.GONE);
        theNo.setVisibility(View.VISIBLE);
    }

    /** Cùng mức với thẻ hóa đơn (TheHoaDon.setHuongKhoiTong): hẹp quá thì nút xuống dưới số tiền. */
    private void setHuongKhoiNo(Configuration may) {
        boolean hep = DayTroAdapter.getSoCot(may.screenWidthDp, may.fontScale) == 1;
        khoiNo.setOrientation(hep ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        khoiNo.setGravity(hep ? Gravity.START : Gravity.CENTER_VERTICAL);
    }

    /** Xoay máy không dựng lại màn hình (configChanges) nên phải tự xếp lại thẻ nợ. */
    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (khoiNo != null) {
            setHuongKhoiNo(newConfig);
        }
    }

    /** Không có hợp đồng nào sắp hết hạn thì ẩn cả thẻ (FR68.3). */
    private void showNhacHopDong(int soHopDong) {
        theNhacHopDong.setVisibility(soHopDong == 0 ? View.GONE : View.VISIBLE);
        tvNhacHopDong.setText(getString(R.string.nhac_sap_het_han, soHopDong));
    }

    private void showDayPhong(List<DayTro> ds) {
        int trong = countPhong(ds, Phong.TRANG_THAI_TRONG);
        int dangThue = countPhong(ds, Phong.TRANG_THAI_DANG_THUE);
        int baoTri = countPhong(ds, Phong.TRANG_THAI_BAO_TRI);
        boolean chuaCoPhong = trong + dangThue + baoTri == 0;
        if (chuaCoPhong) {
            tvPhongTrong.setText(R.string.chua_co_phong);
            tvDemPhong.setText(R.string.chua_co_phong_goi_y);
        } else {
            tvPhongTrong.setText(trong == 0
                    ? getString(R.string.het_phong_trong) : getString(R.string.con_phong_trong, trong));
            tvDemPhong.setText(baoTri == 0
                    ? getString(R.string.dem_phong_dang_thue, dangThue)
                    : getString(R.string.dem_phong, dangThue, baoTri));
        }
        hinhDayPhong.setData(ds);
        imgChuaCoPhong.setVisibility(chuaCoPhong ? View.VISIBLE : View.GONE);
        theDayPhong.setVisibility(View.VISIBLE);
    }

    private static int countPhong(List<DayTro> ds, String trangThai) {
        int dem = 0;
        for (DayTro d : ds) {
            for (Phong p : d.getDsPhong()) {
                if (trangThai.equals(p.getTrangThai())) {
                    dem++;
                }
            }
        }
        return dem;
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (hopBangGia != null && hopBangGia.isShowing()) {
            outState.putBundle(KEY_BANG_GIA, hopBangGia.saveState());
        }
    }

    @Override
    protected void onDestroy() {
        if (hopBangGia != null) {
            hopBangGia.dismiss();
        }
        super.onDestroy();
    }
}
