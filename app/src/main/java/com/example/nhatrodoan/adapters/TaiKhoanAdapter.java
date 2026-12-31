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
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.UiText;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Đổ danh sách tài khoản vào RecyclerView. */
public class TaiKhoanAdapter extends RecyclerView.Adapter<TaiKhoanAdapter.ViewHolder> {

    private final long idCuaToi;
    private final Consumer<TaiKhoan> khiBamSua;
    private List<TaiKhoan> ds = new ArrayList<>();

    /** @param khiBamSua việc cần chạy khi bấm "Sửa vai trò", giống Action&lt;TaiKhoan&gt; trong C# */
    public TaiKhoanAdapter(long idCuaToi, Consumer<TaiKhoan> khiBamSua) {
        this.idCuaToi = idCuaToi;
        this.khiBamSua = khiBamSua;
    }

    // Danh sách chỉ vài chục dòng, vẽ lại hết là đủ nhanh và dễ hiểu hơn DiffUtil.
    @SuppressLint("NotifyDataSetChanged")
    public void setData(List<TaiKhoan> dsMoi) {
        ds = dsMoi;
        notifyDataSetChanged();
    }

    /** Tạo giao diện một dòng. Chỉ chạy đủ số dòng vừa màn hình. */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tai_khoan, parent, false);
        return new ViewHolder(view);
    }

    /** Đổ dữ liệu vào dòng, chạy lại mỗi khi dòng cũ được dùng lại cho tài khoản khác. */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TaiKhoan tk = ds.get(position);
        Context context = holder.itemView.getContext();
        String ten = tk.getTenDangNhap();
        holder.tvTen.setText(tk.getId() == idCuaToi
                ? context.getString(R.string.tai_khoan_cua_ban, ten) : ten);
        holder.tvVaiTro.setText(context.getString(R.string.vai_tro_va_trang_thai,
                context.getString(UiText.getVaiTro(tk.getVaiTro())),
                context.getString(UiText.getTrangThai(tk.getTrangThai()))));
        // Dòng nào cũng có nút cùng chữ, nên TalkBack cần đọc thêm tên tài khoản.
        holder.btnSua.setContentDescription(context.getString(R.string.sua_vai_tro_cua, ten));
        holder.btnSua.setOnClickListener(v -> khiBamSua.accept(tk));
    }

    @Override
    public int getItemCount() {
        return ds.size();
    }

    /** Giữ sẵn các View của một dòng, khỏi gọi findViewById mỗi lần cuộn. */
    public static class ViewHolder extends RecyclerView.ViewHolder {

        final TextView tvTen;
        final TextView tvVaiTro;
        final View btnSua;

        ViewHolder(View itemView) {
            super(itemView);
            tvTen = itemView.findViewById(R.id.tvTen);
            tvVaiTro = itemView.findViewById(R.id.tvVaiTro);
            btnSua = itemView.findViewById(R.id.btnSua);
        }
    }
}
