package com.kjpay.demo.api;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.method.IdnPayoutApi;
import com.kjpay.demo.param.IdnPayoutParam;
import com.kjpay.demo.transport.GatewayClient;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 接口用例：印尼代付下单 {@code /api/rsa/idn/payout}。
 * 联调用例会在测试环境真实冻结本金与手续费，仅在明确需要时打开。
 */
class IdnPayoutApiTest {

    private static GatewayClient client;

    @BeforeAll
    static void setUp() throws Exception {
        DemoConfig config = DemoConfig.load();
        client = new GatewayClient(config, config.newCrypto());
    }

    @Test
    void bcaPayoutPlainMatchesOpenApi() throws Exception {
        IdnPayoutParam param = IdnPayoutParam.bca("P20261210001");
        Map<String, Object> plain = param.plainFields();

        assertEquals("P20261210001", plain.get("merchantOrderNo"));
        assertEquals(10000L, plain.get("amount"));
        assertEquals("BCA", plain.get("bankCode"));
        assertEquals("1234567890", plain.get("cardNo"));
        assertEquals("TEST USER", plain.get("customerName"));
        assertTrue(((String) plain.get("notifyUrl")).startsWith("https://"));
    }

    @Test
    void missingPayoutFieldFailsBeforeRequest() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> IdnPayoutParam.builder("P20261210002").amount(10000).bankCode("BCA").build());
        assertTrue(e.getMessage().contains("cardNo"));
    }

    @Test
    void nonPositiveAmountRejected() {
        assertThrows(IllegalArgumentException.class, () -> IdnPayoutParam.builder("P20261210003")
                .amount(0).bankCode("BCA").cardNo("1").customerName("T").notifyUrl("https://1.1.1.1/n").build());
    }

    @Test
    void payoutPathIsUnderRsaPrefix() {
        assertEquals("/api/rsa/idn/payout", IdnPayoutApi.PATH);
    }

    @Test
    @EnabledIfSystemProperty(named = "enableGateway", matches = "true")
    void payoutOrderThroughGateway() throws Exception {
        String orderNo = System.getProperty("merchantOrderNo", "P" + System.currentTimeMillis());
        String bizJson = new IdnPayoutApi(client).executeBca(orderNo);
        System.out.println("代付下单结果 " + orderNo + ": " + bizJson);
        assertFalse(bizJson.isBlank());
    }
}
