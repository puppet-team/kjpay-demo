package com.kjpay.demo.main;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.method.IdnCollectQueryApi;
import com.kjpay.demo.transport.GatewayClient;

/** 印尼代收查单，查询当前商户的已有订单。 */
public final class IdnCollectQueryMain {

    public static void main(String[] ignored) {
        // 替换为下单时填写的 merchantOrderNo，不能使用平台订单号。
        String merchantOrderNo = "M20261210001";

        try {
            DemoConfig config = DemoConfig.load();
            GatewayClient client = new GatewayClient(config, config.newCrypto());
            System.out.println(new IdnCollectQueryApi(client).execute(merchantOrderNo));
        } catch (Exception e) {
            System.err.println("印尼代收查单失败: " + e.getMessage());
            System.exit(1);
        }
    }

    private IdnCollectQueryMain() {}
}
