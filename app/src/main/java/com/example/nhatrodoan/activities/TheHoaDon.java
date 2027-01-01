package com.example.nhatrodoan.activities;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.adapters.ChiTietHoaDonAdapter;
import com.example.nhatrodoan.adapters.DayTroAdapter;
import com.example.nhatrodoan.adapters.HoaDonAdapter;
import com.example.nhatrodoan.models.HoaDon;
import com.example.nhatrodoan.models.HopDong;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.HoaDonCalculator;
import com.example.nhatrodoan.utils.HoaDonText;

/** Đổ dữ liệu vào thẻ hóa đơn (view_the_hoa_don). Dùng cho cả thẻ trên màn hình lẫn thẻ vẽ thành ảnh chia sẻ. */
class TheHoaDon {

    private final View khoi;
    private final ChiTietHoaDonAdapter adapter = new ChiTietHoaDonAdapter();

    /** @param khoi layout có chứa view_the_hoa_don */
    TheHoaDon(View khoi) {
        this.khoi = khoi;
        khoi.<RecyclerView>findViewById(R.id.rvKhoan).setAdapter(adapter);
        setHuongKhoiTong(khoi.getResources().getConfiguration());
    }

    /** @param tenNhaTro null khi chưa có cấu hình, thẻ bỏ dòng này (FR57.1) */
    void show(HoaDon hd, @Nullable String tenNhaTro) {
        Context context = khoi.getContext();
        HopDong h = hd.getHopDong();
        setInfo(R.id.tvPhong, context.getString(R.string.phong_ma, h.getMaPhong()));
        setInfo(R.id.tvKy, HoaDonText.getTieuDe(context, hd));
        setInfo(R.id.tvTenNhaTro, tenNhaTro);
        khoi.findViewById(R.id.tvTenNhaTro).setVisibility(tenNhaTro != null ? View.VISIBLE : View.GONE);
        setInfo(R.id.tvNguoiDaiDien, h.getTenNguoiDaiDien());
        setInfo(R.id.tvNgayLap, FormatUtils.formatDate(hd.getNgayLap()));
        setInfo(R.id.tvHanDong, FormatUtils.formatDate(HoaDonCalculator.getHanDong(h, hd)));

        TextView tvTrangThai = khoi.findViewById(R.id.tvTrangThai);
        tvTrangThai.setVisibility(hd.isDaLap() ? View.VISIBLE : View.GONE);
        if (hd.isDaLap()) {
            HoaDonAdapter.showTrangThai(tvTrangThai, hd);
        }
        showKhoan(hd);
    }

    /** Chỉ vẽ lại các khoản và tổng, dùng khi đang gõ sửa tiền phòng. */
    void showKhoan(HoaDon hd) {
        adapter.setData(hd);
        setInfo(R.id.tvTongTien, FormatUtils.formatMoney(HoaDonCalculator.calcTongTien(hd)));
    }

    /** Cùng mức với lưới phòng: chỗ nào hai cột phòng không vừa thì chữ "Tổng cộng" và số tiền cũng không vừa một dòng. */
    void setHuongKhoiTong(Configuration may) {
        boolean hep = DayTroAdapter.getSoCot(may.screenWidthDp, may.fontScale) == 1;
        khoi.<LinearLayout>findViewById(R.id.khoiTong).setOrientation(
                hep ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
    }

    /**
     * Dựng riêng một thẻ không gắn vào màn hình để vẽ thành ảnh. Luôn theo màu của giao diện sáng, vì người thuê
     * in ra hoặc đọc ngoài nắng, không liên quan máy chủ trọ đang để giao diện nào.
     *
     * @param beRong bề rộng ảnh, bằng thẻ đang hiện để chữ xuống dòng giống nhau
     * @return khối đã xếp xong, vẽ được ngay
     */
    // Không có khung cha vì thẻ này chỉ để vẽ, bề rộng được đặt thẳng ở measure() bên dưới.
    @SuppressLint("InflateParams")
    static View createKhoiAnh(Activity activity, HoaDon hd, @Nullable String tenNhaTro, int beRong) {
        Configuration sang = new Configuration(activity.getResources().getConfiguration());
        sang.uiMode = (sang.uiMode & ~Configuration.UI_MODE_NIGHT_MASK) | Configuration.UI_MODE_NIGHT_NO;
        Context context = new ContextThemeWrapper(
                activity.createConfigurationContext(sang), R.style.Theme_NhaTroDoAn);
        LayoutInflater inflater = LayoutInflater.from(context);
        // Dùng lại bộ tạo View của AppCompat, thiếu nó thì Android 7 không hiện được font của app.
        inflater.setFactory2(activity.getLayoutInflater().getFactory2());

        View the = inflater.inflate(R.layout.view_the_hoa_don, null);
        new TheHoaDon(the).show(hd, tenNhaTro);
        // Nhãn nợ thay đổi theo ngày, còn ảnh đã gửi thì không, nên ảnh không có nhãn.
        the.findViewById(R.id.tvTrangThai).setVisibility(View.GONE);

        View khoiAnh = the.findViewById(R.id.noiDungHoaDon);
        khoiAnh.measure(View.MeasureSpec.makeMeasureSpec(beRong, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        khoiAnh.layout(0, 0, khoiAnh.getMeasuredWidth(), khoiAnh.getMeasuredHeight());
        return khoiAnh;
    }

    private void setInfo(int id, String chu) {
        khoi.<TextView>findViewById(id).setText(chu);
    }
}
