package com.example.nhatrodoan.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.database.FakeDayTroDao;
import com.example.nhatrodoan.database.FakeHoaDonDao;
import com.example.nhatrodoan.database.FakeHopDongDao;
import com.example.nhatrodoan.database.FakeNguoiThueDao;
import com.example.nhatrodoan.database.FakeNhaTroDb;
import com.example.nhatrodoan.database.FakeNhatKyHoatDongDao;
import com.example.nhatrodoan.database.FakePhongDao;
import com.example.nhatrodoan.database.FakeThanhToanDao;
import com.example.nhatrodoan.models.ChiTietHoaDon;
import com.example.nhatrodoan.models.DayTro;
import com.example.nhatrodoan.models.HoaDon;
import com.example.nhatrodoan.models.HopDong;
import com.example.nhatrodoan.models.NguoiThue;
import com.example.nhatrodoan.models.NhatKyHoatDong;
import com.example.nhatrodoan.models.Phong;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.models.ThanhToan;

import org.junit.Before;
import org.junit.Test;
import org.junit.function.ThrowingRunnable;

import java.util.List;
import java.util.function.Consumer;

/** Tên người, giá tiền là DỮ LIỆU MẪU. */
public class HopDongManagerTest {

    private static final long GIA = 1_800_000;

    private FakeNhaTroDb db;
    private FakePhongDao phongDao;
    private FakeHopDongDao hopDongDao;
    private FakeHoaDonDao hoaDonDao;
    private FakeNhatKyHoatDongDao nhatKyDao;
    private SessionManager session;
    private NhaTroManager nhaTroManager;
    private HopDongManager manager;
    private long idB01;
    private long idB02;
    private long idAn;
    private long idBinh;
    private long idChiB02;

    @Before
    public void setUp() {
        db = new FakeNhaTroDb();
        FakeDayTroDao dayTroDao = new FakeDayTroDao(db);
        phongDao = new FakePhongDao(db, dayTroDao);
        FakeNguoiThueDao nguoiThueDao = new FakeNguoiThueDao(db, phongDao);
        hopDongDao = new FakeHopDongDao(db, phongDao, nguoiThueDao);
        hoaDonDao = new FakeHoaDonDao(db);
        nhatKyDao = new FakeNhatKyHoatDongDao();
        session = new SessionManager();
        nhaTroManager = new NhaTroManager(db, dayTroDao, phongDao, nguoiThueDao, session);
        manager = new HopDongManager(db, hopDongDao, phongDao, nguoiThueDao, hoaDonDao,
                new NhatKyLogger(nhatKyDao, session), session);
        loginAs(TaiKhoan.VAI_TRO_CHU_TRO);

        DayTro d = new DayTro();
        d.setTenDay("Dãy B");
        nhaTroManager.saveDayTro(d);
        idB01 = addPhong("B01");
        idB02 = addPhong("B02");
        idAn = addNguoi("Mẫu An", idB01, null);
        idBinh = addNguoi("Mẫu Bình", idB01, null);
        idChiB02 = addNguoi("Mẫu Chi", idB02, null);
    }

    // ----- Quyền -----

    @Test
    public void khongPhaiChuTro_hamNaoCungTuChoi() {
        long id = insert(create());
        session.clear();
        assertMoiHamBiTuChoi(id);
        loginAs(TaiKhoan.VAI_TRO_ADMIN);
        assertMoiHamBiTuChoi(id);
        loginAs(TaiKhoan.VAI_TRO_NGUOI_THUE);
        assertMoiHamBiTuChoi(id);
        assertEquals("Chỉ có dòng nhật ký lúc lập", 1, nhatKyDao.getAll().size());
    }

    private void assertMoiHamBiTuChoi(long id) {
        ThrowingRunnable[] cacHam = {
                () -> manager.getAll(),
                () -> manager.getByPhong(idB01),
                () -> manager.getById(id),
                () -> manager.getSapHetHan(),
                () -> manager.getNguoiDangO(idB01),
                () -> manager.insert(create(), null),
                () -> manager.updateNgayKetThuc(id, NgayMau.cachHomNay(500)),
                () -> manager.updateSoXe(id, 9),
                () -> manager.updateNguoiDaiDien(id, idBinh),
                () -> manager.updateGiaThue(id, 9, thangNay()),
                () -> manager.getThangCoTheDoiGia(id),
                () -> manager.delete(id)};
        for (ThrowingRunnable ham : cacHam) {
            assertThrows(SecurityException.class, ham);
        }
    }

    // ----- Lập hợp đồng (FR16) -----

