package com.example.nhatrodoan.activities;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.RootMatchers.isPlatformPopup;
import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.hasToString;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.UiAutomation;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.hardware.display.DisplayManager;
import android.os.SystemClock;
import android.view.Display;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.widget.AutoCompleteTextView;
import android.widget.DatePicker;

import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.ViewInteraction;
import androidx.test.espresso.action.GeneralClickAction;
import androidx.test.espresso.action.GeneralLocation;
import androidx.test.espresso.action.Press;
import androidx.test.espresso.action.Tap;
import androidx.test.espresso.matcher.ViewMatchers.Visibility;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;

import com.example.nhatrodoan.R;
import com.example.nhatrodoan.utils.BackgroundTask;

import org.hamcrest.Matcher;

import java.util.EnumSet;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/** Hàm phụ để bấm thử màn hình, các module từ MD02 dùng chung. */
final class ManHinhHelper {

    private static final long CHO_TOI_DA_MS = 20_000;

    private ManHinhHelper() {
    }

    /** CSDL chạy ở luồng nền nên phải thử lại tới khi thấy kết quả hoặc hết giờ. */
    static void waitUntil(Runnable kiemTra) {
        long hetGio = SystemClock.uptimeMillis() + CHO_TOI_DA_MS;
        while (true) {
            try {
                kiemTra.run();
                return;
            } catch (RuntimeException | AssertionError e) {
                if (SystemClock.uptimeMillis() > hetGio) {
                    throw e;
                }
                SystemClock.sleep(100);
            }
        }
    }

    static void waitActivity(Class<? extends Activity> lop) {
        waitUntil(() -> assertEquals(lop, getResumed().getClass()));
    }

    static void waitText(String chu) {
        waitUntil(() -> withoutScreenshot(onView(withText(chu))).check(matches(isDisplayed())));
    }

