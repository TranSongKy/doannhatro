package com.example.nhatrodoan.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.DatabaseUtils;

import com.example.nhatrodoan.models.NguoiThue;

import java.util.ArrayList;
import java.util.List;

/** Đọc, ghi bảng NguoiThue. Không kiểm quyền và điều kiện ở đây, việc đó của Manager. */
public class NguoiThueDao {

    private static final String TABLE = "NguoiThue";
    private static final String WHERE_ID = "id = ?";

    private static final String SELECT =
            "SELECT n.id, n.idPhong, n.hoTen, n.soDienThoai, n.soGiayTo, n.ngayVao, n.ngayRoi, p.maPhong "
                    + "FROM NguoiThue n JOIN Phong p ON p.id = n.idPhong ";

    private final DatabaseHelper dbHelper;

    public NguoiThueDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    /** Người đang ở xếp trước, người đã rời xếp sau. Trong mỗi nhóm xếp theo phòng rồi tới tên. */
    public List<NguoiThue> getAll() {
        // So sánh trong SQLite trả về 0 hoặc 1, nên "chưa có ngày rời" (0) đứng trước.
        return query("ORDER BY n.ngayRoi IS NOT NULL, p.maPhong, n.hoTen");
    }

    /** Trả về null khi không có người thuê mã đó. */
    public NguoiThue getById(long id) {
        List<NguoiThue> ds = query("WHERE n.id = ?", String.valueOf(id));
        return ds.isEmpty() ? null : ds.get(0);
    }

    /** Người đang ở một phòng, để chọn người đại diện hợp đồng (KT7). */
    public List<NguoiThue> getDangOByPhong(long idPhong) {
        return query("WHERE n.idPhong = ? AND n.ngayRoi IS NULL ORDER BY n.hoTen",
                String.valueOf(idPhong));
    }

    /**
     * Người đang ở chưa có tài khoản, dùng cho Admin. Cố ý chỉ đọc mã, họ tên, phòng: Admin không được
     * xem số điện thoại và số giấy tờ (SRS mục 2), nên các thuộc tính khác để trống.
     */
    public List<NguoiThue> getDangOChuaCoTaiKhoan() {
        List<NguoiThue> ds = new ArrayList<>();
        try (Cursor c = dbHelper.getReadableDatabase().rawQuery(
                "SELECT n.id, n.hoTen, p.maPhong "
                        + "FROM NguoiThue n JOIN Phong p ON p.id = n.idPhong "
                        + "WHERE n.ngayRoi IS NULL "
                        + "AND NOT EXISTS (SELECT 1 FROM TaiKhoan t WHERE t.idNguoiThue = n.id) "
                        + "ORDER BY p.maPhong, n.hoTen", null)) {
            while (c.moveToNext()) {
                NguoiThue n = new NguoiThue();
                n.setId(c.getLong(c.getColumnIndexOrThrow("id")));
                n.setHoTen(c.getString(c.getColumnIndexOrThrow("hoTen")));
                n.setMaPhong(c.getString(c.getColumnIndexOrThrow("maPhong")));
                ds.add(n);
            }
        }
        return ds;
    }

    public long insert(NguoiThue n) {
        return dbHelper.getWritableDatabase().insertOrThrow(TABLE, null, toValues(n));
    }

    public void update(NguoiThue n) {
        dbHelper.getWritableDatabase().update(TABLE, toValues(n), WHERE_ID, toArgs(n.getId()));
    }

    public void delete(long id) {
        dbHelper.getWritableDatabase().delete(TABLE, WHERE_ID, toArgs(id));
    }

    /** Từng đứng tên hợp đồng, tính cả hợp đồng đã kết thúc. */
    public boolean hasHopDong(long idNguoiThue) {
        return hasRow("HopDong", "idNguoiDaiDien = ?", idNguoiThue);
    }

    /** Đang đứng tên hợp đồng còn hiệu lực (chưa có lý do kết thúc). */
    public boolean hasHopDongConHieuLuc(long idNguoiThue) {
        return hasRow("HopDong", "idNguoiDaiDien = ? AND lyDoKetThuc IS NULL", idNguoiThue);
    }

    public boolean hasTaiKhoan(long idNguoiThue) {
        return hasRow("TaiKhoan", "idNguoiThue = ?", idNguoiThue);
    }

    /** Bảng SuCo lưu tài khoản gửi, nên phải đi qua bảng TaiKhoan mới biết người thuê nào gửi. */
    public boolean hasSuCo(long idNguoiThue) {
        return hasRow("SuCo",
                "idTaiKhoanGui IN (SELECT id FROM TaiKhoan WHERE idNguoiThue = ?)", idNguoiThue);
    }

    private boolean hasRow(String bang, String where, long id) {
        return DatabaseUtils.queryNumEntries(
                dbHelper.getReadableDatabase(), bang, where, toArgs(id)) > 0;
    }

    private List<NguoiThue> query(String phanSau, String... args) {
        List<NguoiThue> ds = new ArrayList<>();
        try (Cursor c = dbHelper.getReadableDatabase().rawQuery(SELECT + phanSau, args)) {
            while (c.moveToNext()) {
                ds.add(readRow(c));
            }
        }
        return ds;
    }

    private static NguoiThue readRow(Cursor c) {
        NguoiThue n = new NguoiThue();
        n.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        n.setIdPhong(c.getLong(c.getColumnIndexOrThrow("idPhong")));
        n.setHoTen(c.getString(c.getColumnIndexOrThrow("hoTen")));
        n.setSoDienThoai(c.getString(c.getColumnIndexOrThrow("soDienThoai")));
        n.setSoGiayTo(c.getString(c.getColumnIndexOrThrow("soGiayTo")));
        n.setNgayVao(c.getString(c.getColumnIndexOrThrow("ngayVao")));
        // Cột đang NULL thì getString trả về null, đúng với ý "đang ở".
        n.setNgayRoi(c.getString(c.getColumnIndexOrThrow("ngayRoi")));
        n.setMaPhong(c.getString(c.getColumnIndexOrThrow("maPhong")));
        return n;
    }

    private static ContentValues toValues(NguoiThue n) {
        ContentValues values = new ContentValues();
        values.put("idPhong", n.getIdPhong());
        values.put("hoTen", n.getHoTen());
        values.put("soDienThoai", n.getSoDienThoai());
        values.put("soGiayTo", n.getSoGiayTo());
        values.put("ngayVao", n.getNgayVao());
        values.put("ngayRoi", n.getNgayRoi());
        return values;
    }

    private static String[] toArgs(long id) {
        return new String[]{String.valueOf(id)};
    }
}
