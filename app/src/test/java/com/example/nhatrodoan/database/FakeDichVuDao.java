package com.example.nhatrodoan.database;

import com.example.nhatrodoan.models.DichVu;

import java.util.ArrayList;
import java.util.List;

/** DAO giả giữ bảng giá trong bộ nhớ: sẵn 5 dòng chưa có giá, giống CSDL vừa tạo. */
public class FakeDichVuDao extends DichVuDao {

    private final FakeNhaTroDb db;
    private final List<DichVu> rows = new ArrayList<>();

    public FakeDichVuDao(FakeNhaTroDb db) {
        super(null);
        this.db = db;
        for (String loai : new String[]{DichVu.LOAI_DIEN, DichVu.LOAI_NUOC, DichVu.LOAI_INTERNET,
                DichVu.LOAI_RAC, DichVu.LOAI_GUI_XE}) {
            rows.add(new DichVu(loai, null));
        }
    }

    @Override
    public List<DichVu> getAll() {
        List<DichVu> ds = new ArrayList<>();
        for (DichVu d : rows) {
            ds.add(new DichVu(d.getLoaiDichVu(), d.getDonGia()));
        }
        return ds;
    }

    @Override
    public void update(DichVu d) {
        db.requireTransaction();
        for (DichVu row : rows) {
            if (row.getLoaiDichVu().equals(d.getLoaiDichVu())) {
                row.setDonGia(d.getDonGia());
            }
        }
    }
}
