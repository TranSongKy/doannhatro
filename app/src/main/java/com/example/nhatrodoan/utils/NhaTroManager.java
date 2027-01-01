package com.example.nhatrodoan.utils;

import android.content.Context;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.database.DatabaseHelper;
import com.example.nhatrodoan.database.DayTroDao;
import com.example.nhatrodoan.database.NguoiThueDao;
import com.example.nhatrodoan.database.PhongDao;
import com.example.nhatrodoan.models.DayTro;
import com.example.nhatrodoan.models.NguoiThue;
import com.example.nhatrodoan.models.Phong;
import com.example.nhatrodoan.models.TaiKhoan;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Xử lý dãy, phòng, người thuê. Chỉ chủ trọ được dùng, hàm nào cũng kiểm quyền trước.
 * Cả ba không nằm trong danh sách phải ghi nhật ký (FR108.1).
 */
public class NhaTroManager {

    /** Tên các ô nhập, dùng khi báo ô nào sai. */
    public static final String TRUONG_TEN_DAY = "tenDay";
    public static final String TRUONG_DAY = "idDayTro";
    public static final String TRUONG_MA_PHONG = "maPhong";
    public static final String TRUONG_GIA = "giaNiemYet";
    public static final String TRUONG_HO_TEN = "hoTen";
    public static final String TRUONG_SO_DIEN_THOAI = "soDienThoai";
    public static final String TRUONG_SO_GIAY_TO = "soGiayTo";
    public static final String TRUONG_PHONG = "idPhong";
    public static final String TRUONG_NGAY_VAO = "ngayVao";
    public static final String TRUONG_NGAY_ROI = "ngayRoi";

    /** 100 triệu đồng một tháng. Chặn trường hợp gõ thừa nhiều số 0. */
    public static final long GIA_TOI_DA = 100_000_000L;

    private final DatabaseHelper dbHelper;
    private final DayTroDao dayTroDao;
    private final PhongDao phongDao;
    private final NguoiThueDao nguoiThueDao;
    private final SessionManager session;

    public NhaTroManager(Context context) {
        this(DatabaseHelper.getInstance(context), SessionManager.getInstance());
    }

    private NhaTroManager(DatabaseHelper dbHelper, SessionManager session) {
        this(dbHelper, new DayTroDao(dbHelper), new PhongDao(dbHelper),
                new NguoiThueDao(dbHelper), session);
    }

    /** Unit test dùng hàm tạo này để đưa DAO giả vào. */
    NhaTroManager(DatabaseHelper dbHelper, DayTroDao dayTroDao, PhongDao phongDao,
                  NguoiThueDao nguoiThueDao, SessionManager session) {
        this.dbHelper = dbHelper;
        this.dayTroDao = dayTroDao;
        this.phongDao = phongDao;
        this.nguoiThueDao = nguoiThueDao;
        this.session = session;
    }

    // ----- Dãy (FR04) -----

    public List<DayTro> getAllDayTro() {
        requireChuTro();
        return dayTroDao.getAll();
    }

    /**
     * Dãy kèm các phòng khớp, để hiện lên MH03 (FR08).
     * Dãy không có phòng nào khớp thì chỉ hiện khi không lọc trạng thái và tên dãy khớp từ khóa,
     * nhờ vậy dãy chưa có phòng vẫn sửa, xóa được.
     */
    public List<DayTro> searchDayTro(String tuKhoa, String trangThai) {
        List<Phong> dsPhong = searchPhong(tuKhoa, trangThai);
        List<DayTro> ketQua = new ArrayList<>();
        for (DayTro d : dayTroDao.getAll()) {
            d.setDsPhong(getPhongOfDay(dsPhong, d.getId()));
            boolean khopTenDay = trangThai == null && contains(d.getTenDay(), tuKhoa);
            if (khopTenDay || !d.getDsPhong().isEmpty()) {
                ketQua.add(d);
            }
        }
        return ketQua;
    }

