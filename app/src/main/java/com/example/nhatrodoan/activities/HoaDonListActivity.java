package com.example.nhatrodoan.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.adapters.HoaDonAdapter;
import com.example.nhatrodoan.models.HoaDon;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.DateUtils;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.HoaDonCalculator;
import com.example.nhatrodoan.utils.HoaDonManager;
import com.example.nhatrodoan.utils.UiText;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

/** MH10 Danh sách hóa đơn: chọn tháng, thấy phòng nào chưa lập và còn thiếu gì, phòng nào đã lập. */
public class HoaDonListActivity extends BaseActivity {

    private static final String KEY_KY = "ky";
    private static final String KEY_BANG_GIA = "hopBangGia";

    private HoaDonManager manager;
    private HoaDonAdapter adapter;
    private View thanhCho;
    private TextView tvTrong;
    private TextInputLayout tilKy;
    private MaterialAutoCompleteTextView actKy;
    private DichVuDialog hopBangGia;

    /** Tháng đang xem, null là chưa biết, phải hỏi HoaDonManager. */
    private String ky;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!checkSession(TaiKhoan.VAI_TRO_CHU_TRO)) {
            return;
        }
        setContentView(R.layout.activity_hoa_don_list);
        manager = new HoaDonManager(this);
        thanhCho = findViewById(R.id.thanhCho);
        tvTrong = findViewById(R.id.tvTrong);
        tilKy = findViewById(R.id.tilKy);
        actKy = findViewById(R.id.actKy);
        this.<MaterialToolbar>findViewById(R.id.toolbar).setNavigationOnClickListener(
                v -> getOnBackPressedDispatcher().onBackPressed());
        adapter = new HoaDonAdapter(this::onHoaDonClick);
        this.<RecyclerView>findViewById(R.id.rvHoaDon).setAdapter(adapter);
        hopBangGia = new DichVuDialog(this, manager, () -> {
            showMessage(getString(R.string.da_luu_bang_gia));
            loadHoaDon();
        }, this::onLoadError);
        if (savedInstanceState != null) {
            ky = savedInstanceState.getString(KEY_KY);
            if (savedInstanceState.containsKey(KEY_BANG_GIA)) {
                hopBangGia.open(savedInstanceState.getBundle(KEY_BANG_GIA));
            }
        }
    }

    /** Đọc ở onStart để lập, xóa hóa đơn hay chốt điện nước xong quay lại thì danh sách luôn mới. */
    @Override
    protected void onStart() {
        super.onStart();
        if (isFinishing()) {
            return;
        }
        BackgroundTask.load(this, manager::getCacKyHoaDon, this::showCacKy, this::onLoadError);
        if (ky == null) {
            BackgroundTask.load(this, manager::getKyHoaDonMacDinh, this::showKy, this::onLoadError);
        } else {
            showKy(ky);
        }
    }

    /** Chưa có hợp đồng nào thì không có tháng nào để chọn, chỉ để lại câu hướng dẫn. */
    private void showCacKy(List<String> cacKy) {
        tilKy.setVisibility(cacKy.isEmpty() ? View.GONE : View.VISIBLE);
        tvTrong.setText(cacKy.isEmpty() ? R.string.chua_co_hoa_don : R.string.thang_chua_co_hoa_don);
        List<String> dsChu = new ArrayList<>();
        for (String k : cacKy) {
            dsChu.add(getTenKy(k));
        }
        HopDongForm.setDropdown(this, actKy, dsChu);
        actKy.setOnItemClickListener((ds, dong, viTri, id) -> showKy(cacKy.get(viTri)));
    }

    private void showKy(String kyMoi) {
        ky = kyMoi;
        // false: chỉ đặt chữ, không lọc danh sách thả xuống theo chữ này.
        actKy.setText(getTenKy(ky), false);
        String ngayLapDuoc = HoaDonCalculator.getNgayLapSomNhat(ky);
        boolean chuaHetThang = DateUtils.today().compareTo(ngayLapDuoc) < 0;
        tilKy.setHelperText(chuaHetThang
                ? getString(R.string.lap_duoc_tu_ngay, FormatUtils.formatDate(ngayLapDuoc)) : null);
        loadHoaDon();
    }

    private String getTenKy(String k) {
        return getString(R.string.thang, FormatUtils.formatMonth(k));
    }

    private void loadHoaDon() {
        String kyDangDoc = ky;
        thanhCho.setVisibility(View.VISIBLE);
        BackgroundTask.load(this, () -> manager.getHoaDonTheoKy(kyDangDoc), ds -> {
            // Trong lúc đọc mà đã chọn tháng khác thì bỏ kết quả cũ.
            if (kyDangDoc.equals(ky)) {
                showHoaDon(ds);
            }
        }, this::onLoadError);
    }

    private void showHoaDon(List<HoaDon> ds) {
        thanhCho.setVisibility(View.INVISIBLE);
        adapter.setData(ds);
        tvTrong.setVisibility(ds.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Chưa lập được thì đưa chủ trọ tới đúng việc phải làm trước. */
    private void onHoaDonClick(HoaDon hd) {
        if (hd.isDaLap()) {
            startActivity(HoaDonDetailActivity.newIntentXem(this, hd.getId()));
        } else if (hd.getCanLamTruoc() == null) {
            startActivity(HoaDonDetailActivity.newIntentLap(this, hd.getIdHopDong(), hd.getKy()));
        } else if (HoaDon.CAN_LAP_KY_TRUOC.equals(hd.getCanLamTruoc())) {
            showKy(hd.getKyCanLamTruoc());
        } else if (HoaDon.CAN_CHOT_CHI_SO.equals(hd.getCanLamTruoc())) {
            startActivity(ChiSoDienNuocActivity.newIntent(this, hd.getKyCanLamTruoc()));
        } else {
            hopBangGia.open(null);
        }
    }

    private void onLoadError(RuntimeException e) {
        thanhCho.setVisibility(View.INVISIBLE);
        showMessage(UiText.getCauLoi(this, e));
    }

    /** Màn này không có nút ở cuối, neo vào thanh trên cùng thì câu báo nằm ở đáy màn. */
    private void showMessage(String cauBao) {
        showSnackbar(findViewById(R.id.toolbar), cauBao);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_KY, ky);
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
