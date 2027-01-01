package com.example.nhatrodoan.utils;

import android.content.Context;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.database.CauHinhDao;
import com.example.nhatrodoan.database.ChiSoDienNuocDao;
import com.example.nhatrodoan.database.DatabaseHelper;
import com.example.nhatrodoan.database.DichVuDao;
import com.example.nhatrodoan.database.HopDongDao;
import com.example.nhatrodoan.database.NhatKyHoatDongDao;
import com.example.nhatrodoan.models.CauHinh;
import com.example.nhatrodoan.models.ChiSoDienNuoc;
import com.example.nhatrodoan.models.DichVu;
import com.example.nhatrodoan.models.HopDong;
import com.example.nhatrodoan.models.NhacChot;
import com.example.nhatrodoan.models.TaiKhoan;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Xử lý những thứ làm nên hóa đơn: bảng giá (MD05), chỉ số điện nước (MD06), hóa đơn (MD07).
 * Chỉ chủ trọ được dùng, hàm nào cũng kiểm quyền trước.
 */
public class HoaDonManager {

    /** Tên hai ô chỉ số, dùng khi báo ô nào sai. */
    public static final String TRUONG_CHI_SO_DIEN = "chiSoDien";
    public static final String TRUONG_CHI_SO_NUOC = "chiSoNuoc";

    private final DatabaseHelper dbHelper;
    private final DichVuDao dichVuDao;
    private final HopDongDao hopDongDao;
    private final ChiSoDienNuocDao chiSoDao;
    private final CauHinhDao cauHinhDao;
    private final NhatKyLogger nhatKy;
    private final SessionManager session;

    public HoaDonManager(Context context) {
        this(DatabaseHelper.getInstance(context), SessionManager.getInstance());
    }

    private HoaDonManager(DatabaseHelper dbHelper, SessionManager session) {
        this(dbHelper, new DichVuDao(dbHelper), new HopDongDao(dbHelper), new ChiSoDienNuocDao(dbHelper),
                new CauHinhDao(dbHelper), new NhatKyLogger(new NhatKyHoatDongDao(dbHelper), session), session);
    }

    /** Unit test dùng hàm tạo này để đưa DAO giả vào. */
    HoaDonManager(DatabaseHelper dbHelper, DichVuDao dichVuDao, HopDongDao hopDongDao,
                  ChiSoDienNuocDao chiSoDao, CauHinhDao cauHinhDao, NhatKyLogger nhatKy, SessionManager session) {
        this.dbHelper = dbHelper;
        this.dichVuDao = dichVuDao;
        this.hopDongDao = hopDongDao;
        this.chiSoDao = chiSoDao;
        this.cauHinhDao = cauHinhDao;
        this.nhatKy = nhatKy;
        this.session = session;
    }

    // ----- Bảng giá dịch vụ (FR32) -----

    /** Đủ 5 dịch vụ. Đơn giá là null khi chưa lưu bảng giá lần nào. */
    public List<DichVu> getBangGia() {
        requireChuTro();
        return dichVuDao.getAll();
    }

    /**
     * Lưu cả 5 đơn giá một lần, lỗi giữa chừng thì không giá nào đổi.
     * Hóa đơn đã lập không bị ảnh hưởng, vì MD07 chép đơn giá vào từng dòng hóa đơn lúc lập (FR32.1).
     */
    public void saveBangGia(List<DichVu> ds) {
        requireChuTro();
        for (DichVu d : ds) {
            requireDonGia(d);
        }
        dbHelper.runInTransaction(() -> {
            for (DichVu d : ds) {
                dichVuDao.update(d);
            }
            nhatKy.log("Sửa bảng giá", "Giá dịch vụ");
        });
    }

    /** KT5: từ 0 trở lên. Tên ô bị sai chính là loại dịch vụ. */
    private static void requireDonGia(DichVu d) {
        String loai = d.getLoaiDichVu();
        long gia = d.getDonGia() == null ? -1 : d.getDonGia();
        InputValidator.requireNotNegative(gia, loai, getLoiDonGia(loai));
        if (gia > NhaTroManager.GIA_TOI_DA) {
            throw new InputException(loai, R.string.loi_don_gia_qua_lon);
        }
    }

