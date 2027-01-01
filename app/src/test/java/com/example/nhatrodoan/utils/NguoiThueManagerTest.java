package com.example.nhatrodoan.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.database.FakeDayTroDao;
import com.example.nhatrodoan.database.FakeNguoiThueDao;
import com.example.nhatrodoan.database.FakeNhaTroDb;
import com.example.nhatrodoan.database.FakePhongDao;
import com.example.nhatrodoan.models.DayTro;
import com.example.nhatrodoan.models.NguoiThue;
import com.example.nhatrodoan.models.Phong;
import com.example.nhatrodoan.models.TaiKhoan;

import org.junit.Before;
import org.junit.Test;
import org.junit.function.ThrowingRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Phần người thuê của NhaTroManager. Tên, số điện thoại, số giấy tờ là DỮ LIỆU MẪU. */
public class NguoiThueManagerTest {

    private static final String HOM_NAY = "2027-01-01";

    private FakeNguoiThueDao nguoiThueDao;
    private SessionManager session;
    private NhaTroManager manager;
    private long idB01;
    private long idB02;

    @Before
    public void setUp() {
        FakeNhaTroDb db = new FakeNhaTroDb();
        FakeDayTroDao dayTroDao = new FakeDayTroDao(db);
        FakePhongDao phongDao = new FakePhongDao(db, dayTroDao);
        nguoiThueDao = new FakeNguoiThueDao(db, phongDao);
        session = new SessionManager();
        manager = new NhaTroManager(db, dayTroDao, phongDao, nguoiThueDao, session) {
            @Override
            String getHomNay() {
                return HOM_NAY;
            }
        };
        loginAs(TaiKhoan.VAI_TRO_CHU_TRO);

        DayTro d = new DayTro();
        d.setTenDay("Dãy B");
        manager.saveDayTro(d);
        idB01 = addPhong("B01");
        idB02 = addPhong("B02");
    }

    // ----- Quyền -----

    @Test
    public void chuaDangNhap_hoacKhongPhaiChuTro_hamNaoCungTuChoi() {
        long id = add("Mẫu An", "0900000001", idB01, null);
        session.clear();
        assertMoiHamBiTuChoi(id);
        loginAs(TaiKhoan.VAI_TRO_ADMIN);
        assertMoiHamBiTuChoi(id);
        loginAs(TaiKhoan.VAI_TRO_NGUOI_THUE);
        assertMoiHamBiTuChoi(id);
        assertEquals("Dữ liệu còn nguyên", "Mẫu An", nguoiThueDao.getAll().get(0).getHoTen());
    }

    private void assertMoiHamBiTuChoi(long id) {
        assertThrows(SecurityException.class, () -> manager.searchNguoiThue(""));
        assertThrows(SecurityException.class, () -> manager.getNguoiThue(id));
        assertThrows(SecurityException.class, () -> manager.saveNguoiThue(create(id, "Tên khác")));
        assertThrows(SecurityException.class, () -> manager.deleteNguoiThue(id));
    }

    // ----- Nhập liệu (KT1, KT4) -----

    @Test
    public void kt1_thieuOnao_baoDungODo_khongLuu() {
        assertThieu(NhaTroManager.TRUONG_HO_TEN, R.string.loi_thieu_ho_ten, n -> n.setHoTen("  "));
        assertThieu(NhaTroManager.TRUONG_SO_DIEN_THOAI, R.string.loi_thieu_so_dien_thoai,
                n -> n.setSoDienThoai(""));
        assertThieu(NhaTroManager.TRUONG_SO_GIAY_TO, R.string.loi_thieu_so_giay_to,
                n -> n.setSoGiayTo(null));
        assertThieu(NhaTroManager.TRUONG_PHONG, R.string.loi_thieu_phong, n -> n.setIdPhong(0));
        assertThieu(NhaTroManager.TRUONG_NGAY_VAO, R.string.loi_thieu_ngay_vao, n -> n.setNgayVao(null));
        assertTrue(nguoiThueDao.getAll().isEmpty());
    }

    private void assertThieu(String truong, int idThongBao, Consumer<NguoiThue> lamSai) {
        NguoiThue n = create(0, "Mẫu An");
        lamSai.accept(n);
        InputException e = assertThrows(InputException.class, () -> manager.saveNguoiThue(n));
        assertEquals(truong, e.getTruong());
        assertEquals(idThongBao, e.getIdThongBao());
    }

    @Test
    public void kt4_ngayRoiTruocNgayVao_tuChoi_cungNgayThiDuoc() {
        NguoiThue n = create(0, "Mẫu An");
        n.setNgayVao("2026-10-01");
        n.setNgayRoi("2026-09-30");
        InputException e = assertThrows(InputException.class, () -> manager.saveNguoiThue(n));
        assertEquals(NhaTroManager.TRUONG_NGAY_ROI, e.getTruong());
        assertEquals(R.string.loi_ngay_roi_truoc_ngay_vao, e.getIdThongBao());

        n.setNgayRoi("2026-10-01");
        manager.saveNguoiThue(n);
        assertTrue(nguoiThueDao.getAll().get(0).isDaRoi());
    }

