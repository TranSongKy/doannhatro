package com.example.nhatrodoan.models;

/** Một dòng của bảng ThanhToan: một lần người thuê trả tiền cho một hóa đơn. Trả làm nhiều lần thì có nhiều dòng. */
public class ThanhToan {

    public static final String HINH_THUC_TIEN_MAT = "TIEN_MAT";
    public static final String HINH_THUC_CHUYEN_KHOAN = "CHUYEN_KHOAN";
    // MD09: CSDL còn cho TRU_COC (trừ vào tiền cọc, FR64) và CAN_TRU (cấn trừ tiền cần hoàn, FR65).

    private long id;
    private long idHoaDon;
    private long soTien;
    /** Ngày người thuê đưa tiền, dạng yyyy-MM-dd. Có thể trước ngày ghi vào app. */
    private String ngayTra;
    private String hinhThuc;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getIdHoaDon() {
        return idHoaDon;
    }

    public void setIdHoaDon(long idHoaDon) {
        this.idHoaDon = idHoaDon;
    }

    public long getSoTien() {
        return soTien;
    }

    public void setSoTien(long soTien) {
        this.soTien = soTien;
    }

    public String getNgayTra() {
        return ngayTra;
    }

    public void setNgayTra(String ngayTra) {
        this.ngayTra = ngayTra;
    }

    public String getHinhThuc() {
        return hinhThuc;
    }

    public void setHinhThuc(String hinhThuc) {
        this.hinhThuc = hinhThuc;
    }
}
