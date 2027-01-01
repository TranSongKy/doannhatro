package com.example.nhatrodoan.activities;

import android.app.Activity;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.HopDong;
import com.example.nhatrodoan.models.NguoiThue;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.DateField;
import com.example.nhatrodoan.utils.DateUtils;
import com.example.nhatrodoan.utils.FormErrors;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.HopDongManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Hộp thoại sửa hợp đồng ở MH08: gia hạn, đổi người đại diện, đổi số xe, đổi giá thuê.
 * Bốn việc dùng chung một lớp vì khóa nút, báo lỗi, xoay máy giống hệt nhau, chỉ khác ô nhập.
 */
class HopDongDialog {

    static final int GIA_HAN = 1;
    static final int NGUOI_DAI_DIEN = 2;
    static final int SO_XE = 3;
    static final int GIA_THUE = 4;

    private static final String KEY_VIEC = "viec";
    private static final String KEY_NGAY = "ngay";
    private static final String KEY_NGUOI = "idNguoi";
    private static final String KEY_THANG = "thang";
    private static final String KEY_HOP = "hopThoai";

    private final Activity activity;
    private final HopDongManager manager;
    private final HopDong hopDong;
    private final int viec;
    private final Consumer<String> khiXong;

    private AlertDialog dialog;
    private FormErrors loi;
    private DateField oNgayKetThuc;
    private MaterialAutoCompleteTextView actNguoiDaiDien;
    private EditText edtSoXe;
    private EditText edtGiaThue;
    private MaterialAutoCompleteTextView actThang;

    private List<NguoiThue> dsNguoi = new ArrayList<>();
    private long idNguoiDaiDien;
    /** null là chưa đọc xong các tháng chọn được. */
    private String thangApDung;

    /** @param khiXong nhận câu báo đã làm xong, màn hình tự đọc lại hợp đồng */
    HopDongDialog(Activity activity, HopDongManager manager, HopDong hopDong, int viec,
                  Consumer<String> khiXong) {
        this.activity = activity;
        this.manager = manager;
        this.hopDong = hopDong;
        this.viec = viec;
        this.khiXong = khiXong;
    }

    /** Việc đang làm dở trong trạng thái đã lưu. */
    static int getViec(Bundle state) {
        return state.getInt(KEY_VIEC);
    }

    /** @param state chữ đang nhập dở khi màn hình bị dựng lại, null là mở mới */
    void show(@Nullable Bundle state) {
        dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle(getTieuDe())
                .setView(R.layout.dialog_hop_dong)
                .setPositiveButton(R.string.luu, null)
                .setNegativeButton(R.string.huy, null)
                .create();
        // Lỡ chạm ra ngoài thì không mất chữ đang nhập.
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(v -> onSaveClick());
        bindViews();
        showHopDong();
        if (state != null) {
            dialog.onRestoreInstanceState(state.getBundle(KEY_HOP));
            oNgayKetThuc.setNgay(state.getString(KEY_NGAY));
            idNguoiDaiDien = state.getLong(KEY_NGUOI);
            thangApDung = state.getString(KEY_THANG);
        }
        showViec();
    }

    private int getTieuDe() {
        switch (viec) {
            case GIA_HAN:
                return R.string.gia_han;
            case NGUOI_DAI_DIEN:
                return R.string.doi_nguoi_dai_dien;
            case SO_XE:
                return R.string.doi_so_xe;
            default:
                return R.string.doi_gia_thue;
        }
    }

    private void bindViews() {
        oNgayKetThuc = new DateField(dialog.findViewById(R.id.tilNgayKetThuc), false);
        actNguoiDaiDien = dialog.findViewById(R.id.actNguoiDaiDien);
        edtSoXe = dialog.findViewById(R.id.edtSoXe);
        edtGiaThue = dialog.findViewById(R.id.edtGiaThue);
        actThang = dialog.findViewById(R.id.actThangApDung);
        HopDongForm.showTienDaGo(dialog.findViewById(R.id.tilGiaThue), R.string.gia_niem_yet_goi_y);

        loi = new FormErrors(dialog.findViewById(R.id.tvLoi));
        loi.addField(HopDongManager.TRUONG_NGAY_KET_THUC, dialog.findViewById(R.id.tilNgayKetThuc));
        loi.addField(HopDongManager.TRUONG_NGUOI_DAI_DIEN, dialog.findViewById(R.id.tilNguoiDaiDien));
        loi.addField(HopDongManager.TRUONG_SO_XE, dialog.findViewById(R.id.tilSoXe));
        loi.addField(HopDongManager.TRUONG_GIA_THUE, dialog.findViewById(R.id.tilGiaThue));
        loi.addField(HopDongManager.TRUONG_THANG_AP_DUNG, dialog.findViewById(R.id.tilThangApDung));
    }

    /** Điền sẵn giá trị đang lưu. */
    private void showHopDong() {
        oNgayKetThuc.setNgay(hopDong.getNgayKetThuc());
        idNguoiDaiDien = hopDong.getIdNguoiDaiDien();
        edtSoXe.setText(String.valueOf(hopDong.getSoXe()));
        edtGiaThue.setText(String.valueOf(hopDong.getGiaMoi()));
    }

