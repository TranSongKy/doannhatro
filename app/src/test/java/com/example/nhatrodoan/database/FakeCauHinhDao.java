package com.example.nhatrodoan.database;

import com.example.nhatrodoan.models.CauHinh;

/** DAO giả: cauHinh là null nghĩa là Admin chưa lưu cấu hình. */
public class FakeCauHinhDao extends CauHinhDao {

    public CauHinh cauHinh;

    public FakeCauHinhDao() {
        super(null);
    }

    @Override
    public CauHinh get() {
        return cauHinh;
    }
}
