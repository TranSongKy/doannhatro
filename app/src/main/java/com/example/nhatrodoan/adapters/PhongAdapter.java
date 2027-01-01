package com.example.nhatrodoan.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.TextViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.Phong;
import com.example.nhatrodoan.utils.FormatUtils;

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
        holder.tvGia.setText(FormatUtils.formatMoney(p.getGiaNiemYet()));
        holder.imgCua.setImageResource(getHinhCua(p.getTrangThai()));
        showTrangThai(holder.tvTrangThai, p.getTrangThai());
        // Thẻ hẹp nên chỉ ghi số tiền, TalkBack thì đọc đủ "một tháng".
        holder.tvGia.setContentDescription(holder.itemView.getContext().getString(
                R.string.gia_moi_thang, holder.tvGia.getText()));
        holder.itemView.setOnClickListener(v -> khiChon.accept(p));
    }

    @Override
    public int getItemCount() {
        return ds.size();
    }

    /** Chữ, hình và màu của nhãn trạng thái. Màn hình chi tiết phòng cũng gọi hàm này để hai nơi giống nhau. */
    public static void showTrangThai(TextView nhan, String trangThai) {
        switch (trangThai) {
            case Phong.TRANG_THAI_DANG_THUE:
                showNhan(nhan, R.string.phong_dang_thue, R.drawable.nhan_dang_thue,
                        R.color.dang_thue_nen, R.color.dang_thue_chu);
                break;
            case Phong.TRANG_THAI_BAO_TRI:
                showNhan(nhan, R.string.phong_bao_tri, R.drawable.nhan_bao_tri,
                        R.color.bao_tri_nen, R.color.bao_tri_chu);
                break;
            default:
                showNhan(nhan, R.string.phong_trong, R.drawable.nhan_trong,
                        R.color.trong_nen, R.color.trong_chu);
        }
    }

    private static void showNhan(TextView nhan, int idChu, int idHinh, int idMauNen, int idMauChu) {
        Context context = nhan.getContext();
        ColorStateList mauChu = ContextCompat.getColorStateList(context, idMauChu);
        nhan.setText(idChu);
        nhan.setTextColor(mauChu);
        nhan.setBackgroundTintList(ContextCompat.getColorStateList(context, idMauNen));
        nhan.setCompoundDrawablesRelativeWithIntrinsicBounds(idHinh, 0, 0, 0);
        TextViewCompat.setCompoundDrawableTintList(nhan, mauChu);
    }

    /** Cánh cửa theo trạng thái: đóng sáng đèn, mở, hoặc dán băng. Trang chính cũng dùng hàm này. */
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

    public static class ViewHolder extends RecyclerView.ViewHolder {

        final TextView tvMaPhong;
        final ImageView imgCua;
        final TextView tvGia;
        final TextView tvTrangThai;

        ViewHolder(View itemView) {
            super(itemView);
            tvMaPhong = itemView.findViewById(R.id.tvMaPhong);
            imgCua = itemView.findViewById(R.id.imgCua);
            tvGia = itemView.findViewById(R.id.tvGia);
            tvTrangThai = itemView.findViewById(R.id.tvTrangThai);
        }
    }
}
