package com.example.nhatrodoan.database;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.nhatrodoan.DuLieuMau;
import com.example.nhatrodoan.models.ThanhToan;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

/**
 * Bảng ThanhToan trên SQLite thật.
 * CẢNH BÁO: mỗi test xóa hết dữ liệu trong ứng dụng. Mọi số ở đây là DỮ LIỆU MẪU.
 */
@RunWith(AndroidJUnit4.class)
public class ThanhToanDaoTest {

    private final Context context = ApplicationProvider.getApplicationContext();
    private final DuLieuMau mau = new DuLieuMau(context);
    private final ThanhToanDao dao = new ThanhToanDao(DatabaseHelper.getInstance(context));
    private final HoaDonDao hoaDonDao = new HoaDonDao(DatabaseHelper.getInstance(context));
    private long idB01;
    private long idB02;

    @Before
    public void setUp() {
        mau.clearAll();
        long day = mau.insertDay("Dãy B");
        idB01 = addHoaDonNhanPhong(mau.insertHopDongTuThang(mau.insertPhong(day, "B01", 1), "2026-11"));
        idB02 = addHoaDonNhanPhong(mau.insertHopDongTuThang(mau.insertPhong(day, "B02", 1), "2026-11"));
    }

    @After
    public void tearDown() {
        mau.clearAll();
    }

    @Test
    public void themRoiDoc_duCot_moiDungTruoc_khongLanHoaDonKhac() {
        insert(idB01, 300_000, "2026-12-05", ThanhToan.HINH_THUC_TIEN_MAT);
        insert(idB01, 100_000, "2026-12-07", ThanhToan.HINH_THUC_CHUYEN_KHOAN);
        insert(idB01, 200_000, "2026-12-05", ThanhToan.HINH_THUC_TIEN_MAT);
        insert(idB02, 999_000, "2026-12-09", ThanhToan.HINH_THUC_TIEN_MAT);

        List<ThanhToan> ds = dao.getByHoaDon(idB01);
        assertEquals(3, ds.size());
        assertEquals(100_000, ds.get(0).getSoTien());
        assertEquals("2026-12-07", ds.get(0).getNgayTra());
        assertEquals(ThanhToan.HINH_THUC_CHUYEN_KHOAN, ds.get(0).getHinhThuc());
        assertEquals(idB01, ds.get(0).getIdHoaDon());
        assertEquals("Cùng ngày thì ghi sau đứng trước", 200_000, ds.get(1).getSoTien());
        assertEquals(300_000, dao.getById(ds.get(2).getId()).getSoTien());
        assertEquals("HoaDonDao cộng đúng của từng hóa đơn", 600_000, hoaDonDao.getById(idB01).getDaThu());
        assertEquals(999_000, hoaDonDao.getById(idB02).getDaThu());
    }

    @Test
    public void xoaMotLan_lanKhacConNguyen() {
        insert(idB01, 300_000, "2026-12-05", ThanhToan.HINH_THUC_TIEN_MAT);
        insert(idB01, 100_000, "2026-12-07", ThanhToan.HINH_THUC_TIEN_MAT);
        long id = dao.getByHoaDon(idB01).get(0).getId();
        dao.delete(id);
        assertNull(dao.getById(id));
        assertEquals(1, dao.getByHoaDon(idB01).size());
        assertEquals(300_000, hoaDonDao.getById(idB01).getDaThu());
    }

    /** CSDL là lớp chặn cuối, dù Manager có sót. */
    @Test
    public void saiCot_csdlChan() {
        assertBiChan(idB01, 0, "2026-12-05", ThanhToan.HINH_THUC_TIEN_MAT);
        assertBiChan(idB01, 1, null, ThanhToan.HINH_THUC_TIEN_MAT);
        assertBiChan(idB01, 1, "2026-12-05", "THE");
        assertBiChan(999_999, 1, "2026-12-05", ThanhToan.HINH_THUC_TIEN_MAT);
        assertTrue(dao.getByHoaDon(idB01).isEmpty());
    }

    private long addHoaDonNhanPhong(long idHopDong) {
        mau.insertHoaDonNhanPhong(idHopDong, 2_200_000);
        return mau.getIdHoaDonNhanPhong(idHopDong);
    }

    private void assertBiChan(long idHoaDon, long soTien, String ngayTra, String hinhThuc) {
        assertThrows(SQLiteConstraintException.class, () -> insert(idHoaDon, soTien, ngayTra, hinhThuc));
    }

    private void insert(long idHoaDon, long soTien, String ngayTra, String hinhThuc) {
        ThanhToan tt = new ThanhToan();
        tt.setIdHoaDon(idHoaDon);
        tt.setSoTien(soTien);
        tt.setNgayTra(ngayTra);
        tt.setHinhThuc(hinhThuc);
        dao.insert(tt);
    }
}
