package com.example.nhatrodoan.utils;

import android.content.Context;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.database.DatabaseHelper;
import com.example.nhatrodoan.database.HoaDonDao;
import com.example.nhatrodoan.database.HopDongDao;
import com.example.nhatrodoan.database.NhatKyHoatDongDao;
import com.example.nhatrodoan.database.ThanhToanDao;
import com.example.nhatrodoan.models.HoaDon;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.models.ThanhToan;

import java.util.Comparator;
import java.util.List;

/** Xử lý thu tiền và công nợ (MD08). Chỉ chủ trọ được dùng, hàm nào cũng kiểm quyền trước. */
public class ThuTienManager {

    /** Tên các ô trong hộp ghi thu, dùng khi báo ô nào sai. */
    public static final String TRUONG_SO_TIEN = "soTien";
    public static final String TRUONG_NGAY_TRA = "ngayTra";
    public static final String TRUONG_HINH_THUC = "hinhThuc";

    private final DatabaseHelper dbHelper;
    private final ThanhToanDao thanhToanDao;
    private final HoaDonDao hoaDonDao;
    private final HopDongDao hopDongDao;
    private final NhatKyLogger nhatKy;
    private final SessionManager session;

    public ThuTienManager(Context context) {
        this(DatabaseHelper.getInstance(context), SessionManager.getInstance());
    }

    private ThuTienManager(DatabaseHelper dbHelper, SessionManager session) {
        this(dbHelper, new ThanhToanDao(dbHelper), new HoaDonDao(dbHelper), new HopDongDao(dbHelper),
                new NhatKyLogger(new NhatKyHoatDongDao(dbHelper), session), session);
    }

    /** Unit test dùng hàm tạo này để đưa DAO giả vào. */
    ThuTienManager(DatabaseHelper dbHelper, ThanhToanDao thanhToanDao, HoaDonDao hoaDonDao,
                   HopDongDao hopDongDao, NhatKyLogger nhatKy, SessionManager session) {
        this.dbHelper = dbHelper;
        this.thanhToanDao = thanhToanDao;
        this.hoaDonDao = hoaDonDao;
        this.hopDongDao = hopDongDao;
        this.nhatKy = nhatKy;
        this.session = session;
    }

    // ----- Ghi và xóa lần thu (FR58, FR66) -----

    /** Các lần trả của một hóa đơn, mới đứng trước. */
    public List<ThanhToan> getThanhToan(long idHoaDon) {
        requireChuTro();
        return thanhToanDao.getByHoaDon(idHoaDon);
    }

    /**
     * Ghi một lần thu. Số còn lại đọc lại từ CSDL ngay trong transaction chứ không tin số trên màn hình,
     * nên bấm hai lần hay mở hai màn cũng không thu quá.
     */
    public void insert(ThanhToan tt) {
        requireChuTro();
        InputValidator.requirePositive(tt.getSoTien(), TRUONG_SO_TIEN, R.string.loi_so_tien_thu);
        InputValidator.requireText(tt.getNgayTra(), TRUONG_NGAY_TRA, R.string.loi_thieu_ngay_tra);
        // KT4: tiền đã nhận thì ngày trả không thể ở tương lai. Ghi bù ngày đã qua thì được.
        InputValidator.requireDateOrder(tt.getNgayTra(), DateUtils.today(), true,
                TRUONG_NGAY_TRA, R.string.loi_ngay_tra_tuong_lai);
        requireHinhThuc(tt.getHinhThuc());
        dbHelper.runInTransaction(() -> {
            HoaDon hd = requireHoaDon(tt.getIdHoaDon());
            long conLai = HoaDonCalculator.calcConLai(hd);
            if (conLai == 0) {
                throw new StateException(R.string.loi_hoa_don_da_du);
            }
            if (tt.getSoTien() > conLai) {
                throw new InputException(
                        TRUONG_SO_TIEN, R.string.loi_thu_qua_con_lai, FormatUtils.formatMoney(conLai));
            }
            thanhToanDao.insert(tt);
            nhatKy.log("Ghi thanh toán", HoaDonManager.getTenHoaDon(hd));
        });
    }

    /** Hai hình thức còn lại của CSDL là trừ cọc và cấn trừ, có điều kiện riêng, MD09 làm (FR64, FR65). */
    private static void requireHinhThuc(String hinhThuc) {
        if (!ThanhToan.HINH_THUC_TIEN_MAT.equals(hinhThuc)
                && !ThanhToan.HINH_THUC_CHUYEN_KHOAN.equals(hinhThuc)) {
            throw new InputException(TRUONG_HINH_THUC, R.string.loi_hinh_thuc);
        }
    }

    /** Xóa lần ghi nhầm. Số còn lại không lưu trong CSDL mà cộng lại mỗi lần đọc, nên xóa xong là tự đúng. */
    public void delete(long id) {
        requireChuTro();
        dbHelper.runInTransaction(() -> {
            ThanhToan tt = thanhToanDao.getById(id);
            if (tt == null) {
                throw new StateException(R.string.loi_khong_tim_thay_lan_thu);
            }
            HoaDon hd = requireHoaDon(tt.getIdHoaDon());
            // FR66.1: số cần hoàn lúc trả phòng đã tính theo các lần trả này.
            if (hd.getTienPhongNgayConLai() != null) {
                throw new StateException(R.string.loi_xoa_lan_thu_da_tra_phong);
            }
            // MD09: từ chối nếu xóa làm số cần hoàn còn lại nhỏ hơn 0đ (FR65.2).
            thanhToanDao.delete(id);
            nhatKy.log("Xóa thanh toán", HoaDonManager.getTenHoaDon(hd));
        });
    }

    // ----- Công nợ (FR63) -----

    /**
     * Hóa đơn đã qua hạn đóng mà chưa thu đủ, của mọi hợp đồng kể cả đã kết thúc.
     * Xếp theo mã phòng, hóa đơn cùng hợp đồng nằm liền nhau, cũ đứng trước.
     */
    public List<HoaDon> getHoaDonConNo() {
        return getHoaDonConNo(DateUtils.today());
    }

    /** Tách ngày ra để unit test thử được đúng ngày hạn và ngày liền sau (FR63.1). */
    List<HoaDon> getHoaDonConNo(String homNay) {
        requireChuTro();
        List<HoaDon> ds = hoaDonDao.getAll();
        HoaDonManager.setHopDong(ds, hopDongDao.getAll());
        ds.removeIf(hd -> !HoaDon.TRANG_THAI_QUA_HAN.equals(
                HoaDonCalculator.getTrangThaiThu(hd.getHopDong(), hd, homNay)));
        // DAO đã xếp theo hợp đồng rồi tới kỳ. sort() giữ nguyên thứ tự cũ của các dòng cùng mã phòng.
        ds.sort(Comparator.comparing(hd -> hd.getHopDong().getMaPhong()));
        return ds;
    }

    // ----- Phần chung -----

    private HoaDon requireHoaDon(long id) {
        HoaDon hd = hoaDonDao.getById(id);
        if (hd == null) {
            throw new StateException(R.string.loi_khong_tim_thay_hoa_don);
        }
        hd.setHopDong(hopDongDao.getById(hd.getIdHopDong()));
        return hd;
    }

    private void requireChuTro() {
        session.requireRole(TaiKhoan.VAI_TRO_CHU_TRO);
    }
}
