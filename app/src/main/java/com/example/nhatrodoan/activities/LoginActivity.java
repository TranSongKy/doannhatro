package com.example.nhatrodoan.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.FormErrors;
import com.example.nhatrodoan.utils.ScreenRotation;
import com.example.nhatrodoan.utils.StateException;
import com.example.nhatrodoan.utils.TaiKhoanManager;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;

/** MH01. Một màn hình, hai chế độ: đăng nhập, hoặc tạo Admin khi chưa có tài khoản nào. */
public class LoginActivity extends BaseActivity {

    private static final String TRUONG_NHAP_LAI = "nhapLai";

    private TaiKhoanManager manager;
    private FormErrors loi;
    private ChangePasswordDialog dialog;
    private boolean cheDoTaoAdmin;

    private View noiDung;
    private View vongCho;
    private TextInputLayout tilNhapLai;
    private EditText edtTen;
    private EditText edtMatKhau;
    private EditText edtNhapLai;
    private Button btnDangNhap;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        manager = new TaiKhoanManager(this);
        bindViews();

        // null = mở mới, khác null = Android dựng lại màn hình, ví dụ do xoay máy.
        boolean moMoi = savedInstanceState == null;
        BackgroundTask.load(this, () -> {
            if (moMoi) {
                // Tiến trình cũ có thể còn sống sau khi đóng ứng dụng, nên mở mới là bỏ phiên cũ (P14).
                manager.logout();
            }
            return manager.isFirstRun();
        }, this::onModeLoaded, this::onError);
    }

    private void bindViews() {
        noiDung = findViewById(R.id.noiDung);
        vongCho = findViewById(R.id.vongCho);
        tilNhapLai = findViewById(R.id.tilNhapLai);
        edtTen = findViewById(R.id.edtTen);
        edtMatKhau = findViewById(R.id.edtMatKhau);
        edtNhapLai = findViewById(R.id.edtNhapLai);
        btnDangNhap = findViewById(R.id.btnDangNhap);

        loi = new FormErrors(findViewById(R.id.tvLoi));
        loi.addField(TaiKhoanManager.TRUONG_TEN, findViewById(R.id.tilTen));
        loi.addField(TaiKhoanManager.TRUONG_MAT_KHAU, findViewById(R.id.tilMatKhau));
        loi.addField(TRUONG_NHAP_LAI, tilNhapLai);

        btnDangNhap.setOnClickListener(v -> onSubmitClick());
        // Bấm phím Xong trên bàn phím cũng như bấm nút.
        TextView.OnEditorActionListener phimXong = (v, maPhim, suKien) -> {
            if (maPhim != EditorInfo.IME_ACTION_DONE) {
                return false;
            }
            onSubmitClick();
            return true;
        };
        edtMatKhau.setOnEditorActionListener(phimXong);
        edtNhapLai.setOnEditorActionListener(phimXong);
    }

    private void onModeLoaded(boolean lanDau) {
        showMode(lanDau);
        // Xoay máy đúng lúc đang đăng nhập: phiên đã mở nhưng màn hình cũ mất, nên đi tiếp ở đây.
        if (session.isLoggedIn()) {
            onLoggedIn(session.getCurrent());
        }
    }

    private void showMode(boolean taoAdmin) {
        cheDoTaoAdmin = taoAdmin;
        int hienKhiTaoAdmin = taoAdmin ? View.VISIBLE : View.GONE;
        this.<TextView>findViewById(R.id.tvTieuDe)
                .setText(taoAdmin ? R.string.tao_admin_tieu_de : R.string.dang_nhap);
        findViewById(R.id.tvLuuY).setVisibility(hienKhiTaoAdmin);
        tilNhapLai.setVisibility(hienKhiTaoAdmin);
        this.<TextInputLayout>findViewById(R.id.tilMatKhau)
                .setHelperText(taoAdmin ? getString(R.string.mat_khau_toi_thieu) : null);
        edtMatKhau.setImeOptions(EditorInfo.IME_FLAG_NO_EXTRACT_UI
                | (taoAdmin ? EditorInfo.IME_ACTION_NEXT : EditorInfo.IME_ACTION_DONE));
        btnDangNhap.setText(taoAdmin ? R.string.tao_admin_nut : R.string.dang_nhap);
        setLoading(false);
    }

    private void onSubmitClick() {
        // Nút bị tắt trong lúc chờ, nên bấm hai lần (kể cả bằng bàn phím) chỉ gửi một lệnh.
        if (!btnDangNhap.isEnabled()) {
            return;
        }
        loi.clear();
        if (cheDoTaoAdmin) {
            onCreateAdminClick();
        } else {
            onLoginClick();
        }
    }

    public void onLoginClick() {
        String ten = getText(edtTen);
        String matKhau = getText(edtMatKhau);
        setLoading(true);
        BackgroundTask.load(this, () -> manager.login(ten, matKhau), this::onLoggedIn, this::onError);
    }

    private void onCreateAdminClick() {
        String ten = getText(edtTen);
        String matKhau = getText(edtMatKhau);
        if (!matKhau.equals(getText(edtNhapLai))) {
            tilNhapLai.setError(getString(R.string.loi_nhap_lai_khong_khop));
            tilNhapLai.requestFocus();
            return;
        }
        setLoading(true);
        BackgroundTask.run(this, () -> manager.createFirstAdmin(ten, matKhau),
                this::onAdminCreated, this::onError);
    }

    private void onAdminCreated() {
        clearPasswords();
        showMode(false);
        Snackbar.make(noiDung, R.string.tao_admin_xong, Snackbar.LENGTH_LONG).show();
    }

    private void onLoggedIn(TaiKhoan tk) {
        setLoading(false);
        if (tk.isPhaiDoiMatKhau()) {
            showChangePassword();
        } else {
            openMain(tk.getVaiTro());
        }
    }

    /** Mật khẩu tạm: đổi xong mới vào trang chính, bỏ ngang thì đăng xuất (FR101.1). */
    public void showChangePassword() {
        dialog = new ChangePasswordDialog(this, manager, true,
                () -> openMain(session.getCurrent().getVaiTro()),
                this::onForcedChangeCancelled);
        dialog.show();
    }

    private void onForcedChangeCancelled() {
        clearPasswords();
        BackgroundTask.run(this, manager::logout, () -> { }, this::onError);
    }

    /** Mỗi vai trò một trang chính. finish() để bấm quay lại không về form đăng nhập. */
    public void openMain(String vaiTro) {
        Class<?> trangChinh;
        switch (vaiTro) {
            case TaiKhoan.VAI_TRO_ADMIN:
                trangChinh = AdminMainActivity.class;
                break;
            case TaiKhoan.VAI_TRO_CHU_TRO:
                trangChinh = ChuTroMainActivity.class;
                break;
            default:
                trangChinh = NguoiThueMainActivity.class;
        }
        startActivity(new Intent(this, trangChinh));
        finish();
    }

    private void onError(RuntimeException e) {
        if (cheDoTaoAdmin && e instanceof StateException) {
            // Đã có tài khoản rồi thì quay về form đăng nhập (FR01.2).
            showMode(false);
        }
        setLoading(false);
        loi.show(e);
    }

    public void showError(String thongBao) {
        loi.showMessage(thongBao);
    }

    private void setLoading(boolean dangCho) {
        noiDung.setVisibility(View.VISIBLE);
        vongCho.setVisibility(dangCho ? View.VISIBLE : View.GONE);
        btnDangNhap.setEnabled(!dangCho);
        if (dangCho) {
            ScreenRotation.lock(this);
        } else {
            ScreenRotation.unlock(this);
        }
    }

    private void clearPasswords() {
        edtMatKhau.setText("");
        edtNhapLai.setText("");
    }

    @Override
    protected void onDestroy() {
        if (dialog != null) {
            dialog.dismiss();
        }
        super.onDestroy();
    }
}
