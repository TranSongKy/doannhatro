package com.example.nhatrodoan.database;

import com.example.nhatrodoan.models.ChiSoDienNuoc;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** DAO giả giữ chỉ số trong bộ nhớ, trả về kỳ cũ trước giống câu ORDER BY thật. */
public class FakeChiSoDienNuocDao extends ChiSoDienNuocDao {

    private final FakeNhaTroDb db;
    private final List<ChiSoDienNuoc> rows = new ArrayList<>();

    public FakeChiSoDienNuocDao(FakeNhaTroDb db) {
        super(null);
        this.db = db;
    }

    @Override
    public List<ChiSoDienNuoc> getAll() {
        List<ChiSoDienNuoc> ds = new ArrayList<>();
        for (ChiSoDienNuoc c : rows) {
            ds.add(copy(c));
        }
        ds.sort(Comparator.comparing(ChiSoDienNuoc::getIdHopDong).thenComparing(ChiSoDienNuoc::getKy));
        return ds;
    }

    @Override
    public List<ChiSoDienNuoc> getByHopDong(long idHopDong) {
        List<ChiSoDienNuoc> ds = getAll();
        ds.removeIf(c -> c.getIdHopDong() != idHopDong);
        return ds;
    }

    @Override
    public long insert(ChiSoDienNuoc c) {
        db.requireTransaction();
        ChiSoDienNuoc row = copy(c);
        row.setId(rows.size() + 1);
        rows.add(row);
        return row.getId();
    }

    @Override
    public void update(ChiSoDienNuoc c) {
        db.requireTransaction();
        for (ChiSoDienNuoc row : rows) {
            if (row.getIdHopDong() == c.getIdHopDong() && row.getKy().equals(c.getKy())) {
                row.setChiSoDienMoi(c.getChiSoDienMoi());
                row.setChiSoNuocMoi(c.getChiSoNuocMoi());
            }
        }
    }

    private static ChiSoDienNuoc copy(ChiSoDienNuoc c) {
        ChiSoDienNuoc moi = new ChiSoDienNuoc();
        moi.setId(c.getId());
        moi.setIdHopDong(c.getIdHopDong());
        moi.setKy(c.getKy());
        moi.setChiSoDienMoi(c.getChiSoDienMoi());
        moi.setChiSoNuocMoi(c.getChiSoNuocMoi());
        return moi;
    }
}
