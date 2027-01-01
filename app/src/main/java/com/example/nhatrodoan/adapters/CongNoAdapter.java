package com.example.nhatrodoan.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.HoaDon;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.HoaDonCalculator;
import com.example.nhatrodoan.utils.HoaDonText;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Đổ hóa đơn quá hạn vào RecyclerView, mỗi hợp đồng một nhóm (FR63). */
public class CongNoAdapter extends RecyclerView.Adapter<CongNoAdapter.ViewHolder> {

    private final Consumer<HoaDon> khiChon;
    private List<HoaDon> ds = new ArrayList<>();

    public CongNoAdapter(Consumer<HoaDon> khiChon) {
        this.khiChon = khiChon;
    }

    /** @param dsMoi ThuTienManager đã xếp sẵn: hóa đơn cùng hợp đồng nằm liền nhau */
    @SuppressLint("NotifyDataSetChanged")
    public void setData(List<HoaDon> dsMoi) {
        ds = dsMoi;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cong_no, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HoaDon hd = ds.get(position);
        Context context = holder.itemView.getContext();
        boolean dauNhom = position == 0 || ds.get(position - 1).getIdHopDong() != hd.getIdHopDong();
        // Dòng được dùng lại khi cuộn, nên phải đặt cả lúc ẩn lẫn lúc hiện.
        holder.khoiNhom.setVisibility(dauNhom ? View.VISIBLE : View.GONE);
        if (dauNhom) {
            showNhom(holder, hd);
        }
        holder.tvKy.setText(HoaDonText.getTieuDe(context, hd));
        holder.tvHanDong.setText(context.getString(R.string.han_dong_ngay,
                FormatUtils.formatDate(HoaDonCalculator.getHanDong(hd.getHopDong(), hd))));
        holder.tvDaDong.setText(context.getString(R.string.da_dong, FormatUtils.formatMoney(hd.getDaThu())));
        holder.tvDaDong.setVisibility(hd.getDaThu() > 0 ? View.VISIBLE : View.GONE);
        holder.tvConLai.setText(FormatUtils.formatMoney(HoaDonCalculator.calcConLai(hd)));
        holder.dong.setOnClickListener(v -> khiChon.accept(hd));
    }

    private void showNhom(ViewHolder holder, HoaDon hd) {
        Context context = holder.itemView.getContext();
        holder.tvNhom.setText(context.getString(R.string.phong_va_ten,
                hd.getHopDong().getMaPhong(), hd.getHopDong().getTenNguoiDaiDien()));
        holder.tvDaKetThuc.setVisibility(hd.getHopDong().isDaKetThuc() ? View.VISIBLE : View.GONE);
        List<HoaDon> cungHopDong = new ArrayList<>(ds);
        cungHopDong.removeIf(khac -> khac.getIdHopDong() != hd.getIdHopDong());
        // Nợ một hóa đơn thì số tiền nằm ngay dòng dưới, không cần ghi tổng.
        holder.tvTongNhom.setVisibility(cungHopDong.size() > 1 ? View.VISIBLE : View.GONE);
        holder.tvTongNhom.setText(context.getString(R.string.tong_no_hop_dong, cungHopDong.size(),
                FormatUtils.formatMoney(HoaDonCalculator.calcTongNo(cungHopDong))));
    }

    @Override
    public int getItemCount() {
        return ds.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final View khoiNhom;
        final TextView tvNhom;
        final TextView tvDaKetThuc;
        final TextView tvTongNhom;
        final View dong;
        final TextView tvKy;
        final TextView tvHanDong;
        final TextView tvDaDong;
        final TextView tvConLai;

        ViewHolder(View v) {
            super(v);
            khoiNhom = v.findViewById(R.id.khoiNhom);
            tvNhom = v.findViewById(R.id.tvNhom);
            tvDaKetThuc = v.findViewById(R.id.tvDaKetThuc);
            tvTongNhom = v.findViewById(R.id.tvTongNhom);
            dong = v.findViewById(R.id.dongNo);
            tvKy = v.findViewById(R.id.tvKy);
            tvHanDong = v.findViewById(R.id.tvHanDong);
            tvDaDong = v.findViewById(R.id.tvDaDong);
            tvConLai = v.findViewById(R.id.tvConLai);
        }
    }
}
