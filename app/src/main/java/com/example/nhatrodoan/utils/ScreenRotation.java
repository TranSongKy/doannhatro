package com.example.nhatrodoan.utils;

import android.app.Activity;
import android.content.pm.ActivityInfo;

/**
 * Giữ hướng màn hình trong lúc ghi CSDL. Xoay máy làm Android hủy Activity rồi dựng cái mới,
 * nên kết quả ghi trả về cho Activity cũ sẽ bị bỏ: dữ liệu đã lưu mà form vẫn mở, không báo gì.
 */
public final class ScreenRotation {

    private ScreenRotation() {
    }

    /** Gọi trước khi ghi. Giữ nguyên hướng hiện tại, dù đang dọc hay ngang. */
    public static void lock(Activity activity) {
        activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED);
    }

    /** Gọi khi ghi xong, kể cả khi ghi lỗi. Máy đã xoay trong lúc khóa thì giờ màn hình mới xoay theo. */
    public static void unlock(Activity activity) {
        activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
    }
}
