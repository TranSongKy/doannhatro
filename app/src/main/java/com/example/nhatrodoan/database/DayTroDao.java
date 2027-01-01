package com.example.nhatrodoan.database;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.nhatrodoan.models.DayTro;

import java.util.ArrayList;
import java.util.List;

/** Đọc, ghi bảng DayTro. Không kiểm quyền và điều kiện ở đây, việc đó của NhaTroManager. */
public class DayTroDao {

    private static final String TABLE = "DayTro";
    private static final String WHERE_ID = "id = ?";

    private final DatabaseHelper dbHelper;

    public DayTroDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    public List<DayTro> getAll() {
        List<DayTro> ds = new ArrayList<>();
        try (Cursor c = dbHelper.getReadableDatabase()
                .query(TABLE, null, null, null, null, null, "tenDay")) {
            while (c.moveToNext()) {
                DayTro d = new DayTro();
                d.setId(c.getLong(c.getColumnIndexOrThrow("id")));
                d.setTenDay(c.getString(c.getColumnIndexOrThrow("tenDay")));
                ds.add(d);
            }
        }
        return ds;
    }

    public long insert(DayTro d) {
        return dbHelper.getWritableDatabase().insertOrThrow(TABLE, null, toValues(d));
    }

    public void update(DayTro d) {
        dbHelper.getWritableDatabase().update(TABLE, toValues(d), WHERE_ID, toArgs(d.getId()));
    }

    public void delete(long id) {
        dbHelper.getWritableDatabase().delete(TABLE, WHERE_ID, toArgs(id));
    }

    private static ContentValues toValues(DayTro d) {
        ContentValues values = new ContentValues();
        values.put("tenDay", d.getTenDay());
        return values;
    }

    private static String[] toArgs(long id) {
        return new String[]{String.valueOf(id)};
    }
}
