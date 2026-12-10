package com.kjpay.demo.transport;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.crypto.EnvelopeCrypto;
import com.kjpay.demo.param.BizParam;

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
        String body = EnvelopeCrypto.toJson(crypto.seal(plainJson));
        System.out.println("--> POST " + baseUrl + path);
        System.out.println("    信封: " + abbreviate(body));

        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(readTimeout)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        System.out.println("<-- HTTP " + response.statusCode());
        if (response.statusCode() != 200) {
            return response.body();
        }
        return crypto.openResponse(response.body());
    }

    public String baseUrl() {
        return baseUrl;
    }

    private static String abbreviate(String json) {
        return json.length() <= 400 ? json : json.substring(0, 400) + "...(" + json.length() + " chars)";
    }
}
