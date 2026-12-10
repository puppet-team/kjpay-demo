package com.kjpay.demo.crypto;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 商户侧信封组包 / 拆包（加密模块·门面）。
 *
 * <p>算法组合与网关 RsaAesCryptoStrategy 及 doc/apifox/apifox-envelope.js 逐字节一致：
 * AES-256-GCM 内容加密 + RSA-OAEP(SHA-256, MGF1-SHA-256) 数字信封 + SHA256withRSA 签名，
 * 具体分层见 {@link AesGcm}、{@link RsaEnvelope}、{@link RsaSigner}。</p>
 *
 * <p>请求方向：平台公钥加密会话密钥、商户私钥加签；响应方向相反：平台公钥验签、商户私钥解会话密钥。</p>
 */
public final class EnvelopeCrypto {

    public static final String PROTOCOL_VERSION = "1.0";
    public static final String ENCRYPT_TYPE = "AES";
    /** nonce 取 16 字节随机数的 hex，32 字符。 */
    private static final int NONCE_BYTES = 16;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final PublicKey platformPublicKey;
    private final PrivateKey merchantPrivateKey;
    private final String merchantNo;
    private final String keyVersion;

    public EnvelopeCrypto(PublicKey platformPublicKey, PrivateKey merchantPrivateKey,
                          String merchantNo, String keyVersion) {
        this.platformPublicKey = platformPublicKey;
        this.merchantPrivateKey = merchantPrivateKey;
        this.merchantNo = merchantNo;
        this.keyVersion = keyVersion;
    }

    /** 业务明文 JSON 字符串 → 完整信封（含 sign）。 */
    public Map<String, Object> seal(String plainJson) throws IOException, GeneralSecurityException {
        byte[] contentKey = AesGcm.newContentKey();
        byte[] wrappedKey = RsaEnvelope.wrapKey(contentKey, platformPublicKey);
        byte[] data = AesGcm.encrypt(contentKey, plainJson.getBytes(StandardCharsets.UTF_8));

        Map<String, Object> envelope = new LinkedHashMap<>();
        envelope.put("merchantNo", merchantNo);
        envelope.put("version", PROTOCOL_VERSION);
        envelope.put("encryptType", ENCRYPT_TYPE);
        envelope.put("signType", RsaSigner.SIGN_TYPE);
        envelope.put("keyVersion", keyVersion);
        envelope.put("timestamp", System.currentTimeMillis());
        envelope.put("nonce", toHex(AesGcm.randomBytes(NONCE_BYTES)));
        envelope.put("data", Base64.getEncoder().encodeToString(data));
        envelope.put("key", Base64.getEncoder().encodeToString(wrappedKey));
        envelope.put("sign", RsaSigner.sign(merchantPrivateKey, RsaSigner.canonical(envelope)));
        return envelope;
    }

    /**
     * 响应信封 → 业务明文 JSON 字符串（美化输出）。
     * 网关层错误（code 非 0000，无 data/key/sign）时原样返回响应体。
     */
    @SuppressWarnings("unchecked")
    public String openResponse(String responseBody) throws IOException, GeneralSecurityException {
        Map<String, Object> resp = MAPPER.readValue(responseBody, LinkedHashMap.class);
        Object data = resp.get("data");
        Object key = resp.get("key");
        Object sign = resp.get("sign");
        if (!(data instanceof String) || !(key instanceof String) || !(sign instanceof String)) {
            return responseBody;
        }
        if (!RsaSigner.verify(platformPublicKey, RsaSigner.canonical(resp), (String) sign)) {
            throw new IllegalStateException("响应验签失败");
        }

        byte[] contentKey = RsaEnvelope.unwrapKey(Base64.getDecoder().decode((String) key), merchantPrivateKey);
        byte[] plain = AesGcm.decrypt(contentKey, Base64.getDecoder().decode((String) data));
        return prettyJson(new String(plain, StandardCharsets.UTF_8));
    }

    public String merchantNo() {
        return merchantNo;
    }

    public static String toJson(Object value) throws IOException {
        return MAPPER.writeValueAsString(value);
    }

    public static String prettyJson(String json) throws IOException {
        return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(MAPPER.readTree(json));
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