    /** Hôm nay cố định ở mùng 1 Tết dương lịch, để hôm qua nằm ở tháng khác, năm khác. */
    @Test
    public void ngayRoi_homQuaVaHomNayThiDuoc_ngayMaiTuChoi() {
        NguoiThue n = create(0, "Mẫu An");
        n.setNgayRoi("2027-01-02");
        InputException loi = assertThrows(InputException.class, () -> manager.saveNguoiThue(n));
        assertEquals(NhaTroManager.TRUONG_NGAY_ROI, loi.getTruong());
        assertEquals(R.string.loi_ngay_roi_sau_hom_nay, loi.getIdThongBao());
        assertTrue(manager.searchNguoiThue("").isEmpty());

        n.setNgayRoi(HOM_NAY);
        manager.saveNguoiThue(n);
        NguoiThue homQua = create(0, "Mẫu Bình");
        homQua.setNgayRoi("2026-12-31");
        manager.saveNguoiThue(homQua);
        assertEquals(2, manager.searchNguoiThue("").size());
    }

    @Test
    public void saveNguoiThue_catKhoangTrang_suaDuMoiTruong() {
        long id = add("  Mẫu An ", " 0900000001 ", idB01, null);
        assertEquals("Mẫu An", manager.getNguoiThue(id).getHoTen());
        assertEquals("0900000001", manager.getNguoiThue(id).getSoDienThoai());

        NguoiThue sua = create(id, "Mẫu Bình");
        sua.setSoDienThoai("0900000002");
        sua.setSoGiayTo("MAU-2");
        sua.setIdPhong(idB02);
        sua.setNgayVao("2026-02-01");
        sua.setNgayRoi("2026-03-01");
        manager.saveNguoiThue(sua);

        NguoiThue luu = manager.getNguoiThue(id);
        assertEquals("Mẫu Bình", luu.getHoTen());
        assertEquals("0900000002", luu.getSoDienThoai());
        assertEquals("MAU-2", luu.getSoGiayTo());
        assertEquals("B02", luu.getMaPhong());
        assertEquals("2026-02-01", luu.getNgayVao());
        assertEquals("2026-03-01", luu.getNgayRoi());
        assertEquals(1, nguoiThueDao.getAll().size());

        // Ghi nhầm ngày rời thì bỏ lại được.
        sua.setNgayRoi(null);
        manager.saveNguoiThue(sua);
        assertNull(manager.getNguoiThue(id).getNgayRoi());
    }

    @Test
    public void khongConPhongHoacNguoiThue_baoLyDo() {
        NguoiThue saiPhong = create(0, "Mẫu An");
        saiPhong.setIdPhong(99);
        assertState(R.string.loi_khong_tim_thay_phong, () -> manager.saveNguoiThue(saiPhong));
        assertState(R.string.loi_khong_tim_thay_nguoi_thue, () -> manager.getNguoiThue(99));
        assertState(R.string.loi_khong_tim_thay_nguoi_thue,
                () -> manager.saveNguoiThue(create(99, "Mẫu An")));
    }

    // ----- FR11.2, KT7 -----

    @Test
    public void s3_dangDungTenHopDong_khongGhiNgayRoi_khongChuyenPhong() {
        long daiDien = add("Mẫu An", "0900000001", idB01, null);
        long oGhep = add("Mẫu Bình", "0900000002", idB01, null);
        nguoiThueDao.coHopDongConHieuLuc.add(daiDien);

        NguoiThue roi = manager.getNguoiThue(daiDien);
        roi.setNgayRoi("2026-12-31");
        assertState(R.string.loi_roi_khi_dang_dung_ten, () -> manager.saveNguoiThue(roi));
        NguoiThue chuyen = manager.getNguoiThue(daiDien);
        chuyen.setIdPhong(idB02);
        assertState(R.string.loi_chuyen_phong_khi_dang_dung_ten, () -> manager.saveNguoiThue(chuyen));
        assertEquals("B01", manager.getNguoiThue(daiDien).getMaPhong());
        assertFalse(manager.getNguoiThue(daiDien).isDaRoi());

        // Sửa thông tin khác thì vẫn được.
        NguoiThue doiSo = manager.getNguoiThue(daiDien);
        doiSo.setSoDienThoai("0900000009");
        manager.saveNguoiThue(doiSo);
        assertEquals("0900000009", manager.getNguoiThue(daiDien).getSoDienThoai());

        // Người ở ghép thì ghi ngày rời được ngay.
        NguoiThue ghepRoi = manager.getNguoiThue(oGhep);
        ghepRoi.setNgayRoi("2026-12-31");
        manager.saveNguoiThue(ghepRoi);
        assertTrue(manager.getNguoiThue(oGhep).isDaRoi());

        // Đổi người đại diện xong (MD04), người cũ không còn đứng tên nữa.
        nguoiThueDao.coHopDongConHieuLuc.remove(daiDien);
        manager.saveNguoiThue(roi);
        assertTrue(manager.getNguoiThue(daiDien).isDaRoi());
    }

    // ----- FR11.1 -----