    @Test
    public void lap_luuDu10Truong_phongThanhDangThue_coNhatKy() {
        assertEquals(Phong.TRANG_THAI_TRONG, phongDao.getById(idB01).getTrangThai());
        long id = insert(create());

        HopDong h = manager.getById(id);
        assertEquals(idB01, h.getIdPhong());
        assertEquals(idAn, h.getIdNguoiDaiDien());
        assertEquals("Mẫu An", h.getTenNguoiDaiDien());
        assertEquals(NgayMau.cachHomNay(-10), h.getNgayBatDau());
        assertEquals(NgayMau.cachHomNay(355), h.getNgayKetThuc());
        assertEquals(GIA, h.getGiaMoi());
        assertNull(h.getGiaTruoc());
        assertNull(h.getThangApDung());
        assertEquals(HopDong.CACH_THU_TRA_SAU, h.getCachThu());
        assertEquals(GIA, h.getTienCoc());
        assertEquals(2, h.getSoXe());
        assertEquals(1250, h.getChiSoDienBanDau());
        assertEquals(310, h.getChiSoNuocBanDau());
        assertFalse(h.isDaKetThuc());

        assertEquals(Phong.TRANG_THAI_DANG_THUE, phongDao.getById(idB01).getTrangThai());
        assertNhatKyCuoi("Lập hợp đồng", "Phòng B01");
    }

    @Test
    public void lap_thieuHoacSaiONao_baoDungONay() {
        assertTuChoiLap(h -> h.setIdPhong(0), HopDongManager.TRUONG_PHONG);
        assertTuChoiLap(h -> h.setIdNguoiDaiDien(0), HopDongManager.TRUONG_NGUOI_DAI_DIEN);
        assertTuChoiLap(h -> h.setNgayBatDau(null), HopDongManager.TRUONG_NGAY_BAT_DAU);
        assertTuChoiLap(h -> h.setNgayKetThuc(null), HopDongManager.TRUONG_NGAY_KET_THUC);
        assertTuChoiLap(h -> h.setNgayKetThuc(h.getNgayBatDau()), HopDongManager.TRUONG_NGAY_KET_THUC);
        assertTuChoiLap(h -> h.setNgayKetThuc(NgayMau.cachHomNay(-11)), HopDongManager.TRUONG_NGAY_KET_THUC);
        assertTuChoiLap(h -> h.setGiaMoi(0), HopDongManager.TRUONG_GIA_THUE);
        assertTuChoiLap(h -> h.setGiaMoi(NhaTroManager.GIA_TOI_DA + 1), HopDongManager.TRUONG_GIA_THUE);
        assertTuChoiLap(h -> h.setCachThu(null), HopDongManager.TRUONG_CACH_THU);
        // Ô để trống được đọc thành -1.
        assertTuChoiLap(h -> h.setTienCoc(FormatUtils.parseNumber("")), HopDongManager.TRUONG_TIEN_COC);
        assertTuChoiLap(h -> h.setSoXe(-1), HopDongManager.TRUONG_SO_XE);
        assertTuChoiLap(h -> h.setChiSoDienBanDau(-1), HopDongManager.TRUONG_CHI_SO_DIEN);
        assertTuChoiLap(h -> h.setChiSoNuocBanDau(-1), HopDongManager.TRUONG_CHI_SO_NUOC);
        assertEquals("Không có gì được lưu", 0, manager.getAll().size());
        assertEquals(0, nhatKyDao.getAll().size());
    }

    private void assertTuChoiLap(Consumer<HopDong> lamSai, String truong) {
        HopDong h = create();
        lamSai.accept(h);
        assertEquals(truong, assertThrows(InputException.class, () -> manager.insert(h, null)).getTruong());
    }

    @Test
    public void lap_cocXeChiSoBang0_vaGiaDung100Trieu_duocNhan() {
        HopDong h = create();
        h.setTienCoc(0);
        h.setSoXe(0);
        h.setChiSoDienBanDau(0);
        h.setChiSoNuocBanDau(0);
        h.setGiaMoi(NhaTroManager.GIA_TOI_DA);
        insert(h);
        assertEquals(1, manager.getAll().size());
    }

    @Test
    public void lap_phongDangThueHoacBaoTri_tuChoi() {
        insert(create());
        HopDong lanHai = create();
        lanHai.setIdNguoiDaiDien(idBinh);
        assertInputLoi(HopDongManager.TRUONG_PHONG, R.string.loi_phong_khong_trong,
                () -> manager.insert(lanHai, null));

        nhaTroManager.updateBaoTri(idB02, true);
        HopDong baoTri = create();
        baoTri.setIdPhong(idB02);
        baoTri.setIdNguoiDaiDien(idChiB02);
        assertInputLoi(HopDongManager.TRUONG_PHONG, R.string.loi_phong_khong_trong,
                () -> manager.insert(baoTri, null));
        assertEquals(1, manager.getAll().size());
    }

