package com.example.nhatrodoan.activities;

import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.TaiKhoanManager;
import com.example.nhatrodoan.utils.UiText;
import com.google.android.material.snackbar.Snackbar;

/** Phần giống nhau của ba trang chính: tên, vai trò, đổi mật khẩu, đăng xuất. */
public abstract class BaseMainActivity extends BaseActivity {

    private static final String KEY_DANG_DOI_MAT_KHAU = "dangDoiMatKhau";

    private TaiKhoanManager manager;
    private ChangePasswordDialog dialog;

    /**
     * Lớp con gọi trong onCreate.
     *
     * @return false khi không có quyền vào, lúc đó lớp con phải return ngay
     */
    protected boolean openMainScreen(int idLayout, String vaiTro, Bundle savedInstanceState) {
        if (!checkSession(vaiTro)) {
            return false;
        }
        setContentView(idLayout);
        manager = new TaiKhoanManager(this);

        TaiKhoan tk = session.getCurrent();
        this.<TextView>findViewById(R.id.tvTenDangNhap).setText(tk.getTenDangNhap());
        this.<TextView>findViewById(R.id.tvVaiTro).setText(
                getString(R.string.vai_tro_cua_ban, getString(UiText.getVaiTro(vaiTro))));
        findViewById(R.id.btnDoiMatKhau).setOnClickListener(v -> showChangePassword());
        findViewById(R.id.btnDangXuat).setOnClickListener(v -> onLogoutClick());

        // Xoay màn hình làm Activity bị dựng lại, hộp thoại đang mở phải tự mở lại.
        if (savedInstanceState != null && savedInstanceState.getBoolean(KEY_DANG_DOI_MAT_KHAU)) {
            showChangePassword();
        }
        return true;
    }

    private void showChangePassword() {
        if (dialog != null && dialog.isShowing()) {
            return;
        }
        dialog = new ChangePasswordDialog(this, manager, false,
                () -> showMessage(getString(R.string.doi_mat_khau_xong)),
                () -> { });
        dialog.show();
    }

    private void onLogoutClick() {
        BackgroundTask.run(this, manager::logout, this::openLogin,
                e -> showMessage(getString(UiText.getLoi(e))));
    }

    protected void showMessage(String thongBao) {
        Snackbar.make(findViewById(android.R.id.content), thongBao, Snackbar.LENGTH_LONG).show();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(KEY_DANG_DOI_MAT_KHAU, dialog != null && dialog.isShowing());
    }

    @Override
    protected void onDestroy() {
        if (dialog != null) {
            dialog.dismiss();
        }
        super.onDestroy();
    }
}
