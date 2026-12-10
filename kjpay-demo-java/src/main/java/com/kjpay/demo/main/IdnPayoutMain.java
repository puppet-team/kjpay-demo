package com.kjpay.demo.main;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.method.IdnPayoutApi;
import com.kjpay.demo.transport.GatewayClient;

/**
 * 启动类：印尼代付下单（BCA，10000 IDR）。
 *
 * <pre>java -cp target/kjpay-demo-java.jar com.kjpay.demo.main.IdnPayoutMain [merchantOrderNo]</pre>
 *
 * 会真实冻结本金与手续费，正式商户号请谨慎使用。
 */
public final class IdnPayoutMain {

    public static void main(String[] args) {
        String orderNo = args.length > 0 ? args[0] : "P" + System.currentTimeMillis();
        try {
            DemoConfig config = DemoConfig.load();
            GatewayClient client = new GatewayClient(config, config.newCrypto());
            System.out.println(new IdnPayoutApi(client).executeBca(orderNo));
        } catch (Exception e) {
            System.err.println("印尼代付下单失败: " + e.getMessage());
            System.exit(1);
        }
    }

    private IdnPayoutMain() {
    }
}
