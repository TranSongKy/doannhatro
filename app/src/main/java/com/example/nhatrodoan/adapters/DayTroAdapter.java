package com.example.nhatrodoan.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Configuration;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.DayTro;
import com.example.nhatrodoan.models.Phong;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Đổ danh sách dãy vào RecyclerView. Mỗi dãy là một khối, bên trong có PhongAdapter riêng. */
public class DayTroAdapter extends RecyclerView.Adapter<DayTroAdapter.ViewHolder> {

    /** Bề ngang màn (dp) chia cho cỡ chữ. Dưới mức này thì giá như 2.500.000đ không đủ chỗ trong nửa màn. */
    private static final int RONG_TOI_THIEU_HAI_COT = 300;

    private final Consumer<DayTro> khiThemPhong;
    private final Consumer<DayTro> khiSua;
    private final Consumer<DayTro> khiXoa;
    private final Consumer<Phong> khiChonPhong;
    private List<DayTro> ds = new ArrayList<>();

    public DayTroAdapter(Consumer<DayTro> khiThemPhong, Consumer<DayTro> khiSua,
                         Consumer<DayTro> khiXoa, Consumer<Phong> khiChonPhong) {
        this.khiThemPhong = khiThemPhong;
        this.khiSua = khiSua;
        this.khiXoa = khiXoa;
        this.khiChonPhong = khiChonPhong;
    }

    /** @param dsMoi các dãy đã có sẵn dsPhong */
    @SuppressLint("NotifyDataSetChanged")
    public void setData(List<DayTro> dsMoi) {
        ds = dsMoi;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_day_tro, parent, false);
        return new ViewHolder(view, new PhongAdapter(khiChonPhong));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DayTro d = ds.get(position);
        holder.tvTenDay.setText(d.getTenDay());
        Configuration may = holder.itemView.getResources().getConfiguration();
        holder.luoiPhong.setSpanCount(getSoCot(may.screenWidthDp, may.fontScale));
        holder.phongAdapter.setData(d.getDsPhong());
        holder.tvChuaCoPhong.setVisibility(d.getDsPhong().isEmpty() ? View.VISIBLE : View.GONE);

        // Dãy nào cũng có ba nút hình giống nhau, nên TalkBack cần đọc thêm tên dãy.
        Context context = holder.itemView.getContext();
        String ten = d.getTenDay();
        holder.btnThemPhong.setContentDescription(context.getString(R.string.them_phong_vao, ten));
        holder.btnSua.setContentDescription(context.getString(R.string.sua_day_ten, ten));
        holder.btnXoa.setContentDescription(context.getString(R.string.xoa_day_ten, ten));
        holder.btnThemPhong.setOnClickListener(v -> khiThemPhong.accept(d));
        holder.btnSua.setOnClickListener(v -> khiSua.accept(d));
        holder.btnXoa.setOnClickListener(v -> khiXoa.accept(d));
    }

    @Override
    public int getItemCount() {
        return ds.size();
    }

    /** Hai cột, riêng máy hẹp đang phóng to chữ thì một cột để giá không bị xuống dòng. */
    public static int getSoCot(int rongDp, float coChu) {
        return rongDp / coChu < RONG_TOI_THIEU_HAI_COT ? 1 : 2;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        final TextView tvTenDay;
        final View tvChuaCoPhong;
        final View btnThemPhong;
        final View btnSua;
        final View btnXoa;
        final PhongAdapter phongAdapter;
        final GridLayoutManager luoiPhong;

        ViewHolder(View itemView, PhongAdapter phongAdapter) {
            super(itemView);
            this.phongAdapter = phongAdapter;
            tvTenDay = itemView.findViewById(R.id.tvTenDay);
            tvChuaCoPhong = itemView.findViewById(R.id.tvChuaCoPhong);
            btnThemPhong = itemView.findViewById(R.id.btnThemPhong);
            btnSua = itemView.findViewById(R.id.btnSuaDay);
            btnXoa = itemView.findViewById(R.id.btnXoaDay);
            RecyclerView rvPhong = itemView.findViewById(R.id.rvPhong);
            rvPhong.setAdapter(phongAdapter);
            luoiPhong = (GridLayoutManager) rvPhong.getLayoutManager();
        }
    }
}
