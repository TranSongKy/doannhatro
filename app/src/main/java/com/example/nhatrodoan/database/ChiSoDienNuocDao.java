package com.example.nhatrodoan.database;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.nhatrodoan.models.ChiSoDienNuoc;

import java.util.ArrayList;
import java.util.List;

/** Đọc, ghi bảng ChiSoDienNuoc. Kiểm quyền và kiểm chỉ số là việc của HoaDonManager. */
public class ChiSoDienNuocDao {

    private static final String TABLE = "ChiSoDienNuoc";

    private final DatabaseHelper dbHelper;

    public ChiSoDienNuocDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    /** Mọi chỉ số đã chốt, kỳ cũ trước. Đọc một lần thay vì hỏi CSDL theo từng phòng. */
    public List<ChiSoDienNuoc> getAll() {
        return query(null);
    }

    /** Các kỳ đã chốt của một hợp đồng, kỳ cũ trước. */
    public List<ChiSoDienNuoc> getByHopDong(long idHopDong) {
        return query("idHopDong = ?", String.valueOf(idHopDong));
    }

    /** UNIQUE (idHopDong, ky) trong CSDL bảo đảm một kỳ chỉ chốt một lần. */
    public long insert(ChiSoDienNuoc c) {
        ContentValues values = toValues(c);
        values.put("idHopDong", c.getIdHopDong());
        values.put("ky", c.getKy());
        return dbHelper.getWritableDatabase().insertOrThrow(TABLE, null, values);
    }

    /** Tìm dòng theo hợp đồng và kỳ. Chỉ sửa hai chỉ số, không chuyển sang kỳ khác được. */
    public void update(ChiSoDienNuoc c) {
        dbHelper.getWritableDatabase().update(TABLE, toValues(c), "idHopDong = ? AND ky = ?",
                new String[]{String.valueOf(c.getIdHopDong()), c.getKy()});
    }

    private List<ChiSoDienNuoc> query(String where, String... args) {
        List<ChiSoDienNuoc> ds = new ArrayList<>();
        try (Cursor c = dbHelper.getReadableDatabase().query(
                TABLE, null, where, args, null, null, "idHopDong, ky")) {
            while (c.moveToNext()) {
                ds.add(readRow(c));
            }
        }
        return ds;
    }

    private static ChiSoDienNuoc readRow(Cursor c) {
        ChiSoDienNuoc cs = new ChiSoDienNuoc();
        cs.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        cs.setIdHopDong(c.getLong(c.getColumnIndexOrThrow("idHopDong")));
        cs.setKy(c.getString(c.getColumnIndexOrThrow("ky")));
        cs.setChiSoDienMoi(c.getInt(c.getColumnIndexOrThrow("chiSoDienMoi")));
        cs.setChiSoNuocMoi(c.getInt(c.getColumnIndexOrThrow("chiSoNuocMoi")));
        return cs;
    }

    private static ContentValues toValues(ChiSoDienNuoc c) {
        ContentValues values = new ContentValues();
        values.put("chiSoDienMoi", c.getChiSoDienMoi());
        values.put("chiSoNuocMoi", c.getChiSoNuocMoi());
        return values;
    }
}
