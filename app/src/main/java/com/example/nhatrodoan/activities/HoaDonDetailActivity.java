package com.example.nhatrodoan.activities;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.adapters.ChiTietHoaDonAdapter;
import com.example.nhatrodoan.adapters.DayTroAdapter;
import com.example.nhatrodoan.adapters.HoaDonAdapter;
import com.example.nhatrodoan.models.ChiTietHoaDon;
import com.example.nhatrodoan.models.HoaDon;
import com.example.nhatrodoan.models.HopDong;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.FormErrors;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.HoaDonCalculator;
import com.example.nhatrodoan.utils.HoaDonImage;
import com.example.nhatrodoan.utils.HoaDonManager;
import com.example.nhatrodoan.utils.HoaDonText;
import com.example.nhatrodoan.utils.TextChangeWatcher;
import com.example.nhatrodoan.utils.UiText;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputLayout;

import java.util.function.Consumer;

/** MH11: xem trước rồi lưu hóa đơn của một kỳ (FR40.7), hoặc xem, chia sẻ, xóa hóa đơn đã lưu. */
public class HoaDonDetailActivity extends BaseActivity {

    private static final String KEY_ID = "idHoaDon";
    private static final String EXTRA_HOP_DONG = "idHopDong";
    private static final String EXTRA_KY = "ky";

    private HoaDonManager manager;
    private ChiTietHoaDonAdapter adapter;
    private FormErrors loi;
    private MaterialToolbar toolbar;
    private View thanhCho;
    private TextInputLayout tilTienPhong;
    private EditText edtTienPhong;
    private View btnLuu;
    private View btnChiaSeAnh;
    private ConfirmDeleteDialog hopXoa;

    /** 0 là đang xem trước, chưa lưu. */
    private long idHoaDon;
    /** Hóa đơn đang hiện, null khi chưa đọc xong. */
    private HoaDon hoaDon;
    private String tenNhaTro;

    /** Đang ghi thì bấm quay lại không có tác dụng. */
    private final OnBackPressedCallback chanQuayLai = new OnBackPressedCallback(false) {
        @Override
        public void handleOnBackPressed() {
        }
    };

    static Intent newIntentLap(Context context, long idHopDong, String ky) {
        return new Intent(context, HoaDonDetailActivity.class)
                .putExtra(EXTRA_HOP_DONG, idHopDong).putExtra(EXTRA_KY, ky);
    }

    static Intent newIntentXem(Context context, long idHoaDon) {
        return new Intent(context, HoaDonDetailActivity.class).putExtra(KEY_ID, idHoaDon);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!checkSession(TaiKhoan.VAI_TRO_CHU_TRO)) {
            return;
        }
        setContentView(R.layout.activity_hoa_don_detail);
        manager = new HoaDonManager(this);
        toolbar = findViewById(R.id.toolbar);
        thanhCho = findViewById(R.id.thanhCho);
        tilTienPhong = findViewById(R.id.tilTienPhong);
        edtTienPhong = findViewById(R.id.edtTienPhong);
        btnLuu = findViewById(R.id.btnLuu);
        btnChiaSeAnh = findViewById(R.id.btnChiaSeAnh);
        adapter = new ChiTietHoaDonAdapter();
        this.<RecyclerView>findViewById(R.id.rvKhoan).setAdapter(adapter);
        loi = new FormErrors(findViewById(R.id.tvLoi));
        loi.addField(HoaDonManager.TRUONG_TIEN_PHONG, tilTienPhong);

        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        getOnBackPressedDispatcher().addCallback(this, chanQuayLai);
        edtTienPhong.addTextChangedListener(new TextChangeWatcher(this::showTienPhongDaSua));
        btnLuu.setOnClickListener(v -> onSaveClick());
        btnChiaSeAnh.setOnClickListener(v -> shareAnh());
        findViewById(R.id.btnChiaSeChu).setOnClickListener(v -> shareChu());
        findViewById(R.id.btnXoa).setOnClickListener(v -> confirmDelete());

