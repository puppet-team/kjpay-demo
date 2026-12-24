package com.kjpay.demo.config;

import com.kjpay.demo.crypto.EnvelopeCrypto;
import com.kjpay.demo.crypto.PemKeyLoader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.time.Duration;
import java.util.Properties;

/**
 * 联调配置装载（配置模块）。
 *
 * <p>取值优先级：环境变量 &gt; 配置文件 &gt; 内置默认。配置文件默认读 classpath 下的
 * {@code kjpay-demo.properties}，平台公钥在 resources 目录，商户私钥默认按商户号从用户目录读取。
 * 也可用 {@code -Dkjpay.demo.config=/path/to/kjpay-demo.properties} 指向工程外的配置文件。</p>
 *
 * <p>正式商户接入时只需覆盖商户号与两个密钥位置，不需要改代码。</p>
 */
public final class DemoConfig {

    /** classpath 下默认配置文件名。 */
    public static final String DEFAULT_CONFIG_FILE = "kjpay-demo.properties";
    private static final String CONFIG_FILE_PROPERTY = "kjpay.demo.config";

    private final Properties values;

    private DemoConfig(Properties values) {
        this.values = values;
    }

    public static DemoConfig load() {
        String override = System.getProperty(CONFIG_FILE_PROPERTY);
        return load(override == null || override.isBlank() ? DEFAULT_CONFIG_FILE : override);
    }

    /** location 可以是 classpath 资源名，也可以是文件系统路径。 */
    public static DemoConfig load(String location) {
        Properties props = new Properties();
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream(location)) {
            if (in != null) {
                props.load(in);
            } else {
                Path file = Path.of(location);
                if (!Files.exists(file)) {
                    throw new IOException("未找到配置文件: " + location);
                }
                try (InputStream fromFile = Files.newInputStream(file)) {
                    props.load(fromFile);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("加载配置失败: " + location + " — " + e.getMessage(), e);
        }
        return new DemoConfig(props);
    }

    public String gatewayUrl() {
        String url = value("kjpay.gateway.url", "http://127.0.0.1:9000", "KJPAY_GATEWAY_URL");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public String merchantNo() {
        return value("kjpay.merchant.no", "M20240001", "KJPAY_MERCHANT_NO");
    }

    public String keyVersion() {
        return value("kjpay.merchant.key-version", "1", "KJPAY_KEY_VERSION");
    }

    /** 平台公钥位置：加密请求信封、验响应签名。 */
    public String platformPublicKeyPem() {
        return value("kjpay.cert.platform-public-key", "cert/platform-rsa-public.pem", "KJPAY_PLATFORM_PUBLIC_PEM");
    }

    /** 商户私钥位置：请求加签、解响应信封。 */
    public String merchantPrivateKeyPem() {
        String configured = value("kjpay.cert.merchant-private-key", null, "KJPAY_MERCHANT_PRIVATE_PEM");
        if (configured != null) {
            return configured;
        }
        return Path.of(System.getProperty("user.home"), ".kjpay", "kjpay-demo-java",
                merchantNo(), "merchant-rsa-private.pem").toString();
    }

    public Duration connectTimeout() {
        return Duration.ofMillis(Long.parseLong(value("kjpay.http.connect-timeout-ms", "10000", null)));
    }

    public Duration readTimeout() {
        return Duration.ofMillis(Long.parseLong(value("kjpay.http.read-timeout-ms", "30000", null)));
    }

    /** 按当前配置装载密钥并构造信封加解密对象。 */
    public EnvelopeCrypto newCrypto() throws IOException, GeneralSecurityException {
        return new EnvelopeCrypto(
                PemKeyLoader.readPublicKey(platformPublicKeyPem()),
                PemKeyLoader.readPrivateKey(merchantPrivateKeyPem()),
                merchantNo(),
                keyVersion());
    }

    private String value(String key, String fallback, String envName) {
        if (envName != null) {
            String env = System.getenv(envName);
            if (env != null && !env.isBlank()) {
                return env;
            }
        }
        String configured = values.getProperty(key);
        return configured == null || configured.isBlank() ? fallback : configured.trim();
    }
}