    @Test
    public void lap_nguoiDaiDienOPhongKhacHoacDaRoi_tuChoi() {
        HopDong h = create();
        h.setIdNguoiDaiDien(idChiB02);
        assertInputLoi(HopDongManager.TRUONG_NGUOI_DAI_DIEN, R.string.loi_dai_dien_khong_o_phong,
                () -> manager.insert(h, null));
        h.setIdNguoiDaiDien(addNguoi("Mẫu Dũng", idB01, NgayMau.cachHomNay(-1)));
        assertInputLoi(HopDongManager.TRUONG_NGUOI_DAI_DIEN, R.string.loi_dai_dien_khong_o_phong,
                () -> manager.insert(h, null));
    }

    @Test
    public void getNguoiDangO_boNguoiDaRoiVaNguoiPhongKhac() {
        addNguoi("Mẫu Dũng", idB01, NgayMau.cachHomNay(-1));
        List<NguoiThue> ds = manager.getNguoiDangO(idB01);
        assertEquals(2, ds.size());
        assertEquals("Mẫu An", ds.get(0).getHoTen());
        assertEquals("Mẫu Bình", ds.get(1).getHoTen());
    }

    // ----- Sắp hết hạn, hết hạn (FR19) -----

    @Test
    public void trangThai_theoSoNgayConLai() {
        assertHan(0, HopDong.TRANG_THAI_SAP_HET_HAN);
        assertHan(30, HopDong.TRANG_THAI_SAP_HET_HAN);
        assertHan(31, HopDong.TRANG_THAI_CON_HAN);
        assertHan(-1, HopDong.TRANG_THAI_HET_HAN);
        List<HopDong> ds = manager.getSapHetHan();
        assertEquals("Chỉ tính 0 và 30 ngày", 2, ds.size());
        assertEquals(0, ds.get(0).getSoNgayConLai());
        assertEquals(30, ds.get(1).getSoNgayConLai());
    }

    private void assertHan(int soNgay, String trangThai) {
        HopDong h = create();
        h.setNgayBatDau(NgayMau.cachHomNay(-300));
        h.setNgayKetThuc(NgayMau.cachHomNay(soNgay));
        HopDong daLuu = manager.getById(hopDongDao.addRow(h));
        assertEquals(soNgay, daLuu.getSoNgayConLai());
        assertEquals(trangThai, daLuu.getTrangThai());
    }

    @Test
    public void daKetThuc_khongTinhSapHetHan_khongSuaXoaDuoc() {
        HopDong h = create();
        h.setNgayKetThuc(NgayMau.cachHomNay(5));
        h.setNgayTraPhong(NgayMau.cachHomNay(-1));
        h.setLyDoKetThuc(HopDong.LY_DO_KHACH_TRA_PHONG);
        long id = hopDongDao.addRow(h);

        assertEquals(HopDong.TRANG_THAI_DA_KET_THUC, manager.getById(id).getTrangThai());
        assertTrue(manager.getSapHetHan().isEmpty());
        ThrowingRunnable[] cacViec = {
                () -> manager.updateNgayKetThuc(id, NgayMau.cachHomNay(99)),
                () -> manager.updateSoXe(id, 1),
                () -> manager.updateNguoiDaiDien(id, idBinh),
                () -> manager.updateGiaThue(id, GIA, thangNay()),
                () -> manager.delete(id)};
        for (ThrowingRunnable viec : cacViec) {
            assertEquals(R.string.loi_hop_dong_da_ket_thuc,
                    assertThrows(StateException.class, viec).getIdThongBao());
        }
        assertEquals(0, nhatKyDao.getAll().size());
    }

    // ----- Sửa trên chính hợp đồng (FR21) -----

    @Test
    public void giaHan_doiTrenChinhHopDong_hetCanhBao() {
        HopDong h = create();
        h.setNgayKetThuc(NgayMau.cachHomNay(10));
        long id = insert(h);
        assertEquals(1, manager.getSapHetHan().size());

        manager.updateNgayKetThuc(id, NgayMau.cachHomNay(375));
        assertEquals("Không sinh hợp đồng mới", 1, manager.getAll().size());
        assertEquals(375, manager.getById(id).getSoNgayConLai());
        assertTrue(manager.getSapHetHan().isEmpty());
        assertNhatKyCuoi("Sửa hợp đồng", "Phòng B01 (ngày kết thúc)");

        assertInputLoi(HopDongManager.TRUONG_NGAY_KET_THUC, R.string.loi_ngay_ket_thuc,
                () -> manager.updateNgayKetThuc(id, NgayMau.cachHomNay(-10)));
        assertInputLoi(HopDongManager.TRUONG_NGAY_KET_THUC, R.string.loi_thieu_ngay_ket_thuc,
                () -> manager.updateNgayKetThuc(id, null));
        assertEquals(375, manager.getById(id).getSoNgayConLai());
    }

