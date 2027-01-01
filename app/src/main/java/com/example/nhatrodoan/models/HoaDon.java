package com.example.nhatrodoan.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Một dòng của bảng HoaDon kèm các khoản tiền của nó. Dùng cho cả hóa đơn đã lưu, bản xem trước
 * và phòng chưa lập trong danh sách: hai loại sau có id bằng 0.
 */
public class HoaDon {

    public static final String LOAI_NHAN_PHONG = "NHAN_PHONG";
    public static final String LOAI_THEO_KY = "THEO_KY";
    public static final String LOAI_CUOI = "CUOI";

    /** Trạng thái thu tiền, tính ra lúc đọc chứ không lưu. */
    public static final String TRANG_THAI_NO = "NO";
    public static final String TRANG_THAI_QUA_HAN = "QUA_HAN";
    public static final String TRANG_THAI_DA_THU = "DA_THU";

    /** Việc phải làm trước thì mới lập được hóa đơn. */
    public static final String CAN_LAP_KY_TRUOC = "LAP_KY_TRUOC";
    public static final String CAN_CHOT_CHI_SO = "CHOT_CHI_SO";
    public static final String CAN_LUU_BANG_GIA = "LUU_BANG_GIA";

    private long id;
    private long idHopDong;
    private String loaiHoaDon;
    /** Tháng dạng yyyy-MM. Hóa đơn nhận phòng không thuộc kỳ nào nên là null. */
    private String ky;
    /** Ngày lưu hóa đơn, không dùng để tính hạn đóng (FR40.8). */
    private String ngayLap;
    /** Giá thuê cả tháng đã dùng để tính tiền phòng, để biết lập lại có ra đúng giá đó không (FR94.3). */
    private Long giaThueDaDung;
    /** Hai cột này chỉ có khi khách trả trước trả phòng giữa tháng. Phần ghi vào thuộc MD09. */
    private Long tienPhongNgayConLai;
    private long khoanGiam;

    private List<ChiTietHoaDon> dsChiTiet = new ArrayList<>();
    /** Tổng các lần thanh toán. HoaDonDao cộng sẵn lúc đọc. */
    private long daThu;
    /** HoaDonManager gắn vào để màn hình có mã phòng, người đại diện và tính được hạn đóng. */
    private HopDong hopDong;
    /** Chỉ dùng cho phòng chưa lập: một trong ba hằng CAN_..., null là lập được ngay. */
    private String canLamTruoc;
    /** Tháng của việc phải làm trước. */
    private String kyCanLamTruoc;

    public boolean isDaLap() {
        return id != 0;
    }

    /** Trả về null khi hóa đơn không có khoản đó. */
    public ChiTietHoaDon getChiTiet(String loaiKhoan) {
        for (ChiTietHoaDon ct : dsChiTiet) {
            if (ct.getLoaiKhoan().equals(loaiKhoan)) {
                return ct;
            }
        }
        return null;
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

    public String getLoaiHoaDon() {
        return loaiHoaDon;
    }

    public void setLoaiHoaDon(String loaiHoaDon) {
        this.loaiHoaDon = loaiHoaDon;
    }

    public String getKy() {
        return ky;
    }

    public void setKy(String ky) {
        this.ky = ky;
    }

    public String getNgayLap() {
        return ngayLap;
    }

    public void setNgayLap(String ngayLap) {
        this.ngayLap = ngayLap;
    }

    public Long getGiaThueDaDung() {
        return giaThueDaDung;
    }

    public void setGiaThueDaDung(Long giaThueDaDung) {
        this.giaThueDaDung = giaThueDaDung;
    }

    public Long getTienPhongNgayConLai() {
        return tienPhongNgayConLai;
    }

    public void setTienPhongNgayConLai(Long tienPhongNgayConLai) {
        this.tienPhongNgayConLai = tienPhongNgayConLai;
    }

    public long getKhoanGiam() {
        return khoanGiam;
    }

    public void setKhoanGiam(long khoanGiam) {
        this.khoanGiam = khoanGiam;
    }

    public List<ChiTietHoaDon> getDsChiTiet() {
        return dsChiTiet;
    }

    public void setDsChiTiet(List<ChiTietHoaDon> dsChiTiet) {
        this.dsChiTiet = dsChiTiet;
    }

    public long getDaThu() {
        return daThu;
    }

    public void setDaThu(long daThu) {
        this.daThu = daThu;
    }

    public HopDong getHopDong() {
        return hopDong;
    }

    public void setHopDong(HopDong hopDong) {
        this.hopDong = hopDong;
    }

    public String getCanLamTruoc() {
        return canLamTruoc;
    }

    public void setCanLamTruoc(String canLamTruoc) {
        this.canLamTruoc = canLamTruoc;
    }

    public String getKyCanLamTruoc() {
        return kyCanLamTruoc;
    }

    public void setKyCanLamTruoc(String kyCanLamTruoc) {
        this.kyCanLamTruoc = kyCanLamTruoc;
    }
}
