package com.example.nhatrodoan.utils;

import com.example.nhatrodoan.models.ChiSoDienNuoc;
import com.example.nhatrodoan.models.ChiTietHoaDon;
import com.example.nhatrodoan.models.DichVu;
import com.example.nhatrodoan.models.HoaDon;
import com.example.nhatrodoan.models.HopDong;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Mọi phép tính tiền của app (QT3 đến QT6, FR40 đến FR49). Chỉ nhận số và đối tượng rồi trả kết quả,
 * không đọc CSDL, không hỏi hôm nay là ngày nào, nên thử được bằng JUnit với ngày cố định.
 */
public final class HoaDonCalculator {

    /**
     * Giá điện gợi ý khi chủ trọ chưa lưu bảng giá lần nào (FR32.2), đồng mỗi kWh, đã gồm thuế.
     * Điện sinh hoạt bậc 1 là 1.901đ (Quyết định 2892/QĐ-BCT) cộng thuế GTGT 10%, làm tròn xuống.
     */
    public static final long GIA_DIEN_GOI_Y = 2091;

    /** Ngày chốt tới hết ngày này là chốt cho tháng vừa qua, sau ngày này là chốt cho chính tháng đó. */
    private static final int NGAY_CHOT_CHO_THANG_TRUOC = 15;

    /** Tiền phòng tính theo ngày làm tròn tới nghìn đồng (QT3). */
    private static final long DON_VI_LAM_TRON = 1000;

    private HoaDonCalculator() {
    }

    // ----- Giá thuê và tiền phòng (FR22, FR45, FR47) -----

    /**
     * Giá thuê áp dụng cho một tháng (FR22). Tháng dạng yyyy-MM nên so theo bảng chữ cái
     * cũng là so theo thời gian.
     */
    public static long getGiaThue(HopDong h, String thang) {
        boolean chuaToiThangDoiGia = h.getThangApDung() != null
                && thang.compareTo(h.getThangApDung()) < 0;
        return chuaToiThangDoiGia ? h.getGiaTruoc() : h.getGiaMoi();
    }

    /**
     * QT3: giá thuê × số ngày ÷ số ngày của tháng, làm tròn đến nghìn gần nhất, từ 500đ thì lên.
     * Ở đủ tháng thì trả đúng giá thuê, không làm tròn.
     */
    public static long calcTienPhongTheoNgay(long giaThue, int soNgay, int soNgayTrongThang) {
        if (soNgay == soNgayTrongThang) {
            return giaThue;
        }
        // Chỉ dùng số nguyên: cộng nửa đơn vị rồi chia bỏ phần dư chính là làm tròn. Dùng double có thể lệch 1 đồng.
        long mauSo = soNgayTrongThang * DON_VI_LAM_TRON;
        return (giaThue * soNgay + mauSo / 2) / mauSo * DON_VI_LAM_TRON;
    }

    /**
     * Số ngày phải trả tiền phòng trong một tháng, tính cả ngày vào và ngày trả phòng (QT4).
     * Khách trả trước thì tháng trả phòng vẫn tính đủ, phần dư hoàn lại sau (FR51).
     */
    public static int getSoNgayO(HopDong h, String thang) {
        int tuNgay = thang.equals(DateUtils.getMonth(h.getNgayBatDau())) ? getNgayTrongThang(h.getNgayBatDau()) : 1;
        boolean traPhongThangNay = !isTraTruoc(h) && h.getNgayTraPhong() != null
                && thang.equals(DateUtils.getMonth(h.getNgayTraPhong()));
        int denNgay = traPhongThangNay
                ? getNgayTrongThang(h.getNgayTraPhong()) : DateUtils.getSoNgayTrongThang(thang);
        return denNgay - tuNgay + 1;
    }

    /** Tháng ở không trọn. Chỉ khi đó chủ trọ mới sửa được tiền phòng trước khi lưu (FR47.1). */
    public static boolean isTinhTheoNgay(HopDong h, String thang) {
        return getSoNgayO(h, thang) < DateUtils.getSoNgayTrongThang(thang);
    }

    /** Tiền phòng của một tháng, theo giá thuê có hiệu lực ở chính tháng đó (FR45.1). */
    public static long calcTienPhong(HopDong h, String thang) {
        return calcTienPhongTheoNgay(
                getGiaThue(h, thang), getSoNgayO(h, thang), DateUtils.getSoNgayTrongThang(thang));
    }

    /**
     * Dòng tiền phòng trên hóa đơn là của tháng nào (FR45, FR49): hóa đơn nhận phòng là tháng bắt đầu,
     * trả sau là tháng của kỳ, trả trước là tháng kế tiếp.
     */
    public static String getThangTienPhong(HopDong h, HoaDon hd) {
        if (hd.getKy() == null) {
            return DateUtils.getMonth(h.getNgayBatDau());
        }
        return isTraTruoc(h) ? DateUtils.getNextMonth(hd.getKy()) : hd.getKy();
    }

