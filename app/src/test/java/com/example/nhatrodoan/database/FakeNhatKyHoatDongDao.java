package com.example.nhatrodoan.database;

import com.example.nhatrodoan.models.NhatKyHoatDong;

import java.util.ArrayList;
import java.util.List;

/** DAO giả cho nhật ký. Đặt biLoi = true để thử trường hợp ghi nhật ký thất bại. */
public class FakeNhatKyHoatDongDao extends NhatKyHoatDongDao {

    public boolean biLoi;
    List<NhatKyHoatDong> rows = new ArrayList<>();

    public FakeNhatKyHoatDongDao() {
        super(null);
    }

    @Override
    public List<NhatKyHoatDong> getAll() {
        return new ArrayList<>(rows);
    }

    @Override
    public long insert(NhatKyHoatDong nk) {
        if (biLoi) {
            throw new IllegalStateException("Giả lập lỗi ghi nhật ký");
        }
        rows.add(nk);
        return rows.size();
    }
}