    private static int getLoiDonGia(String loaiDichVu) {
        switch (loaiDichVu) {
            case DichVu.LOAI_DIEN:
                return R.string.loi_gia_dien;
            case DichVu.LOAI_NUOC:
                return R.string.loi_gia_nuoc;
            case DichVu.LOAI_INTERNET:
                return R.string.loi_gia_internet;
            case DichVu.LOAI_RAC:
                return R.string.loi_gia_rac;
            default:
                return R.string.loi_gia_gui_xe;
        }
    }

    // ----- Đọc chỉ số điện nước (FR35.1, FR35.2) -----

    /** Các tháng chọn được: từ tháng này lùi về tháng bắt đầu của hợp đồng sớm nhất. Chưa có hợp đồng thì rỗng. */
    public List<String> getCacKy() {
        requireChuTro();
        String thangNay = getThangNay();
        String dau = thangNay;
        boolean coHopDong = false;
        for (HopDong h : hopDongDao.getAll()) {
            if (isDaBatDau(h)) {
                String kyDau = getKyDau(h);
                coHopDong = true;
                dau = kyDau.compareTo(dau) < 0 ? kyDau : dau;
            }
        }
        List<String> ds = new ArrayList<>();
        for (String ky = thangNay; coHopDong && ky.compareTo(dau) >= 0; ky = DateUtils.getPreviousMonth(ky)) {
            ds.add(ky);
        }
        return ds;
    }

    /** Kỳ mở sẵn khi vào màn: kỳ gần nhất đã tới ngày chốt. Mọi hợp đồng mới bắt đầu tháng này thì là tháng này. */
    public String getKyMacDinh() {
        List<String> cacKy = getCacKy();
        CauHinh ch = cauHinhDao.get();
        String ky = ch == null ? DateUtils.getPreviousMonth(getThangNay())
                : HoaDonCalculator.getKyToiNgayChot(ch.getNgayChotMacDinh(), DateUtils.today());
        return cacKy.contains(ky) ? ky : getThangNay();
    }

    /** Mọi phòng có hợp đồng trong kỳ: chưa chốt đứng trước, rồi theo mã phòng. */
    public List<ChiSoDienNuoc> getChiSoTheoKy(String ky) {
        requireChuTro();
        Map<Long, List<ChiSoDienNuoc>> daChot = new HashMap<>();
        for (ChiSoDienNuoc c : chiSoDao.getAll()) {
            daChot.computeIfAbsent(c.getIdHopDong(), id -> new ArrayList<>()).add(c);
        }
        List<ChiSoDienNuoc> ketQua = new ArrayList<>();
        for (HopDong h : hopDongDao.getAll()) {
            if (isKyChotDuoc(h, ky)) {
                ketQua.add(createChiSo(h, ky, daChot.getOrDefault(h.getId(), Collections.emptyList())));
            }
        }
        // So boolean thì false đứng trước true.
        ketQua.sort(Comparator.comparing(ChiSoDienNuoc::isDaChot).thenComparing(ChiSoDienNuoc::getMaPhong));
        return ketQua;
    }

    /** Lời nhắc ở trang chính (FR105.1). Trả về null khi chưa có cấu hình hoặc không còn phòng nào chưa chốt. */
    public NhacChot getNhacChot() {
        requireChuTro();
        CauHinh ch = cauHinhDao.get();
        if (ch == null) {
            return null;
        }
        String ky = HoaDonCalculator.getKyToiNgayChot(ch.getNgayChotMacDinh(), DateUtils.today());
        int chuaChot = 0;
        for (ChiSoDienNuoc c : getChiSoTheoKy(ky)) {
            if (!c.isDaChot()) {
                chuaChot++;
            }
        }
        return chuaChot == 0 ? null : new NhacChot(ky, ch.getNgayChotMacDinh(), chuaChot);
    }

