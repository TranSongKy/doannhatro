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
import com.example.nhatrodoan.models.ChiSoDienNuoc;
import com.example.nhatrodoan.models.HopDong;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

/**
 * Bảng ChiSoDienNuoc, CauHinh trên SQLite thật.
 * CẢNH BÁO: mỗi test xóa hết dữ liệu trong ứng dụng. Mọi số ở đây là DỮ LIỆU MẪU.
 */
@RunWith(AndroidJUnit4.class)
public class ChiSoDienNuocDaoTest {

    private final Context context = ApplicationProvider.getApplicationContext();
    private final DuLieuMau mau = new DuLieuMau(context);
    private final DatabaseHelper db = DatabaseHelper.getInstance(context);
    private final ChiSoDienNuocDao dao = new ChiSoDienNuocDao(db);
    private long idB01;
    private long idB02;

    @Before
    public void setUp() {
        mau.clearAll();
        long day = mau.insertDay("Dãy B");
        idB01 = mau.insertHopDongTuThang(mau.insertPhong(day, "B01", 2_200_000), "2026-11");
        idB02 = mau.insertHopDongTuThang(mau.insertPhong(day, "B02", 2_200_000), "2026-11");
    }

    @After
    public void tearDown() {
        mau.clearAll();
    }

    @Test
    public void themSuaDoc_dungHopDongVaKy_kyCuDungTruoc() {
        dao.insert(create(idB02, "2026-11", 500, 50));
        dao.insert(create(idB01, "2026-12", 1400, 325));
        long id = dao.insert(create(idB01, "2026-11", 1342, 318));
        dao.update(create(idB01, "2026-11", 1340, 317));

        List<ChiSoDienNuoc> ds = dao.getByHopDong(idB01);
        assertEquals(2, ds.size());
        assertEquals("2026-11", ds.get(0).getKy());
        assertEquals(id, ds.get(0).getId());
        assertEquals(1340, ds.get(0).getChiSoDienMoi());
        assertEquals(317, ds.get(0).getChiSoNuocMoi());
        assertEquals("Kỳ khác không bị sửa lây", 1400, ds.get(1).getChiSoDienMoi());
        assertEquals("Hợp đồng khác không bị sửa lây", 500, dao.getByHopDong(idB02).get(0).getChiSoDienMoi());
        assertEquals(3, dao.getAll().size());
    }

    @Test
    public void csdlTuChanTrungKyVaSoAm_xoaHopDongThiChiSoMatTheo() {
        dao.insert(create(idB01, "2026-11", 1342, 318));
        assertThrows(SQLiteConstraintException.class, () -> dao.insert(create(idB01, "2026-11", 1400, 320)));
        assertThrows(SQLiteConstraintException.class, () -> dao.insert(create(idB01, "2026-12", -1, 320)));
        new HopDongDao(db).delete(idB01);
        assertTrue(dao.getAll().isEmpty());
    }

    @Test
    public void suaChiSoBanDau_chiDoiHaiCotDo() {
        HopDongDao hopDongDao = new HopDongDao(db);
        hopDongDao.updateChiSoBanDau(idB01, 1350, 311);
        HopDong h = hopDongDao.getById(idB01);
        assertEquals(1350, h.getChiSoDienBanDau());
        assertEquals(311, h.getChiSoNuocBanDau());
        assertEquals("2026-11-01", h.getNgayBatDau());
        assertEquals(1250, hopDongDao.getById(idB02).getChiSoDienBanDau());
    }

    @Test
    public void cauHinh_chuaLuuThiNull_luuRoiDocDuocNgayChot() {
        CauHinhDao cauHinhDao = new CauHinhDao(db);
        assertNull(cauHinhDao.get());
        mau.insertCauHinh(28);
        assertEquals(28, cauHinhDao.get().getNgayChotMacDinh());
    }

    private static ChiSoDienNuoc create(long idHopDong, String ky, int dien, int nuoc) {
        ChiSoDienNuoc c = new ChiSoDienNuoc();
        c.setIdHopDong(idHopDong);
        c.setKy(ky);
        c.setChiSoDienMoi(dien);
        c.setChiSoNuocMoi(nuoc);
        return c;
    }
}
