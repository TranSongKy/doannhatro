package com.example.nhatrodoan.utils;

import android.graphics.Rect;
import android.view.View;
import android.widget.TextView;

import com.google.android.material.textfield.TextInputLayout;

import java.util.HashMap;
import java.util.Map;

/** Đặt lỗi đúng chỗ trên form: lỗi của ô nào thì hiện ngay dưới ô đó, lỗi chung hiện ở tvLoi. */
public class FormErrors {

    private final TextView tvLoi;
    private final Map<String, TextInputLayout> cacO = new HashMap<>();

    public FormErrors(TextView tvLoi) {
        this.tvLoi = tvLoi;
    }

    /** @param truong tên ô, trùng với tên mà Manager đưa vào InputException */
    public void addField(String truong, TextInputLayout o) {
        cacO.put(truong, o);
    }

    public void show(RuntimeException e) {
        String thongBao = tvLoi.getContext().getString(UiText.getLoi(e));
        String truong = e instanceof InputException ? ((InputException) e).getTruong() : null;
        TextInputLayout o = cacO.get(truong);
        if (o == null) {
            showMessage(thongBao);
        } else {
            o.setError(thongBao);
            o.requestFocus();
            scrollTo(o);
        }
    }

    public void showMessage(String thongBao) {
        tvLoi.setText(thongBao);
        tvLoi.setVisibility(View.VISIBLE);
        scrollTo(tvLoi);
    }

    /**
     * Cuộn cho thấy trọn câu lỗi. Dùng post để chờ xếp chỗ xong: lúc vừa đặt lỗi, ô chưa cao thêm
     * nên cuộn ngay thì câu lỗi vẫn khuất.
     */
    private static void scrollTo(View v) {
        v.post(() -> v.requestRectangleOnScreen(new Rect(0, 0, v.getWidth(), v.getHeight())));
    }

    public void clear() {
        tvLoi.setVisibility(View.GONE);
        for (TextInputLayout o : cacO.values()) {
            o.setError(null);
        }
    }
}
