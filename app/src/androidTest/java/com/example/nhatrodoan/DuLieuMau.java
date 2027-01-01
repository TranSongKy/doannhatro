package com.example.nhatrodoan;

import android.content.ContentValues;
import android.content.Context;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import com.example.nhatrodoan.database.DatabaseHelper;
import com.example.nhatrodoan.models.HopDong;
import com.example.nhatrodoan.models.TaiKhoan;
import com.example.nhatrodoan.models.ThanhToan;
import com.example.nhatrodoan.utils.DateUtils;
import com.example.nhatrodoan.utils.FormatUtils;
import com.example.nhatrodoan.utils.SessionManager;
import com.example.nhatrodoan.utils.ThuTienManager;

import java.util.Calendar;

/**
 * DỮ LIỆU MẪU chỉ dùng cho test trên máy ảo: 2 dãy, 20 phòng của case giả định Nhà trọ Minh Khang.
 * Chèn thẳng vào CSDL, không qua Manager, để dựng được cả tình huống của module chưa có (trả phòng, sự cố).
 * CẢNH BÁO: clearAll() xóa hết dữ liệu trong ứng dụng.
 */
public class DuLieuMau {

    /** Ngày cố định, xa trong quá khứ và tương lai, để test không phụ thuộc ngày chạy. */
    private static final String NGAY_BAT_DAU = "2020-01-01";
    private static final String DA_QUA_HAN = "2020-12-31";
    private static final String CON_HAN = "2099-12-31";

    private final Context context;
    private final SQLiteDatabase db;

    public DuLieuMau(Context context) {
        this.context = context;
        db = DatabaseHelper.getInstance(context).getWritableDatabase();
    }

    public void clearAll() {
        for (String bang : new String[]{"SuCo", "ThanhToan", "HoaDon", "HopDong", "TaiKhoan",
                "NguoiThue", "Phong", "DayTro", "NhatKyHoatDong", "CauHinh"}) {
            db.delete(bang, null, null);
        }
        // Bảng DichVu luôn giữ 5 dòng, chỉ xóa giá để về như lúc mới cài.
        db.execSQL("UPDATE DichVu SET donGia = NULL");
    }

    /** Bảng giá của case giả định, là DỮ LIỆU MẪU. */
    public void insertBangGiaCase() {
        db.execSQL("UPDATE DichVu SET donGia = CASE loaiDichVu WHEN 'DIEN' THEN 2091 WHEN 'NUOC' THEN 15000 "
                + "WHEN 'RAC' THEN 30000 ELSE 50000 END");
    }

    public void updateGiaDien(long gia) {
        db.execSQL("UPDATE DichVu SET donGia = ? WHERE loaiDichVu = 'DIEN'", new Object[]{gia});
    }

    /** Cấu hình của case giả định, là DỮ LIỆU MẪU. */
    public void insertCauHinh(int ngayChot) {
        ContentValues v = new ContentValues();
        v.put("id", 1);
        v.put("tenNhaTro", "Nhà trọ Minh Khang (mẫu)");
        v.put("diaChi", "Địa chỉ mẫu");
        v.put("soDienThoai", "0000000000");
        v.put("ngayChotMacDinh", ngayChot);
        db.insertOrThrow("CauHinh", null, v);
    }

    /** Hợp đồng còn hiệu lực bắt đầu từ ngày 1 của một tháng, chỉ số lúc nhận phòng là 1250 và 310. */
    public long insertHopDongTuThang(long idPhong, String thang) {
        long id = insertHopDong(idPhong, CON_HAN, null);
        db.execSQL("UPDATE HopDong SET ngayBatDau = ?, chiSoDienBanDau = 1250, chiSoNuocBanDau = 310 "
                + "WHERE id = ?", new Object[]{thang + "-01", id});
        return id;
    }

    /** Sửa hợp đồng mẫu cho giống case: giá thuê, số xe, cách thu, ngày bắt đầu. */
    public void updateHopDong(long id, long gia, int soXe, String cachThu, String ngayBatDau) {
        db.execSQL("UPDATE HopDong SET giaMoi = ?, soXe = ?, cachThu = ?, ngayBatDau = ? WHERE id = ?",
                new Object[]{gia, soXe, cachThu, ngayBatDau, id});
    }

    /** Khách trả phòng mà chưa có hóa đơn cuối. Phần trả phòng thật thuộc MD09. */
    public void ketThucHopDong(long id, String ngayTraPhong) {
        db.execSQL("UPDATE HopDong SET lyDoKetThuc = ?, ngayTraPhong = ? WHERE id = ?",
                new Object[]{HopDong.LY_DO_KHACH_TRA_PHONG, ngayTraPhong, id});
    }