    /** Lỗi có thể nằm khuất cần cuộn, nên chỉ cần nó đang được hiện. */
    static void waitVisible(int idChuoi) {
        waitUntil(() -> withoutScreenshot(onView(withText(idChuoi)))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE))));
    }

    static void waitInDialog(int idChuoi) {
        waitUntil(() -> withoutScreenshot(onView(withText(idChuoi)).inRoot(isDialog()))
                .check(matches(withEffectiveVisibility(Visibility.VISIBLE))));
    }

    /**
     * Còn đang chờ thì chưa thấy là bình thường. Mặc định Espresso chụp màn hình mỗi lần như vậy, máy ảo chậm
     * mất 5 giây, đủ để Snackbar hiện xong rồi tắt mà test không thấy.
     */
    private static ViewInteraction withoutScreenshot(ViewInteraction o) {
        return o.withFailureHandler((loi, dieuKien) -> {
            throw new AssertionError(loi);
        });
    }

    static ViewInteraction inDialog(int id) {
        return onView(withId(id)).inRoot(isDialog());
    }

    /** Ô nhập nằm trong ScrollView. */
    static void type(int id, String chu) {
        onView(withId(id)).perform(scrollTo(), replaceText(chu), closeSoftKeyboard());
    }

    /** Chờ nút sáng lên rồi cuộn tới và bấm. */
    static void scrollClick(int id) {
        waitUntil(() -> onView(withId(id)).check(matches(isEnabled())).perform(scrollTo(), click()));
    }

    /** Dòng nằm trong RecyclerView thì scrollTo() của Espresso không dùng được. */
    static ViewAction scrollInList() {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return withEffectiveVisibility(Visibility.VISIBLE);
            }

            @Override
            public String getDescription() {
                return "cuộn danh sách tới dòng cần bấm";
            }

            @Override
            public void perform(UiController uiController, View view) {
                // Chừa thêm phía dưới để dòng không nằm khuất sau nút nổi.
                int choNutNoi = view.getResources().getDimensionPixelSize(R.dimen.cho_nut_noi);
                view.requestRectangleOnScreen(
                        new Rect(0, 0, view.getWidth(), view.getHeight() + choNutNoi), true);
                uiController.loopMainThreadUntilIdle();
            }
        };
    }

    /**
     * Chạm một lần vào ô thả xuống rồi chọn một dòng. Đừng bọc hàm này trong waitUntil: ô phải chạm hai lần
     * mới mở là lỗi của app, thử lại sẽ che mất.
     * Ngoại lệ: xoay máy bằng UiAutomation, hay Espresso chụp màn hình khi phép kiểm trượt, làm máy bật chế độ
     * trợ năng. Lúc đó máy ảo chậm thì danh sách của Material mở rồi tự đóng, nên chỉ khi ấy mới mở hộ.
     */
    static void chooseItem(ViewInteraction o, String chu) {
        o.perform(scrollTo());
        chooseVisibleItem(o, chu);
    }

    /** Như chooseItem() nhưng cho ô không nằm trong ScrollView, scrollTo() của Espresso không dùng được. */
    static void chooseVisibleItem(ViewInteraction o, String chu) {
        boolean[] daMo = new boolean[1];
        // onClick chạy sau khi danh sách mở và trước khi trợ năng kịp đóng, nên ghi được là đã mở thật chưa.
        o.check((v, loi) -> v.setOnClickListener(
                oDuocCham -> daMo[0] = ((AutoCompleteTextView) oDuocCham).isPopupShowing()));
        o.perform(click());
        assertTrue("Chạm một lần mà danh sách không mở", daMo[0]);
        o.check((v, loi) -> {
            AutoCompleteTextView oChon = (AutoCompleteTextView) v;
            if (!oChon.isPopupShowing()) {
                AccessibilityManager troNang = v.getContext().getSystemService(AccessibilityManager.class);
                assertTrue("Danh sách tự đóng dù trợ năng đang tắt", troNang.isEnabled());
                oChon.showDropDown();
            }
        });
        onData(hasToString(chu)).inRoot(isPlatformPopup()).perform(click());
    }

    /** Mở lịch của ô ngày, đặt ngày rồi bấm đồng ý. Tháng đếm từ 1. */
    static void chooseDate(int idO, int nam, int thang, int ngay) {
        onView(withId(idO)).perform(scrollTo(), clickInside());
        moveCalendar(nam, thang, ngay);
        inDialog(android.R.id.button1).perform(click());
    }

    /**
     * Chạm giữa chính ô nhập. click() của Espresso chạm giữa vùng mà TextInputEditText tự khai, vùng đó gồm cả
     * câu hướng dẫn bên dưới, nên câu dài thì cú chạm rơi trúng câu chữ.
     */
    private static ViewAction clickInside() {
        return new GeneralClickAction(Tap.SINGLE, GeneralLocation.CENTER, Press.FINGER,
                InputDevice.SOURCE_UNKNOWN, MotionEvent.BUTTON_PRIMARY);
    }

    /** Đổi ngày trong lịch đang mở, chưa bấm đồng ý. */
    static void moveCalendar(int nam, int thang, int ngay) {
        onView(isAssignableFrom(DatePicker.class)).inRoot(isDialog()).perform(new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return isAssignableFrom(DatePicker.class);
            }

            @Override
            public String getDescription() {
                return "đặt ngày trong lịch";
            }

            @Override
            public void perform(UiController uiController, View view) {
                ((DatePicker) view).updateDate(nam, thang - 1, ngay);
                uiController.loopMainThreadUntilIdle();
            }
        });
    }

    static void checkDisabled(ViewInteraction... cacNut) {
        for (ViewInteraction nut : cacNut) {
            nut.check(matches(not(isEnabled())));
        }
    }

    /** Dựng lại màn hình đang mở, giống lúc đổi sáng tối. */
    static void recreateScreen() {
        Activity dangMo = getResumed();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(dangMo::recreate);
        waitUntil(() -> {
            if (getResumed() == dangMo) {
                throw new AssertionError("Màn hình chưa dựng lại xong");
            }
        });
    }

    /**
     * Xoay máy thật sang ngang, khác recreateScreen() ở chỗ Android tự quyết có dựng lại màn hình không.
     * Chờ tới khi màn hình đang mở đã nằm ngang.
     */
    static void rotateToLandscape() {
        setRotation(UiAutomation.ROTATION_FREEZE_90);
        waitOrientation(Configuration.ORIENTATION_LANDSCAPE);
    }

    /** Xoay về dọc khi còn màn hình đang mở. */
    static void rotateBackToPortrait() {
        setRotation(UiAutomation.ROTATION_FREEZE_0);
        waitOrientation(Configuration.ORIENTATION_PORTRAIT);
    }

    /** Dọn dẹp sau test, lúc mọi màn hình đã đóng. Máy chưa về dọc hẳn thì test sau dễ bấm trượt. */
    static void resetRotation() {
        setRotation(UiAutomation.ROTATION_FREEZE_0);
        DisplayManager manHinh = InstrumentationRegistry.getInstrumentation().getTargetContext()
                .getSystemService(DisplayManager.class);
        waitUntil(() -> assertEquals(Surface.ROTATION_0,
                manHinh.getDisplay(Display.DEFAULT_DISPLAY).getRotation()));
    }

    private static void waitOrientation(int huong) {
        waitUntil(() -> assertEquals("Màn hình chưa xoay xong", huong,
                getResumed().getResources().getConfiguration().orientation));
    }

    private static void setRotation(int huong) {
        InstrumentationRegistry.getInstrumentation().getUiAutomation().setRotation(huong);
    }

    /**
     * Đóng mọi màn hình còn mở, gọi trước khi xóa phiên. Còn sót màn hình nào thì nó thấy mất phiên,
     * tự mở LoginActivity, và LoginActivity lại đăng xuất luôn phiên của test kế tiếp.
     */
    static void closeAllScreens() {
        waitUntil(() -> {
            int[] conMo = new int[1];
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                for (Stage giaiDoan : EnumSet.complementOf(EnumSet.of(Stage.DESTROYED))) {
                    for (Activity a : ActivityLifecycleMonitorRegistry.getInstance()
                            .getActivitiesInStage(giaiDoan)) {
                        a.finish();
                        conMo[0]++;
                    }
                }
            });
            assertEquals("Còn màn hình chưa đóng", 0, conMo[0]);
        });
    }

    static Activity getResumed() {
        Activity[] ketQua = new Activity[1];
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            for (Activity a : ActivityLifecycleMonitorRegistry.getInstance()
                    .getActivitiesInStage(Stage.RESUMED)) {
                ketQua[0] = a;
            }
        });
        if (ketQua[0] == null) {
            throw new AssertionError("Chưa có màn hình nào đang mở");
        }
        return ketQua[0];
    }

    /** Giữ luồng nền bận để việc ghi phải xếp hàng chờ. Gọi countDown() để thả ra. */
    static CountDownLatch holdBackground() {
        CountDownLatch khoa = new CountDownLatch(1);
        BackgroundTask.run(getResumed(), () -> {
            try {
                khoa.await(CHO_TOI_DA_MS, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, () -> { }, e -> { });
        return khoa;
    }
}
