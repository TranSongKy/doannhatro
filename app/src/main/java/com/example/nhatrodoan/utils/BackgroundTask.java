package com.example.nhatrodoan.utils;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.nhatrodoan.R;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Chạy việc đọc, ghi CSDL ở luồng nền rồi trả kết quả về luồng giao diện.
 * Nếu làm ngay ở luồng giao diện, CSDL chậm là màn hình đơ (lỗi ANR).
 */
public final class BackgroundTask {

    private static final String TAG = "BackgroundTask";

    /** Đúng một luồng nên các việc xếp hàng, việc bấm trước chạy xong mới tới việc bấm sau. */
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    /** Android chỉ cho luồng giao diện (main) sửa View, Handler này gửi việc về luồng đó. */
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private BackgroundTask() {
    }

    /** Việc có trả kết quả. Supplier giống Func, Consumer giống Action trong C#. */
    public static <T> void load(Activity activity, Supplier<T> viec,
                                Consumer<T> khiXong, Consumer<RuntimeException> khiLoi) {
        EXECUTOR.execute(() -> {
            try {
                T ketQua = viec.get();
                postIfOpen(activity, () -> khiXong.accept(ketQua));
            } catch (RuntimeException e) {
                logUnexpected(e);
                postIfOpen(activity, () -> khiLoi.accept(e));
            }
        });
    }

    /** Việc không trả kết quả. */
    public static void run(Activity activity, Runnable viec,
                           Runnable khiXong, Consumer<RuntimeException> khiLoi) {
        load(activity, () -> {
            viec.run();
            return null;
        }, boQua -> khiXong.run(), khiLoi);
    }

    /** Activity đã đóng thì bỏ kết quả, vì chạm vào View của nó sẽ làm văng ứng dụng. */
    private static void postIfOpen(Activity activity, Runnable viec) {
        MAIN.post(() -> {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                viec.run();
            }
        });
    }

    /** Lỗi nhập liệu và lỗi quyền là chuyện bình thường, chỉ ghi Logcat các lỗi ngoài dự tính. */
    private static void logUnexpected(RuntimeException e) {
        if (UiText.getLoi(e) == R.string.loi_he_thong) {
            Log.e(TAG, "Lỗi khi chạy nền", e);
        }
    }
}
