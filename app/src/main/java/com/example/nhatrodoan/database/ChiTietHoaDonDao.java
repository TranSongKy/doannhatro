package com.example.nhatrodoan.database;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.nhatrodoan.models.ChiTietHoaDon;

import java.util.ArrayList;
import java.util.List;

/** Đọc, ghi bảng ChiTietHoaDon. HoaDonDao gọi lớp này, nơi khác chỉ cần làm việc với HoaDon. */
public class ChiTietHoaDonDao {

    private static final String TABLE = "ChiTietHoaDon";

    private final DatabaseHelper dbHelper;

    public ChiTietHoaDonDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    /** Khoản của mọi hóa đơn. Đọc một lần thay vì hỏi CSDL theo từng hóa đơn. */
    public List<ChiTietHoaDon> getAll() {
        return query(null);
    }

    public List<ChiTietHoaDon> getByHoaDon(long idHoaDon) {
        return query("idHoaDon = ?", String.valueOf(idHoaDon));
    }

    public long insert(ChiTietHoaDon ct) {
        ContentValues values = toValues(ct);
        values.put("idHoaDon", ct.getIdHoaDon());
        values.put("loaiKhoan", ct.getLoaiKhoan());
        return dbHelper.getWritableDatabase().insertOrThrow(TABLE, null, values);
    }

    /** Sửa số của một dòng. Dòng không chuyển sang hóa đơn hay loại khoản khác được. */
    public void update(ChiTietHoaDon ct) {
        dbHelper.getWritableDatabase().update(
                TABLE, toValues(ct), "id = ?", new String[]{String.valueOf(ct.getId())});
    }

    /** Xếp theo id, tức là đúng thứ tự lúc lập: tiền phòng, điện, nước, internet, rác, gửi xe. */
    private List<ChiTietHoaDon> query(String where, String... args) {
        List<ChiTietHoaDon> ds = new ArrayList<>();
        try (Cursor c = dbHelper.getReadableDatabase().query(
                TABLE, null, where, args, null, null, "id")) {
            while (c.moveToNext()) {
                ds.add(readRow(c));
            }
        }
        return ds;
    }

    private static ChiTietHoaDon readRow(Cursor c) {
        ChiTietHoaDon ct = new ChiTietHoaDon();
        ct.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        ct.setIdHoaDon(c.getLong(c.getColumnIndexOrThrow("idHoaDon")));
        ct.setLoaiKhoan(c.getString(c.getColumnIndexOrThrow("loaiKhoan")));
        ct.setChiSoCu(getInteger(c, "chiSoCu"));
        ct.setChiSoMoi(getInteger(c, "chiSoMoi"));
        ct.setSoLuong(getInteger(c, "soLuong"));
        int cotDonGia = c.getColumnIndexOrThrow("donGia");
        ct.setDonGia(c.isNull(cotDonGia) ? null : c.getLong(cotDonGia));
        ct.setThanhTien(c.getLong(c.getColumnIndexOrThrow("thanhTien")));
        return ct;
    }

    /** getInt của cột NULL trả về 0, nên phải hỏi isNull trước. */
    private static Integer getInteger(Cursor c, String ten) {
        int cot = c.getColumnIndexOrThrow(ten);
        return c.isNull(cot) ? null : c.getInt(cot);
    }

    private static ContentValues toValues(ChiTietHoaDon ct) {
        ContentValues values = new ContentValues();
        values.put("chiSoCu", ct.getChiSoCu());
        values.put("chiSoMoi", ct.getChiSoMoi());
        values.put("soLuong", ct.getSoLuong());
        values.put("donGia", ct.getDonGia());
        values.put("thanhTien", ct.getThanhTien());
        return values;
    }
}
