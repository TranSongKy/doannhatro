package com.example.nhatrodoan.models;

/** Một dòng của bảng DichVu: đơn giá hiện hành của một dịch vụ. */
public class DichVu {

    public static final String LOAI_DIEN = "DIEN";
    public static final String LOAI_NUOC = "NUOC";
    public static final String LOAI_INTERNET = "INTERNET";
    public static final String LOAI_RAC = "RAC";
    public static final String LOAI_GUI_XE = "GUI_XE";

    private long id;
    private String loaiDichVu;
    /** null là chủ trọ chưa lưu bảng giá lần nào. Kiểu Long (có chữ L hoa) mới giữ được null, long thì không. */
    private Long donGia;

    public DichVu() {
    }

    public DichVu(String loaiDichVu, Long donGia) {
        this.loaiDichVu = loaiDichVu;
        this.donGia = donGia;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getLoaiDichVu() {
        return loaiDichVu;
    }

    public void setLoaiDichVu(String loaiDichVu) {
        this.loaiDichVu = loaiDichVu;
    }

    public Long getDonGia() {
        return donGia;
    }

    public void setDonGia(Long donGia) {
        this.donGia = donGia;
    }
}
