package com.example.nhatrodoan.database;

import com.example.nhatrodoan.models.DayTro;

import java.util.ArrayList;
import java.util.List;

/** DAO giả giữ dữ liệu trong bộ nhớ, trả bản sao giống như đọc từ CSDL thật. */
public class FakeDayTroDao extends DayTroDao {

    private final FakeNhaTroDb db;
    private final List<DayTro> rows = new ArrayList<>();
    private long idKeTiep = 1;

    public FakeDayTroDao(FakeNhaTroDb db) {
        super(null);
        this.db = db;
    }

    @Override
    public List<DayTro> getAll() {
        List<DayTro> ds = new ArrayList<>();
        for (DayTro d : rows) {
            ds.add(copy(d));
        }
        return ds;
    }

    @Override
    public long insert(DayTro d) {
        db.requireTransaction();
        DayTro row = copy(d);
        row.setId(idKeTiep++);
        rows.add(row);
        return row.getId();
    }

    @Override
    public void update(DayTro d) {
        db.requireTransaction();
        rows.replaceAll(row -> row.getId() == d.getId() ? copy(d) : row);
    }

    @Override
    public void delete(long id) {
        db.requireTransaction();
        rows.removeIf(row -> row.getId() == id);
    }

    String getTenDay(long id) {
        for (DayTro d : rows) {
            if (d.getId() == id) {
                return d.getTenDay();
            }
        }
        throw new AssertionError("Vi phạm khóa ngoại: không có dãy " + id);
    }

    private static DayTro copy(DayTro d) {
        DayTro moi = new DayTro();
        moi.setId(d.getId());
        moi.setTenDay(d.getTenDay());
        return moi;
    }
}
