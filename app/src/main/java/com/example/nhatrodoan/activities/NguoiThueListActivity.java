package com.example.nhatrodoan.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.adapters.NguoiThueAdapter;
import com.example.nhatrodoan.models.NguoiThue;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.NhaTroManager;
import com.example.nhatrodoan.utils.TextChangeWatcher;
import com.example.nhatrodoan.utils.UiText;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/** MH05: danh sách người thuê, chia nhóm đang ở và đã rời, tìm theo tên, số điện thoại, phòng. */
public class NguoiThueListActivity extends BaseActivity {

    private NhaTroManager manager;
    private NguoiThueAdapter adapter;
    private EditText edtTuKhoa;
    private TextView tvTrong;
    private View thanhCho;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!checkSession(TaiKhoan.VAI_TRO_CHU_TRO)) {
            return;
        }
        setContentView(R.layout.activity_nguoi_thue_list);
        manager = new NhaTroManager(this);
        edtTuKhoa = findViewById(R.id.edtTuKhoa);
        tvTrong = findViewById(R.id.tvTrong);
        thanhCho = findViewById(R.id.thanhCho);

        this.<MaterialToolbar>findViewById(R.id.toolbar).setNavigationOnClickListener(
                v -> getOnBackPressedDispatcher().onBackPressed());
        adapter = new NguoiThueAdapter(
                n -> startActivity(NguoiThueDetailActivity.newIntentXem(this, n.getId())));
        this.<RecyclerView>findViewById(R.id.rvNguoiThue).setAdapter(adapter);
        findViewById(R.id.btnThem).setOnClickListener(
                v -> startActivity(NguoiThueDetailActivity.newIntentThem(this)));
        edtTuKhoa.addTextChangedListener(new TextChangeWatcher(this::loadData));
    }

    /** Đọc ở onStart để từ hồ sơ quay lại thì danh sách luôn mới, từ khóa vẫn giữ nguyên. */
    @Override
    protected void onStart() {
        super.onStart();
        if (!isFinishing()) {
            loadData();
        }
    }

    private void loadData() {
        String tuKhoa = getText(edtTuKhoa);
        thanhCho.setVisibility(View.VISIBLE);
        BackgroundTask.load(this, () -> manager.searchNguoiThue(tuKhoa),
                ds -> showData(ds, !tuKhoa.trim().isEmpty()), this::onLoadError);
    }

    private void showData(List<NguoiThue> ds, boolean dangTim) {
        thanhCho.setVisibility(View.INVISIBLE);
        adapter.setData(ds);
        tvTrong.setVisibility(ds.isEmpty() ? View.VISIBLE : View.GONE);
        tvTrong.setText(dangTim ? R.string.khong_tim_thay_nguoi_thue : R.string.chua_co_nguoi_thue);
        tvTrong.setCompoundDrawablesRelativeWithIntrinsicBounds(0,
                dangTim ? R.drawable.hinh_khong_tim_thay : R.drawable.hinh_chua_co_nguoi, 0, 0);
    }

    /** Neo phía trên nút nổi để không che nút. */
    private void onLoadError(RuntimeException e) {
        thanhCho.setVisibility(View.INVISIBLE);
        Snackbar.make(findViewById(R.id.btnThem), UiText.getLoi(e), Snackbar.LENGTH_LONG)
                .setAnchorView(R.id.btnThem).show();
    }
}
