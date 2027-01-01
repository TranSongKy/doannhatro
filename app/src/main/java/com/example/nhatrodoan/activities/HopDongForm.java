package com.example.nhatrodoan.activities;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.HopDong;
import com.example.nhatrodoan.models.NguoiThue;
import com.example.nhatrodoan.models.Phong;
import com.example.nhatrodoan.utils.BackgroundTask;
import com.example.nhatrodoan.utils.DateField;
import com.example.nhatrodoan.utils.DateUtils;
import com.example.nhatrodoan.utils.FormErrors;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.HoaDonCalculator;
import com.example.nhatrodoan.utils.HoaDonManager;
import com.example.nhatrodoan.utils.HoaDonText;
import com.example.nhatrodoan.utils.HopDongManager;
import com.example.nhatrodoan.utils.TextChangeWatcher;
import com.example.nhatrodoan.utils.UiText;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Các ô của form lập hợp đồng ở MH08. Tách khỏi Activity để Activity chỉ lo đọc, ghi, đóng mở màn hình. */
class HopDongForm {

    private static final String KEY_PHONG = "idPhong";
    private static final String KEY_NGUOI = "idNguoiDaiDien";
    private static final String KEY_BAT_DAU = "ngayBatDau";
    private static final String KEY_KET_THUC = "ngayKetThuc";
    private static final String KEY_CACH_THU = "cachThu";

    /** Đúng thứ tự hiện trong ô chọn cách thu. */
    private static final String[] CAC_CACH_THU = {HopDong.CACH_THU_TRA_TRUOC, HopDong.CACH_THU_TRA_SAU};

    private final Activity activity;
    private final HopDongManager manager;
    private final Consumer<RuntimeException> khiLoi;
    private final TextInputLayout tilNguoiDaiDien;
    private final MaterialAutoCompleteTextView actPhong;
    private final MaterialAutoCompleteTextView actNguoiDaiDien;
    private final MaterialAutoCompleteTextView actCachThu;
    private final DateField oNgayBatDau;
    private final DateField oNgayKetThuc;
    private final EditText edtGiaThue;
    private final TextInputLayout tilTienPhongDau;
    private final EditText edtTienPhongDau;
    private final EditText edtTienCoc;
    private final EditText edtSoXe;
    private final EditText edtChiSoDien;
    private final EditText edtChiSoNuoc;

    private List<Phong> dsPhong = new ArrayList<>();
    private List<NguoiThue> dsNguoi = new ArrayList<>();
    /** Ba thứ đang chọn trong ô thả xuống. 0 hoặc null là chưa chọn. */
    private long idPhong;
    private long idNguoiDaiDien;
    private String cachThu;

    /** @param khiLoi việc cần làm khi không đọc được danh sách người trong phòng */
    HopDongForm(Activity activity, View khoi, HopDongManager manager, FormErrors loi,
                Consumer<RuntimeException> khiLoi) {
        this.activity = activity;
        this.manager = manager;
        this.khiLoi = khiLoi;
        tilNguoiDaiDien = khoi.findViewById(R.id.tilNguoiDaiDien);
        actPhong = khoi.findViewById(R.id.actPhong);
        actNguoiDaiDien = khoi.findViewById(R.id.actNguoiDaiDien);
        actCachThu = khoi.findViewById(R.id.actCachThu);
        oNgayBatDau = new DateField(khoi.findViewById(R.id.tilNgayBatDau), false);
        oNgayKetThuc = new DateField(khoi.findViewById(R.id.tilNgayKetThuc), false);
        edtGiaThue = khoi.findViewById(R.id.edtGiaThue);
        tilTienPhongDau = khoi.findViewById(R.id.tilTienPhongDau);
        edtTienPhongDau = khoi.findViewById(R.id.edtTienPhongDau);
        edtTienCoc = khoi.findViewById(R.id.edtTienCoc);
        edtSoXe = khoi.findViewById(R.id.edtSoXe);
        edtChiSoDien = khoi.findViewById(R.id.edtChiSoDien);
        edtChiSoNuoc = khoi.findViewById(R.id.edtChiSoNuoc);

        loi.addField(HopDongManager.TRUONG_PHONG, khoi.findViewById(R.id.tilPhong));
        loi.addField(HopDongManager.TRUONG_NGUOI_DAI_DIEN, tilNguoiDaiDien);
        loi.addField(HopDongManager.TRUONG_NGAY_BAT_DAU, khoi.findViewById(R.id.tilNgayBatDau));
        loi.addField(HopDongManager.TRUONG_NGAY_KET_THUC, khoi.findViewById(R.id.tilNgayKetThuc));
        loi.addField(HopDongManager.TRUONG_GIA_THUE, khoi.findViewById(R.id.tilGiaThue));
        loi.addField(HopDongManager.TRUONG_CACH_THU, khoi.findViewById(R.id.tilCachThu));
        loi.addField(HoaDonManager.TRUONG_TIEN_PHONG, tilTienPhongDau);
        loi.addField(HopDongManager.TRUONG_TIEN_COC, khoi.findViewById(R.id.tilTienCoc));
        loi.addField(HopDongManager.TRUONG_SO_XE, khoi.findViewById(R.id.tilSoXe));
        loi.addField(HopDongManager.TRUONG_CHI_SO_DIEN, khoi.findViewById(R.id.tilChiSoDien));
        loi.addField(HopDongManager.TRUONG_CHI_SO_NUOC, khoi.findViewById(R.id.tilChiSoNuoc));

        actPhong.setOnItemClickListener((ds, dong, viTri, id) -> onPhongChosen(dsPhong.get(viTri)));
        actNguoiDaiDien.setOnItemClickListener(
                (ds, dong, viTri, id) -> idNguoiDaiDien = dsNguoi.get(viTri).getId());
        actCachThu.setOnItemClickListener((ds, dong, viTri, id) -> {
            cachThu = CAC_CACH_THU[viTri];
            showTienPhongDau();
        });
        showTienDaGo(khoi.findViewById(R.id.tilGiaThue), R.string.gia_niem_yet_goi_y);
        showTienDaGo(khoi.findViewById(R.id.tilTienCoc), R.string.tien_coc_goi_y);
        oNgayBatDau.setOnChange(this::showTienPhongDau);
        edtGiaThue.addTextChangedListener(new TextChangeWatcher(this::showTienPhongDau));
        edtTienPhongDau.addTextChangedListener(new TextChangeWatcher(this::showTienPhongDau));

        List<String> dsCachThu = new ArrayList<>();
        for (String c : CAC_CACH_THU) {
            dsCachThu.add(activity.getString(UiText.getCachThu(c)));
        }
        setDropdown(activity, actCachThu, dsCachThu);
    }

