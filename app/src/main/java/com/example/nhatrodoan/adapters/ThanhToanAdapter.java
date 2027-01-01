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
import com.example.nhatrodoan.models.ThanhToan;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.UiText;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Các lần thu của một hóa đơn, mỗi lần có nút xóa khi ghi nhầm (FR66). */
public class ThanhToanAdapter extends RecyclerView.Adapter<ThanhToanAdapter.ViewHolder> {

    private final Consumer<ThanhToan> khiXoa;
    private List<ThanhToan> ds = new ArrayList<>();

    public ThanhToanAdapter(Consumer<ThanhToan> khiXoa) {
        this.khiXoa = khiXoa;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setData(List<ThanhToan> dsMoi) {
        ds = dsMoi;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_thanh_toan, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ThanhToan tt = ds.get(position);
        Context context = holder.itemView.getContext();
        String soTien = FormatUtils.formatMoney(tt.getSoTien());
        String ngayTra = FormatUtils.formatDate(tt.getNgayTra());
        holder.tvSoTien.setText(soTien);
        holder.tvNgayVaHinhThuc.setText(context.getString(R.string.ngay_va_hinh_thuc,
                ngayTra, context.getString(UiText.getHinhThuc(tt.getHinhThuc()))));
        // Nhiều nút xóa giống hệt nhau, nên TalkBack phải đọc rõ là xóa lần nào.
        holder.btnXoa.setContentDescription(context.getString(R.string.xoa_lan_thu, soTien, ngayTra));
        holder.btnXoa.setOnClickListener(v -> khiXoa.accept(tt));
    }

    @Override
    public int getItemCount() {
        return ds.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvSoTien;
        final TextView tvNgayVaHinhThuc;
        final View btnXoa;

        ViewHolder(View v) {
            super(v);
            tvSoTien = v.findViewById(R.id.tvSoTien);
            tvNgayVaHinhThuc = v.findViewById(R.id.tvNgayVaHinhThuc);
            btnXoa = v.findViewById(R.id.btnXoaLanThu);
        }
    }
}
