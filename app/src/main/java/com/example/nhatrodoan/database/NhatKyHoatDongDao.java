package com.example.nhatrodoan.database;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.nhatrodoan.models.NhatKyHoatDong;

import java.util.ArrayList;
import java.util.List;

/** Chỉ có thêm và đọc. Cố ý không có hàm sửa, xóa vì nhật ký không được đổi (FR108.2). */
public class NhatKyHoatDongDao {

    private static final String TABLE = "NhatKyHoatDong";

    private final DatabaseHelper dbHelper;

    public NhatKyHoatDongDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    /** Dòng mới nhất ở trên. */
    public List<NhatKyHoatDong> getAll() {
        List<NhatKyHoatDong> ds = new ArrayList<>();
        try (Cursor c = dbHelper.getReadableDatabase()
                .query(TABLE, null, null, null, null, null, "id DESC")) {
            while (c.moveToNext()) {
                ds.add(readRow(c));
            }
        }
        return ds;
    }

    public long insert(NhatKyHoatDong nk) {
        ContentValues values = new ContentValues();
        values.put("tenDangNhap", nk.getTenDangNhap());
        values.put("vaiTro", nk.getVaiTro());
        values.put("hanhDong", nk.getHanhDong());
        values.put("doiTuong", nk.getDoiTuong());
        values.put("thoiDiem", nk.getThoiDiem());
        return dbHelper.getWritableDatabase().insertOrThrow(TABLE, null, values);
    }

    private static NhatKyHoatDong readRow(Cursor c) {
        NhatKyHoatDong nk = new NhatKyHoatDong();
        nk.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        nk.setTenDangNhap(c.getString(c.getColumnIndexOrThrow("tenDangNhap")));
        nk.setVaiTro(c.getString(c.getColumnIndexOrThrow("vaiTro")));
        nk.setHanhDong(c.getString(c.getColumnIndexOrThrow("hanhDong")));
        nk.setDoiTuong(c.getString(c.getColumnIndexOrThrow("doiTuong")));
        nk.setThoiDiem(c.getString(c.getColumnIndexOrThrow("thoiDiem")));
        return nk;
    }
}
