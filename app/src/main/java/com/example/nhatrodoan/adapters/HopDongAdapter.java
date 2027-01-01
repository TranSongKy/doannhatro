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
import com.example.nhatrodoan.models.HopDong;
import com.example.nhatrodoan.utils.FormatUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Đổ danh sách hợp đồng vào RecyclerView. MH07 hiện mọi phòng và chia nhóm theo hạn,
 * MH04 hiện hợp đồng của một phòng nên không cần tên nhóm và mã phòng.
 */
public class HopDongAdapter extends RecyclerView.Adapter<HopDongAdapter.ViewHolder> {

    private final Consumer<HopDong> khiChon;
    private final boolean trongMotPhong;
    private List<HopDong> ds = new ArrayList<>();

    public HopDongAdapter(boolean trongMotPhong, Consumer<HopDong> khiChon) {
        this.trongMotPhong = trongMotPhong;
        this.khiChon = khiChon;
    }

    /** @param dsMoi HopDongDao đã xếp sẵn: hết hạn, sắp hết hạn, còn hạn, rồi tới đã kết thúc */
    @SuppressLint("NotifyDataSetChanged")
    public void setData(List<HopDong> dsMoi) {
        ds = dsMoi;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_hop_dong, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HopDong h = ds.get(position);
        Context context = holder.itemView.getContext();
        showTenNhom(holder.tvNhom, position);
        holder.tvTen.setText(trongMotPhong ? h.getTenNguoiDaiDien()
                : context.getString(R.string.phong_va_ten, h.getMaPhong(), h.getTenNguoiDaiDien()));
        holder.tvThoiHan.setText(context.getString(R.string.tu_den,
                FormatUtils.formatDate(h.getNgayBatDau()), FormatUtils.formatDate(h.getNgayKetThuc())));
        showTrangThai(holder.khoiNhan, h);
        holder.dong.setOnClickListener(v -> khiChon.accept(h));
    }

    private void showTenNhom(TextView tvNhom, int position) {
        String trangThai = ds.get(position).getTrangThai();
        boolean dauNhom = !trongMotPhong
                && (position == 0 || !trangThai.equals(ds.get(position - 1).getTrangThai()));
        // Dòng được dùng lại khi cuộn, nên phải đặt cả lúc ẩn lẫn lúc hiện.
        tvNhom.setVisibility(dauNhom ? View.VISIBLE : View.GONE);
        if (dauNhom) {
            tvNhom.setText(tvNhom.getContext().getString(getTenNhom(trangThai), countNhom(trangThai)));
        }
    }

    private static int getTenNhom(String trangThai) {
        switch (trangThai) {
            case HopDong.TRANG_THAI_HET_HAN:
                return R.string.nhom_het_han;
            case HopDong.TRANG_THAI_SAP_HET_HAN:
                return R.string.nhom_sap_het_han;
            case HopDong.TRANG_THAI_CON_HAN:
                return R.string.nhom_con_han;
            default:
                return R.string.nhom_da_ket_thuc;
        }
    }

    private int countNhom(String trangThai) {
        int dem = 0;
        for (HopDong h : ds) {
            if (trangThai.equals(h.getTrangThai())) {
                dem++;
            }
        }
        return dem;
    }

    /** Đổ dữ liệu vào view_nhan_hop_dong. MH08 cũng dùng, để câu chữ hai nơi luôn giống nhau. */
    public static void showTrangThai(View khoiNhan, HopDong h) {
        TextView nhan = khoiNhan.findViewById(R.id.tvTrangThai);
        TextView tvConNgay = khoiNhan.findViewById(R.id.tvConNgay);
        Context context = khoiNhan.getContext();
        String trangThai = h.getTrangThai();
        boolean sapHetHan = HopDong.TRANG_THAI_SAP_HET_HAN.equals(trangThai);
        boolean hetHan = HopDong.TRANG_THAI_HET_HAN.equals(trangThai);
        khoiNhan.setVisibility(HopDong.TRANG_THAI_CON_HAN.equals(trangThai) ? View.GONE : View.VISIBLE);
        nhan.setVisibility(sapHetHan || hetHan ? View.VISIBLE : View.GONE);
        if (sapHetHan) {
            PhongAdapter.showNhan(nhan, R.string.hop_dong_sap_het_han, R.drawable.nhan_no,
                    R.color.no_nen, R.color.no_chu);
            tvConNgay.setText(h.getSoNgayConLai() == 0 ? context.getString(R.string.het_han_hom_nay)
                    : context.getString(R.string.con_ngay, h.getSoNgayConLai()));
        } else if (hetHan) {
            PhongAdapter.showNhan(nhan, R.string.hop_dong_het_han, R.drawable.nhan_het_han,
                    R.color.qua_han_nen, R.color.qua_han_chu);
            tvConNgay.setText(context.getString(R.string.qua_ngay, -h.getSoNgayConLai()));
        } else if (h.isDaKetThuc()) {
            int cau = HopDong.LY_DO_DOI_CACH_THU.equals(h.getLyDoKetThuc())
                    ? R.string.ket_thuc_doi_cach_thu : R.string.ket_thuc_khach_tra_phong;
            tvConNgay.setText(context.getString(cau, FormatUtils.formatDate(h.getNgayTraPhong())));
        }
    }

    @Override
    public int getItemCount() {
        return ds.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        final TextView tvNhom;
        final View dong;
        final TextView tvTen;
        final TextView tvThoiHan;
        final View khoiNhan;

        ViewHolder(View itemView) {
            super(itemView);
            tvNhom = itemView.findViewById(R.id.tvNhom);
            dong = itemView.findViewById(R.id.dongHopDong);
            tvTen = itemView.findViewById(R.id.tvTen);
            tvThoiHan = itemView.findViewById(R.id.tvThoiHan);
            khoiNhan = itemView.findViewById(R.id.khoiNhan);
            // TalkBack cho nhảy nhanh giữa các tên nhóm.
            ViewCompat.setAccessibilityHeading(tvNhom, true);
        }
    }
}
