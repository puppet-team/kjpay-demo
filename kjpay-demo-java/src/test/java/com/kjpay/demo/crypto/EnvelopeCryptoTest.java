package com.kjpay.demo.crypto;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 加密模块离线用例：不依赖网关进程，测试内自造平台/商户密钥对，
 * 按网关侧逻辑做一次「请求信封 → 网关验签解密」和「响应信封 → 商户解密验签」的双向对拍。
 */
class EnvelopeCryptoTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static KeyPair platform;
    private static KeyPair merchant;
    private static EnvelopeCrypto crypto;

    @BeforeAll
    static void generateKeys() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        platform = generator.generateKeyPair();
        merchant = generator.generateKeyPair();
        crypto = new EnvelopeCrypto(platform.getPublic(), merchant.getPrivate(), "M20240001", "1");
    }

    @Test
    void requestEnvelopeVerifiesAndDecryptsOnGatewaySide() throws Exception {
        String plain = "{\"merchantOrderNo\":\"M20261210001\",\"amount\":20000,\"mode\":\"CHECKOUT\"}";
        Map<String, Object> envelope = crypto.seal(plain);

        assertEquals("M20240001", envelope.get("merchantNo"));
        assertEquals("AES", envelope.get("encryptType"));
        assertEquals("RSA2", envelope.get("signType"));
        assertEquals(32, ((String) envelope.get("nonce")).length());

        // 网关侧：商户公钥验签
        assertTrue(RsaSigner.verify(merchant.getPublic(), RsaSigner.canonical(envelope), (String) envelope.get("sign")),
                "商户签名应可被商户公钥验证");

        // 网关侧：平台私钥解会话密钥，再解业务明文
        byte[] contentKey = RsaEnvelope.unwrapKey(Base64.getDecoder().decode((String) envelope.get("key")),
                platform.getPrivate());
        byte[] plainBytes = AesGcm.decrypt(contentKey, Base64.getDecoder().decode((String) envelope.get("data")));
        assertEquals(plain, new String(plainBytes, StandardCharsets.UTF_8));
    }

    @Test
    void responseEnvelopeOpensOnMerchantSide() throws Exception {
        String bizJson = "{\"code\":200,\"message\":\"success\",\"data\":{\"status\":\"PROCESSING\"}}";

        byte[] contentKey = AesGcm.newContentKey();
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("code", "0000");
        resp.put("merchantNo", "M20240001");
        resp.put("version", EnvelopeCrypto.PROTOCOL_VERSION);
        resp.put("encryptType", EnvelopeCrypto.ENCRYPT_TYPE);
        resp.put("signType", RsaSigner.SIGN_TYPE);
        resp.put("keyVersion", "1");
        resp.put("timestamp", System.currentTimeMillis());
        resp.put("nonce", "0123456789abcdef0123456789abcdef");
        resp.put("data", Base64.getEncoder().encodeToString(
                AesGcm.encrypt(contentKey, bizJson.getBytes(StandardCharsets.UTF_8))));
        resp.put("key", Base64.getEncoder().encodeToString(
                RsaEnvelope.wrapKey(contentKey, merchant.getPublic())));
        resp.put("sign", RsaSigner.sign(platform.getPrivate(), RsaSigner.canonical(resp)));

        String opened = crypto.openResponse(MAPPER.writeValueAsString(resp));
        assertTrue(opened.contains("PROCESSING"), "解密结果应包含业务字段");
        assertTrue(opened.contains("\n"), "输出应为美化后的 JSON");
        assertEquals(MAPPER.readTree(bizJson), MAPPER.readTree(opened));
    }

    @Test
    void tamperedResponseFailsVerification() throws Exception {
        Map<String, Object> resp = crypto.seal("{\"merchantOrderNo\":\"M1\"}");
        resp.put("data", Base64.getEncoder().encodeToString("{}".getBytes(StandardCharsets.UTF_8)));

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> crypto.openResponse(MAPPER.writeValueAsString(resp)));
        assertTrue(e.getMessage().contains("验签"));
    }

    @Test
    void plainGatewayErrorBodyPassesThrough() throws Exception {
        String body = "{\"code\":\"4001\",\"message\":\"商户号不存在\"}";
        assertEquals(body, crypto.openResponse(body));
    }

    @Test
    void canonicalSortsAsciiAndSkipsBlankFields() {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("timestamp", 1735286400000L);
        fields.put("merchantNo", "M20240001");
        fields.put("nonce", "abc");
        fields.put("keyVersion", "");
        fields.put("sign", "should-be-ignored");
        assertEquals("merchantNo=M20240001&nonce=abc&timestamp=1735286400000", RsaSigner.canonical(fields));
    }

    @Test
    void signatureMatchesKeyPairOnly() throws Exception {
        String content = "merchantNo=M20240001&nonce=abc";
        String sign = RsaSigner.sign(merchant.getPrivate(), content);
        assertTrue(RsaSigner.verify(merchant.getPublic(), content, sign));
        assertFalse(RsaSigner.verify(platform.getPublic(), content, sign), "换公钥后验签应失败");
    }
}
