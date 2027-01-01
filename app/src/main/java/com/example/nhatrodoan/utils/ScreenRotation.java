package com.example.nhatrodoan.utils;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

/**
 * Giữ hướng màn hình trong lúc ghi CSDL. Xoay máy làm Android hủy Activity rồi dựng cái mới,
 * nên kết quả ghi trả về cho Activity cũ sẽ bị bỏ: dữ liệu đã lưu mà form vẫn mở, không báo gì.
 */
public final class ScreenRotation {

    /** Dài hơn một Snackbar LENGTH_LONG (2,75 giây), đủ để đọc câu báo trước khi màn hình dựng lại. */
    private static final long CHO_DOC_CAU_BAO_MS = 3_500;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private ScreenRotation() {
    }

    /** Gọi trước khi ghi. Giữ nguyên hướng hiện tại, dù đang dọc hay ngang. */
    public static void lock(Activity activity) {
        // Bấm Lưu lần nữa khi lần trước chưa kịp mở khóa: bỏ lệnh mở cũ, kẻo nó mở giữa lúc đang ghi.
        MAIN.removeCallbacksAndMessages(activity);
        activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED);
    }

    /**
     * Gọi khi ghi xong, kể cả khi ghi lỗi. Chờ một chút rồi mới mở khóa: máy đã xoay trong lúc ghi
     * thì vừa mở là màn hình dựng lại, câu báo vừa hiện sẽ mất theo.
     */
    public static void unlock(Activity activity) {
        // activity ở giữa là nhãn của lệnh chờ, để lock() tìm ra đúng lệnh của màn hình này mà bỏ.
        MAIN.postAtTime(
                () -> activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED),
                activity, SystemClock.uptimeMillis() + CHO_DOC_CAU_BAO_MS);
    }
}
