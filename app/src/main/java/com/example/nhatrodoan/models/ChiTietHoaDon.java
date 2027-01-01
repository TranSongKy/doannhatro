package com.example.nhatrodoan.models;

/** Một dòng của bảng ChiTietHoaDon. Cột nào không thuộc loại khoản đó thì để null (FR40.4). */
public class ChiTietHoaDon {

    public static final String LOAI_TIEN_PHONG = "TIEN_PHONG";
    /** Năm loại sau trùng tên với dịch vụ trong bảng giá. */
    public static final String LOAI_DIEN = DichVu.LOAI_DIEN;
    public static final String LOAI_NUOC = DichVu.LOAI_NUOC;
    public static final String LOAI_INTERNET = DichVu.LOAI_INTERNET;
    public static final String LOAI_RAC = DichVu.LOAI_RAC;
    public static final String LOAI_GUI_XE = DichVu.LOAI_GUI_XE;

    private long id;
    private long idHoaDon;
    private String loaiKhoan;
    /** Chỉ dòng điện, nước có hai chỉ số (FR40.5). */
    private Integer chiSoCu;
    private Integer chiSoMoi;
    /** Internet, rác là 1, gửi xe là số xe lúc lập (FR40.6, FR21.1). */
    private Integer soLuong;
    /** Đơn giá chép từ bảng giá lúc lập, nên đổi bảng giá không đổi hóa đơn (FR32.1). Tiền phòng thì null. */
    private Long donGia;
    private long thanhTien;

    public ChiTietHoaDon() {
    }

    public ChiTietHoaDon(String loaiKhoan, long thanhTien) {
        this.loaiKhoan = loaiKhoan;
        this.thanhTien = thanhTien;
    }

    /** Dòng tính theo đồng hồ. */
    public boolean isTheoChiSo() {
        return LOAI_DIEN.equals(loaiKhoan) || LOAI_NUOC.equals(loaiKhoan);
    }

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

    public String getLoaiKhoan() {
        return loaiKhoan;
    }

    public void setLoaiKhoan(String loaiKhoan) {
        this.loaiKhoan = loaiKhoan;
    }

    public Integer getChiSoCu() {
        return chiSoCu;
    }

    public void setChiSoCu(Integer chiSoCu) {
        this.chiSoCu = chiSoCu;
    }

    public Integer getChiSoMoi() {
        return chiSoMoi;
    }

    public void setChiSoMoi(Integer chiSoMoi) {
        this.chiSoMoi = chiSoMoi;
    }

    public Integer getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(Integer soLuong) {
        this.soLuong = soLuong;
    }

    public Long getDonGia() {
        return donGia;
    }

    public void setDonGia(Long donGia) {
        this.donGia = donGia;
    }

    public long getThanhTien() {
        return thanhTien;
    }

    public void setThanhTien(long thanhTien) {
        this.thanhTien = thanhTien;
    }
}
