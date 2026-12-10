package com.kjpay.demo.crypto;

import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.MGF1ParameterSpec;

/**
 * RSA 数字信封（加密模块·密钥封装层）：用对方公钥 SM4/AES 会话密钥，私钥解开。
 */
public final class RsaEnvelope {

    /**
     * JDK 的 OAEPWithSHA-256AndMGF1Padding 默认 MGF1 用 SHA-1，与网关/Node 的
     * oaepHash=sha256（MGF1-SHA-256）不匹配，必须显式传 OAEPParameterSpec。
     */
    private static Cipher oaepCipher(int mode, java.security.Key key) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPPadding");
        cipher.init(mode, key,
                new OAEPParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT));
        return cipher;
    }

    /** 会话密钥 → 平台公钥（请求方向）或商户公钥（响应方向）加密后的 key 字段原文。 */
    public static byte[] wrapKey(byte[] contentKey, PublicKey toPublicKey) throws GeneralSecurityException {
        return oaepCipher(Cipher.ENCRYPT_MODE, toPublicKey).doFinal(contentKey);
    }

    /** key 字段原文 → 会话密钥。 */
    public static byte[] unwrapKey(byte[] wrappedKey, PrivateKey privateKey) throws GeneralSecurityException {
        return oaepCipher(Cipher.DECRYPT_MODE, privateKey).doFinal(wrappedKey);
    }

    private RsaEnvelope() {
    }
}
