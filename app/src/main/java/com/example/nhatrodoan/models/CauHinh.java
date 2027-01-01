package com.example.nhatrodoan.models;

/** Cấu hình chung do Admin lưu (bảng CauHinh). MD06 mới cần ngày chốt, các cột còn lại thuộc MD13. */
public class CauHinh {

    /** Từ 1 đến 28. */
    private int ngayChotMacDinh;

    public int getNgayChotMacDinh() {
        return ngayChotMacDinh;
    }

    public void setNgayChotMacDinh(int ngayChotMacDinh) {
        this.ngayChotMacDinh = ngayChotMacDinh;
    }
}
