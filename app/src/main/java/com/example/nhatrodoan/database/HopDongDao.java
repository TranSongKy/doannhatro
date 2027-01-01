package com.example.nhatrodoan.database;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.nhatrodoan.models.HopDong;

import java.util.ArrayList;
import java.util.List;

/** Đọc, ghi bảng HopDong. Không kiểm quyền và điều kiện ở đây, việc đó của HopDongManager. */
public class HopDongDao {

    private static final String TABLE = "HopDong";
    private static final String WHERE_ID = "id = ?";

    private static final String SELECT =
            "SELECT h.*, p.maPhong, n.hoTen AS tenNguoiDaiDien "
                    + "FROM HopDong h JOIN Phong p ON p.id = h.idPhong "
                    + "JOIN NguoiThue n ON n.id = h.idNguoiDaiDien ";

    private final DatabaseHelper dbHelper;

    public HopDongDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    /** Hợp đồng còn hiệu lực đứng trước, cái nào hết hạn sớm thì lên đầu. Đã kết thúc đứng sau, mới nhất trước. */
    public List<HopDong> getAll() {
        // So sánh trong SQLite trả về 0 hoặc 1, nên "chưa có lý do kết thúc" (0) đứng trước.
        return query("ORDER BY h.lyDoKetThuc IS NOT NULL, h.ngayTraPhong DESC, h.ngayKetThuc, p.maPhong");
    }

    /** Lịch sử hợp đồng của một phòng: cái còn hiệu lực đứng đầu, rồi từ mới tới cũ (FR08.1). */
    public List<HopDong> getByPhong(long idPhong) {
        return query("WHERE h.idPhong = ? ORDER BY h.lyDoKetThuc IS NOT NULL, h.ngayBatDau DESC, h.id DESC",
                String.valueOf(idPhong));
    }

    /** Trả về null khi không có hợp đồng mã đó. */
    public HopDong getById(long id) {
        List<HopDong> ds = query("WHERE h.id = ?", String.valueOf(id));
        return ds.isEmpty() ? null : ds.get(0);
    }

    public long insert(HopDong h) {
        ContentValues values = toValuesSuaDuoc(h);
        values.put("idPhong", h.getIdPhong());
        values.put("ngayBatDau", h.getNgayBatDau());
        values.put("cachThu", h.getCachThu());
        values.put("tienCoc", h.getTienCoc());
        values.put("chiSoDienBanDau", h.getChiSoDienBanDau());
        values.put("chiSoNuocBanDau", h.getChiSoNuocBanDau());
        return dbHelper.getWritableDatabase().insertOrThrow(TABLE, null, values);
    }

    /** Chỉ ghi các cột được phép sửa. Cách thu không nằm trong đó nên không có đường nào sửa được (FR21.3). */
    public void update(HopDong h) {
        dbHelper.getWritableDatabase().update(TABLE, toValuesSuaDuoc(h), WHERE_ID, toArgs(h.getId()));
    }

    /** Chỉ số lúc nhận phòng có đường sửa riêng (FR38.2), để sửa hợp đồng bình thường không đụng tới nó. */
    public void updateChiSoBanDau(long id, int chiSoDien, int chiSoNuoc) {
        ContentValues values = new ContentValues();
        values.put("chiSoDienBanDau", chiSoDien);
        values.put("chiSoNuocBanDau", chiSoNuoc);
        dbHelper.getWritableDatabase().update(TABLE, values, WHERE_ID, toArgs(id));
    }

    public void delete(long id) {
        dbHelper.getWritableDatabase().delete(TABLE, WHERE_ID, toArgs(id));
    }

    private List<HopDong> query(String phanSau, String... args) {
        List<HopDong> ds = new ArrayList<>();
        try (Cursor c = dbHelper.getReadableDatabase().rawQuery(SELECT + phanSau, args)) {
            while (c.moveToNext()) {
                ds.add(readRow(c));
            }
        }
        return ds;
    }

    private static HopDong readRow(Cursor c) {
        HopDong h = new HopDong();
        h.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        h.setIdPhong(c.getLong(c.getColumnIndexOrThrow("idPhong")));
        h.setIdNguoiDaiDien(c.getLong(c.getColumnIndexOrThrow("idNguoiDaiDien")));
        h.setNgayBatDau(c.getString(c.getColumnIndexOrThrow("ngayBatDau")));
        h.setNgayKetThuc(c.getString(c.getColumnIndexOrThrow("ngayKetThuc")));
        h.setCachThu(c.getString(c.getColumnIndexOrThrow("cachThu")));
        h.setTienCoc(c.getLong(c.getColumnIndexOrThrow("tienCoc")));
        h.setSoXe(c.getInt(c.getColumnIndexOrThrow("soXe")));
        h.setChiSoDienBanDau(c.getInt(c.getColumnIndexOrThrow("chiSoDienBanDau")));
        h.setChiSoNuocBanDau(c.getInt(c.getColumnIndexOrThrow("chiSoNuocBanDau")));
        // getLong của cột NULL trả về 0, nên phải hỏi isNull trước để giữ đúng nghĩa "chưa đổi giá".
        int cotGiaTruoc = c.getColumnIndexOrThrow("giaTruoc");
        h.setGiaTruoc(c.isNull(cotGiaTruoc) ? null : c.getLong(cotGiaTruoc));
        h.setGiaMoi(c.getLong(c.getColumnIndexOrThrow("giaMoi")));
        h.setThangApDung(c.getString(c.getColumnIndexOrThrow("thangApDung")));
        h.setNgayTraPhong(c.getString(c.getColumnIndexOrThrow("ngayTraPhong")));
        h.setLyDoKetThuc(c.getString(c.getColumnIndexOrThrow("lyDoKetThuc")));
        h.setMaPhong(c.getString(c.getColumnIndexOrThrow("maPhong")));
        h.setTenNguoiDaiDien(c.getString(c.getColumnIndexOrThrow("tenNguoiDaiDien")));
        return h;
    }

    private static ContentValues toValuesSuaDuoc(HopDong h) {
        ContentValues values = new ContentValues();
        values.put("idNguoiDaiDien", h.getIdNguoiDaiDien());
        values.put("ngayKetThuc", h.getNgayKetThuc());
        values.put("soXe", h.getSoXe());
        values.put("giaTruoc", h.getGiaTruoc());
        values.put("giaMoi", h.getGiaMoi());
        values.put("thangApDung", h.getThangApDung());
        return values;
    }

    private static String[] toArgs(long id) {
        return new String[]{String.valueOf(id)};
    }
}
