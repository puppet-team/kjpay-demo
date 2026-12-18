package com.kjpay.demo.main.openapi;

import com.kjpay.demo.config.DemoConfig;
import com.kjpay.demo.method.openapi.OpenApiClient;
import com.kjpay.demo.transport.GatewayClient;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 启动类：OpenAPI 出款下单（可省略 displayedFeeAmount，由服务端重算）。
 * <pre>java -cp jar ...OpenApiPayoutCreateMain &lt;beneficiaryId&gt; &lt;bankAccountNumber&gt; [amount] [buyCurrency]</pre>
 */
public final class OpenApiPayoutCreateMain {

    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("用法: OpenApiPayoutCreateMain <beneficiaryId> <bankAccountNumber> [amount] [buyCurrency]");
            System.exit(2);
        }
        String beneficiaryId = args[0];
        String bankAccountNumber = args[1];
        BigDecimal amount = args.length > 2 ? new BigDecimal(args[2]) : new BigDecimal("100.00");
        String buyCurrency = args.length > 3 ? args[3] : "USD";
        try {
            DemoConfig config = DemoConfig.load();
            GatewayClient client = new GatewayClient(config, config.newCrypto());
            Map<String, Object> req = new LinkedHashMap<>();
            req.put("amount", amount);
            req.put("buyCurrency", buyCurrency);
            req.put("beneficiaryId", beneficiaryId);
            req.put("bankAccountNumber", bankAccountNumber);
            req.put("reason", "COMPUTER_SERVICES");
            req.put("idempotencyKey", "demo-" + UUID.randomUUID().toString().replace("-", ""));
            req.put("fxMode", "DESTINATION_AMOUNT");
            req.put("chargeType", "ours");
            System.out.println(new OpenApiClient(client).payoutsCreate(req));
        } catch (Exception e) {
            System.err.println("OpenAPI 出款下单失败: " + e.getMessage());
            System.exit(1);
        }
    }

    private OpenApiPayoutCreateMain() {
    }
}
