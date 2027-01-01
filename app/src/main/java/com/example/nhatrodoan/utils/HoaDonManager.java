package com.example.nhatrodoan.utils;

import android.content.Context;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.database.CauHinhDao;
import com.example.nhatrodoan.database.ChiSoDienNuocDao;
import com.example.nhatrodoan.database.DatabaseHelper;
import com.example.nhatrodoan.database.DichVuDao;
import com.example.nhatrodoan.database.HoaDonDao;
import com.example.nhatrodoan.database.HopDongDao;
import com.example.nhatrodoan.database.NhatKyHoatDongDao;
import com.example.nhatrodoan.models.CauHinh;
import com.example.nhatrodoan.models.ChiSoDienNuoc;
import com.example.nhatrodoan.models.ChiTietHoaDon;
import com.example.nhatrodoan.models.DichVu;
import com.example.nhatrodoan.models.HoaDon;
import com.example.nhatrodoan.models.HopDong;
import com.example.nhatrodoan.models.NhacChot;
import com.example.nhatrodoan.models.TaiKhoan;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Xử lý những thứ làm nên hóa đơn: bảng giá (MD05), chỉ số điện nước (MD06), hóa đơn (MD07).
 * Chỉ chủ trọ được dùng, hàm nào cũng kiểm quyền trước.
 */
public class HoaDonManager {

    /** Tên hai ô chỉ số, dùng khi báo ô nào sai. */
    public static final String TRUONG_CHI_SO_DIEN = "chiSoDien";
    public static final String TRUONG_CHI_SO_NUOC = "chiSoNuoc";
    /** Ô sửa tiền phòng tính theo ngày, ở bản xem trước và ở form hợp đồng trả trước. */
    public static final String TRUONG_TIEN_PHONG = "tienPhong";

    private final DatabaseHelper dbHelper;
    private final DichVuDao dichVuDao;
    private final HopDongDao hopDongDao;
    private final ChiSoDienNuocDao chiSoDao;
    private final CauHinhDao cauHinhDao;
    private final HoaDonDao hoaDonDao;
    private final NhatKyLogger nhatKy;
    private final SessionManager session;

    public HoaDonManager(Context context) {
        this(DatabaseHelper.getInstance(context), SessionManager.getInstance());
    }

    private HoaDonManager(DatabaseHelper dbHelper, SessionManager session) {
        this(dbHelper, new DichVuDao(dbHelper), new HopDongDao(dbHelper), new ChiSoDienNuocDao(dbHelper),
                new CauHinhDao(dbHelper), new HoaDonDao(dbHelper),
                new NhatKyLogger(new NhatKyHoatDongDao(dbHelper), session), session);
    }

