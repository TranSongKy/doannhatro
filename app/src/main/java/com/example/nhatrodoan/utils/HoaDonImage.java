package com.example.nhatrodoan.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.view.View;

import androidx.core.content.FileProvider;

import com.example.nhatrodoan.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/** Ảnh hóa đơn để chia sẻ (FR57): vẽ khối trên màn hình ra ảnh, rồi lưu thành file PNG cho app khác đọc. */
public final class HoaDonImage {

    /** Trùng với path trong res/xml/duong_dan_chia_se.xml. */
    private static final String THU_MUC = "hoa_don";
    /** Đuôi của authorities khai trong AndroidManifest. */
    private static final String DUOI_PROVIDER = ".hoadon";
    /** PNG nén không mất chất lượng nên số này không có tác dụng, nhưng hàm compress bắt buộc có. */
    private static final int CHAT_LUONG = 100;

    private HoaDonImage() {
    }

    /** Chạy ở luồng giao diện vì đang đọc View. Khối phải được xếp xong (layout) thì mới có kích thước. */
    public static Bitmap draw(View khoi, int mauNen) {
        Bitmap anh = Bitmap.createBitmap(khoi.getWidth(), khoi.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(anh);
        canvas.drawColor(mauNen);
        khoi.draw(canvas);
        return anh;
    }

    /**
     * Chạy ở luồng nền vì nén và ghi file mất thời gian. Mỗi lần một tên file mới, vì app nhận có thể
     * nhớ ảnh theo đường dẫn rồi hiện lại ảnh cũ. Ảnh của các lần trước thì xóa cho khỏi đầy máy.
     *
     * @return địa chỉ content:// cho app khác đọc. Từ Android 7, đưa thẳng đường dẫn file là bị chặn
     */
    public static Uri save(Context context, Bitmap anh) {
        File thuMuc = new File(context.getCacheDir(), THU_MUC);
        File[] anhCu = thuMuc.listFiles();
        if (anhCu != null) {
            for (File f : anhCu) {
                f.delete();
            }
        }
        File file = new File(thuMuc, "hoa-don-" + System.currentTimeMillis() + ".png");
        thuMuc.mkdirs();
        // try (...) tự đóng file kể cả khi lỗi, giống using trong C#.
        try (FileOutputStream out = new FileOutputStream(file)) {
            anh.compress(Bitmap.CompressFormat.PNG, CHAT_LUONG, out);
        } catch (IOException e) {
            throw new StateException(R.string.loi_tao_anh);
        }
        return FileProvider.getUriForFile(context, context.getPackageName() + DUOI_PROVIDER, file);
    }
}