    /** Thêm dãy khi id = 0, ngược lại là sửa. */
    public void saveDayTro(DayTro d) {
        requireChuTro();
        d.setTenDay(InputValidator.requireText(
                d.getTenDay(), TRUONG_TEN_DAY, R.string.loi_thieu_ten_day));
        dbHelper.runInTransaction(() -> {
            requireTenDayChuaDung(d);
            if (d.getId() == 0) {
                dayTroDao.insert(d);
            } else {
                requireDayTro(d.getId());
                dayTroDao.update(d);
            }
        });
    }

    /** Chỉ xóa dãy không còn phòng (FR04.1). */
    public void deleteDayTro(long id) {
        requireChuTro();
        // Kiểm và xóa chung một transaction, để không có phòng nào chen vào giữa hai bước.
        dbHelper.runInTransaction(() -> {
            if (phongDao.hasPhongInDay(id)) {
                throw new StateException(R.string.loi_xoa_day_con_phong);
            }
            dayTroDao.delete(id);
        });
    }

    // ----- Phòng (FR05, FR08, FR09) -----

    /**
     * Phòng khớp từ khóa (theo tên dãy hoặc mã phòng) và đúng trạng thái đang lọc.
     *
     * @param tuKhoa    rỗng là không tìm theo chữ
     * @param trangThai null là mọi trạng thái
     */
    public List<Phong> searchPhong(String tuKhoa, String trangThai) {
        requireChuTro();
        List<Phong> ketQua = new ArrayList<>();
        for (Phong p : phongDao.getAll()) {
            boolean khopTuKhoa = contains(p.getTenDay(), tuKhoa) || contains(p.getMaPhong(), tuKhoa);
            boolean khopTrangThai = trangThai == null || trangThai.equals(p.getTrangThai());
            if (khopTuKhoa && khopTrangThai) {
                ketQua.add(p);
            }
        }
        return ketQua;
    }

    public Phong getPhong(long id) {
        requireChuTro();
        return requirePhong(id);
    }

    /** Thêm phòng khi id = 0, ngược lại là sửa. Giá thuê trong hợp đồng cũ không đổi theo. */
    public void savePhong(Phong p) {
        requireChuTro();
        if (p.getIdDayTro() == 0) {
            throw new InputException(TRUONG_DAY, R.string.loi_thieu_day);
        }
        p.setMaPhong(InputValidator.requireText(
                p.getMaPhong(), TRUONG_MA_PHONG, R.string.loi_thieu_ma_phong));
        InputValidator.requirePositive(p.getGiaNiemYet(), TRUONG_GIA, R.string.loi_gia_phong);
        if (p.getGiaNiemYet() > GIA_TOI_DA) {
            throw new InputException(TRUONG_GIA, R.string.loi_gia_phong_qua_lon);
        }
        dbHelper.runInTransaction(() -> {
            requireDayTro(p.getIdDayTro());
            requireMaPhongChuaDung(p);
            if (p.getId() == 0) {
                phongDao.insert(p);
            } else {
                requirePhong(p.getId());
                phongDao.update(p);
            }
        });
    }

    /** Chỉ xóa phòng chưa từng có hợp đồng, người thuê, sự cố (FR05.1). */
    public void deletePhong(long id) {
        requireChuTro();
        dbHelper.runInTransaction(() -> {
            if (phongDao.hasHopDong(id)) {
                throw new StateException(R.string.loi_xoa_phong_co_hop_dong);
            }
            if (phongDao.hasNguoiThue(id)) {
                throw new StateException(R.string.loi_xoa_phong_co_nguoi_thue);
            }
            if (phongDao.hasSuCo(id)) {
                throw new StateException(R.string.loi_xoa_phong_co_su_co);
            }
            phongDao.delete(id);
        });
    }

