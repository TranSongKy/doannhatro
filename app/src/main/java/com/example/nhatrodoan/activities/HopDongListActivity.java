package com.example.nhatrodoan.activities;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.adapters.HopDongAdapter;
import com.example.nhatrodoan.models.HopDong;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.HopDongManager;
import com.example.nhatrodoan.utils.UiText;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/** MH07: mọi hợp đồng, chia nhóm hết hạn, sắp hết hạn, còn hạn, đã kết thúc. */
public class HopDongListActivity extends BaseActivity {

    private HopDongManager manager;
    private HopDongAdapter adapter;
    private View tvTrong;
    private View thanhCho;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!checkSession(TaiKhoan.VAI_TRO_CHU_TRO)) {
            return;
        }
        setContentView(R.layout.activity_hop_dong_list);
        manager = new HopDongManager(this);
        tvTrong = findViewById(R.id.tvTrong);
        thanhCho = findViewById(R.id.thanhCho);

        this.<MaterialToolbar>findViewById(R.id.toolbar).setNavigationOnClickListener(
                v -> getOnBackPressedDispatcher().onBackPressed());
        adapter = new HopDongAdapter(false,
                h -> startActivity(HopDongDetailActivity.newIntentXem(this, h.getId())));
        this.<RecyclerView>findViewById(R.id.rvHopDong).setAdapter(adapter);
        findViewById(R.id.btnThem).setOnClickListener(
                v -> startActivity(HopDongDetailActivity.newIntentThem(this)));
    }

    /** Đọc ở onStart để từ màn hợp đồng quay lại thì danh sách luôn mới. */
    @Override
    protected void onStart() {
        super.onStart();
        if (!isFinishing()) {
            thanhCho.setVisibility(View.VISIBLE);
            BackgroundTask.load(this, manager::getAll, this::showData, this::onLoadError);
        }
    }

    private void showData(List<HopDong> ds) {
        thanhCho.setVisibility(View.INVISIBLE);
        adapter.setData(ds);
        tvTrong.setVisibility(ds.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Neo phía trên nút nổi để không che nút. */
    private void onLoadError(RuntimeException e) {
        thanhCho.setVisibility(View.INVISIBLE);
        Snackbar.make(findViewById(R.id.btnThem), UiText.getLoi(e), Snackbar.LENGTH_LONG)
                .setAnchorView(R.id.btnThem).show();
    }
}
