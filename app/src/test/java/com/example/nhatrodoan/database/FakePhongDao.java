package com.example.nhatrodoan.database;

import com.example.nhatrodoan.models.Phong;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * DAO giả giữ phòng trong bộ nhớ. Hợp đồng, người thuê, sự cố chỉ là tập mã phòng
 * để test đặt thẳng vào, vì các module đó chưa có.
 */
public class FakePhongDao extends PhongDao {

    public final Set<Long> coHopDongConHieuLuc = new HashSet<>();
    public final Set<Long> coHopDongDaKetThuc = new HashSet<>();
    public final Set<Long> coNguoiThue = new HashSet<>();
    public final Set<Long> coSuCo = new HashSet<>();

    private final FakeNhaTroDb db;
    private final FakeDayTroDao dayTroDao;
    private final List<Phong> rows = new ArrayList<>();
    private long idKeTiep = 1;

    public FakePhongDao(FakeNhaTroDb db, FakeDayTroDao dayTroDao) {
        super(null);
        this.db = db;
        this.dayTroDao = dayTroDao;
    }

    @Override
    public List<Phong> getAll() {
        List<Phong> ds = new ArrayList<>();
        for (Phong p : rows) {
            ds.add(read(p));
        }
        return ds;
    }

    @Override
    public Phong getById(long id) {
        for (Phong p : rows) {
            if (p.getId() == id) {
                return read(p);
            }
        }
        return null;
    }

    @Override
    public long insert(Phong p) {
        db.requireTransaction();
        Phong row = copy(p);
        row.setId(idKeTiep++);
        row.setBaoTri(false);
        rows.add(row);
        return row.getId();
    }

    @Override
    public void update(Phong p) {
        db.requireTransaction();
        for (Phong row : rows) {
            if (row.getId() == p.getId()) {
                row.setIdDayTro(p.getIdDayTro());
                row.setMaPhong(p.getMaPhong());
                row.setGiaNiemYet(p.getGiaNiemYet());
            }
        }
    }

    @Override
    public void updateBaoTri(long id, boolean baoTri) {
        db.requireTransaction();
        for (Phong row : rows) {
            if (row.getId() == id) {
                row.setBaoTri(baoTri);
            }
        }
    }

    @Override
    public void delete(long id) {
        db.requireTransaction();
        rows.removeIf(row -> row.getId() == id);
    }

    @Override
    public boolean hasPhongInDay(long idDayTro) {
        db.requireTransaction();
        for (Phong p : rows) {
            if (p.getIdDayTro() == idDayTro) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean hasHopDong(long idPhong) {
        db.requireTransaction();
        return coHopDongConHieuLuc.contains(idPhong) || coHopDongDaKetThuc.contains(idPhong);
    }

    @Override
    public boolean hasNguoiThue(long idPhong) {
        db.requireTransaction();
        return coNguoiThue.contains(idPhong);
    }

    @Override
    public boolean hasSuCo(long idPhong) {
        db.requireTransaction();
        return coSuCo.contains(idPhong);
    }

    private Phong read(Phong row) {
        Phong p = copy(row);
        p.setTenDay(dayTroDao.getTenDay(row.getIdDayTro()));
        if (coHopDongConHieuLuc.contains(row.getId())) {
            p.setTrangThai(Phong.TRANG_THAI_DANG_THUE);
        } else {
            p.setTrangThai(row.isBaoTri() ? Phong.TRANG_THAI_BAO_TRI : Phong.TRANG_THAI_TRONG);
        }
        return p;
    }

    private static Phong copy(Phong p) {
        Phong moi = new Phong();
        moi.setId(p.getId());
        moi.setIdDayTro(p.getIdDayTro());
        moi.setMaPhong(p.getMaPhong());
        moi.setGiaNiemYet(p.getGiaNiemYet());
        moi.setBaoTri(p.isBaoTri());
        return moi;
    }
}
