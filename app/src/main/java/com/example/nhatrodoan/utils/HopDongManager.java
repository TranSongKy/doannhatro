package com.example.nhatrodoan.utils;

import android.content.Context;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.database.DatabaseHelper;
import com.example.nhatrodoan.database.HoaDonDao;
import com.example.nhatrodoan.database.HopDongDao;
import com.example.nhatrodoan.database.NguoiThueDao;
import com.example.nhatrodoan.database.NhatKyHoatDongDao;
import com.example.nhatrodoan.database.PhongDao;
import com.example.nhatrodoan.models.ChiTietHoaDon;
import com.example.nhatrodoan.models.HoaDon;
import com.example.nhatrodoan.models.HopDong;
import com.example.nhatrodoan.models.NguoiThue;
import com.example.nhatrodoan.models.Phong;
import com.example.nhatrodoan.models.TaiKhoan;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Xử lý hợp đồng. Chỉ chủ trọ được dùng, hàm nào cũng kiểm quyền trước.
 * Lập, sửa, xóa đều ghi nhật ký trong cùng transaction (FR108.1).
 */
public class HopDongManager {

    /** Tên các ô nhập, dùng khi báo ô nào sai. */
    public static final String TRUONG_PHONG = "idPhong";
    public static final String TRUONG_NGUOI_DAI_DIEN = "idNguoiDaiDien";
    public static final String TRUONG_NGAY_BAT_DAU = "ngayBatDau";
    public static final String TRUONG_NGAY_KET_THUC = "ngayKetThuc";
    public static final String TRUONG_GIA_THUE = "giaMoi";
    public static final String TRUONG_THANG_AP_DUNG = "thangApDung";
    public static final String TRUONG_CACH_THU = "cachThu";
    public static final String TRUONG_TIEN_COC = "tienCoc";
    public static final String TRUONG_SO_XE = "soXe";
    public static final String TRUONG_CHI_SO_DIEN = "chiSoDienBanDau";
    public static final String TRUONG_CHI_SO_NUOC = "chiSoNuocBanDau";

    /** Đổi giá chọn được xa nhất là chừng này tháng sau tháng này (FR22.2). */
    private static final int SO_THANG_CHON_TRUOC = 12;

    private final DatabaseHelper dbHelper;
    private final HopDongDao hopDongDao;
    private final PhongDao phongDao;
    private final NguoiThueDao nguoiThueDao;
    private final HoaDonDao hoaDonDao;
    private final NhatKyLogger nhatKy;
    private final SessionManager session;

    public HopDongManager(Context context) {
        this(DatabaseHelper.getInstance(context), SessionManager.getInstance());
    }

    private HopDongManager(DatabaseHelper dbHelper, SessionManager session) {
        this(dbHelper, new HopDongDao(dbHelper), new PhongDao(dbHelper), new NguoiThueDao(dbHelper),
                new HoaDonDao(dbHelper), new NhatKyLogger(new NhatKyHoatDongDao(dbHelper), session), session);
    }

    /** Unit test dùng hàm tạo này để đưa DAO giả vào. */
    HopDongManager(DatabaseHelper dbHelper, HopDongDao hopDongDao, PhongDao phongDao,
                   NguoiThueDao nguoiThueDao, HoaDonDao hoaDonDao, NhatKyLogger nhatKy, SessionManager session) {
        this.dbHelper = dbHelper;
        this.hopDongDao = hopDongDao;
        this.phongDao = phongDao;
        this.nguoiThueDao = nguoiThueDao;
        this.hoaDonDao = hoaDonDao;
        this.nhatKy = nhatKy;
        this.session = session;
    }

    // ----- Đọc (FR08.1, FR19) -----

    /** Còn hiệu lực đứng trước, sắp theo ngày kết thúc. Đã kết thúc đứng sau. */
    public List<HopDong> getAll() {
        requireChuTro();
        return setSoNgayConLai(hopDongDao.getAll());
    }

    /** Mọi hợp đồng của một phòng, cả đã kết thúc (FR08.1). */
    public List<HopDong> getByPhong(long idPhong) {
        requireChuTro();
        return setSoNgayConLai(hopDongDao.getByPhong(idPhong));
    }

    public HopDong getById(long id) {
        requireChuTro();
        return requireHopDong(id);
    }

    /** Hợp đồng còn hiệu lực, còn từ 0 tới 30 ngày là hết hạn (FR19). */
    public List<HopDong> getSapHetHan() {
        List<HopDong> ketQua = new ArrayList<>();
        for (HopDong h : getAll()) {
            if (HopDong.TRANG_THAI_SAP_HET_HAN.equals(h.getTrangThai())) {
                ketQua.add(h);
            }
        }
        return ketQua;
    }

