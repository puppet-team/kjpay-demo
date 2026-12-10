package com.kjpay.demo.param;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 查单明文参数，代收/代付共用，对应 OpenAPI 的 IdnQueryPlain（参数模块）。
 * 查单只查本商户订单，不会重新向通道下单。
 */
public final class IdnQueryParam implements BizParam {

    private final String merchantOrderNo;

    private IdnQueryParam(String merchantOrderNo) {
        if (merchantOrderNo == null || merchantOrderNo.isBlank()) {
            throw new IllegalArgumentException("查单缺少必填字段: merchantOrderNo");
        }
        this.merchantOrderNo = merchantOrderNo;
    }

    public static IdnQueryParam of(String merchantOrderNo) {
        return new IdnQueryParam(merchantOrderNo);
    }

    @Override
    public Map<String, Object> plainFields() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("merchantOrderNo", merchantOrderNo);
        return m;
    }
}