        // Lưu xong rồi màn mới bị dựng lại thì phải mở hóa đơn đã lưu, không mở lại bản xem trước.
        idHoaDon = savedInstanceState != null
                ? savedInstanceState.getLong(KEY_ID) : getIntent().getLongExtra(KEY_ID, 0);
        setHuongKhoiTong(getResources().getConfiguration());
        loadHoaDon(this::showHoaDon);
    }

    private void loadHoaDon(Consumer<HoaDon> khiXong) {
        thanhCho.setVisibility(View.VISIBLE);
        // Hai việc chạy lần lượt trên cùng một luồng, nên lúc hiện hóa đơn thì đã có tên nhà trọ.
        BackgroundTask.load(this, manager::getTenNhaTro, ten -> tenNhaTro = ten, this::onLoadError);
        long idHopDong = getIntent().getLongExtra(EXTRA_HOP_DONG, 0);
        String ky = getIntent().getStringExtra(EXTRA_KY);
        BackgroundTask.load(this,
                () -> idHoaDon == 0 ? manager.previewTheoKy(idHopDong, ky) : manager.getById(idHoaDon),
                khiXong, this::onLoadError);
    }

    // ----- Thẻ hóa đơn -----

    private void showHoaDon(HoaDon hd) {
        hoaDon = hd;
        HopDong h = hd.getHopDong();
        thanhCho.setVisibility(View.INVISIBLE);
        toolbar.setTitle(hd.isDaLap() ? R.string.hoa_don : R.string.xem_truoc_hoa_don);
        setInfo(R.id.tvPhong, getString(R.string.phong_ma, h.getMaPhong()));
        setInfo(R.id.tvKy, HoaDonText.getTieuDe(this, hd));
        setInfo(R.id.tvTenNhaTro, tenNhaTro);
        setVisible(R.id.tvTenNhaTro, tenNhaTro != null);
        setInfo(R.id.tvNguoiDaiDien, h.getTenNguoiDaiDien());
        setInfo(R.id.tvNgayLap, FormatUtils.formatDate(hd.getNgayLap()));
        setInfo(R.id.tvHanDong, FormatUtils.formatDate(HoaDonCalculator.getHanDong(h, hd)));

        setVisible(R.id.tvTrangThai, hd.isDaLap());
        setVisible(R.id.khoiXemTruoc, !hd.isDaLap());
        setVisible(R.id.khoiDaLuu, hd.isDaLap());
        if (hd.isDaLap()) {
            HoaDonAdapter.showTrangThai(findViewById(R.id.tvTrangThai), hd);
            // Hóa đơn nhận phòng chỉ bị xóa cùng hợp đồng (FR94.2).
            setVisible(R.id.btnXoa, !HoaDon.LOAI_NHAN_PHONG.equals(hd.getLoaiHoaDon()));
            showKhoan();
        } else {
            tilTienPhong.setVisibility(isSuaDuocTienPhong() ? View.VISIBLE : View.GONE);
            showTienPhongDaSua();
        }
        setVisible(R.id.khoiHoaDon, true);
    }

    private void showKhoan() {
        adapter.setData(hoaDon);
        setInfo(R.id.tvTongTien, FormatUtils.formatMoney(HoaDonCalculator.calcTongTien(hoaDon)));
    }

    /** Cùng mức với lưới phòng: chỗ nào hai cột phòng không vừa thì chữ "Tổng cộng" và số tiền cũng không vừa một dòng. */
    private void setHuongKhoiTong(Configuration may) {
        boolean hep = DayTroAdapter.getSoCot(may.screenWidthDp, may.fontScale) == 1;
        this.<LinearLayout>findViewById(R.id.khoiTong).setOrientation(
                hep ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
    }

    private void setInfo(int id, String chu) {
        this.<TextView>findViewById(id).setText(chu);
    }

    private void setVisible(int id, boolean hien) {
        findViewById(id).setVisibility(hien ? View.VISIBLE : View.GONE);
    }

    // ----- Xem trước: sửa tiền phòng, lưu (FR40.7, FR47.1) -----

    private String getThangTienPhong() {
        return HoaDonCalculator.getThangTienPhong(hoaDon.getHopDong(), hoaDon);
    }

    private boolean isSuaDuocTienPhong() {
        return HoaDonCalculator.isTinhTheoNgay(hoaDon.getHopDong(), getThangTienPhong());
    }

    /** Gõ tới đâu thẻ hóa đơn tính lại tới đó. Xóa trắng ô thì về số app tính. */
    private void showTienPhongDaSua() {
        if (hoaDon == null || hoaDon.isDaLap()) {
            return;
        }
        if (isSuaDuocTienPhong()) {
            long daGo = FormatUtils.parseNumber(getText(edtTienPhong));
            hoaDon.getChiTiet(ChiTietHoaDon.LOAI_TIEN_PHONG).setThanhTien(daGo >= 0
                    ? daGo : HoaDonCalculator.calcTienPhong(hoaDon.getHopDong(), getThangTienPhong()));
            tilTienPhong.setHelperText(
                    HoaDonText.getGoiYTienPhong(this, hoaDon.getHopDong(), getThangTienPhong(), daGo));
        }
        showKhoan();
    }

    private void onSaveClick() {
        loi.clear();
        setSaving(true);
        long daGo = isSuaDuocTienPhong() ? FormatUtils.parseNumber(getText(edtTienPhong)) : -1;
        Long tienPhongDaSua = daGo >= 0 ? daGo : null;
        BackgroundTask.load(this,
                () -> manager.insertTheoKy(hoaDon.getIdHopDong(), hoaDon.getKy(), tienPhongDaSua),
                this::onSaved, e -> {
                    setSaving(false);
                    loi.show(e);
                });
    }

    private void onSaved(long id) {
        idHoaDon = id;
        setSaving(false);
        // Chờ nút chia sẻ hiện ra rồi mới báo, để câu báo nằm trên nút chứ không che nút.
        loadHoaDon(hd -> {
            showHoaDon(hd);
            scrollToChiaSe();
            showSnackbar(btnChiaSeAnh, HoaDonText.getCau(this, R.string.da_luu_hoa_don, hd));
        });
    }

    /** Lưu xong thường là gửi luôn, nên cuộn cho thấy đủ hai nút chia sẻ. post: chờ xếp lại màn đã. */
    private void scrollToChiaSe() {
        View nutDuoi = findViewById(R.id.btnChiaSeChu);
        nutDuoi.post(() -> nutDuoi.requestRectangleOnScreen(
                new Rect(0, 0, nutDuoi.getWidth(), nutDuoi.getHeight()), true));
    }

    private void setSaving(boolean dangGhi) {
        thanhCho.setVisibility(dangGhi ? View.VISIBLE : View.INVISIBLE);
        btnLuu.setEnabled(!dangGhi);
        chanQuayLai.setEnabled(dangGhi);
    }

    // ----- Chia sẻ (FR57) -----

    private void shareChu() {
        openChiaSe(new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, HoaDonText.buildShareText(this, hoaDon, tenNhaTro)));
    }

    private void shareAnh() {
        View nhan = findViewById(R.id.tvTrangThai);
        // Nhãn nợ thay đổi theo ngày, còn ảnh đã gửi thì không, nên ảnh không có nhãn.
        nhan.setVisibility(View.INVISIBLE);
        Bitmap anh = HoaDonImage.draw(
                findViewById(R.id.noiDungHoaDon), ContextCompat.getColor(this, R.color.the_nen));
        nhan.setVisibility(View.VISIBLE);
        btnChiaSeAnh.setEnabled(false);
        BackgroundTask.load(this, () -> HoaDonImage.save(getApplicationContext(), anh), uri -> {
            btnChiaSeAnh.setEnabled(true);
            openChiaSe(createIntentAnh(uri));
        }, e -> {
            btnChiaSeAnh.setEnabled(true);
            showSnackbar(btnChiaSeAnh, UiText.getCauLoi(this, e));
        });
    }

    /** Cờ này cho app nhận đọc đúng một ảnh này, không cần xin quyền đọc bộ nhớ. */
    private static Intent createIntentAnh(Uri uri) {
        return new Intent(Intent.ACTION_SEND)
                .setType("image/png")
                .putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
    }

    /** Mở bảng chọn app của Android, chủ trọ tự chọn Zalo hay app khác. */
    private void openChiaSe(Intent intent) {
        startActivity(Intent.createChooser(intent, getString(R.string.chia_se_hoa_don)));
    }

    // ----- Xóa (FR94) -----

    private void confirmDelete() {
        if (hopXoa != null && hopXoa.isShowing()) {
            return;
        }
        hopXoa = new ConfirmDeleteDialog(this, () -> manager.delete(idHoaDon),
                () -> closeWithMessage(HoaDonText.getCau(this, R.string.da_xoa_hoa_don, hoaDon)));
        hopXoa.show(HoaDonText.getCau(this, R.string.xoa_hoa_don_hoi, hoaDon),
                R.string.xoa_hoa_don_giai_thich);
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

    /** Xoay máy không dựng lại màn hình (configChanges) nên phải tự xếp lại khối tổng. */
    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        setHuongKhoiTong(newConfig);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(KEY_ID, idHoaDon);
    }

    @Override
    protected void onDestroy() {
        if (hopXoa != null) {
            hopXoa.dismiss();
        }
        super.onDestroy();
    }
}