    /**
     * Đang có lần đổi giá mà giá đó chưa lên hóa đơn thì giữ tháng của lần đó để sửa lại.
     * Còn lại thì gợi ý tháng sau, tháng sau cũng đã có hóa đơn thì tháng đầu tiên chưa có.
     */
    private String getThangGoiY(List<String> dsThang) {
        if (dsThang.contains(hopDong.getThangApDung())) {
            return hopDong.getThangApDung();
        }
        String thangSau = DateUtils.getNextMonth(DateUtils.getMonth(DateUtils.today()));
        return dsThang.contains(thangSau) ? thangSau : dsThang.get(0);
    }

    /** Chỉ hiện ô của việc đang làm. */
    private void showViec() {
        switch (viec) {
            case GIA_HAN:
                showO(R.id.tilNgayKetThuc);
                break;
            case NGUOI_DAI_DIEN:
                showO(R.id.tilNguoiDaiDien);
                loadNguoiDangO();
                break;
            case SO_XE:
                showO(R.id.tilSoXe);
                break;
            default:
                showO(R.id.tilGiaThue);
                showO(R.id.tilThangApDung);
                loadDsThang();
        }
    }

    private void showO(int id) {
        dialog.findViewById(id).setVisibility(View.VISIBLE);
    }

    private void loadNguoiDangO() {
        setLoading(true);
        BackgroundTask.load(activity, () -> manager.getNguoiDangO(hopDong.getIdPhong()), ds -> {
            setLoading(false);
            dsNguoi = ds;
            HopDongForm.showNguoi(activity, actNguoiDaiDien, ds, idNguoiDaiDien);
            actNguoiDaiDien.setOnItemClickListener(
                    (danhSach, dong, viTri, id) -> idNguoiDaiDien = dsNguoi.get(viTri).getId());
        }, this::onError);
    }

    /** Chọn được tháng nào còn tùy tháng nào đã có hóa đơn, nên phải đọc CSDL (FR22.1). */
    private void loadDsThang() {
        setLoading(true);
        BackgroundTask.load(activity, () -> manager.getThangCoTheDoiGia(hopDong.getId()), ds -> {
            setLoading(false);
            showDsThang(ds);
        }, this::onError);
    }

    private void showDsThang(List<String> dsThang) {
        if (!dsThang.contains(thangApDung)) {
            thangApDung = getThangGoiY(dsThang);
        }
        List<String> dsChu = new ArrayList<>();
        for (String thang : dsThang) {
            dsChu.add(getTenThang(thang));
        }
        HopDongForm.setDropdown(activity, actThang, dsChu);
        actThang.setText(getTenThang(thangApDung), false);
        // Giá mới lần trước còn sửa được thì giá trước vẫn là giá trước lần đó, nên nói rõ cho khỏi nhầm.
        boolean dangSuaLanTruoc = dsThang.contains(hopDong.getThangApDung());
        long giaTruoc = dangSuaLanTruoc ? hopDong.getGiaTruoc() : hopDong.getGiaMoi();
        dialog.<TextInputLayout>findViewById(R.id.tilThangApDung).setHelperText(activity.getString(
                R.string.gia_cac_thang_truoc, FormatUtils.formatMoney(giaTruoc)));
        actThang.setOnItemClickListener((ds, dong, viTri, id) -> thangApDung = dsThang.get(viTri));
    }

    private String getTenThang(String thang) {
        return activity.getString(R.string.thang, FormatUtils.formatMonth(thang));
    }

    // ----- Ghi -----

    private void onSaveClick() {
        loi.clear();
        setLoading(true);
        long id = hopDong.getId();
        switch (viec) {
            case GIA_HAN: {
                String ngay = oNgayKetThuc.getNgay();
                save(() -> manager.updateNgayKetThuc(id, ngay),
                        activity.getString(R.string.da_doi_ngay_ket_thuc, FormatUtils.formatDate(ngay)));
                break;
            }
            case NGUOI_DAI_DIEN: {
                long idNguoi = idNguoiDaiDien;
                save(() -> manager.updateNguoiDaiDien(id, idNguoi), activity.getString(
                        R.string.da_doi_nguoi_dai_dien, actNguoiDaiDien.getText()));
                break;
            }
            case SO_XE: {
                int soXe = HopDongForm.readInt(edtSoXe);
                save(() -> manager.updateSoXe(id, soXe),
                        activity.getString(R.string.da_doi_so_xe, soXe));
                break;
            }
            default: {
                long gia = FormatUtils.parseMoney(edtGiaThue.getText().toString());
                String thang = thangApDung;
                save(() -> manager.updateGiaThue(id, gia, thang), activity.getString(
                        R.string.da_doi_gia_thue, FormatUtils.formatMoney(gia), FormatUtils.formatMonth(thang)));
            }
        }
    }

    private void save(Runnable viecGhi, String cauBao) {
        BackgroundTask.run(activity, viecGhi, () -> {
            dialog.dismiss();
            khiXong.accept(cauBao);
        }, this::onError);
    }

    private void onError(RuntimeException e) {
        setLoading(false);
        loi.show(e);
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
        state.putInt(KEY_VIEC, viec);
        state.putString(KEY_NGAY, oNgayKetThuc.getNgay());
        state.putLong(KEY_NGUOI, idNguoiDaiDien);
        state.putString(KEY_THANG, thangApDung);
        state.putBundle(KEY_HOP, dialog.onSaveInstanceState());
        return state;
    }

    void reopenCalendar() {
        oNgayKetThuc.reopenCalendar();
    }

    void dismiss() {
        if (dialog != null) {
            oNgayKetThuc.closeCalendar();
            dialog.dismiss();
        }
    }
}