    @Test
    public void fr11_1_xoa_coRangBuocThiBaoDungLyDo_sachThiXoa() {
        long dangDungTen = add("Mẫu An", "1", idB01, null);
        long tungDungTen = add("Mẫu Bình", "2", idB01, "2026-12-31");
        long coTaiKhoan = add("Mẫu Chi", "3", idB01, null);
        long coSuCo = add("Mẫu Dung", "4", idB01, null);
        long sach = add("Mẫu Giang", "5", idB01, null);
        nguoiThueDao.coHopDongConHieuLuc.add(dangDungTen);
        nguoiThueDao.coHopDongDaKetThuc.add(tungDungTen);
        nguoiThueDao.coTaiKhoan.add(coTaiKhoan);
        nguoiThueDao.coTaiKhoan.add(coSuCo);
        nguoiThueDao.coSuCo.add(coSuCo);

        assertState(R.string.loi_xoa_nguoi_thue_co_hop_dong, () -> manager.deleteNguoiThue(dangDungTen));
        assertState(R.string.loi_xoa_nguoi_thue_co_hop_dong, () -> manager.deleteNguoiThue(tungDungTen));
        assertState(R.string.loi_xoa_nguoi_thue_co_tai_khoan, () -> manager.deleteNguoiThue(coTaiKhoan));
        assertState(R.string.loi_xoa_nguoi_thue_co_su_co, () -> manager.deleteNguoiThue(coSuCo));
        assertEquals(5, nguoiThueDao.getAll().size());

        manager.deleteNguoiThue(sach);
        assertNull(nguoiThueDao.getById(sach));
    }

    // ----- FR13 -----

    @Test
    public void s9_timTheoPhong_ra2Nguoi2Nhom_timTheoSoDienThoai_ra1Nguoi() {
        add("Mẫu Đã Rời", "0900000001", idB01, "2026-06-30");
        add("Mẫu Đang Ở", "0900000002", idB01, null);
        add("Mẫu Phòng Khác", "0900000003", idB02, null);

        List<NguoiThue> theoPhong = manager.searchNguoiThue("B01");
        assertEquals("[Mẫu Đang Ở, Mẫu Đã Rời]", getTen(theoPhong));
        assertFalse(theoPhong.get(0).isDaRoi());
        assertTrue(theoPhong.get(1).isDaRoi());
        assertEquals("[Mẫu Đang Ở]", getTen(manager.searchNguoiThue("0900000002")));
    }

    @Test
    public void fr13_timTen_khongPhanBietHoaThuong_kyTuDacBietLaChuThuong() {
        add("Mẫu Đỗ Thị Ấn", "0900000001", idB01, null);
        assertEquals(1, manager.searchNguoiThue("  đỗ thị ẤN ").size());
        // Cùng chữ "ấ" nhưng viết bằng chữ a kèm hai dấu rời.
        assertEquals(1, manager.searchNguoiThue("a\u0302\u0301n").size());
        assertEquals(1, manager.searchNguoiThue("").size());
        assertEquals(1, manager.searchNguoiThue("b01").size());
        assertEquals(0, manager.searchNguoiThue("%").size());
        assertEquals(0, manager.searchNguoiThue("_").size());
        // Số giấy tờ không nằm trong điều kiện tìm của FR13.
        assertEquals(0, manager.searchNguoiThue("MAU-1").size());
    }

    // ----- Hàm phụ -----

    private void loginAs(String vaiTro) {
        TaiKhoan tk = new TaiKhoan();
        tk.setTenDangNhap("mau1");
        tk.setVaiTro(vaiTro);
        session.setCurrent(tk);
    }

    private long addPhong(String ma) {
        Phong p = new Phong();
        p.setIdDayTro(1);
        p.setMaPhong(ma);
        p.setGiaNiemYet(2_200_000);
        manager.savePhong(p);
        List<Phong> ds = manager.searchPhong(ma, null);
        return ds.get(0).getId();
    }

    private long add(String ten, String soDienThoai, long idPhong, String ngayRoi) {
        NguoiThue n = create(0, ten);
        n.setSoDienThoai(soDienThoai);
        n.setIdPhong(idPhong);
        n.setNgayRoi(ngayRoi);
        manager.saveNguoiThue(n);
        long idMoi = 0;
        for (NguoiThue daLuu : nguoiThueDao.getAll()) {
            idMoi = Math.max(idMoi, daLuu.getId());
        }
        return idMoi;
    }

    private NguoiThue create(long id, String ten) {
        NguoiThue n = new NguoiThue();
        n.setId(id);
        n.setHoTen(ten);
        n.setSoDienThoai("0900000001");
        n.setSoGiayTo("MAU-1");
        n.setIdPhong(idB01);
        n.setNgayVao("2026-01-01");
        return n;
    }

    private static String getTen(List<NguoiThue> ds) {
        List<String> ten = new ArrayList<>();
        for (NguoiThue n : ds) {
            ten.add(n.getHoTen());
        }
        return ten.toString();
    }

    private static void assertState(int idThongBao, ThrowingRunnable viec) {
        assertEquals(idThongBao, assertThrows(StateException.class, viec).getIdThongBao());
    }
}
