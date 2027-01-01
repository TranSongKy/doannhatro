package com.example.nhatrodoan.database;

import com.example.nhatrodoan.models.NguoiThue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * DAO giả giữ người thuê trong bộ nhớ. Hợp đồng, tài khoản, sự cố chỉ là tập mã người thuê
 * để test đặt thẳng vào.
 */
public class FakeNguoiThueDao extends NguoiThueDao {

    public final Set<Long> coHopDongConHieuLuc = new HashSet<>();
    public final Set<Long> coHopDongDaKetThuc = new HashSet<>();
    public final Set<Long> coTaiKhoan = new HashSet<>();
    public final Set<Long> coSuCo = new HashSet<>();

    private final FakeNhaTroDb db;
    private final FakePhongDao phongDao;
    private final List<NguoiThue> rows = new ArrayList<>();
    private long idKeTiep = 1;

    public FakeNguoiThueDao(FakeNhaTroDb db, FakePhongDao phongDao) {
        super(null);
        this.db = db;
        this.phongDao = phongDao;
    }

    /** Dùng cho TaiKhoanManagerTest: chỉ cần có vài người thuê để gắn. */
    public FakeNguoiThueDao(long... cacId) {
        this(new FakeNhaTroDb(), null);
        for (long id : cacId) {
            NguoiThue n = new NguoiThue();
            n.setId(id);
            n.setHoTen("Người mẫu " + id);
            rows.add(n);
        }
    }

    @Override
    public List<NguoiThue> getAll() {
        List<NguoiThue> ds = new ArrayList<>();
        for (boolean daRoi : new boolean[]{false, true}) {
            for (NguoiThue n : rows) {
                if (n.isDaRoi() == daRoi) {
                    ds.add(read(n));
                }
            }
        }
        return ds;
    }

    @Override
    public NguoiThue getById(long id) {
        for (NguoiThue n : rows) {
            if (n.getId() == id) {
                return read(n);
            }
        }
        return null;
    }

    @Override
    public List<NguoiThue> getDangOByPhong(long idPhong) {
        List<NguoiThue> ds = getAll();
        ds.removeIf(n -> n.isDaRoi() || n.getIdPhong() != idPhong);
        return ds;
    }

    @Override
    public List<NguoiThue> getDangOChuaCoTaiKhoan() {
        List<NguoiThue> ds = getAll();
        ds.removeIf(n -> n.isDaRoi() || coTaiKhoan.contains(n.getId()));
        return ds;
    }

    @Override
    public long insert(NguoiThue n) {
        db.requireTransaction();
        NguoiThue row = copy(n);
        row.setId(idKeTiep++);
        rows.add(row);
        return row.getId();
    }

    @Override
    public void update(NguoiThue n) {
        db.requireTransaction();
        rows.replaceAll(row -> row.getId() == n.getId() ? copy(n) : row);
    }

    @Override
    public void delete(long id) {
        db.requireTransaction();
        rows.removeIf(row -> row.getId() == id);
    }

    @Override
    public boolean hasHopDong(long idNguoiThue) {
        db.requireTransaction();
        return coHopDongConHieuLuc.contains(idNguoiThue) || coHopDongDaKetThuc.contains(idNguoiThue);
    }

    @Override
    public boolean hasHopDongConHieuLuc(long idNguoiThue) {
        db.requireTransaction();
        return coHopDongConHieuLuc.contains(idNguoiThue);
    }

    @Override
    public boolean hasTaiKhoan(long idNguoiThue) {
        db.requireTransaction();
        return coTaiKhoan.contains(idNguoiThue);
    }

    @Override
    public boolean hasSuCo(long idNguoiThue) {
        db.requireTransaction();
        return coSuCo.contains(idNguoiThue);
    }

    private NguoiThue read(NguoiThue row) {
        NguoiThue n = copy(row);
        if (phongDao != null) {
            n.setMaPhong(phongDao.getById(row.getIdPhong()).getMaPhong());
        }
        return n;
    }

    private static NguoiThue copy(NguoiThue n) {
        NguoiThue moi = new NguoiThue();
        moi.setId(n.getId());
        moi.setIdPhong(n.getIdPhong());
        moi.setHoTen(n.getHoTen());
        moi.setSoDienThoai(n.getSoDienThoai());
        moi.setSoGiayTo(n.getSoGiayTo());
        moi.setNgayVao(n.getNgayVao());
        moi.setNgayRoi(n.getNgayRoi());
        return moi;
    }
}
