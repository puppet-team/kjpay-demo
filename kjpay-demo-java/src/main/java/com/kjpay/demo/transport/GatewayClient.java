package com.kjpay.demo.transport;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.crypto.EnvelopeCrypto;
import com.kjpay.demo.logging.Tid;
import com.kjpay.demo.param.BizParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

/**
 * 网关通信（通信模块）：业务明文 → 信封 → HTTP POST → 响应信封 → 业务明文。
 *
 * <p>本类只关心传输与报文往来，不感知具体接口；接口的路径与参数由 method 包给出。</p>
 */
public final class GatewayClient {

    private static final Logger LOG = LoggerFactory.getLogger(GatewayClient.class);

    private final String baseUrl;
    private final EnvelopeCrypto crypto;
    private final HttpClient http;
    private final java.time.Duration readTimeout;

    public GatewayClient(DemoConfig config, EnvelopeCrypto crypto) {
        this.baseUrl = config.gatewayUrl();
        this.crypto = crypto;
        this.readTimeout = config.readTimeout();
        this.http = HttpClient.newBuilder()
                .connectTimeout(config.connectTimeout())
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    /** 发送一个业务参数对象，返回解密后的业务 JSON。 */
    public String call(String path, BizParam param) throws Exception {
        return call(path, param.plainJson());
    }

    /**
     * @param path      网关路径，如 /api/rsa/idn/collect
     * @param plainJson 业务明文 JSON（网关只接受信封，明文在此处被 seal 成 data）
     * @return 解密后的业务 JSON；网关返回非信封报文时原样透出
     */
    public String call(String path, String plainJson) throws Exception {
        String tid = Tid.resolve(MDC.get(Tid.KEY));
        try (Tid ignored = Tid.open(tid)) {
            return send(path, plainJson, tid);
        }
    }

    private String send(String path, String plainJson, String tid) throws Exception {
        String body = EnvelopeCrypto.toJson(crypto.seal(plainJson));
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(readTimeout)
                .header(Tid.HEADER, tid)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

        LOG.info("--> POST {}", request.uri().getRawPath());
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        LOG.info("<-- HTTP {}", response.statusCode());
        if (response.statusCode() != 200) {
            return response.body();
        }
        return crypto.openResponse(response.body());
    }

    public String baseUrl() {
        return baseUrl;
    }
}
