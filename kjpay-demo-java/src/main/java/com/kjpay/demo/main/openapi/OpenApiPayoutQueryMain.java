package com.kjpay.demo.main.openapi;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.method.openapi.OpenApiClient;
import com.kjpay.demo.transport.GatewayClient;

/** 启动类：OpenAPI 出款查单。用法: OpenApiPayoutQueryMain &lt;orderNo&gt; */
public final class OpenApiPayoutQueryMain {

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("用法: OpenApiPayoutQueryMain <orderNo>");
            System.exit(2);
        }
        try {
            DemoConfig config = DemoConfig.load();
            GatewayClient client = new GatewayClient(config, config.newCrypto());
            System.out.println(new OpenApiClient(client).payoutsQueryByOrderNo(args[0], true));
        } catch (Exception e) {
            System.err.println("OpenAPI 出款查单失败: " + e.getMessage());
            System.exit(1);
        }
    }

    private OpenApiPayoutQueryMain() {
    }
}