    /** Hiện lại số vừa gõ dạng 1.800.000đ dưới ô tiền, để dễ thấy gõ thừa hay thiếu số 0. */
    static void showTienDaGo(TextInputLayout o, int idGoiY) {
        EditText edt = o.getEditText();
        edt.addTextChangedListener(new TextChangeWatcher(() -> {
            long tien = FormatUtils.parseMoney(edt.getText().toString());
            o.setHelperText(tien > 0 ? FormatUtils.formatMoney(tien) : o.getContext().getString(idGoiY));
        }));
    }

    static void setDropdown(Activity activity, MaterialAutoCompleteTextView o, List<String> dsChu) {
        o.setAdapter(new ArrayAdapter<>(activity, android.R.layout.simple_list_item_1, dsChu));
    }

    // ----- Phòng và người đại diện -----

    void setDsPhong(List<Phong> ds) {
        dsPhong = ds;
        List<String> dsChu = new ArrayList<>();
        for (Phong p : ds) {
            String chu = activity.getString(R.string.phong_thuoc_day, p.getMaPhong(), p.getTenDay());
            dsChu.add(chu);
            if (p.getId() == idPhong) {
                // false: chỉ đặt chữ, không lọc danh sách thả xuống theo chữ này.
                actPhong.setText(chu, false);
            }
        }
        setDropdown(activity, actPhong, dsChu);
        if (idPhong != 0) {
            loadNguoiDangO();
        }
    }

    /** Đổi phòng thì giá lấy lại theo phòng mới (FR16.2) và phải chọn lại người đại diện (KT7). */
    private void onPhongChosen(Phong p) {
        if (p.getId() == idPhong) {
            return;
        }
        idPhong = p.getId();
        idNguoiDaiDien = 0;
        edtGiaThue.setText(String.valueOf(p.getGiaNiemYet()));
        loadNguoiDangO();
    }

    private void loadNguoiDangO() {
        long idPhongDangDoc = idPhong;
        BackgroundTask.load(activity, () -> manager.getNguoiDangO(idPhongDangDoc), ds -> {
            // Trong lúc đọc mà đã đổi sang phòng khác thì bỏ kết quả cũ.
            if (idPhongDangDoc == idPhong) {
                showNguoiDangO(ds);
            }
        }, khiLoi);
    }

    private void showNguoiDangO(List<NguoiThue> ds) {
        dsNguoi = ds;
        if (ds.size() == 1) {
            idNguoiDaiDien = ds.get(0).getId();
        }
        showNguoi(activity, actNguoiDaiDien, ds, idNguoiDaiDien);
        tilNguoiDaiDien.setHelperText(activity.getString(
                ds.isEmpty() ? R.string.phong_chua_co_nguoi : R.string.nguoi_dai_dien_goi_y));
    }

