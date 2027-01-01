package com.example.nhatrodoan.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.database.FakeDichVuDao;
import com.example.nhatrodoan.database.FakeNhaTroDb;
import com.example.nhatrodoan.database.FakeNhatKyHoatDongDao;
import com.example.nhatrodoan.models.DichVu;
import com.example.nhatrodoan.models.NhatKyHoatDong;
import com.example.nhatrodoan.models.TaiKhoan;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

/** Bảng giá dịch vụ (FR32). Đơn giá là DỮ LIỆU MẪU của case giả định. */
public class BangGiaTest {

    private FakeDichVuDao dichVuDao;
    private FakeNhatKyHoatDongDao nhatKyDao;
    private SessionManager session;
    private HoaDonManager manager;

    @Before
    public void setUp() {
        FakeNhaTroDb db = new FakeNhaTroDb();
        dichVuDao = new FakeDichVuDao(db);
        nhatKyDao = new FakeNhatKyHoatDongDao();
        session = new SessionManager();
        // Bảng giá không đụng tới hợp đồng, chỉ số và cấu hình và hóa đơn nên các DAO đó để null.
        manager = new HoaDonManager(db, dichVuDao, null, null, null, null,
                new NhatKyLogger(nhatKyDao, session), session);
        loginAs(TaiKhoan.VAI_TRO_CHU_TRO);
    }

    @Test
    public void chiChuTroDuocXemVaSua() {
        session.clear();
        assertBiTuChoi();
        loginAs(TaiKhoan.VAI_TRO_ADMIN);
        assertBiTuChoi();
        loginAs(TaiKhoan.VAI_TRO_NGUOI_THUE);
        assertBiTuChoi();
        assertNull(dichVuDao.getAll().get(0).getDonGia());
        assertTrue(nhatKyDao.getAll().isEmpty());
    }

    private void assertBiTuChoi() {
        assertThrows(SecurityException.class, () -> manager.getBangGia());
        assertThrows(SecurityException.class, () -> manager.saveBangGia(create(1L, 1L, 1L, 1L, 1L)));
    }

    /** Manager không tự điền 2.091đ: lúc lập hóa đơn phải biết giá nào chưa lưu (KT6). Việc điền sẵn là của hộp thoại. */
    @Test
    public void chuaLuuLanNao_ca5GiaDeuTrong_giaGoiYLa2091() {
        List<DichVu> ds = manager.getBangGia();
        assertEquals(5, ds.size());
        for (DichVu d : ds) {
            assertNull(d.getDonGia());
        }
        assertEquals(2091, HoaDonCalculator.GIA_DIEN_GOI_Y);
    }

    @Test
    public void luu5Gia_docLaiDung_nhatKyKhongCoSoTien() {
        manager.saveBangGia(create(2091L, 15_000L, 50_000L, 30_000L, 50_000L));
        assertGia(2091, 15_000, 50_000, 30_000, 50_000);
        assertEquals(1, nhatKyDao.getAll().size());
        NhatKyHoatDong nk = nhatKyDao.getAll().get(0);
        assertEquals("Sửa bảng giá", nk.getHanhDong());
        assertEquals("Giá dịch vụ", nk.getDoiTuong());
    }

    /** KT5: 0 là giá hợp lệ, ví dụ nhà trọ không thu tiền gửi xe. Mức tối đa cũng lưu được. */
    @Test
    public void gia0VaGiaToiDa_luuDuoc() {
        manager.saveBangGia(create(0L, 100_000_000L, 0L, 0L, 0L));
        assertGia(0, 100_000_000, 0, 0, 0);
    }

    @Test
    public void moiGiaSai_baoDungO_khongLuuGiNao() {
        // -1 là ô để trống, Long.MAX_VALUE là số quá dài, đúng như FormatUtils.parseNumber trả về.
        assertLoi(DichVu.LOAI_DIEN, R.string.loi_gia_dien, create(-1L, 1L, 1L, 1L, 1L));
        assertLoi(DichVu.LOAI_NUOC, R.string.loi_gia_nuoc, create(1L, null, 1L, 1L, 1L));
        assertLoi(DichVu.LOAI_INTERNET, R.string.loi_gia_internet, create(1L, 1L, -5L, 1L, 1L));
        assertLoi(DichVu.LOAI_RAC, R.string.loi_gia_rac, create(1L, 1L, 1L, -1L, 1L));
        assertLoi(DichVu.LOAI_GUI_XE, R.string.loi_gia_gui_xe, create(1L, 1L, 1L, 1L, -1L));
        assertLoi(DichVu.LOAI_DIEN, R.string.loi_don_gia_qua_lon, create(100_000_001L, 1L, 1L, 1L, 1L));
        assertLoi(DichVu.LOAI_GUI_XE, R.string.loi_don_gia_qua_lon,
                create(1L, 1L, 1L, 1L, Long.MAX_VALUE));
        assertNull(dichVuDao.getAll().get(0).getDonGia());
        assertTrue(nhatKyDao.getAll().isEmpty());
    }

    private void assertLoi(String truong, int idThongBao, List<DichVu> ds) {
        InputException e = assertThrows(InputException.class, () -> manager.saveBangGia(ds));
        assertEquals(truong, e.getTruong());
        assertEquals(idThongBao, e.getIdThongBao());
    }

    private void assertGia(long... cacGia) {
        List<DichVu> ds = manager.getBangGia();
        for (int i = 0; i < cacGia.length; i++) {
            assertEquals(ds.get(i).getLoaiDichVu(), cacGia[i], (long) ds.get(i).getDonGia());
        }
    }

    private static List<DichVu> create(Long dien, Long nuoc, Long internet, Long rac, Long guiXe) {
        return Arrays.asList(new DichVu(DichVu.LOAI_DIEN, dien), new DichVu(DichVu.LOAI_NUOC, nuoc),
                new DichVu(DichVu.LOAI_INTERNET, internet), new DichVu(DichVu.LOAI_RAC, rac),
                new DichVu(DichVu.LOAI_GUI_XE, guiXe));
    }

    private void loginAs(String vaiTro) {
        TaiKhoan tk = new TaiKhoan();
        tk.setTenDangNhap("mau1");
        tk.setVaiTro(vaiTro);
        session.setCurrent(tk);
    }
}
