package com.example.nhatrodoan.database;

import com.example.nhatrodoan.models.TaiKhoan;

import java.util.ArrayList;
import java.util.List;

/** DAO giả giữ dữ liệu trong bộ nhớ, trả bản sao giống như đọc từ CSDL thật. */
public class FakeTaiKhoanDao extends TaiKhoanDao {

    List<TaiKhoan> rows = new ArrayList<>();
    private long idKeTiep = 1;

    public FakeTaiKhoanDao() {
        super(null);
    }

    @Override
    public List<TaiKhoan> getAll() {
        return copyAll(rows);
    }

    @Override
    public TaiKhoan getByTenDangNhap(String ten) {
        for (TaiKhoan tk : rows) {
            if (tk.getTenDangNhap().equals(ten)) {
                return copy(tk);
            }
        }
        return null;
    }

    @Override
    public TaiKhoan getById(long id) {
        TaiKhoan tk = find(id);
        return tk == null ? null : copy(tk);
    }

    @Override
    public int countAdminHoatDong() {
        int dem = 0;
        for (TaiKhoan tk : rows) {
            if (TaiKhoan.VAI_TRO_ADMIN.equals(tk.getVaiTro())
                    && TaiKhoan.TRANG_THAI_HOAT_DONG.equals(tk.getTrangThai())) {
                dem++;
            }
        }
        return dem;
    }

    @Override
    public long insert(TaiKhoan tk) {
        TaiKhoan row = copy(tk);
        row.setId(idKeTiep++);
        rows.add(row);
        return row.getId();
    }

    @Override
    public void updateMatKhau(long id, String bam, String salt, boolean phaiDoi) {
        TaiKhoan tk = find(id);
        tk.setMatKhauBam(bam);
        tk.setSalt(salt);
        tk.setPhaiDoiMatKhau(phaiDoi);
    }

    @Override
    public void updateVaiTro(long id, String vaiTro, Long idNguoiThue) {
        TaiKhoan tk = find(id);
        tk.setVaiTro(vaiTro);
        tk.setIdNguoiThue(idNguoiThue);
    }

    @Override
    public void updateTrangThai(long id, String trangThai) {
        find(id).setTrangThai(trangThai);
    }

    private TaiKhoan find(long id) {
        for (TaiKhoan tk : rows) {
            if (tk.getId() == id) {
                return tk;
            }
        }
        return null;
    }

    static List<TaiKhoan> copyAll(List<TaiKhoan> nguon) {
        List<TaiKhoan> ds = new ArrayList<>();
        for (TaiKhoan tk : nguon) {
            ds.add(copy(tk));
        }
        return ds;
    }

    private static TaiKhoan copy(TaiKhoan tk) {
        TaiKhoan moi = new TaiKhoan();
        moi.setId(tk.getId());
        moi.setTenDangNhap(tk.getTenDangNhap());
        moi.setMatKhauBam(tk.getMatKhauBam());
        moi.setSalt(tk.getSalt());
        moi.setPhaiDoiMatKhau(tk.isPhaiDoiMatKhau());
        moi.setVaiTro(tk.getVaiTro());
        moi.setTrangThai(tk.getTrangThai());
        moi.setIdNguoiThue(tk.getIdNguoiThue());
        return moi;
    }
}
