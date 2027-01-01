package com.example.nhatrodoan.activities;

import android.app.Activity;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RadioGroup;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.NguoiThue;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.FormErrors;
import com.example.nhatrodoan.utils.TaiKhoanManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.util.ArrayList;
import java.util.List;

/** Hộp thoại của MH15: tạo tài khoản, hoặc sửa vai trò khi có tkSua. */
public class TaiKhoanDialog {

    private static final String KEY_ID_NGUOI_THUE = "idNguoiThueDangChon";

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
    private View tilNguoiThue;
    private MaterialAutoCompleteTextView actNguoiThue;
    /** Những người gắn được, null là chưa đọc xong. */
    @Nullable
    private List<NguoiThue> dsNguoiThue;
    /** Người đang chọn để gắn, null là chưa chọn. */
    @Nullable
    private Long idNguoiThue;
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
        loi.addField(TaiKhoanManager.TRUONG_NGUOI_THUE, dialog.findViewById(R.id.tilNguoiThue));

        tilNguoiThue = dialog.findViewById(R.id.tilNguoiThue);
        actNguoiThue = dialog.findViewById(R.id.actNguoiThue);
        actNguoiThue.setOnItemClickListener(
                (ds, dong, viTri, id) -> idNguoiThue = dsNguoiThue.get(viTri).getId());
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
        loadNguoiThue();
    }

    private void loadNguoiThue() {
        BackgroundTask.load(activity, manager::getNguoiThueChuaCoTaiKhoan, this::onNguoiThueLoaded,
                e -> loi.show(e));
    }

    private void onNguoiThueLoaded(List<NguoiThue> ds) {
        dsNguoiThue = ds;
        List<String> dsChu = new ArrayList<>();
        for (NguoiThue n : ds) {
            dsChu.add(activity.getString(R.string.phong_va_ten, n.getMaPhong(), n.getHoTen()));
        }
        actNguoiThue.setAdapter(new ArrayAdapter<>(activity, android.R.layout.simple_list_item_1, dsChu));
        showNguoiThueDangChon();
        onVaiTroChanged();
    }

    /** Sau khi màn hình dựng lại, ô chọn còn trống nên phải điền lại theo mã đã nhớ. */
    private void showNguoiThueDangChon() {
        if (dsNguoiThue == null || idNguoiThue == null) {
            return;
        }
        for (NguoiThue n : dsNguoiThue) {
            if (idNguoiThue == n.getId()) {
                actNguoiThue.setText(
                        activity.getString(R.string.phong_va_ten, n.getMaPhong(), n.getHoTen()), false);
            }
        }
    }

    /** Vai trò Người thuê phải gắn với một người thuê (FR102.1), nên chọn vai trò này mới hiện ô chọn người. */
    private void onVaiTroChanged() {
        // Đang lưu mà chọn vai trò khác thì không được bật lại nút Lưu. Lưu lỗi thì onError() gọi lại hàm này.
        if (dangLuu) {
            return;
        }
        loi.clear();
        String vaiTro = getVaiTroDangChon();
        boolean chuaDoiGi = tkSua != null && vaiTro.equals(tkSua.getVaiTro());
        boolean phaiGan = !chuaDoiGi && TaiKhoan.VAI_TRO_NGUOI_THUE.equals(vaiTro);
        boolean coNguoiDeGan = dsNguoiThue != null && !dsNguoiThue.isEmpty();
        tilNguoiThue.setVisibility(phaiGan && coNguoiDeGan ? View.VISIBLE : View.GONE);
        // Chưa đọc xong danh sách thì chưa kết luận là không có ai.
        if (phaiGan && dsNguoiThue != null && !coNguoiDeGan) {
            loi.showMessage(activity.getString(R.string.loi_chua_co_nguoi_thue));
        }
        setSaveEnabled(!chuaDoiGi && (!phaiGan || coNguoiDeGan));
    }

    private void onSaveClick() {
        loi.clear();
        setLoading(true);
        String vaiTro = getVaiTroDangChon();
        // Đã chọn người rồi lại đổi sang vai trò khác thì không gắn ai.
        Long idGan = TaiKhoan.VAI_TRO_NGUOI_THUE.equals(vaiTro) ? idNguoiThue : null;
        if (tkSua != null) {
            BackgroundTask.run(activity, () -> manager.updateVaiTro(tkSua.getId(), vaiTro, idGan),
                    this::onSaved, this::onError);
            return;
        }
        TaiKhoan tk = new TaiKhoan();
        tk.setTenDangNhap(getText(R.id.edtTen));
        tk.setVaiTro(vaiTro);
        tk.setIdNguoiThue(idGan);
        String matKhau = getText(R.id.edtMatKhau);
        BackgroundTask.run(activity, () -> manager.insert(tk, matKhau), this::onSaved, this::onError);
    }

    private void onSaved() {
        dialog.dismiss();
        khiXong.run();
    }

    private void onError(RuntimeException e) {
        setLoading(false);
        onVaiTroChanged();
        loi.show(e);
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

    /** Chữ đang nhập, vai trò và người thuê đang chọn. Ô mật khẩu có saveEnabled = false nên không nằm trong này. */
    public Bundle saveState() {
        Bundle state = dialog.onSaveInstanceState();
        if (idNguoiThue != null) {
            state.putLong(KEY_ID_NGUOI_THUE, idNguoiThue);
        }
        return state;
    }

    public void restoreState(Bundle state) {
        dialog.onRestoreInstanceState(state);
        if (state.containsKey(KEY_ID_NGUOI_THUE)) {
            idNguoiThue = state.getLong(KEY_ID_NGUOI_THUE);
            showNguoiThueDangChon();
        }
        onVaiTroChanged();
    }

    /** Đang ghi thì khóa cả Hủy và nút quay lại, để không có cảnh bấm Hủy mà tài khoản vẫn được lưu. */
    private void setLoading(boolean dangCho) {
        dangLuu = dangCho;
        setSaveEnabled(!dangCho);
        dialog.getButton(DialogInterface.BUTTON_NEGATIVE).setEnabled(!dangCho);
        dialog.setCancelable(!dangCho);
        dialog.setCanceledOnTouchOutside(false);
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
