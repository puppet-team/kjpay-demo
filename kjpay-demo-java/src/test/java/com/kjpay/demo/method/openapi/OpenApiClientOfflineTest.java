package com.kjpay.demo.method.openapi;

import com.kjpay.demo.crypto.EnvelopeCrypto;
import com.kjpay.demo.crypto.RsaSigner;
import com.kjpay.demo.notify.NotifyHmacVerifier;
import com.kjpay.demo.param.JsonParam;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenApiClientOfflineTest {

    @Test
    void openApiPathsAreUnderRsaPrefix() {
        assertTrue(OpenApiPaths.PAYOUTS_CREATE.startsWith("/api/rsa/openapi/v1/"));
        assertEquals("/api/rsa/openapi/v1/files/upload", OpenApiPaths.FILES_UPLOAD);
    }

    @Test
    void jsonParamDropsEmpty() throws Exception {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("amount", "100.00");
        m.put("sellCurrency", "");
        m.put("note", null);
        String json = JsonParam.of(m).plainJson();
        assertTrue(json.contains("amount"));
        assertTrue(!json.contains("sellCurrency"));
        assertTrue(!json.contains("note"));
    }

    @Test
    void uploadSignCanonicalOrder() {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("timestamp", "1");
        fields.put("path", OpenApiPaths.FILES_UPLOAD);
        fields.put("merchantNo", "M1");
        fields.put("nonce", "n");
        assertEquals(
                "merchantNo=M1&nonce=n&path=/api/rsa/openapi/v1/files/upload&timestamp=1",
                RsaSigner.canonical(fields));
    }

    @Test
    void notifyHmacRoundTrip() throws Exception {
        String secret = "test-notify-secret";
        String ts = "1735286400000";
        String body = "{\"orderNo\":\"P1\",\"status\":\"COMPLETED\"}";
        String sign = NotifyHmacVerifier.hmacSha256Hex(secret, ts + "\n" + body);
        assertTrue(NotifyHmacVerifier.verify(secret, ts, body, sign));
    }

    @Test
    void protocolConstants() {
        assertEquals("1.0", EnvelopeCrypto.PROTOCOL_VERSION);
        assertEquals("AES", EnvelopeCrypto.ENCRYPT_TYPE);
        assertEquals("RSA2", RsaSigner.SIGN_TYPE);
    }
}
