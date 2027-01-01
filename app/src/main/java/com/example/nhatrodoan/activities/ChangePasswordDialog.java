package com.example.nhatrodoan.activities;

import android.app.Activity;
import android.content.DialogInterface;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.FormErrors;
import com.example.nhatrodoan.utils.InputException;
import com.example.nhatrodoan.utils.ScreenRotation;
import com.example.nhatrodoan.utils.TaiKhoanManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** Hộp đổi mật khẩu, dùng ở trang đăng nhập (bắt buộc đổi) và ba trang chính (tự nguyện). */
public class ChangePasswordDialog {

    private static final String TRUONG_NHAP_LAI = "nhapLai";

    private final Activity activity;
    private final TaiKhoanManager manager;
    private final boolean batBuoc;
    private final Runnable khiXong;
    private final Runnable khiHuy;

    private AlertDialog dialog;
    private FormErrors loi;

    /** Runnable ở đây giống Action trong C#: đoạn việc nơi gọi muốn chạy khi xong hoặc khi hủy. */
    public ChangePasswordDialog(Activity activity, TaiKhoanManager manager, boolean batBuoc,
                                Runnable khiXong, Runnable khiHuy) {
        this.activity = activity;
        this.manager = manager;
        this.batBuoc = batBuoc;
        this.khiXong = khiXong;
        this.khiHuy = khiHuy;
    }

    public void show() {
        dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.doi_mat_khau)
                .setView(R.layout.dialog_change_password)
                .setPositiveButton(R.string.luu, null)
                .setNegativeButton(R.string.huy, (d, nut) -> d.cancel())
                .setOnCancelListener(d -> khiHuy.run())
                .create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
        // Gán lại sau show() vì nút mặc định sẽ đóng hộp ngay, kể cả khi nhập sai.
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(v -> onConfirmClick());

        dialog.findViewById(R.id.tvBatBuoc).setVisibility(batBuoc ? View.VISIBLE : View.GONE);
        loi = new FormErrors(dialog.findViewById(R.id.tvLoi));
        loi.addField(TaiKhoanManager.TRUONG_MAT_KHAU_CU, dialog.findViewById(R.id.tilMatKhauCu));
        loi.addField(TaiKhoanManager.TRUONG_MAT_KHAU_MOI, dialog.findViewById(R.id.tilMatKhauMoi));
        loi.addField(TRUONG_NHAP_LAI, dialog.findViewById(R.id.tilNhapLai));
    }

    public void onConfirmClick() {
        loi.clear();
        String cu = getText(R.id.edtMatKhauCu);
        String moi = getText(R.id.edtMatKhauMoi);
        if (!moi.equals(getText(R.id.edtNhapLai))) {
            loi.show(new InputException(
                    TRUONG_NHAP_LAI, R.string.loi_nhap_lai_khong_khop));
            return;
        }
        setLoading(true);
        BackgroundTask.run(activity, () -> manager.changePassword(cu, moi), this::onChanged, this::onError);
    }

    private void onChanged() {
        dialog.dismiss();
        ScreenRotation.unlock(activity);
        khiXong.run();
    }

    private void onError(RuntimeException e) {
        setLoading(false);
        loi.show(e);
    }

    public void showError(String thongBao) {
        loi.showMessage(thongBao);
    }

    public boolean isShowing() {
        return dialog != null && dialog.isShowing();
    }

    /** Activity gọi khi bị đóng, nếu không cửa sổ của hộp thoại bị rò rỉ. */
    public void dismiss() {
        if (dialog != null) {
            dialog.dismiss();
        }
    }

    /** Đang ghi thì khóa cả Hủy, nút quay lại và xoay màn hình, để không có cảnh bấm Hủy mà mật khẩu vẫn đổi. */
    private void setLoading(boolean dangCho) {
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setEnabled(!dangCho);
        dialog.getButton(DialogInterface.BUTTON_NEGATIVE).setEnabled(!dangCho);
        dialog.setCancelable(!dangCho);
        dialog.setCanceledOnTouchOutside(false);
        if (dangCho) {
            ScreenRotation.lock(activity);
        } else {
            ScreenRotation.unlock(activity);
        }
    }

    private String getText(int idO) {
        return dialog.<EditText>findViewById(idO).getText().toString();
    }
}
