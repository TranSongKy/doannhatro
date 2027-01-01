package com.example.nhatrodoan.activities;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.adapters.HopDongAdapter;
import com.example.nhatrodoan.models.HopDong;
import com.example.nhatrodoan.models.Phong;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.DateUtils;
import com.example.nhatrodoan.utils.FormErrors;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.HoaDonCalculator;
import com.example.nhatrodoan.utils.HopDongManager;
import com.example.nhatrodoan.utils.NhaTroManager;
import com.example.nhatrodoan.utils.UiText;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

/** MH08: lập hợp đồng mới, hoặc xem, gia hạn, sửa, xóa một hợp đồng đã có. */
public class HopDongDetailActivity extends BaseActivity {

    private static final String EXTRA_ID = "idHopDong";
    private static final String KEY_HOP_SUA = "hopSua";

    private HopDongManager manager;
    private FormErrors loi;
    private MaterialToolbar toolbar;
    private View thanhCho;
    private View khoiForm;
    private View khoiChiTiet;
    private View btnLuu;
    private HopDongForm form;
    private HopDongDialog hopSua;
    private ConfirmDeleteDialog hopXoa;

    /** 0 là đang lập hợp đồng mới. */
    private long idHopDong;
    /** Hợp đồng như đang lưu trong CSDL, null khi lập mới hoặc chưa đọc xong. */
    private HopDong hopDong;
    /** Hộp thoại đang mở dở trước khi màn hình bị dựng lại, đọc xong hợp đồng thì mở lại. */
    private Bundle hopSuaDangDo;

    /** Đang ghi thì bấm quay lại không có tác dụng. */
    private final OnBackPressedCallback chanQuayLai = new OnBackPressedCallback(false) {
        @Override
        public void handleOnBackPressed() {
        }
    };

    public static Intent newIntentThem(Context context) {
        return new Intent(context, HopDongDetailActivity.class);
    }

