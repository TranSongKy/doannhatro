package com.example.nhatrodoan.utils;

import android.content.Context;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.HopDong;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.models.ThanhToan;

/** Đổi mã lưu trong CSDL và ngoại lệ thành câu tiếng Việt trong strings.xml. */
public final class UiText {

    private UiText() {
    }

    public static int getVaiTro(String vaiTro) {
        switch (vaiTro) {
            case TaiKhoan.VAI_TRO_ADMIN:
                return R.string.vai_tro_admin;
            case TaiKhoan.VAI_TRO_CHU_TRO:
                return R.string.vai_tro_chu_tro;
            default:
                return R.string.vai_tro_nguoi_thue;
        }
    }

    public static int getTrangThai(String trangThai) {
        return TaiKhoan.TRANG_THAI_KHOA.equals(trangThai)
                ? R.string.trang_thai_khoa : R.string.trang_thai_hoat_dong;
    }

    public static int getCachThu(String cachThu) {
        return HopDong.CACH_THU_TRA_TRUOC.equals(cachThu) ? R.string.tra_truoc : R.string.tra_sau;
    }

    /** MD09: thêm tên của trừ cọc và cấn trừ. */
    public static int getHinhThuc(String hinhThuc) {
        return ThanhToan.HINH_THUC_TIEN_MAT.equals(hinhThuc) ? R.string.tien_mat : R.string.chuyen_khoan;
    }

    /** Câu lỗi hoàn chỉnh, đã điền số và tháng vào chỗ trống nếu câu có. */
    public static String getCauLoi(Context context, RuntimeException e) {
        if (e instanceof InputException) {
            return context.getString(getLoi(e), ((InputException) e).getThamSo());
        }
        if (e instanceof StateException) {
            return context.getString(getLoi(e), ((StateException) e).getThamSo());
        }
        return context.getString(getLoi(e));
    }

    public static int getLoi(RuntimeException e) {
        if (e instanceof InputException) {
            return ((InputException) e).getIdThongBao();
        }
        if (e instanceof StateException) {
            return ((StateException) e).getIdThongBao();
        }
        if (e instanceof SecurityException) {
            return R.string.loi_khong_co_quyen;
        }
        return R.string.loi_he_thong;
    }
}