    @Test
    public void doiSoXe_nhan0_tuChoiOTrong() {
        long id = insert(create());
        manager.updateSoXe(id, 0);
        assertEquals(0, manager.getById(id).getSoXe());
        assertNhatKyCuoi("Sửa hợp đồng", "Phòng B01 (số xe)");
        assertInputLoi(HopDongManager.TRUONG_SO_XE, R.string.loi_so_xe, () -> manager.updateSoXe(id, -1));
    }

    @Test
    public void doiNguoiDaiDien_chiNhanNguoiDangOPhongDo() {
        long id = insert(create());
        manager.updateNguoiDaiDien(id, idBinh);
        assertEquals("Mẫu Bình", manager.getById(id).getTenNguoiDaiDien());
        assertNhatKyCuoi("Sửa hợp đồng", "Phòng B01 (người đại diện)");

        long daRoi = addNguoi("Mẫu Dũng", idB01, NgayMau.cachHomNay(-1));
        for (long idSai : new long[]{idChiB02, daRoi, 0}) {
            assertInputLoi(HopDongManager.TRUONG_NGUOI_DAI_DIEN, R.string.loi_dai_dien_khong_o_phong,
                    () -> manager.updateNguoiDaiDien(id, idSai));
        }
        assertEquals(idBinh, manager.getById(id).getIdNguoiDaiDien());
    }

    // ----- Đổi giá (FR22) -----

    @Test
    public void doiGia_giuGiaTruoc_suaLanChuaDung_giaTruocKhongDoi() {
        long id = insert(create());
        String thangSau = DateUtils.getNextMonth(thangNay());
        manager.updateGiaThue(id, 2_000_000, thangSau);

        HopDong h = manager.getById(id);
        assertEquals(Long.valueOf(GIA), h.getGiaTruoc());
        assertEquals(2_000_000, h.getGiaMoi());
        assertEquals(thangSau, h.getThangApDung());
        assertEquals(GIA, HoaDonCalculator.getGiaThue(h, thangNay()));
        assertEquals(2_000_000, HoaDonCalculator.getGiaThue(h, thangSau));
        assertNhatKyCuoi("Sửa hợp đồng", "Phòng B01 (giá thuê)");

        String haiThangSau = DateUtils.getNextMonth(thangSau);
        manager.updateGiaThue(id, 2_100_000, haiThangSau);
        h = manager.getById(id);
        assertEquals("Giá trước vẫn là giá lúc lập", Long.valueOf(GIA), h.getGiaTruoc());
        assertEquals(2_100_000, h.getGiaMoi());
        assertEquals(GIA, HoaDonCalculator.getGiaThue(h, thangSau));
        assertEquals(2_100_000, HoaDonCalculator.getGiaThue(h, haiThangSau));
    }

    /** M4-01: hợp đồng chỉ nhớ một giá trước, đổi chồng lên thì tháng này tụt về giá cũ nhất. */
    @Test
    public void doiGiaLanHai_lanTruocDungThangApDung_tuChoi_giaThangNayGiuNguyen() {
        assertTuChoiDoiLanHai(thangNay());
    }

    @Test
    public void doiGiaLanHai_lanTruocDaQuaThangApDung_tuChoi_giaThangNayGiuNguyen() {
        assertTuChoiDoiLanHai(DateUtils.getMonth(NgayMau.cachHomNay(-60)));
    }

    private void assertTuChoiDoiLanHai(String thangCu) {
        long id = insertDaDoiGia(thangCu);
        String thangSau = DateUtils.getNextMonth(thangNay());
        int idThongBao = 0;
        try {
            manager.updateGiaThue(id, 2_200_000, thangSau);
        } catch (StateException e) {
            idThongBao = e.getIdThongBao();
        }

        HopDong h = manager.getById(id);
        assertEquals("Tháng này vẫn tính giá đang áp dụng", 2_000_000, HoaDonCalculator.getGiaThue(h, thangNay()));
        assertEquals(2_000_000, HoaDonCalculator.getGiaThue(h, thangCu));
        assertEquals(2_000_000, HoaDonCalculator.getGiaThue(h, thangSau));
        assertEquals(thangCu, h.getThangApDung());
        assertEquals("Phải báo đúng lý do", R.string.loi_gia_chua_len_hoa_don, idThongBao);
    }

    @Test
    public void doiGia_giaDangApDungGoNham_suaDuocSoTienODungThangDo() {
        long id = insertDaDoiGia(thangNay());
        manager.updateGiaThue(id, 2_050_000, thangNay());
        HopDong h = manager.getById(id);
        assertEquals(Long.valueOf(GIA), h.getGiaTruoc());
        assertEquals(2_050_000, HoaDonCalculator.getGiaThue(h, thangNay()));
    }

