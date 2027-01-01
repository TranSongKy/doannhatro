package com.example.nhatrodoan.database;

import android.database.Cursor;

import com.example.nhatrodoan.models.CauHinh;

/** Đọc bảng CauHinh, bảng có nhiều nhất một dòng. Hàm lưu thuộc MD13. */
public class CauHinhDao {

    private final DatabaseHelper dbHelper;

    public CauHinhDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    /** Trả về null khi Admin chưa lưu cấu hình lần nào. */
    public CauHinh get() {
        try (Cursor c = dbHelper.getReadableDatabase().query(
                "CauHinh", null, null, null, null, null, null)) {
            if (!c.moveToFirst()) {
                return null;
            }
            CauHinh ch = new CauHinh();
            ch.setTenNhaTro(c.getString(c.getColumnIndexOrThrow("tenNhaTro")));
            ch.setNgayChotMacDinh(c.getInt(c.getColumnIndexOrThrow("ngayChotMacDinh")));
            return ch;
        }
    }
}