    public static Intent newIntentXem(Context context, long idHopDong) {
        return newIntentThem(context).putExtra(EXTRA_ID, idHopDong);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!checkSession(TaiKhoan.VAI_TRO_CHU_TRO)) {
            return;
        }
        setContentView(R.layout.activity_hop_dong_detail);
        manager = new HopDongManager(this);
        idHopDong = getIntent().getLongExtra(EXTRA_ID, 0);
        toolbar = findViewById(R.id.toolbar);
        thanhCho = findViewById(R.id.thanhCho);
        khoiForm = findViewById(R.id.khoiForm);
        khoiChiTiet = findViewById(R.id.khoiChiTiet);
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        getOnBackPressedDispatcher().addCallback(this, chanQuayLai);
        if (idHopDong == 0) {
            openForm(savedInstanceState);
        } else {
            openChiTiet(savedInstanceState);
        }
    }

    // ----- Lập hợp đồng (FR16) -----

    private void openForm(@Nullable Bundle state) {
        toolbar.setTitle(R.string.lap_hop_dong);
        loi = new FormErrors(findViewById(R.id.tvLoi));
        form = new HopDongForm(this, khoiForm, manager, loi, loi::show);
        btnLuu = findViewById(R.id.btnLuu);
        btnLuu.setEnabled(false);
        btnLuu.setOnClickListener(v -> onSaveClick());
        khoiForm.setVisibility(View.VISIBLE);
        if (state != null) {
            form.restoreState(state);
        }
        NhaTroManager nhaTroManager = new NhaTroManager(this);
        BackgroundTask.load(this, () -> nhaTroManager.searchPhong("", Phong.TRANG_THAI_TRONG),
                this::onPhongTrongLoaded, this::onLoadError);
    }

    private void onPhongTrongLoaded(List<Phong> ds) {
        thanhCho.setVisibility(View.INVISIBLE);
        form.setDsPhong(ds);
        btnLuu.setEnabled(!ds.isEmpty());
        if (ds.isEmpty()) {
            loi.showMessage(getString(R.string.khong_con_phong_trong));
        }
    }

    private void onSaveClick() {
        loi.clear();
        setSaving(true);
        HopDong h = form.getHopDong();
        Long tienPhongDaSua = form.getTienPhongDaSua();
        // Trả trước thì hóa đơn nhận phòng được lập cùng lúc (FR49).
        int idCauBao = form.isTraTruoc() ? R.string.da_lap_hop_dong_va_hoa_don : R.string.da_lap_hop_dong;
        BackgroundTask.run(this, () -> manager.insert(h, tienPhongDaSua),
                () -> closeWithMessage(getString(idCauBao, form.getMaPhong())),
                e -> {
                    setSaving(false);
                    loi.show(e);
                });
    }

    private void setSaving(boolean dangGhi) {
        thanhCho.setVisibility(dangGhi ? View.VISIBLE : View.INVISIBLE);
        btnLuu.setEnabled(!dangGhi);
        chanQuayLai.setEnabled(dangGhi);
    }

    // ----- Xem hợp đồng -----

    private void openChiTiet(@Nullable Bundle state) {
        findViewById(R.id.btnDoiGia).setOnClickListener(v -> openHopSua(HopDongDialog.GIA_THUE, null));
        findViewById(R.id.btnDoiNguoi).setOnClickListener(
                v -> openHopSua(HopDongDialog.NGUOI_DAI_DIEN, null));
        findViewById(R.id.btnDoiSoXe).setOnClickListener(v -> openHopSua(HopDongDialog.SO_XE, null));
        findViewById(R.id.btnGiaHan).setOnClickListener(v -> openHopSua(HopDongDialog.GIA_HAN, null));
        findViewById(R.id.btnXoa).setOnClickListener(v -> confirmDelete());
        if (state != null) {
            hopSuaDangDo = state.getBundle(KEY_HOP_SUA);
        }
        loadHopDong();
    }

    private void loadHopDong() {
        thanhCho.setVisibility(View.VISIBLE);
        BackgroundTask.load(this, () -> manager.getById(idHopDong), this::showHopDong, this::onLoadError);
    }

    private void showHopDong(HopDong h) {
        hopDong = h;
        thanhCho.setVisibility(View.INVISIBLE);
        toolbar.setTitle(getString(R.string.hop_dong_phong, h.getMaPhong()));
        HopDongAdapter.showTrangThai(khoiChiTiet.findViewById(R.id.khoiNhan), h);
        showGiaThue(h);
        setInfo(R.id.tvThoiHan, getString(R.string.tu_den, FormatUtils.formatDate(h.getNgayBatDau()),
                FormatUtils.formatDate(h.getNgayKetThuc())));
        setInfo(R.id.tvNguoiDaiDien, h.getTenNguoiDaiDien());
        setInfo(R.id.tvSoXe, getString(R.string.so_xe_gia_tri, h.getSoXe()));
        setInfo(R.id.tvCachThu, getString(UiText.getCachThu(h.getCachThu())));
        setInfo(R.id.tvTienCoc, FormatUtils.formatMoney(h.getTienCoc()));
        setInfo(R.id.tvChiSoDien, String.valueOf(h.getChiSoDienBanDau()));
        setInfo(R.id.tvChiSoNuoc, String.valueOf(h.getChiSoNuocBanDau()));

        int hienNutSua = h.isDaKetThuc() ? View.GONE : View.VISIBLE;
        for (int id : new int[]{R.id.btnDoiGia, R.id.btnDoiNguoi, R.id.btnDoiSoXe, R.id.khoiViec}) {
            findViewById(id).setVisibility(hienNutSua);
        }
        khoiChiTiet.setVisibility(View.VISIBLE);
        if (hopSuaDangDo != null) {
            openHopSua(HopDongDialog.getViec(hopSuaDangDo), hopSuaDangDo);
            hopSuaDangDo = null;
        }
    }

    /** Số lớn là giá của tháng này. Có đổi giá thì thêm một dòng: giá sắp tới, hoặc giá trước đó (FR22). */
    private void showGiaThue(HopDong h) {
        String thangNay = DateUtils.getMonth(DateUtils.today());
        setInfo(R.id.tvGiaThue, FormatUtils.formatMoney(HoaDonCalculator.getGiaThue(h, thangNay)));
        TextView tvDoiGia = findViewById(R.id.tvDoiGia);
        boolean daDoiGia = h.getThangApDung() != null;
        tvDoiGia.setVisibility(daDoiGia ? View.VISIBLE : View.GONE);
        if (daDoiGia) {
            boolean chuaToi = thangNay.compareTo(h.getThangApDung()) < 0;
            tvDoiGia.setText(getString(chuaToi ? R.string.gia_tu_thang : R.string.gia_truoc_thang,
                    FormatUtils.formatMonth(h.getThangApDung()),
                    FormatUtils.formatMoney(chuaToi ? h.getGiaMoi() : h.getGiaTruoc())));
        }
    }

    private void setInfo(int id, String chu) {
        this.<TextView>findViewById(id).setText(chu);
    }

    // ----- Sửa, xóa (FR21, FR22, FR30) -----

    private void openHopSua(int viec, @Nullable Bundle state) {
        if (hopSua != null && hopSua.isShowing()) {
            return;
        }
        hopSua = new HopDongDialog(this, manager, hopDong, viec, cauBao -> {
            loadHopDong();
            showSnackbar(findViewById(R.id.btnGiaHan), cauBao);
        });
        hopSua.show(state);
    }

    private void confirmDelete() {
        if (hopXoa != null && hopXoa.isShowing()) {
            return;
        }
        hopXoa = new ConfirmDeleteDialog(this, () -> manager.delete(idHopDong),
                () -> closeWithMessage(getString(R.string.da_xoa_hop_dong, hopDong.getMaPhong())));
        hopXoa.show(getString(R.string.xoa_hop_dong_hoi, hopDong.getMaPhong()),
                R.string.xoa_hop_dong_giai_thich);
    }

    // ----- Phần chung -----

    private void onLoadError(RuntimeException e) {
        closeWithMessage(UiText.getCauLoi(this, e));
    }

    /** Dùng Toast vì màn hình này đóng ngay, Snackbar sẽ mất theo. */
    private void closeWithMessage(String thongBao) {
        Toast.makeText(getApplicationContext(), thongBao, Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (form != null) {
            form.saveState(outState);
        }
        if (hopSua != null && hopSua.isShowing()) {
            outState.putBundle(KEY_HOP_SUA, hopSua.saveState());
        }
    }

    /** Xoay máy không dựng lại màn hình (configChanges), chỉ lịch đang mở là phải mở lại cho vừa. */
    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (form != null) {
            form.reopenCalendar();
        }
        if (hopSua != null) {
            hopSua.reopenCalendar();
        }
    }

    @Override
    protected void onDestroy() {
        if (form != null) {
            form.closeCalendar();
        }
        if (hopSua != null) {
            hopSua.dismiss();
        }
        if (hopXoa != null) {
            hopXoa.dismiss();
        }
        super.onDestroy();
    }
}
