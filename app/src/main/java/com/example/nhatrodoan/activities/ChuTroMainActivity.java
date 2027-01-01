package com.example.nhatrodoan.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.TaiKhoan;

/** MH02 Trang chính chủ trọ. Nội dung báo cáo thêm ở MD10. */
public class ChuTroMainActivity extends BaseMainActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!openMainScreen(R.layout.activity_chu_tro_main, TaiKhoan.VAI_TRO_CHU_TRO, savedInstanceState)) {
            return;
        }
        findViewById(R.id.btnDayPhong).setOnClickListener(
                v -> startActivity(new Intent(this, PhongListActivity.class)));
        findViewById(R.id.btnNguoiThue).setOnClickListener(
                v -> startActivity(new Intent(this, NguoiThueListActivity.class)));
    }
}
