package com.kjpay.demo.param;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 印尼代收下单明文参数，对应 OpenAPI 的 IdnCollectPlain（参数模块）。
 *
 * <p>约束：mode 取 CHECKOUT / VA / WALLET / QRIS；VA 测试通道只支持 BCA；
 * WALLET 可用 QRIS、OVO、DANA、LINKAJA、SHOPEEPAY，OVO 的 phoneNumber 需 08 开头加 8~12 位数字；
 * notifyUrl 必须公网 https。</p>
 */
public final class IdnCollectParam implements BizParam {

    public static final String MODE_CHECKOUT = "CHECKOUT";
    public static final String MODE_VA = "VA";
    public static final String MODE_WALLET = "WALLET";
    public static final String MODE_QRIS = "QRIS";

    private final String merchantOrderNo;
    private final long amount;
    private final String mode;
    private final String method;
    private final String customerName;
    private final String email;
    private final String phoneNumber;
    private final String notifyUrl;
    private final String redirectUrl;
    private final Long expireTime;
    private final String expireAt;
    private final List<String> supportMethods;
    private final List<String> unSupportMethods;

    private IdnCollectParam(Builder b) {
        this.merchantOrderNo = require(b.merchantOrderNo, "merchantOrderNo");
        this.mode = require(b.mode, "mode");
        this.notifyUrl = require(b.notifyUrl, "notifyUrl");
        if (b.amount <= 0) {
            throw new IllegalArgumentException("amount 必须大于 0");
        }
        this.amount = b.amount;
        this.method = b.method;
        this.customerName = b.customerName;
        this.email = b.email;
        this.phoneNumber = b.phoneNumber;
        this.redirectUrl = b.redirectUrl;
        this.expireTime = b.expireTime;
        this.expireAt = b.expireAt;
        this.supportMethods = b.supportMethods;
        this.unSupportMethods = b.unSupportMethods;
    }

    /**
     * 演示用的 CHECKOUT 收银台参数，与网关联调示例金额一致（20000 IDR）。
     */
    public static IdnCollectParam checkout(String merchantOrderNo) {
        return builder(merchantOrderNo).mode(MODE_CHECKOUT).amount(20000)
                .customerName("081234567890")
                .email("test@example.com")
                .phoneNumber("081234567890")
                .method("BCA")
                .expireTime(System.currentTimeMillis())
                .supportMethod("BCA")
                .notifyUrl("https://1.1.1.1/idn/notify").redirectUrl("https://1.1.1.1/return")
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
        m.put("mode", mode);
        m.put("method", method);
        m.put("customerName", customerName);
        m.put("email", email);
        m.put("phoneNumber", phoneNumber);
        m.put("notifyUrl", notifyUrl);
        m.put("redirectUrl", redirectUrl);
        m.put("expireTime", expireTime);
        m.put("expireAt", expireAt);
        m.put("supportMethods", supportMethods == null || supportMethods.isEmpty() ? null : supportMethods);
        m.put("unSupportMethods", unSupportMethods == null || unSupportMethods.isEmpty() ? null : unSupportMethods);
        return m;
    }

    private static String require(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("代收下单缺少必填字段: " + field);
        }
        return value;
    }

    public static final class Builder {
        private String merchantOrderNo;
        private long amount;
        private String mode;
        private String method;
        private String customerName;
        private String email;
        private String phoneNumber;
        private String notifyUrl;
        private String redirectUrl;
        private Long expireTime;
        private String expireAt;
        private final List<String> supportMethods = new ArrayList<>();
        private final List<String> unSupportMethods = new ArrayList<>();

        public Builder merchantOrderNo(String v) {
            this.merchantOrderNo = v;
            return this;
        }

        public Builder amount(long v) {
            this.amount = v;
            return this;
        }

        public Builder mode(String v) {
            this.mode = v;
            return this;
        }

        public Builder method(String v) {
            this.method = v;
            return this;
        }

        public Builder customerName(String v) {
            this.customerName = v;
            return this;
        }

        public Builder email(String v) {
            this.email = v;
            return this;
        }

        public Builder phoneNumber(String v) {
            this.phoneNumber = v;
            return this;
        }

        public Builder notifyUrl(String v) {
            this.notifyUrl = v;
            return this;
        }

        public Builder redirectUrl(String v) {
            this.redirectUrl = v;
            return this;
        }

        public Builder expireTime(Long v) {
            this.expireTime = v;
            return this;
        }

        public Builder expireAt(String v) {
            this.expireAt = v;
            return this;
        }

        public Builder supportMethod(String v) {
            this.supportMethods.add(v);
            return this;
        }

        public Builder unSupportMethod(String v) {
            this.unSupportMethods.add(v);
            return this;
        }

        public IdnCollectParam build() {
            return new IdnCollectParam(this);
        }
    }
}