    @Test
    public void doiGia_lanTruocChuaToiThang_suaDuocCaGiaLanThang() {
        String thangSau = DateUtils.getNextMonth(thangNay());
        long id = insertDaDoiGia(thangSau);
        manager.updateGiaThue(id, 2_200_000, DateUtils.getNextMonth(thangSau));
        HopDong h = manager.getById(id);
        assertEquals(GIA, HoaDonCalculator.getGiaThue(h, thangNay()));
        assertEquals(GIA, HoaDonCalculator.getGiaThue(h, thangSau));
        assertEquals(2_200_000, HoaDonCalculator.getGiaThue(h, DateUtils.getNextMonth(thangSau)));
    }

    /** Ghi thẳng qua DAO giả, khỏi phải đi qua luật đổi giá đang được thử. */
    private long insertDaDoiGia(String thangApDung) {
        return insertDaDoiGia(thangApDung, thang(-12));
    }

    private long insertDaDoiGia(String thangApDung, String thangBatDau) {
        HopDong h = create();
        h.setNgayBatDau(thangBatDau + "-01");
        h.setGiaTruoc(GIA);
        h.setGiaMoi(2_000_000);
        h.setThangApDung(thangApDung);
        return hopDongDao.addRow(h);
    }

    @Test
    public void doiGia_saiGiaHoacThang_tuChoi() {
        long id = insert(create());
        assertInputLoi(HopDongManager.TRUONG_GIA_THUE, R.string.loi_gia_thue,
                () -> manager.updateGiaThue(id, 0, thangNay()));
        assertInputLoi(HopDongManager.TRUONG_GIA_THUE, R.string.loi_gia_thue_qua_lon,
                () -> manager.updateGiaThue(id, NhaTroManager.GIA_TOI_DA + 1, thangNay()));
        for (String thangSai : new String[]{null, "2020-01", thang(13)}) {
            assertInputLoi(HopDongManager.TRUONG_THANG_AP_DUNG, R.string.loi_thang_ap_dung,
                    () -> manager.updateGiaThue(id, 2_000_000, thangSai));
        }
        assertNull(manager.getById(id).getGiaTruoc());
    }

    /** M4-04, FR22.2: chọn được cả tháng đã qua mà chưa lập hóa đơn. */
    @Test
    public void getThangCoTheDoiGia_tuThangChuaCoHoaDon_toi12ThangSau() {
        HopDong h = create();
        h.setNgayBatDau(thang(-3) + "-15");
        long id = hopDongDao.addRow(h);
        assertCacThang(id, thang(-3), thang(12));

        addHoaDon(id, -3);
        assertCacThang(id, thang(-2), thang(12));
        addHoaDon(id, -2);
        addHoaDon(id, -1);
        assertCacThang(id, thang(0), thang(12));

        h.setNgayBatDau(thang(4) + "-01");
        assertCacThang(hopDongDao.addRow(h), thang(4), thang(16));
    }

    /** Khách trả trước: hóa đơn tháng trước đã thu tiền phòng tháng này, nên tháng này không đổi giá được nữa. */
    @Test
    public void getThangCoTheDoiGia_traTruoc_boThangDaThuTruoc() {
        HopDong h = create();
        h.setCachThu(HopDong.CACH_THU_TRA_TRUOC);
        h.setNgayBatDau(thang(-1) + "-10");
        long id = insert(h);
        assertCacThang(id, thang(0), thang(12));
        addHoaDon(id, -1);
        assertCacThang(id, thang(1), thang(12));
        InputException e = assertThrows(InputException.class, () -> manager.updateGiaThue(id, 2_000_000, thang(0)));
        assertEquals(R.string.loi_thang_da_co_hoa_don, e.getIdThongBao());
        assertEquals(FormatUtils.formatMonth(thang(0)), e.getThamSo()[0]);
    }

    private void assertCacThang(long id, String dau, String cuoi) {
        List<String> ds = manager.getThangCoTheDoiGia(id);
        assertEquals(dau, ds.get(0));
        assertEquals(cuoi, ds.get(ds.size() - 1));
    }

    /** FR22.1: giá lần trước đã lên hóa đơn thì đây là lần đổi mới, giá đó thành giá trước. */
    @Test
    public void doiGia_lanTruocDaLenHoaDon_thanhLanDoiMoi() {
        long id = insertDaDoiGia(thang(-1), thang(-2));
        addHoaDon(id, -2);
        assertEquals("Mới lập tới tháng trước tháng áp dụng thì vẫn là lần cũ", R.string.loi_gia_chua_len_hoa_don,
                assertThrows(StateException.class, () -> manager.updateGiaThue(id, 2_200_000, thang(1)))
                        .getIdThongBao());
        addHoaDon(id, -1);
        manager.updateGiaThue(id, 2_200_000, thang(1));
        HopDong h = manager.getById(id);
        assertEquals(Long.valueOf(2_000_000), h.getGiaTruoc());
        assertEquals("Tháng này chưa có hóa đơn, vẫn là giá lần trước",
                2_000_000, HoaDonCalculator.getGiaThue(h, thang(0)));
        assertEquals(2_200_000, HoaDonCalculator.getGiaThue(h, thang(1)));
        assertInputLoi(HopDongManager.TRUONG_THANG_AP_DUNG, R.string.loi_thang_da_co_hoa_don,
                () -> manager.updateGiaThue(id, 2_300_000, thang(-1)));
    }