    /** Người đang ở phòng này, để chọn người đại diện (KT7). */
    public List<NguoiThue> getNguoiDangO(long idPhong) {
        requireChuTro();
        return nguoiThueDao.getDangOByPhong(idPhong);
    }

    // ----- Lập (FR16) -----

    /**
     * Lưu xong thì phòng tự thành "đang thuê", vì trạng thái phòng tính từ bảng HopDong (FR09).
     * Cách thu trả trước thì có luôn hóa đơn nhận phòng (FR49), lỗi giữa chừng thì không lưu cái nào.
     *
     * @param tienPhongDaSua tiền phòng tháng đầu của khách trả trước khi chủ trọ đã sửa (FR47.1),
     *                       null là để app tính
     */
    public void insert(HopDong h, Long tienPhongDaSua) {
        requireChuTro();
        requireNhapDu(h);
        dbHelper.runInTransaction(() -> {
            Phong p = requirePhongTrong(h.getIdPhong());
            requireDangO(h.getIdNguoiDaiDien(), h.getIdPhong());
            h.setMaPhong(p.getMaPhong());
            if (!HopDong.CACH_THU_TRA_TRUOC.equals(h.getCachThu())) {
                hopDongDao.insert(h);
                nhatKy.log("Lập hợp đồng", "Phòng " + p.getMaPhong());
                return;
            }
            HoaDon nhanPhong = HoaDonCalculator.createNhanPhong(h, DateUtils.today());
            HoaDonManager.setTienPhongDaSua(nhanPhong, tienPhongDaSua);
            nhanPhong.setIdHopDong(hopDongDao.insert(h));
            nhatKy.log("Lập hợp đồng", "Phòng " + p.getMaPhong());
            hoaDonDao.insert(nhanPhong);
            nhatKy.log("Lập hóa đơn", HoaDonManager.getTenHoaDon(nhanPhong));
        });
    }

    // ----- Sửa trên chính hợp đồng đang có (FR21, FR22) -----

    /** Gia hạn. Ngày mới phải sau ngày bắt đầu (KT4). */
    public void updateNgayKetThuc(long id, String ngayKetThuc) {
        updateConHieuLuc(id, "ngày kết thúc", h -> {
            InputValidator.requireText(ngayKetThuc, TRUONG_NGAY_KET_THUC, R.string.loi_thieu_ngay_ket_thuc);
            InputValidator.requireDateOrder(h.getNgayBatDau(), ngayKetThuc, false,
                    TRUONG_NGAY_KET_THUC, R.string.loi_ngay_ket_thuc);
            h.setNgayKetThuc(ngayKetThuc);
        });
    }

    /** Hóa đơn đã lập giữ số xe cũ, vì hóa đơn lưu số lượng của riêng nó (FR21.1). */
    public void updateSoXe(long id, int soXe) {
        updateConHieuLuc(id, "số xe", h -> {
            InputValidator.requireNotNegative(soXe, TRUONG_SO_XE, R.string.loi_so_xe);
            h.setSoXe(soXe);
        });
    }

    public void updateNguoiDaiDien(long id, long idNguoiThue) {
        updateConHieuLuc(id, "người đại diện", h -> {
            requireDangO(idNguoiThue, h.getIdPhong());
            h.setIdNguoiDaiDien(idNguoiThue);
        });
    }

    /**
     * Đổi giá thuê từ một tháng (FR22). Hợp đồng chỉ nhớ giá trước, giá mới và tháng áp dụng, nên phải phân biệt:
     * giá mới lần trước đã lên hóa đơn thì đây là lần đổi mới, giá đó thành giá trước;
     * chưa lên hóa đơn nào thì đây là sửa lại chính lần trước, giá trước giữ nguyên.
     */
    public void updateGiaThue(long id, long giaMoi, String thangApDung) {
        updateConHieuLuc(id, "giá thuê", h -> {
            requireGiaThue(giaMoi);
            String thangChuaCoHoaDon = getThangChuaCoHoaDon(h);
            requireThangApDung(h, thangApDung, thangChuaCoHoaDon);
            boolean giaCuDaLenHoaDon = h.getThangApDung() != null
                    && h.getThangApDung().compareTo(thangChuaCoHoaDon) < 0;
            if (h.getThangApDung() == null || giaCuDaLenHoaDon) {
                h.setGiaTruoc(h.getGiaMoi());
            } else {
                requireDoiThangDuoc(h, thangApDung);
            }
            h.setGiaMoi(giaMoi);
            h.setThangApDung(thangApDung);
        });
    }

