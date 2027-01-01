package com.example.nhatrodoan.utils;

import android.content.Context;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.database.DatabaseHelper;
import com.example.nhatrodoan.database.NguoiThueDao;
import com.example.nhatrodoan.database.NhatKyHoatDongDao;
import com.example.nhatrodoan.database.TaiKhoanDao;
import com.example.nhatrodoan.models.NguoiThue;
import com.example.nhatrodoan.models.TaiKhoan;

import java.util.List;

/**
 * Xử lý đăng nhập và tài khoản. Hàm nào cũng kiểm quyền trước, trừ isFirstRun, createFirstAdmin,
 * login, logout (chưa có phiên) và changePassword (chỉ cần đang đăng nhập).
 */
public class TaiKhoanManager {

    /** Tên các ô nhập, dùng khi báo ô nào sai. */
    public static final String TRUONG_TEN = "tenDangNhap";
    public static final String TRUONG_MAT_KHAU = "matKhau";
    public static final String TRUONG_MAT_KHAU_CU = "matKhauCu";
    public static final String TRUONG_MAT_KHAU_MOI = "matKhauMoi";
    public static final String TRUONG_VAI_TRO = "vaiTro";
    public static final String TRUONG_NGUOI_THUE = "idNguoiThue";

    private final DatabaseHelper dbHelper;
    private final TaiKhoanDao taiKhoanDao;
    private final NguoiThueDao nguoiThueDao;
    private final NhatKyLogger nhatKy;
    private final SessionManager session;

    public TaiKhoanManager(Context context) {
        this(DatabaseHelper.getInstance(context), SessionManager.getInstance());
    }

    private TaiKhoanManager(DatabaseHelper dbHelper, SessionManager session) {
        this(dbHelper, new TaiKhoanDao(dbHelper), new NguoiThueDao(dbHelper),
                new NhatKyLogger(new NhatKyHoatDongDao(dbHelper), session), session);
    }

    /** Unit test dùng hàm tạo này để đưa DAO giả vào. */
    TaiKhoanManager(DatabaseHelper dbHelper, TaiKhoanDao taiKhoanDao, NguoiThueDao nguoiThueDao,
                    NhatKyLogger nhatKy, SessionManager session) {
        this.dbHelper = dbHelper;
        this.taiKhoanDao = taiKhoanDao;
        this.nguoiThueDao = nguoiThueDao;
        this.nhatKy = nhatKy;
        this.session = session;
    }

    public boolean isFirstRun() {
        return taiKhoanDao.getAll().isEmpty();
    }

    /** Tạo Admin đầu tiên (FR01). Tạo xong vẫn phải đăng nhập. */
    public void createFirstAdmin(String ten, String matKhau) {
        String tenSach = requireTen(ten);
        InputValidator.requirePassword(matKhau, TRUONG_MAT_KHAU);
        TaiKhoan admin = new TaiKhoan();
        admin.setTenDangNhap(tenSach);
        admin.setVaiTro(TaiKhoan.VAI_TRO_ADMIN);
        prepareNew(admin, matKhau);

        dbHelper.runInTransaction(() -> {
            // Kiểm lại ngay trong transaction, nếu không thì gọi hai lần sẽ ra hai Admin đầu tiên.
            if (!isFirstRun()) {
                throw new StateException(R.string.loi_da_co_tai_khoan);
            }
            taiKhoanDao.insert(admin);
            nhatKy.logAs(tenSach, TaiKhoan.VAI_TRO_ADMIN, "Tạo tài khoản", tenSach);
        });
    }

    public TaiKhoan login(String ten, String matKhau) {
        String tenSach = requireTen(ten);
        if (matKhau == null || matKhau.isEmpty()) {
            throw new InputException(TRUONG_MAT_KHAU, R.string.loi_thieu_mat_khau);
        }
        TaiKhoan tk = taiKhoanDao.getByTenDangNhap(tenSach);
        // Sai tên và sai mật khẩu báo cùng một câu, để không ai dò được tên nào có thật.
        if (tk == null || !PasswordHasher.verify(matKhau, tk)) {
            throw new InputException(null, R.string.loi_sai_dang_nhap);
        }
        if (TaiKhoan.TRANG_THAI_KHOA.equals(tk.getTrangThai())) {
            throw new StateException(R.string.loi_tai_khoan_bi_khoa);
        }
        // Ghi nhật ký trước, mở phiên sau: ghi lỗi thì coi như chưa đăng nhập.
        nhatKy.logAs(tk.getTenDangNhap(), tk.getVaiTro(), "Đăng nhập", tk.getTenDangNhap());
        session.setCurrent(tk);
        return tk;
    }

