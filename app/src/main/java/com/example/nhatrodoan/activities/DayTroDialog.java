package com.example.nhatrodoan.activities;

import android.app.Activity;
import android.content.DialogInterface;
import android.os.Bundle;
import android.widget.EditText;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.DayTro;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.FormErrors;
import com.example.nhatrodoan.utils.NhaTroManager;
import com.example.nhatrodoan.utils.ScreenRotation;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** Hộp thoại của MH03: thêm dãy, hoặc sửa tên khi có idSua. */
public class DayTroDialog {

    private final Activity activity;
    private final NhaTroManager manager;
    /** 0 là đang thêm mới. */
    private final long idSua;
    private final Runnable khiXong;

    private AlertDialog dialog;
    private FormErrors loi;
    private EditText edtTenDay;

    public DayTroDialog(Activity activity, NhaTroManager manager, long idSua, Runnable khiXong) {
        this.activity = activity;
        this.manager = manager;
        this.idSua = idSua;
        this.khiXong = khiXong;
    }

    /** @param tenHienTai null khi thêm mới */
    public void show(@Nullable String tenHienTai) {
        dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle(idSua == 0 ? R.string.them_day : R.string.sua_day)
                .setView(R.layout.dialog_day_tro)
                .setPositiveButton(R.string.luu, null)
                .setNegativeButton(R.string.huy, null)
                .create();
        // Lỡ chạm ra ngoài thì không mất chữ đang nhập.
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(v -> onSaveClick());

        edtTenDay = dialog.findViewById(R.id.edtTenDay);
        edtTenDay.setText(tenHienTai);
        loi = new FormErrors(dialog.findViewById(R.id.tvLoi));
        loi.addField(NhaTroManager.TRUONG_TEN_DAY, dialog.findViewById(R.id.tilTenDay));
    }

    private void onSaveClick() {
        loi.clear();
        setLoading(true);
        DayTro d = new DayTro();
        d.setId(idSua);
        d.setTenDay(edtTenDay.getText().toString());
        BackgroundTask.run(activity, () -> manager.saveDayTro(d), this::onSaved, this::onError);
    }

    private void onSaved() {
        dialog.dismiss();
        khiXong.run();
        // Mở khóa xoay sau cùng: khiXong có thể đóng màn hình, lúc đó không cần dựng lại nữa.
        ScreenRotation.unlock(activity);
    }

    private void onError(RuntimeException e) {
        setLoading(false);
        loi.show(e);
    }

    /** Đang ghi thì khóa cả Hủy, nút quay lại và xoay màn hình, để không có cảnh bấm Hủy mà dãy vẫn được lưu. */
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

    public boolean isShowing() {
        return dialog != null && dialog.isShowing();
    }

    public void dismiss() {
        if (dialog != null) {
            dialog.dismiss();
        }
    }

    public long getIdSua() {
        return idSua;
    }

    /** Chữ đang nhập, để mở lại sau khi xoay máy. */
    public Bundle saveState() {
        return dialog.onSaveInstanceState();
    }

    public void restoreState(Bundle state) {
        dialog.onRestoreInstanceState(state);
    }
}
