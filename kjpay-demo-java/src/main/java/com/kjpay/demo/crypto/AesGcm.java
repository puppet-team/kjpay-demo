package com.kjpay.demo.crypto;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;

/**
 * AES-256-GCM 内容加解密（加密模块·对称层）。
 * 打包格式与网关 AesUtil 一致：Base64 前的字节流为 IV(12) ‖ 密文 ‖ tag(16)。
 */
public final class AesGcm {

    public static final int KEY_BYTES = 32;
    public static final int IV_LENGTH = 12;
    public static final int TAG_BITS = 128;

    private static final SecureRandom RANDOM = new SecureRandom();

    /** 一次会话一把新密钥，不重用。 */
    public static byte[] newContentKey() {
        return randomBytes(KEY_BYTES);
    }

    /** 明文 → IV ‖ 密文 ‖ tag。 */
    public static byte[] encrypt(byte[] contentKey, byte[] plain) throws GeneralSecurityException {
        byte[] iv = randomBytes(IV_LENGTH);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(contentKey, "AES"), new GCMParameterSpec(TAG_BITS, iv));
        byte[] cipherWithTag = cipher.doFinal(plain);

        byte[] packed = new byte[iv.length + cipherWithTag.length];
        System.arraycopy(iv, 0, packed, 0, iv.length);
        System.arraycopy(cipherWithTag, 0, packed, iv.length, cipherWithTag.length);
        return packed;
    }

    /** IV ‖ 密文 ‖ tag → 明文；tag 校验失败会抛 AEADBadTagException。 */
    public static byte[] decrypt(byte[] contentKey, byte[] packed) throws GeneralSecurityException {
        if (packed.length <= IV_LENGTH) {
            throw new GeneralSecurityException("data 长度非法，至少需要 IV + 16 字节 tag");
        }
        byte[] iv = new byte[IV_LENGTH];
        System.arraycopy(packed, 0, iv, 0, IV_LENGTH);
        byte[] cipherWithTag = new byte[packed.length - IV_LENGTH];
        System.arraycopy(packed, IV_LENGTH, cipherWithTag, 0, cipherWithTag.length);

        // JDK GCM 要求密文与 tag 连续，packed 里本来就连着
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(contentKey, "AES"), new GCMParameterSpec(TAG_BITS, iv));
        return cipher.doFinal(cipherWithTag);
    }

    public static byte[] randomBytes(int n) {
        byte[] b = new byte[n];
        RANDOM.nextBytes(b);
        return b;
    }

    private AesGcm() {
    }
}
