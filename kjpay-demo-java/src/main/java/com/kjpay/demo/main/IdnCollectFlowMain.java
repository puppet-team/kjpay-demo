package com.kjpay.demo.main;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.method.IdnCollectApi;
import com.kjpay.demo.method.IdnCollectQueryApi;
import com.kjpay.demo.param.IdnCollectParam;
import com.kjpay.demo.transport.GatewayClient;

/** 印尼代收下单后使用同一商户订单号立即查单。 */
public final class IdnCollectFlowMain {

    public static void main(String[] ignored) {
        // 每笔新订单使用唯一的商户订单号。重试同一笔时保留原订单号和请求参数。
        String merchantOrderNo = "M20261210002";
        // 收银台金额、付款人资料及回调地址在 IdnCollectMain.checkout 中统一设置。
        IdnCollectParam request = IdnCollectMain.checkout(merchantOrderNo);

        try {
            DemoConfig config = DemoConfig.load();
            GatewayClient client = new GatewayClient(config, config.newCrypto());
            System.out.println(new IdnCollectApi(client).execute(request));

            // 查询同一笔订单的最新状态，刚下单时可能仍在处理中。
            System.out.println(new IdnCollectQueryApi(client).execute(merchantOrderNo));
        } catch (Exception e) {
            System.err.println("印尼代收联调失败: " + e.getMessage());
            System.exit(1);
        }
    }

    private IdnCollectFlowMain() {}
}