    public void logout() {
        session.clear();
    }

    /** Đổi mật khẩu của chính mình (FR101). Người đang có mật khẩu tạm cũng gọi được. */
    public void changePassword(String matKhauCu, String matKhauMoi) {
        TaiKhoan dangNhap = session.getCurrent();
        if (dangNhap == null) {
            throw new SecurityException("Chưa đăng nhập");
        }
        if (matKhauCu == null || matKhauCu.isEmpty()) {
            throw new InputException(TRUONG_MAT_KHAU_CU, R.string.loi_thieu_mat_khau);
        }
        InputValidator.requirePassword(matKhauMoi, TRUONG_MAT_KHAU_MOI);

        TaiKhoan tk = requireTaiKhoan(dangNhap.getId());
        if (!PasswordHasher.verify(matKhauCu, tk)) {
            throw new InputException(TRUONG_MAT_KHAU_CU, R.string.loi_sai_mat_khau_hien_tai);
        }
        if (matKhauMoi.equals(matKhauCu)) {
            throw new InputException(TRUONG_MAT_KHAU_MOI, R.string.loi_mat_khau_moi_trung_cu);
        }
        setMatKhau(tk, matKhauMoi);

        dbHelper.runInTransaction(() -> {
            taiKhoanDao.updateMatKhau(tk.getId(), tk.getMatKhauBam(), tk.getSalt(), false);
            nhatKy.log("Đổi mật khẩu", tk.getTenDangNhap());
        });
        // Chỉ cập nhật phiên khi CSDL đã ghi xong, nhờ vậy hai bên không lệch nhau.
        session.setCurrent(tk);
    }

    public List<TaiKhoan> getAll() {
        session.requireRole(TaiKhoan.VAI_TRO_ADMIN);
        return taiKhoanDao.getAll();
    }

    /** Người đang ở mà chưa có tài khoản, chỉ gồm mã, họ tên và phòng, để Admin chọn khi gắn (FR102.1). */
    public List<NguoiThue> getNguoiThueChuaCoTaiKhoan() {
        session.requireRole(TaiKhoan.VAI_TRO_ADMIN);
        return nguoiThueDao.getDangOChuaCoTaiKhoan();
    }

    /** Admin tạo tài khoản (FR102). Đối tượng tk cần có tên, vai trò và mã người thuê nếu có. */
    public void insert(TaiKhoan tk, String matKhau) {
        session.requireRole(TaiKhoan.VAI_TRO_ADMIN);
        tk.setTenDangNhap(requireTen(tk.getTenDangNhap()));
        InputValidator.requirePassword(matKhau, TRUONG_MAT_KHAU);
        requireVaiTroHopLe(tk.getVaiTro(), tk.getIdNguoiThue());
        prepareNew(tk, matKhau);

        dbHelper.runInTransaction(() -> {
            if (taiKhoanDao.getByTenDangNhap(tk.getTenDangNhap()) != null) {
                throw new InputException(TRUONG_TEN, R.string.loi_trung_ten_dang_nhap);
            }
            requireGanDuoc(tk.getIdNguoiThue());
            taiKhoanDao.insert(tk);
            nhatKy.log("Tạo tài khoản", tk.getTenDangNhap());
        });
    }

