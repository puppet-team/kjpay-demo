package com.kjpay.demo.main;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.method.IdnCollectApi;
import com.kjpay.demo.param.IdnCollectParam;
import com.kjpay.demo.transport.GatewayClient;

/** 印尼代收下单，使用 CHECKOUT 收银台模式。 */
public final class IdnCollectMain {

    public static void main(String[] ignored) {
        // 每笔新订单使用唯一的商户订单号。重试同一笔时保留原订单号和请求参数。
        String merchantOrderNo = "M20261210001";
        IdnCollectParam request = checkout(merchantOrderNo);

        try {
            DemoConfig config = DemoConfig.load();
            GatewayClient client = new GatewayClient(config, config.newCrypto());
            System.out.println(new IdnCollectApi(client).execute(request));
        } catch (Exception e) {
            System.err.println("印尼代收下单失败: " + e.getMessage());
            System.exit(1);
        }
    }

    /** 单独下单与下单后查单的示例共用这份收银台资料。 */
    static IdnCollectParam checkout(String merchantOrderNo) {
        return IdnCollectParam.builder(merchantOrderNo)
                .mode(IdnCollectParam.MODE_CHECKOUT)       // 收银台模式
                .amount(20000)                             // 代收金额，单位为印尼盾
                .customerName("TEST USER")                 // 付款人姓名
                .email("test@example.com")                 // 付款人邮箱
                .phoneNumber("081234567890")               // 付款人手机号
                .method("BCA")                             // 支付方式
                .supportMethod("BCA")                      // 收银台允许的支付方式
                .notifyUrl("https://example.com/idn/notify") // 替换为商户公网 HTTPS 通知地址
                .redirectUrl("https://example.com/return")   // 支付完成后的跳转地址
                .build();
    }

    private IdnCollectMain() {}
}
