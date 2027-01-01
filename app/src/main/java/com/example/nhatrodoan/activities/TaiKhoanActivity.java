package com.example.nhatrodoan.activities;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.adapters.TaiKhoanAdapter;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.TaiKhoanManager;
import com.example.nhatrodoan.utils.UiText;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/** MH15: xem danh sách, tạo tài khoản, sửa vai trò. Khóa và đặt lại mật khẩu có ở MD13. */
public class TaiKhoanActivity extends BaseActivity {

    private static final String KEY_FORM = "form";
    private static final String KEY_ID_SUA = "idSua";

    private TaiKhoanManager manager;
    private TaiKhoanAdapter adapter;
    private TaiKhoanDialog dialog;
    private View thanhCho;

    /** Form đang mở dở trước khi màn hình bị dựng lại, chờ danh sách tải xong thì mở lại. */
    private Bundle formCho;
    private long idSuaCho;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!checkSession(TaiKhoan.VAI_TRO_ADMIN)) {
            return;
        }
        setContentView(R.layout.activity_tai_khoan);
        manager = new TaiKhoanManager(this);
        thanhCho = findViewById(R.id.thanhCho);

        this.<MaterialToolbar>findViewById(R.id.toolbar).setNavigationOnClickListener(
                v -> getOnBackPressedDispatcher().onBackPressed());
        adapter = new TaiKhoanAdapter(session.getCurrent().getId(), this::showForm);
        this.<RecyclerView>findViewById(R.id.rvTaiKhoan).setAdapter(adapter);
        findViewById(R.id.btnTao).setOnClickListener(v -> showForm(null));

        if (savedInstanceState != null) {
            formCho = savedInstanceState.getBundle(KEY_FORM);
            idSuaCho = savedInstanceState.getLong(KEY_ID_SUA);
        }
        loadData();
    }

    public void loadData() {
        thanhCho.setVisibility(View.VISIBLE);
        BackgroundTask.load(this, manager::getAll, this::onDataLoaded, e -> {
            thanhCho.setVisibility(View.GONE);
            showError(getString(UiText.getLoi(e)));
        });
    }

    private void onDataLoaded(List<TaiKhoan> ds) {
        thanhCho.setVisibility(View.GONE);
        adapter.setData(ds);
        if (formCho != null) {
            restoreForm(ds);
        }
    }

    /** @param tkSua null là tạo tài khoản mới */
    private void showForm(@Nullable TaiKhoan tkSua) {
        if (dialog != null && dialog.isShowing()) {
            return;
        }
        boolean laChinhMinh = tkSua != null && tkSua.getId() == session.getCurrent().getId();
        int thongBao = tkSua == null ? R.string.tao_tai_khoan_xong : R.string.sua_vai_tro_xong;
        dialog = new TaiKhoanDialog(this, manager, tkSua, laChinhMinh, () -> onSaved(thongBao));
        dialog.show();
    }

    private void onSaved(int idThongBao) {
        // Vừa đổi vai trò của chính mình thì phiên đã bị xóa (FR103.2).
        if (!session.isLoggedIn()) {
            openLogin();
            return;
        }
        loadData();
        showMessage(getString(idThongBao));
    }

    public void showError(String thongBao) {
        showMessage(thongBao);
    }

    /** Neo phía trên nút nổi để không che nút. */
    private void showMessage(String thongBao) {
        Snackbar.make(findViewById(R.id.btnTao), thongBao, Snackbar.LENGTH_LONG)
                .setAnchorView(R.id.btnTao).show();
    }

    private void restoreForm(List<TaiKhoan> ds) {
        Bundle state = formCho;
        formCho = null;
        if (idSuaCho == 0) {
            showForm(null);
            dialog.restoreState(state);
            return;
        }
        for (TaiKhoan tk : ds) {
            if (tk.getId() == idSuaCho) {
                showForm(tk);
                dialog.restoreState(state);
                return;
            }
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (dialog != null && dialog.isShowing()) {
            outState.putBundle(KEY_FORM, dialog.saveState());
            outState.putLong(KEY_ID_SUA, dialog.getIdSua());
        } else if (formCho != null) {
            // Bị dựng lại thêm lần nữa khi danh sách chưa kịp tải.
            outState.putBundle(KEY_FORM, formCho);
            outState.putLong(KEY_ID_SUA, idSuaCho);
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