    /** Chỉ đổi được khi phòng không có hợp đồng còn hiệu lực (FR09.1). */
    public void updateBaoTri(long idPhong, boolean baoTri) {
        requireChuTro();
        dbHelper.runInTransaction(() -> {
            if (Phong.TRANG_THAI_DANG_THUE.equals(requirePhong(idPhong).getTrangThai())) {
                throw new StateException(R.string.loi_bao_tri_dang_thue);
            }
            phongDao.updateBaoTri(idPhong, baoTri);
        });
    }

    // ----- Người thuê (FR11, FR13) -----

    /**
     * Người thuê có tên, số điện thoại hoặc mã phòng chứa từ khóa.
     * Người đang ở đứng trước, người đã rời đứng sau (FR13.1).
     *
     * @param tuKhoa rỗng là lấy tất cả
     */
    public List<NguoiThue> searchNguoiThue(String tuKhoa) {
        requireChuTro();
        List<NguoiThue> ketQua = new ArrayList<>();
        for (NguoiThue n : nguoiThueDao.getAll()) {
            if (contains(n.getHoTen(), tuKhoa) || contains(n.getSoDienThoai(), tuKhoa)
                    || contains(n.getMaPhong(), tuKhoa)) {
                ketQua.add(n);
            }
        }
        return ketQua;
    }

    public NguoiThue getNguoiThue(long id) {
        requireChuTro();
        return requireNguoiThue(id);
    }

    /** Thêm người thuê khi id = 0, ngược lại là sửa. */
    public void saveNguoiThue(NguoiThue n) {
        requireChuTro();
        requireNhapDu(n);
        dbHelper.runInTransaction(() -> {
            requirePhong(n.getIdPhong());
            if (n.getId() == 0) {
                nguoiThueDao.insert(n);
            } else {
                requireNguoiDaiDienOLai(n);
                nguoiThueDao.update(n);
            }
        });
    }

    /** Chỉ xóa người chưa từng đứng tên hợp đồng, chưa gửi sự cố, chưa có tài khoản (FR11.1). */
    public void deleteNguoiThue(long id) {
        requireChuTro();
        dbHelper.runInTransaction(() -> {
            if (nguoiThueDao.hasHopDong(id)) {
                throw new StateException(R.string.loi_xoa_nguoi_thue_co_hop_dong);
            }
            // Ai gửi sự cố cũng có tài khoản, nên kiểm sự cố trước để báo lý do sát hơn.
            if (nguoiThueDao.hasSuCo(id)) {
                throw new StateException(R.string.loi_xoa_nguoi_thue_co_su_co);
            }
            if (nguoiThueDao.hasTaiKhoan(id)) {
                throw new StateException(R.string.loi_xoa_nguoi_thue_co_tai_khoan);
            }
            nguoiThueDao.delete(id);
        });
    }

    /** KT1 và KT4. Cắt luôn khoảng trắng thừa ở hai đầu. */
    private void requireNhapDu(NguoiThue n) {
        n.setHoTen(InputValidator.requireText(
                n.getHoTen(), TRUONG_HO_TEN, R.string.loi_thieu_ho_ten));
        n.setSoDienThoai(InputValidator.requireText(
                n.getSoDienThoai(), TRUONG_SO_DIEN_THOAI, R.string.loi_thieu_so_dien_thoai));
        n.setSoGiayTo(InputValidator.requireText(
                n.getSoGiayTo(), TRUONG_SO_GIAY_TO, R.string.loi_thieu_so_giay_to));
        if (n.getIdPhong() == 0) {
            throw new InputException(TRUONG_PHONG, R.string.loi_thieu_phong);
        }
        InputValidator.requireText(n.getNgayVao(), TRUONG_NGAY_VAO, R.string.loi_thieu_ngay_vao);
        if (n.isDaRoi()) {
            InputValidator.requireDateOrder(n.getNgayVao(), n.getNgayRoi(), true,
                    TRUONG_NGAY_ROI, R.string.loi_ngay_roi_truoc_ngay_vao);
            // Có ngày rời là vào nhóm "đã rời" ngay, nên chưa tới ngày thì chưa được ghi.
            InputValidator.requireDateOrder(n.getNgayRoi(), getHomNay(), true,
                    TRUONG_NGAY_ROI, R.string.loi_ngay_roi_sau_hom_nay);
        }
    }

