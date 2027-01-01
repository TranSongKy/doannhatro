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
import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.NguoiThue;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.utils.NhaTroManager;
import com.example.nhatrodoan.utils.SessionManager;
import com.example.nhatrodoan.utils.StateException;
import com.example.nhatrodoan.utils.TaiKhoanManager;
import com.example.nhatrodoan.utils.UiText;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.List;

/** Thử câu truy vấn người thuê trên SQLite thật của Android. Xóa hết dữ liệu trước mỗi test. */
@RunWith(AndroidJUnit4.class)
public class NguoiThueDaoTest {

    private final Context context = ApplicationProvider.getApplicationContext();
    private final DuLieuMau mau = new DuLieuMau(context);
    private final NguoiThueDao dao = new NguoiThueDao(DatabaseHelper.getInstance(context));
    private final NhaTroManager manager = new NhaTroManager(context);
    private long idB01;
    private long idB02;

    @Before
    public void setUp() {
        mau.clearAll();
        mau.loginAs(TaiKhoan.VAI_TRO_CHU_TRO);
        long idDay = mau.insertDay("Dãy B");
        idB01 = mau.insertPhong(idDay, "B01", 2_200_000);
        idB02 = mau.insertPhong(idDay, "B02", 2_200_000);
    }

    @After
    public void tearDown() {
        mau.clearAll();
        SessionManager.getInstance().clear();
    }

    @Test
    public void s9_dangOTruoc_daRoiSau_moiNhomXepTheoPhong() {
        mau.insertNguoiThue(idB02, "Mẫu An", "0900000001", null);
        mau.insertNguoiThue(idB01, "Mẫu Bình", "0900000002", "2020-06-30");
        mau.insertNguoiThue(idB01, "Mẫu Chi", "0900000003", null);

        assertEquals("[Mẫu Chi, Mẫu An, Mẫu Bình]", getTen(manager.searchNguoiThue("")));
        assertEquals("[Mẫu Chi, Mẫu Bình]", getTen(manager.searchNguoiThue("B01")));
        assertEquals("[Mẫu Chi]", getTen(manager.searchNguoiThue("0900000003")));
        assertEquals("[Mẫu Chi]", getTen(manager.searchNguoiThue("MẪU CHI")));
    }

    @Test
    public void luu_suaDuMoiCot_boDuocNgayRoi_khongGhiNhatKy() {
        NguoiThue n = new NguoiThue();
        n.setIdPhong(idB01);
        n.setHoTen("Mẫu An");
        n.setSoDienThoai("0900000001");
        n.setSoGiayTo("MAU-1");
        n.setNgayVao("2026-01-01");
        manager.saveNguoiThue(n);
        NguoiThue luu = dao.getAll().get(0);
        assertNull(luu.getNgayRoi());
        assertEquals("MAU-1", luu.getSoGiayTo());

        luu.setIdPhong(idB02);
        luu.setNgayRoi("2026-02-01");
        manager.saveNguoiThue(luu);
        assertEquals("B02", dao.getById(luu.getId()).getMaPhong());
        assertEquals("2026-02-01", dao.getById(luu.getId()).getNgayRoi());

        luu.setNgayRoi(null);
        manager.saveNguoiThue(luu);
        assertFalse(dao.getById(luu.getId()).isDaRoi());
        assertEquals(0, mau.count("NhatKyHoatDong", null));
    }

    @Test
    public void fr11_dieuKien_demDungTungBang() {
        long dangDungTen = mau.insertNguoiThue(idB01, null);
        long tungDungTen = mau.insertNguoiThue(idB02, "2020-12-31");
        long coSuCo = mau.insertNguoiThue(idB01, null);
        long sach = mau.insertNguoiThue(idB01, null);
        mau.insertHopDong(idB01, dangDungTen, "2099-12-31", null);
        mau.insertHopDong(idB02, tungDungTen, "2020-12-31", "KHACH_TRA_PHONG");
        mau.insertSuCo(idB01, mau.insertTaiKhoan("thue1", TaiKhoan.VAI_TRO_NGUOI_THUE, coSuCo));
        // Sự cố do chủ trọ ghi cho cùng phòng không tính là của người thuê nào.
        mau.insertSuCo(idB01);

        assertTrue(dao.hasHopDong(dangDungTen));
        assertTrue(dao.hasHopDongConHieuLuc(dangDungTen));
        assertTrue(dao.hasHopDong(tungDungTen));
        assertFalse(dao.hasHopDongConHieuLuc(tungDungTen));
        assertTrue(dao.hasSuCo(coSuCo));
        assertTrue(dao.hasTaiKhoan(coSuCo));
        assertFalse(dao.hasHopDong(sach) || dao.hasSuCo(sach) || dao.hasTaiKhoan(sach));

        // Lớp chặn cuối: code có quên kiểm thì khóa ngoại vẫn không cho xóa.
        assertThrows(SQLiteConstraintException.class, () -> dao.delete(tungDungTen));
        assertThrows(SQLiteConstraintException.class, () -> dao.delete(coSuCo));
        dao.delete(sach);
        assertNull(dao.getById(sach));
    }

    /** Phần MD02 chờ MD03: xóa phòng có người thuê thật, thêm bằng chức năng của app. */
    @Test
    public void fr02_1_xoaPhongCoNguoiThue_biTuChoi_chuyenHetDiThiXoaDuoc() {
        NguoiThue n = new NguoiThue();
        n.setIdPhong(idB01);
        n.setHoTen("Mẫu An");
        n.setSoDienThoai("0900000001");
        n.setSoGiayTo("MAU-1");
        n.setNgayVao("2026-01-01");
        n.setNgayRoi("2026-02-01");
        manager.saveNguoiThue(n);
        StateException loi = assertThrows(StateException.class, () -> manager.deletePhong(idB01));
        assertEquals(R.string.loi_xoa_phong_co_nguoi_thue, UiText.getLoi(loi));

        NguoiThue luu = dao.getAll().get(0);
        luu.setIdPhong(idB02);
        manager.saveNguoiThue(luu);
        manager.deletePhong(idB01);
        assertEquals(0, mau.count("Phong", "maPhong = 'B01'"));
    }

    @Test
    public void fr102_1_danhSachChoAdmin_chiCoTenVaPhong_boNguoiDaRoiVaDaCoTaiKhoan() {
        mau.insertNguoiThue(idB02, "Mẫu An", "0900000001", null);
        mau.insertNguoiThue(idB01, "Mẫu Đã Rời", "0900000002", "2020-06-30");
        mau.insertTaiKhoan("thue1", TaiKhoan.VAI_TRO_NGUOI_THUE,
                mau.insertNguoiThue(idB01, "Mẫu Có Tài Khoản", "0900000003", null));
        mau.loginAs(TaiKhoan.VAI_TRO_ADMIN);

        List<NguoiThue> ds = new TaiKhoanManager(context).getNguoiThueChuaCoTaiKhoan();
        assertEquals("[Mẫu An]", getTen(ds));
        assertEquals("B02", ds.get(0).getMaPhong());
        assertNull("Admin không được thấy số điện thoại", ds.get(0).getSoDienThoai());
        assertNull("Admin không được thấy số giấy tờ", ds.get(0).getSoGiayTo());
        assertThrows(SecurityException.class, () -> manager.searchNguoiThue(""));
    }

    private static String getTen(List<NguoiThue> ds) {
        List<String> ten = new ArrayList<>();
        for (NguoiThue n : ds) {
            ten.add(n.getHoTen());
        }
        return ten.toString();
    }
}
