package com.example.nhatrodoan.utils;

import static com.example.nhatrodoan.models.TaiKhoan.VAI_TRO_ADMIN;
import static com.example.nhatrodoan.models.TaiKhoan.VAI_TRO_CHU_TRO;
import static com.example.nhatrodoan.models.TaiKhoan.VAI_TRO_NGUOI_THUE;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;

import com.example.nhatrodoan.models.TaiKhoan;

import org.junit.Test;

public class SessionManagerTest {

    private final SessionManager session = new SessionManager();

    @Test
    public void requireRole_dungVaiTro_choQua() {
        session.setCurrent(create(VAI_TRO_CHU_TRO));
        session.requireRole(VAI_TRO_CHU_TRO);
        session.requireRole(VAI_TRO_ADMIN, VAI_TRO_CHU_TRO);
    }

    /** Một phần P6: Admin gọi chức năng của chủ trọ (ví dụ lập hóa đơn) thì bị từ chối. */
    @Test
    public void requireRole_saiVaiTro_tuChoi() {
        session.setCurrent(create(VAI_TRO_ADMIN));
        assertThrows(SecurityException.class, () -> session.requireRole(VAI_TRO_CHU_TRO));
    }

    @Test
    public void requireRole_chuaDangNhap_tuChoi() {
        assertThrows(SecurityException.class, () -> session.requireRole(VAI_TRO_ADMIN));
    }

    @Test
    public void requireRole_matKhauTam_tuChoiDuDungVaiTro() {
        TaiKhoan tk = create(VAI_TRO_CHU_TRO);
        tk.setPhaiDoiMatKhau(true);
        session.setCurrent(tk);
        assertThrows(SecurityException.class, () -> session.requireRole(VAI_TRO_CHU_TRO));
    }

    @Test
    public void getIdNguoiThue_chiCoKhiGanNguoiThue() {
        assertThrows(SecurityException.class, session::getIdNguoiThue);
        session.setCurrent(create(VAI_TRO_CHU_TRO));
        assertThrows(SecurityException.class, session::getIdNguoiThue);
        TaiKhoan thue = create(VAI_TRO_NGUOI_THUE);
        thue.setIdNguoiThue(7L);
        session.setCurrent(thue);
        assertEquals(7L, session.getIdNguoiThue());
    }

    @Test
    public void clear_ketThucPhien() {
        session.setCurrent(create(VAI_TRO_ADMIN));
        session.clear();
        assertFalse(session.isLoggedIn());
        assertThrows(SecurityException.class, () -> session.requireRole(VAI_TRO_ADMIN));
    }

    private static TaiKhoan create(String vaiTro) {
        TaiKhoan tk = new TaiKhoan();
        tk.setVaiTro(vaiTro);
        return tk;
    }
}
