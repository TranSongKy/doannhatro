package com.example.nhatrodoan.database;

import com.example.nhatrodoan.models.HoaDon;
import com.example.nhatrodoan.models.ThanhToan;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** DAO giả giữ các lần thu trong bộ nhớ. Cộng thẳng vào HoaDon.daThu, thay cho câu SUM của HoaDonDao thật. */
public class FakeThanhToanDao extends ThanhToanDao {

    private final FakeNhaTroDb db;
    private final FakeHoaDonDao hoaDonDao;
    private final List<ThanhToan> rows = new ArrayList<>();
    private long idKeTiep = 1;

    public FakeThanhToanDao(FakeNhaTroDb db, FakeHoaDonDao hoaDonDao) {
        super(null);
        this.db = db;
        this.hoaDonDao = hoaDonDao;
    }

    @Override
    public List<ThanhToan> getByHoaDon(long idHoaDon) {
        List<ThanhToan> ds = new ArrayList<>();
        for (ThanhToan tt : rows) {
            if (tt.getIdHoaDon() == idHoaDon) {
                ds.add(copy(tt));
            }
        }
        ds.sort(Comparator.comparing(ThanhToan::getNgayTra).thenComparing(ThanhToan::getId).reversed());
        return ds;
    }

    @Override
    public ThanhToan getById(long id) {
        for (ThanhToan tt : rows) {
            if (tt.getId() == id) {
                return copy(tt);
            }
        }
        return null;
    }

    @Override
    public void insert(ThanhToan tt) {
        db.requireTransaction();
        ThanhToan row = copy(tt);
        row.setId(idKeTiep++);
        rows.add(row);
        addDaThu(row.getIdHoaDon(), row.getSoTien());
    }

    @Override
    public void delete(long id) {
        db.requireTransaction();
        ThanhToan row = getById(id);
        rows.removeIf(tt -> tt.getId() == id);
        addDaThu(row.getIdHoaDon(), -row.getSoTien());
    }

    private void addDaThu(long idHoaDon, long soTien) {
        HoaDon hd = hoaDonDao.getRow(idHoaDon);
        hd.setDaThu(hd.getDaThu() + soTien);
    }

    private static ThanhToan copy(ThanhToan tt) {
        ThanhToan moi = new ThanhToan();
        moi.setId(tt.getId());
        moi.setIdHoaDon(tt.getIdHoaDon());
        moi.setSoTien(tt.getSoTien());
        moi.setNgayTra(tt.getNgayTra());
        moi.setHinhThuc(tt.getHinhThuc());
        return moi;
    }
}
