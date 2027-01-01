package com.example.nhatrodoan.database;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.nhatrodoan.models.ThanhToan;

import java.util.ArrayList;
import java.util.List;

/** Đọc, ghi bảng ThanhToan. Kiểm quyền và điều kiện là việc của ThuTienManager. */
public class ThanhToanDao {

    private static final String TABLE = "ThanhToan";
    private static final String WHERE_ID = "id = ?";

    private final DatabaseHelper dbHelper;

    public ThanhToanDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    /** Các lần trả của một hóa đơn, mới đứng trước. Cùng ngày thì lần ghi sau đứng trước. */
    public List<ThanhToan> getByHoaDon(long idHoaDon) {
        return query("idHoaDon = ?", idHoaDon);
    }

    /** Trả về null khi không có lần trả mã đó. */
    public ThanhToan getById(long id) {
        List<ThanhToan> ds = query(WHERE_ID, id);
        return ds.isEmpty() ? null : ds.get(0);
    }

    public void insert(ThanhToan tt) {
        ContentValues values = new ContentValues();
        values.put("idHoaDon", tt.getIdHoaDon());
        values.put("soTien", tt.getSoTien());
        values.put("ngayTra", tt.getNgayTra());
        values.put("hinhThuc", tt.getHinhThuc());
        dbHelper.getWritableDatabase().insertOrThrow(TABLE, null, values);
    }

    public void delete(long id) {
        dbHelper.getWritableDatabase().delete(TABLE, WHERE_ID, new String[]{String.valueOf(id)});
    }

    private List<ThanhToan> query(String where, long ma) {
        List<ThanhToan> ds = new ArrayList<>();
        try (Cursor c = dbHelper.getReadableDatabase().query(TABLE, null, where,
                new String[]{String.valueOf(ma)}, null, null, "ngayTra DESC, id DESC")) {
            while (c.moveToNext()) {
                ThanhToan tt = new ThanhToan();
                tt.setId(c.getLong(c.getColumnIndexOrThrow("id")));
                tt.setIdHoaDon(c.getLong(c.getColumnIndexOrThrow("idHoaDon")));
                tt.setSoTien(c.getLong(c.getColumnIndexOrThrow("soTien")));
                tt.setNgayTra(c.getString(c.getColumnIndexOrThrow("ngayTra")));
                tt.setHinhThuc(c.getString(c.getColumnIndexOrThrow("hinhThuc")));
                ds.add(tt);
            }
        }
        return ds;
    }
}
