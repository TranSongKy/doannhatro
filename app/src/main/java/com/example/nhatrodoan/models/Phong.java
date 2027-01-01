package com.example.nhatrodoan.models;

/** Một dòng của bảng Phong, kèm hai giá trị tính ra lúc đọc: tenDay và trangThai. */
public class Phong {

    public static final String TRANG_THAI_TRONG = "TRONG";
    public static final String TRANG_THAI_DANG_THUE = "DANG_THUE";
    public static final String TRANG_THAI_BAO_TRI = "BAO_TRI";

    private long id;
    private long idDayTro;
    private String maPhong;
    private long giaNiemYet;
    private boolean baoTri;

    /** Không phải cột của bảng Phong, PhongDao lấy từ bảng DayTro. */
    private String tenDay;
    /** Không phải cột. PhongDao tính từ bảng HopDong và baoTri mỗi lần đọc (FR09). */
    private String trangThai;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getIdDayTro() {
        return idDayTro;
    }

    public void setIdDayTro(long idDayTro) {
        this.idDayTro = idDayTro;
    }

    public String getMaPhong() {
        return maPhong;
    }

    public void setMaPhong(String maPhong) {
        this.maPhong = maPhong;
    }

    public long getGiaNiemYet() {
        return giaNiemYet;
    }

    public void setGiaNiemYet(long giaNiemYet) {
        this.giaNiemYet = giaNiemYet;
    }

    public boolean isBaoTri() {
        return baoTri;
    }

    public void setBaoTri(boolean baoTri) {
        this.baoTri = baoTri;
    }

    public String getTenDay() {
        return tenDay;
    }

    public void setTenDay(String tenDay) {
        this.tenDay = tenDay;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}
