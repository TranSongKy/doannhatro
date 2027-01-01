package com.example.nhatrodoan.database;

import com.example.nhatrodoan.models.ChiTietHoaDon;
import com.example.nhatrodoan.models.HoaDon;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** DAO giả giữ hóa đơn trong bộ nhớ, xếp như câu ORDER BY thật: theo hợp đồng, nhận phòng trước, kỳ cũ trước. */
public class FakeHoaDonDao extends HoaDonDao {

    private final FakeNhaTroDb db;
    private final List<HoaDon> rows = new ArrayList<>();
    private long idKeTiep = 1;

    public FakeHoaDonDao(FakeNhaTroDb db) {
        super(null);
        this.db = db;
    }

    /** Sửa thẳng trong "CSDL": giả như đã thu tiền, hoặc đã có khoản giảm của module sau. */
    public HoaDon getRow(long id) {
        for (HoaDon hd : rows) {
            if (hd.getId() == id) {
                return hd;
            }
        }
        throw new AssertionError("Không có hóa đơn " + id);
    }

    @Override
    public List<HoaDon> getAll() {
        List<HoaDon> ds = new ArrayList<>();
        for (HoaDon hd : rows) {
            ds.add(copy(hd));
        }
        ds.sort(Comparator.comparing(HoaDon::getIdHopDong)
                .thenComparing(HoaDon::getKy, Comparator.nullsFirst(Comparator.naturalOrder())));
        return ds;
    }

    @Override
    public List<HoaDon> getByHopDong(long idHopDong) {
        List<HoaDon> ds = getAll();
        ds.removeIf(hd -> hd.getIdHopDong() != idHopDong);
        return ds;
    }

    @Override
    public HoaDon getById(long id) {
        for (HoaDon hd : rows) {
            if (hd.getId() == id) {
                return copy(hd);
            }
        }
        return null;
    }

    @Override
    public long insert(HoaDon hd) {
        db.requireTransaction();
        for (HoaDon row : rows) {
            boolean trungKy = hd.getKy() == null ? row.getKy() == null : hd.getKy().equals(row.getKy());
            if (row.getIdHopDong() == hd.getIdHopDong() && trungKy) {
                throw new AssertionError("CSDL không cho hai hóa đơn cùng kỳ của một hợp đồng");
            }
        }
        HoaDon row = copy(hd);
        row.setId(idKeTiep++);
        rows.add(row);
        return row.getId();
    }

    @Override
    public void update(HoaDon hd) {
        db.requireTransaction();
        getRow(hd.getId()).setDsChiTiet(copy(hd).getDsChiTiet());
    }

    @Override
    public void delete(long id) {
        db.requireTransaction();
        rows.remove(getRow(id));
    }

    private static HoaDon copy(HoaDon hd) {
        HoaDon moi = new HoaDon();
        moi.setId(hd.getId());
        moi.setIdHopDong(hd.getIdHopDong());
        moi.setLoaiHoaDon(hd.getLoaiHoaDon());
        moi.setKy(hd.getKy());
        moi.setNgayLap(hd.getNgayLap());
        moi.setGiaThueDaDung(hd.getGiaThueDaDung());
        moi.setTienPhongNgayConLai(hd.getTienPhongNgayConLai());
        moi.setKhoanGiam(hd.getKhoanGiam());
        moi.setDaThu(hd.getDaThu());
        for (ChiTietHoaDon ct : hd.getDsChiTiet()) {
            ChiTietHoaDon dong = new ChiTietHoaDon(ct.getLoaiKhoan(), ct.getThanhTien());
            dong.setChiSoCu(ct.getChiSoCu());
            dong.setChiSoMoi(ct.getChiSoMoi());
            dong.setSoLuong(ct.getSoLuong());
            dong.setDonGia(ct.getDonGia());
            moi.getDsChiTiet().add(dong);
        }
        return moi;
    }
}
