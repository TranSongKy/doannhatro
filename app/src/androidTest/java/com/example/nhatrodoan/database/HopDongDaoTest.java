package com.example.nhatrodoan.database;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.nhatrodoan.DuLieuMau;
import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.HopDong;
import com.example.nhatrodoan.models.NguoiThue;
import com.example.nhatrodoan.models.Phong;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.HopDongManager;
import com.example.nhatrodoan.utils.NhaTroManager;
import com.example.nhatrodoan.utils.SessionManager;
import com.example.nhatrodoan.utils.StateException;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.function.ThrowingRunnable;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * HopDongDao và các luật chặn xóa chạy trên SQLite thật, hợp đồng do chính app lập.
 * CẢNH BÁO: mỗi test xóa hết dữ liệu trong ứng dụng. Dữ liệu ở đây là DỮ LIỆU MẪU.
 */
@RunWith(AndroidJUnit4.class)
public class HopDongDaoTest {

    private final Context context = ApplicationProvider.getApplicationContext();
    private final DuLieuMau mau = new DuLieuMau(context);
    private final HopDongDao dao = new HopDongDao(DatabaseHelper.getInstance(context));
    private final HopDongManager manager = new HopDongManager(context);
    private final NhaTroManager nhaTroManager = new NhaTroManager(context);
    private long idA01;
    private long idA02;

    @Before
    public void setUp() {
        mau.clearAll();
        mau.loginAs(TaiKhoan.VAI_TRO_CHU_TRO);
        long idDay = mau.insertDay("Dãy A");
        idA01 = mau.insertPhong(idDay, "A01", 1_800_000);
        idA02 = mau.insertPhong(idDay, "A02", 1_800_000);
    }

    @After
    public void tearDown() {
        mau.clearAll();
        SessionManager.getInstance().clear();
    }

    @Test
    public void insert_docLaiDuMoiCot_cotChuaCoLaNull() {
        long idNguoi = mau.insertNguoiThue(idA01, "Mẫu An", "1", null);
        manager.insert(create(idA01, idNguoi), null);
        HopDong h = dao.getByPhong(idA01).get(0);
        assertEquals("A01", h.getMaPhong());
        assertEquals("Mẫu An", h.getTenNguoiDaiDien());
        assertEquals("2026-01-05", h.getNgayBatDau());
        assertEquals("2099-01-05", h.getNgayKetThuc());
        assertEquals(HopDong.CACH_THU_TRA_TRUOC, h.getCachThu());
        assertEquals(1_000_000, h.getTienCoc());
        assertEquals(2, h.getSoXe());
        assertEquals(1250, h.getChiSoDienBanDau());
        assertEquals(310, h.getChiSoNuocBanDau());
        assertEquals(1_900_000, h.getGiaMoi());
        assertNull(h.getGiaTruoc());
        assertNull(h.getThangApDung());
        assertNull(h.getNgayTraPhong());
        assertNull(h.getLyDoKetThuc());
        assertEquals(1, mau.count("NhatKyHoatDong", "hanhDong = 'Lập hợp đồng' AND doiTuong = 'Phòng A01'"));
    }

    @Test
    public void update_chiDoiCotDuocSua() {
        long id = mau.insertHopDong(idA01, "2099-12-31", null);
        HopDong h = dao.getById(id);
        h.setNgayKetThuc("2100-12-31");
        h.setSoXe(3);
        h.setGiaTruoc(1_700_000L);
        h.setGiaMoi(1_900_000);
        h.setThangApDung("2027-03");
        // Ba thứ dưới đây cố tình đổi, DAO phải bỏ qua.
        h.setCachThu(HopDong.CACH_THU_TRA_TRUOC);
        h.setNgayBatDau("2021-01-01");
        h.setTienCoc(5);
        dao.update(h);

        HopDong sau = dao.getById(id);
        assertEquals("2100-12-31", sau.getNgayKetThuc());
        assertEquals(3, sau.getSoXe());
        assertEquals(Long.valueOf(1_700_000), sau.getGiaTruoc());
        assertEquals(1_900_000, sau.getGiaMoi());
        assertEquals("2027-03", sau.getThangApDung());
        assertEquals("FR21.3", HopDong.CACH_THU_TRA_SAU, sau.getCachThu());
        assertEquals("2020-01-01", sau.getNgayBatDau());
        assertEquals(0, sau.getTienCoc());
    }

    @Test
    public void getAll_conHieuLucTheoNgayHet_daKetThucXepSau() {
        long ketThucCu = mau.insertHopDong(idA01, "2024-12-31", HopDong.LY_DO_KHACH_TRA_PHONG);
        long ketThucMoi = mau.insertHopDong(idA01, "2025-12-31", HopDong.LY_DO_DOI_CACH_THU);
        long conHan = mau.insertHopDong(idA01, "2099-12-31", null);
        long hetHan = mau.insertHopDong(idA02, "2026-12-01", null);
        assertEquals(Arrays.asList(hetHan, conHan, ketThucMoi, ketThucCu), getId(dao.getAll()));
        assertEquals(Arrays.asList(conHan, ketThucMoi, ketThucCu), getId(dao.getByPhong(idA01)));
    }

