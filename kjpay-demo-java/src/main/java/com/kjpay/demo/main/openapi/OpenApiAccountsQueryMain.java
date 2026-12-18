package com.kjpay.demo.main.openapi;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.method.openapi.OpenApiClient;
import com.kjpay.demo.transport.GatewayClient;

/** 启动类：OpenAPI 账户查询。 */
public final class OpenApiAccountsQueryMain {

    public static void main(String[] args) {
        try {
            DemoConfig config = DemoConfig.load();
            GatewayClient client = new GatewayClient(config, config.newCrypto());
            System.out.println(new OpenApiClient(client).accountsQuery());
        } catch (Exception e) {
            System.err.println("OpenAPI 账户查询失败: " + e.getMessage());
            System.exit(1);
        }
    }

    private OpenApiAccountsQueryMain() {
    }
}
