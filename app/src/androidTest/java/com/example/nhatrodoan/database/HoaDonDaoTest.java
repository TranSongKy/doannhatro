package com.example.nhatrodoan.database;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.nhatrodoan.DuLieuMau;
import com.example.nhatrodoan.models.ChiTietHoaDon;
import com.example.nhatrodoan.models.HoaDon;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.SessionManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

/**
 * Bảng HoaDon, ChiTietHoaDon trên SQLite thật.
 * CẢNH BÁO: mỗi test xóa hết dữ liệu trong ứng dụng. Mọi số ở đây là DỮ LIỆU MẪU.
 */
@RunWith(AndroidJUnit4.class)
public class HoaDonDaoTest {

    private final Context context = ApplicationProvider.getApplicationContext();
    private final DuLieuMau mau = new DuLieuMau(context);
    private final HoaDonDao dao = new HoaDonDao(DatabaseHelper.getInstance(context));
    private long idB01;
    private long idB02;

    @Before
    public void setUp() {
        mau.clearAll();
        mau.loginAs(TaiKhoan.VAI_TRO_CHU_TRO);
        long day = mau.insertDay("Dãy B");
        idB01 = mau.insertHopDongTuThang(mau.insertPhong(day, "B01", 2_200_000), "2026-11");
        idB02 = mau.insertHopDongTuThang(mau.insertPhong(day, "B02", 2_200_000), "2026-11");
    }

    @After
    public void tearDown() {
        mau.clearAll();
        SessionManager.getInstance().clear();
    }

    @Test
    public void themRoiDoc_duCotVaKhoan_nhanPhongDungTruoc_cuDungTruoc() {
        long thang12 = dao.insert(create(idB01, "2026-12"));
        dao.insert(create(idB02, "2026-11"));
        dao.insert(create(idB01, "2026-11"));
        dao.insert(createNhanPhong(idB01));
        mau.insertThanhToan(thang12, 1_000_000);
        mau.insertThanhToan(thang12, 500_000);

        List<HoaDon> ds = dao.getByHopDong(idB01);
        assertEquals(3, ds.size());
        assertNull(ds.get(0).getKy());
        assertEquals("2026-11", ds.get(1).getKy());
        assertEquals(0, ds.get(1).getDaThu());
        HoaDon hd = ds.get(2);
        assertEquals(thang12, hd.getId());
        assertEquals(1_500_000, hd.getDaThu());
        assertEquals("2027-01-01", hd.getNgayLap());
        assertEquals(Long.valueOf(2_200_000), hd.getGiaThueDaDung());
        assertNull(hd.getTienPhongNgayConLai());
        assertEquals(3, hd.getDsChiTiet().size());
        ChiTietHoaDon phong = hd.getChiTiet(ChiTietHoaDon.LOAI_TIEN_PHONG);
        assertEquals(2_200_000, phong.getThanhTien());
        assertNull(phong.getDonGia());
        ChiTietHoaDon dien = hd.getChiTiet(ChiTietHoaDon.LOAI_DIEN);
        assertEquals(Integer.valueOf(1250), dien.getChiSoCu());
        assertEquals(Integer.valueOf(1342), dien.getChiSoMoi());
        assertEquals(Long.valueOf(2091), dien.getDonGia());
        assertNull(dien.getSoLuong());
        assertEquals(Integer.valueOf(2), hd.getChiTiet(ChiTietHoaDon.LOAI_GUI_XE).getSoLuong());

        List<HoaDon> tatCa = dao.getAll();
        assertEquals(4, tatCa.size());
        assertEquals("Khoản gắn đúng hóa đơn", 1, tatCa.get(0).getDsChiTiet().size());
        assertEquals(3, tatCa.get(3).getDsChiTiet().size());
    }

    @Test
    public void suaKhoan_khongThemDong_khongDungHoaDonKhac() {
        long id = dao.insert(create(idB01, "2026-11"));
        long khac = dao.insert(create(idB02, "2026-11"));
        HoaDon hd = dao.getById(id);
        hd.getChiTiet(ChiTietHoaDon.LOAI_DIEN).setChiSoMoi(1350);
        hd.getChiTiet(ChiTietHoaDon.LOAI_DIEN).setThanhTien(209_100);
        dao.update(hd);
        assertEquals(209_100, dao.getById(id).getChiTiet(ChiTietHoaDon.LOAI_DIEN).getThanhTien());
        assertEquals(192_372, dao.getById(khac).getChiTiet(ChiTietHoaDon.LOAI_DIEN).getThanhTien());
        assertEquals(6, mau.count("ChiTietHoaDon", null));
    }

    @Test
    public void xoa_matLuonKhoan_coThanhToanThiKhoaNgoaiChan() {
        long id = dao.insert(create(idB01, "2026-11"));
        mau.insertThanhToan(id, 1);
        assertThrows(SQLiteConstraintException.class, () -> dao.delete(id));
        long khongThu = dao.insert(create(idB02, "2026-11"));
        dao.delete(khongThu);
        assertNull(dao.getById(khongThu));
        assertEquals("Còn đúng 3 khoản của hóa đơn kia", 3, mau.count("ChiTietHoaDon", null));
    }

    /** FR40.2, FR49: CSDL là lớp chặn cuối, dù Manager có sót. */
    @Test
    public void trungKy_trungNhanPhong_saiCot_csdlChan() {
        dao.insert(create(idB01, "2026-11"));
        dao.insert(createNhanPhong(idB01));
        assertBiChan(create(idB01, "2026-11"));
        assertBiChan(createNhanPhong(idB01));
        HoaDon thieuKy = create(idB01, null);
        assertBiChan(thieuKy);
        HoaDon amTien = create(idB02, "2026-11");
        amTien.getChiTiet(ChiTietHoaDon.LOAI_TIEN_PHONG).setThanhTien(-1);
        assertBiChan(amTien);
        HoaDon thieuDonGia = create(idB02, "2026-12");
        thieuDonGia.getChiTiet(ChiTietHoaDon.LOAI_DIEN).setDonGia(null);
        assertBiChan(thieuDonGia);
    }

    private void assertBiChan(HoaDon hd) {
        assertThrows(SQLiteConstraintException.class, () -> dao.insert(hd));
    }

    private static HoaDon createNhanPhong(long idHopDong) {
        HoaDon hd = new HoaDon();
        hd.setIdHopDong(idHopDong);
        hd.setLoaiHoaDon(HoaDon.LOAI_NHAN_PHONG);
        hd.setNgayLap("2026-11-01");
        hd.setGiaThueDaDung(2_200_000L);
        hd.getDsChiTiet().add(new ChiTietHoaDon(ChiTietHoaDon.LOAI_TIEN_PHONG, 2_200_000));
        return hd;
    }

    private static HoaDon create(long idHopDong, String ky) {
        HoaDon hd = createNhanPhong(idHopDong);
        hd.setLoaiHoaDon(HoaDon.LOAI_THEO_KY);
        hd.setKy(ky);
        hd.setNgayLap("2027-01-01");
        ChiTietHoaDon dien = new ChiTietHoaDon(ChiTietHoaDon.LOAI_DIEN, 192_372);
        dien.setChiSoCu(1250);
        dien.setChiSoMoi(1342);
        dien.setDonGia(2091L);
        hd.getDsChiTiet().add(dien);
        ChiTietHoaDon xe = new ChiTietHoaDon(ChiTietHoaDon.LOAI_GUI_XE, 100_000);
        xe.setSoLuong(2);
        xe.setDonGia(50_000L);
        hd.getDsChiTiet().add(xe);
        return hd;
    }
}