    /** Đổ danh sách người vào ô chọn, ô hiện tên người có mã idDangChon. */
    static void showNguoi(Activity activity, MaterialAutoCompleteTextView o,
                          List<NguoiThue> ds, long idDangChon) {
        List<String> dsTen = new ArrayList<>();
        String tenDangChon = "";
        for (NguoiThue n : ds) {
            dsTen.add(n.getHoTen());
            if (n.getId() == idDangChon) {
                tenDangChon = n.getHoTen();
            }
        }
        setDropdown(activity, o, dsTen);
        o.setText(tenDangChon, false);
    }

    // ----- Tiền phòng tháng đầu (FR47.1, FR49) -----

    /** Chỉ cần ô này khi trả trước và vào ở giữa tháng: lúc đó app lập luôn hóa đơn nhận phòng tính theo ngày. */
    private void showTienPhongDau() {
        HopDong h = getHopDong();
        boolean canO = isTraTruoc() && h.getNgayBatDau() != null && h.getGiaMoi() > 0
                && HoaDonCalculator.isTinhTheoNgay(h, DateUtils.getMonth(h.getNgayBatDau()));
        tilTienPhongDau.setVisibility(canO ? View.VISIBLE : View.GONE);
        if (canO) {
            tilTienPhongDau.setHelperText(HoaDonText.getGoiYTienPhong(activity, h,
                    DateUtils.getMonth(h.getNgayBatDau()),
                    FormatUtils.parseNumber(edtTienPhongDau.getText().toString())));
        }
    }

    /** null là giữ số app tính. Ô đang ẩn thì bỏ số gõ từ trước. */
    Long getTienPhongDaSua() {
        long daGo = FormatUtils.parseNumber(edtTienPhongDau.getText().toString());
        return tilTienPhongDau.getVisibility() == View.VISIBLE && daGo >= 0 ? daGo : null;
    }

    boolean isTraTruoc() {
        return HopDong.CACH_THU_TRA_TRUOC.equals(cachThu);
    }

    // ----- Lấy dữ liệu đã nhập -----

    HopDong getHopDong() {
        HopDong h = new HopDong();
        h.setIdPhong(idPhong);
        h.setIdNguoiDaiDien(idNguoiDaiDien);
        h.setNgayBatDau(oNgayBatDau.getNgay());
        h.setNgayKetThuc(oNgayKetThuc.getNgay());
        h.setGiaMoi(FormatUtils.parseMoney(edtGiaThue.getText().toString()));
        h.setCachThu(cachThu);
        h.setTienCoc(FormatUtils.parseNumber(edtTienCoc.getText().toString()));
        h.setSoXe(readInt(edtSoXe));
        h.setChiSoDienBanDau(readInt(edtChiSoDien));
        h.setChiSoNuocBanDau(readInt(edtChiSoNuoc));
        return h;
    }

    /** Mã phòng đang chọn, để ghi vào câu báo đã lưu. */
    String getMaPhong() {
        for (Phong p : dsPhong) {
            if (p.getId() == idPhong) {
                return p.getMaPhong();
            }
        }
        return "";
    }

    /** -1 khi để trống. Ô có maxLength nên số luôn vừa kiểu int. */
    static int readInt(EditText edt) {
        return (int) FormatUtils.parseNumber(edt.getText().toString());
    }

    // ----- Xoay máy và dựng lại màn hình -----

    /** Ô gõ tay thì Android tự lưu, ở đây chỉ lưu thứ chọn từ danh sách và lịch. */
    void saveState(Bundle out) {
        out.putLong(KEY_PHONG, idPhong);
        out.putLong(KEY_NGUOI, idNguoiDaiDien);
        out.putString(KEY_BAT_DAU, oNgayBatDau.getNgay());
        out.putString(KEY_KET_THUC, oNgayKetThuc.getNgay());
        out.putString(KEY_CACH_THU, cachThu);
    }

    /** Gọi trước setDsPhong, để đọc xong danh sách thì ô phòng hiện lại đúng phòng đã chọn. */
    void restoreState(Bundle state) {
        idPhong = state.getLong(KEY_PHONG);
        idNguoiDaiDien = state.getLong(KEY_NGUOI);
        oNgayBatDau.setNgay(state.getString(KEY_BAT_DAU));
        oNgayKetThuc.setNgay(state.getString(KEY_KET_THUC));
        cachThu = state.getString(KEY_CACH_THU);
        if (cachThu != null) {
            actCachThu.setText(activity.getString(UiText.getCachThu(cachThu)), false);
        }
        showTienPhongDau();
    }

    void reopenCalendar() {
        oNgayBatDau.reopenCalendar();
        oNgayKetThuc.reopenCalendar();
    }

    void closeCalendar() {
        oNgayBatDau.closeCalendar();
        oNgayKetThuc.closeCalendar();
    }
}
