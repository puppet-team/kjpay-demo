package com.kjpay.demo.config;

import com.kjpay.demo.crypto.EnvelopeCrypto;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 配置模块离线用例：确认 classpath 配置文件与 resources 下的证书目录能被正确装载。
 */
class DemoConfigTest {

    @Test
    void loadsDefaultsFromResources() throws Exception {
        DemoConfig config = DemoConfig.load();

        assertEquals("http://127.0.0.1:9000", config.gatewayUrl());
        assertEquals("KJ1796793578957856", config.merchantNo());
        assertEquals("1", config.keyVersion());
        assertEquals(Duration.ofSeconds(10), config.connectTimeout());
        assertEquals(Duration.ofSeconds(30), config.readTimeout());
        assertEquals("cert/platform-rsa-public.pem", config.platformPublicKeyPem());
        assertEquals("cert/merchant-rsa-private.pem", config.merchantPrivateKeyPem());
    }

    @Test
    void certInConfigDirectoryLoadsUsableKeys() throws Exception {
        EnvelopeCrypto crypto = DemoConfig.load().newCrypto();
        assertNotNull(crypto);
        assertEquals("KJ1796793578957856", crypto.merchantNo());
        // 信封能签出来即说明两把密钥都读到了
        assertTrue(crypto.seal("{\"merchantOrderNo\":\"M1\"}").containsKey("sign"));
    }

    @Test
    void trailingSlashStrippedFromGatewayUrl() {
        DemoConfig config = DemoConfig.load("kjpay-demo-url-slash.properties");
        assertEquals("http://127.0.0.1:9000", config.gatewayUrl());
    }

    @Test
    void missingConfigFileFailsFast() {
        assertThrows(IllegalStateException.class, () -> DemoConfig.load("kjpay-demo-not-exists.properties"));
    }
}
