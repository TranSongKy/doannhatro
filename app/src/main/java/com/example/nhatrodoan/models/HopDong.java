package com.example.nhatrodoan.models;

/** Một dòng của bảng HopDong. */
public class HopDong {

    public static final String CACH_THU_TRA_TRUOC = "TRA_TRUOC";
    public static final String CACH_THU_TRA_SAU = "TRA_SAU";

    public static final String LY_DO_KHACH_TRA_PHONG = "KHACH_TRA_PHONG";
    public static final String LY_DO_DOI_CACH_THU = "DOI_CACH_THU";

    /** Trạng thái tính ra lúc đọc, không lưu trong CSDL. */
    public static final String TRANG_THAI_HET_HAN = "HET_HAN";
    public static final String TRANG_THAI_SAP_HET_HAN = "SAP_HET_HAN";
    public static final String TRANG_THAI_CON_HAN = "CON_HAN";
    public static final String TRANG_THAI_DA_KET_THUC = "DA_KET_THUC";

    /** Còn từ 0 tới chừng này ngày là "sắp hết hạn" (FR19). */
    public static final int SO_NGAY_CANH_BAO = 30;

    private long id;
    private long idPhong;
    private long idNguoiDaiDien;
    /** Ngày trong CSDL luôn là yyyy-MM-dd. */
    private String ngayBatDau;
    private String ngayKetThuc;
    /** CACH_THU_TRA_TRUOC hoặc CACH_THU_TRA_SAU. Lưu rồi thì không sửa được (FR21.3). */
    private String cachThu;
    private long tienCoc;
    private int soXe;
    private int chiSoDienBanDau;
    private int chiSoNuocBanDau;
    /** Giá dùng cho các tháng trước thangApDung, null là chưa đổi giá lần nào. */
    private Long giaTruoc;
    /** Giá thuê đang ghi. Chưa đổi giá lần nào thì đây là giá lúc lập. */
    private long giaMoi;
    /** Tháng bắt đầu tính giaMoi, dạng yyyy-MM, null cùng lúc với giaTruoc. */
    private String thangApDung;
    /** null là chưa trả phòng. */
    private String ngayTraPhong;
    /** null là còn hiệu lực. */
    private String lyDoKetThuc;
    /** Ba thuộc tính này không phải cột của bảng HopDong. HopDongDao lấy mã phòng, tên từ bảng khác. */
    private String maPhong;
    private String tenNguoiDaiDien;
    /** Số ngày từ hôm nay tới ngày kết thúc, đã qua thì âm. HopDongManager tính mỗi lần đọc. */
    private int soNgayConLai;

    /** Đã trả phòng hoặc đã thay bằng hợp đồng khác. Qua ngày kết thúc mà chưa trả phòng thì vẫn chưa (FR19.1). */
    public boolean isDaKetThuc() {
        return lyDoKetThuc != null;
    }

    public String getTrangThai() {
        if (isDaKetThuc()) {
            return TRANG_THAI_DA_KET_THUC;
        }
        if (soNgayConLai < 0) {
            return TRANG_THAI_HET_HAN;
        }
        return soNgayConLai <= SO_NGAY_CANH_BAO ? TRANG_THAI_SAP_HET_HAN : TRANG_THAI_CON_HAN;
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

    public long getIdNguoiDaiDien() {
        return idNguoiDaiDien;
    }

    public void setIdNguoiDaiDien(long idNguoiDaiDien) {
        this.idNguoiDaiDien = idNguoiDaiDien;
    }

    public String getNgayBatDau() {
        return ngayBatDau;
    }

    public void setNgayBatDau(String ngayBatDau) {
        this.ngayBatDau = ngayBatDau;
    }

    public String getNgayKetThuc() {
        return ngayKetThuc;
    }

    public void setNgayKetThuc(String ngayKetThuc) {
        this.ngayKetThuc = ngayKetThuc;
    }

    public String getCachThu() {
        return cachThu;
    }

    public void setCachThu(String cachThu) {
        this.cachThu = cachThu;
    }

    public long getTienCoc() {
        return tienCoc;
    }

    public void setTienCoc(long tienCoc) {
        this.tienCoc = tienCoc;
    }

    public int getSoXe() {
        return soXe;
    }

    public void setSoXe(int soXe) {
        this.soXe = soXe;
    }

    public int getChiSoDienBanDau() {
        return chiSoDienBanDau;
    }

    public void setChiSoDienBanDau(int chiSoDienBanDau) {
        this.chiSoDienBanDau = chiSoDienBanDau;
    }

    public int getChiSoNuocBanDau() {
        return chiSoNuocBanDau;
    }

    public void setChiSoNuocBanDau(int chiSoNuocBanDau) {
        this.chiSoNuocBanDau = chiSoNuocBanDau;
    }

    public Long getGiaTruoc() {
        return giaTruoc;
    }

    public void setGiaTruoc(Long giaTruoc) {
        this.giaTruoc = giaTruoc;
    }

    public long getGiaMoi() {
        return giaMoi;
    }

    public void setGiaMoi(long giaMoi) {
        this.giaMoi = giaMoi;
    }

    public String getThangApDung() {
        return thangApDung;
    }

    public void setThangApDung(String thangApDung) {
        this.thangApDung = thangApDung;
    }

    public String getNgayTraPhong() {
        return ngayTraPhong;
    }

    public void setNgayTraPhong(String ngayTraPhong) {
        this.ngayTraPhong = ngayTraPhong;
    }

    public String getLyDoKetThuc() {
        return lyDoKetThuc;
    }

    public void setLyDoKetThuc(String lyDoKetThuc) {
        this.lyDoKetThuc = lyDoKetThuc;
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

    public int getSoNgayConLai() {
        return soNgayConLai;
    }

    public void setSoNgayConLai(int soNgayConLai) {
        this.soNgayConLai = soNgayConLai;
    }
}
