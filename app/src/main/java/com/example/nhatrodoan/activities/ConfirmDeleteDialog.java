package com.example.nhatrodoan.activities;

import android.app.Activity;
import android.content.DialogInterface;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.ScreenRotation;
import com.example.nhatrodoan.utils.UiText;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** Hộp hỏi trước khi xóa (NFR12), dùng cho cả dãy và phòng. Không xóa được thì hiện lý do ngay trong hộp. */
public class ConfirmDeleteDialog {

    private final Activity activity;
    private final Runnable viecXoa;
    private final Runnable khiXong;
    private AlertDialog dialog;

    /**
     * @param viecXoa việc xóa, chạy ở luồng nền
     * @param khiXong việc cần làm trên màn hình sau khi xóa xong
     */
    public ConfirmDeleteDialog(Activity activity, Runnable viecXoa, Runnable khiXong) {
        this.activity = activity;
        this.viecXoa = viecXoa;
        this.khiXong = khiXong;
    }

    public void show(String cauHoi, int idGiaiThich) {
        dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle(cauHoi)
                .setMessage(idGiaiThich)
                .setPositiveButton(R.string.xoa, null)
                .setNegativeButton(R.string.huy, null)
                .create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
        // Gắn sau show() để bấm Xóa không tự đóng hộp thoại khi chưa biết kết quả.
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(v -> onDeleteClick());
        // TalkBack tự đọc lý do khi câu giải thích đổi thành câu báo lỗi.
        dialog.findViewById(android.R.id.message)
                .setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
    }

    private void onDeleteClick() {
        setLoading(true);
        BackgroundTask.run(activity, viecXoa, this::onDeleted, this::onError);
    }

    private void onDeleted() {
        dialog.dismiss();
        khiXong.run();
        // Mở khóa xoay sau cùng: khiXong có thể đóng màn hình, lúc đó không cần dựng lại nữa.
        ScreenRotation.unlock(activity);
    }

    private void onError(RuntimeException e) {
        setLoading(false);
        dialog.setMessage(activity.getString(UiText.getLoi(e)));
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setVisibility(View.GONE);
        dialog.<TextView>findViewById(android.R.id.button2).setText(R.string.dong);
    }

    /** Đang xóa thì khóa cả Hủy, nút quay lại và xoay màn hình. */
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
}
