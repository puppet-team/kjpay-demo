package com.kjpay.demo.param;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 印尼代付下单明文参数，对应 OpenAPI 的 IdnPayoutPlain（参数模块）。
 *
 * <p>下单即冻结印尼盾本金与手续费；通道明确拒绝才解冻并失败，超时保持处理中。
 * notifyUrl 必须公网 https。</p>
 */
public final class IdnPayoutParam implements BizParam {

    private final String merchantOrderNo;
    private final long amount;
    private final String bankCode;
    private final String cardNo;
    private final String customerName;
    private final String notifyUrl;

    private IdnPayoutParam(Builder b) {
        this.merchantOrderNo = require(b.merchantOrderNo, "merchantOrderNo");
        this.bankCode = require(b.bankCode, "bankCode");
        this.cardNo = require(b.cardNo, "cardNo");
        this.customerName = require(b.customerName, "customerName");
        this.notifyUrl = require(b.notifyUrl, "notifyUrl");
        if (b.amount <= 0) {
            throw new IllegalArgumentException("amount 必须大于 0");
        }
        this.amount = b.amount;
    }

    /** 演示用的 BCA 代付参数（10000 IDR）。 */
    public static IdnPayoutParam bca(String merchantOrderNo) {
        return builder(merchantOrderNo).amount(10000).bankCode("BCA").cardNo("1234567890")
                .customerName("TEST USER").notifyUrl("https://1.1.1.1/idn/notify")
                .build();
    }

    public static Builder builder(String merchantOrderNo) {
        return new Builder().merchantOrderNo(merchantOrderNo);
    }

    @Override
    public Map<String, Object> plainFields() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("merchantOrderNo", merchantOrderNo);
        m.put("amount", amount);
        m.put("bankCode", bankCode);
        m.put("cardNo", cardNo);
        m.put("customerName", customerName);
        m.put("notifyUrl", notifyUrl);
        return m;
    }

    private static String require(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("代付下单缺少必填字段: " + field);
        }
        return value;
    }

    public static final class Builder {
        private String merchantOrderNo;
        private long amount;
        private String bankCode;
        private String cardNo;
        private String customerName;
        private String notifyUrl;

        public Builder merchantOrderNo(String v) { this.merchantOrderNo = v; return this; }
        public Builder amount(long v) { this.amount = v; return this; }
        public Builder bankCode(String v) { this.bankCode = v; return this; }
        public Builder cardNo(String v) { this.cardNo = v; return this; }
        public Builder customerName(String v) { this.customerName = v; return this; }
        public Builder notifyUrl(String v) { this.notifyUrl = v; return this; }

        public IdnPayoutParam build() {
            return new IdnPayoutParam(this);
        }
    }
}
