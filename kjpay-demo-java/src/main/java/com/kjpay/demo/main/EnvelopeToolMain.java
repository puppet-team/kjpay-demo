package com.kjpay.demo.main;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.crypto.EnvelopeCrypto;
import com.kjpay.demo.method.openapi.OpenApiPaths;
import com.kjpay.demo.transport.GatewayClient;

import java.nio.file.Files;
import java.nio.file.Path;

/** 报文调试工具。默认只在本地生成请求信封，切换为 raw 后才会请求网关。 */
public final class EnvelopeToolMain {

    public static void main(String[] ignored) {
        String command = "seal"; // seal 生成请求信封，open 验签并解密响应，raw 发送请求
        String path = OpenApiPaths.ACCOUNTS_QUERY; // raw 模式下使用的网关路径
        String json = "{}"; // 账户查询的业务明文。open 模式下改为收到的完整响应信封
        Path file = null;   // 可选，例如 Path.of("response.json")。设置后优先读取文件

        try {
            String payload = file == null ? json : Files.readString(file);
            DemoConfig config = DemoConfig.load();
            EnvelopeCrypto crypto = config.newCrypto();
            switch (command) {
                case "seal" -> System.out.println(EnvelopeCrypto.toJson(crypto.seal(payload)));
                case "open" -> System.out.println(crypto.openResponse(payload));
                case "raw" -> System.out.println(new GatewayClient(config, crypto).call(path, payload));
                default -> throw new IllegalArgumentException("未知命令: " + command);
            }
        } catch (Exception e) {
            System.err.println("执行失败: " + e.getMessage());
            System.exit(1);
        }
    }

    private EnvelopeToolMain() {}
}
