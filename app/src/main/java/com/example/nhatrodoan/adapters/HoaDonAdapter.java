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
import com.example.nhatrodoan.utils.DateUtils;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.HoaDonCalculator;
import com.example.nhatrodoan.utils.HoaDonText;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Đổ hóa đơn của một tháng vào RecyclerView, nhóm "Chưa lập" rồi tới "Đã lập". */
public class HoaDonAdapter extends RecyclerView.Adapter<HoaDonAdapter.ViewHolder> {

    private final Consumer<HoaDon> khiChon;
    private List<HoaDon> ds = new ArrayList<>();

    public HoaDonAdapter(Consumer<HoaDon> khiChon) {
        this.khiChon = khiChon;
    }

    /** @param dsMoi HoaDonManager đã xếp sẵn: chưa lập đứng trước */
    @SuppressLint("NotifyDataSetChanged")
    public void setData(List<HoaDon> dsMoi) {
        ds = dsMoi;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_hoa_don, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HoaDon hd = ds.get(position);
        Context context = holder.itemView.getContext();
        showTenNhom(holder.tvNhom, position);
        holder.tvTen.setText(context.getString(R.string.phong_va_ten,
                hd.getHopDong().getMaPhong(), hd.getHopDong().getTenNguoiDaiDien()));
        showOrHide(holder.tvGhiChu, getGhiChu(context, hd));
        showOrHide(holder.tvDaDong, HoaDonText.getDaDongMotPhan(context, hd));
        holder.khoiTien.setVisibility(hd.isDaLap() ? View.VISIBLE : View.GONE);
        if (hd.isDaLap()) {
            holder.tvTongTien.setText(FormatUtils.formatMoney(HoaDonCalculator.calcTongTien(hd)));
            showTrangThai(holder.tvTrangThai, hd);
        }
        holder.dong.setOnClickListener(v -> khiChon.accept(hd));
    }

    private static void showOrHide(TextView o, String chu) {
        o.setText(chu);
        o.setVisibility(chu.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void showTenNhom(TextView tvNhom, int position) {
        boolean daLap = ds.get(position).isDaLap();
        boolean dauNhom = position == 0 || daLap != ds.get(position - 1).isDaLap();
        // Dòng được dùng lại khi cuộn, nên phải đặt cả lúc ẩn lẫn lúc hiện.
        tvNhom.setVisibility(dauNhom ? View.VISIBLE : View.GONE);
        if (dauNhom) {
            tvNhom.setText(tvNhom.getContext().getString(
                    daLap ? R.string.nhom_da_lap : R.string.nhom_chua_lap, countNhom(daLap)));
        }
    }

    private int countNhom(boolean daLap) {
        int dem = 0;
        for (HoaDon hd : ds) {
            if (hd.isDaLap() == daLap) {
                dem++;
            }
        }
        return dem;
    }

    /** Đã lập thì chỉ hóa đơn nhận phòng mới cần ghi rõ. Chưa lập thì ghi việc phải làm trước. */
    private static String getGhiChu(Context context, HoaDon hd) {
        if (hd.isDaLap()) {
            return HoaDon.LOAI_NHAN_PHONG.equals(hd.getLoaiHoaDon()) ? HoaDonText.getTieuDe(context, hd) : "";
        }
        if (hd.getCanLamTruoc() == null) {
            return context.getString(R.string.du_so_lieu);
        }
        switch (hd.getCanLamTruoc()) {
            case HoaDon.CAN_LAP_KY_TRUOC:
                return context.getString(
                        R.string.can_lap_ky_truoc, FormatUtils.formatMonth(hd.getKyCanLamTruoc()));
            case HoaDon.CAN_CHOT_CHI_SO:
                return context.getString(R.string.can_chot_chi_so);
            default:
                return context.getString(R.string.can_luu_bang_gia);
        }
    }

    /** Chữ, hình và màu của nhãn thu tiền. Màn chi tiết cũng gọi hàm này để hai nơi giống nhau. */
    public static void showTrangThai(TextView nhan, HoaDon hd) {
        switch (HoaDonCalculator.getTrangThaiThu(hd.getHopDong(), hd, DateUtils.today())) {
            case HoaDon.TRANG_THAI_DA_THU:
                PhongAdapter.showNhan(nhan, R.string.hoa_don_da_thu, R.drawable.nhan_da_thu,
                        R.color.da_thu_nen, R.color.da_thu_chu);
                break;
            case HoaDon.TRANG_THAI_QUA_HAN:
                PhongAdapter.showNhan(nhan, R.string.hoa_don_qua_han, R.drawable.nhan_qua_han,
                        R.color.qua_han_nen, R.color.qua_han_chu);
                break;
            default:
                PhongAdapter.showNhan(nhan, R.string.hoa_don_no, R.drawable.nhan_no,
                        R.color.no_nen, R.color.no_chu);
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
        final TextView tvGhiChu;
        final TextView tvDaDong;
        final View khoiTien;
        final TextView tvTongTien;
        final TextView tvTrangThai;

        ViewHolder(View v) {
            super(v);
            tvNhom = v.findViewById(R.id.tvNhom);
            dong = v.findViewById(R.id.dongHoaDon);
            tvTen = v.findViewById(R.id.tvTen);
            tvGhiChu = v.findViewById(R.id.tvGhiChu);
            tvDaDong = v.findViewById(R.id.tvDaDong);
            khoiTien = v.findViewById(R.id.khoiTien);
            tvTongTien = v.findViewById(R.id.tvTongTien);
            tvTrangThai = v.findViewById(R.id.tvTrangThai);
        }
    }
}
