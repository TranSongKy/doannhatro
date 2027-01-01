package com.example.nhatrodoan.utils;

/**
 * Người dùng nhập sai. Ngoài loại lỗi, nó mang theo ô bị sai và câu báo lỗi,
 * nhờ vậy Activity biết đặt dòng lỗi dưới ô nào.
 */
public class InputException extends IllegalArgumentException {

    private final String truong;
    private final int idThongBao;
    private final Object[] thamSo;

    /**
     * @param truong     tên ô bị sai, null khi lỗi không thuộc riêng ô nào
     * @param idThongBao mã chuỗi trong strings.xml, ví dụ R.string.loi_thieu_ten_dang_nhap
     * @param thamSo     giá trị điền vào %1$d, %2$s của câu báo. Đừng đưa mật khẩu vào đây
     */
    public InputException(String truong, int idThongBao, Object... thamSo) {
        // Chỉ ghi tên ô, không ghi giá trị đã nhập vì đó có thể là mật khẩu.
        super("Dữ liệu nhập không hợp lệ: " + truong);
        this.truong = truong;
        this.idThongBao = idThongBao;
        this.thamSo = thamSo;
    }

    public String getTruong() {
        return truong;
    }

    public int getIdThongBao() {
        return idThongBao;
    }

    public Object[] getThamSo() {
        return thamSo;
    }
}
