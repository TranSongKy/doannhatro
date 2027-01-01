package com.example.nhatrodoan.activities;

import android.app.Activity;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.ChiSoDienNuoc;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.FormErrors;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.HoaDonCalculator;
import com.example.nhatrodoan.utils.HoaDonManager;
import com.example.nhatrodoan.utils.TextChangeWatcher;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

import java.util.function.Consumer;
import java.util.function.Supplier;

/** Hộp thoại của MH09: nhập chỉ số một kỳ, sửa kỳ đã chốt, hoặc sửa chỉ số lúc nhận phòng. */
class ChiSoDienNuocDialog {

    private static final String KEY_HOP_DONG = "idHopDong";
    private static final String KEY_BAN_DAU = "suaBanDau";
    private static final String KEY_HOP = "hopThoai";
    private static final String KEY_DIEN = "dienDangGo";
    private static final String KEY_NUOC = "nuocDangGo";
    private static final String KEY_CAU_BAO = "cauBao";

    private final Activity activity;
    private final HoaDonManager manager;
    private final ChiSoDienNuoc chiSo;
    private final Runnable khiDoiSo;
    private final Consumer<String> khiLuuXong;

    private AlertDialog dialog;
    private FormErrors loi;
    private EditText edtDien;
    private EditText edtNuoc;
    /** true là đang sửa chỉ số lúc nhận phòng, false là chỉ số của kỳ. */
    private boolean suaBanDau;
    /** Số đang gõ cho kỳ, giữ lại trong lúc sang sửa chỉ số lúc nhận phòng. */
    private String dienDangGo;
    private String nuocDangGo;
    /** Câu báo hiện trong hộp của kỳ sau khi sửa số lúc nhận phòng, null là không có. */
    private String cauBao;

    /**
     * @param khiDoiSo   gọi khi số lúc nhận phòng vừa đổi mà hộp còn mở, màn hình đọc lại danh sách
     * @param khiLuuXong gọi khi hộp đã đóng, nhận câu báo đã lưu, màn hình tự đọc lại danh sách
     */
    ChiSoDienNuocDialog(Activity activity, HoaDonManager manager, ChiSoDienNuoc chiSo,
                        Runnable khiDoiSo, Consumer<String> khiLuuXong) {
        this.activity = activity;
        this.manager = manager;
        this.chiSo = chiSo;
        this.khiDoiSo = khiDoiSo;
        this.khiLuuXong = khiLuuXong;
    }

    /** Hợp đồng đang nhập dở trong trạng thái đã lưu. */
    static long getIdHopDong(Bundle state) {
        return state.getLong(KEY_HOP_DONG);
    }

    /** @param state chữ đang nhập dở khi màn hình bị dựng lại, null là mở mới */
    void show(@Nullable Bundle state) {
        if (state == null) {
            open();
            return;
        }
        suaBanDau = state.getBoolean(KEY_BAN_DAU);
        dienDangGo = state.getString(KEY_DIEN);
        nuocDangGo = state.getString(KEY_NUOC);
        cauBao = state.getString(KEY_CAU_BAO);
        open();
        dialog.onRestoreInstanceState(state.getBundle(KEY_HOP));
    }

    private void open() {
        dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle(getTieuDe())
                .setView(R.layout.dialog_chi_so)
                .setPositiveButton(R.string.luu, null)
                .setNegativeButton(R.string.huy, null)
                .create();
        // Lỡ chạm ra ngoài thì không mất số đang nhập.
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(v -> onSaveClick());

        TextInputLayout tilDien = dialog.findViewById(R.id.tilChiSoDien);
        TextInputLayout tilNuoc = dialog.findViewById(R.id.tilChiSoNuoc);
        edtDien = tilDien.getEditText();
        edtNuoc = tilNuoc.getEditText();
        loi = new FormErrors(dialog.findViewById(R.id.tvLoi));
        loi.addField(HoaDonManager.TRUONG_CHI_SO_DIEN, tilDien);
        loi.addField(HoaDonManager.TRUONG_CHI_SO_NUOC, tilNuoc);
        if (suaBanDau) {
            // Hủy hay nút quay lại đều về hộp của kỳ, nơi đang gõ dở.
            dialog.setOnCancelListener(d -> backToKy());
            dialog.getButton(DialogInterface.BUTTON_NEGATIVE).setOnClickListener(v -> dialog.cancel());
            showChiSoBanDau(tilDien, tilNuoc);
        } else {
            showChiSoCuaKy(tilDien, tilNuoc);
        }
    }

    private String getTieuDe() {
        return suaBanDau ? activity.getString(R.string.sua_luc_nhan_phong, chiSo.getMaPhong())
                : activity.getString(R.string.chot_phong_thang, chiSo.getMaPhong(), getThang());
    }

    private String getThang() {
        return FormatUtils.formatMonth(chiSo.getKy());
    }

    /** Ở kỳ đầu, chỉ số cũ chính là chỉ số lúc nhận phòng. */
    private void showChiSoBanDau(TextInputLayout tilDien, TextInputLayout tilNuoc) {
        tilDien.setHint(R.string.chi_so_dien);
        tilNuoc.setHint(R.string.chi_so_nuoc);
        edtDien.setText(String.valueOf(chiSo.getChiSoDienCu()));
        edtNuoc.setText(String.valueOf(chiSo.getChiSoNuocCu()));
    }