    /**
     * Ghép chỉ số của một hợp đồng trong một kỳ, tự lấy chỉ số cũ: kỳ đầu lấy chỉ số lúc nhận phòng,
     * kỳ sau lấy chỉ số mới của kỳ liền trước (FR35.2).
     *
     * @param daChot các kỳ đã chốt của hợp đồng này, kỳ cũ trước
     */
    private static ChiSoDienNuoc createChiSo(HopDong h, String ky, List<ChiSoDienNuoc> daChot) {
        ChiSoDienNuoc ketQua = new ChiSoDienNuoc();
        ketQua.setIdHopDong(h.getId());
        ketQua.setKy(ky);
        ketQua.setMaPhong(h.getMaPhong());
        ketQua.setTenNguoiDaiDien(h.getTenNguoiDaiDien());
        ketQua.setKyDau(ky.equals(getKyDau(h)));
        ketQua.setChiSoDienCu(h.getChiSoDienBanDau());
        ketQua.setChiSoNuocCu(h.getChiSoNuocBanDau());

        String kyCanChot = getKyDau(h);
        for (ChiSoDienNuoc c : daChot) {
            if (c.getKy().compareTo(ky) < 0) {
                ketQua.setChiSoDienCu(c.getChiSoDienMoi());
                ketQua.setChiSoNuocCu(c.getChiSoNuocMoi());
                kyCanChot = DateUtils.getNextMonth(c.getKy());
            } else if (c.getKy().equals(ky)) {
                ketQua.setId(c.getId());
                ketQua.setChiSoDienMoi(c.getChiSoDienMoi());
                ketQua.setChiSoNuocMoi(c.getChiSoNuocMoi());
            }
        }
        if (!ketQua.isDaChot() && !kyCanChot.equals(ky)) {
            ketQua.setKyConThieu(kyCanChot);
        }
        return ketQua;
    }

    // ----- Chốt và sửa chỉ số (FR35, FR38) -----

    /** Chốt một kỳ. Phải chốt lần lượt từng tháng, vì chỉ số cũ lấy từ tháng liền trước. */
    public void insertChiSo(ChiSoDienNuoc c) {
        requireChuTro();
        dbHelper.runInTransaction(() -> {
            HopDong h = requireHopDong(c.getIdHopDong());
            if (!isKyChotDuoc(h, c.getKy())) {
                throw new StateException(R.string.loi_ky_ngoai_hop_dong, FormatUtils.formatMonth(c.getKy()));
            }
            ChiSoDienNuoc hienTai = createChiSo(h, c.getKy(), chiSoDao.getByHopDong(h.getId()));
            if (hienTai.isDaChot()) {
                throw new StateException(R.string.loi_ky_da_chot, FormatUtils.formatMonth(c.getKy()));
            }
            if (hienTai.getKyConThieu() != null) {
                throw new StateException(
                        R.string.loi_chua_chot_ky_truoc, FormatUtils.formatMonth(hienTai.getKyConThieu()));
            }
            requireKhongNhoHon(c.getChiSoDienMoi(), hienTai.getChiSoDienCu(),
                    TRUONG_CHI_SO_DIEN, R.string.loi_chi_so_dien);
            requireKhongNhoHon(c.getChiSoNuocMoi(), hienTai.getChiSoNuocCu(),
                    TRUONG_CHI_SO_NUOC, R.string.loi_chi_so_nuoc);
            chiSoDao.insert(c);
        });
    }

    /** Sửa kỳ đã chốt, cả của hợp đồng đã kết thúc. Kỳ sau đang dùng số này làm chỉ số cũ nên phải kiểm cả hai phía. */
    public void updateChiSo(ChiSoDienNuoc c) {
        requireChuTro();
        dbHelper.runInTransaction(() -> {
            HopDong h = requireHopDong(c.getIdHopDong());
            List<ChiSoDienNuoc> daChot = chiSoDao.getByHopDong(h.getId());
            ChiSoDienNuoc hienTai = createChiSo(h, c.getKy(), daChot);
            if (!hienTai.isDaChot()) {
                throw new StateException(R.string.loi_ky_chua_chot, FormatUtils.formatMonth(c.getKy()));
            }
            // MD07: từ chối khi hóa đơn kỳ sau đã dùng chỉ số này làm chỉ số cũ (FR38.1).
            requireKhongNhoHon(c.getChiSoDienMoi(), hienTai.getChiSoDienCu(),
                    TRUONG_CHI_SO_DIEN, R.string.loi_chi_so_dien);
            requireKhongNhoHon(c.getChiSoNuocMoi(), hienTai.getChiSoNuocCu(),
                    TRUONG_CHI_SO_NUOC, R.string.loi_chi_so_nuoc);
            requireKhongVuotKySau(c.getChiSoDienMoi(), c.getChiSoNuocMoi(), DateUtils.getNextMonth(c.getKy()), daChot);
            chiSoDao.update(c);
            // MD07: kỳ này đã có hóa đơn thì tính lại hóa đơn đó theo đơn giá đã lưu (FR38.3).
            nhatKy.log("Sửa chỉ số",
                    "Phòng " + h.getMaPhong() + ", tháng " + FormatUtils.formatMonth(c.getKy()));
        });
    }

