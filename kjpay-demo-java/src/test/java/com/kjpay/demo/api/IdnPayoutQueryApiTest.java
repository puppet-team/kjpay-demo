package com.kjpay.demo.api;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.method.IdnPayoutQueryApi;
import com.kjpay.demo.transport.GatewayClient;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * 接口用例：印尼代付查单 {@code /api/rsa/idn/payout/query}。
 * 只查询，不会把未提交的订单重新送给通道。
 */
class IdnPayoutQueryApiTest {

    private static GatewayClient client;

    @BeforeAll
    static void setUp() throws Exception {
        DemoConfig config = DemoConfig.load();
        client = new GatewayClient(config, config.newCrypto());
    }

    @Test
    void payoutQueryPathIsUnderRsaPrefix() {
        assertEquals("/api/rsa/idn/payout/query", IdnPayoutQueryApi.PATH);
    }

    @Test
    @EnabledIfSystemProperty(named = "enableGateway", matches = "true")
    void payoutQueryThroughGateway() throws Exception {
        String orderNo = System.getProperty("merchantOrderNo");
        assertFalse(orderNo == null || orderNo.isBlank(), "联调用例需要 -DmerchantOrderNo=<订单号>");
        System.out.println("代付查单结果 " + orderNo + ": " + new IdnPayoutQueryApi(client).execute(orderNo));
    }
}
