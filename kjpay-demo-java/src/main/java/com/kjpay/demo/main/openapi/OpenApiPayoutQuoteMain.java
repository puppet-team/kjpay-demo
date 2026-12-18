package com.kjpay.demo.main.openapi;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.method.openapi.OpenApiClient;
import com.kjpay.demo.transport.GatewayClient;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 启动类：OpenAPI 出款询价。
 * <pre>java -cp jar com.kjpay.demo.main.openapi.OpenApiPayoutQuoteMain &lt;beneficiaryId&gt; [amount] [buyCurrency]</pre>
 */
public final class OpenApiPayoutQuoteMain {

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("用法: OpenApiPayoutQuoteMain <beneficiaryId> [amount] [buyCurrency]");
            System.exit(2);
        }
        String beneficiaryId = args[0];
        BigDecimal amount = args.length > 1 ? new BigDecimal(args[1]) : new BigDecimal("100.00");
        String buyCurrency = args.length > 2 ? args[2] : "USD";
        try {
            DemoConfig config = DemoConfig.load();
            GatewayClient client = new GatewayClient(config, config.newCrypto());
            Map<String, Object> req = new LinkedHashMap<>();
            req.put("amount", amount);
            req.put("buyCurrency", buyCurrency);
            req.put("beneficiaryId", beneficiaryId);
            req.put("fxMode", "DESTINATION_AMOUNT");
            System.out.println(new OpenApiClient(client).payoutsQuote(req));
        } catch (Exception e) {
            System.err.println("OpenAPI 询价失败: " + e.getMessage());
            System.exit(1);
        }
    }

    private OpenApiPayoutQuoteMain() {
    }
}
