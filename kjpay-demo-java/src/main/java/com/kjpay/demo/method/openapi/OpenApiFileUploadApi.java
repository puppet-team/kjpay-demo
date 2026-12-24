package com.kjpay.demo.method.openapi;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.crypto.PemKeyLoader;
import com.kjpay.demo.crypto.RsaSigner;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.PrivateKey;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * OpenAPI 文件上传：multipart，不走 JSON 信封，使用头签名。
 */
public final class OpenApiFileUploadApi {

    private final DemoConfig config;
    private final PrivateKey merchantPrivateKey;
    private final HttpClient http;

    public OpenApiFileUploadApi(DemoConfig config) throws Exception {
        this.config = config;
        this.merchantPrivateKey = PemKeyLoader.readPrivateKey(config.merchantPrivateKeyPem());
        this.http = HttpClient.newBuilder()
                .connectTimeout(config.connectTimeout())
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    /** @return 网关/下游原始响应体（上传路径通常仍可能为信封或明文，按网关配置） */
    public String upload(Path file) throws Exception {
        if (file == null || !Files.isRegularFile(file)) {
            throw new IllegalArgumentException("文件不存在: " + file);
        }
        String path = OpenApiPaths.FILES_UPLOAD;
        String timestamp = String.valueOf(System.currentTimeMillis());
        String nonce = UUID.randomUUID().toString().replace("-", "");
        Map<String, Object> signFields = new LinkedHashMap<>();
        signFields.put("merchantNo", config.merchantNo());
        signFields.put("nonce", nonce);
        signFields.put("path", path);
        signFields.put("timestamp", timestamp);
        String sign = RsaSigner.sign(merchantPrivateKey, RsaSigner.canonical(signFields));

        String boundary = "----kjpay" + Long.toHexString(System.nanoTime());
        byte[] fileBytes = Files.readAllBytes(file);
        String filename = file.getFileName().toString();
        byte[] body = buildMultipart(boundary, filename, fileBytes);

        HttpRequest request = HttpRequest.newBuilder(URI.create(config.gatewayUrl() + path))
                .timeout(config.readTimeout())
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .header("X-Kjpay-Merchant-No", config.merchantNo())
                .header("X-Kjpay-Timestamp", timestamp)
                .header("X-Kjpay-Nonce", nonce)
                .header("X-Kjpay-Sign", sign)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                .build();
        System.out.println("--> POST " + config.gatewayUrl() + path + " file=" + filename);
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        System.out.println("<-- HTTP " + response.statusCode());
        return response.body();
    }

    private static byte[] buildMultipart(String boundary, String filename, byte[] fileBytes) {
        String preamble = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"file\"; filename=\"" + filename + "\"\r\n"
                + "Content-Type: application/octet-stream\r\n\r\n";
        String epilogue = "\r\n--" + boundary + "--\r\n";
        byte[] pre = preamble.getBytes(StandardCharsets.UTF_8);
        byte[] epi = epilogue.getBytes(StandardCharsets.UTF_8);
        byte[] all = new byte[pre.length + fileBytes.length + epi.length];
        System.arraycopy(pre, 0, all, 0, pre.length);
        System.arraycopy(fileBytes, 0, all, pre.length, fileBytes.length);
        System.arraycopy(epi, 0, all, pre.length + fileBytes.length, epi.length);
        return all;
    }
}
