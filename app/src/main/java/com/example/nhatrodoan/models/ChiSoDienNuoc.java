package com.example.nhatrodoan.models;

/**
 * Chỉ số điện nước của một hợp đồng trong một kỳ. Năm thuộc tính đầu là một dòng của bảng ChiSoDienNuoc,
 * phần còn lại do HoaDonManager ghép thêm để hiện lên màn hình.
 */
public class ChiSoDienNuoc {

    /** 0 là kỳ này chưa chốt, chưa có dòng trong CSDL. */
    private long id;
    private long idHopDong;
    /** Tháng dạng yyyy-MM. */
    private String ky;
    private int chiSoDienMoi;
    private int chiSoNuocMoi;

    /** Chỉ số cũ không lưu: lấy từ kỳ liền trước, kỳ đầu lấy từ hợp đồng (FR35.2). */
    private int chiSoDienCu;
    private int chiSoNuocCu;
    private boolean kyDau;
    /** Tháng phải chốt trước thì mới có chỉ số cũ cho kỳ này, null là chốt được ngay. */
    private String kyConThieu;
    private String maPhong;
    private String tenNguoiDaiDien;

    public boolean isDaChot() {
        return id != 0;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getIdHopDong() {
        return idHopDong;
    }

    public void setIdHopDong(long idHopDong) {
        this.idHopDong = idHopDong;
    }

    public String getKy() {
        return ky;
    }

    public void setKy(String ky) {
        this.ky = ky;
    }

    public int getChiSoDienMoi() {
        return chiSoDienMoi;
    }

    public void setChiSoDienMoi(int chiSoDienMoi) {
        this.chiSoDienMoi = chiSoDienMoi;
    }

    public int getChiSoNuocMoi() {
        return chiSoNuocMoi;
    }

    public void setChiSoNuocMoi(int chiSoNuocMoi) {
        this.chiSoNuocMoi = chiSoNuocMoi;
    }

    public int getChiSoDienCu() {
        return chiSoDienCu;
    }

    public void setChiSoDienCu(int chiSoDienCu) {
        this.chiSoDienCu = chiSoDienCu;
    }

    public int getChiSoNuocCu() {
        return chiSoNuocCu;
    }

    public void setChiSoNuocCu(int chiSoNuocCu) {
        this.chiSoNuocCu = chiSoNuocCu;
    }

    public boolean isKyDau() {
        return kyDau;
    }

    public void setKyDau(boolean kyDau) {
        this.kyDau = kyDau;
    }

    public String getKyConThieu() {
        return kyConThieu;
    }

    public void setKyConThieu(String kyConThieu) {
        this.kyConThieu = kyConThieu;
    }

    public String getMaPhong() {
        return maPhong;
    }

    public void setMaPhong(String maPhong) {
        this.maPhong = maPhong;
    }

    public String getTenNguoiDaiDien() {
        return tenNguoiDaiDien;
    }

    public void setTenNguoiDaiDien(String tenNguoiDaiDien) {
        this.tenNguoiDaiDien = tenNguoiDaiDien;
    }
}