    private static boolean isTraTruoc(HopDong h) {
        return HopDong.CACH_THU_TRA_TRUOC.equals(h.getCachThu());
    }

    // ----- Điện nước (FR35, FR40.5) -----

    /**
     * Số kWh hoặc m³ đã dùng trong kỳ. HoaDonManager đã chặn chỉ số mới nhỏ hơn chỉ số cũ lúc lưu (FR35.3),
     * nên số âm ở đây là lỗi code và phải dừng ngay, không được ra hóa đơn âm tiền.
     */
    public static int getTieuThu(int chiSoCu, int chiSoMoi) {
        if (chiSoMoi < chiSoCu) {
            throw new IllegalArgumentException("Chỉ số mới nhỏ hơn chỉ số cũ");
        }
        return chiSoMoi - chiSoCu;
    }

    public static long calcTienTheoChiSo(int chiSoCu, int chiSoMoi, long donGia) {
        return getTieuThu(chiSoCu, chiSoMoi) * donGia;
    }

    /**
     * Kỳ gần nhất đã tới ngày chốt, dùng để nhắc ở trang chính (FR105.1). Ví dụ ngày chốt là ngày 1
     * thì từ 01/01/2027 nhắc chốt tháng 12/2026; ngày chốt là ngày 28 thì từ 28/01/2027 nhắc chốt tháng 1.
     */
    public static String getKyToiNgayChot(int ngayChot, String homNay) {
        String ky = DateUtils.getMonth(homNay);
        if (ngayChot <= NGAY_CHOT_CHO_THANG_TRUOC) {
            ky = DateUtils.getPreviousMonth(ky);
        }
        boolean chuaToiNgayChot = getNgayTrongThang(homNay) < ngayChot;
        return chuaToiNgayChot ? DateUtils.getPreviousMonth(ky) : ky;
    }

    // ----- Tạo hóa đơn (FR40, FR49) -----

    /** Hóa đơn nhận phòng của hợp đồng trả trước: chỉ có tiền phòng của tháng bắt đầu (FR49). */
    public static HoaDon createNhanPhong(HopDong h, String ngayLap) {
        HoaDon hd = createHoaDon(h, HoaDon.LOAI_NHAN_PHONG, null, ngayLap);
        addTienPhong(hd, h);
        return hd;
    }

    /**
     * Hóa đơn theo kỳ đủ 6 khoản (FR40). Khoản 0đ vẫn có dòng, để người thuê thấy là không dùng
     * chứ không phải chủ trọ quên.
     *
     * @param chiSo   chỉ số của đúng kỳ đang lập, đã có cả số cũ lẫn số mới
     * @param bangGia đủ 5 đơn giá, HoaDonManager đã kiểm (KT6)
     */
    public static HoaDon createTheoKy(HopDong h, ChiSoDienNuoc chiSo, List<DichVu> bangGia, String ngayLap) {
        HoaDon hd = createHoaDon(h, HoaDon.LOAI_THEO_KY, chiSo.getKy(), ngayLap);
        addTienPhong(hd, h);
        addTheoChiSo(hd, ChiTietHoaDon.LOAI_DIEN, chiSo.getChiSoDienCu(), chiSo.getChiSoDienMoi(), bangGia);
        addTheoChiSo(hd, ChiTietHoaDon.LOAI_NUOC, chiSo.getChiSoNuocCu(), chiSo.getChiSoNuocMoi(), bangGia);
        addTheoSoLuong(hd, ChiTietHoaDon.LOAI_INTERNET, 1, bangGia);
        addTheoSoLuong(hd, ChiTietHoaDon.LOAI_RAC, 1, bangGia);
        addTheoSoLuong(hd, ChiTietHoaDon.LOAI_GUI_XE, h.getSoXe(), bangGia);
        return hd;
    }

    /** Thay chỉ số trên hóa đơn đã lập rồi tính lại, vẫn theo đơn giá đã lưu trên hóa đơn (FR38.3). */
    public static void updateTheoChiSo(HoaDon hd, ChiSoDienNuoc chiSo) {
        setChiSo(hd.getChiTiet(ChiTietHoaDon.LOAI_DIEN), chiSo.getChiSoDienCu(), chiSo.getChiSoDienMoi());
        setChiSo(hd.getChiTiet(ChiTietHoaDon.LOAI_NUOC), chiSo.getChiSoNuocCu(), chiSo.getChiSoNuocMoi());
    }

    private static HoaDon createHoaDon(HopDong h, String loai, String ky, String ngayLap) {
        HoaDon hd = new HoaDon();
        hd.setIdHopDong(h.getId());
        hd.setHopDong(h);
        hd.setLoaiHoaDon(loai);
        hd.setKy(ky);
        hd.setNgayLap(ngayLap);
        return hd;
    }

    private static void addTienPhong(HoaDon hd, HopDong h) {
        String thang = getThangTienPhong(h, hd);
        hd.setGiaThueDaDung(getGiaThue(h, thang));
        hd.getDsChiTiet().add(new ChiTietHoaDon(ChiTietHoaDon.LOAI_TIEN_PHONG, calcTienPhong(h, thang)));
    }

