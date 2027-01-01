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
import com.example.nhatrodoan.models.ChiSoDienNuoc;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.HoaDonCalculator;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Đổ các phòng của một kỳ vào RecyclerView, nhóm "Chưa chốt" rồi tới "Đã chốt". */
public class ChiSoDienNuocAdapter extends RecyclerView.Adapter<ChiSoDienNuocAdapter.ViewHolder> {

    private final Consumer<ChiSoDienNuoc> khiChon;
    private List<ChiSoDienNuoc> ds = new ArrayList<>();

    public ChiSoDienNuocAdapter(Consumer<ChiSoDienNuoc> khiChon) {
        this.khiChon = khiChon;
    }

    /** @param dsMoi HoaDonManager đã xếp sẵn: chưa chốt đứng trước */
    @SuppressLint("NotifyDataSetChanged")
    public void setData(List<ChiSoDienNuoc> dsMoi) {
        ds = dsMoi;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chi_so, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChiSoDienNuoc c = ds.get(position);
        Context context = holder.itemView.getContext();
        showTenNhom(holder.tvNhom, position);
        holder.tvTen.setText(context.getString(R.string.phong_va_ten, c.getMaPhong(), c.getTenNguoiDaiDien()));
        showChiSo(holder, c, context);
        holder.dong.setOnClickListener(v -> khiChon.accept(c));
    }

    private void showTenNhom(TextView tvNhom, int position) {
        boolean daChot = ds.get(position).isDaChot();
        boolean dauNhom = position == 0 || daChot != ds.get(position - 1).isDaChot();
        // Dòng được dùng lại khi cuộn, nên phải đặt cả lúc ẩn lẫn lúc hiện.
        tvNhom.setVisibility(dauNhom ? View.VISIBLE : View.GONE);
        if (dauNhom) {
            tvNhom.setText(tvNhom.getContext().getString(
                    daChot ? R.string.nhom_da_chot : R.string.nhom_chua_chot, countNhom(daChot)));
        }
    }

    private int countNhom(boolean daChot) {
        int dem = 0;
        for (ChiSoDienNuoc c : ds) {
            if (c.isDaChot() == daChot) {
                dem++;
            }
        }
        return dem;
    }

    /** Đã chốt thì hai dòng "cũ → mới, đã dùng". Chưa chốt thì một dòng số cũ, hoặc tháng phải chốt trước. */
    private static void showChiSo(ViewHolder holder, ChiSoDienNuoc c, Context context) {
        holder.tvNuoc.setVisibility(c.isDaChot() ? View.VISIBLE : View.GONE);
        if (c.isDaChot()) {
            holder.tvDien.setText(context.getString(R.string.dien_da_dung,
                    c.getChiSoDienCu(), c.getChiSoDienMoi(),
                    HoaDonCalculator.getTieuThu(c.getChiSoDienCu(), c.getChiSoDienMoi())));
            holder.tvNuoc.setText(context.getString(R.string.nuoc_da_dung,
                    c.getChiSoNuocCu(), c.getChiSoNuocMoi(),
                    HoaDonCalculator.getTieuThu(c.getChiSoNuocCu(), c.getChiSoNuocMoi())));
        } else if (c.getKyConThieu() != null) {
            holder.tvDien.setText(context.getString(
                    R.string.can_chot_ky_truoc, FormatUtils.formatMonth(c.getKyConThieu())));
        } else {
            holder.tvDien.setText(context.getString(
                    R.string.chi_so_cu, c.getChiSoDienCu(), c.getChiSoNuocCu()));
        }
    }

    @Override
    public int getItemCount() {
        return ds.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNhom;
        final View dong;
        final TextView tvTen;
        final TextView tvDien;
        final TextView tvNuoc;

        ViewHolder(View v) {
            super(v);
            tvNhom = v.findViewById(R.id.tvNhom);
            dong = v.findViewById(R.id.dongChiSo);
            tvTen = v.findViewById(R.id.tvTen);
            tvDien = v.findViewById(R.id.tvDien);
            tvNuoc = v.findViewById(R.id.tvNuoc);
        }
    }
}
