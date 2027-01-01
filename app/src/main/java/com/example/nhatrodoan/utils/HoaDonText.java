package com.example.nhatrodoan.utils;

import android.content.Context;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.ChiTietHoaDon;
import com.example.nhatrodoan.models.HoaDon;
import com.example.nhatrodoan.models.HopDong;

import java.util.Locale;

/** Chữ trên hóa đơn. Thẻ trên màn hình và bản chia sẻ dạng chữ cùng lấy ở đây nên luôn khớp nhau. */
public final class HoaDonText {

    private HoaDonText() {
    }

    /** "Tháng 12/2026", riêng hóa đơn nhận phòng là "Nhận phòng tháng 12/2026". */
    public static String getTieuDe(Context context, HoaDon hd) {
        if (HoaDon.LOAI_NHAN_PHONG.equals(hd.getLoaiHoaDon())) {
            String thang = DateUtils.getMonth(hd.getHopDong().getNgayBatDau());
            return context.getString(R.string.nhan_phong_thang, FormatUtils.formatMonth(thang));
        }
        return context.getString(R.string.thang, FormatUtils.formatMonth(hd.getKy()));
    }

    /** Ghép mã phòng và tháng vào giữa câu, ví dụ "Xóa hóa đơn phòng A01, tháng 12/2026?". */
    public static String getCau(Context context, int idCau, HoaDon hd) {
        return context.getString(idCau, hd.getHopDong().getMaPhong(),
                getTieuDe(context, hd).toLowerCase(Locale.ROOT));
    }

    /** "Đã đóng 1.000.000đ, còn 1.692.372đ" của hóa đơn thu một phần (FR58.4). Hóa đơn khác thì chuỗi rỗng. */
    public static String getDaDongMotPhan(Context context, HoaDon hd) {
        long conLai = HoaDonCalculator.calcConLai(hd);
        if (hd.getDaThu() == 0 || conLai == 0) {
            return "";
        }
        return context.getString(R.string.da_dong_con,
                FormatUtils.formatMoney(hd.getDaThu()), FormatUtils.formatMoney(conLai));
    }

    public static int getTenKhoan(String loaiKhoan) {
        switch (loaiKhoan) {
            case ChiTietHoaDon.LOAI_TIEN_PHONG:
                return R.string.khoan_tien_phong;
            case ChiTietHoaDon.LOAI_DIEN:
                return R.string.khoan_dien;
            case ChiTietHoaDon.LOAI_NUOC:
                return R.string.khoan_nuoc;
            case ChiTietHoaDon.LOAI_INTERNET:
                return R.string.khoan_internet;
            case ChiTietHoaDon.LOAI_RAC:
                return R.string.khoan_rac;
            default:
                return R.string.khoan_gui_xe;
        }
    }

    /** Dòng nhỏ dưới tên khoản. Chuỗi rỗng khi số tiền đã tự rõ: trọn tháng của chính kỳ đó, internet, rác. */
    public static String getCachTinh(Context context, HoaDon hd, ChiTietHoaDon ct) {
        switch (ct.getLoaiKhoan()) {
            case ChiTietHoaDon.LOAI_TIEN_PHONG:
                return getCachTinhTienPhong(context, hd, ct.getThanhTien());
            case ChiTietHoaDon.LOAI_DIEN:
                return getCachTinhTheoChiSo(context, R.string.cach_tinh_dien, ct);
            case ChiTietHoaDon.LOAI_NUOC:
                return getCachTinhTheoChiSo(context, R.string.cach_tinh_nuoc, ct);
            case ChiTietHoaDon.LOAI_GUI_XE:
                return context.getString(
                        R.string.cach_tinh_gui_xe, ct.getSoLuong(), FormatUtils.formatMoney(ct.getDonGia()));
            default:
                return "";
        }
    }

    private static String getCachTinhTheoChiSo(Context context, int idCau, ChiTietHoaDon ct) {
        return context.getString(idCau, ct.getChiSoCu(), ct.getChiSoMoi(),
                HoaDonCalculator.getTieuThu(ct.getChiSoCu(), ct.getChiSoMoi()),
                FormatUtils.formatMoney(ct.getDonGia()));
    }

