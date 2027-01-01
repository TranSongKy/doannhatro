package com.example.nhatrodoan.models;

/** Cấu hình chung do Admin lưu (bảng CauHinh). Mới đọc hai cột đang dùng, các cột còn lại thuộc MD13. */
public class CauHinh {

    /** Hiện trên hóa đơn chia sẻ (FR57.1). */
    private String tenNhaTro;
    /** Từ 1 đến 28. */
    private int ngayChotMacDinh;

    public String getTenNhaTro() {
        return tenNhaTro;
    }

    public void setTenNhaTro(String tenNhaTro) {
        this.tenNhaTro = tenNhaTro;
    }

    public int getNgayChotMacDinh() {
        return ngayChotMacDinh;
    }

    public void setNgayChotMacDinh(int ngayChotMacDinh) {
        this.ngayChotMacDinh = ngayChotMacDinh;
    }
}