    /** Admin đổi vai trò. Tự đổi vai trò của mình thì bị đăng xuất ngay (FR103.2). */
    public void updateVaiTro(long id, String vaiTro, Long idNguoiThue) {
        session.requireRole(TaiKhoan.VAI_TRO_ADMIN);
        requireVaiTroHopLe(vaiTro, idNguoiThue);
        TaiKhoan tk = requireTaiKhoan(id);
        if (vaiTro.equals(tk.getVaiTro())) {
            return;
        }
        if (tk.getIdNguoiThue() != null) {
            throw new StateException(R.string.loi_da_gan_nguoi_thue);
        }
        dbHelper.runInTransaction(() -> {
            requireConAdminKhac(tk);
            requireGanDuoc(idNguoiThue);
            taiKhoanDao.updateVaiTro(id, vaiTro, idNguoiThue);
            nhatKy.log("Đổi vai trò", tk.getTenDangNhap());
        });
        if (id == session.getCurrent().getId()) {
            session.clear();
        }
    }

    private static String requireTen(String ten) {
        return InputValidator.requireText(ten, TRUONG_TEN, R.string.loi_thieu_ten_dang_nhap);
    }

    /** Điền phần giống nhau của mọi tài khoản mới. */
    private static void prepareNew(TaiKhoan tk, String matKhau) {
        tk.setTrangThai(TaiKhoan.TRANG_THAI_HOAT_DONG);
        setMatKhau(tk, matKhau);
    }

    /** Mỗi lần đặt mật khẩu là một salt mới. */
    private static void setMatKhau(TaiKhoan tk, String matKhau) {
        tk.setSalt(PasswordHasher.createSalt());
        tk.setMatKhauBam(PasswordHasher.hash(matKhau, tk.getSalt()));
        tk.setPhaiDoiMatKhau(false);
    }

    /** Người thuê bắt buộc gắn hồ sơ người thuê, vai trò khác thì không được gắn (FR102.1). */
    private static void requireVaiTroHopLe(String vaiTro, Long idNguoiThue) {
        boolean laNguoiThue = TaiKhoan.VAI_TRO_NGUOI_THUE.equals(vaiTro);
        if (!laNguoiThue && !TaiKhoan.VAI_TRO_ADMIN.equals(vaiTro)
                && !TaiKhoan.VAI_TRO_CHU_TRO.equals(vaiTro)) {
            throw new InputException(TRUONG_VAI_TRO, R.string.loi_thieu_vai_tro);
        }
        if (laNguoiThue && idNguoiThue == null) {
            throw new InputException(TRUONG_NGUOI_THUE, R.string.loi_thieu_nguoi_thue);
        }
        if (!laNguoiThue && idNguoiThue != null) {
            throw new InputException(TRUONG_VAI_TRO, R.string.loi_vai_tro_khong_gan_nguoi_thue);
        }
    }

    private TaiKhoan requireTaiKhoan(long id) {
        TaiKhoan tk = taiKhoanDao.getById(id);
        if (tk == null) {
            throw new StateException(R.string.loi_khong_tim_thay_tai_khoan);
        }
        return tk;
    }

    /** Không được để hệ thống hết Admin, vì khi đó không ai quản lý được tài khoản nữa (FR103.1). */
    private void requireConAdminKhac(TaiKhoan tk) {
        boolean laAdminHoatDong = TaiKhoan.VAI_TRO_ADMIN.equals(tk.getVaiTro())
                && TaiKhoan.TRANG_THAI_HOAT_DONG.equals(tk.getTrangThai());
        if (laAdminHoatDong && taiKhoanDao.countAdminHoatDong() <= 1) {
            throw new StateException(R.string.loi_admin_cuoi_cung);
        }
    }

    /** Người thuê phải có thật và chưa có tài khoản nào (FR102.1). null là vai trò không cần gắn. */
    private void requireGanDuoc(Long idNguoiThue) {
        if (idNguoiThue == null) {
            return;
        }
        if (nguoiThueDao.getById(idNguoiThue) == null) {
            throw new StateException(R.string.loi_khong_tim_thay_nguoi_thue);
        }
        for (TaiKhoan khac : taiKhoanDao.getAll()) {
            // Dùng equals: so hai đối tượng Long bằng == là so địa chỉ, không phải so giá trị.
            if (idNguoiThue.equals(khac.getIdNguoiThue())) {
                throw new StateException(R.string.loi_nguoi_thue_da_co_tai_khoan);
            }
        }
    }
}
