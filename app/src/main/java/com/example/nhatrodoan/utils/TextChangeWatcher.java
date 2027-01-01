package com.example.nhatrodoan.utils;

import android.text.Editable;
import android.text.TextWatcher;

/** Chạy một việc mỗi khi chữ trong ô nhập đổi. TextWatcher bắt viết đủ 3 hàm, ở đây chỉ cần 1. */
public class TextChangeWatcher implements TextWatcher {

    private final Runnable khiDoi;

    public TextChangeWatcher(Runnable khiDoi) {
        this.khiDoi = khiDoi;
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
    }

    @Override
    public void afterTextChanged(Editable s) {
        khiDoi.run();
    }
}
