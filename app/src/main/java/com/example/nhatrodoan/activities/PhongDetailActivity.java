package com.example.nhatrodoan.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.adapters.HopDongAdapter;
import com.example.nhatrodoan.adapters.PhongAdapter;
import com.example.nhatrodoan.models.DayTro;
import com.example.nhatrodoan.models.HopDong;
import com.example.nhatrodoan.models.Phong;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.FormErrors;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.HopDongManager;
import com.example.nhatrodoan.utils.NhaTroManager;
import com.example.nhatrodoan.utils.TextChangeWatcher;
import com.example.nhatrodoan.utils.UiText;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

/** MH04: thêm phòng, hoặc xem, sửa, xóa, bật tắt bảo trì một phòng đã có và xem lịch sử hợp đồng của nó. */
public class PhongDetailActivity extends BaseActivity {

    private static final String EXTRA_ID_PHONG = "idPhong";
    private static final String EXTRA_ID_DAY = "idDayTro";
    private static final String KEY_ID_DAY = "idDayDangChon";
    private static final String KEY_DA_DIEN = "daDienForm";

    private NhaTroManager manager;
    private HopDongManager hopDongManager;
    private HopDongAdapter hopDongAdapter;
    private FormErrors loi;
    private MaterialToolbar toolbar;
    private View thanhCho;
    private TextView tvTrangThai;
    private MaterialAutoCompleteTextView actDay;
    private EditText edtMaPhong;
    private EditText edtGia;
    private View btnLuu;
    private MaterialButton btnBaoTri;
    private View btnXoa;
    private ConfirmDeleteDialog hopXoa;

    /** 0 là đang thêm phòng mới. */
    private long idPhong;
    /** Dãy đang chọn trong form, 0 là chưa chọn. */
    private long idDayTro;
    /** true khi form đã có dữ liệu của phòng, để màn hình dựng lại không ghi đè chữ đang sửa. */
    private boolean daDienForm;
    private List<DayTro> dsDay = new ArrayList<>();
    /** Phòng như đang lưu trong CSDL, null khi thêm mới hoặc chưa đọc xong. */
    private Phong phong;

    /** Đang ghi thì bấm quay lại không có tác dụng. */
    private final OnBackPressedCallback chanQuayLai = new OnBackPressedCallback(false) {
        @Override
        public void handleOnBackPressed() {
        }
    };

    public static Intent newIntentXem(Context context, long idPhong) {
        return new Intent(context, PhongDetailActivity.class).putExtra(EXTRA_ID_PHONG, idPhong);
    }

