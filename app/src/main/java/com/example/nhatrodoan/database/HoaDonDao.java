package com.example.nhatrodoan.database;

import android.content.ContentValues;
import android.database.Cursor;

import com.example.nhatrodoan.models.ChiTietHoaDon;
import com.example.nhatrodoan.models.HoaDon;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Đọc, ghi bảng HoaDon cùng các khoản tiền của nó. Kiểm quyền và điều kiện là việc của Manager.
 * Hàm ghi đụng nhiều dòng nên Manager phải gọi trong runInTransaction().
 */
public class HoaDonDao {

    private static final String TABLE = "HoaDon";
    private static final String WHERE_ID = "id = ?";

    /** Chưa có lần thanh toán nào thì SUM ra NULL, IFNULL đổi thành 0. */
    private static final String SELECT = "SELECT hd.*, "
            + "(SELECT IFNULL(SUM(t.soTien), 0) FROM ThanhToan t WHERE t.idHoaDon = hd.id) AS daThu "
            + "FROM HoaDon hd ";

    /** SQLite xếp NULL lên đầu, nên hóa đơn nhận phòng đứng trước các kỳ. */
    private static final String ORDER_BY = " ORDER BY hd.idHopDong, hd.ky";

    private final DatabaseHelper dbHelper;
    private final ChiTietHoaDonDao chiTietDao;

    public HoaDonDao(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
        this.chiTietDao = new ChiTietHoaDonDao(dbHelper);
    }

    /** Mọi hóa đơn, trong cùng hợp đồng thì cũ đứng trước. Chỉ hai câu truy vấn dù có bao nhiêu hóa đơn. */
    public List<HoaDon> getAll() {
        List<HoaDon> ds = query("");
        Map<Long, HoaDon> theoId = new HashMap<>();
        for (HoaDon hd : ds) {
            theoId.put(hd.getId(), hd);
        }
        for (ChiTietHoaDon ct : chiTietDao.getAll()) {
            theoId.get(ct.getIdHoaDon()).getDsChiTiet().add(ct);
        }
        return ds;
    }

    /** Các hóa đơn của một hợp đồng, cũ đứng trước. */
    public List<HoaDon> getByHopDong(long idHopDong) {
        return readChiTiet(query("WHERE hd.idHopDong = ?", String.valueOf(idHopDong)));
    }

    /** Trả về null khi không có hóa đơn mã đó. */
    public HoaDon getById(long id) {
        List<HoaDon> ds = readChiTiet(query("WHERE hd.id = ?", String.valueOf(id)));
        return ds.isEmpty() ? null : ds.get(0);
    }

    /** Lưu hóa đơn và mọi khoản của nó, trả về mã hóa đơn. */
    public long insert(HoaDon hd) {
        ContentValues values = new ContentValues();
        values.put("idHopDong", hd.getIdHopDong());
        values.put("loaiHoaDon", hd.getLoaiHoaDon());
        values.put("ky", hd.getKy());
        values.put("ngayLap", hd.getNgayLap());
        values.put("giaThueDaDung", hd.getGiaThueDaDung());
        long id = dbHelper.getWritableDatabase().insertOrThrow(TABLE, null, values);
        for (ChiTietHoaDon ct : hd.getDsChiTiet()) {
            ct.setIdHoaDon(id);
            chiTietDao.insert(ct);
        }
        return id;
    }

    /** Ghi lại các khoản sau khi sửa chỉ số. Ngày lập và thanh toán giữ nguyên (FR38.3). */
    public void update(HoaDon hd) {
        for (ChiTietHoaDon ct : hd.getDsChiTiet()) {
            chiTietDao.update(ct);
        }
    }

    /** Các khoản tự mất theo (ON DELETE CASCADE). Hóa đơn đã có thanh toán thì khóa ngoại chặn lại. */
    public void delete(long id) {
        dbHelper.getWritableDatabase().delete(TABLE, WHERE_ID, new String[]{String.valueOf(id)});
    }

    private List<HoaDon> readChiTiet(List<HoaDon> ds) {
        for (HoaDon hd : ds) {
            hd.setDsChiTiet(chiTietDao.getByHoaDon(hd.getId()));
        }
        return ds;
    }

    private List<HoaDon> query(String where, String... args) {
        List<HoaDon> ds = new ArrayList<>();
        try (Cursor c = dbHelper.getReadableDatabase().rawQuery(SELECT + where + ORDER_BY, args)) {
            while (c.moveToNext()) {
                ds.add(readRow(c));
            }
        }
        return ds;
    }

    private static HoaDon readRow(Cursor c) {
        HoaDon hd = new HoaDon();
        hd.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        hd.setIdHopDong(c.getLong(c.getColumnIndexOrThrow("idHopDong")));
        hd.setLoaiHoaDon(c.getString(c.getColumnIndexOrThrow("loaiHoaDon")));
        hd.setKy(c.getString(c.getColumnIndexOrThrow("ky")));
        hd.setNgayLap(c.getString(c.getColumnIndexOrThrow("ngayLap")));
        hd.setGiaThueDaDung(getLong(c, "giaThueDaDung"));
        hd.setTienPhongNgayConLai(getLong(c, "tienPhongNgayConLai"));
        hd.setKhoanGiam(c.getLong(c.getColumnIndexOrThrow("khoanGiam")));
        hd.setDaThu(c.getLong(c.getColumnIndexOrThrow("daThu")));
        return hd;
    }

    private static Long getLong(Cursor c, String ten) {
        int cot = c.getColumnIndexOrThrow(ten);
        return c.isNull(cot) ? null : c.getLong(cot);
    }
}
