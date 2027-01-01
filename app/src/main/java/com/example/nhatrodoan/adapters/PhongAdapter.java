package com.example.nhatrodoan.adapters;

import android.annotation.SuppressLint;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.Phong;
import com.example.nhatrodoan.utils.FormatUtils;
import com.google.android.material.color.MaterialColors;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Đổ các phòng của một dãy vào RecyclerView nằm trong thẻ dãy. */
public class PhongAdapter extends RecyclerView.Adapter<PhongAdapter.ViewHolder> {

    private final Consumer<Phong> khiChon;
    private List<Phong> ds = new ArrayList<>();

    public PhongAdapter(Consumer<Phong> khiChon) {
        this.khiChon = khiChon;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setData(List<Phong> dsMoi) {
        ds = dsMoi;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_phong, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Phong p = ds.get(position);
        holder.tvMaPhong.setText(p.getMaPhong());
        holder.tvGia.setText(holder.itemView.getContext().getString(
                R.string.gia_moi_thang, FormatUtils.formatMoney(p.getGiaNiemYet())));
        showTrangThai(holder.tvTrangThai, p.getTrangThai());
        holder.itemView.setOnClickListener(v -> khiChon.accept(p));
    }

    @Override
    public int getItemCount() {
        return ds.size();
    }

    /** Chữ và màu của nhãn trạng thái. Màn hình chi tiết phòng cũng gọi hàm này để hai nơi giống nhau. */
    public static void showTrangThai(TextView nhan, String trangThai) {
        switch (trangThai) {
            case Phong.TRANG_THAI_DANG_THUE:
                // Phần lớn phòng ở trạng thái này nên để màu nhạt, cho phòng trống và bảo trì nổi lên.
                showNhan(nhan, R.string.phong_dang_thue,
                        com.google.android.material.R.attr.colorSurfaceContainerLowest,
                        com.google.android.material.R.attr.colorOnSurfaceVariant);
                break;
            case Phong.TRANG_THAI_BAO_TRI:
                showNhan(nhan, R.string.phong_bao_tri,
                        com.google.android.material.R.attr.colorTertiaryContainer,
                        com.google.android.material.R.attr.colorOnTertiaryContainer);
                break;
            default:
                showNhan(nhan, R.string.phong_trong,
                        com.google.android.material.R.attr.colorPrimaryContainer,
                        com.google.android.material.R.attr.colorOnPrimaryContainer);
        }
    }

    private static void showNhan(TextView nhan, int idChu, int mauNen, int mauChu) {
        nhan.setText(idChu);
        nhan.setBackgroundTintList(ColorStateList.valueOf(MaterialColors.getColor(nhan, mauNen)));
        nhan.setTextColor(MaterialColors.getColor(nhan, mauChu));
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        final TextView tvMaPhong;
        final TextView tvGia;
        final TextView tvTrangThai;

        ViewHolder(View itemView) {
            super(itemView);
            tvMaPhong = itemView.findViewById(R.id.tvMaPhong);
            tvGia = itemView.findViewById(R.id.tvGia);
            tvTrangThai = itemView.findViewById(R.id.tvTrangThai);
        }
    }
}
