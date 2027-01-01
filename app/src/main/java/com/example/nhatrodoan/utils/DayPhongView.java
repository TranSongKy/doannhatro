package com.example.nhatrodoan.utils;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.DayTro;
import com.example.nhatrodoan.models.Phong;

import java.util.List;

/** Hình các dãy trọ ở trang chính: mỗi phòng một cánh cửa theo trạng thái. Chỉ để xem, không bấm từng cửa. */
public class DayPhongView extends LinearLayout {

    /** Dãy nhiều phòng hơn thì cửa xuống hàng dưới. */
    private static final int SO_CUA_MOT_HANG = 10;

    /** Android gọi hàm tạo này khi dựng View từ file layout. */
    public DayPhongView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setOrientation(VERTICAL);
        // Số phòng từng loại đã có bằng chữ ở trên, TalkBack không cần đọc từng cửa.
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
    }

    /** @param dsDay các dãy đã có sẵn dsPhong. Dãy chưa có phòng thì bỏ qua. */
    public void setData(List<DayTro> dsDay) {
        removeAllViews();
        for (DayTro d : dsDay) {
            if (!d.getDsPhong().isEmpty()) {
                addDay(d);
            }
        }
    }

    private void addDay(DayTro d) {
        View hinhDay = LayoutInflater.from(getContext()).inflate(R.layout.item_hinh_day, this, false);
        hinhDay.<TextView>findViewById(R.id.tvTenDay).setText(d.getTenDay());
        LinearLayout hangCua = hinhDay.findViewById(R.id.hangCua);
        List<Phong> ds = d.getDsPhong();
        for (int dau = 0; dau < ds.size(); dau += SO_CUA_MOT_HANG) {
            hangCua.addView(createHang(ds, dau));
        }
        addView(hinhDay);
    }

    /** Mười ô rộng bằng nhau. Hàng cuối thiếu phòng thì chừa ô trống, để cửa hàng nào cũng thẳng cột. */
    private LinearLayout createHang(List<Phong> ds, int dau) {
        LinearLayout hang = new LinearLayout(getContext());
        for (int i = dau; i < dau + SO_CUA_MOT_HANG; i++) {
            ImageView cua = new ImageView(getContext());
            if (i < ds.size()) {
                cua.setImageResource(getHinhCua(ds.get(i).getTrangThai()));
            }
            // Rộng 0 và weight 1: mười ô chia đều bề ngang, giống cột * trong Grid của WPF.
            LayoutParams o = new LayoutParams(0, getResources().getDimensionPixelSize(R.dimen.cao_cua_nho), 1);
            o.topMargin = getResources().getDimensionPixelSize(R.dimen.cach_vua);
            hang.addView(cua, o);
        }
        hang.setLayoutParams(new LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return hang;
    }

    /** Cánh cửa theo trạng thái: đóng sáng đèn, mở, hoặc dán băng. Thẻ phòng cũng dùng hàm này. */
    public static int getHinhCua(String trangThai) {
        switch (trangThai) {
            case Phong.TRANG_THAI_DANG_THUE:
                return R.drawable.hinh_cua_dang_thue;
            case Phong.TRANG_THAI_BAO_TRI:
                return R.drawable.hinh_cua_bao_tri;
            default:
                return R.drawable.hinh_cua_trong;
        }
    }
}
