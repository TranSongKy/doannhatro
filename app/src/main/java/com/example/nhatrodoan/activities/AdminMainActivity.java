package com.example.nhatrodoan.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.models.TaiKhoan;

/** MH14 Trang chính Admin. Phần xem nhật ký thêm ở MD13. */
public class AdminMainActivity extends BaseMainActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!openMainScreen(R.layout.activity_admin_main, TaiKhoan.VAI_TRO_ADMIN, savedInstanceState)) {
            return;
        }
        findViewById(R.id.btnTaiKhoan).setOnClickListener(
                v -> startActivity(new Intent(this, TaiKhoanActivity.class)));
    }
}
