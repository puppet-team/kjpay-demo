package com.kjpay.demo.notify;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * 出款终态通知验签：HMAC-SHA256(timestamp + "\\n" + body)。
 * 签名头 {@code X-Kjpay-Notify-Sign} 为小写 hex。
 */
public final class NotifyHmacVerifier {

    public static final String HEADER_TIMESTAMP = "X-Kjpay-Notify-Timestamp";
    public static final String HEADER_SIGN = "X-Kjpay-Notify-Sign";
    public static final String HEADER_MERCHANT_NO = "X-Kjpay-Merchant-No";
    public static final String HEADER_BIZ_TYPE = "X-Kjpay-Notify-Biz-Type";
    public static final String HEADER_BIZ_KEY = "X-Kjpay-Notify-Biz-Key";

    public static boolean verify(String notifySecret, String timestamp, String body, String signHex) {
        if (notifySecret == null || timestamp == null || body == null || signHex == null) {
            return false;
        }
        try {
            String expected = hmacSha256Hex(notifySecret, timestamp + "\n" + body);
            return MessageDigest.isEqual(
                    expected.getBytes(StandardCharsets.UTF_8),
                    signHex.trim().toLowerCase().getBytes(StandardCharsets.UTF_8));
        } catch (Exception ex) {
            return false;
        }
    }

    public static String hmacSha256Hex(String secret, String content) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] raw = mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder(raw.length * 2);
        for (byte b : raw) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }

    private NotifyHmacVerifier() {
    }
}
