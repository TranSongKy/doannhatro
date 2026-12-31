package com.example.nhatrodoan.utils;

import com.example.nhatrodoan.models.TaiKhoan;

/**
 * Giữ tài khoản đang đăng nhập và kiểm vai trò. Phiên chỉ nằm trong bộ nhớ,
 * không ghi ra tệp, nên tiến trình bị đóng là mất phiên (FR02.5).
 */
public class SessionManager {

    private static final SessionManager INSTANCE = new SessionManager();

    /** volatile: luồng nền vừa đổi phiên thì luồng giao diện thấy ngay giá trị mới. */
    private volatile TaiKhoan current;

    /** Chỉ dành cho unit test. Ứng dụng luôn dùng getInstance() để có đúng một phiên. */
    SessionManager() {
    }

    public static SessionManager getInstance() {
        return INSTANCE;
    }

    public void setCurrent(TaiKhoan tk) {
        current = tk;
    }

    public boolean isLoggedIn() {
        return current != null;
    }

    /** Trả về null khi chưa đăng nhập. */
    public TaiKhoan getCurrent() {
        return current;
    }

    /** Mã người thuê của phiên. Dữ liệu người thuê luôn lọc theo mã này (FR100.2). */
    public long getIdNguoiThue() {
        TaiKhoan tk = current;
        if (tk == null || tk.getIdNguoiThue() == null) {
            throw new SecurityException("Phiên hiện tại không gắn với người thuê");
        }
        return tk.getIdNguoiThue();
    }

    /**
     * Chặn quyền ở tầng xử lý (NFR14). Hàm nào của Manager cũng gọi hàm này đầu tiên.
     *
     * @param vaiTro các vai trò được phép, truyền một hoặc nhiều đều được
     */
    public void requireRole(String... vaiTro) {
        TaiKhoan tk = current;
        if (tk == null) {
            throw new SecurityException("Chưa đăng nhập");
        }
        if (tk.isPhaiDoiMatKhau()) {
            throw new SecurityException("Phải đổi mật khẩu tạm trước");
        }
        for (String duocPhep : vaiTro) {
            if (duocPhep.equals(tk.getVaiTro())) {
                return;
            }
        }
        throw new SecurityException("Vai trò " + tk.getVaiTro() + " không có quyền");
    }

    public void clear() {
        current = null;
    }
}