    /** Unit test dùng hàm tạo này để đưa DAO giả vào. */
    HoaDonManager(DatabaseHelper dbHelper, DichVuDao dichVuDao, HopDongDao hopDongDao,
                  ChiSoDienNuocDao chiSoDao, CauHinhDao cauHinhDao, HoaDonDao hoaDonDao,
                  NhatKyLogger nhatKy, SessionManager session) {
        this.dbHelper = dbHelper;
        this.dichVuDao = dichVuDao;
        this.hopDongDao = hopDongDao;
        this.chiSoDao = chiSoDao;
        this.cauHinhDao = cauHinhDao;
        this.hoaDonDao = hoaDonDao;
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
     * Hóa đơn đã lập không bị ảnh hưởng, vì đơn giá được chép vào từng khoản lúc lập (FR32.1).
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
        Map<Long, List<ChiSoDienNuoc>> daChot = groupChiSo();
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

    /**
     * Sửa kỳ đã chốt, cả của hợp đồng đã kết thúc. Kỳ sau đang dùng số này làm chỉ số cũ nên phải kiểm cả hai phía.
     * Kỳ này đã có hóa đơn thì hóa đơn được tính lại theo (FR38.3).
     *
     * @return true khi có hóa đơn vừa được tính lại, để màn hình báo cho chủ trọ biết
     */
    public boolean updateChiSo(ChiSoDienNuoc c) {
        requireChuTro();
        boolean[] daTinhLai = new boolean[1];
        dbHelper.runInTransaction(() -> {
            HopDong h = requireHopDong(c.getIdHopDong());
            List<ChiSoDienNuoc> daChot = chiSoDao.getByHopDong(h.getId());
            ChiSoDienNuoc hienTai = createChiSo(h, c.getKy(), daChot);
            if (!hienTai.isDaChot()) {
                throw new StateException(R.string.loi_ky_chua_chot, FormatUtils.formatMonth(c.getKy()));
            }
            List<HoaDon> dsHoaDon = hoaDonDao.getByHopDong(h.getId());
            requireChuaThanhSoCu(c.getKy(), dsHoaDon);
            requireKhongNhoHon(c.getChiSoDienMoi(), hienTai.getChiSoDienCu(),
                    TRUONG_CHI_SO_DIEN, R.string.loi_chi_so_dien);
            requireKhongNhoHon(c.getChiSoNuocMoi(), hienTai.getChiSoNuocCu(),
                    TRUONG_CHI_SO_NUOC, R.string.loi_chi_so_nuoc);
            requireKhongVuotKySau(c.getChiSoDienMoi(), c.getChiSoNuocMoi(), DateUtils.getNextMonth(c.getKy()), daChot);
            chiSoDao.update(c);
            daTinhLai[0] = updateHoaDonTheoChiSo(h, c.getKy(), dsHoaDon);
            nhatKy.log("Sửa chỉ số",
                    "Phòng " + h.getMaPhong() + ", tháng " + FormatUtils.formatMonth(c.getKy()));
        });
        return daTinhLai[0];
    }

    /**
     * Sửa chỉ số lúc nhận phòng, vốn là chỉ số cũ của kỳ đầu (FR38.2). Hóa đơn kỳ đầu đã lập thì được tính lại.
     *
     * @return true khi có hóa đơn vừa được tính lại
     */
    public boolean updateChiSoBanDau(long idHopDong, int chiSoDien, int chiSoNuoc) {
        requireChuTro();
        InputValidator.requireNotNegative(chiSoDien, TRUONG_CHI_SO_DIEN, R.string.loi_chi_so_dien);
        InputValidator.requireNotNegative(chiSoNuoc, TRUONG_CHI_SO_NUOC, R.string.loi_chi_so_nuoc);
        boolean[] daTinhLai = new boolean[1];
        dbHelper.runInTransaction(() -> {
            HopDong h = requireHopDong(idHopDong);
            List<HoaDon> dsHoaDon = hoaDonDao.getByHopDong(idHopDong);
            if (countTheoChiSo(dsHoaDon) > 1) {
                throw new StateException(R.string.loi_so_nhan_phong_da_dung);
            }
            requireKhongVuotKySau(chiSoDien, chiSoNuoc, getKyDau(h), chiSoDao.getByHopDong(idHopDong));
            hopDongDao.updateChiSoBanDau(idHopDong, chiSoDien, chiSoNuoc);
            h.setChiSoDienBanDau(chiSoDien);
            h.setChiSoNuocBanDau(chiSoNuoc);
            daTinhLai[0] = updateHoaDonTheoChiSo(h, getKyDau(h), dsHoaDon);
            nhatKy.log("Sửa chỉ số", "Phòng " + h.getMaPhong() + ", lúc nhận phòng");
        });
        return daTinhLai[0];
    }

    /** FR38.1: hóa đơn kỳ sau đã lấy chỉ số này làm số cũ, sửa nữa thì hai hóa đơn không khớp nhau. */
    private static void requireChuaThanhSoCu(String ky, List<HoaDon> dsHoaDon) {
        for (HoaDon hd : dsHoaDon) {
            if (hd.getKy() != null && hd.getKy().compareTo(ky) > 0) {
                throw new StateException(R.string.loi_chi_so_da_thanh_so_cu, FormatUtils.formatMonth(hd.getKy()));
            }
        }
    }

    /** Hóa đơn nhận phòng không thuộc kỳ nào và không có tiền điện nước nên không tính. */
    private static int countTheoChiSo(List<HoaDon> dsHoaDon) {
        int dem = 0;
        for (HoaDon hd : dsHoaDon) {
            dem += hd.getKy() == null ? 0 : 1;
        }
        return dem;
    }

    /** FR38.3. Gọi sau khi đã lưu chỉ số mới. Trả về false khi kỳ đó chưa có hóa đơn. */
    private boolean updateHoaDonTheoChiSo(HopDong h, String ky, List<HoaDon> dsHoaDon) {
        for (HoaDon hd : dsHoaDon) {
            if (ky.equals(hd.getKy())) {
                // MD09: từ chối nếu tính lại làm số cần hoàn còn lại nhỏ hơn 0đ (FR65.2).
                HoaDonCalculator.updateTheoChiSo(hd, createChiSo(h, ky, chiSoDao.getByHopDong(h.getId())));
                hoaDonDao.update(hd);
                return true;
            }
        }
        return false;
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

    // ----- Đọc hóa đơn -----

    /** Các tháng có hóa đơn hoặc lập được hóa đơn, mới đứng trước. Chưa có hợp đồng nào thì rỗng. */
    public List<String> getCacKyHoaDon() {
        // TreeSet tự xếp thứ tự và bỏ tháng trùng.
        TreeSet<String> cacKy = new TreeSet<>(Comparator.reverseOrder());
        cacKy.addAll(getCacKy());
        // Hợp đồng trả trước lập sớm: khách chưa vào ở nhưng đã có hóa đơn nhận phòng.
        for (HoaDon hd : getAll()) {
            cacKy.add(getThang(hd));
        }
        return new ArrayList<>(cacKy);
    }

    /** Tháng mở sẵn: tháng vừa qua, vì hóa đơn chỉ lập được khi tháng đã hết (FR40.3). */
    public String getKyHoaDonMacDinh() {
        List<String> cacKy = getCacKyHoaDon();
        String thangTruoc = DateUtils.getPreviousMonth(getThangNay());
        if (cacKy.contains(thangTruoc)) {
            return thangTruoc;
        }
        return cacKy.isEmpty() || cacKy.contains(getThangNay()) ? getThangNay() : cacKy.get(0);
    }

    /** Mọi hóa đơn đã lập, trong cùng hợp đồng thì cũ đứng trước. */
    public List<HoaDon> getAll() {
        requireChuTro();
        List<HoaDon> ds = hoaDonDao.getAll();
        setHopDong(ds, hopDongDao.getAll());
        return ds;
    }

    /** Gắn hợp đồng vào từng hóa đơn, để biết mã phòng, người đại diện và hạn đóng. */
    static void setHopDong(List<HoaDon> ds, List<HopDong> dsHopDong) {
        Map<Long, HopDong> theoId = new HashMap<>();
        for (HopDong h : dsHopDong) {
            theoId.put(h.getId(), h);
        }
        for (HoaDon hd : ds) {
            hd.setHopDong(theoId.get(hd.getIdHopDong()));
        }
    }

    /**
     * Danh sách của một tháng, theo mã phòng: phòng chưa lập đứng trước, kèm việc còn phải làm,
     * rồi tới hóa đơn đã lập. Hóa đơn nhận phòng nằm ở tháng khách vào ở.
     */
    public List<HoaDon> getHoaDonTheoKy(String ky) {
        requireChuTro();
        Map<Long, List<HoaDon>> daLap = new HashMap<>();
        for (HoaDon hd : getAll()) {
            daLap.computeIfAbsent(hd.getIdHopDong(), id -> new ArrayList<>()).add(hd);
        }
        Map<Long, List<ChiSoDienNuoc>> daChot = groupChiSo();
        boolean duGia = isDuGia(dichVuDao.getAll());

        List<HoaDon> ketQua = new ArrayList<>();
        for (HopDong h : hopDongDao.getAll()) {
            List<HoaDon> cuaHopDong = daLap.getOrDefault(h.getId(), Collections.emptyList());
            for (HoaDon hd : cuaHopDong) {
                if (getThang(hd).equals(ky)) {
                    ketQua.add(hd);
                }
            }
            if (isKyLapDuoc(h, ky) && ky.compareTo(getKyCanLap(h, cuaHopDong)) >= 0) {
                ketQua.add(createChuaLap(h, ky, cuaHopDong,
                        daChot.getOrDefault(h.getId(), Collections.emptyList()), duGia));
            }
        }
        ketQua.sort(Comparator.comparing(HoaDon::isDaLap).thenComparing(hd -> hd.getHopDong().getMaPhong()));
        return ketQua;
    }

    public HoaDon getById(long id) {
        requireChuTro();
        HoaDon hd = requireHoaDon(id);
        hd.setHopDong(requireHopDong(hd.getIdHopDong()));
        return hd;
    }

    /** Tên nhà trọ ghi trên hóa đơn chia sẻ, null khi Admin chưa lưu cấu hình (FR57.1). */
    public String getTenNhaTro() {
        requireChuTro();
        CauHinh ch = cauHinhDao.get();
        return ch == null ? null : ch.getTenNhaTro();
    }

    // ----- Lập hóa đơn theo kỳ (FR40, FR45, FR47) -----

    /** Bản xem trước, chưa ghi gì vào CSDL (FR40.7). */
    public HoaDon previewTheoKy(long idHopDong, String ky) {
        requireChuTro();
        return createTheoKy(idHopDong, ky);
    }

    /**
     * Lưu hóa đơn. Mọi số đều tính lại từ CSDL chứ không lấy từ màn hình, trừ tiền phòng chủ trọ đã sửa.
     *
     * @param tienPhongDaSua null là giữ số app tính. Chỉ sửa được khi tiền phòng tính theo ngày (FR47.1)
     * @return mã của hóa đơn vừa lưu
     */
    public long insertTheoKy(long idHopDong, String ky, Long tienPhongDaSua) {
        requireChuTro();
        long[] id = new long[1];
        dbHelper.runInTransaction(() -> {
            HoaDon hd = createTheoKy(idHopDong, ky);
            setTienPhongDaSua(hd, tienPhongDaSua);
            id[0] = hoaDonDao.insert(hd);
            nhatKy.log("Lập hóa đơn", getTenHoaDon(hd));
        });
        return id[0];
    }

    private HoaDon createTheoKy(long idHopDong, String ky) {
        HopDong h = requireHopDong(idHopDong);
        String thang = FormatUtils.formatMonth(ky);
        String ngaySomNhat = HoaDonCalculator.getNgayLapSomNhat(ky);
        if (ngaySomNhat.compareTo(DateUtils.today()) > 0) {
            throw new StateException(
                    R.string.loi_hoa_don_chua_het_thang, thang, FormatUtils.formatDate(ngaySomNhat));
        }
        if (!isKyLapDuoc(h, ky)) {
            throw new StateException(R.string.loi_ky_ngoai_hop_dong, thang);
        }
        List<HoaDon> daLap = hoaDonDao.getByHopDong(idHopDong);
        if (ky.compareTo(getKyCanLap(h, daLap)) < 0) {
            throw new StateException(R.string.loi_hoa_don_da_lap, thang);
        }
        List<ChiSoDienNuoc> daChot = chiSoDao.getByHopDong(idHopDong);
        List<DichVu> bangGia = dichVuDao.getAll();
        requireXongViecTruoc(createChuaLap(h, ky, daLap, daChot, isDuGia(bangGia)));
        return HoaDonCalculator.createTheoKy(h, createChiSo(h, ky, daChot), bangGia, DateUtils.today());
    }

    /** Dòng của phòng chưa lập, kèm việc đầu tiên phải làm trước: kỳ trước (FR40.2), chỉ số, rồi bảng giá (KT6). */
    private static HoaDon createChuaLap(HopDong h, String ky, List<HoaDon> daLap,
                                        List<ChiSoDienNuoc> daChot, boolean duGia) {
        HoaDon hd = new HoaDon();
        hd.setIdHopDong(h.getId());
        hd.setHopDong(h);
        hd.setLoaiHoaDon(HoaDon.LOAI_THEO_KY);
        hd.setKy(ky);
        hd.setKyCanLamTruoc(ky);
        String kyCanLap = getKyCanLap(h, daLap);
        if (!kyCanLap.equals(ky)) {
            hd.setCanLamTruoc(HoaDon.CAN_LAP_KY_TRUOC);
            hd.setKyCanLamTruoc(kyCanLap);
        } else if (!createChiSo(h, ky, daChot).isDaChot()) {
            hd.setCanLamTruoc(HoaDon.CAN_CHOT_CHI_SO);
        } else if (!duGia) {
            hd.setCanLamTruoc(HoaDon.CAN_LUU_BANG_GIA);
        }
        return hd;
    }

    private static void requireXongViecTruoc(HoaDon chuaLap) {
        if (chuaLap.getCanLamTruoc() == null) {
            return;
        }
        String thang = FormatUtils.formatMonth(chuaLap.getKyCanLamTruoc());
        switch (chuaLap.getCanLamTruoc()) {
            case HoaDon.CAN_LAP_KY_TRUOC:
                throw new StateException(R.string.loi_hoa_don_ky_truoc, thang);
            case HoaDon.CAN_CHOT_CHI_SO:
                throw new StateException(R.string.loi_hoa_don_chua_chot, thang);
            default:
                throw new StateException(R.string.loi_hoa_don_thieu_gia);
        }
    }

    /** Thay tiền phòng app tính bằng số chủ trọ đã thỏa thuận với người thuê (FR47.1). Ô để trống được đọc thành -1. */
    static void setTienPhongDaSua(HoaDon hd, Long tienPhong) {
        if (tienPhong == null) {
            return;
        }
        HopDong h = hd.getHopDong();
        if (!HoaDonCalculator.isTinhTheoNgay(h, HoaDonCalculator.getThangTienPhong(h, hd))) {
            throw new StateException(R.string.loi_tien_phong_du_thang);
        }
        InputValidator.requireNotNegative(tienPhong, TRUONG_TIEN_PHONG, R.string.loi_tien_phong);
        if (tienPhong > NhaTroManager.GIA_TOI_DA) {
            throw new InputException(TRUONG_TIEN_PHONG, R.string.loi_tien_phong_qua_lon);
        }
        hd.getChiTiet(ChiTietHoaDon.LOAI_TIEN_PHONG).setThanhTien(tienPhong);
    }

    // ----- Xóa hóa đơn lập sai (FR94) -----

    /** Chỉ xóa được hóa đơn mới nhất, để các kỳ không bị hổng ở giữa. */
    public void delete(long id) {
        requireChuTro();
        dbHelper.runInTransaction(() -> {
            HoaDon hd = getById(id);
            requireXoaDuoc(hd, hoaDonDao.getByHopDong(hd.getIdHopDong()));
            // MD09: xóa hóa đơn cuối thì gỡ luôn ngày trả phòng, chỉ số cuối và khoản giảm nó đã tạo (FR94.1).
            hoaDonDao.delete(id);
            nhatKy.log("Xóa hóa đơn", getTenHoaDon(hd));
        });
    }

    private static void requireXoaDuoc(HoaDon hd, List<HoaDon> cungHopDong) {
        HopDong h = hd.getHopDong();
        if (HoaDon.LOAI_NHAN_PHONG.equals(hd.getLoaiHoaDon())) {
            throw new StateException(R.string.loi_xoa_hoa_don_nhan_phong);
        }
        if (h.isDaKetThuc()) {
            throw new StateException(R.string.loi_hop_dong_da_ket_thuc);
        }
        HoaDon moiNhat = cungHopDong.get(cungHopDong.size() - 1);
        if (moiNhat.getId() != hd.getId()) {
            throw new StateException(R.string.loi_xoa_hoa_don_cu, FormatUtils.formatMonth(moiNhat.getKy()));
        }
        if (hd.getDaThu() > 0) {
            throw new StateException(R.string.loi_xoa_hoa_don_da_thu);
        }
        if (hd.getKhoanGiam() > 0 || hd.getTienPhongNgayConLai() != null) {
            throw new StateException(R.string.loi_xoa_hoa_don_co_khoan_giam);
        }
        requireLapLaiDungGia(hd);
    }

    /** FR94.3: hợp đồng chỉ nhớ lần đổi giá gần nhất. Giá cũ hơn đã quên thì lập lại sẽ ra sai tiền. */
    private static void requireLapLaiDungGia(HoaDon hd) {
        // Hóa đơn cuối của khách trả trước không có tiền phòng (FR45.2) nên không có giá để so.
        if (hd.getGiaThueDaDung() == null) {
            return;
        }
        HopDong h = hd.getHopDong();
        long giaHienTai = HoaDonCalculator.getGiaThue(h, HoaDonCalculator.getThangTienPhong(h, hd));
        if (hd.getGiaThueDaDung() != giaHienTai) {
            throw new StateException(R.string.loi_xoa_hoa_don_khac_gia,
                    FormatUtils.formatMoney(hd.getGiaThueDaDung()), FormatUtils.formatMoney(giaHienTai));
        }
    }

    // ----- Hàm phụ -----

    private HoaDon requireHoaDon(long id) {
        HoaDon hd = hoaDonDao.getById(id);
        if (hd == null) {
            throw new StateException(R.string.loi_khong_tim_thay_hoa_don);
        }
        return hd;
    }

    /** Hợp đồng đã có ngày trả phòng thì kỳ cuối là việc của hóa đơn cuối (FR50), không lập theo kỳ nữa. */
    private static boolean isKyLapDuoc(HopDong h, String ky) {
        return isKyChotDuoc(h, ky) && ky.compareTo(getThangNay()) < 0
                && h.getNgayTraPhong() == null && !h.isDaKetThuc();
    }

    /** Kỳ kế tiếp phải lập: liền sau hóa đơn mới nhất, chưa có hóa đơn theo kỳ nào thì là kỳ đầu (FR40.2). */
    private static String getKyCanLap(HopDong h, List<HoaDon> daLap) {
        String ky = getKyDau(h);
        for (HoaDon hd : daLap) {
            if (hd.getKy() != null) {
                ky = DateUtils.getNextMonth(hd.getKy());
            }
        }
        return ky;
    }

    private static boolean isDuGia(List<DichVu> bangGia) {
        for (DichVu d : bangGia) {
            if (d.getDonGia() == null) {
                return false;
            }
        }
        return true;
    }

    /** Tháng để xếp hóa đơn vào danh sách. */
    private static String getThang(HoaDon hd) {
        return hd.getKy() == null ? getKyDau(hd.getHopDong()) : hd.getKy();
    }

    /** Tên hóa đơn trong nhật ký. */
    static String getTenHoaDon(HoaDon hd) {
        String phan = hd.getKy() == null ? "nhận phòng" : "tháng " + FormatUtils.formatMonth(hd.getKy());
        return "Phòng " + hd.getHopDong().getMaPhong() + ", " + phan;
    }

    private Map<Long, List<ChiSoDienNuoc>> groupChiSo() {
        Map<Long, List<ChiSoDienNuoc>> theoHopDong = new HashMap<>();
        for (ChiSoDienNuoc c : chiSoDao.getAll()) {
            theoHopDong.computeIfAbsent(c.getIdHopDong(), id -> new ArrayList<>()).add(c);
        }
        return theoHopDong;
    }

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
