package com.example.nhatrodoan.activities;

import android.app.Activity;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.FormErrors;
import com.example.nhatrodoan.utils.ScreenRotation;
import com.example.nhatrodoan.utils.TaiKhoanManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** Hộp thoại của MH15: tạo tài khoản, hoặc sửa vai trò khi có tkSua. */
public class TaiKhoanDialog {

    private final Activity activity;
    private final TaiKhoanManager manager;
    /** null là đang tạo mới. */
    @Nullable
    private final TaiKhoan tkSua;
    private final boolean laChinhMinh;
    private final Runnable khiXong;

    private AlertDialog dialog;
    private FormErrors loi;
    private RadioGroup rgVaiTro;
    /** true từ lúc bấm Lưu tới khi có kết quả. */
    private boolean dangLuu;

    public TaiKhoanDialog(Activity activity, TaiKhoanManager manager, @Nullable TaiKhoan tkSua,
                          boolean laChinhMinh, Runnable khiXong) {
        this.activity = activity;
        this.manager = manager;
        this.tkSua = tkSua;
        this.laChinhMinh = laChinhMinh;
        this.khiXong = khiXong;
    }

    public void show() {
        dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle(tkSua == null ? activity.getString(R.string.tao_tai_khoan)
                        : activity.getString(R.string.sua_vai_tro_cua, tkSua.getTenDangNhap()))
                .setView(R.layout.dialog_tai_khoan)
                .setPositiveButton(R.string.luu, null)
                .setNegativeButton(R.string.huy, null)
                .create();
        // Lỡ chạm ra ngoài thì không mất chữ đang nhập.
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(v -> onSaveClick());

        loi = new FormErrors(dialog.findViewById(R.id.tvLoi));
        loi.addField(TaiKhoanManager.TRUONG_TEN, dialog.findViewById(R.id.tilTen));
        loi.addField(TaiKhoanManager.TRUONG_MAT_KHAU, dialog.findViewById(R.id.tilMatKhau));

        rgVaiTro = dialog.findViewById(R.id.rgVaiTro);
        rgVaiTro.setOnCheckedChangeListener((nhom, idNut) -> onVaiTroChanged());
        if (tkSua == null) {
            rgVaiTro.check(R.id.rbChuTro);
        } else {
            dialog.findViewById(R.id.tilTen).setVisibility(View.GONE);
            dialog.findViewById(R.id.tilMatKhau).setVisibility(View.GONE);
            dialog.findViewById(R.id.tvNhanVaiTro).setVisibility(View.GONE);
            dialog.findViewById(R.id.tvLuuY).setVisibility(laChinhMinh ? View.VISIBLE : View.GONE);
            rgVaiTro.check(getRadioId(tkSua.getVaiTro()));
            onVaiTroChanged();
        }
    }

    /**
     * Vai trò Người thuê phải gắn với một người thuê. Module Người thuê (MD03) chưa có,
     * nên ở đây chỉ báo và không cho lưu.
     */
    private void onVaiTroChanged() {
        // Đang lưu mà chọn vai trò khác thì không được bật lại nút Lưu. Lưu lỗi thì onError() gọi lại hàm này.
        if (dangLuu) {
            return;
        }
        loi.clear();
        String vaiTro = getVaiTroDangChon();
        boolean chuaDoiGi = tkSua != null && vaiTro.equals(tkSua.getVaiTro());
        boolean chonNguoiThue = !chuaDoiGi && TaiKhoan.VAI_TRO_NGUOI_THUE.equals(vaiTro);
        if (chonNguoiThue) {
            showError(activity.getString(R.string.loi_chua_co_nguoi_thue));
        }
        setSaveEnabled(!chuaDoiGi && !chonNguoiThue);
    }

    private void onSaveClick() {
        loi.clear();
        setLoading(true);
        String vaiTro = getVaiTroDangChon();
        if (tkSua != null) {
            BackgroundTask.run(activity, () -> manager.updateVaiTro(tkSua.getId(), vaiTro, null),
                    this::onSaved, this::onError);
            return;
        }
        TaiKhoan tk = new TaiKhoan();
        tk.setTenDangNhap(getText(R.id.edtTen));
        tk.setVaiTro(vaiTro);
        String matKhau = getText(R.id.edtMatKhau);
        BackgroundTask.run(activity, () -> manager.insert(tk, matKhau), this::onSaved, this::onError);
    }

    private void onSaved() {
        dialog.dismiss();
        ScreenRotation.unlock(activity);
        khiXong.run();
    }

    private void onError(RuntimeException e) {
        setLoading(false);
        onVaiTroChanged();
        loi.show(e);
    }

    private void showError(String thongBao) {
        loi.showMessage(thongBao);
    }

    public boolean isShowing() {
        return dialog != null && dialog.isShowing();
    }

    public void dismiss() {
        if (dialog != null) {
            dialog.dismiss();
        }
    }

    /** Mã tài khoản đang sửa, 0 là đang tạo mới. */
    public long getIdSua() {
        return tkSua == null ? 0 : tkSua.getId();
    }

    /** Chữ đang nhập và vai trò đang chọn. Ô mật khẩu có saveEnabled = false nên không nằm trong này. */
    public Bundle saveState() {
        return dialog.onSaveInstanceState();
    }

    public void restoreState(Bundle state) {
        dialog.onRestoreInstanceState(state);
        onVaiTroChanged();
    }

    /** Đang ghi thì khóa cả Hủy, nút quay lại và xoay màn hình, để không có cảnh bấm Hủy mà tài khoản vẫn được lưu. */
    private void setLoading(boolean dangCho) {
        dangLuu = dangCho;
        setSaveEnabled(!dangCho);
        dialog.getButton(DialogInterface.BUTTON_NEGATIVE).setEnabled(!dangCho);
        dialog.setCancelable(!dangCho);
        dialog.setCanceledOnTouchOutside(false);
        if (dangCho) {
            ScreenRotation.lock(activity);
        } else {
            ScreenRotation.unlock(activity);
        }
    }

    private void setSaveEnabled(boolean choPhep) {
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setEnabled(choPhep);
    }

    private String getText(int idO) {
        return dialog.<EditText>findViewById(idO).getText().toString();
    }

    private static int getRadioId(String vaiTro) {
        switch (vaiTro) {
            case TaiKhoan.VAI_TRO_ADMIN:
                return R.id.rbAdmin;
            case TaiKhoan.VAI_TRO_CHU_TRO:
                return R.id.rbChuTro;
            default:
                return R.id.rbNguoiThue;
        }
    }

    private String getVaiTroDangChon() {
        int id = rgVaiTro.getCheckedRadioButtonId();
        if (id == R.id.rbAdmin) {
            return TaiKhoan.VAI_TRO_ADMIN;
        }
        return id == R.id.rbChuTro ? TaiKhoan.VAI_TRO_CHU_TRO : TaiKhoan.VAI_TRO_NGUOI_THUE;
    }
}
