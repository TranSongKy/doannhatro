package com.example.nhatrodoan.database;

import com.example.nhatrodoan.models.NhatKyHoatDong;
import com.example.nhatrodoan.models.TaiKhoan;

import java.util.ArrayList;
import java.util.List;

/** Giả lập transaction: việc bên trong bị lỗi thì trả hai bảng về như trước khi làm. */
public class FakeDatabaseHelper extends DatabaseHelper {

    private final FakeTaiKhoanDao taiKhoanDao;
    private final FakeNhatKyHoatDongDao nhatKyDao;

    public FakeDatabaseHelper(FakeTaiKhoanDao taiKhoanDao, FakeNhatKyHoatDongDao nhatKyDao) {
        super(null);
        this.taiKhoanDao = taiKhoanDao;
        this.nhatKyDao = nhatKyDao;
    }

    @Override
    public void runInTransaction(Runnable viec) {
        List<TaiKhoan> taiKhoanCu = FakeTaiKhoanDao.copyAll(taiKhoanDao.rows);
        List<NhatKyHoatDong> nhatKyCu = new ArrayList<>(nhatKyDao.rows);
        try {
            viec.run();
        } catch (RuntimeException e) {
            taiKhoanDao.rows = taiKhoanCu;
            nhatKyDao.rows = nhatKyCu;
            throw e;
        }
    }
}
