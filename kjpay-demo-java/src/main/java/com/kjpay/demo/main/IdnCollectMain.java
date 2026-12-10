package com.kjpay.demo.main;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.method.IdnCollectApi;
import com.kjpay.demo.transport.GatewayClient;

/**
 * 启动类：印尼代收下单（CHECKOUT，20000 IDR）。
 *
 * <pre>java -cp target/kjpay-demo-java.jar com.kjpay.demo.main.IdnCollectMain [merchantOrderNo]</pre>
 *
 * 不传订单号时用时间戳生成一个，方便反复联调。
 */
public final class IdnCollectMain {

    public static void main(String[] args) {
        String orderNo = args.length > 0 ? args[0] : "M" + System.currentTimeMillis();
        try {
            DemoConfig config = DemoConfig.load();
            GatewayClient client = new GatewayClient(config, config.newCrypto());
            System.out.println(new IdnCollectApi(client).executeCheckout(orderNo));
        } catch (Exception e) {
            System.err.println("印尼代收下单失败: " + e.getMessage());
            System.exit(1);
        }
    }

    private IdnCollectMain() {
    }
}
