package com.kjpay.demo.api;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.method.IdnCollectQueryApi;
import com.kjpay.demo.param.IdnQueryParam;
import com.kjpay.demo.transport.GatewayClient;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 接口用例：印尼代收查单 {@code /api/rsa/idn/collect/query}。
 * 查单只查本商户订单，不会重新向通道下单。
 */
class IdnCollectQueryApiTest {

    private static GatewayClient client;

    @BeforeAll
    static void setUp() throws Exception {
        DemoConfig config = DemoConfig.load();
        client = new GatewayClient(config, config.newCrypto());
    }

    @Test
    void queryPlainOnlyCarriesMerchantOrderNo() throws Exception {
        Map<String, Object> plain = IdnQueryParam.of("M20261210001").plainFields();
        assertEquals(1, plain.size());
        assertEquals("M20261210001", plain.get("merchantOrderNo"));
        assertEquals("{\"merchantOrderNo\":\"M20261210001\"}", IdnQueryParam.of("M20261210001").plainJson());
    }

    @Test
    void blankOrderNoRejectedLocally() {
        assertThrows(IllegalArgumentException.class, () -> IdnQueryParam.of(" "));
    }

    @Test
    void queryPathIsUnderRsaPrefix() {
        assertEquals("/api/rsa/idn/collect/query", IdnCollectQueryApi.PATH);
    }

    /** 联调：查一个已存在的代收订单，订单号用 -DmerchantOrderNo 传入。 */
    @Test
    @EnabledIfSystemProperty(named = "enableGateway", matches = "true")
    void queryOrderThroughGateway() throws Exception {
        String orderNo = System.getProperty("merchantOrderNo");
        assertFalse(orderNo == null || orderNo.isBlank(), "联调用例需要 -DmerchantOrderNo=<订单号>");
        System.out.println("代收查单结果 " + orderNo + ": " + new IdnCollectQueryApi(client).execute(orderNo));
    }
}
