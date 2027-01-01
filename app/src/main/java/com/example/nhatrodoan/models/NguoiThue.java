package com.example.nhatrodoan.models;

/** Một dòng của bảng NguoiThue, kèm maPhong lấy từ bảng Phong lúc đọc. */
public class NguoiThue {

    private long id;
    private long idPhong;
    private String hoTen;
    private String soDienThoai;
    private String soGiayTo;
    /** Ngày trong CSDL luôn là yyyy-MM-dd, màn hình mới đổi sang 31/12/2026. */
    private String ngayVao;
    /** null là đang ở. */
    private String ngayRoi;

    /** Không phải cột của bảng NguoiThue, NguoiThueDao lấy từ bảng Phong. */
    private String maPhong;

    /** Có ngày rời là thuộc nhóm "đã rời" (FR13.1). */
    public boolean isDaRoi() {
        return ngayRoi != null;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getIdPhong() {
        return idPhong;
    }

    public void setIdPhong(long idPhong) {
        this.idPhong = idPhong;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getSoGiayTo() {
        return soGiayTo;
    }

    public void setSoGiayTo(String soGiayTo) {
        this.soGiayTo = soGiayTo;
    }

    public String getNgayVao() {
        return ngayVao;
    }

    public void setNgayVao(String ngayVao) {
        this.ngayVao = ngayVao;
    }

    public String getNgayRoi() {
        return ngayRoi;
    }

    public void setNgayRoi(String ngayRoi) {
        this.ngayRoi = ngayRoi;
    }

    public String getMaPhong() {
        return maPhong;
    }

    public void setMaPhong(String maPhong) {
        this.maPhong = maPhong;
    }
}
