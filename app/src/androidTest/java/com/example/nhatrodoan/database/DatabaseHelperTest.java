package com.example.nhatrodoan.database;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import android.content.Context;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.nhatrodoan.models.TaiKhoan;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/** Thử CSDL trên SQLite thật của Android. Xóa hết tài khoản trước mỗi test. */
@RunWith(AndroidJUnit4.class)
public class DatabaseHelperTest {

    private DatabaseHelper dbHelper;
    private SQLiteDatabase db;
    private TaiKhoanDao dao;

    @Before
    public void setUp() {
        dbHelper = DatabaseHelper.getInstance(ApplicationProvider.<Context>getApplicationContext());
        db = dbHelper.getWritableDatabase();
        db.delete("TaiKhoan", null, null);
        dao = new TaiKhoanDao(dbHelper);
    }

    @Test
    public void du13Bang_5DichVu_khoaNgoaiDangBat() {
        assertEquals(13, DatabaseUtils.longForQuery(db, "SELECT COUNT(*) FROM sqlite_master "
                + "WHERE type = 'table' AND name NOT LIKE 'sqlite_%' AND name <> 'android_metadata'", null));
        assertEquals(5, DatabaseUtils.longForQuery(db,
                "SELECT COUNT(*) FROM DichVu WHERE donGia IS NULL", null));
        assertEquals(1, DatabaseUtils.longForQuery(db, "PRAGMA foreign_keys", null));
    }

    @Test
    public void taiKhoanDao_ghiRoiDocLai() {
        long id = dao.insert(create("admin1", TaiKhoan.VAI_TRO_ADMIN, null));
        dao.updateMatKhau(id, "bam2", "salt2", true);
        dao.updateVaiTro(id, TaiKhoan.VAI_TRO_CHU_TRO, null);
        dao.updateTrangThai(id, TaiKhoan.TRANG_THAI_KHOA);

        TaiKhoan tk = dao.getByTenDangNhap("admin1");
        assertEquals(id, tk.getId());
        assertEquals("bam2", tk.getMatKhauBam());
        assertEquals("salt2", tk.getSalt());
        assertEquals(true, tk.isPhaiDoiMatKhau());
        assertEquals(TaiKhoan.VAI_TRO_CHU_TRO, tk.getVaiTro());
        assertEquals(TaiKhoan.TRANG_THAI_KHOA, tk.getTrangThai());
        assertNull(tk.getIdNguoiThue());
        assertEquals(0, dao.countAdminHoatDong());
    }

    @Test
    public void duLieuSai_biCsdlTuChoi() {
        dao.insert(create("admin1", TaiKhoan.VAI_TRO_ADMIN, null));
        assertRejected(create("admin1", TaiKhoan.VAI_TRO_CHU_TRO, null));
        assertRejected(create("thue1", TaiKhoan.VAI_TRO_NGUOI_THUE, null));
        assertRejected(create("thue1", TaiKhoan.VAI_TRO_NGUOI_THUE, 999L));
        assertRejected(create("la1", "VAI_TRO_LA", null));
        assertEquals(1, dao.getAll().size());
    }

    @Test
    public void transaction_loiGiuaChung_huyHet() {
        assertThrows(IllegalStateException.class, () -> dbHelper.runInTransaction(() -> {
            dao.insert(create("admin1", TaiKhoan.VAI_TRO_ADMIN, null));
            throw new IllegalStateException("Giả lập lỗi");
        }));
        assertEquals(0, dao.getAll().size());
    }

    private void assertRejected(TaiKhoan tk) {
        assertThrows(SQLiteConstraintException.class, () -> dao.insert(tk));
    }

    private static TaiKhoan create(String ten, String vaiTro, Long idNguoiThue) {
        TaiKhoan tk = new TaiKhoan();
        tk.setTenDangNhap(ten);
        tk.setMatKhauBam("bam");
        tk.setSalt("salt");
        tk.setVaiTro(vaiTro);
        tk.setTrangThai(TaiKhoan.TRANG_THAI_HOAT_DONG);
        tk.setIdNguoiThue(idNguoiThue);
        return tk;
    }
}
