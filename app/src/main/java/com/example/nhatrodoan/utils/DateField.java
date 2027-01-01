package com.example.nhatrodoan.utils;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.widget.DatePicker;
import android.widget.EditText;

import com.example.nhatrodoan.R;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;

/**
 * Ô ngày trên form: chạm vào thì mở lịch, không gõ tay được nên không có ngày sai dạng.
 * Ô hiện 31/12/2026, còn getNgay() trả về 2026-12-31 để lưu vào CSDL.
 */
public class DateField {

    private final EditText edt;
    private final boolean boTrongDuoc;
    /** yyyy-MM-dd, null là chưa chọn. */
    private String ngay;
    private DatePickerDialog lich;
    private Runnable khiDoi;

    /** @param boTrongDuoc true thì trong lịch có thêm nút "Bỏ ngày" */
    public DateField(TextInputLayout o, boolean boTrongDuoc) {
        this.edt = o.getEditText();
        this.boTrongDuoc = boTrongDuoc;
        edt.setOnClickListener(v -> openCalendar());
        o.setEndIconOnClickListener(v -> openCalendar());
    }

    public String getNgay() {
        return ngay;
    }

    public void setNgay(String ngay) {
        this.ngay = ngay;
        edt.setText(FormatUtils.formatDate(ngay));
        if (khiDoi != null) {
            khiDoi.run();
        }
    }

    /** @param khiDoi việc cần làm mỗi khi ô có ngày khác, ví dụ tính lại tiền theo ngày */
    public void setOnChange(Runnable khiDoi) {
        this.khiDoi = khiDoi;
    }

    private void openCalendar() {
        if (lich != null && lich.isShowing()) {
            return;
        }
        // Chưa chọn thì mở ở hôm nay.
        Calendar mo = Calendar.getInstance();
        if (ngay != null) {
            // Calendar đếm tháng từ 0: tháng 1 là số 0.
            mo.set(Integer.parseInt(ngay.substring(0, 4)),
                    Integer.parseInt(ngay.substring(5, 7)) - 1,
                    Integer.parseInt(ngay.substring(8)));
        }
        showCalendar(mo.get(Calendar.YEAR), mo.get(Calendar.MONTH), mo.get(Calendar.DAY_OF_MONTH));
    }

    /** @param thang đếm từ 0 như Calendar và DatePickerDialog */
    private void showCalendar(int nam, int thang, int ngayTrongThang) {
        lich = new DatePickerDialog(edt.getContext(),
                (v, namChon, thangChon, ngayChon) ->
                        setNgay(FormatUtils.toNgay(namChon, thangChon + 1, ngayChon)),
                nam, thang, ngayTrongThang);
        if (boTrongDuoc && ngay != null) {
            lich.setButton(DialogInterface.BUTTON_NEUTRAL, edt.getContext().getString(R.string.bo_ngay),
                    (hop, nut) -> setNgay(null));
        }
        lich.show();
    }

    /**
     * Gọi khi xoay máy. Lịch đang mở vẫn giữ kiểu xếp của chiều cũ nên xoay ngang là mất các tuần cuối,
     * vì vậy mở lại lịch mới ở đúng ngày đang chọn dở.
     */
    public void reopenCalendar() {
        if (lich == null || !lich.isShowing()) {
            return;
        }
        DatePicker dangChon = lich.getDatePicker();
        lich.dismiss();
        showCalendar(dangChon.getYear(), dangChon.getMonth(), dangChon.getDayOfMonth());
    }

    /** Gọi khi màn hình đóng, để lịch không sót lại. */
    public void closeCalendar() {
        if (lich != null) {
            lich.dismiss();
        }
    }
}
