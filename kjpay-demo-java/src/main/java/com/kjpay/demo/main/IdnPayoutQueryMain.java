package com.kjpay.demo.main;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.method.IdnPayoutQueryApi;
import com.kjpay.demo.transport.GatewayClient;

/**
 * 启动类：印尼代付查单。
 *
 * <pre>java -cp target/kjpay-demo-java.jar com.kjpay.demo.main.IdnPayoutQueryMain &lt;merchantOrderNo&gt;</pre>
 */
public final class IdnPayoutQueryMain {

    public static void main(String[] args) {
        if (args.length == 0 || args[0].isBlank()) {
            System.err.println("用法: IdnPayoutQueryMain <merchantOrderNo>");
            System.exit(2);
        }
        try {
            DemoConfig config = DemoConfig.load();
            GatewayClient client = new GatewayClient(config, config.newCrypto());
            System.out.println(new IdnPayoutQueryApi(client).execute(args[0]));
        } catch (Exception e) {
            System.err.println("印尼代付查单失败: " + e.getMessage());
            System.exit(1);
        }
    }

    private IdnPayoutQueryMain() {
    }
}
