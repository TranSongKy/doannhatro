package com.example.nhatrodoan.activities;

import android.os.Bundle;

import androidx.annotation.Nullable;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.TaiKhoan;

/** MH13 Trang chính người thuê. Nội dung thêm ở MD12. */
public class NguoiThueMainActivity extends BaseMainActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        openMainScreen(R.layout.activity_nguoi_thue_main, TaiKhoan.VAI_TRO_NGUOI_THUE, savedInstanceState);
    }
}
