package com.example.nhatrodoan.utils;

/** Dữ liệu nhập đúng nhưng tình trạng hiện tại không cho làm, ví dụ khóa Admin cuối cùng. */
public class StateException extends IllegalStateException {

    private final int idThongBao;
    private final Object[] thamSo;

    /**
     * @param idThongBao mã chuỗi trong strings.xml
     * @param thamSo     giá trị điền vào %1$s, %2$s của câu báo
     */
    public StateException(int idThongBao, Object... thamSo) {
        super("Trạng thái hiện tại không cho phép thao tác");
        this.idThongBao = idThongBao;
        this.thamSo = thamSo;
    }

    public int getIdThongBao() {
        return idThongBao;
    }

    public Object[] getThamSo() {
        return thamSo;
    }
}
