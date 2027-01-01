package com.example.nhatrodoan.database;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.nhatrodoan.DuLieuMau;
import com.example.nhatrodoan.models.DichVu;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

/**
 * Chạy DichVuDao trên SQLite thật của máy ảo.
 * CẢNH BÁO: mỗi test xóa hết dữ liệu trong ứng dụng. Đơn giá ở đây là DỮ LIỆU MẪU.
 */
@RunWith(AndroidJUnit4.class)
public class DichVuDaoTest {

    private final Context context = ApplicationProvider.getApplicationContext();
    private final DatabaseHelper dbHelper = DatabaseHelper.getInstance(context);
    private final DichVuDao dao = new DichVuDao(dbHelper);
    private final DuLieuMau mau = new DuLieuMau(context);

    @Before
    public void setUp() {
        mau.clearAll();
    }

    @After
    public void tearDown() {
        mau.clearAll();
    }

    @Test
    public void coSan5Dong_dungThuTu_giaTrongLaNull_gia0KhacTrong() {
        List<DichVu> ds = dao.getAll();
        String[] thuTu = {DichVu.LOAI_DIEN, DichVu.LOAI_NUOC, DichVu.LOAI_INTERNET,
                DichVu.LOAI_RAC, DichVu.LOAI_GUI_XE};
        assertEquals(thuTu.length, ds.size());
        for (int i = 0; i < thuTu.length; i++) {
            assertEquals(thuTu[i], ds.get(i).getLoaiDichVu());
            assertNull(ds.get(i).getDonGia());
        }
        dao.update(new DichVu(DichVu.LOAI_RAC, 0L));
        assertEquals(0L, (long) dao.getAll().get(3).getDonGia());
        assertNull("Chỉ đổi đúng một dòng", dao.getAll().get(2).getDonGia());
    }

    @Test
    public void loiGiuaChung_khongGiaNaoDoi() {
        dao.update(new DichVu(DichVu.LOAI_DIEN, 2091L));
        assertThrows(SQLiteConstraintException.class, () -> dbHelper.runInTransaction(() -> {
            dao.update(new DichVu(DichVu.LOAI_DIEN, 3000L));
            dao.update(new DichVu(DichVu.LOAI_NUOC, -1L));
        }));
        assertEquals(2091L, (long) dao.getAll().get(0).getDonGia());
    }
}
