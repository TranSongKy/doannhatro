package com.example.nhatrodoan.activities;

import android.app.Activity;
import android.content.DialogInterface;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.HoaDon;
import com.example.nhatrodoan.models.ThanhToan;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.DateField;
import com.example.nhatrodoan.utils.DateUtils;
import com.example.nhatrodoan.utils.FormErrors;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.HoaDonCalculator;
import com.example.nhatrodoan.utils.ThuTienManager;
import com.example.nhatrodoan.utils.UiText;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Hộp ghi một lần thu tiền (FR58). Điền sẵn trả hết, hôm nay, tiền mặt vì đó là ca hay gặp nhất:
 * chỉ cần bấm Lưu. Trả một phần thì gõ đè số tiền.
 */
class ThuTienDialog {

    private static final String KEY_NGAY = "ngay";
    private static final String KEY_HINH_THUC = "hinhThuc";
    private static final String KEY_HOP = "hopThoai";

    /** Đúng thứ tự hiện trong ô chọn hình thức. */
    private static final String[] CAC_HINH_THUC = {
            ThanhToan.HINH_THUC_TIEN_MAT, ThanhToan.HINH_THUC_CHUYEN_KHOAN};

    private final Activity activity;
    private final ThuTienManager manager;
    private final HoaDon hoaDon;
    private final Consumer<String> khiXong;

    private AlertDialog dialog;
    private FormErrors loi;
    private EditText edtSoTien;
    private DateField oNgayTra;
    private MaterialAutoCompleteTextView actHinhThuc;
    private String hinhThuc = ThanhToan.HINH_THUC_TIEN_MAT;

    /** @param khiXong nhận câu "Đã ghi thu ...", màn hình tự đọc lại hóa đơn */
    ThuTienDialog(Activity activity, ThuTienManager manager, HoaDon hoaDon, Consumer<String> khiXong) {
        this.activity = activity;
        this.manager = manager;
        this.hoaDon = hoaDon;
        this.khiXong = khiXong;
    }

    /** @param state chữ đang nhập dở khi màn hình bị dựng lại, null là mở mới */
    void show(@Nullable Bundle state) {
        dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.ghi_thu_tien)
                .setView(R.layout.dialog_thu_tien)
                .setPositiveButton(R.string.luu, null)
                .setNegativeButton(R.string.huy, null)
                .create();
        // Lỡ chạm ra ngoài thì không mất chữ đang nhập.
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
        // Gắn sau show() để bấm Lưu không tự đóng hộp thoại khi còn lỗi.
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(v -> onSaveClick());
        bindViews();
        showGoiY();
        if (state != null) {
            dialog.onRestoreInstanceState(state.getBundle(KEY_HOP));
            oNgayTra.setNgay(state.getString(KEY_NGAY));
            hinhThuc = state.getString(KEY_HINH_THUC);
        }
        showHinhThuc();
    }

    private void bindViews() {
        edtSoTien = dialog.findViewById(R.id.edtSoTien);
        oNgayTra = new DateField(dialog.findViewById(R.id.tilNgayTra), false);
        actHinhThuc = dialog.findViewById(R.id.actHinhThuc);
        HopDongForm.showTienDaGo(dialog.findViewById(R.id.tilSoTien), R.string.so_tien_goi_y);
        loi = new FormErrors(dialog.findViewById(R.id.tvLoi));
        loi.addField(ThuTienManager.TRUONG_SO_TIEN, dialog.findViewById(R.id.tilSoTien));
        loi.addField(ThuTienManager.TRUONG_NGAY_TRA, dialog.findViewById(R.id.tilNgayTra));
        loi.addField(ThuTienManager.TRUONG_HINH_THUC, dialog.findViewById(R.id.tilHinhThuc));
    }

    private void showGoiY() {
        long conLai = HoaDonCalculator.calcConLai(hoaDon);
        dialog.<TextView>findViewById(R.id.tvConPhaiDong).setText(
                activity.getString(R.string.con_phai_dong, FormatUtils.formatMoney(conLai)));
        edtSoTien.setText(String.valueOf(conLai));
        edtSoTien.requestFocus();
        oNgayTra.setNgay(DateUtils.today());
    }

    private void showHinhThuc() {
        List<String> dsTen = new ArrayList<>();
        for (String h : CAC_HINH_THUC) {
            dsTen.add(activity.getString(UiText.getHinhThuc(h)));
        }
        HopDongForm.setDropdown(activity, actHinhThuc, dsTen);
        // false: chỉ đặt chữ, không lọc danh sách thả xuống theo chữ này.
        actHinhThuc.setText(activity.getString(UiText.getHinhThuc(hinhThuc)), false);
        actHinhThuc.setOnItemClickListener((ds, dong, viTri, id) -> hinhThuc = CAC_HINH_THUC[viTri]);
    }

    // ----- Ghi -----

    private void onSaveClick() {
        loi.clear();
        setLoading(true);
        ThanhToan tt = new ThanhToan();
        tt.setIdHoaDon(hoaDon.getId());
        tt.setSoTien(FormatUtils.parseMoney(edtSoTien.getText().toString()));
        tt.setNgayTra(oNgayTra.getNgay());
        tt.setHinhThuc(hinhThuc);
        BackgroundTask.run(activity, () -> manager.insert(tt), () -> {
            dialog.dismiss();
            khiXong.accept(activity.getString(
                    R.string.da_ghi_thu, FormatUtils.formatMoney(tt.getSoTien())));
        }, e -> {
            setLoading(false);
            loi.show(e);
        });
    }

    /** Đang ghi thì khóa cả Hủy và nút quay lại, để không có cảnh bấm Hủy mà vẫn được lưu. */
    private void setLoading(boolean dangCho) {
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setEnabled(!dangCho);
        dialog.getButton(DialogInterface.BUTTON_NEGATIVE).setEnabled(!dangCho);
        dialog.setCancelable(!dangCho);
        dialog.setCanceledOnTouchOutside(false);
    }

    // ----- Xoay máy và dựng lại màn hình -----

    boolean isShowing() {
        return dialog != null && dialog.isShowing();
    }

    Bundle saveState() {
        Bundle state = new Bundle();
        state.putString(KEY_NGAY, oNgayTra.getNgay());
        state.putString(KEY_HINH_THUC, hinhThuc);
        state.putBundle(KEY_HOP, dialog.onSaveInstanceState());
        return state;
    }

    void reopenCalendar() {
        oNgayTra.reopenCalendar();
    }

    void dismiss() {
        if (dialog != null) {
            oNgayTra.closeCalendar();
            dialog.dismiss();
        }
    }
}
