package com.example.nhatrodoan.utils;

import android.content.Context;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.database.DatabaseHelper;
import com.example.nhatrodoan.database.DichVuDao;
import com.example.nhatrodoan.database.NhatKyHoatDongDao;
import com.example.nhatrodoan.models.DichVu;
import com.example.nhatrodoan.models.TaiKhoan;

import java.util.List;

/**
 * Xử lý những thứ làm nên hóa đơn: bảng giá (MD05), chỉ số điện nước (MD06), hóa đơn (MD07).
 * Chỉ chủ trọ được dùng, hàm nào cũng kiểm quyền trước.
 */
public class HoaDonManager {

    private final DatabaseHelper dbHelper;
    private final DichVuDao dichVuDao;
    private final NhatKyLogger nhatKy;
    private final SessionManager session;

    public HoaDonManager(Context context) {
        this(DatabaseHelper.getInstance(context), SessionManager.getInstance());
    }

    private HoaDonManager(DatabaseHelper dbHelper, SessionManager session) {
        this(dbHelper, new DichVuDao(dbHelper),
                new NhatKyLogger(new NhatKyHoatDongDao(dbHelper), session), session);
    }

    /** Unit test dùng hàm tạo này để đưa DAO giả vào. */
    HoaDonManager(DatabaseHelper dbHelper, DichVuDao dichVuDao, NhatKyLogger nhatKy, SessionManager session) {
        this.dbHelper = dbHelper;
        this.dichVuDao = dichVuDao;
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

    // ----- Hàm phụ -----

    private void requireChuTro() {
        session.requireRole(TaiKhoan.VAI_TRO_CHU_TRO);
    }
}