    /** M4-07: chọn nhầm tháng này thay vì tháng sau. Đưa giá về như cũ rồi đổi lại, không phải xóa hợp đồng. */
    @Test
    public void doiGia_chonNhamThang_duaGiaVeNhuCuRoiDoiLai() {
        HopDong h = create();
        h.setNgayBatDau(thang(-2) + "-01");
        long id = hopDongDao.addRow(h);
        manager.updateGiaThue(id, 2_000_000, thang(-1));
        StateException e = assertThrows(StateException.class,
                () -> manager.updateGiaThue(id, 2_000_000, thang(1)));
        assertEquals(R.string.loi_gia_chua_len_hoa_don, e.getIdThongBao());
        assertEquals("Câu báo nói rõ tháng nào", FormatUtils.formatMonth(thang(-1)), e.getThamSo()[0]);
        assertEquals("và phải đưa về giá nào", FormatUtils.formatMoney(GIA), e.getThamSo()[1]);

        manager.updateGiaThue(id, GIA, thang(-1));
        manager.updateGiaThue(id, 2_000_000, thang(1));
        HopDong daSua = manager.getById(id);
        assertEquals(Long.valueOf(GIA), daSua.getGiaTruoc());
        for (int i = -2; i <= 0; i++) {
            assertEquals(GIA, HoaDonCalculator.getGiaThue(daSua, thang(i)));
        }
        assertEquals(2_000_000, HoaDonCalculator.getGiaThue(daSua, thang(1)));
    }

    /**
     * Lưới an toàn: thử mọi cặp hai lần đổi giá với mọi số hóa đơn đã lập. Lần đổi nào app cho qua thì các tháng
     * tới nay chưa có hóa đơn mà đứng trước tháng chọn phải giữ nguyên giá, từ tháng chọn trở đi mới là giá mới.
     * Tháng đã có hóa đơn thì không xét, vì hóa đơn nhớ giá riêng của nó (FR94.3).
     */
    @Test
    public void doiGiaHaiLan_moiCachGhep_thangChuaLapHoaDonKhongBiDoiGiaOan() {
        int soLanDuocQua = 0;
        for (int soHoaDon = 0; soHoaDon <= 4; soHoaDon++) {
            for (int lan1 = -4; lan1 <= 2; lan1++) {
                for (int lan2 = -4; lan2 <= 2; lan2++) {
                    soLanDuocQua += tryHaiLan(soHoaDon, lan1, lan2) ? 1 : 0;
                }
            }
        }
        // 105 đếm bằng một đoạn lệnh viết riêng theo FR22.1: lần cũ đã lên hóa đơn, hoặc chưa tới tháng, hoặc giữ nguyên tháng.
        assertEquals("Số cách được qua", 105, soLanDuocQua);
    }

    private boolean tryHaiLan(int soHoaDon, int lan1, int lan2) {
        HopDong h = create();
        h.setNgayBatDau(thang(-4) + "-01");
        h.setGiaTruoc(GIA);
        h.setGiaMoi(2_000_000);
        h.setThangApDung(thang(lan1));
        long id = hopDongDao.addRow(h);
        for (int i = 0; i < soHoaDon; i++) {
            addHoaDon(id, -4 + i);
        }
        HopDong truoc = manager.getById(id);
        try {
            manager.updateGiaThue(id, 2_200_000, thang(lan2));
        } catch (InputException | StateException e) {
            assertEquals("Bị từ chối thì giữ nguyên", thang(lan1), manager.getById(id).getThangApDung());
            return false;
        }
        HopDong sau = manager.getById(id);
        for (int i = -4; i <= 4; i++) {
            long giaTruoc = HoaDonCalculator.getGiaThue(truoc, thang(i));
            long giaSau = HoaDonCalculator.getGiaThue(sau, thang(i));
            String ca = soHoaDon + " hóa đơn, đổi từ " + lan1 + " rồi từ " + lan2 + ", xét tháng " + i;
            if (i >= -4 + soHoaDon && i < lan2 && i <= 0) {
                assertEquals(ca, giaTruoc, giaSau);
            } else if (i >= lan2) {
                assertEquals(ca, 2_200_000, giaSau);
            }
        }
        return true;
    }

    // ----- Trả trước: hóa đơn nhận phòng (FR49, ca T7, S4) -----