    private static String getCachTinhTienPhong(Context context, HoaDon hd, long thanhTien) {
        HopDong h = hd.getHopDong();
        String thang = HoaDonCalculator.getThangTienPhong(h, hd);
        if (HoaDonCalculator.isTinhTheoNgay(h, thang)) {
            int soNgay = HoaDonCalculator.getSoNgayO(h, thang);
            int soNgayTrongThang = DateUtils.getSoNgayTrongThang(thang);
            long appTinh = HoaDonCalculator.calcTienPhongTheoNgay(
                    hd.getGiaThueDaDung(), soNgay, soNgayTrongThang);
            // Chủ trọ đã sửa số tiền (FR47.1) thì không ghi phép nhân, vì nhân ra số khác.
            return thanhTien == appTinh
                    ? context.getString(R.string.cach_tinh_theo_ngay, FormatUtils.formatMonth(thang),
                            FormatUtils.formatMoney(hd.getGiaThueDaDung()), soNgay, soNgayTrongThang)
                    : context.getString(R.string.cach_tinh_thoa_thuan,
                            FormatUtils.formatMonth(thang), soNgay, soNgayTrongThang);
        }
        return HopDong.CACH_THU_TRA_TRUOC.equals(h.getCachThu())
                ? context.getString(R.string.cach_tinh_tra_truoc, FormatUtils.formatMonth(thang)) : "";
    }

    /**
     * Câu dưới ô sửa tiền phòng của tháng ở không trọn (FR47.1).
     *
     * @param daGo số đang gõ trong ô, -1 là để trống
     */
    public static String getGoiYTienPhong(Context context, HopDong h, String thang, long daGo) {
        if (daGo >= 0) {
            return FormatUtils.formatMoney(daGo);
        }
        return context.getString(R.string.tien_phong_goi_y, HoaDonCalculator.getSoNgayO(h, thang),
                DateUtils.getSoNgayTrongThang(thang),
                FormatUtils.formatMoney(HoaDonCalculator.calcTienPhong(h, thang)));
    }

    /**
     * Bản chia sẻ dạng chữ (FR57).
     *
     * @param tenNhaTro null thì bỏ dòng tên nhà trọ (FR57.1)
     */
    public static String buildShareText(Context context, HoaDon hd, String tenNhaTro) {
        StringBuilder sb = new StringBuilder();
        if (tenNhaTro != null) {
            sb.append(tenNhaTro).append('\n');
        }
        sb.append(getCau(context, R.string.chia_se_dong_dau, hd)).append('\n');
        addCap(sb, context, R.string.nguoi_dai_dien, hd.getHopDong().getTenNguoiDaiDien());
        addCap(sb, context, R.string.ngay_lap, FormatUtils.formatDate(hd.getNgayLap()));
        addCap(sb, context, R.string.han_dong,
                FormatUtils.formatDate(HoaDonCalculator.getHanDong(hd.getHopDong(), hd)));
        sb.append('\n');
        for (ChiTietHoaDon ct : hd.getDsChiTiet()) {
            String cachTinh = getCachTinh(context, hd, ct);
            String soTien = FormatUtils.formatMoney(ct.getThanhTien());
            if (cachTinh.isEmpty()) {
                addCap(sb, context, getTenKhoan(ct.getLoaiKhoan()), soTien);
            } else {
                sb.append(context.getString(R.string.chia_se_cach_tinh,
                        context.getString(getTenKhoan(ct.getLoaiKhoan())), cachTinh, soTien)).append('\n');
            }
        }
        sb.append('\n').append(context.getString(R.string.chia_se_cap, context.getString(R.string.tong_cong),
                FormatUtils.formatMoney(HoaDonCalculator.calcTongTien(hd))));
        return sb.toString();
    }

    private static void addCap(StringBuilder sb, Context context, int idTen, String giaTri) {
        sb.append(context.getString(R.string.chia_se_cap, context.getString(idTen), giaTri)).append('\n');
    }
}
