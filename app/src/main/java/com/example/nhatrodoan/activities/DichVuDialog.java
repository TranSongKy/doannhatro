package com.example.nhatrodoan.activities;

import android.app.Activity;
import android.content.DialogInterface;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.DichVu;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.FormErrors;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.HoaDonCalculator;
import com.example.nhatrodoan.utils.HoaDonManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Hộp thoại bảng giá của MH02: xem và sửa 5 đơn giá dịch vụ (FR32). */
class DichVuDialog {

    private final Activity activity;
    private final HoaDonManager manager;
    private final Runnable khiLuuXong;
    private final Consumer<RuntimeException> khiKhongDocDuoc;

    /** Loại dịch vụ và ô nhập của nó. LinkedHashMap giữ đúng thứ tự thêm vào, nên lỗi hiện từ trên xuống. */
    private final Map<String, EditText> cacO = new LinkedHashMap<>();
    private AlertDialog dialog;
    private FormErrors loi;
    /** Đã bấm mở, đang đọc CSDL. Chặn bấm hai lần ra hai hộp thoại. */
    private boolean dangDoc;

    DichVuDialog(Activity activity, HoaDonManager manager, Runnable khiLuuXong,
                 Consumer<RuntimeException> khiKhongDocDuoc) {
        this.activity = activity;
        this.manager = manager;
        this.khiLuuXong = khiLuuXong;
        this.khiKhongDocDuoc = khiKhongDocDuoc;
    }

    /**
     * Đọc giá xong mới mở hộp, để giá cũ không đè lên số người dùng vừa gõ.
     *
     * @param state chữ đang nhập dở khi màn hình bị dựng lại, null là mở mới
     */
    void open(@Nullable Bundle state) {
        if (dangDoc || isShowing()) {
            return;
        }
        dangDoc = true;
        BackgroundTask.load(activity, manager::getBangGia, ds -> {
            dangDoc = false;
            show(ds, state);
        }, e -> {
            dangDoc = false;
            khiKhongDocDuoc.accept(e);
        });
    }

    private void show(List<DichVu> ds, @Nullable Bundle state) {
        dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.bang_gia)
                .setView(R.layout.dialog_dich_vu)
                .setPositiveButton(R.string.luu, null)
                .setNegativeButton(R.string.huy, null)
                .create();
        // Lỡ chạm ra ngoài thì không mất chữ đang nhập.
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(v -> onSaveClick());
        dialog.<TextView>findViewById(R.id.tvGiaiThichGiaDien).setText(activity.getString(
                R.string.gia_dien_giai_thich, FormatUtils.formatMoney(HoaDonCalculator.GIA_DIEN_GOI_Y)));

        loi = new FormErrors(dialog.findViewById(R.id.tvLoi));
        cacO.clear();
        addField(DichVu.LOAI_DIEN, R.id.tilGiaDien);
        addField(DichVu.LOAI_NUOC, R.id.tilGiaNuoc);
        addField(DichVu.LOAI_INTERNET, R.id.tilGiaInternet);
        addField(DichVu.LOAI_RAC, R.id.tilGiaRac);
        addField(DichVu.LOAI_GUI_XE, R.id.tilGiaGuiXe);
        showBangGia(ds);
        if (state != null) {
            dialog.onRestoreInstanceState(state);
        }
    }

    private void addField(String loaiDichVu, int idO) {
        TextInputLayout o = dialog.findViewById(idO);
        cacO.put(loaiDichVu, o.getEditText());
        loi.addField(loaiDichVu, o);
        HopDongForm.showTienDaGo(o, R.string.don_gia_goi_y);
    }

    private void showBangGia(List<DichVu> ds) {
        for (DichVu d : ds) {
            Long gia = d.getDonGia();
            // FR32.2: chỉ điền sẵn giá điện, và chỉ khi chưa lưu bảng giá lần nào.
            if (gia == null && DichVu.LOAI_DIEN.equals(d.getLoaiDichVu())) {
                gia = HoaDonCalculator.GIA_DIEN_GOI_Y;
            }
            if (gia != null) {
                cacO.get(d.getLoaiDichVu()).setText(String.valueOf(gia));
            }
        }
    }

    // ----- Ghi -----

    private void onSaveClick() {
        loi.clear();
        setLoading(true);
        List<DichVu> ds = new ArrayList<>();
        for (Map.Entry<String, EditText> o : cacO.entrySet()) {
            // Ô để trống đọc thành -1, Manager sẽ từ chối.
            ds.add(new DichVu(o.getKey(), FormatUtils.parseNumber(o.getValue().getText().toString())));
        }
        BackgroundTask.run(activity, () -> manager.saveBangGia(ds), () -> {
            dialog.dismiss();
            khiLuuXong.run();
        }, e -> {
            setLoading(false);
            loi.show(e);
        });
    }

    /** Đang ghi thì khóa cả Hủy và nút quay lại, để không có cảnh bấm Hủy mà giá vẫn đổi. */
    private void setLoading(boolean dangCho) {
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setEnabled(!dangCho);
        dialog.getButton(DialogInterface.BUTTON_NEGATIVE).setEnabled(!dangCho);
        dialog.setCancelable(!dangCho);
        dialog.setCanceledOnTouchOutside(false);
    }

    // ----- Dựng lại màn hình -----

    boolean isShowing() {
        return dialog != null && dialog.isShowing();
    }

    Bundle saveState() {
        return dialog.onSaveInstanceState();
    }

    void dismiss() {
        if (dialog != null) {
            dialog.dismiss();
        }
    }
}