    @Test
    public void lapTraTruoc_coHoaDonNhanPhong_chiTienPhongThangDau() {
        HopDong h = create();
        h.setCachThu(HopDong.CACH_THU_TRA_TRUOC);
        h.setNgayBatDau(thang(0) + "-01");
        long id = insert(h);
        List<HoaDon> ds = hoaDonDao.getByHopDong(id);
        assertEquals(1, ds.size());
        HoaDon hd = ds.get(0);
        assertEquals(HoaDon.LOAI_NHAN_PHONG, hd.getLoaiHoaDon());
        assertNull(hd.getKy());
        assertEquals(DateUtils.today(), hd.getNgayLap());
        assertEquals(1, hd.getDsChiTiet().size());
        assertEquals("Vào ngày 1 là đủ tháng", GIA, HoaDonCalculator.calcTongTien(hd));
        assertEquals(Long.valueOf(GIA), hd.getGiaThueDaDung());
        List<NhatKyHoatDong> nhatKy = nhatKyDao.getAll();
        assertEquals("Lập hợp đồng", nhatKy.get(0).getHanhDong());
        assertEquals("Lập hóa đơn", nhatKy.get(1).getHanhDong());
        assertEquals("Phòng B01, nhận phòng", nhatKy.get(1).getDoiTuong());
    }

    @Test
    public void lapTraSau_khongCoHoaDonNhanPhong() {
        long id = insert(create());
        assertTrue(hoaDonDao.getByHopDong(id).isEmpty());
    }

    /** FR47.1: vào giữa tháng thì sửa được tiền phòng, vào ngày 1 thì không. */
    @Test
    public void lapTraTruoc_suaTienPhong_chiKhiTinhTheoNgay() {
        HopDong h = create();
        h.setCachThu(HopDong.CACH_THU_TRA_TRUOC);
        h.setNgayBatDau(thang(0) + "-10");
        h.setNgayKetThuc(thang(12) + "-09");
        assertInputLoi(HoaDonManager.TRUONG_TIEN_PHONG, R.string.loi_tien_phong, () -> manager.insert(h, -1L));
        assertInputLoi(HoaDonManager.TRUONG_TIEN_PHONG, R.string.loi_tien_phong_qua_lon,
                () -> manager.insert(h, NhaTroManager.GIA_TOI_DA + 1));
        assertTrue("Ô sai thì không lưu cả hợp đồng", manager.getAll().isEmpty());
        manager.insert(h, 1_000_000L);
        assertEquals(1_000_000, HoaDonCalculator.calcTongTien(hoaDonDao.getAll().get(0)));
        assertEquals("Vẫn nhớ giá cả tháng", Long.valueOf(GIA), hoaDonDao.getAll().get(0).getGiaThueDaDung());

        HopDong tuNgay1 = create();
        tuNgay1.setIdPhong(idB02);
        tuNgay1.setIdNguoiDaiDien(idChiB02);
        tuNgay1.setCachThu(HopDong.CACH_THU_TRA_TRUOC);
        tuNgay1.setNgayBatDau(thang(0) + "-01");
        assertEquals(R.string.loi_tien_phong_du_thang,
                assertThrows(StateException.class, () -> manager.insert(tuNgay1, 1_000_000L)).getIdThongBao());
    }

    // ----- Xóa (FR30) -----

    @Test
    public void xoa_phongVeTrong_coNhatKy_lapLaiDuoc() {
        long id = insert(create());
        manager.delete(id);
        assertEquals(Phong.TRANG_THAI_TRONG, phongDao.getById(idB01).getTrangThai());
        assertNhatKyCuoi("Xóa hợp đồng", "Phòng B01");
        assertEquals(R.string.loi_khong_tim_thay_hop_dong,
                assertThrows(StateException.class, () -> manager.delete(id)).getIdThongBao());
        insert(create());
        assertEquals(1, manager.getByPhong(idB01).size());
        assertTrue(manager.getByPhong(idB02).isEmpty());
    }

    /** Ca M6, FR30.1: chưa thu tiền thì hóa đơn nhận phòng mất theo, đã thu thì từ chối. */
    @Test
    public void M6_xoaHopDongTraTruoc() {
        HopDong h = create();
        h.setCachThu(HopDong.CACH_THU_TRA_TRUOC);
        long daThu = insert(h);
        HoaDon nhanPhong = hoaDonDao.getByHopDong(daThu).get(0);
        ThuTienManager thuTienManager = new ThuTienManager(db, new FakeThanhToanDao(db, hoaDonDao), hoaDonDao,
                hopDongDao, new NhatKyLogger(nhatKyDao, session), session);
        ThanhToan tt = new ThanhToan();
        tt.setIdHoaDon(nhanPhong.getId());
        tt.setSoTien(1);
        tt.setNgayTra(DateUtils.today());
        tt.setHinhThuc(ThanhToan.HINH_THUC_TIEN_MAT);
        thuTienManager.insert(tt);
        assertEquals(R.string.loi_xoa_hop_dong_da_thu,
                assertThrows(StateException.class, () -> manager.delete(daThu)).getIdThongBao());
        assertEquals(1, hoaDonDao.getAll().size());

        thuTienManager.delete(thuTienManager.getThanhToan(nhanPhong.getId()).get(0).getId());
        manager.delete(daThu);
        assertTrue(hoaDonDao.getAll().isEmpty());
        assertTrue(manager.getAll().isEmpty());
        assertNhatKyCuoi("Xóa hợp đồng", "Phòng B01");
    }

