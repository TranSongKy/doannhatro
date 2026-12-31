package com.example.nhatrodoan.utils;

import com.example.nhatrodoan.models.TaiKhoan;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/** Băm mật khẩu: SHA-256(salt + mật khẩu). CSDL chỉ lưu salt và chuỗi băm. */
public final class PasswordHasher {

    private static final int SO_BYTE_SALT = 16;
    private static final String CHU_SO_HEX = "0123456789abcdef";

    private PasswordHasher() {
    }

    /** SecureRandom khó đoán, còn Random thường thì đoán được dãy số kế tiếp. */
    public static String createSalt() {
        byte[] bytes = new byte[SO_BYTE_SALT];
        new SecureRandom().nextBytes(bytes);
        return toHex(bytes);
    }

    public static String hash(String matKhau, String salt) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            return toHex(sha256.digest((salt + matKhau).getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            // Máy Android nào cũng có SHA-256 nên thực tế không vào đây.
            throw new IllegalStateException("Thiết bị không hỗ trợ SHA-256", e);
        }
    }

    /** Không giải mã được chuỗi băm, nên băm lại mật khẩu vừa nhập rồi so hai chuỗi. */
    public static boolean verify(String matKhau, TaiKhoan tk) {
        return hash(matKhau, tk.getSalt()).equals(tk.getMatKhauBam());
    }

    /** Mỗi byte thành 2 chữ số hệ 16: 4 bit cao trước, 4 bit thấp sau. */
    private static String toHex(byte[] bytes) {
        StringBuilder hex = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            hex.append(CHU_SO_HEX.charAt((b >> 4) & 0xF));
            hex.append(CHU_SO_HEX.charAt(b & 0xF));
        }
        return hex.toString();
    }
}