    /** Sửa chỉ số lúc nhận phòng, vốn là chỉ số cũ của kỳ đầu (FR38.2). */
    public void updateChiSoBanDau(long idHopDong, int chiSoDien, int chiSoNuoc) {
        requireChuTro();
        InputValidator.requireNotNegative(chiSoDien, TRUONG_CHI_SO_DIEN, R.string.loi_chi_so_dien);
        InputValidator.requireNotNegative(chiSoNuoc, TRUONG_CHI_SO_NUOC, R.string.loi_chi_so_nuoc);
        dbHelper.runInTransaction(() -> {
            HopDong h = requireHopDong(idHopDong);
            // MD07: từ chối khi hợp đồng đã có từ hai hóa đơn có tiền điện nước (FR38.2), có một thì tính lại (FR38.3).
            requireKhongVuotKySau(chiSoDien, chiSoNuoc, getKyDau(h), chiSoDao.getByHopDong(idHopDong));
            hopDongDao.updateChiSoBanDau(idHopDong, chiSoDien, chiSoNuoc);
            nhatKy.log("Sửa chỉ số", "Phòng " + h.getMaPhong() + ", lúc nhận phòng");
        });
    }

    /** KT1 và FR35.3. Câu lỗi nêu chỉ số cũ để chủ trọ đối chiếu với đồng hồ. */
    private static void requireKhongNhoHon(int chiSoMoi, int chiSoCu, String truong, int idLoiThieu) {
        InputValidator.requireNotNegative(chiSoMoi, truong, idLoiThieu);
        if (chiSoMoi < chiSoCu) {
            throw new InputException(truong, R.string.loi_chi_so_nho_hon, chiSoCu);
        }
    }

    /** FR35.3: chỉ số sửa xong không được làm kỳ liền sau bị âm. Kỳ sau chưa chốt thì không có gì để kiểm. */
    private static void requireKhongVuotKySau(int chiSoDien, int chiSoNuoc, String kySau,
                                              List<ChiSoDienNuoc> daChot) {
        for (ChiSoDienNuoc c : daChot) {
            if (!c.getKy().equals(kySau)) {
                continue;
            }
            String thang = FormatUtils.formatMonth(kySau);
            if (chiSoDien > c.getChiSoDienMoi()) {
                throw new InputException(
                        TRUONG_CHI_SO_DIEN, R.string.loi_chi_so_vuot_ky_sau, c.getChiSoDienMoi(), thang);
            }
            if (chiSoNuoc > c.getChiSoNuocMoi()) {
                throw new InputException(
                        TRUONG_CHI_SO_NUOC, R.string.loi_chi_so_vuot_ky_sau, c.getChiSoNuocMoi(), thang);
            }
        }
    }

    // ----- Hàm phụ -----

    private void requireChuTro() {
        session.requireRole(TaiKhoan.VAI_TRO_CHU_TRO);
    }

    private HopDong requireHopDong(long id) {
        HopDong h = hopDongDao.getById(id);
        if (h == null) {
            throw new StateException(R.string.loi_khong_tim_thay_hop_dong);
        }
        return h;
    }

    /**
     * QT1: kỳ đầu là tháng bắt đầu hợp đồng, kỳ cuối là tháng trả phòng.
     * Tháng chưa tới, hoặc hợp đồng lập trước mà khách chưa vào ở, thì chưa chốt được.
     */
    private static boolean isKyChotDuoc(HopDong h, String ky) {
        boolean daTraPhong = h.getNgayTraPhong() != null
                && ky.compareTo(DateUtils.getMonth(h.getNgayTraPhong())) > 0;
        return isDaBatDau(h) && ky.compareTo(getKyDau(h)) >= 0
                && ky.compareTo(getThangNay()) <= 0 && !daTraPhong;
    }

    private static boolean isDaBatDau(HopDong h) {
        return h.getNgayBatDau().compareTo(DateUtils.today()) <= 0;
    }

    private static String getKyDau(HopDong h) {
        return DateUtils.getMonth(h.getNgayBatDau());
    }

    private static String getThangNay() {
        return DateUtils.getMonth(DateUtils.today());
    }
}