    @Test
    public void xoa_daCoHoaDonTheoKy_tuChoi_khongMatGi() {
        HopDong h = create();
        h.setCachThu(HopDong.CACH_THU_TRA_TRUOC);
        h.setNgayBatDau(thang(-1) + "-10");
        long id = insert(h);
        addHoaDon(id, -1);
        assertEquals(R.string.loi_xoa_hop_dong_co_hoa_don,
                assertThrows(StateException.class, () -> manager.delete(id)).getIdThongBao());
        assertEquals(2, hoaDonDao.getAll().size());
        assertEquals(1, manager.getAll().size());
    }

    // ----- Hàm phụ -----

    private static String thangNay() {
        return DateUtils.getMonth(DateUtils.today());
    }

    /** 0 là tháng này, 1 là tháng sau, -1 là tháng trước. */
    private static String thang(int cachThangNay) {
        return NgayMau.thang(cachThangNay);
    }

    /** Đặt thẳng một hóa đơn theo kỳ đã lập vào "CSDL", ở đây chỉ cần có dòng tiền phòng. */
    private void addHoaDon(long idHopDong, int cachThangNay) {
        HoaDon hd = new HoaDon();
        hd.setIdHopDong(idHopDong);
        hd.setLoaiHoaDon(HoaDon.LOAI_THEO_KY);
        hd.setKy(thang(cachThangNay));
        hd.getDsChiTiet().add(new ChiTietHoaDon(ChiTietHoaDon.LOAI_TIEN_PHONG, GIA));
        db.runInTransaction(() -> hoaDonDao.insert(hd));
    }

    private void loginAs(String vaiTro) {
        TaiKhoan tk = new TaiKhoan();
        tk.setTenDangNhap("mau");
        tk.setVaiTro(vaiTro);
        session.setCurrent(tk);
    }

    private long addPhong(String ma) {
        Phong p = new Phong();
        p.setIdDayTro(1);
        p.setMaPhong(ma);
        p.setGiaNiemYet(GIA);
        nhaTroManager.savePhong(p);
        List<Phong> ds = phongDao.getAll();
        return ds.get(ds.size() - 1).getId();
    }

    private long addNguoi(String ten, long idPhong, String ngayRoi) {
        NguoiThue n = new NguoiThue();
        n.setHoTen(ten);
        n.setSoDienThoai("0900000000");
        n.setSoGiayTo("MAU");
        n.setIdPhong(idPhong);
        n.setNgayVao(NgayMau.cachHomNay(-20));
        n.setNgayRoi(ngayRoi);
        nhaTroManager.saveNguoiThue(n);
        for (NguoiThue daLuu : nhaTroManager.searchNguoiThue(ten)) {
            return daLuu.getId();
        }
        throw new AssertionError("Chưa lưu được " + ten);
    }

    private HopDong create() {
        HopDong h = new HopDong();
        h.setIdPhong(idB01);
        h.setIdNguoiDaiDien(idAn);
        h.setNgayBatDau(NgayMau.cachHomNay(-10));
        h.setNgayKetThuc(NgayMau.cachHomNay(355));
        h.setGiaMoi(GIA);
        h.setCachThu(HopDong.CACH_THU_TRA_SAU);
        h.setTienCoc(GIA);
        h.setSoXe(2);
        h.setChiSoDienBanDau(1250);
        h.setChiSoNuocBanDau(310);
        return h;
    }

    private long insert(HopDong h) {
        manager.insert(h, null);
        List<HopDong> ds = hopDongDao.getAll();
        return ds.get(ds.size() - 1).getId();
    }

    private static void assertInputLoi(String truong, int idThongBao, ThrowingRunnable viec) {
        InputException e = assertThrows(InputException.class, viec);
        assertEquals(truong, e.getTruong());
        assertEquals(idThongBao, e.getIdThongBao());
    }

    private void assertNhatKyCuoi(String hanhDong, String doiTuong) {
        List<NhatKyHoatDong> ds = nhatKyDao.getAll();
        NhatKyHoatDong nk = ds.get(ds.size() - 1);
        assertEquals(hanhDong, nk.getHanhDong());
        assertEquals(doiTuong, nk.getDoiTuong());
    }
}
