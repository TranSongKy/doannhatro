package com.example.nhatrodoan.database;

import com.example.nhatrodoan.models.HopDong;

import java.util.ArrayList;
import java.util.List;

/** DAO giả giữ hợp đồng trong bộ nhớ, báo luôn cho FakePhongDao biết phòng nào đang thuê. */
public class FakeHopDongDao extends HopDongDao {

    private final FakeNhaTroDb db;
    private final FakePhongDao phongDao;
    private final FakeNguoiThueDao nguoiThueDao;
    private final List<HopDong> rows = new ArrayList<>();
    private long idKeTiep = 1;

    public FakeHopDongDao(FakeNhaTroDb db, FakePhongDao phongDao, FakeNguoiThueDao nguoiThueDao) {
        super(null);
        this.db = db;
        this.phongDao = phongDao;
        this.nguoiThueDao = nguoiThueDao;
    }

    /** Đặt thẳng hợp đồng vào "CSDL", không qua Manager. */
    public long addRow(HopDong h) {
        HopDong row = copy(h);
        row.setId(idKeTiep++);
        rows.add(row);
        if (!row.isDaKetThuc()) {
            phongDao.coHopDongConHieuLuc.add(row.getIdPhong());
        }
        return row.getId();
    }

    /** Giả như MD09 đã kết thúc hợp đồng. */
    public void setDaKetThuc(long id, String ngayTraPhong) {
        for (HopDong row : rows) {
            if (row.getId() == id) {
                row.setNgayTraPhong(ngayTraPhong);
                row.setLyDoKetThuc(HopDong.LY_DO_KHACH_TRA_PHONG);
            }
        }
    }

    public void clear() {
        rows.clear();
    }

    @Override
    public List<HopDong> getAll() {
        List<HopDong> ds = new ArrayList<>();
        for (HopDong h : rows) {
            ds.add(read(h));
        }
        return ds;
    }

    @Override
    public List<HopDong> getByPhong(long idPhong) {
        List<HopDong> ds = getAll();
        ds.removeIf(h -> h.getIdPhong() != idPhong);
        return ds;
    }

    @Override
    public HopDong getById(long id) {
        for (HopDong h : rows) {
            if (h.getId() == id) {
                return read(h);
            }
        }
        return null;
    }

    @Override
    public long insert(HopDong h) {
        db.requireTransaction();
        return addRow(h);
    }

    @Override
    public void update(HopDong h) {
        db.requireTransaction();
        for (HopDong row : rows) {
            if (row.getId() == h.getId()) {
                row.setIdNguoiDaiDien(h.getIdNguoiDaiDien());
                row.setNgayKetThuc(h.getNgayKetThuc());
                row.setSoXe(h.getSoXe());
                row.setGiaTruoc(h.getGiaTruoc());
                row.setGiaMoi(h.getGiaMoi());
                row.setThangApDung(h.getThangApDung());
            }
        }
    }

    @Override
    public void updateChiSoBanDau(long id, int chiSoDien, int chiSoNuoc) {
        db.requireTransaction();
        for (HopDong row : rows) {
            if (row.getId() == id) {
                row.setChiSoDienBanDau(chiSoDien);
                row.setChiSoNuocBanDau(chiSoNuoc);
            }
        }
    }

    @Override
    public void delete(long id) {
        db.requireTransaction();
        phongDao.coHopDongConHieuLuc.remove(getById(id).getIdPhong());
        rows.removeIf(row -> row.getId() == id);
    }

    private HopDong read(HopDong row) {
        HopDong h = copy(row);
        h.setMaPhong(phongDao.getById(row.getIdPhong()).getMaPhong());
        h.setTenNguoiDaiDien(nguoiThueDao.getById(row.getIdNguoiDaiDien()).getHoTen());
        return h;
    }

    private static HopDong copy(HopDong h) {
        HopDong moi = new HopDong();
        moi.setId(h.getId());
        moi.setIdPhong(h.getIdPhong());
        moi.setIdNguoiDaiDien(h.getIdNguoiDaiDien());
        moi.setNgayBatDau(h.getNgayBatDau());
        moi.setNgayKetThuc(h.getNgayKetThuc());
        moi.setCachThu(h.getCachThu());
        moi.setTienCoc(h.getTienCoc());
        moi.setSoXe(h.getSoXe());
        moi.setChiSoDienBanDau(h.getChiSoDienBanDau());
        moi.setChiSoNuocBanDau(h.getChiSoNuocBanDau());
        moi.setGiaTruoc(h.getGiaTruoc());
        moi.setGiaMoi(h.getGiaMoi());
        moi.setThangApDung(h.getThangApDung());
        moi.setNgayTraPhong(h.getNgayTraPhong());
        moi.setLyDoKetThuc(h.getLyDoKetThuc());
        return moi;
    }
}
