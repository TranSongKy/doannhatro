package com.example.nhatrodoan.models;

import java.util.ArrayList;
import java.util.List;

/** Một dòng của bảng DayTro, kèm các phòng khi đọc để hiện lên màn hình. */
public class DayTro {

    private long id;
    private String tenDay;
    /** Không phải cột. NhaTroManager.searchDayTro() điền vào, chỗ khác thì danh sách này rỗng. */
    private List<Phong> dsPhong = new ArrayList<>();

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTenDay() {
        return tenDay;
    }

    public void setTenDay(String tenDay) {
        this.tenDay = tenDay;
    }

    public List<Phong> getDsPhong() {
        return dsPhong;
    }

    public void setDsPhong(List<Phong> dsPhong) {
        this.dsPhong = dsPhong;
    }

    /** Ô chọn dãy (ArrayAdapter) lấy chữ hiện ra từ hàm này. */
    @Override
    public String toString() {
        return tenDay;
    }
}