    /** Tháng đã có hóa đơn tiền phòng thì không đổi giá được nữa (FR22.1). Ngoài 12 tháng thì báo chọn lại (FR22.2). */
    private static void requireThangApDung(HopDong h, String thang, String thangChuaCoHoaDon) {
        String thangBatDau = DateUtils.getMonth(h.getNgayBatDau());
        if (thang != null && thang.compareTo(thangBatDau) >= 0 && thang.compareTo(thangChuaCoHoaDon) < 0) {
            throw new InputException(
                    TRUONG_THANG_AP_DUNG, R.string.loi_thang_da_co_hoa_don, FormatUtils.formatMonth(thang));
        }
        if (!getCacThang(h, thangChuaCoHoaDon).contains(thang)) {
            throw new InputException(TRUONG_THANG_AP_DUNG, R.string.loi_thang_ap_dung);
        }
    }

    /**
     * Giá lần trước đang áp dụng mà chưa lên hóa đơn: dời sang tháng khác thì các tháng ở giữa tụt về giá cũ hơn,
     * hóa đơn của chúng sẽ thiếu tiền. Chọn nhầm tháng thì đưa giá về bằng giá trước, khi đó hai giá
     * như nhau nên dời tháng không làm đổi tiền tháng nào.
     */
    private static void requireDoiThangDuoc(HopDong h, String thangMoi) {
        String thangCu = h.getThangApDung();
        boolean dangApDung = thangCu.compareTo(DateUtils.getMonth(DateUtils.today())) <= 0;
        if (dangApDung && !thangCu.equals(thangMoi) && h.getGiaMoi() != h.getGiaTruoc()) {
            throw new StateException(R.string.loi_gia_chua_len_hoa_don,
                    FormatUtils.formatMonth(thangCu), FormatUtils.formatMoney(h.getGiaTruoc()));
        }
    }

    /** Các tháng chọn được khi đổi giá: từ tháng đầu tiên chưa có hóa đơn tiền phòng tới 12 tháng sau tháng này. */
    public List<String> getThangCoTheDoiGia(long idHopDong) {
        requireChuTro();
        HopDong h = requireHopDong(idHopDong);
        return getCacThang(h, getThangChuaCoHoaDon(h));
    }

    /** Hợp đồng chưa bắt đầu thì 12 tháng tính từ tháng bắt đầu (FR22.2). */
    private static List<String> getCacThang(HopDong h, String dau) {
        String cuoi = max(DateUtils.getMonth(DateUtils.today()), DateUtils.getMonth(h.getNgayBatDau()));
        for (int i = 0; i < SO_THANG_CHON_TRUOC; i++) {
            cuoi = DateUtils.getNextMonth(cuoi);
        }
        List<String> ds = new ArrayList<>();
        for (String t = dau; t.compareTo(cuoi) <= 0; t = DateUtils.getNextMonth(t)) {
            ds.add(t);
        }
        return ds;
    }

    /** Hóa đơn phải lập lần lượt, nên các tháng trước tháng này đều đã có tiền phòng, từ tháng này trở đi thì chưa. */
    private String getThangChuaCoHoaDon(HopDong h) {
        String thang = DateUtils.getMonth(h.getNgayBatDau());
        for (HoaDon hd : hoaDonDao.getByHopDong(h.getId())) {
            if (hd.getChiTiet(ChiTietHoaDon.LOAI_TIEN_PHONG) != null) {
                thang = max(thang, DateUtils.getNextMonth(HoaDonCalculator.getThangTienPhong(h, hd)));
            }
        }
        return thang;
    }

    // ----- Xóa hợp đồng nhập sai (FR30) -----

    /**
     * Hóa đơn nhận phòng bị xóa kèm (FR94.2). Chỉ số điện nước tự mất theo (ON DELETE CASCADE),
     * phòng tự về "trống".
     */
    public void delete(long id) {
        requireChuTro();
        dbHelper.runInTransaction(() -> {
            HopDong h = requireConHieuLuc(id);
            List<HoaDon> dsHoaDon = hoaDonDao.getByHopDong(id);
            requireChiCoHoaDonNhanPhong(dsHoaDon);
            // Khóa ngoại của bảng HoaDon không cho xóa hợp đồng khi còn hóa đơn, nên phải xóa hóa đơn trước.
            for (HoaDon hd : dsHoaDon) {
                hoaDonDao.delete(hd.getId());
            }
            hopDongDao.delete(id);
            nhatKy.log("Xóa hợp đồng", "Phòng " + h.getMaPhong());
        });
    }

    /** FR30.1. */
    private static void requireChiCoHoaDonNhanPhong(List<HoaDon> dsHoaDon) {
        for (HoaDon hd : dsHoaDon) {
            if (!HoaDon.LOAI_NHAN_PHONG.equals(hd.getLoaiHoaDon())) {
                throw new StateException(R.string.loi_xoa_hop_dong_co_hoa_don);
            }
            if (hd.getDaThu() > 0) {
                throw new StateException(R.string.loi_xoa_hop_dong_da_thu);
            }
        }
    }

    // ----- Kiểm dữ liệu -----

