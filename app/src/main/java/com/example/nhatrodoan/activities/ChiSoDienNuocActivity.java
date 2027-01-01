package com.example.nhatrodoan.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.adapters.ChiSoDienNuocAdapter;
import com.example.nhatrodoan.models.ChiSoDienNuoc;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.DateUtils;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.HoaDonManager;
import com.example.nhatrodoan.utils.UiText;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

/** MH09 Chốt điện nước: chọn tháng, thấy phòng nào chưa chốt, chạm vào phòng để nhập hoặc sửa chỉ số. */
public class ChiSoDienNuocActivity extends BaseActivity {

    private static final String KEY_KY = "ky";
    private static final String KEY_HOP = "hopChiSo";

    private HoaDonManager manager;
    private ChiSoDienNuocAdapter adapter;
    private View thanhCho;
    private View tvTrong;
    private TextInputLayout tilKy;
    private MaterialAutoCompleteTextView actKy;

    /** Tháng đang xem, null là chưa biết, phải hỏi HoaDonManager. */
    private String ky;
    private ChiSoDienNuocDialog dialog;
    /** Hộp thoại đang nhập dở trước khi màn hình bị dựng lại, chờ đọc xong danh sách mới mở lại. */
    private Bundle hopDangDo;

    /** @param ky tháng cần mở, null thì mở tháng gần nhất đã tới ngày chốt */
    static Intent newIntent(Context context, @Nullable String ky) {
        return new Intent(context, ChiSoDienNuocActivity.class).putExtra(KEY_KY, ky);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!checkSession(TaiKhoan.VAI_TRO_CHU_TRO)) {
            return;
        }
        setContentView(R.layout.activity_chi_so_dien_nuoc);
        manager = new HoaDonManager(this);
        thanhCho = findViewById(R.id.thanhCho);
        tvTrong = findViewById(R.id.tvTrong);
        tilKy = findViewById(R.id.tilKy);
        actKy = findViewById(R.id.actKy);
        this.<MaterialToolbar>findViewById(R.id.toolbar).setNavigationOnClickListener(
                v -> getOnBackPressedDispatcher().onBackPressed());
        adapter = new ChiSoDienNuocAdapter(this::onChiSoClick);
        this.<RecyclerView>findViewById(R.id.rvChiSo).setAdapter(adapter);

        ky = getIntent().getStringExtra(KEY_KY);
        if (savedInstanceState != null) {
            ky = savedInstanceState.getString(KEY_KY);
            hopDangDo = savedInstanceState.getBundle(KEY_HOP);
        }
    }

    /** Đọc ở onStart để quay lại màn này thì danh sách luôn mới. */
    @Override
    protected void onStart() {
        super.onStart();
        if (isFinishing()) {
            return;
        }
        BackgroundTask.load(this, manager::getCacKy, this::showCacKy, this::onLoadError);
        if (ky == null) {
            BackgroundTask.load(this, manager::getKyMacDinh, this::showKy, this::onLoadError);
        } else {
            showKy(ky);
        }
    }

    /** Chưa có hợp đồng nào thì không có tháng nào để chọn, chỉ để lại câu hướng dẫn. */
    private void showCacKy(List<String> cacKy) {
        tilKy.setVisibility(cacKy.isEmpty() ? View.GONE : View.VISIBLE);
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
        boolean chuaHetThang = ky.equals(DateUtils.getMonth(DateUtils.today()));
        tilKy.setHelperText(chuaHetThang ? getString(R.string.thang_chua_het) : null);
        loadChiSo();
    }

    private String getTenKy(String k) {
        return getString(R.string.thang, FormatUtils.formatMonth(k));
    }

    private void loadChiSo() {
        String kyDangDoc = ky;
        thanhCho.setVisibility(View.VISIBLE);
        BackgroundTask.load(this, () -> manager.getChiSoTheoKy(kyDangDoc), ds -> {
            // Trong lúc đọc mà đã chọn tháng khác thì bỏ kết quả cũ.
            if (kyDangDoc.equals(ky)) {
                showChiSo(ds);
            }
        }, this::onLoadError);
    }

    private void showChiSo(List<ChiSoDienNuoc> ds) {
        thanhCho.setVisibility(View.INVISIBLE);
        adapter.setData(ds);
        tvTrong.setVisibility(ds.isEmpty() ? View.VISIBLE : View.GONE);
        if (hopDangDo != null) {
            Bundle state = hopDangDo;
            hopDangDo = null;
            for (ChiSoDienNuoc c : ds) {
                if (c.getIdHopDong() == ChiSoDienNuocDialog.getIdHopDong(state)) {
                    openDialog(c, state);
                }
            }
        }
    }

    /** Còn tháng trước chưa chốt thì chưa có số cũ, nên đưa chủ trọ về tháng đó. */
    private void onChiSoClick(ChiSoDienNuoc c) {
        if (c.getKyConThieu() != null) {
            showKy(c.getKyConThieu());
        } else if (dialog == null || !dialog.isShowing()) {
            openDialog(c, null);
        }
    }

    private void openDialog(ChiSoDienNuoc c, @Nullable Bundle state) {
        dialog = new ChiSoDienNuocDialog(this, manager, c, this::loadChiSo, cauBao -> {
            showMessage(cauBao);
            loadChiSo();
        });
        dialog.show(state);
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
        if (dialog != null && dialog.isShowing()) {
            outState.putBundle(KEY_HOP, dialog.saveState());
        } else {
            outState.putBundle(KEY_HOP, hopDangDo);
        }
    }

    @Override
    protected void onDestroy() {
        if (dialog != null) {
            dialog.dismiss();
        }
        super.onDestroy();
    }
}
