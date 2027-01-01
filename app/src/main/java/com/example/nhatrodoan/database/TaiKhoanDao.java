package com.example.nhatrodoan.database;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.nhatrodoan.models.TaiKhoan;

import java.util.ArrayList;
import java.util.List;

/** Đọc, ghi bảng TaiKhoan. Không kiểm quyền ở đây, việc đó của TaiKhoanManager. */
public class TaiKhoanDao {

    private static final String TABLE = "TaiKhoan";
    private static final String WHERE_ID = "id = ?";

    private final DatabaseHelper dbHelper;

    public TaiKhoanDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    public List<TaiKhoan> getAll() {
        return query(null);
    }

    /** Trả về null khi không có tài khoản tên đó. */
    public TaiKhoan getByTenDangNhap(String ten) {
        return getFirst(query("tenDangNhap = ?", ten));
    }

    /** Trả về null khi không có tài khoản mã đó. */
    public TaiKhoan getById(long id) {
        return getFirst(query(WHERE_ID, String.valueOf(id)));
    }

    public int countAdminHoatDong() {
        return query("vaiTro = ? AND trangThai = ?",
                TaiKhoan.VAI_TRO_ADMIN, TaiKhoan.TRANG_THAI_HOAT_DONG).size();
    }

    public long insert(TaiKhoan tk) {
        ContentValues values = new ContentValues();
        values.put("tenDangNhap", tk.getTenDangNhap());
        values.put("matKhauBam", tk.getMatKhauBam());
        values.put("salt", tk.getSalt());
        values.put("phaiDoiMatKhau", tk.isPhaiDoiMatKhau() ? 1 : 0);
        values.put("vaiTro", tk.getVaiTro());
        values.put("trangThai", tk.getTrangThai());
        values.put("idNguoiThue", tk.getIdNguoiThue());
        // insertOrThrow báo lỗi khi vi phạm ràng buộc; insert() thường chỉ lặng lẽ trả về -1.
        return dbHelper.getWritableDatabase().insertOrThrow(TABLE, null, values);
    }

    public void updateMatKhau(long id, String bam, String salt, boolean phaiDoi) {
        ContentValues values = new ContentValues();
        values.put("matKhauBam", bam);
        values.put("salt", salt);
        values.put("phaiDoiMatKhau", phaiDoi ? 1 : 0);
        update(id, values);
    }

    public void updateVaiTro(long id, String vaiTro, Long idNguoiThue) {
        ContentValues values = new ContentValues();
        values.put("vaiTro", vaiTro);
        values.put("idNguoiThue", idNguoiThue);
        update(id, values);
    }

    public void updateTrangThai(long id, String trangThai) {
        ContentValues values = new ContentValues();
        values.put("trangThai", trangThai);
        update(id, values);
    }

    private void update(long id, ContentValues values) {
        dbHelper.getWritableDatabase()
                .update(TABLE, values, WHERE_ID, new String[]{String.valueOf(id)});
    }

    /** Dấu ? được SQLite thay bằng giá trị thật, nhờ đó không bị SQL injection. */
    private List<TaiKhoan> query(String where, String... args) {
        List<TaiKhoan> ds = new ArrayList<>();
        // try (...) tự đóng Cursor, giống "using" trong C#.
        try (Cursor c = dbHelper.getReadableDatabase()
                .query(TABLE, null, where, args, null, null, "tenDangNhap")) {
            while (c.moveToNext()) {
                ds.add(readRow(c));
            }
        }
        return ds;
    }

    private static TaiKhoan getFirst(List<TaiKhoan> ds) {
        return ds.isEmpty() ? null : ds.get(0);
    }

    private static TaiKhoan readRow(Cursor c) {
        TaiKhoan tk = new TaiKhoan();
        tk.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        tk.setTenDangNhap(c.getString(c.getColumnIndexOrThrow("tenDangNhap")));
        tk.setMatKhauBam(c.getString(c.getColumnIndexOrThrow("matKhauBam")));
        tk.setSalt(c.getString(c.getColumnIndexOrThrow("salt")));
        tk.setPhaiDoiMatKhau(c.getInt(c.getColumnIndexOrThrow("phaiDoiMatKhau")) == 1);
        tk.setVaiTro(c.getString(c.getColumnIndexOrThrow("vaiTro")));
        tk.setTrangThai(c.getString(c.getColumnIndexOrThrow("trangThai")));
        int cot = c.getColumnIndexOrThrow("idNguoiThue");
        tk.setIdNguoiThue(c.isNull(cot) ? null : c.getLong(cot));
        return tk;
    }
}
