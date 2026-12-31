package com.example.nhatrodoan.activities;

import android.os.Bundle;

import androidx.annotation.Nullable;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.TaiKhoan;

/** MH02 Trang chính chủ trọ. Nội dung báo cáo thêm ở MD10. */
public class ChuTroMainActivity extends BaseMainActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        openMainScreen(R.layout.activity_chu_tro_main, TaiKhoan.VAI_TRO_CHU_TRO, savedInstanceState);
    }
}