    /** KT1, KT4, KT5, theo đúng thứ tự các ô trên form. */
    private static void requireNhapDu(HopDong h) {
        if (h.getIdPhong() == 0) {
            throw new InputException(TRUONG_PHONG, R.string.loi_hop_dong_thieu_phong);
        }
        if (h.getIdNguoiDaiDien() == 0) {
            throw new InputException(TRUONG_NGUOI_DAI_DIEN, R.string.loi_thieu_nguoi_dai_dien);
        }
        InputValidator.requireText(h.getNgayBatDau(), TRUONG_NGAY_BAT_DAU, R.string.loi_thieu_ngay_bat_dau);
        InputValidator.requireText(h.getNgayKetThuc(), TRUONG_NGAY_KET_THUC, R.string.loi_thieu_ngay_ket_thuc);
        InputValidator.requireDateOrder(h.getNgayBatDau(), h.getNgayKetThuc(), false,
                TRUONG_NGAY_KET_THUC, R.string.loi_ngay_ket_thuc);
        requireGiaThue(h.getGiaMoi());
        InputValidator.requireText(h.getCachThu(), TRUONG_CACH_THU, R.string.loi_thieu_cach_thu);
        InputValidator.requireNotNegative(h.getTienCoc(), TRUONG_TIEN_COC, R.string.loi_tien_coc);
        InputValidator.requireNotNegative(h.getSoXe(), TRUONG_SO_XE, R.string.loi_so_xe);
        InputValidator.requireNotNegative(
                h.getChiSoDienBanDau(), TRUONG_CHI_SO_DIEN, R.string.loi_chi_so_dien);
        InputValidator.requireNotNegative(
                h.getChiSoNuocBanDau(), TRUONG_CHI_SO_NUOC, R.string.loi_chi_so_nuoc);
    }

    /** Cùng mức tối đa với giá phòng (KT5). */
    private static void requireGiaThue(long gia) {
        InputValidator.requirePositive(gia, TRUONG_GIA_THUE, R.string.loi_gia_thue);
        if (gia > NhaTroManager.GIA_TOI_DA) {
            throw new InputException(TRUONG_GIA_THUE, R.string.loi_gia_thue_qua_lon);
        }
    }

    /** FR16.1. Danh sách trên form có thể đã cũ, nên phải đọc lại ngay lúc ghi. */
    private Phong requirePhongTrong(long idPhong) {
        Phong p = phongDao.getById(idPhong);
        if (p == null || !Phong.TRANG_THAI_TRONG.equals(p.getTrangThai())) {
            throw new InputException(TRUONG_PHONG, R.string.loi_phong_khong_trong);
        }
        return p;
    }

    /** KT7, FR21.2. */
    private void requireDangO(long idNguoiThue, long idPhong) {
        NguoiThue n = nguoiThueDao.getById(idNguoiThue);
        if (n == null || n.isDaRoi() || n.getIdPhong() != idPhong) {
            throw new InputException(TRUONG_NGUOI_DAI_DIEN, R.string.loi_dai_dien_khong_o_phong);
        }
    }

    // ----- Hàm phụ -----

    /**
     * Khung chung của bốn kiểu sửa: đọc hợp đồng, thay phần cần thay, ghi lại, ghi nhật ký.
     *
     * @param phanSua tên phần được sửa, ghi vào nhật ký. Không ghi số tiền.
     */
    private void updateConHieuLuc(long id, String phanSua, Consumer<HopDong> thayDoi) {
        requireChuTro();
        dbHelper.runInTransaction(() -> {
            HopDong h = requireConHieuLuc(id);
            thayDoi.accept(h);
            hopDongDao.update(h);
            nhatKy.log("Sửa hợp đồng", "Phòng " + h.getMaPhong() + " (" + phanSua + ")");
        });
    }

    private void requireChuTro() {
        session.requireRole(TaiKhoan.VAI_TRO_CHU_TRO);
    }

    private HopDong requireHopDong(long id) {
        HopDong h = hopDongDao.getById(id);
        if (h == null) {
            throw new StateException(R.string.loi_khong_tim_thay_hop_dong);
        }
        setSoNgayConLai(h, DateUtils.today());
        return h;
    }

    private HopDong requireConHieuLuc(long id) {
        HopDong h = requireHopDong(id);
        if (h.isDaKetThuc()) {
            throw new StateException(R.string.loi_hop_dong_da_ket_thuc);
        }
        return h;
    }

    private static List<HopDong> setSoNgayConLai(List<HopDong> ds) {
        String homNay = DateUtils.today();
        for (HopDong h : ds) {
            setSoNgayConLai(h, homNay);
        }
        return ds;
    }

    private static void setSoNgayConLai(HopDong h, String homNay) {
        h.setSoNgayConLai(DateUtils.countDays(homNay, h.getNgayKetThuc()));
    }

    private static String max(String a, String b) {
        return a.compareTo(b) >= 0 ? a : b;
    }
}
