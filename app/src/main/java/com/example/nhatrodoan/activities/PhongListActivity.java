package com.example.nhatrodoan.activities;

import android.annotation.SuppressLint;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.adapters.DayTroAdapter;
import com.example.nhatrodoan.models.DayTro;
import com.example.nhatrodoan.models.Phong;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.NhaTroManager;
import com.example.nhatrodoan.utils.TextChangeWatcher;
import com.example.nhatrodoan.utils.UiText;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/** MH03: xem phòng theo dãy, tìm, lọc trạng thái, thêm, sửa, xóa dãy. */
public class PhongListActivity extends BaseActivity {

    private static final String KEY_FORM = "form";
    private static final String KEY_ID_SUA = "idSua";

    private NhaTroManager manager;
    private DayTroAdapter adapter;
    private EditText edtTuKhoa;
    private ChipGroup cgTrangThai;
    private TextView tvTrong;
    private View thanhCho;
    private DayTroDialog formDay;
    private ConfirmDeleteDialog hopXoa;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!checkSession(TaiKhoan.VAI_TRO_CHU_TRO)) {
            return;
        }
        setContentView(R.layout.activity_phong_list);
        manager = new NhaTroManager(this);
        edtTuKhoa = findViewById(R.id.edtTuKhoa);
        cgTrangThai = findViewById(R.id.cgTrangThai);
        tvTrong = findViewById(R.id.tvTrong);
        thanhCho = findViewById(R.id.thanhCho);

        this.<MaterialToolbar>findViewById(R.id.toolbar).setNavigationOnClickListener(
                v -> getOnBackPressedDispatcher().onBackPressed());
        adapter = new DayTroAdapter(this::openThemPhong, this::showSuaDay,
                this::confirmDeleteDay, this::openPhong);
        this.<RecyclerView>findViewById(R.id.rvDayTro).setAdapter(adapter);
        findViewById(R.id.btnThemDay).setOnClickListener(v -> showFormDay(0, null));
        edtTuKhoa.addTextChangedListener(new TextChangeWatcher(this::loadData));
        cgTrangThai.setOnCheckedStateChangeListener((nhom, dsId) -> loadData());

        if (savedInstanceState != null && savedInstanceState.containsKey(KEY_FORM)) {
            showFormDay(savedInstanceState.getLong(KEY_ID_SUA), null);
            formDay.restoreState(savedInstanceState.getBundle(KEY_FORM));
        }
    }

    /**
     * Đọc ở onStart chứ không ở onCreate: quay lại từ màn hình chi tiết phòng thì onStart chạy lại
     * nên danh sách luôn mới, còn từ khóa và bộ lọc nằm trong ô nhập nên vẫn giữ nguyên.
     */
    @Override
    protected void onStart() {
        super.onStart();
        if (!isFinishing()) {
            loadData();
        }
    }

    /**
     * Xoay máy thì bề ngang đổi, vẽ lại cả danh sách để tính lại số cột.
     * Không dùng notifyItemRangeChanged: đã thử, xoay xong thẻ vẫn giữ bề ngang cũ.
     */
    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void loadData() {
        String tuKhoa = getText(edtTuKhoa);
        String trangThai = getTrangThaiDangLoc();
        boolean dangTim = !tuKhoa.trim().isEmpty() || trangThai != null;
        thanhCho.setVisibility(View.VISIBLE);
        // Các lần đọc xếp hàng trên một luồng, nên gõ nhanh thì kết quả hiện sau cùng vẫn là của chữ mới nhất.
        BackgroundTask.load(this, () -> manager.searchDayTro(tuKhoa, trangThai),
                ds -> showData(ds, dangTim),
                e -> {
                    thanhCho.setVisibility(View.INVISIBLE);
                    showMessage(getString(UiText.getLoi(e)));
                });
    }

    private void showData(List<DayTro> ds, boolean dangTim) {
        // INVISIBLE giữ nguyên chỗ, danh sách không bị nhảy lên xuống mỗi lần tìm.
        thanhCho.setVisibility(View.INVISIBLE);
        adapter.setData(ds);
        tvTrong.setVisibility(ds.isEmpty() ? View.VISIBLE : View.GONE);
        tvTrong.setText(dangTim ? R.string.khong_tim_thay_phong : R.string.chua_co_day);
        tvTrong.setCompoundDrawablesRelativeWithIntrinsicBounds(0,
                dangTim ? R.drawable.hinh_khong_tim_thay : R.drawable.hinh_chua_co_phong, 0, 0);
    }

    /** null là xem mọi trạng thái. */
    @Nullable
    private String getTrangThaiDangLoc() {
        int id = cgTrangThai.getCheckedChipId();
        if (id == R.id.chipTrong) {
            return Phong.TRANG_THAI_TRONG;
        }
        if (id == R.id.chipDangThue) {
            return Phong.TRANG_THAI_DANG_THUE;
        }
        return id == R.id.chipBaoTri ? Phong.TRANG_THAI_BAO_TRI : null;
    }

    private void openPhong(Phong p) {
        startActivity(PhongDetailActivity.newIntentXem(this, p.getId()));
    }

    private void openThemPhong(DayTro d) {
        startActivity(PhongDetailActivity.newIntentThem(this, d.getId()));
    }

    private void showSuaDay(DayTro d) {
        showFormDay(d.getId(), d.getTenDay());
    }

    /** @param idSua 0 là thêm dãy mới */
    private void showFormDay(long idSua, @Nullable String tenHienTai) {
        if (isDialogShowing()) {
            return;
        }
        int thongBao = idSua == 0 ? R.string.da_them_day : R.string.da_sua_day;
        formDay = new DayTroDialog(this, manager, idSua, () -> onDayChanged(thongBao));
        formDay.show(tenHienTai);
    }

    private void confirmDeleteDay(DayTro d) {
        if (isDialogShowing()) {
            return;
        }
        hopXoa = new ConfirmDeleteDialog(this, () -> manager.deleteDayTro(d.getId()),
                () -> onDayChanged(R.string.da_xoa_day));
        hopXoa.show(getString(R.string.xoa_day_hoi, d.getTenDay()), R.string.xoa_day_giai_thich);
    }

    /** Chạm nhanh hai nút thì chỉ mở một hộp thoại. */
    private boolean isDialogShowing() {
        return (formDay != null && formDay.isShowing()) || (hopXoa != null && hopXoa.isShowing());
    }

    private void onDayChanged(int idThongBao) {
        loadData();
        showMessage(getString(idThongBao));
    }

    /** Neo phía trên nút nổi để không che nút. */
    private void showMessage(String thongBao) {
        Snackbar.make(findViewById(R.id.btnThemDay), thongBao, Snackbar.LENGTH_LONG)
                .setAnchorView(R.id.btnThemDay).show();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (formDay != null && formDay.isShowing()) {
            outState.putBundle(KEY_FORM, formDay.saveState());
            outState.putLong(KEY_ID_SUA, formDay.getIdSua());
        }
    }

    @Override
    protected void onDestroy() {
        if (formDay != null) {
            formDay.dismiss();
        }
        if (hopXoa != null) {
            hopXoa.dismiss();
        }
        super.onDestroy();
    }
}
