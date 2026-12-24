package com.kjpay.demo.config;

import com.kjpay.demo.crypto.EnvelopeCrypto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfEnvironmentVariable;

import java.io.InputStream;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DemoConfigTest {

    @Test
    @DisabledIfEnvironmentVariable(named = "KJPAY_MERCHANT_PRIVATE_PEM", matches = ".+")
    void defaultPrivateKeyIsOutsideClasspathAndScopedToMerchant() {
        DemoConfig config = DemoConfig.load(DemoConfig.DEFAULT_CONFIG_FILE);
        assertEquals(Path.of(System.getProperty("user.home"), ".kjpay", "kjpay-demo-java",
                config.merchantNo(), "merchant-rsa-private.pem").toString(), config.merchantPrivateKeyPem());
    }

    @Test
    void loadsSettingsAndStripsTrailingSlash() throws Exception {
        String resource = "kjpay-demo-url-slash.properties";
        Properties expected = new Properties();
        try (InputStream in = getClass().getResourceAsStream("/" + resource)) {
            assertNotNull(in);
            expected.load(in);
        }
        DemoConfig config = DemoConfig.load(resource);
        String url = System.getenv().getOrDefault("KJPAY_GATEWAY_URL", expected.getProperty("kjpay.gateway.url"));
        assertEquals(url.replaceFirst("/$", ""), config.gatewayUrl());
        assertEquals(System.getenv().getOrDefault("KJPAY_MERCHANT_NO", expected.getProperty("kjpay.merchant.no")),
                config.merchantNo());
        assertEquals(System.getenv().getOrDefault("KJPAY_KEY_VERSION", "1"), config.keyVersion());
        assertEquals(Duration.ofSeconds(10), config.connectTimeout());
        assertEquals(Duration.ofSeconds(30), config.readTimeout());
        assertEquals(System.getenv().getOrDefault("KJPAY_PLATFORM_PUBLIC_PEM", "cert/platform-rsa-public.pem"),
                config.platformPublicKeyPem());
        assertEquals(System.getenv().getOrDefault("KJPAY_MERCHANT_PRIVATE_PEM", "cert/merchant-rsa-private.pem"),
                config.merchantPrivateKeyPem());
    }

    @Test
    void explicitTestKeyCanSignEnvelope() throws Exception {
        DemoConfig config = DemoConfig.load("kjpay-demo-url-slash.properties");
        EnvelopeCrypto crypto = config.newCrypto();
        assertEquals(config.merchantNo(), crypto.merchantNo());
        assertTrue(crypto.seal("{\"merchantOrderNo\":\"M1\"}").containsKey("sign"));
    }

    @Test
    void missingConfigFileFailsFast() {
        assertThrows(IllegalStateException.class, () -> DemoConfig.load("kjpay-demo-not-exists.properties"));
    }
}
