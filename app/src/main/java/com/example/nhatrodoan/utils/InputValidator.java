package com.example.nhatrodoan.utils;

import com.example.nhatrodoan.R;

/** Kiểm dữ liệu nhập theo bảng KT của SRS (FR73). Sai thì ném InputException. */
public final class InputValidator {

    public static final int DO_DAI_MAT_KHAU_TOI_THIEU = 6;

    private InputValidator() {
    }

    /** KT1: phải có giá trị. Trả về chuỗi đã bỏ khoảng trắng hai đầu. */
    public static String requireText(String giaTri, String truong, int idThongBao) {
        if (giaTri == null || giaTri.trim().isEmpty()) {
            throw new InputException(truong, idThongBao);
        }
        return giaTri.trim();
    }

    /** KT1 và KT3. Không trim, vì khoảng trắng cũng là một phần của mật khẩu. */
    public static void requirePassword(String matKhau, String truong) {
        if (matKhau == null || matKhau.isEmpty()) {
            throw new InputException(truong, R.string.loi_thieu_mat_khau);
        }
        if (matKhau.length() < DO_DAI_MAT_KHAU_TOI_THIEU) {
            throw new InputException(truong, R.string.loi_mat_khau_ngan);
        }
    }

    /** KT5: lớn hơn 0. */
    public static void requirePositive(long so, String truong, int idThongBao) {
        if (so <= 0) {
            throw new InputException(truong, idThongBao);
        }
    }

    /** KT5: từ 0 trở lên. Ô để trống được đọc thành -1 nên cũng bị từ chối (KT1). */
    public static void requireNotNegative(long so, String truong, int idThongBao) {
        if (so < 0) {
            throw new InputException(truong, idThongBao);
        }
    }

    /**
     * KT4: ngaySau không được trước ngayTruoc. Ngày dạng yyyy-MM-dd nên so theo
     * bảng chữ cái cũng là so theo thời gian.
     */
    public static void requireDateOrder(String ngayTruoc, String ngaySau, boolean choPhepTrung,
                                        String truong, int idThongBao) {
        int soSanh = ngaySau.compareTo(ngayTruoc);
        if (soSanh < 0 || (soSanh == 0 && !choPhepTrung)) {
            throw new InputException(truong, idThongBao);
        }
    }
}
