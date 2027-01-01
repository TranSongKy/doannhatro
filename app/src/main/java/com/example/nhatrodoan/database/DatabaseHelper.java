package com.example.nhatrodoan.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Tạo và mở CSDL của ứng dụng: 13 bảng theo ERD. */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "nhatro.db";
    private static final int DATABASE_VERSION = 1;

    /**
     * Các lệnh tạo CSDL, xếp theo thứ tự bảng cha trước, bảng con sau.
     * CHECK và UNIQUE là lớp chặn cuối: code có quên kiểm thì CSDL vẫn từ chối dữ liệu sai.
     */
    static final String[] CREATE_SQL = {
            "CREATE TABLE DayTro ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "tenDay TEXT NOT NULL UNIQUE)",

            "CREATE TABLE Phong ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "idDayTro INTEGER NOT NULL REFERENCES DayTro(id), "
                    + "maPhong TEXT NOT NULL UNIQUE, "
                    + "giaNiemYet INTEGER NOT NULL CHECK (giaNiemYet > 0), "
                    + "baoTri INTEGER NOT NULL DEFAULT 0 CHECK (baoTri IN (0, 1)))",

            "CREATE TABLE NguoiThue ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "idPhong INTEGER NOT NULL REFERENCES Phong(id), "
                    + "hoTen TEXT NOT NULL, "
                    + "soDienThoai TEXT NOT NULL, "
                    + "soGiayTo TEXT NOT NULL, "
                    + "ngayVao TEXT NOT NULL, "
                    + "ngayRoi TEXT CHECK (ngayRoi >= ngayVao))",

            // Dòng CHECK cuối: có idNguoiThue khi và chỉ khi vai trò là NGUOI_THUE.
            "CREATE TABLE TaiKhoan ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "tenDangNhap TEXT NOT NULL UNIQUE, "
                    + "matKhauBam TEXT NOT NULL, "
                    + "salt TEXT NOT NULL, "
                    + "phaiDoiMatKhau INTEGER NOT NULL DEFAULT 0 CHECK (phaiDoiMatKhau IN (0, 1)), "
                    + "vaiTro TEXT NOT NULL CHECK (vaiTro IN ('ADMIN', 'CHU_TRO', 'NGUOI_THUE')), "
                    + "trangThai TEXT NOT NULL CHECK (trangThai IN ('HOAT_DONG', 'KHOA')), "
                    + "idNguoiThue INTEGER UNIQUE REFERENCES NguoiThue(id), "
                    + "CHECK ((vaiTro = 'NGUOI_THUE') = (idNguoiThue IS NOT NULL)))",

            "CREATE TABLE HopDong ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "idPhong INTEGER NOT NULL REFERENCES Phong(id), "
                    + "idNguoiDaiDien INTEGER NOT NULL REFERENCES NguoiThue(id), "
                    + "ngayBatDau TEXT NOT NULL, "
                    + "ngayKetThuc TEXT NOT NULL CHECK (ngayKetThuc > ngayBatDau), "
                    + "cachThu TEXT NOT NULL CHECK (cachThu IN ('TRA_TRUOC', 'TRA_SAU')), "
                    + "tienCoc INTEGER NOT NULL CHECK (tienCoc >= 0), "
                    + "soXe INTEGER NOT NULL CHECK (soXe >= 0), "
                    + "chiSoDienBanDau INTEGER NOT NULL CHECK (chiSoDienBanDau >= 0), "
                    + "chiSoNuocBanDau INTEGER NOT NULL CHECK (chiSoNuocBanDau >= 0), "
                    + "giaTruoc INTEGER CHECK (giaTruoc > 0), "
                    + "giaMoi INTEGER NOT NULL CHECK (giaMoi > 0), "
                    + "thangApDung TEXT, "
                    + "ngayTraPhong TEXT CHECK (ngayTraPhong >= ngayBatDau), "
                    + "lyDoKetThuc TEXT CHECK (lyDoKetThuc IN ('KHACH_TRA_PHONG', 'DOI_CACH_THU')), "
                    + "CHECK ((giaTruoc IS NULL) = (thangApDung IS NULL)))",

            "CREATE TABLE DichVu ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "loaiDichVu TEXT NOT NULL UNIQUE "
                    + "CHECK (loaiDichVu IN ('DIEN', 'NUOC', 'INTERNET', 'RAC', 'GUI_XE')), "
                    + "donGia INTEGER CHECK (donGia >= 0))",

            "CREATE TABLE ChiSoDienNuoc ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "idHopDong INTEGER NOT NULL REFERENCES HopDong(id) ON DELETE CASCADE, "
                    + "ky TEXT NOT NULL, "
                    + "chiSoDienMoi INTEGER NOT NULL CHECK (chiSoDienMoi >= 0), "
                    + "chiSoNuocMoi INTEGER NOT NULL CHECK (chiSoNuocMoi >= 0), "
                    + "UNIQUE (idHopDong, ky))",

            // Hóa đơn nhận phòng không thuộc kỳ nào nên ky = NULL, hai loại kia bắt buộc có ky.
            "CREATE TABLE HoaDon ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "idHopDong INTEGER NOT NULL REFERENCES HopDong(id), "
                    + "loaiHoaDon TEXT NOT NULL CHECK (loaiHoaDon IN ('NHAN_PHONG', 'THEO_KY', 'CUOI')), "
                    + "ky TEXT, "
                    + "ngayLap TEXT NOT NULL, "
                    + "giaThueDaDung INTEGER CHECK (giaThueDaDung > 0), "
                    + "tienPhongNgayConLai INTEGER CHECK (tienPhongNgayConLai >= 0), "
                    + "khoanGiam INTEGER NOT NULL DEFAULT 0 CHECK (khoanGiam >= 0), "
                    + "UNIQUE (idHopDong, ky), "
                    + "CHECK ((loaiHoaDon = 'NHAN_PHONG') = (ky IS NULL)))",

            // Bốn CHECK cuối: dòng nào có cột đó thì bắt buộc có, dòng khác bắt buộc để trống.
            "CREATE TABLE ChiTietHoaDon ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "idHoaDon INTEGER NOT NULL REFERENCES HoaDon(id) ON DELETE CASCADE, "
                    + "loaiKhoan TEXT NOT NULL CHECK (loaiKhoan IN "
                    + "('TIEN_PHONG', 'DIEN', 'NUOC', 'INTERNET', 'RAC', 'GUI_XE')), "
                    + "chiSoCu INTEGER CHECK (chiSoCu >= 0), "
                    + "chiSoMoi INTEGER CHECK (chiSoMoi >= chiSoCu), "
                    + "soLuong INTEGER CHECK (soLuong >= 0), "
                    + "donGia INTEGER CHECK (donGia >= 0), "
                    + "thanhTien INTEGER NOT NULL CHECK (thanhTien >= 0), "
                    + "UNIQUE (idHoaDon, loaiKhoan), "
                    + "CHECK ((loaiKhoan IN ('DIEN', 'NUOC')) = (chiSoCu IS NOT NULL)), "
                    + "CHECK ((loaiKhoan IN ('DIEN', 'NUOC')) = (chiSoMoi IS NOT NULL)), "
                    + "CHECK ((loaiKhoan IN ('INTERNET', 'RAC', 'GUI_XE')) = (soLuong IS NOT NULL)), "
                    + "CHECK ((loaiKhoan = 'TIEN_PHONG') = (donGia IS NULL)))",

            "CREATE TABLE ThanhToan ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "idHoaDon INTEGER NOT NULL REFERENCES HoaDon(id), "
                    + "soTien INTEGER NOT NULL CHECK (soTien > 0), "
                    + "ngayTra TEXT NOT NULL, "
                    + "hinhThuc TEXT NOT NULL CHECK (hinhThuc IN "
                    + "('TIEN_MAT', 'CHUYEN_KHOAN', 'TRU_COC', 'CAN_TRU')))",

            "CREATE TABLE SuCo ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "idPhong INTEGER NOT NULL REFERENCES Phong(id), "
                    + "idTaiKhoanGui INTEGER NOT NULL REFERENCES TaiKhoan(id), "
                    + "moTa TEXT NOT NULL, "
                    + "ngayBao TEXT NOT NULL, "
                    + "duongDanAnh TEXT, "
                    + "trangThai TEXT NOT NULL "
                    + "CHECK (trangThai IN ('MOI_GHI_NHAN', 'DANG_XU_LY', 'DA_XU_LY')))",

            // Không có khóa ngoại: dòng nhật ký giữ đúng tên và vai trò lúc xảy ra.
            "CREATE TABLE NhatKyHoatDong ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "tenDangNhap TEXT NOT NULL, "
                    + "vaiTro TEXT NOT NULL, "
                    + "hanhDong TEXT NOT NULL, "
                    + "doiTuong TEXT NOT NULL, "
                    + "thoiDiem TEXT NOT NULL)",

            "CREATE TABLE CauHinh ("
                    + "id INTEGER PRIMARY KEY CHECK (id = 1), "
                    + "tenNhaTro TEXT NOT NULL, "
                    + "diaChi TEXT NOT NULL, "
                    + "soDienThoai TEXT NOT NULL, "
                    + "ngayChotMacDinh INTEGER NOT NULL CHECK (ngayChotMacDinh BETWEEN 1 AND 28))",

            // Hai quy tắc "tối đa một dòng": UNIQUE chỉ áp dụng cho các dòng thỏa điều kiện WHERE.
            "CREATE UNIQUE INDEX uxHopDongConHieuLuc ON HopDong(idPhong) WHERE lyDoKetThuc IS NULL",
            "CREATE UNIQUE INDEX uxHoaDonNhanPhong ON HoaDon(idHopDong) WHERE loaiHoaDon = 'NHAN_PHONG'",

            // SQLite không tự tạo index cho khóa ngoại. Cột đã có UNIQUE thì không cần thêm.
            "CREATE INDEX ixPhongDayTro ON Phong(idDayTro)",
            "CREATE INDEX ixNguoiThuePhong ON NguoiThue(idPhong)",
            "CREATE INDEX ixHopDongPhong ON HopDong(idPhong)",
            "CREATE INDEX ixHopDongNguoiDaiDien ON HopDong(idNguoiDaiDien)",
            "CREATE INDEX ixThanhToanHoaDon ON ThanhToan(idHoaDon)",
            "CREATE INDEX ixSuCoPhong ON SuCo(idPhong)",
            "CREATE INDEX ixSuCoTaiKhoanGui ON SuCo(idTaiKhoanGui)",

            // donGia để NULL nghĩa là chủ trọ chưa lưu đơn giá lần nào.
            "INSERT INTO DichVu (loaiDichVu) VALUES "
                    + "('DIEN'), ('NUOC'), ('INTERNET'), ('RAC'), ('GUI_XE')"
    };

    private static DatabaseHelper instance;

    /** Cả ứng dụng dùng chung một kết nối, tránh lỗi "database is locked". */
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            // Dùng ApplicationContext để không giữ Activity đã đóng trong bộ nhớ.
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    /** protected để unit test kế thừa được. Nơi khác phải gọi getInstance(). */
    protected DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // SQLite mặc định KHÔNG kiểm khóa ngoại, phải bật mỗi lần mở CSDL.
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        for (String sql : CREATE_SQL) {
            db.execSQL(sql);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Đang ở phiên bản 1 nên chưa có gì để nâng cấp.
        // Khi đổi bảng: tăng DATABASE_VERSION và viết ALTER TABLE ở đây, không DROP vì mất dữ liệu.
    }

    /** Làm trọn gói: việc ném ngoại lệ thì mọi lệnh ghi bên trong bị hủy. */
    public void runInTransaction(Runnable viec) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            viec.run();
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
}
