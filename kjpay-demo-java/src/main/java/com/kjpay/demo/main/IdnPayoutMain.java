package com.kjpay.demo.main;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.method.IdnPayoutApi;
import com.kjpay.demo.param.IdnPayoutParam;
import com.kjpay.demo.transport.GatewayClient;

/** 印尼代付下单，提交可能冻结本金和手续费。 */
public final class IdnPayoutMain {

    public static void main(String[] ignored) {
        // 每笔新订单使用唯一的商户订单号。重试同一笔时保留原订单号和请求参数。
        String merchantOrderNo = "P20261210001";
        IdnPayoutParam request = IdnPayoutParam.builder(merchantOrderNo)
                .amount(10000)                             // 代付金额，单位为印尼盾
                .bankCode("BCA")                           // 收款银行代码
                .cardNo("1234567890")                      // 收款人完整银行账号
                .customerName("TEST USER")                 // 收款人姓名
                .notifyUrl("https://example.com/idn/notify") // 替换为商户公网 HTTPS 通知地址
                .build();

        try {
            DemoConfig config = DemoConfig.load();
            GatewayClient client = new GatewayClient(config, config.newCrypto());
            System.out.println(new IdnPayoutApi(client).execute(request));
        } catch (Exception e) {
            System.err.println("印尼代付下单失败: " + e.getMessage());
            System.exit(1);
        }
    }

    private IdnPayoutMain() {}
}
