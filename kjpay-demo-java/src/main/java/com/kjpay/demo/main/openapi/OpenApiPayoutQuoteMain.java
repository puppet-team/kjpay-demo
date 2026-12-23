package com.kjpay.demo.main.openapi;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/** 出款前试算手续费，核对返回的 feeAmount 和 totalAmount。 */
public final class OpenApiPayoutQuoteMain {

    public static void main(String[] ignored) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("beneficiaryId", "B1");               // 已审核通过的收款人 sid
        request.put("amount", new BigDecimal("12.34"));   // 交易金额，最多两位小数
        request.put("buyCurrency", "USD");                // 收款币种，三位大写代码
        request.put("fxMode", "DESTINATION_AMOUNT");      // 按到账金额计价，按扣款金额计价时填 SOURCE_AMOUNT
        // request.put("sellCurrency", "USD");            // 可选，指定扣款币种

        // 询价无需传银行账号，下单时请保持计价参数一致。
        DemoSupport.run(() -> DemoSupport.client().payoutsQuote(request));
    }

    private OpenApiPayoutQuoteMain() {}
}
