package com.kjpay.demo.main.openapi;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.method.openapi.OpenApiClient;
import com.kjpay.demo.transport.GatewayClient;

/** 统一装载商户配置、创建网关客户端并输出调用结果。业务参数在各示例中设置。 */
final class DemoSupport {
    private DemoSupport() {}

    @FunctionalInterface
    interface Request {
        String send() throws Exception;
    }

    static void run(Request request) {
        try {
            System.out.println(request.send());
        } catch (Exception e) {
            System.err.println("OpenAPI 调用失败: " + e.getMessage());
            System.exit(1);
        }
    }

    static OpenApiClient client() throws Exception {
        DemoConfig config = DemoConfig.load();
        return new OpenApiClient(new GatewayClient(config, config.newCrypto()));
    }

    static void checkPage(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("page 从 0 开始，size 应为 1 到 100");
        }
    }
}
