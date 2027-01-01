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
import com.example.nhatrodoan.models.ChiTietHoaDon;
import com.example.nhatrodoan.models.HoaDon;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.HoaDonText;

/** Các khoản tiền trên thẻ hóa đơn. */
public class ChiTietHoaDonAdapter extends RecyclerView.Adapter<ChiTietHoaDonAdapter.ViewHolder> {

    private HoaDon hoaDon = new HoaDon();

    @SuppressLint("NotifyDataSetChanged")
    public void setData(HoaDon hd) {
        hoaDon = hd;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chi_tiet_hoa_don, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChiTietHoaDon ct = hoaDon.getDsChiTiet().get(position);
        Context context = holder.itemView.getContext();
        String cachTinh = HoaDonText.getCachTinh(context, hoaDon, ct);
        holder.tvTenKhoan.setText(HoaDonText.getTenKhoan(ct.getLoaiKhoan()));
        holder.tvCachTinh.setText(cachTinh);
        holder.tvCachTinh.setVisibility(cachTinh.isEmpty() ? View.GONE : View.VISIBLE);
        holder.tvSoTien.setText(FormatUtils.formatMoney(ct.getThanhTien()));
    }

    @Override
    public int getItemCount() {
        return hoaDon.getDsChiTiet().size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTenKhoan;
        final TextView tvCachTinh;
        final TextView tvSoTien;

        ViewHolder(View v) {
            super(v);
            tvTenKhoan = v.findViewById(R.id.tvTenKhoan);
            tvCachTinh = v.findViewById(R.id.tvCachTinh);
            tvSoTien = v.findViewById(R.id.tvSoTien);
        }
    }
}
