package com.example.nhatrodoan.utils;

/**
 * Người dùng nhập sai. Ngoài loại lỗi, nó mang theo ô bị sai và câu báo lỗi,
 * nhờ vậy Activity biết đặt dòng lỗi dưới ô nào.
 */
public class InputException extends IllegalArgumentException {

    private final String truong;
    private final int idThongBao;

    /**
     * @param truong     tên ô bị sai, null khi lỗi không thuộc riêng ô nào
     * @param idThongBao mã chuỗi trong strings.xml, ví dụ R.string.loi_thieu_ten_dang_nhap
     */
    public InputException(String truong, int idThongBao) {
        // Chỉ ghi tên ô, không ghi giá trị đã nhập vì đó có thể là mật khẩu.
        super("Dữ liệu nhập không hợp lệ: " + truong);
        this.truong = truong;
        this.idThongBao = idThongBao;
    }

    public String getTruong() {
        return truong;
    }

    public int getIdThongBao() {
        return idThongBao;
    }
}
