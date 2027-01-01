package com.example.nhatrodoan.models;

/** Một dòng của bảng TaiKhoan. Tên thuộc tính trùng tên cột. */
public class TaiKhoan {

    public static final String VAI_TRO_ADMIN = "ADMIN";
    public static final String VAI_TRO_CHU_TRO = "CHU_TRO";
    public static final String VAI_TRO_NGUOI_THUE = "NGUOI_THUE";

    public static final String TRANG_THAI_HOAT_DONG = "HOAT_DONG";
    public static final String TRANG_THAI_KHOA = "KHOA";

    private long id;
    private String tenDangNhap;
    private String matKhauBam;
    private String salt;
    private boolean phaiDoiMatKhau;
    private String vaiTro;
    private String trangThai;
    /** Long (viết hoa) để có thể là null: chỉ tài khoản Người thuê mới gắn người thuê. */
    private Long idNguoiThue;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTenDangNhap() {
        return tenDangNhap;
    }

    public void setTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }

    public String getMatKhauBam() {
        return matKhauBam;
    }

    public void setMatKhauBam(String matKhauBam) {
        this.matKhauBam = matKhauBam;
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }

    public boolean isPhaiDoiMatKhau() {
        return phaiDoiMatKhau;
    }

    public void setPhaiDoiMatKhau(boolean phaiDoiMatKhau) {
        this.phaiDoiMatKhau = phaiDoiMatKhau;
    }

    public String getVaiTro() {
        return vaiTro;
    }

    public void setVaiTro(String vaiTro) {
        this.vaiTro = vaiTro;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public Long getIdNguoiThue() {
        return idNguoiThue;
    }

    public void setIdNguoiThue(Long idNguoiThue) {
        this.idNguoiThue = idNguoiThue;
    }
}
