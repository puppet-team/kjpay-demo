package com.kjpay.demo.api;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.crypto.EnvelopeCrypto;
import com.kjpay.demo.method.IdnCollectApi;
import com.kjpay.demo.param.IdnCollectParam;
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
 * 接口用例：印尼代收下单 {@code /api/rsa/idn/collect}。
 *
 * <p>离线部分校验参数模块与信封字段；联调用例需要本地网关可达且商户号已配公钥、IP 在白名单内，
 * 用 {@code mvn test -DenableGateway=true} 打开。</p>
 */
class IdnCollectApiTest {

    private static DemoConfig config;
    private static GatewayClient client;

    @BeforeAll
    static void setUp() throws Exception {
        config = DemoConfig.load();
        client = new GatewayClient(config, config.newCrypto());
    }

    @Test
    void checkoutParamCarriesRequiredPlainFields() throws Exception {
        IdnCollectParam param = IdnCollectParam.checkout("M20261210001");
        Map<String, Object> plain = param.plainFields();

        assertEquals("M20261210001", plain.get("merchantOrderNo"));
        assertEquals(20000L, plain.get("amount"));
        assertEquals(IdnCollectParam.MODE_CHECKOUT, plain.get("mode"));
        assertTrue(((String) plain.get("notifyUrl")).startsWith("https://"), "notifyUrl 必须公网 https");
        // 演示 CHECKOUT 样例带 method=BCA（联调常用）；空 method 才会从 plainJson 剔除
        assertEquals("BCA", plain.get("method"));
        assertTrue(param.plainJson().contains("\"method\""));
    }

    @Test
    void vaAndWalletPlainUsesMethodField() throws Exception {
        IdnCollectParam va = IdnCollectParam.builder("M20261210002")
                .amount(15000)
                .mode(IdnCollectParam.MODE_VA)
                .method("BCA")
                .notifyUrl("https://1.1.1.1/idn/notify")
                .build();
        assertEquals("BCA", va.plainFields().get("method"));

        IdnCollectParam wallet = IdnCollectParam.builder("M20261210003")
                .amount(30000)
                .mode(IdnCollectParam.MODE_WALLET)
                .method("DANA")
                .notifyUrl("https://1.1.1.1/idn/notify")
                .supportMethod("DANA")
                .build();
        assertEquals(java.util.List.of("DANA"), wallet.plainFields().get("supportMethods"));
    }

    @Test
    void missingRequiredFieldFailsBeforeRequest() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> IdnCollectParam.builder("M20261210004").amount(1000).mode("CHECKOUT").build());
        assertTrue(e.getMessage().contains("notifyUrl"));
    }

    @Test
    void sealedEnvelopeHasAllGatewayRequiredFields() throws Exception {
        EnvelopeCrypto crypto = config.newCrypto();
        Map<String, Object> envelope = crypto.seal(IdnCollectParam.checkout("M20261210005").plainJson());

        for (String field : new String[]{"merchantNo", "version", "encryptType", "signType",
                "keyVersion", "timestamp", "nonce", "data", "key", "sign"}) {
            assertTrue(envelope.containsKey(field), "信封缺少字段: " + field);
        }
        assertEquals(config.merchantNo(), envelope.get("merchantNo"));
        assertEquals(IdnCollectApi.PATH, "/api/rsa/idn/collect");
    }

    @Test
    @EnabledIfSystemProperty(named = "enableGateway", matches = "true")
    void collectOrderThroughGateway() throws Exception {
        String orderNo = "M" + System.currentTimeMillis();
        String bizJson = new IdnCollectApi(client).executeCheckout(orderNo);
        System.out.println("代收下单结果 " + orderNo + ": " + bizJson);
        assertFalse(bizJson.isBlank());
    }
}
