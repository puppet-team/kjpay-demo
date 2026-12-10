package com.kjpay.demo.crypto;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.util.Base64;
import java.util.Map;
import java.util.TreeMap;

/**
 * RSA2（SHA256withRSA）签名与签名串构造（加密模块·签名层），与网关 SignUtil / apifox-envelope.js 对齐。
 */
public final class RsaSigner {

    /** 信封 signType 字段值。 */
    public static final String SIGN_TYPE = "RSA2";
    private static final String JAVA_ALGORITHM = "SHA256withRSA";

    /** 除 sign 外的非空字段按 key ASCII 升序：k1=v1&amp;k2=v2。 */
    public static String canonical(Map<String, Object> fields) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Object> e : new TreeMap<>(fields).entrySet()) {
            Object v = e.getValue();
            if ("sign".equals(e.getKey()) || v == null || String.valueOf(v).isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append('&');
            }
            sb.append(e.getKey()).append('=').append(v);
        }
        return sb.toString();
    }

    public static byte[] utf8(String content) {
        return content.getBytes(StandardCharsets.UTF_8);
    }

    public static String sign(PrivateKey privateKey, String content) throws GeneralSecurityException {
        Signature signature = Signature.getInstance(JAVA_ALGORITHM);
        signature.initSign(privateKey);
        signature.update(utf8(content));
        return Base64.getEncoder().encodeToString(signature.sign());
    }

    public static boolean verify(PublicKey publicKey, String content, String signBase64) throws GeneralSecurityException {
        Signature signature = Signature.getInstance(JAVA_ALGORITHM);
        signature.initVerify(publicKey);
        signature.update(utf8(content));
        return signature.verify(Base64.getDecoder().decode(signBase64));
    }

    private RsaSigner() {
    }
}
