package com.example.nhatrodoan.database;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.nhatrodoan.DuLieuMau;
import com.example.nhatrodoan.models.DayTro;
import com.example.nhatrodoan.models.Phong;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.NhaTroManager;
import com.example.nhatrodoan.utils.SessionManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.List;

/** Thử câu truy vấn dãy, phòng trên SQLite thật của Android. Xóa hết dữ liệu trước mỗi test. */
@RunWith(AndroidJUnit4.class)
public class PhongDaoTest {

    private DuLieuMau mau;
    private DayTroDao dayTroDao;
    private PhongDao phongDao;
    private NhaTroManager manager;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        mau = new DuLieuMau(context);
        mau.clearAll();
        mau.loginAs(TaiKhoan.VAI_TRO_CHU_TRO);
        DatabaseHelper dbHelper = DatabaseHelper.getInstance(context);
        dayTroDao = new DayTroDao(dbHelper);
        phongDao = new PhongDao(dbHelper);
        manager = new NhaTroManager(context);
    }

    @After
    public void tearDown() {
        mau.clearAll();
        SessionManager.getInstance().clear();
    }

    @Test
    public void s8_20PhongCuaCase_dungTrangThai() {
        mau.insertCase();
        assertEquals(20, manager.searchPhong("", null).size());
        assertEquals(18, manager.searchPhong("", Phong.TRANG_THAI_DANG_THUE).size());
        assertEquals("[A05]", getMa(manager.searchPhong("", Phong.TRANG_THAI_TRONG)));
        assertEquals("[A08]", getMa(manager.searchPhong("", Phong.TRANG_THAI_BAO_TRI)));
        assertEquals("[A05]", getMa(manager.searchPhong("A05", null)));
        assertEquals(10, manager.searchPhong("DÃY A", null).size());
        assertEquals(0, manager.searchPhong("%", null).size());
        assertEquals("[Dãy A, Dãy B]", manager.searchDayTro("", null).toString());
    }

    @Test
    public void trangThai_theoHopDong_khongTheoNgayKetThuc() {
        long idDay = mau.insertDay("Dãy A");
        long quaHan = mau.insertPhong(idDay, "A01", 1_800_000);
        long daTra = mau.insertPhong(idDay, "A02", 1_800_000);
        long thueLai = mau.insertPhong(idDay, "A03", 1_800_000);
        mau.insertHopDong(quaHan, "2020-12-31", null);
        mau.insertHopDong(daTra, "2099-12-31", "KHACH_TRA_PHONG");
        mau.insertHopDong(thueLai, "2020-12-31", "KHACH_TRA_PHONG");
        mau.insertHopDong(thueLai, "2099-12-31", null);

        assertEquals(Phong.TRANG_THAI_DANG_THUE, phongDao.getById(quaHan).getTrangThai());
        assertEquals(Phong.TRANG_THAI_TRONG, phongDao.getById(daTra).getTrangThai());
        assertEquals(Phong.TRANG_THAI_DANG_THUE, phongDao.getById(thueLai).getTrangThai());
        phongDao.updateBaoTri(daTra, true);
        assertEquals(Phong.TRANG_THAI_BAO_TRI, phongDao.getById(daTra).getTrangThai());
        assertEquals("Hai hợp đồng vẫn là một dòng phòng", 3, phongDao.getAll().size());
    }

    @Test
    public void s5_dieuKienXoa_demDungTungBang() {
        long idDay = mau.insertDay("Dãy A");
        long coNguoiDaRoi = mau.insertPhong(idDay, "A01", 1_800_000);
        long coSuCo = mau.insertPhong(idDay, "A02", 1_800_000);
        long sach = mau.insertPhong(idDay, "A03", 1_800_000);
        mau.insertNguoiThue(coNguoiDaRoi, "2020-06-30");
        mau.insertSuCo(coSuCo);

        assertTrue(phongDao.hasNguoiThue(coNguoiDaRoi));
        assertFalse(phongDao.hasHopDong(coNguoiDaRoi));
        assertTrue(phongDao.hasSuCo(coSuCo));
        assertFalse(phongDao.hasNguoiThue(sach));
        assertTrue(phongDao.hasPhongInDay(idDay));
        // Lớp chặn cuối: code có quên kiểm thì khóa ngoại vẫn không cho xóa.
        assertThrows(SQLiteConstraintException.class, () -> phongDao.delete(coSuCo));
        assertThrows(SQLiteConstraintException.class, () -> dayTroDao.delete(idDay));

        phongDao.delete(sach);
        assertNull(phongDao.getById(sach));
    }

    /** Sửa giá phòng không đụng tới giá trong hợp đồng, và không ghi nhật ký (FR108.1). */
    @Test
    public void suaPhong_khongDungHopDong_khongGhiNhatKy() {
        long idPhong = mau.insertPhong(mau.insertDay("Dãy A"), "A01", 1_800_000);
        mau.insertHopDong(idPhong, "2099-12-31", null);
        Phong p = manager.getPhong(idPhong);
        p.setGiaNiemYet(1_900_000);
        manager.savePhong(p);
        DayTro d = dayTroDao.getAll().get(0);
        d.setTenDay("Dãy Hoa Mai");
        manager.saveDayTro(d);

        assertEquals(1_900_000, phongDao.getById(idPhong).getGiaNiemYet());
        assertEquals("Dãy Hoa Mai", phongDao.getById(idPhong).getTenDay());
        assertEquals(1, mau.count("HopDong", "giaMoi = 1700000"));
        assertEquals(0, mau.count("NhatKyHoatDong", null));
    }

    private static String getMa(List<Phong> ds) {
        List<String> ma = new ArrayList<>();
        for (Phong p : ds) {
            ma.add(p.getMaPhong());
        }
        return ma.toString();
    }
}
