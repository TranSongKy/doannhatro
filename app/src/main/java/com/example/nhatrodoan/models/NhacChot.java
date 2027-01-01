package com.example.nhatrodoan.models;

/** Lời nhắc chốt điện nước ở trang chính. Tính ra lúc đọc, không phải bảng trong CSDL. */
public class NhacChot {

    private final String ky;
    private final int ngayChot;
    private final int soPhongChuaChot;

    public NhacChot(String ky, int ngayChot, int soPhongChuaChot) {
        this.ky = ky;
        this.ngayChot = ngayChot;
        this.soPhongChuaChot = soPhongChuaChot;
    }

    public String getKy() {
        return ky;
    }

    public int getNgayChot() {
        return ngayChot;
    }

    public int getSoPhongChuaChot() {
        return soPhongChuaChot;
    }
}
