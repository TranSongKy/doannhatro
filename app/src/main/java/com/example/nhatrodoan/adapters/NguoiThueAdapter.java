package com.example.nhatrodoan.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.NguoiThue;
import com.example.nhatrodoan.utils.FormatUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Đổ danh sách người thuê vào RecyclerView. Dòng đầu của mỗi nhóm hiện thêm tên nhóm (FR13.1). */
public class NguoiThueAdapter extends RecyclerView.Adapter<NguoiThueAdapter.ViewHolder> {

    private final Consumer<NguoiThue> khiChon;
    private List<NguoiThue> ds = new ArrayList<>();
    private int soDangO;

    public NguoiThueAdapter(Consumer<NguoiThue> khiChon) {
        this.khiChon = khiChon;
    }

    /** @param dsMoi người đang ở phải đứng trước người đã rời, NguoiThueDao đã xếp sẵn */
    @SuppressLint("NotifyDataSetChanged")
    public void setData(List<NguoiThue> dsMoi) {
        ds = dsMoi;
        soDangO = 0;
        for (NguoiThue n : dsMoi) {
            if (!n.isDaRoi()) {
                soDangO++;
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_nguoi_thue, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NguoiThue n = ds.get(position);
        Context context = holder.itemView.getContext();
        showTenNhom(holder.tvNhom, position);
        holder.tvHoTen.setText(n.getHoTen());
        holder.tvPhong.setText(context.getString(
                R.string.phong_va_so_dien_thoai, n.getMaPhong(), n.getSoDienThoai()));
        String ngayVao = FormatUtils.formatDate(n.getNgayVao());
        holder.tvNgay.setText(n.isDaRoi()
                ? context.getString(R.string.o_tu_den, ngayVao, FormatUtils.formatDate(n.getNgayRoi()))
                : context.getString(R.string.o_tu, ngayVao));
        holder.dong.setOnClickListener(v -> khiChon.accept(n));
    }

    /** Người đang ở chiếm các dòng 0 tới soDangO - 1, người đã rời bắt đầu từ dòng soDangO. */
    private void showTenNhom(TextView tvNhom, int position) {
        boolean dauNhom = position == 0 || position == soDangO;
        // Dòng được dùng lại khi cuộn, nên phải đặt cả lúc ẩn lẫn lúc hiện.
        tvNhom.setVisibility(dauNhom ? View.VISIBLE : View.GONE);
        if (dauNhom) {
            Context context = tvNhom.getContext();
            tvNhom.setText(position < soDangO
                    ? context.getString(R.string.nhom_dang_o, soDangO)
                    : context.getString(R.string.nhom_da_roi, ds.size() - soDangO));
        }
    }

    @Override
    public int getItemCount() {
        return ds.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        final TextView tvNhom;
        final View dong;
        final TextView tvHoTen;
        final TextView tvPhong;
        final TextView tvNgay;

        ViewHolder(View itemView) {
            super(itemView);
            tvNhom = itemView.findViewById(R.id.tvNhom);
            dong = itemView.findViewById(R.id.dongNguoiThue);
            tvHoTen = itemView.findViewById(R.id.tvHoTen);
            tvPhong = itemView.findViewById(R.id.tvPhong);
            tvNgay = itemView.findViewById(R.id.tvNgay);
            // TalkBack cho nhảy nhanh giữa các tên nhóm.
            ViewCompat.setAccessibilityHeading(tvNhom, true);
        }
    }
}