    private void showChiSoCuaKy(TextInputLayout tilDien, TextInputLayout tilNuoc) {
        tilDien.setHint(R.string.chi_so_dien_moi);
        tilNuoc.setHint(R.string.chi_so_nuoc_moi);
        showTieuThu(tilDien, chiSo.getChiSoDienCu(), R.string.so_cu_da_dung_dien);
        showTieuThu(tilNuoc, chiSo.getChiSoNuocCu(), R.string.so_cu_da_dung_nuoc);
        if (chiSo.isDaChot()) {
            edtDien.setText(String.valueOf(chiSo.getChiSoDienMoi()));
            edtNuoc.setText(String.valueOf(chiSo.getChiSoNuocMoi()));
        }
        if (chiSo.isKyDau()) {
            View btn = dialog.findViewById(R.id.btnSuaBanDau);
            btn.setVisibility(View.VISIBLE);
            btn.setOnClickListener(v -> openBanDau());
        }
        if (cauBao != null) {
            TextView tvCauBao = dialog.findViewById(R.id.tvCauBao);
            tvCauBao.setText(cauBao);
            tvCauBao.setVisibility(View.VISIBLE);
            // Ô đầu tiên đang giữ con trỏ, ở máy nhỏ chữ to nó kéo hộp cuộn xuống làm khuất câu báo.
            tvCauBao.setFocusableInTouchMode(true);
            tvCauBao.requestFocus();
        }
    }

    private void openBanDau() {
        dienDangGo = edtDien.getText().toString();
        nuocDangGo = edtNuoc.getText().toString();
        dialog.dismiss();
        cauBao = null;
        suaBanDau = true;
        open();
    }

    private void backToKy() {
        suaBanDau = false;
        open();
        edtDien.setText(dienDangGo);
        edtNuoc.setText(nuocDangGo);
    }

    /** Dưới ô luôn có số cũ, gõ tới đâu thì hiện lượng đã dùng tới đó để dễ thấy gõ nhầm. */
    private void showTieuThu(TextInputLayout o, int chiSoCu, int idCauDaDung) {
        Runnable capNhat = () -> {
            int chiSoMoi = HopDongForm.readInt(o.getEditText());
            o.setHelperText(chiSoMoi < chiSoCu ? activity.getString(R.string.so_cu, chiSoCu)
                    : activity.getString(idCauDaDung, chiSoCu, HoaDonCalculator.getTieuThu(chiSoCu, chiSoMoi)));
        };
        o.getEditText().addTextChangedListener(new TextChangeWatcher(capNhat));
        capNhat.run();
    }

    // ----- Ghi -----

    private void onSaveClick() {
        loi.clear();
        setLoading(true);
        int dien = HopDongForm.readInt(edtDien);
        int nuoc = HopDongForm.readInt(edtNuoc);
        if (suaBanDau) {
            save(() -> manager.updateChiSoBanDau(chiSo.getIdHopDong(), dien, nuoc),
                    activity.getString(R.string.da_sua_so_luc_nhan_phong, chiSo.getMaPhong()), cau -> {
                        chiSo.setChiSoDienCu(dien);
                        chiSo.setChiSoNuocCu(nuoc);
                        // Hộp của kỳ mở lại ngay, câu báo ở đáy màn sẽ bị mờ nên phải hiện trong hộp.
                        cauBao = cau;
                        backToKy();
                        khiDoiSo.run();
                    });
            return;
        }
        ChiSoDienNuoc c = new ChiSoDienNuoc();
        c.setIdHopDong(chiSo.getIdHopDong());
        c.setKy(chiSo.getKy());
        c.setChiSoDienMoi(dien);
        c.setChiSoNuocMoi(nuoc);
        if (chiSo.isDaChot()) {
            save(() -> manager.updateChiSo(c),
                    activity.getString(R.string.da_sua_chi_so, chiSo.getMaPhong(), getThang()), khiLuuXong);
        } else {
            save(() -> {
                manager.insertChiSo(c);
                return false;
            }, activity.getString(R.string.da_chot, chiSo.getMaPhong(), getThang()), khiLuuXong);
        }
    }

    /**
     * @param viecGhi    trả về true khi việc sửa làm một hóa đơn được tính lại, để báo thêm cho chủ trọ (FR38.3)
     * @param khiDongHop việc làm sau khi đóng hộp, nhận câu báo đã ghép đủ
     */
    private void save(Supplier<Boolean> viecGhi, String daLuu, Consumer<String> khiDongHop) {
        BackgroundTask.load(activity, viecGhi, daTinhLai -> {
            dialog.dismiss();
            khiDongHop.accept(daTinhLai ? activity.getString(R.string.kem_tinh_lai_hoa_don, daLuu) : daLuu);
        }, e -> {
            setLoading(false);
            loi.show(e);
        });
    }

    /** Đang ghi thì khóa mọi nút và nút quay lại, để không có cảnh bấm Hủy mà số vẫn được lưu. */
    private void setLoading(boolean dangCho) {
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setEnabled(!dangCho);
        dialog.getButton(DialogInterface.BUTTON_NEGATIVE).setEnabled(!dangCho);
        dialog.findViewById(R.id.btnSuaBanDau).setEnabled(!dangCho);
        dialog.setCancelable(!dangCho);
        dialog.setCanceledOnTouchOutside(false);
    }

    // ----- Dựng lại màn hình -----

    boolean isShowing() {
        return dialog != null && dialog.isShowing();
    }

    Bundle saveState() {
        Bundle state = new Bundle();
        state.putLong(KEY_HOP_DONG, chiSo.getIdHopDong());
        state.putBoolean(KEY_BAN_DAU, suaBanDau);
        state.putString(KEY_DIEN, dienDangGo);
        state.putString(KEY_NUOC, nuocDangGo);
        state.putString(KEY_CAU_BAO, cauBao);
        state.putBundle(KEY_HOP, dialog.onSaveInstanceState());
        return state;
    }

    void dismiss() {
        if (dialog != null) {
            dialog.dismiss();
        }
    }
}