    /**
     * Người đang đứng tên hợp đồng còn hiệu lực thì chưa ghi được ngày rời (FR11.2) và chưa chuyển
     * được phòng, vì người đại diện phải đang ở đúng phòng của hợp đồng (KT7).
     */
    private void requireNguoiDaiDienOLai(NguoiThue dangLuu) {
        NguoiThue hienTai = requireNguoiThue(dangLuu.getId());
        if (!nguoiThueDao.hasHopDongConHieuLuc(dangLuu.getId())) {
            return;
        }
        if (dangLuu.isDaRoi()) {
            throw new StateException(R.string.loi_roi_khi_dang_dung_ten);
        }
        if (dangLuu.getIdPhong() != hienTai.getIdPhong()) {
            throw new StateException(R.string.loi_chuyen_phong_khi_dang_dung_ten);
        }
    }

    // ----- Hàm phụ -----

    private void requireChuTro() {
        session.requireRole(TaiKhoan.VAI_TRO_CHU_TRO);
    }

    private Phong requirePhong(long id) {
        Phong p = phongDao.getById(id);
        if (p == null) {
            throw new StateException(R.string.loi_khong_tim_thay_phong);
        }
        return p;
    }

    /** Để riêng một hàm cho unit test thay bằng ngày cố định. */
    String getHomNay() {
        return FormatUtils.toNgay(Calendar.getInstance());
    }

    private NguoiThue requireNguoiThue(long id) {
        NguoiThue n = nguoiThueDao.getById(id);
        if (n == null) {
            throw new StateException(R.string.loi_khong_tim_thay_nguoi_thue);
        }
        return n;
    }

    private void requireDayTro(long id) {
        for (DayTro d : dayTroDao.getAll()) {
            if (d.getId() == id) {
                return;
            }
        }
        throw new StateException(R.string.loi_khong_tim_thay_day);
    }

    /** So mã để khi sửa không tự báo trùng với chính nó. */
    private void requireTenDayChuaDung(DayTro dangLuu) {
        for (DayTro d : dayTroDao.getAll()) {
            if (d.getId() != dangLuu.getId() && isSame(d.getTenDay(), dangLuu.getTenDay())) {
                throw new InputException(TRUONG_TEN_DAY, R.string.loi_trung_ten_day);
            }
        }
    }

    private void requireMaPhongChuaDung(Phong dangLuu) {
        for (Phong p : phongDao.getAll()) {
            if (p.getId() != dangLuu.getId() && isSame(p.getMaPhong(), dangLuu.getMaPhong())) {
                throw new InputException(TRUONG_MA_PHONG, R.string.loi_trung_ma_phong);
            }
        }
    }

    private static List<Phong> getPhongOfDay(List<Phong> dsPhong, long idDayTro) {
        List<Phong> ketQua = new ArrayList<>();
        for (Phong p : dsPhong) {
            if (p.getIdDayTro() == idDayTro) {
                ketQua.add(p);
            }
        }
        return ketQua;
    }

    private static boolean contains(String chu, String tuKhoa) {
        return normalize(chu).contains(normalize(tuKhoa));
    }

    private static boolean isSame(String a, String b) {
        return normalize(a).equals(normalize(b));
    }

    /**
     * Đưa về chữ thường để "DÃY A" khớp "Dãy A". Làm bằng Java vì LIKE của SQLite chỉ đổi được
     * chữ không dấu, lại coi % và _ là ký tự đại diện.
     * NFC: cùng chữ "ã" có máy lưu một ký tự, có máy lưu "a" và dấu ngã, gộp về một kiểu rồi mới so.
     */
    private static String normalize(String chu) {
        return Normalizer.normalize(chu.trim(), Normalizer.Form.NFC).toLowerCase(Locale.ROOT);
    }
}
