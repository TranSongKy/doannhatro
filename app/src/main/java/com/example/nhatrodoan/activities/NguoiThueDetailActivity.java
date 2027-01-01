package com.example.nhatrodoan.activities;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.NguoiThue;
import com.example.nhatrodoan.models.Phong;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.DateField;
import com.example.nhatrodoan.utils.FormErrors;
import com.example.nhatrodoan.utils.NhaTroManager;
import com.example.nhatrodoan.utils.UiText;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.util.ArrayList;
import java.util.List;

/** MH06: thêm người thuê, hoặc xem, sửa, xóa hồ sơ một người đã có. */
public class NguoiThueDetailActivity extends BaseActivity {

    private static final String EXTRA_ID = "idNguoiThue";
    private static final String KEY_ID_PHONG = "idPhongDangChon";
    private static final String KEY_NGAY_VAO = "ngayVao";
    private static final String KEY_NGAY_ROI = "ngayRoi";
    private static final String KEY_DA_DIEN = "daDienForm";

    private NhaTroManager manager;
    private FormErrors loi;
    private MaterialToolbar toolbar;
    private View thanhCho;
    private EditText edtHoTen;
    private EditText edtSoDienThoai;
    private EditText edtSoGiayTo;
    private MaterialAutoCompleteTextView actPhong;
    private DateField oNgayVao;
    private DateField oNgayRoi;
    private View btnLuu;
    private View btnXoa;
    private ConfirmDeleteDialog hopXoa;

    /** 0 là đang thêm người mới. */
    private long idNguoiThue;
    /** Phòng đang chọn trong form, 0 là chưa chọn. */
    private long idPhong;
    /** true khi form đã có dữ liệu, để màn hình dựng lại không ghi đè chữ đang sửa. */
    private boolean daDienForm;
    private List<Phong> dsPhong = new ArrayList<>();
    /** Tên như đang lưu trong CSDL, dùng cho câu hỏi trước khi xóa. */
    private String tenDaLuu;

    /** Đang ghi thì bấm quay lại không có tác dụng. */
    private final OnBackPressedCallback chanQuayLai = new OnBackPressedCallback(false) {
        @Override
        public void handleOnBackPressed() {
        }
    };

    public static Intent newIntentThem(Context context) {
        return new Intent(context, NguoiThueDetailActivity.class);
    }

