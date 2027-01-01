package com.example.nhatrodoan.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.DatabaseUtils;

import com.example.nhatrodoan.models.Phong;

import java.util.ArrayList;
import java.util.List;

/** Đọc, ghi bảng Phong. Không kiểm quyền và điều kiện ở đây, việc đó của NhaTroManager. */
public class PhongDao {

    private static final String TABLE = "Phong";
    private static final String WHERE_ID = "id = ?";
    private static final String WHERE_ID_PHONG = "idPhong = ?";

    /**
     * Trạng thái được tính ngay trong câu đọc, không lưu thành cột (FR09), nên lập hay kết thúc
     * hợp đồng là phòng tự đổi trạng thái. Một câu này lấy đủ cho cả danh sách.
     * Còn hiệu lực nghĩa là lyDoKetThuc còn NULL: quá ngày kết thúc mà chưa trả phòng vẫn là đang thuê.
     */
    private static final String SELECT =
            "SELECT p.id, p.idDayTro, p.maPhong, p.giaNiemYet, p.baoTri, d.tenDay, "
                    + "CASE "
                    + "WHEN EXISTS (SELECT 1 FROM HopDong h "
                    + "WHERE h.idPhong = p.id AND h.lyDoKetThuc IS NULL) "
                    + "THEN '" + Phong.TRANG_THAI_DANG_THUE + "' "
                    + "WHEN p.baoTri = 1 THEN '" + Phong.TRANG_THAI_BAO_TRI + "' "
                    + "ELSE '" + Phong.TRANG_THAI_TRONG + "' END AS trangThai "
                    + "FROM Phong p JOIN DayTro d ON d.id = p.idDayTro ";

    private final DatabaseHelper dbHelper;

    public PhongDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    /** Mọi phòng, xếp theo tên dãy rồi tới mã phòng. */
    public List<Phong> getAll() {
        return query("ORDER BY d.tenDay, p.maPhong");
    }

    /** Trả về null khi không có phòng mã đó. */
    public Phong getById(long id) {
        List<Phong> ds = query("WHERE p.id = ?", String.valueOf(id));
        return ds.isEmpty() ? null : ds.get(0);
    }

    /** Phòng mới luôn là không bảo trì: cột baoTri tự lấy giá trị mặc định 0. */
    public long insert(Phong p) {
        return dbHelper.getWritableDatabase().insertOrThrow(TABLE, null, toValues(p));
    }

    /** Chỉ sửa dãy, mã, giá. Bảo trì đi đường riêng là updateBaoTri() vì có điều kiện riêng. */
    public void update(Phong p) {
        update(p.getId(), toValues(p));
    }

    public void updateBaoTri(long id, boolean baoTri) {
        ContentValues values = new ContentValues();
        values.put("baoTri", baoTri ? 1 : 0);
        update(id, values);
    }

    public void delete(long id) {
        dbHelper.getWritableDatabase().delete(TABLE, WHERE_ID, toArgs(id));
    }

    public boolean hasPhongInDay(long idDayTro) {
        return hasRow(TABLE, "idDayTro = ?", idDayTro);
    }

    /** Tính cả hợp đồng đã kết thúc. */
    public boolean hasHopDong(long idPhong) {
        return hasRow("HopDong", WHERE_ID_PHONG, idPhong);
    }

    /** Tính cả người đã rời. */
    public boolean hasNguoiThue(long idPhong) {
        return hasRow("NguoiThue", WHERE_ID_PHONG, idPhong);
    }

    public boolean hasSuCo(long idPhong) {
        return hasRow("SuCo", WHERE_ID_PHONG, idPhong);
    }

    private boolean hasRow(String bang, String where, long id) {
        return DatabaseUtils.queryNumEntries(
                dbHelper.getReadableDatabase(), bang, where, toArgs(id)) > 0;
    }

    private void update(long id, ContentValues values) {
        dbHelper.getWritableDatabase().update(TABLE, values, WHERE_ID, toArgs(id));
    }

    private List<Phong> query(String phanSau, String... args) {
        List<Phong> ds = new ArrayList<>();
        try (Cursor c = dbHelper.getReadableDatabase().rawQuery(SELECT + phanSau, args)) {
            while (c.moveToNext()) {
                ds.add(readRow(c));
            }
        }
        return ds;
    }

    private static Phong readRow(Cursor c) {
        Phong p = new Phong();
        p.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        p.setIdDayTro(c.getLong(c.getColumnIndexOrThrow("idDayTro")));
        p.setMaPhong(c.getString(c.getColumnIndexOrThrow("maPhong")));
        p.setGiaNiemYet(c.getLong(c.getColumnIndexOrThrow("giaNiemYet")));
        p.setBaoTri(c.getInt(c.getColumnIndexOrThrow("baoTri")) == 1);
        p.setTenDay(c.getString(c.getColumnIndexOrThrow("tenDay")));
        p.setTrangThai(c.getString(c.getColumnIndexOrThrow("trangThai")));
        return p;
    }

    private static ContentValues toValues(Phong p) {
        ContentValues values = new ContentValues();
        values.put("idDayTro", p.getIdDayTro());
        values.put("maPhong", p.getMaPhong());
        values.put("giaNiemYet", p.getGiaNiemYet());
        return values;
    }

    private static String[] toArgs(long id) {
        return new String[]{String.valueOf(id)};
    }
}
