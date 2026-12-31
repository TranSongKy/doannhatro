package com.example.nhatrodoan.utils;

import com.example.nhatrodoan.database.NhatKyHoatDongDao;
import com.example.nhatrodoan.models.NhatKyHoatDong;
import com.example.nhatrodoan.models.TaiKhoan;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Ghi nhật ký hoạt động (FR108). Không bao giờ truyền mật khẩu hay số tiền vào đây. */
public class NhatKyLogger {

    private final NhatKyHoatDongDao nhatKyDao;
    private final SessionManager session;

    public NhatKyLogger(NhatKyHoatDongDao nhatKyDao, SessionManager session) {
        this.nhatKyDao = nhatKyDao;
        this.session = session;
    }

    /** Ghi dưới tên người đang đăng nhập. */
    public void log(String hanhDong, String doiTuong) {
        TaiKhoan tk = session.getCurrent();
        if (tk == null) {
            throw new SecurityException("Chưa đăng nhập");
        }
        logAs(tk.getTenDangNhap(), tk.getVaiTro(), hanhDong, doiTuong);
    }

    /** Ghi dưới tên chỉ định, dùng khi chưa có phiên. */
    public void logAs(String ten, String vaiTro, String hanhDong, String doiTuong) {
        NhatKyHoatDong nk = new NhatKyHoatDong();
        nk.setTenDangNhap(ten);
        nk.setVaiTro(vaiTro);
        nk.setHanhDong(hanhDong);
        nk.setDoiTuong(doiTuong);
        // Locale.US để luôn ra chữ số 0-9, dù máy đang đặt ngôn ngữ nào.
        nk.setThoiDiem(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date()));
        nhatKyDao.insert(nk);
    }
}