    public static Intent newIntentXem(Context context, long idNguoiThue) {
        return newIntentThem(context).putExtra(EXTRA_ID, idNguoiThue);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!checkSession(TaiKhoan.VAI_TRO_CHU_TRO)) {
            return;
        }
        setContentView(R.layout.activity_nguoi_thue_detail);
        manager = new NhaTroManager(this);
        idNguoiThue = getIntent().getLongExtra(EXTRA_ID, 0);
        bindViews();
        if (savedInstanceState != null) {
            idPhong = savedInstanceState.getLong(KEY_ID_PHONG);
            oNgayVao.setNgay(savedInstanceState.getString(KEY_NGAY_VAO));
            oNgayRoi.setNgay(savedInstanceState.getString(KEY_NGAY_ROI));
            daDienForm = savedInstanceState.getBoolean(KEY_DA_DIEN);
        }
        setButtonsEnabled(false);
        loadData();
    }

    private void bindViews() {
        toolbar = findViewById(R.id.toolbar);
        thanhCho = findViewById(R.id.thanhCho);
        edtHoTen = findViewById(R.id.edtHoTen);
        edtSoDienThoai = findViewById(R.id.edtSoDienThoai);
        edtSoGiayTo = findViewById(R.id.edtSoGiayTo);
        actPhong = findViewById(R.id.actPhong);
        oNgayVao = new DateField(findViewById(R.id.tilNgayVao), false);
        oNgayRoi = new DateField(findViewById(R.id.tilNgayRoi), true);
        btnLuu = findViewById(R.id.btnLuu);
        btnXoa = findViewById(R.id.btnXoa);

        loi = new FormErrors(findViewById(R.id.tvLoi));
        loi.addField(NhaTroManager.TRUONG_HO_TEN, findViewById(R.id.tilHoTen));
        loi.addField(NhaTroManager.TRUONG_SO_DIEN_THOAI, findViewById(R.id.tilSoDienThoai));
        loi.addField(NhaTroManager.TRUONG_SO_GIAY_TO, findViewById(R.id.tilSoGiayTo));
        loi.addField(NhaTroManager.TRUONG_PHONG, findViewById(R.id.tilPhong));
        loi.addField(NhaTroManager.TRUONG_NGAY_VAO, findViewById(R.id.tilNgayVao));
        loi.addField(NhaTroManager.TRUONG_NGAY_ROI, findViewById(R.id.tilNgayRoi));

        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        getOnBackPressedDispatcher().addCallback(this, chanQuayLai);
        actPhong.setOnItemClickListener((ds, dong, viTri, id) -> idPhong = dsPhong.get(viTri).getId());
        btnLuu.setOnClickListener(v -> onSaveClick());
        btnXoa.setOnClickListener(v -> confirmDelete());
    }

    // ----- Đọc dữ liệu -----

    /** Đọc danh sách phòng trước, sau đó mới tới người thuê, vì ô chọn phòng cần có danh sách. */
    private void loadData() {
        BackgroundTask.load(this, () -> manager.searchPhong("", null),
                this::onPhongLoaded, this::onLoadError);
    }

    private void onPhongLoaded(List<Phong> ds) {
        dsPhong = ds;
        List<String> dsChu = new ArrayList<>();
        for (Phong p : ds) {
            dsChu.add(getPhongText(p));
        }
        actPhong.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, dsChu));
        if (idNguoiThue == 0) {
            onFormReady();
            return;
        }
        BackgroundTask.load(this, () -> manager.getNguoiThue(idNguoiThue),
                this::onNguoiThueLoaded, this::onLoadError);
    }

    private void onNguoiThueLoaded(NguoiThue n) {
        if (!daDienForm) {
            edtHoTen.setText(n.getHoTen());
            edtSoDienThoai.setText(n.getSoDienThoai());
            edtSoGiayTo.setText(n.getSoGiayTo());
            idPhong = n.getIdPhong();
            oNgayVao.setNgay(n.getNgayVao());
            oNgayRoi.setNgay(n.getNgayRoi());
            daDienForm = true;
        }
        tenDaLuu = n.getHoTen();
        toolbar.setTitle(tenDaLuu);
        btnXoa.setVisibility(View.VISIBLE);
        onFormReady();
    }

    private void onFormReady() {
        thanhCho.setVisibility(View.INVISIBLE);
        for (Phong p : dsPhong) {
            if (p.getId() == idPhong) {
                // false: chỉ đặt chữ, không lọc danh sách thả xuống theo chữ này.
                actPhong.setText(getPhongText(p), false);
            }
        }
        setButtonsEnabled(true);
        if (dsPhong.isEmpty()) {
            loi.showMessage(getString(R.string.loi_chua_co_phong));
        }
    }

    private String getPhongText(Phong p) {
        return getString(R.string.phong_thuoc_day, p.getMaPhong(), p.getTenDay());
    }

    private void onLoadError(RuntimeException e) {
        closeWithMessage(getString(UiText.getLoi(e)));
    }

    // ----- Ghi dữ liệu -----

    private void onSaveClick() {
        loi.clear();
        setSaving(true);
        NguoiThue n = new NguoiThue();
        n.setId(idNguoiThue);
        n.setHoTen(getText(edtHoTen));
        n.setSoDienThoai(getText(edtSoDienThoai));
        n.setSoGiayTo(getText(edtSoGiayTo));
        n.setIdPhong(idPhong);
        n.setNgayVao(oNgayVao.getNgay());
        n.setNgayRoi(oNgayRoi.getNgay());
        int thongBao = idNguoiThue == 0 ? R.string.da_them_nguoi_thue : R.string.da_sua_nguoi_thue;
        BackgroundTask.run(this, () -> manager.saveNguoiThue(n),
                () -> closeWithMessage(getString(thongBao, n.getHoTen())), this::onSaveError);
    }

    private void confirmDelete() {
        if (hopXoa != null && hopXoa.isShowing()) {
            return;
        }
        hopXoa = new ConfirmDeleteDialog(this, () -> manager.deleteNguoiThue(idNguoiThue),
                () -> closeWithMessage(getString(R.string.da_xoa_nguoi_thue, tenDaLuu)));
        hopXoa.show(getString(R.string.xoa_nguoi_thue_hoi, tenDaLuu),
                R.string.xoa_nguoi_thue_giai_thich);
    }

    private void onSaveError(RuntimeException e) {
        setSaving(false);
        loi.show(e);
    }

    private void setSaving(boolean dangGhi) {
        thanhCho.setVisibility(dangGhi ? View.VISIBLE : View.INVISIBLE);
        setButtonsEnabled(!dangGhi);
        chanQuayLai.setEnabled(dangGhi);
    }

    private void setButtonsEnabled(boolean choPhep) {
        btnLuu.setEnabled(choPhep);
        btnXoa.setEnabled(choPhep);
    }

    /** Dùng Toast vì màn hình này đóng ngay, Snackbar sẽ mất theo. */
    private void closeWithMessage(String thongBao) {
        Toast.makeText(getApplicationContext(), thongBao, Toast.LENGTH_LONG).show();
        finish();
    }

    /** Ô chữ thường thì Android tự lưu. Phòng và hai ngày không phải chữ gõ tay nên phải tự lưu. */
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(KEY_ID_PHONG, idPhong);
        outState.putString(KEY_NGAY_VAO, oNgayVao.getNgay());
        outState.putString(KEY_NGAY_ROI, oNgayRoi.getNgay());
        outState.putBoolean(KEY_DA_DIEN, daDienForm);
    }

    /** Xoay máy không dựng lại màn hình (configChanges), chỉ lịch đang mở là phải mở lại cho vừa. */
    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (oNgayVao != null) {
            oNgayVao.reopenCalendar();
            oNgayRoi.reopenCalendar();
        }
    }

    @Override
    protected void onDestroy() {
        if (hopXoa != null) {
            hopXoa.dismiss();
        }
        if (oNgayVao != null) {
            oNgayVao.closeCalendar();
            oNgayRoi.closeCalendar();
        }
        super.onDestroy();
    }
}
