package com.example.nhatrodoan.database;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.nhatrodoan.models.DichVu;

import java.util.ArrayList;
import java.util.List;

/**
 * Đọc, ghi bảng DichVu. Bảng luôn có đúng 5 dòng do DatabaseHelper tạo sẵn,
 * nên ở đây cố ý không có hàm thêm và xóa.
 */
public class DichVuDao {

    private static final String TABLE = "DichVu";

    private final DatabaseHelper dbHelper;

    public DichVuDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    /** Đủ 5 dòng, theo thứ tự điện, nước, internet, rác, gửi xe. */
    public List<DichVu> getAll() {
        List<DichVu> ds = new ArrayList<>();
        try (Cursor c = dbHelper.getReadableDatabase().query(TABLE, null, null, null, null, null, "id")) {
            while (c.moveToNext()) {
                ds.add(readRow(c));
            }
        }
        return ds;
    }

    /** Tìm dòng theo loại dịch vụ, vì cột này không trùng và màn hình chỉ biết loại. */
    public void update(DichVu d) {
        ContentValues values = new ContentValues();
        values.put("donGia", d.getDonGia());
        dbHelper.getWritableDatabase().update(
                TABLE, values, "loaiDichVu = ?", new String[]{d.getLoaiDichVu()});
    }

    private static DichVu readRow(Cursor c) {
        DichVu d = new DichVu();
        d.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        d.setLoaiDichVu(c.getString(c.getColumnIndexOrThrow("loaiDichVu")));
        // getLong của cột NULL trả về 0, mà 0đ là giá hợp lệ, nên phải hỏi isNull trước.
        int cotDonGia = c.getColumnIndexOrThrow("donGia");
        d.setDonGia(c.isNull(cotDonGia) ? null : c.getLong(cotDonGia));
        return d;
    }
}
