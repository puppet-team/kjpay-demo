package com.kjpay.demo.main;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.method.IdnCollectApi;
import com.kjpay.demo.method.IdnCollectQueryApi;
import com.kjpay.demo.transport.GatewayClient;

/**
 * 启动类：代收下单 → 立即查单的最小闭环演示。
 *
 * <pre>java -cp target/kjpay-demo-java.jar com.kjpay.demo.main.IdnCollectFlowMain [merchantOrderNo]</pre>
 */
public final class IdnCollectFlowMain {

    public static void main(String[] args) {
        String orderNo = args.length > 0 ? args[0] : "M" + System.currentTimeMillis();
        try {
            DemoConfig config = DemoConfig.load();
            GatewayClient client = new GatewayClient(config, config.newCrypto());

            System.out.println("== 1. 印尼代收下单 " + orderNo + " ==");
            System.out.println(new IdnCollectApi(client).executeCheckout(orderNo));

            System.out.println("== 2. 印尼代收查单 " + orderNo + " ==");
            System.out.println(new IdnCollectQueryApi(client).execute(orderNo));
        } catch (Exception e) {
            System.err.println("代收联调流程失败: " + e.getMessage());
            System.exit(1);
        }
    }

    private IdnCollectFlowMain() {
    }
}
