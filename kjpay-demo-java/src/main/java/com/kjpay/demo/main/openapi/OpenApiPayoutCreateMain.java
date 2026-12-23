package com.kjpay.demo.main.openapi;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/** 提交全球付款订单。请先核对测试环境、收款人、账号和金额，提交可能冻结资金。 */
public final class OpenApiPayoutCreateMain {

    public static void main(String[] ignored) {
        // 同一笔付款超时重试时，原样复用幂等键和业务参数。新订单必须换新键。
        String idempotencyKey = "demo-test";
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("beneficiaryId", "B1");               // 已审核通过的收款人 sid
        request.put("amount", new BigDecimal("12.34"));   // 交易金额，最多两位小数
        request.put("buyCurrency", "USD");                // 收款币种，三位大写代码
        request.put("fxMode", "DESTINATION_AMOUNT");      // 按到账金额计价，按扣款金额计价时填 SOURCE_AMOUNT
        // request.put("sellCurrency", "USD");            // 可选，指定扣款币种
        request.put("bankAccountNumber", "0012345678");   // 收款人的完整银行账号，保留前导零
        request.put("reason", "COMPUTER_SERVICES");       // 付款用途，按银行支持的枚举填写
        request.put("chargeType", "ours");               // ours 付款方承担费用，shared 双方分担
        request.put("idempotencyKey", idempotencyKey);    // 商户幂等键，最多 80 个字符

        // 以下字段按业务需要填写。未传 displayedFeeAmount 时由服务端重新计费。
        // request.put("displayedFeeAmount", new BigDecimal("0.50")); // 询价返回的 feeAmount
        // request.put("tradePic", "proof.pdf");          // 文件上传返回的 data.fileName
        // request.put("feeAccountId", "A1");             // 同币种有多个账户时指定扣款账户

        System.err.println("idempotencyKey=" + idempotencyKey);
        DemoSupport.run(() -> DemoSupport.client().payoutsCreate(request));
    }

    private OpenApiPayoutCreateMain() {}
}