    private static void addTheoChiSo(HoaDon hd, String loai, int chiSoCu, int chiSoMoi, List<DichVu> bangGia) {
        ChiTietHoaDon ct = new ChiTietHoaDon(loai, 0);
        ct.setDonGia(getDonGia(bangGia, loai));
        setChiSo(ct, chiSoCu, chiSoMoi);
        hd.getDsChiTiet().add(ct);
    }

    private static void setChiSo(ChiTietHoaDon ct, int chiSoCu, int chiSoMoi) {
        ct.setChiSoCu(chiSoCu);
        ct.setChiSoMoi(chiSoMoi);
        ct.setThanhTien(calcTienTheoChiSo(chiSoCu, chiSoMoi, ct.getDonGia()));
    }

    /** Ba khoản này luôn thu trọn tháng, kể cả khi vào ở giữa tháng (FR40.6). */
    private static void addTheoSoLuong(HoaDon hd, String loai, int soLuong, List<DichVu> bangGia) {
        long donGia = getDonGia(bangGia, loai);
        ChiTietHoaDon ct = new ChiTietHoaDon(loai, soLuong * donGia);
        ct.setSoLuong(soLuong);
        ct.setDonGia(donGia);
        hd.getDsChiTiet().add(ct);
    }

    private static long getDonGia(List<DichVu> bangGia, String loai) {
        for (DichVu d : bangGia) {
            if (d.getLoaiDichVu().equals(loai) && d.getDonGia() != null) {
                return d.getDonGia();
            }
        }
        throw new IllegalArgumentException("Bảng giá thiếu " + loai);
    }

    // ----- Tổng, còn lại, hạn đóng, trạng thái -----

    public static long calcTongTien(HoaDon hd) {
        long tong = 0;
        for (ChiTietHoaDon ct : hd.getDsChiTiet()) {
            tong += ct.getThanhTien();
        }
        return tong;
    }

    /** Số người thuê còn phải trả, trả dư thì là 0đ chứ không âm. */
    public static long calcConLai(HoaDon hd) {
        return Math.max(0, calcTongTien(hd) - hd.getKhoanGiam() - hd.getDaThu());
    }

    /** QT6: số phải hoàn cho người thuê, ví dụ khi sửa chỉ số làm hóa đơn đã thu đủ giảm xuống. */
    public static long calcCanHoan(HoaDon hd) {
        long tienPhongNgayConLai = hd.getTienPhongNgayConLai() == null ? 0 : hd.getTienPhongNgayConLai();
        return Math.max(0, tienPhongNgayConLai + hd.getDaThu() - calcTongTien(hd));
    }

    /** Tổng số còn lại của các hóa đơn này. Đưa vào danh sách quá hạn thì ra "Khách nợ quá hạn" (FR68.2). */
    public static long calcTongNo(List<HoaDon> ds) {
        long tong = 0;
        for (HoaDon hd : ds) {
            tong += calcConLai(hd);
        }
        return tong;
    }

    /** Phòng nợ nhiều hóa đơn, hay có cả nợ của hợp đồng cũ, vẫn chỉ đếm một lần. */
    public static int countPhong(List<HoaDon> ds) {
        Set<Long> cacPhong = new HashSet<>();
        for (HoaDon hd : ds) {
            cacPhong.add(hd.getHopDong().getIdPhong());
        }
        return cacPhong.size();
    }

    /** Ngày cuối cùng còn trong hạn (FR63.1). Không tính từ ngày lập (FR40.8). */
    public static String getHanDong(HopDong h, HoaDon hd) {
        switch (hd.getLoaiHoaDon()) {
            case HoaDon.LOAI_NHAN_PHONG:
                return h.getNgayBatDau();
            case HoaDon.LOAI_CUOI:
                return h.getNgayTraPhong();
            default:
                String thangSau = DateUtils.getNextMonth(hd.getKy());
                return String.format(Locale.US, "%s-%02d", thangSau, Constants.NGAY_HAN_DONG);
        }
    }

    public static String getTrangThaiThu(HopDong h, HoaDon hd, String homNay) {
        if (calcConLai(hd) == 0) {
            return HoaDon.TRANG_THAI_DA_THU;
        }
        // Đúng ngày hạn vẫn là "Nợ", qua ngày liền sau mới là "Quá hạn".
        return homNay.compareTo(getHanDong(h, hd)) > 0 ? HoaDon.TRANG_THAI_QUA_HAN : HoaDon.TRANG_THAI_NO;
    }

    /** Ngày sớm nhất lập được hóa đơn của một kỳ: ngày 1 của tháng liền sau (FR40.3). */
    public static String getNgayLapSomNhat(String ky) {
        return DateUtils.getNextMonth(ky) + "-01";
    }

    private static int getNgayTrongThang(String ngay) {
        return Integer.parseInt(ngay.substring(8));
    }
}
