package com.example.nhatrodoan.utils;

/** Dữ liệu nhập đúng nhưng tình trạng hiện tại không cho làm, ví dụ khóa Admin cuối cùng. */
public class StateException extends IllegalStateException {

    private final int idThongBao;

    /** @param idThongBao mã chuỗi trong strings.xml */
    public StateException(int idThongBao) {
        super("Trạng thái hiện tại không cho phép thao tác");
        this.idThongBao = idThongBao;
    }

    public int getIdThongBao() {
        return idThongBao;
    }
}