    public void insertChiSo(long idHopDong, String ky, int dien, int nuoc) {
        db.execSQL("INSERT INTO ChiSoDienNuoc (idHopDong, ky, chiSoDienMoi, chiSoNuocMoi) VALUES (?, ?, ?, ?)",
                new Object[]{idHopDong, ky, dien, nuoc});
    }

    /** Tháng dạng yyyy-MM cách đây chừng này tháng, 0 là tháng này. */
    public static String thangTruoc(int soThang) {
        String thang = DateUtils.getMonth(DateUtils.today());
        for (int i = 0; i < soThang; i++) {
            thang = DateUtils.getPreviousMonth(thang);
        }
        return thang;
    }

    public void loginAs(String vaiTro) {
        TaiKhoan tk = new TaiKhoan();
        tk.setTenDangNhap("mau1");
        tk.setVaiTro(vaiTro);
        SessionManager.getInstance().setCurrent(tk);
    }

    /** Mọi tài khoản đang có phải đổi mật khẩu khi đăng nhập, như vừa được Admin đặt lại. */
    public void batDoiMatKhau() {
        db.execSQL("UPDATE TaiKhoan SET phaiDoiMatKhau = 1");
    }

    /** A05 trống, A08 bảo trì, 18 phòng còn lại đang thuê. Riêng hợp đồng của A02 đã quá ngày kết thúc. */
    public void insertCase() {
        long dayA = insertDay("Dãy A");
        long dayB = insertDay("Dãy B");
        for (int i = 1; i <= 10; i++) {
            insertPhongCase(dayA, "A", i, i <= 5 ? 1_800_000 : 2_000_000);
            insertPhongCase(dayB, "B", i, i <= 6 ? 2_200_000 : 2_500_000);
        }
        db.execSQL("UPDATE Phong SET baoTri = 1 WHERE maPhong = 'A08'");
    }

    private void insertPhongCase(long idDay, String chu, int so, long gia) {
        String ma = chu + (so < 10 ? "0" + so : so);
        long idPhong = insertPhong(idDay, ma, gia);
        if (!ma.equals("A05") && !ma.equals("A08")) {
            insertHopDong(idPhong, ma.equals("A02") ? DA_QUA_HAN : CON_HAN, null);
        }
    }

    public void batBaoTri(long idPhong) {
        db.execSQL("UPDATE Phong SET baoTri = 1 WHERE id = ?", new Object[]{idPhong});
    }

    public long insertDay(String ten) {
        ContentValues v = new ContentValues();
        v.put("tenDay", ten);
        return db.insertOrThrow("DayTro", null, v);
    }

    public long insertPhong(long idDay, String ma, long gia) {
        ContentValues v = new ContentValues();
        v.put("idDayTro", idDay);
        v.put("maPhong", ma);
        v.put("giaNiemYet", gia);
        return db.insertOrThrow("Phong", null, v);
    }

    public long insertNguoiThue(long idPhong, String ngayRoi) {
        return insertNguoiThue(idPhong, "Người mẫu", "0000000000", ngayRoi);
    }

    public long insertNguoiThue(long idPhong, String hoTen, String soDienThoai, String ngayRoi) {
        ContentValues v = new ContentValues();
        v.put("idPhong", idPhong);
        v.put("hoTen", hoTen);
        v.put("soDienThoai", soDienThoai);
        v.put("soGiayTo", "MAU");
        v.put("ngayVao", NGAY_BAT_DAU);
        v.put("ngayRoi", ngayRoi);
        return db.insertOrThrow("NguoiThue", null, v);
    }

    /** @param lyDoKetThuc null là hợp đồng còn hiệu lực */
    public long insertHopDong(long idPhong, String ngayKetThuc, String lyDoKetThuc) {
        return insertHopDong(idPhong, insertNguoiThue(idPhong, null), ngayKetThuc, lyDoKetThuc);
    }

