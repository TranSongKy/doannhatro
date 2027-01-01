package com.example.nhatrodoan.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.DayTro;
import com.example.nhatrodoan.models.Phong;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.DayPhongView;
import com.example.nhatrodoan.utils.NhaTroManager;
import com.example.nhatrodoan.utils.UiText;

import java.util.List;

/** MH02 Trang chính chủ trọ: các dãy phòng hôm nay ra sao. Tiền nợ, nhắc việc, biểu đồ thêm ở MD08, MD10. */
public class ChuTroMainActivity extends BaseMainActivity {

    private NhaTroManager manager;
    private View theDayPhong;
    private TextView tvPhongTrong;
    private TextView tvDemPhong;
    private DayPhongView hinhDayPhong;
    private View imgChuaCoPhong;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!openMainScreen(R.layout.activity_chu_tro_main, TaiKhoan.VAI_TRO_CHU_TRO, savedInstanceState)) {
            return;
        }
        manager = new NhaTroManager(this);
        theDayPhong = findViewById(R.id.theDayPhong);
        tvPhongTrong = findViewById(R.id.tvPhongTrong);
        tvDemPhong = findViewById(R.id.tvDemPhong);
        hinhDayPhong = findViewById(R.id.hinhDayPhong);
        imgChuaCoPhong = findViewById(R.id.imgChuaCoPhong);

        theDayPhong.setOnClickListener(v -> openDanhSachPhong());
        findViewById(R.id.btnDayPhong).setOnClickListener(v -> openDanhSachPhong());
        findViewById(R.id.btnNguoiThue).setOnClickListener(
                v -> startActivity(new Intent(this, NguoiThueListActivity.class)));
    }

    /** Đọc ở onStart để thêm, sửa phòng xong quay lại thì hình dãy phòng luôn mới. */
    @Override
    protected void onStart() {
        super.onStart();
        if (!isFinishing()) {
            // Từ khóa rỗng, không lọc trạng thái: lấy mọi dãy kèm mọi phòng.
            BackgroundTask.load(this, () -> manager.searchDayTro("", null), this::showDayPhong,
                    e -> showMessage(getString(UiText.getLoi(e))));
        }
    }

    private void openDanhSachPhong() {
        startActivity(new Intent(this, PhongListActivity.class));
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
}