    @Test
    public void getDangOByPhong_boNguoiDaRoiVaNguoiPhongKhac() {
        mau.insertNguoiThue(idA01, "Mẫu Bình", "1", null);
        mau.insertNguoiThue(idA01, "Mẫu An", "2", null);
        mau.insertNguoiThue(idA01, "Mẫu Đã Rời", "3", "2026-01-01");
        mau.insertNguoiThue(idA02, "Mẫu Phòng Khác", "4", null);
        List<NguoiThue> ds = manager.getNguoiDangO(idA01);
        assertEquals(2, ds.size());
        assertEquals("Mẫu An", ds.get(0).getHoTen());
        assertEquals("Mẫu Bình", ds.get(1).getHoTen());
    }

    /** Khi có hợp đồng thì không xóa phòng, không xóa người đại diện, không ghi ngày rời, không chuyển phòng. */
    @Test
    public void coHopDongDoAppLap_moiLuatChanCuaMd02Md03DeuChay() {
        long idNguoi = mau.insertNguoiThue(idA01, "Mẫu An", "1", null);
        manager.insert(create(idA01, idNguoi), null);
        assertEquals(Phong.TRANG_THAI_DANG_THUE, nhaTroManager.getPhong(idA01).getTrangThai());

        assertBiChan(R.string.loi_xoa_phong_co_hop_dong, () -> nhaTroManager.deletePhong(idA01));
        assertBiChan(R.string.loi_bao_tri_dang_thue, () -> nhaTroManager.updateBaoTri(idA01, true));
        assertBiChan(R.string.loi_xoa_nguoi_thue_co_hop_dong, () -> nhaTroManager.deleteNguoiThue(idNguoi));
        NguoiThue roi = nhaTroManager.getNguoiThue(idNguoi);
        roi.setNgayRoi("2026-12-31");
        assertBiChan(R.string.loi_roi_khi_dang_dung_ten, () -> nhaTroManager.saveNguoiThue(roi));
        NguoiThue chuyen = nhaTroManager.getNguoiThue(idNguoi);
        chuyen.setIdPhong(idA02);
        assertBiChan(R.string.loi_chuyen_phong_khi_dang_dung_ten, () -> nhaTroManager.saveNguoiThue(chuyen));

        // Xóa hợp đồng nhập sai thì các khóa trên được gỡ.
        manager.delete(dao.getByPhong(idA01).get(0).getId());
        assertEquals(Phong.TRANG_THAI_TRONG, nhaTroManager.getPhong(idA01).getTrangThai());
        nhaTroManager.saveNguoiThue(roi);
        nhaTroManager.deleteNguoiThue(idNguoi);
        nhaTroManager.deletePhong(idA01);
        assertEquals(0, mau.count("Phong", "maPhong = 'A01'"));
    }

    /** FR30.1: đã có hóa đơn theo tháng thì không xóa, cũng không có dòng nhật ký nào. */
    @Test
    public void xoaHopDongDaCoHoaDon_biChan_khongGhiNhatKy() {
        long id = mau.insertHopDong(idA01, "2099-12-31", null);
        mau.insertHoaDon(id);
        assertBiChan(R.string.loi_xoa_hop_dong_co_hoa_don, () -> manager.delete(id));
        assertThrows("Khóa ngoại cũng chặn", SQLiteConstraintException.class, () -> dao.delete(id));
        assertEquals(1, mau.count("HopDong", null));
        assertEquals(0, mau.count("NhatKyHoatDong", null));
    }

    @Test
    public void haiHopDongConHieuLucMotPhong_csdlChan() {
        mau.insertHopDong(idA01, "2099-12-31", null);
        assertThrows(SQLiteConstraintException.class, () -> mau.insertHopDong(idA01, "2099-12-31", null));
    }

    private static void assertBiChan(int idThongBao, ThrowingRunnable viec) {
        assertEquals(idThongBao, assertThrows(StateException.class, viec).getIdThongBao());
    }

    private static List<Long> getId(List<HopDong> ds) {
        List<Long> cacId = new ArrayList<>();
        for (HopDong h : ds) {
            cacId.add(h.getId());
        }
        return cacId;
    }

    private static HopDong create(long idPhong, long idNguoi) {
        HopDong h = new HopDong();
        h.setIdPhong(idPhong);
        h.setIdNguoiDaiDien(idNguoi);
        h.setNgayBatDau("2026-01-05");
        h.setNgayKetThuc("2099-01-05");
        h.setGiaMoi(1_900_000);
        h.setCachThu(HopDong.CACH_THU_TRA_TRUOC);
        h.setTienCoc(1_000_000);
        h.setSoXe(2);
        h.setChiSoDienBanDau(1250);
        h.setChiSoNuocBanDau(310);
        return h;
    }
}