    public long insertHopDong(long idPhong, long idNguoiDaiDien, String ngayKetThuc, String lyDoKetThuc) {
        ContentValues v = new ContentValues();
        v.put("idPhong", idPhong);
        v.put("idNguoiDaiDien", idNguoiDaiDien);
        v.put("ngayBatDau", NGAY_BAT_DAU);
        v.put("ngayKetThuc", ngayKetThuc);
        v.put("cachThu", "TRA_SAU");
        v.put("tienCoc", 0);
        v.put("soXe", 0);
        v.put("chiSoDienBanDau", 0);
        v.put("chiSoNuocBanDau", 0);
        v.put("giaMoi", 1_700_000);
        v.put("lyDoKetThuc", lyDoKetThuc);
        // Hợp đồng đã kết thúc thì trả phòng đúng ngày hết hạn.
        v.put("ngayTraPhong", lyDoKetThuc == null ? null : ngayKetThuc);
        return db.insertOrThrow("HopDong", null, v);
    }

    /** Hóa đơn không có khoản tiền nào, chỉ để thử khóa ngoại. Cần hóa đơn đủ khoản thì gọi HoaDonManager. */
    public void insertHoaDon(long idHopDong) {
        ContentValues v = new ContentValues();
        v.put("idHopDong", idHopDong);
        v.put("loaiHoaDon", "THEO_KY");
        v.put("ky", "2026-12");
        v.put("ngayLap", "2026-12-31");
        db.insertOrThrow("HoaDon", null, v);
    }

    /** Hóa đơn nhận phòng của hợp đồng trả trước, tiền phòng đủ tháng. */
    public void insertHoaDonNhanPhong(long idHopDong, long gia) {
        db.execSQL("INSERT INTO HoaDon (idHopDong, loaiHoaDon, ngayLap, giaThueDaDung) "
                + "VALUES (?, 'NHAN_PHONG', ?, ?)", new Object[]{idHopDong, DateUtils.today(), gia});
        db.execSQL("INSERT INTO ChiTietHoaDon (idHoaDon, loaiKhoan, thanhTien) VALUES (?, 'TIEN_PHONG', ?)",
                new Object[]{getIdHoaDonNhanPhong(idHopDong), gia});
    }

    public long getIdHoaDonNhanPhong(long idHopDong) {
        return DatabaseUtils.longForQuery(db,
                "SELECT id FROM HoaDon WHERE loaiHoaDon = 'NHAN_PHONG' AND idHopDong = ?",
                new String[]{String.valueOf(idHopDong)});
    }

    /** Ghi thu tiền mặt hôm nay, qua ThuTienManager như app thật nên phải đăng nhập chủ trọ trước. */
    public void insertThanhToan(long idHoaDon, long soTien) {
        ThanhToan tt = new ThanhToan();
        tt.setIdHoaDon(idHoaDon);
        tt.setSoTien(soTien);
        tt.setNgayTra(DateUtils.today());
        tt.setHinhThuc(ThanhToan.HINH_THUC_TIEN_MAT);
        new ThuTienManager(context).insert(tt);
    }

    /** Ngày cách hôm nay chừng này ngày, số âm là đã qua. Dùng cho phần sắp hết hạn. */
    public static String cachHomNay(int soNgay) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, soNgay);
        return FormatUtils.toNgay(c);
    }

    /** Tài khoản không đăng nhập được, chỉ để có dòng trong bảng. */
    public long insertTaiKhoan(String ten, String vaiTro, Long idNguoiThue) {
        ContentValues tk = new ContentValues();
        tk.put("tenDangNhap", ten);
        tk.put("matKhauBam", "x");
        tk.put("salt", "x");
        tk.put("vaiTro", vaiTro);
        tk.put("trangThai", TaiKhoan.TRANG_THAI_HOAT_DONG);
        tk.put("idNguoiThue", idNguoiThue);
        return db.insertOrThrow("TaiKhoan", null, tk);
    }

    public void insertSuCo(long idPhong) {
        insertSuCo(idPhong, insertTaiKhoan("mau-gui-su-co", TaiKhoan.VAI_TRO_CHU_TRO, null));
    }

    public void insertSuCo(long idPhong, long idTaiKhoanGui) {
        ContentValues v = new ContentValues();
        v.put("idPhong", idPhong);
        v.put("idTaiKhoanGui", idTaiKhoanGui);
        v.put("moTa", "Sự cố mẫu");
        v.put("ngayBao", NGAY_BAT_DAU);
        v.put("trangThai", "MOI_GHI_NHAN");
        db.insertOrThrow("SuCo", null, v);
    }

    public long getIdPhong(String ma) {
        return DatabaseUtils.longForQuery(
                db, "SELECT id FROM Phong WHERE maPhong = ?", new String[]{ma});
    }

    public long count(String bang, String where, String... args) {
        return DatabaseUtils.queryNumEntries(db, bang, where, args);
    }
}
