package com.example.nhatrodoan.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.example.nhatrodoan.models.TaiKhoan;

import org.junit.Test;

public class PasswordHasherTest {

    /** Kết quả SHA-256 của "abc" có sẵn trong tài liệu FIPS 180, ở đây salt = "a", mật khẩu = "bc". */
    @Test
    public void hash_khopVectorChuan() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                PasswordHasher.hash("bc", "a"));
    }

    /** Đáp án tính sẵn bằng thư viện hashlib của Python, để chắc chắn dùng UTF-8. */
    @Test
    public void hash_tiengVietDungUtf8() {
        assertEquals("fee4932b17dbfdc9f744483979f942455cc9dae12f1d88117830017a5ee96230",
                PasswordHasher.hash("mậtkhẩu", "s"));
    }

    @Test
    public void hash_cungMatKhauKhacSalt_raKhacNhau() {
        assertNotEquals(PasswordHasher.hash("matkhau1", PasswordHasher.createSalt()),
                PasswordHasher.hash("matkhau1", PasswordHasher.createSalt()));
    }

    @Test
    public void createSalt_dai32KyTuHexVaKhongTrung() {
        String salt = PasswordHasher.createSalt();
        assertTrue(salt.matches("[0-9a-f]{32}"));
        assertNotEquals(salt, PasswordHasher.createSalt());
    }

    @Test
    public void verify_phanBietDungSai() {
        TaiKhoan tk = new TaiKhoan();
        tk.setSalt(PasswordHasher.createSalt());
        tk.setMatKhauBam(PasswordHasher.hash("matkhau1", tk.getSalt()));
        assertTrue(PasswordHasher.verify("matkhau1", tk));
        assertFalse(PasswordHasher.verify("Matkhau1", tk));
    }
}