    public static Intent newIntentThem(Context context, long idDayTro) {
        return new Intent(context, PhongDetailActivity.class).putExtra(EXTRA_ID_DAY, idDayTro);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!checkSession(TaiKhoan.VAI_TRO_CHU_TRO)) {
            return;
        }
        setContentView(R.layout.activity_phong_detail);
        manager = new NhaTroManager(this);
        hopDongManager = new HopDongManager(this);
        idPhong = getIntent().getLongExtra(EXTRA_ID_PHONG, 0);
        idDayTro = getIntent().getLongExtra(EXTRA_ID_DAY, 0);
        if (savedInstanceState != null) {
            idDayTro = savedInstanceState.getLong(KEY_ID_DAY);
            daDienForm = savedInstanceState.getBoolean(KEY_DA_DIEN);
        }
        bindViews();
        setButtonsEnabled(false);
    }

    /** Đọc ở onStart để gia hạn hay xóa hợp đồng xong quay lại thì trạng thái phòng và lịch sử luôn mới. */
    @Override
    protected void onStart() {
        super.onStart();
        if (!isFinishing()) {
            loadData();
        }
    }

    private void bindViews() {
        toolbar = findViewById(R.id.toolbar);
        thanhCho = findViewById(R.id.thanhCho);
        tvTrangThai = findViewById(R.id.tvTrangThai);
        actDay = findViewById(R.id.actDay);
        edtMaPhong = findViewById(R.id.edtMaPhong);
        edtGia = findViewById(R.id.edtGia);
        btnLuu = findViewById(R.id.btnLuu);
        btnBaoTri = findViewById(R.id.btnBaoTri);
        btnXoa = findViewById(R.id.btnXoa);

        hopDongAdapter = new HopDongAdapter(true,
                h -> startActivity(HopDongDetailActivity.newIntentXem(this, h.getId())));
        this.<RecyclerView>findViewById(R.id.rvHopDong).setAdapter(hopDongAdapter);

        loi = new FormErrors(findViewById(R.id.tvLoi));
        loi.addField(NhaTroManager.TRUONG_DAY, findViewById(R.id.tilDay));
        loi.addField(NhaTroManager.TRUONG_MA_PHONG, findViewById(R.id.tilMaPhong));
        loi.addField(NhaTroManager.TRUONG_GIA, findViewById(R.id.tilGia));

        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        getOnBackPressedDispatcher().addCallback(this, chanQuayLai);
        actDay.setOnItemClickListener((ds, dong, viTri, id) -> idDayTro = dsDay.get(viTri).getId());
        edtGia.addTextChangedListener(new TextChangeWatcher(this::showGiaDaGo));
        btnLuu.setOnClickListener(v -> onSaveClick());
        btnBaoTri.setOnClickListener(v -> onBaoTriClick());
        btnXoa.setOnClickListener(v -> confirmDelete());
    }

    // ----- Đọc dữ liệu -----

    /** Đọc danh sách dãy trước, sau đó mới tới phòng, vì ô chọn dãy cần có danh sách. */
    private void loadData() {
        BackgroundTask.load(this, manager::getAllDayTro, this::onDayLoaded, this::onLoadError);
    }

    private void onDayLoaded(List<DayTro> ds) {
        dsDay = ds;
        actDay.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, ds));
        if (idPhong == 0) {
            onFormReady();
            return;
        }
        BackgroundTask.load(this, () -> manager.getPhong(idPhong), this::onPhongLoaded, this::onLoadError);
    }

    private void onPhongLoaded(Phong p) {
        if (!daDienForm) {
            idDayTro = p.getIdDayTro();
            edtMaPhong.setText(p.getMaPhong());
            edtGia.setText(String.valueOf(p.getGiaNiemYet()));
            daDienForm = true;
        }
        showPhong(p);
        BackgroundTask.load(this, () -> hopDongManager.getByPhong(idPhong), this::showHopDong, this::onLoadError);
        onFormReady();
    }

    private void showHopDong(List<HopDong> ds) {
        hopDongAdapter.setData(ds);
        findViewById(R.id.tvChuaCoHopDong).setVisibility(ds.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void onFormReady() {
        thanhCho.setVisibility(View.INVISIBLE);
        for (DayTro d : dsDay) {
            if (d.getId() == idDayTro) {
                // false: chỉ đặt chữ, không lọc danh sách thả xuống theo chữ này.
                actDay.setText(d.getTenDay(), false);
            }
        }
        setButtonsEnabled(true);
    }

    private void onLoadError(RuntimeException e) {
        closeWithMessage(getString(UiText.getLoi(e)));
    }

    /** Phần chỉ có ở phòng đã lưu: tên trên thanh tiêu đề, trạng thái, nút bảo trì, nút xóa. */
    private void showPhong(Phong p) {
        phong = p;
        toolbar.setTitle(getString(R.string.phong_ma, p.getMaPhong()));
        tvTrangThai.setVisibility(View.VISIBLE);
        PhongAdapter.showTrangThai(tvTrangThai, p.getTrangThai());

        boolean dangThue = Phong.TRANG_THAI_DANG_THUE.equals(p.getTrangThai());
        findViewById(R.id.khoiPhongDaCo).setVisibility(View.VISIBLE);
        findViewById(R.id.tvKhongBaoTri).setVisibility(dangThue ? View.VISIBLE : View.GONE);
        btnBaoTri.setVisibility(dangThue ? View.GONE : View.VISIBLE);
        btnBaoTri.setText(p.isBaoTri() ? R.string.tat_bao_tri : R.string.bat_bao_tri);
    }

    /** Hiện lại số vừa gõ dạng 1.800.000đ, để dễ thấy gõ thừa hay thiếu số 0. */
    private void showGiaDaGo() {
        long gia = FormatUtils.parseMoney(getText(edtGia));
        boolean docDuoc = gia > 0 && gia <= NhaTroManager.GIA_TOI_DA;
        this.<TextInputLayout>findViewById(R.id.tilGia).setHelperText(docDuoc
                ? FormatUtils.formatMoney(gia) : getString(R.string.gia_niem_yet_goi_y));
    }

    // ----- Ghi dữ liệu -----

    private void onSaveClick() {
        loi.clear();
        setSaving(true);
        Phong p = new Phong();
        p.setId(idPhong);
        p.setIdDayTro(idDayTro);
        p.setMaPhong(getText(edtMaPhong));
        p.setGiaNiemYet(FormatUtils.parseMoney(getText(edtGia)));
        int thongBao = idPhong == 0 ? R.string.da_them_phong : R.string.da_sua_phong;
        BackgroundTask.run(this, () -> manager.savePhong(p),
                () -> closeWithMessage(getString(thongBao, p.getMaPhong())), this::onSaveError);
    }

    /** Chỉ đổi bảo trì. Chữ đang sửa dở trong form vẫn để nguyên, chưa lưu. */
    private void onBaoTriClick() {
        loi.clear();
        setSaving(true);
        boolean batLen = !phong.isBaoTri();
        BackgroundTask.load(this, () -> {
            manager.updateBaoTri(idPhong, batLen);
            return manager.getPhong(idPhong);
        }, p -> {
            setSaving(false);
            showPhong(p);
            // Neo câu báo lên trên nút vừa bấm, để ở đáy màn thì nó che mất nút xóa.
            Snackbar.make(btnBaoTri, batLen ? R.string.da_bat_bao_tri : R.string.da_tat_bao_tri,
                    Snackbar.LENGTH_LONG).setAnchorView(btnBaoTri).show();
        }, this::onSaveError);
    }

    private void confirmDelete() {
        if (hopXoa != null && hopXoa.isShowing()) {
            return;
        }
        hopXoa = new ConfirmDeleteDialog(this, () -> manager.deletePhong(idPhong),
                () -> closeWithMessage(getString(R.string.da_xoa_phong, phong.getMaPhong())));
        hopXoa.show(getString(R.string.xoa_phong_hoi, phong.getMaPhong()),
                R.string.xoa_phong_giai_thich);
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
        btnBaoTri.setEnabled(choPhep);
        btnXoa.setEnabled(choPhep);
    }

    /** Dùng Toast vì màn hình này đóng ngay, Snackbar sẽ mất theo. */
    private void closeWithMessage(String thongBao) {
        Toast.makeText(getApplicationContext(), thongBao, Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(KEY_ID_DAY, idDayTro);
        outState.putBoolean(KEY_DA_DIEN, daDienForm);
    }

    @Override
    protected void onDestroy() {
        if (hopXoa != null) {
            hopXoa.dismiss();
        }
        super.onDestroy();
    }
}
