package com.example.nhatrodoan.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.nhatrodoan.utils.SessionManager;

/** Phần chung của mọi màn hình: kiểm phiên, về trang đăng nhập, chừa chỗ cho thanh hệ thống. */
public abstract class BaseActivity extends AppCompatActivity {

    protected final SessionManager session = SessionManager.getInstance();
    private boolean canPhien;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Android 15 trở lên luôn vẽ tràn viền, gọi hàm này để máy cũ cũng hiện giống vậy.
        EdgeToEdge.enable(this);
        applyInsets(findViewById(android.R.id.content));
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (canPhien && !session.isLoggedIn()) {
            openLogin();
        }
    }

    /**
     * Màn hình sau đăng nhập gọi hàm này đầu tiên trong onCreate, nhận false thì phải return ngay.
     * Cần vậy vì Android có thể tự dựng lại màn hình sau khi tiến trình bị đóng, lúc đó phiên đã mất.
     */
    protected boolean checkSession(String... vaiTro) {
        canPhien = true;
        try {
            session.requireRole(vaiTro);
            return true;
        } catch (SecurityException e) {
            openLogin();
            return false;
        }
    }

    /** Hai cờ này xóa mọi màn hình cũ, nên bấm quay lại không mở được phiên trước (FR02.4). */
    public void openLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    protected static String getText(EditText edt) {
        return edt.getText().toString();
    }

    /**
     * Đẩy nội dung vào trong, tránh thanh trạng thái, thanh điều hướng, tai thỏ và bàn phím.
     * Đặt lề ở khung chứa layout, không đặt thẳng vào ScrollView: ScrollView có lề lớn
     * thì tính sai vùng cuộn, bàn phím hiện lên là không cuộn tới nút được.
     */
    private static void applyInsets(View khungChua) {
        ViewCompat.setOnApplyWindowInsetsListener(khungChua, (v, insets) -> {
            Insets le = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout()
                    | WindowInsetsCompat.Type.ime());
            v.setPadding(le.left, le.top, le.right, le.bottom);
            // Đã chừa lề ở đây rồi, không báo tiếp cho View con để khỏi chừa hai lần.
            return WindowInsetsCompat.CONSUMED;
        });
    }
}
